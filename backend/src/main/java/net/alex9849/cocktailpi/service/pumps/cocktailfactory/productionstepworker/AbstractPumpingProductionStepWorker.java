package net.alex9849.cocktailpi.service.pumps.cocktailfactory.productionstepworker;

import com.pi4j.exception.Pi4JException;
import net.alex9849.cocktailpi.config.seed.SeedDataInserter;
import net.alex9849.cocktailpi.model.pump.*;
import net.alex9849.cocktailpi.model.recipe.productionstep.ProductionStep;
import net.alex9849.cocktailpi.service.pumps.cocktailfactory.CocktailFactory;
import net.alex9849.cocktailpi.service.pumps.cocktailfactory.GlassFlowMonitor;
import net.alex9849.cocktailpi.service.pumps.cocktailfactory.PumpPhase;
import net.alex9849.motorlib.motor.AcceleratingStepper;
import net.alex9849.motorlib.motor.MultiStepper;
import net.alex9849.motorlib.sensor.HX711;
import net.openhft.affinity.AffinityLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.*;

public abstract class AbstractPumpingProductionStepWorker extends AbstractProductionStepWorker implements ManualFinishable {
    private static final long GLASS_CHECK_INTERVAL_MS = 200;
    private final ScheduledExecutorService scheduler;
    private Thread runner;
    private Set<PumpPhase> pumpPhases;
    private Map<StepperPump, Long> steppersToSteps;
    private Map<Valve, Long> valvesToRequestedGrams;
    private Map<Valve, Long> valvesToPumpedGrams;
    private Map<Pump, Integer> notUsedLiquid;
    private Set<Pump> usedPumps;
    private final Set<ScheduledFuture<?>> scheduledPumpFutures;
    private CountDownLatch pumpPhasesStopped;
    private ILoadCellReader glassReader;
    private GlassFlowMonitor glassFlowMonitor;
    private volatile Valve openValve;
    // paused while not empty: the pumps whose containers get refilled, with the ml they pump extra afterwards
    private volatile Map<Pump, Double> emptyPumps = Map.of();
    // a pump filling its empty tube stops once the liquid arrives in the glass
    private volatile boolean tubeFilled;
    private final Object pauseLock = new Object();
    private long pausedAt;

    private int requiredWorkTime;
    private long startTime;
    private long endTime;

    public AbstractPumpingProductionStepWorker(CocktailFactory cocktailFactory, ProductionStep productionStep) {
        super(cocktailFactory, productionStep);
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        this.requiredWorkTime = 0;
        this.usedPumps = new HashSet<>();
        this.pumpPhases = new HashSet<>();
        this.steppersToSteps = new HashMap<>();
        this.valvesToRequestedGrams = new HashMap<>();
        this.valvesToPumpedGrams = new HashMap<>();
        this.scheduledPumpFutures = new HashSet<>();
        this.notUsedLiquid = new HashMap<>();
    }

    protected synchronized void setDcPumpPhases(Set<PumpPhase> pumpPhases) {
        Objects.requireNonNull(pumpPhases);
        if(this.isStarted()) {
            throw new IllegalStateException("Worker already started!");
        }
        this.pumpPhases = pumpPhases;
        this.requiredWorkTime = Math.max(this.requiredWorkTime,
                this.pumpPhases.stream().mapToInt(PumpPhase::getStopTime).max().orElse(0));
        for(PumpPhase pumpPhase : this.pumpPhases) {
            this.usedPumps.add(pumpPhase.getPump());
        }
    }

    protected synchronized void setValvesToRequestedGrams(Map<Valve, Long> valvesToRequestedGrams) {
        Objects.requireNonNull(valvesToRequestedGrams);
        if(this.isStarted()) {
            throw new IllegalStateException("Worker already started!");
        }
        this.valvesToRequestedGrams = valvesToRequestedGrams;
        this.requiredWorkTime = this.requiredWorkTime + valvesToRequestedGrams.entrySet()
                .stream().mapToInt((e) -> ((int) (e.getKey().getTimePerClInMs() * e.getValue()) / 10)).sum();
        this.usedPumps.addAll(valvesToRequestedGrams.keySet());
    }

    protected synchronized void setSteppersToComplete(Map<StepperPump, Long> steppersToSteps) {
        Objects.requireNonNull(steppersToSteps);
        if(this.isStarted()) {
            throw new IllegalStateException("Worker already started!");
        }
        for(Map.Entry<StepperPump, Long> entry : steppersToSteps.entrySet()) {
            AcceleratingStepper driver = entry.getKey().getMotorDriver();
            long cPos = driver.getCurrentPosition();
            long cTarget = driver.getTargetPosition();
            driver.setCurrentPosition(0);
            driver.moveTo(entry.getValue());
            this.requiredWorkTime = Math.max(this.requiredWorkTime, (int) driver.estimateTimeTillCompletion());
            driver.setCurrentPosition(cPos);
            driver.moveTo(cTarget);
        }
        this.steppersToSteps.putAll(steppersToSteps);
        this.usedPumps.addAll(steppersToSteps.keySet());
    }

    protected synchronized void setGlassFlowMonitor(ILoadCellReader glassReader, GlassFlowMonitor glassFlowMonitor) {
        this.glassReader = glassReader;
        this.glassFlowMonitor = glassFlowMonitor;
    }

    protected Set<PumpPhase> getDcPumpPhases() {
        return pumpPhases;
    }

    @Override
    public void start() {
        synchronized (this) {
            super.start();
            this.startTime = System.currentTimeMillis();
            this.endTime = this.startTime + this.getRequiredPumpingTime();
            this.pumpPhasesStopped = new CountDownLatch(this.pumpPhases.size());
            schedulePumpPhases(0);

            this.scheduler.scheduleAtFixedRate(this::notifySubscribers, 1, 1, TimeUnit.SECONDS);
            if(this.glassFlowMonitor != null) {
                this.scheduler.scheduleAtFixedRate(this::checkGlass, GLASS_CHECK_INTERVAL_MS, GLASS_CHECK_INTERVAL_MS, TimeUnit.MILLISECONDS);
            }
            Runnable runTask = () -> {
                for(Map.Entry<StepperPump, Long> entry : steppersToSteps.entrySet()) {
                    entry.getKey().getMotorDriver().move(entry.getValue());
                }
                try {
                    while (true) {
                        MultiStepper multiStepper = new MultiStepper();
                        steppersToSteps.keySet().forEach(x -> multiStepper.addStepper(x.getMotorDriver()));
                        try (AffinityLock al = AffinityLock.acquireCore()) {
                            while (!isPaused() && !tubeFilled && multiStepper.runRound()) {
                                if(Thread.interrupted()) {
                                    return;
                                }
                            }
                        }
                        Map<Pump, Double> extraMlByPump = emptyPumps;
                        if(extraMlByPump.isEmpty()) {
                            break;
                        }
                        // continue from standstill, so that the steppers accelerate again; released meanwhile
                        for(StepperPump stepperPump : steppersToSteps.keySet()) {
                            AcceleratingStepper driver = stepperPump.getMotorDriver();
                            long distanceToGo = driver.distanceToGo()
                                    + Math.round(extraMlByPump.getOrDefault(stepperPump, 0d) * stepperPump.getStepsPerCl() / 10);
                            driver.setCurrentPosition(0);
                            driver.moveTo(distanceToGo);
                            driver.setEnable(false);
                        }
                        awaitResume();
                    }
                    pumpPhasesStopped.await();
                } catch (InterruptedException e) {
                    return;
                }
                try {
                    Long initialReadGrams = null;
                    for(Map.Entry<Valve, Long> entry : valvesToRequestedGrams.entrySet()) {
                        Valve valve = entry.getKey();
                        ValveDriver driver = valve.getMotorDriver();
                        LoadCellReader lcReader = valve.getLoadCell().getLoadCellReader();

                        if(initialReadGrams == null) {
                            initialReadGrams = lcReader.readFromNow(7).get();
                        }
                        long currentGrams = initialReadGrams;
                        long goalGrams = entry.getValue();

                        long valveStartTime = System.currentTimeMillis();
                        long valveEndTime = System.currentTimeMillis();
                        long pausedMs = 0;
                        try {
                            while (currentGrams < initialReadGrams + goalGrams) {
                                long awaitStart = System.currentTimeMillis();
                                awaitResume();
                                pausedMs += System.currentTimeMillis() - awaitStart;
                                driver.setOpen(true);
                                openValve = valve;
                                while (currentGrams < initialReadGrams + goalGrams && !isPaused()) {
                                    currentGrams = lcReader.readCurrent(1).get();
                                    if(Thread.interrupted()) {
                                        throw new InterruptedException();
                                    }
                                }
                                valveEndTime = System.currentTimeMillis();
                                driver.setOpen(false);
                                openValve = null;
                                currentGrams = lcReader.readFromNow(7).get();
                            }
                        } catch (InterruptedException | ExecutionException e) {
                            driver.setOpen(false);
                            try {
                                currentGrams = lcReader.readFromNow(7).get();
                            } catch (ExecutionException ignore) {}
                            valvesToPumpedGrams.put(valve, Math.max(0, currentGrams - initialReadGrams));
                            return;
                        }
                        initialReadGrams = currentGrams;
                        long valveTimeElapsed = valveEndTime - valveStartTime - pausedMs;
                        if(entry.getValue() > 0) {
                            valve.setTimePerClInMs((10 * valveTimeElapsed) / entry.getValue());
                        }
                        valvesToPumpedGrams.put(valve, goalGrams);
                    }
                } catch (InterruptedException|ExecutionException e) {
                    return;
                }

                onFinish();
            };
            runner = new Thread(runTask);
            runner.setPriority(Thread.MAX_PRIORITY);
            runner.setUncaughtExceptionHandler((t, e) -> {
                e.printStackTrace();
                getCocktailFactory().cancelCocktail(true);
            });
            runner.start();
        }
        this.notifySubscribers();
    }

    /** Schedules what is left of the DC pump phases, {@code elapsedMs} into the step. */
    private void schedulePumpPhases(long elapsedMs) {
        for (PumpPhase pumpPhase : this.pumpPhases) {
            if (pumpPhase.getState() == PumpPhase.State.FINISHED) {
                continue;
            }
            scheduledPumpFutures.add(scheduler.schedule(() -> {
                try {
                    pumpPhase.getPump().getMotorDriver().setRunning(true);
                    pumpPhase.setStarted();
                } catch (Exception e) {
                    e.printStackTrace();
                    new Thread(() -> getCocktailFactory().cancelCocktail(true)).start();
                }
            }, Math.max(0, pumpPhase.getStartTime() - elapsedMs), TimeUnit.MILLISECONDS));

            scheduledPumpFutures.add(scheduler.schedule(() -> {
                try {
                    pumpPhase.getPump().getMotorDriver().setRunning(false);
                    pumpPhase.setStopped();
                    pumpPhasesStopped.countDown();
                } catch (Exception e) {
                    e.printStackTrace();
                    new Thread(() -> getCocktailFactory().cancelCocktail(true)).start();
                }
            }, Math.max(0, pumpPhase.getStopTime() - elapsedMs), TimeUnit.MILLISECONDS));
        }
    }

    /** Runs on the scheduler, like the pump phases: pauses all pumps if the glass stopped filling. */
    private void checkGlass() {
        if (isPaused()) {
            return;
        }
        Map<Pump, Double> mlPerMsByRunningPump = new HashMap<>();
        for (PumpPhase pumpPhase : this.pumpPhases) {
            if (pumpPhase.getState() == PumpPhase.State.RUNNING) {
                mlPerMsByRunningPump.put(pumpPhase.getPump(), pumpPhase.getPump().getConvertRuntimeToMl(1000) / 1000);
            }
        }
        for (StepperPump stepperPump : this.steppersToSteps.keySet()) {
            double stepsPerSecond = Math.abs(stepperPump.getMotorDriver().getSpeed());
            if (stepsPerSecond > 0) {
                mlPerMsByRunningPump.put(stepperPump, stepsPerSecond * 10 / stepperPump.getStepsPerCl() / 1000);
            }
        }
        Valve valve = this.openValve;
        if (valve != null) {
            // not calibrated: its time per cl only estimates the progress
            mlPerMsByRunningPump.put(valve, 0d);
        }
        long grams;
        try {
            grams = this.glassReader.readCurrent(5).get();
        } catch (InterruptedException | ExecutionException e) {
            // shutting down, or the load cell failed: stops checking
            throw new RuntimeException(e);
        }
        Map<Pump, Double> extraMlByPump = this.glassFlowMonitor.onSample(System.currentTimeMillis(), grams, mlPerMsByRunningPump);
        if (this.glassFlowMonitor.isTubeFilled() && !this.tubeFilled) {
            this.tubeFilled = true;
            this.scheduledPumpFutures.forEach(x -> x.cancel(false));
            this.scheduledPumpFutures.clear();
            for (PumpPhase pumpPhase : this.pumpPhases) {
                if (pumpPhase.getState() != PumpPhase.State.FINISHED) {
                    pumpPhase.getPump().getMotorDriver().setRunning(false);
                    pumpPhase.setStarted();
                    pumpPhase.setStopped();
                    pumpPhasesStopped.countDown();
                }
            }
            return;
        }
        if (extraMlByPump.isEmpty()) {
            return;
        }
        this.pausedAt = System.currentTimeMillis();
        this.scheduledPumpFutures.forEach(x -> x.cancel(false));
        this.scheduledPumpFutures.clear();
        for (PumpPhase pumpPhase : this.pumpPhases) {
            if (pumpPhase.getState() != PumpPhase.State.RUNNING) {
                continue;
            }
            pumpPhase.getPump().getMotorDriver().setRunning(false);
            pumpPhase.pause();
            // refilling the tube and the liquid pumped dry: this phase gets longer, the later ones of the pump move
            if (extraMlByPump.containsKey(pumpPhase.getPump())) {
                int extraMs = pumpPhase.getPump().getConvertMlToRuntime(extraMlByPump.get(pumpPhase.getPump()));
                for (PumpPhase later : this.pumpPhases) {
                    if (later.getPump() == pumpPhase.getPump() && later.getStartTime() > pumpPhase.getStartTime()) {
                        later.shift(extraMs);
                    }
                }
                pumpPhase.addTime(extraMs);
                this.endTime = Math.max(this.endTime, this.startTime + pumpPhase.getStopTime());
            }
        }
        // the runner stops the steppers (and lets them pump extra) and closes the valve itself
        this.emptyPumps = extraMlByPump;
        this.notifySubscribers();
    }

    /** The containers have been refilled: continues where the step has been paused. */
    @Override
    public void continueProduction() {
        if (isPaused()) {
            try {
                this.scheduler.execute(this::resume);
            } catch (RejectedExecutionException e) {
                // cancelled meanwhile
            }
        }
    }

    private void resume() {
        if (!isPaused()) {
            return;
        }
        long pausedMs = System.currentTimeMillis() - this.pausedAt;
        long elapsedMs = this.pausedAt - this.startTime;
        this.startTime += pausedMs;
        this.endTime += pausedMs;
        for (PumpPhase pumpPhase : this.pumpPhases) {
            if (pumpPhase.getState() == PumpPhase.State.RUNNING) {
                pumpPhase.resume();
            }
        }
        this.glassFlowMonitor.onResume(this.emptyPumps.keySet());
        schedulePumpPhases(elapsedMs);
        synchronized (this.pauseLock) {
            this.emptyPumps = Map.of();
            this.pauseLock.notifyAll();
        }
        this.notifySubscribers();
    }

    private void awaitResume() throws InterruptedException {
        synchronized (this.pauseLock) {
            while (isPaused()) {
                this.pauseLock.wait();
            }
        }
    }

    public boolean isPaused() {
        return !this.emptyPumps.isEmpty();
    }

    /** The pumps whose containers are probably empty while paused. */
    public Set<Pump> getEmptyPumps() {
        return this.emptyPumps.keySet();
    }

    @Override
    public synchronized boolean cancel() {
        if(!super.cancel()) {
            return false;
        }
        this.shutdown();

        Map<Pump, Double> notUsedLiquidByPumpPrecise = new HashMap<>();
        for(PumpPhase pumpPhase : this.getDcPumpPhases()) {
            double notUsedLiquid = notUsedLiquidByPumpPrecise.computeIfAbsent(pumpPhase.getPump(), p -> 0d);
            notUsedLiquid += pumpPhase.getRemainingLiquidToPump();
            notUsedLiquidByPumpPrecise.put(pumpPhase.getPump(), notUsedLiquid);
        }
        if(this.isStarted()) {
            for(StepperPump stepperPump : this.steppersToSteps.keySet()) {
                double notUsedLiquid = (double) (stepperPump.getMotorDriver().distanceToGo() * 10) / stepperPump.getStepsPerCl();
                notUsedLiquidByPumpPrecise.put(stepperPump, notUsedLiquid);
            }
            for(Valve valve : this.valvesToRequestedGrams.keySet()) {
                long requestedLiquid = valvesToRequestedGrams.get(valve);
                Long pumpedLiquid = valvesToPumpedGrams.get(valve);
                if(pumpedLiquid != null) {
                    notUsedLiquidByPumpPrecise.put(valve, (double) Math.max(0, requestedLiquid - pumpedLiquid));
                }
            }
        } else {
            for(Map.Entry<StepperPump, Long> entry : this.steppersToSteps.entrySet()) {
                notUsedLiquidByPumpPrecise.put(entry.getKey(), 10 * entry.getValue().doubleValue() / entry.getKey().getStepsPerCl());
            }
            for(Valve valve : this.valvesToRequestedGrams.keySet()) {
                notUsedLiquidByPumpPrecise.put(valve, valvesToRequestedGrams.get(valve).doubleValue());
            }
        }
        notUsedLiquidByPumpPrecise.forEach((key, value) -> notUsedLiquid.put(key, (int) Math.round(value)));

        this.stopAllPumps();

        return true;
    }

    @Override
    public StepProgress getProgress() {
        StepProgress progress = new StepProgress();
        if(this.isStarted()) {
            long now = isPaused() ? this.pausedAt : System.currentTimeMillis();
            progress.setPercentCompleted(Math.min(100, (int) (((now - this.startTime) / ((double) (Math.max(1, this.endTime - this.startTime)))) * 100)));
        } else {
            progress.setPercentCompleted(0);
        }
        progress.setFinished(this.isFinished());
        return progress;
    }

    private void stopAllPumps() {
        for(Pump pump : this.usedPumps) {
            try {
                pump.shutdownDriver(false);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void shutdown() {
        this.scheduler.shutdownNow();
        try {
            if(!this.scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                LoggerFactory.getLogger(this.getClass()).warn("PumpingProductionStepWorker scheduler didn't terminate in 5 seconds!");
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if(this.runner != null) {
            try {
                this.runner.interrupt();
                this.runner.join();
                this.runner = null;
            } catch (InterruptedException e) {
                //Ignore
            }
        }
    }

    protected void onFinish() {
        this.shutdown();
        this.stopAllPumps();
        if (this.glassFlowMonitor != null) {
            this.glassFlowMonitor.finish();
        }
        this.setFinished();
    }

    public long getRequiredPumpingTime() {
        return this.requiredWorkTime;
    }

    public Map<Pump, Integer> getNotUsedLiquid() {
        return this.notUsedLiquid;
    }

    public Set<Pump> getUsedPumps() {
        return usedPumps;
    }
}
