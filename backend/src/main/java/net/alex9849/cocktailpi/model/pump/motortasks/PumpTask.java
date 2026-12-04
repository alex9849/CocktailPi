package net.alex9849.cocktailpi.model.pump.motortasks;

import lombok.Getter;
import net.alex9849.cocktailpi.model.pump.ILoadCellReader;
import net.alex9849.cocktailpi.model.pump.JobMetrics;
import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.pump.PumpJobState;
import net.alex9849.motorlib.motor.Direction;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public abstract class PumpTask implements Runnable {
    public enum State {
        READY, RUNNING, ERROR, FINISHED, SUSPENDING, SUSPENDED
    }
    private static final long DRIPPING_MS = 2000;
    private static final long LIQUID_ARRIVED_GRAMS = 2;
    private static final long LIQUID_ARRIVED_MS = 500;
    private static long maxId;
    @Getter
    private final long jobId;
    @Getter
    private final Long prevJobId;
    @Getter
    private final Pump pump;
    private final CountDownLatch cdl;
    private final boolean runInfinity;

    private final boolean isPumpUpDown;
    private final List<Runnable> callbacks;
    private final Direction direction;
    private PumpJobState.RunningState finishedRunningState;
    private JobMetrics finishedJobMetrics;
    private long startTime;
    private Long stopTime;
    private long timeElapsed;
    private Long timeElapsedStartTrack;
    private boolean cancelled;
    @Getter
    protected State state;
    private Future<?> future;
    protected final Object signalLock;
    protected final Object stateLock;
    private ILoadCellReader scale;
    private boolean untilLiquidArrives;
    private volatile Long mlMeasured;


    public PumpTask(Long prevJobId, Pump pump, boolean runInfinity, boolean isPumpUpDown, Direction direction) {
        this.prevJobId = prevJobId;
        this.jobId = ++maxId;
        this.cdl = new CountDownLatch(1);
        this.pump = pump;
        this.isPumpUpDown = isPumpUpDown;
        this.direction = direction;
        this.runInfinity = runInfinity;
        this.startTime = System.currentTimeMillis();
        this.cancelled = false;
        this.callbacks = new ArrayList<>();
        this.signalLock = new Object();
        this.stateLock = new Object();
        this.state = State.READY;
    }

    public void readify(Future<?> taskFuture) {
        this.future = taskFuture;
        this.startTime = System.currentTimeMillis();
        if(cancelled) {
            this.cancelFuture();
        }
        cdl.countDown();
    }

    private void cancelFuture() {
        if(future == null) {
            return;
        }
        future.cancel(true);
        try {
            future.get();
        } catch (Exception e) {
            // Ignore exception during cancellation
        }
    }

    protected abstract void runPump();

    protected abstract PumpJobState.RunningState genRunningState();

    protected abstract JobMetrics genJobMetrics();

    protected boolean isPumpUpDown() {
        return isPumpUpDown;
    }

    protected long getTimeElapsed() {
        if(timeElapsedStartTrack == null) {
            return timeElapsed;
        }
        return timeElapsed + (System.currentTimeMillis() - timeElapsedStartTrack);
    }

    protected void startRunTimeTrack() {
        if (timeElapsedStartTrack == null) {
            timeElapsedStartTrack = System.currentTimeMillis();
        }
    }

    protected void stopRunTimeTrack() {
        if (timeElapsedStartTrack == null) {
            return;
        }
        timeElapsed += System.currentTimeMillis() - timeElapsedStartTrack;
        timeElapsedStartTrack = null;
    }

    protected void triggerCallbacks() {
        for (Runnable callback : callbacks) {
            callback.run();
        }
    }

    public void addCompletionCallBack(Runnable runnable) {
        this.callbacks.add(runnable);
    }

    public boolean signalStart() {
        synchronized (stateLock) {
            if (getState() == State.RUNNING) {
                synchronized (signalLock) {
                    signalLock.notify();
                }
                return true;
            }
            if(getState() == State.READY || getState() == State.SUSPENDING || getState() == State.SUSPENDED) {
                this.state = State.RUNNING;
                startRunTimeTrack();
                synchronized (signalLock) {
                    signalLock.notify();
                }
                return true;
            }
            return false;
        }
    }

    public boolean suspend() {
        synchronized (stateLock) {
            if(this.state != State.RUNNING) {
                return false;
            }
            this.state = State.SUSPENDING;
        }
        doSuspend();
        synchronized (stateLock) {
            if(getState() == State.SUSPENDING) {
                this.state = State.SUSPENDED;
            }
        }
        stopRunTimeTrack();
        return true;
    }

    protected abstract void doSuspend();

    @Override
    public void run() {
        try {
            cdl.await();
            this.startTime = System.currentTimeMillis();
            Long tare = scale == null ? null : weigh();
            if(tare != null && untilLiquidArrives) {
                stopWhenLiquidArrives(tare);
            }
            runPump();

            if(isPumpUpDown && !isCancelledExecutionThread()) {
                pump.setPumpedUp(getDirection() == Direction.FORWARD);
            }

            stopRunTimeTrack();
            if(tare != null && !untilLiquidArrives && !isCancelledExecutionThread()) {
                Thread.sleep(DRIPPING_MS);
                Long grams = weigh();
                mlMeasured = grams == null ? null : grams - tare;
            }
            this.stopTime = System.currentTimeMillis();
            PumpJobState.RunningState runningState = getRunningState();
            this.finishedJobMetrics = getJobMetrics();
            this.finishedRunningState = runningState;
        } catch (Exception e) {
            this.stopTime = System.currentTimeMillis();
            stopRunTimeTrack();
            this.finishedJobMetrics = genJobMetrics();
            this.finishedRunningState = genRunningState();
            if(!(e instanceof InterruptedException)) {
                e.printStackTrace();
                this.finishedJobMetrics.setException(e);
                synchronized (stateLock) {
                    this.state = State.ERROR;
                }
            }
        } finally {
            // Clear interrupt flag if set
            Thread.interrupted();
            int maxRetries = 10;
            for(int i = 0; i < maxRetries; i++) {
                try {
                    pump.shutdownDriver(false);
                    break;
                } catch (RuntimeException e) {
                    if (e.getCause() instanceof InterruptedException) {
                        // If it was an interrupt, clear the flag again for the next retry
                        Thread.interrupted();
                        if(i+1 == maxRetries) {
                            e.printStackTrace();
                        }
                        continue;
                    }
                    break;
                }
            }
            this.finishedJobMetrics.setMlMeasured(mlMeasured);
            synchronized (stateLock) {
                if(this.state != State.ERROR) {
                    this.state = State.FINISHED;
                }
            }
            triggerCallbacks();
        }
    }

    /**
     * Weighs the liquid the job pumps into the glass (1 g = 1 ml): what has arrived once the job has finished, or,
     * {@code untilLiquidArrives}, stops the job as soon as liquid arrives and reports that. Then the pump has filled its
     * empty tube.
     */
    public void weighWith(ILoadCellReader scale, boolean untilLiquidArrives) {
        this.scale = scale;
        this.untilLiquidArrives = untilLiquidArrives;
    }

    /** Null if the load cell doesn't answer: then the job just isn't weighed. */
    private Long weigh() throws InterruptedException {
        try {
            return scale.readFromNow(7).get(2, TimeUnit.SECONDS);
        } catch (ExecutionException | TimeoutException e) {
            return null;
        }
    }

    private void stopWhenLiquidArrives(long tare) {
        Thread watcher = new Thread(() -> {
            try {
                long arrivedSince = 0;
                while (!isFinished()) {
                    long grams = scale.readCurrent(5).get(2, TimeUnit.SECONDS) - tare;
                    if (grams < LIQUID_ARRIVED_GRAMS) {
                        arrivedSince = 0;
                    } else if (arrivedSince == 0) {
                        arrivedSince = System.currentTimeMillis();
                    } else if (System.currentTimeMillis() - arrivedSince >= LIQUID_ARRIVED_MS) {
                        // a peak from touching the glass is shorter
                        mlMeasured = grams;
                        pump.setPumpedUp(true);
                        cancel();
                        return;
                    }
                    Thread.sleep(50);
                }
            } catch (InterruptedException | ExecutionException | TimeoutException ignored) {}
        });
        watcher.setDaemon(true);
        watcher.start();
    }

    public PumpJobState.RunningState getRunningState() {
        PumpJobState.RunningState runningState;
        if(finishedRunningState != null) {
            runningState = finishedRunningState;
        } else {
            runningState = genRunningState();
        }
        runningState.setJobId(jobId);
        return runningState;
    }

    public void cancel() {
        cancelled = true;
        this.cancelFuture();
    }

    protected boolean isCancelledExecutionThread() {
        boolean interrupted = Thread.interrupted();
        if(cancelled) {
            return true;
        }
        if(isFinished()) {
            return false;
        }
        if(interrupted) {
            cancelled = true;
        }
        return cancelled;
    }

    public JobMetrics getJobMetrics() {
        if(finishedJobMetrics != null) {
            return finishedJobMetrics;
        }
        return genJobMetrics();
    }

    protected boolean isRunInfinity() {
        return runInfinity;
    }

    protected Direction getDirection() {
        return direction;
    }

    protected long getStartTime() {
        return startTime;
    }

    protected Long getStopTime() {
        return stopTime;
    }

    public boolean isFinished() {
        return stopTime != null;
    }
}
