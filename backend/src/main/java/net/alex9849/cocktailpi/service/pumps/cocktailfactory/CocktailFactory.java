package net.alex9849.cocktailpi.service.pumps.cocktailfactory;

import net.alex9849.cocktailpi.model.LoadCell;
import net.alex9849.cocktailpi.model.cocktail.CocktailProgress;
import net.alex9849.cocktailpi.model.cocktail.CocktailProgressStep;
import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.pump.RelativeLoadCellReader;
import net.alex9849.cocktailpi.model.recipe.FeasibleRecipe;
import net.alex9849.cocktailpi.model.recipe.ingredient.AutomatedIngredient;
import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;
import net.alex9849.cocktailpi.model.recipe.ingredient.ManualIngredient;
import net.alex9849.cocktailpi.model.recipe.productionstep.AddIngredientsProductionStep;
import net.alex9849.cocktailpi.model.recipe.productionstep.ProductionStep;
import net.alex9849.cocktailpi.model.recipe.productionstep.ProductionStepIngredient;
import net.alex9849.cocktailpi.model.recipe.productionstep.WrittenInstructionProductionStep;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.payload.dto.system.settings.LoadCellSettingsDto;
import net.alex9849.cocktailpi.service.LoadCellService;
import net.alex9849.cocktailpi.service.pumps.cocktailfactory.productionstepworker.*;
import net.alex9849.cocktailpi.utils.SpringUtility;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class CocktailFactory {
    private final static int MINIMAL_PUMP_OPERATION_TIME_IN_MS = 500;
    private final static int MINIMAL_PUMP_BREAK_TIME_IN_MS = 500;

    private final List<Consumer<CocktailProgress>> subscribers = new ArrayList<>();
    private final List<AbstractProductionStepWorker> productionStepWorkers = new ArrayList<>();
    private AbstractProductionStepWorker currentProductionStepWorker = null;
    private Consumer<Set<Pump>> onRequestPumpPersist;
    private final Set<Pump> pumps;
    private final FeasibleRecipe feasibleRecipe;
    private final User user;
    private final Integer powerLimit;
    private final Map<Long, Integer> pumpedAmountByIngredientId = new HashMap<>();
    private RelativeLoadCellReader relativeLoadCellReader;

    private CocktailProgress.State previousState = null;
    // a continue that arrived during the pause before a manual step, applied once that step has started
    private boolean continueRequested = false;
    private CocktailProgress.State state = null;

    public CocktailFactory(FeasibleRecipe feasibleRecipe, User user, Set<Pump> pumps, Integer powerLimit, Consumer<Set<Pump>> onRequestPumpPersist) {
        this(feasibleRecipe, user, pumps, powerLimit);
        this.onRequestPumpPersist = onRequestPumpPersist;
    }

    public CocktailFactory(FeasibleRecipe feasibleRecipe, User user, Set<Pump> pumps, Integer powerLimit) {
        this.pumps = pumps;
        this.feasibleRecipe = feasibleRecipe;
        this.user = user;
        this.powerLimit = powerLimit;
        LoadCellService lcs = SpringUtility.getBean(LoadCellService.class);
        LoadCell loadCell = lcs.getLoadCell();
        if (loadCell != null && loadCell.isCalibrated()) {
            loadCell.getLoadCellReader().readCurrent();
            this.relativeLoadCellReader = new RelativeLoadCellReader(loadCell.getLoadCellReader());
        }
        Map<Long, List<Pump>> pumpsByIngredientId = pumps.stream()
                .filter(x -> x.getCurrentIngredient() != null)
                .collect(Collectors.groupingBy(x -> x.getCurrentIngredient().getId()));

        Map<Pump, Integer> remainingFillingLevelByPump = new HashMap<>();
        for(ProductionStep pStep : feasibleRecipe.getFeasibleProductionSteps()) {
            this.productionStepWorkers.addAll(generateWorkers(pStep, pumpsByIngredientId, remainingFillingLevelByPump));
        }
        for (Map.Entry<Pump, Integer> entry : remainingFillingLevelByPump.entrySet()) {
            entry.getKey().setFillingLevelInMl(entry.getValue());
        }
        Set<Pump> usedPumps = this.getUpdatedPumps();
        if(!usedPumps.isEmpty()) {
            this.productionStepWorkers.addAll(0, generatePumpUpWorker(usedPumps));
        }

        Iterator<AbstractProductionStepWorker> workerIterator = this.productionStepWorkers.iterator();
        if(!workerIterator.hasNext()) {
            throw new IllegalArgumentException("Couldn't create ProductionStepWorkers from recipe!");
        }
        AbstractProductionStepWorker currentWorker = workerIterator.next();
        this.currentProductionStepWorker = currentWorker;
        while (workerIterator.hasNext()) {
            AbstractProductionStepWorker nextWorker = workerIterator.next();
            currentWorker.setOnFinishCallback(() -> {
                this.currentProductionStepWorker = nextWorker;
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    new Thread(() -> this.cancelCocktail(true)).start();
                    return;
                }
                if (this.isCanceled() || this.isFinished()) {
                    // cancelled during the pause between the steps
                    return;
                }
                synchronized (this) {
                    nextWorker.start();
                    if (this.continueRequested) {
                        this.continueRequested = false;
                        ((ManualFinishable) nextWorker).continueProduction();
                    }
                }
            });
            currentWorker = nextWorker;
        }
        currentWorker.setOnFinishCallback(this::onFinish);

        this.productionStepWorkers.forEach(x -> x.subscribeToProgress(this::onSubscriptionChange));
        setState(CocktailProgress.State.READY_TO_START);
    }

    private List<PumpUpProductionStepWorker> generatePumpUpWorker(Set<Pump> usedPumps) {
        if (powerLimit == null) {
            return List.of(newPumpUpWorker(usedPumps));
        }
        int remainingPowerLimit = powerLimit;
        List<PumpUpProductionStepWorker> pumpUpWorkers = new ArrayList<>();
        Set<Pump> pumpUpPhasePumps = new HashSet<>();
        for(Pump pump : usedPumps) {
            if(pump.isPumpedUp()) {
                continue;
            }
            if(remainingPowerLimit < pump.getPowerConsumption()) {
                pumpUpWorkers.add(newPumpUpWorker(pumpUpPhasePumps));
                pumpUpPhasePumps = new HashSet<>();
                remainingPowerLimit = powerLimit;
            }
            pumpUpPhasePumps.add(pump);
            remainingPowerLimit -= pump.getPowerConsumption();
        }
        if(!pumpUpPhasePumps.isEmpty()) {
            pumpUpWorkers.add(newPumpUpWorker(pumpUpPhasePumps));
        }
        return pumpUpWorkers;
    }

    /** A pump that fills its empty tube alone measures the tube on the way. */
    private PumpUpProductionStepWorker newPumpUpWorker(Set<Pump> pumps) {
        List<Pump> notPumpedUp = pumps.stream().filter(x -> !x.isPumpedUp()).toList();
        boolean measureTube = notPumpedUp.size() == 1 && GlassFlowMonitor.isLearnable(notPumpedUp.get(0));
        return new PumpUpProductionStepWorker(this, pumps, relativeLoadCellReader, measureTube ? newGlassFlowMonitor(false) : null);
    }

    private List<AbstractProductionStepWorker> generateWorkers(ProductionStep pStep, Map<Long, List<Pump>> pumpsByIngredientId, Map<Pump, Integer> remainingFillingLevelByPump) {
        if(pStep instanceof AddIngredientsProductionStep) {
            return generateWorkers((AddIngredientsProductionStep) pStep, pumpsByIngredientId, remainingFillingLevelByPump);
        }
        if(pStep instanceof WrittenInstructionProductionStep wIPStep) {
            return List.of(new WrittenInstructionProductionStepWorker(this, wIPStep));
        }
        throw new IllegalStateException("ProductionStepType unknown!");
    }

    private List<AbstractProductionStepWorker> generateWorkers(AddIngredientsProductionStep pStep, Map<Long, List<Pump>> pumpsByIngredientId, Map<Pump, Integer> remainingFillingLevelByPump) {
        List<AbstractProductionStepWorker> workers = new ArrayList<>();
        List<ProductionStepIngredient> manualProductionSteps = new ArrayList<>();
        List<ProductionStepIngredient> automaticProductionSteps = new ArrayList<>();
        for(ProductionStepIngredient psi : pStep.getStepIngredients()) {
            if (psi.getAmount() < 1) {
                continue;
            }
            if (psi.getIngredient() instanceof ManualIngredient) {
                manualProductionSteps.add(psi);

            } else if (psi.getIngredient() instanceof AutomatedIngredient) {
                if(pumpsByIngredientId.containsKey(psi.getIngredient().getId())) {
                    automaticProductionSteps.add(psi);
                    pumpedAmountByIngredientId.merge(psi.getIngredient().getId(), psi.getAmount(), Integer::sum);
                } else {
                    manualProductionSteps.add(psi);
                }
            }
            else {
                throw new IllegalStateException("IngredientType not implemented yet: "
                        + Objects.requireNonNull(psi.getIngredient()).getClass().getName());
            }
        }
        if(!manualProductionSteps.isEmpty()) {
            workers.add(new ManualProductionStepWorker(this, pStep, relativeLoadCellReader, manualProductionSteps));
        }
        if(!automaticProductionSteps.isEmpty()) {
            List<PumpTimingStepCalculator> stepCalculators = AutomaticProductionStepWorker.splitStepByPowerLimit(pumps,
                    automaticProductionSteps, MINIMAL_PUMP_OPERATION_TIME_IN_MS, MINIMAL_PUMP_BREAK_TIME_IN_MS, remainingFillingLevelByPump, powerLimit);

            for(PumpTimingStepCalculator stepCalculator : stepCalculators) {
                workers.add(new AutomaticProductionStepWorker(this, pStep, stepCalculator, relativeLoadCellReader, newGlassFlowMonitor(true)));
            }
        }
        return workers;
    }

    /** Null if the glass isn't watched while pumping. */
    private GlassFlowMonitor newGlassFlowMonitor(boolean detectEmpty) {
        if (relativeLoadCellReader == null) {
            return null;
        }
        LoadCellService loadCellService = SpringUtility.getBean(LoadCellService.class);
        LoadCellSettingsDto.Duplex.DispensingArea settings = loadCellService.getDispensingAreaSettings();
        detectEmpty &= settings.isDetectEmptyContainers();
        if (!detectEmpty && !settings.isLearnFlowRates()) {
            return null;
        }
        return new GlassFlowMonitor(detectEmpty, settings.isLearnFlowRates());
    }

    public void requestPumpPersist(Set<Pump> pumps) {
        if(this.onRequestPumpPersist == null) {
            return;
        }
        this.onRequestPumpPersist.accept(pumps);
    }

    public Set<Pump> getUpdatedPumps() {
        return this.productionStepWorkers.stream()
                .filter(x -> x instanceof AbstractPumpingProductionStepWorker)
                .flatMap(x -> ((AbstractPumpingProductionStepWorker) x).getUsedPumps().stream())
                .collect(Collectors.toSet());
    }

    private Map<Pump, Integer> getNotUsedLiquid() {
        return this.productionStepWorkers.stream()
                .filter(x -> x instanceof AbstractPumpingProductionStepWorker)
                .flatMap(x -> ((AbstractPumpingProductionStepWorker) x).getNotUsedLiquid().entrySet().stream())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, Integer::sum));
    }

    /**
     * What has really been dispensed so far, by ingredient id: the pumped amounts minus what cancelled
     * pumping steps didn't pump (as given back to the filling levels) plus the finished manual steps.
     */
    public Map<Long, Integer> getDispensedAmountByIngredientId() {
        Map<Long, Integer> dispensed = new HashMap<>(pumpedAmountByIngredientId);
        for (AbstractProductionStepWorker worker : this.productionStepWorkers) {
            if (worker instanceof AutomaticProductionStepWorker automaticWorker) {
                automaticWorker.getNotUsedLiquid().forEach((pump, notUsed) ->
                        dispensed.merge(pump.getCurrentIngredientId(), -notUsed, Integer::sum));
            } else if (worker instanceof ManualProductionStepWorker manualWorker && manualWorker.isFinished()) {
                manualWorker.getIngredients().forEach(psi ->
                        dispensed.merge(psi.getIngredient().getId(), psi.getAmount(), Integer::sum));
            }
        }
        dispensed.values().removeIf(amount -> amount <= 0);
        return dispensed;
    }

    private void onSubscriptionChange(StepProgress stepProgress) {
        if(stepProgress instanceof ManualStepProgress) {
            setState(CocktailProgress.State.MANUAL_INGREDIENT_ADD);
        } else if(stepProgress instanceof WrittenInstructionStepProgress) {
            setState(CocktailProgress.State.MANUAL_ACTION_REQUIRED);
        } else if(this.currentProductionStepWorker instanceof AbstractPumpingProductionStepWorker worker && worker.isPaused()) {
            setState(CocktailProgress.State.CONTAINER_EMPTY);
        } else {
            setState(CocktailProgress.State.RUNNING);
        }
        this.notifySubscribers();
    }

    private Set<Ingredient> getNeededIngredientIds() {
        return new HashSet<>(this.feasibleRecipe.getFeasibleProductionSteps().stream()
                .filter(x -> x instanceof AddIngredientsProductionStep)
                .map(x -> (AddIngredientsProductionStep) x)
                .flatMap(x -> x.getStepIngredients().stream())
                .collect(Collectors.toMap(x -> x.getIngredient().getId(), ProductionStepIngredient::getIngredient, (a, b) -> a))
                .values());
    }

    private Set<Ingredient> getAvailableIngredientIds() {
        return new HashSet<>(this.pumps.stream()
                .collect(Collectors.toMap(x -> x.getCurrentIngredient().getId(), Pump::getCurrentIngredient, (a, b) -> a))
                .values());
    }

    public int getRecipeAmountOfLiquid() {
        return this.feasibleRecipe.getFeasibleProductionSteps().stream()
                .filter(x -> x instanceof AddIngredientsProductionStep)
                .map(x -> (AddIngredientsProductionStep) x)
                .flatMap(x -> x.getStepIngredients().stream())
                .mapToInt(ProductionStepIngredient::getAmount).sum();
    }

    public void makeCocktail() {
        if(this.state != CocktailProgress.State.READY_TO_START) {
            throw new IllegalStateException("Factory not ready to start!");
        }
        setState(CocktailProgress.State.RUNNING);
        this.requestPumpPersist(this.getUpdatedPumps());
        this.notifySubscribers();
        this.currentProductionStepWorker.start();
    }

    private void onFinish() {
        if(isFinished() || isCanceled()) {
            return;
        }
        setState(CocktailProgress.State.FINISHED);
        this.shutDown();
        this.requestPumpPersist(this.getUpdatedPumps());
        this.notifySubscribers();
    }

    public void tareLoadCellValue() {
        if(this.relativeLoadCellReader == null) {
            return;
        }
        try {
            relativeLoadCellReader.tare(true);
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
            cancelCocktail(true);
        }
    }

    public void cancelCocktail(boolean exceptional) {
        if(isFinished() || isCanceled()) {
            throw new IllegalStateException("Cocktail already completed!");
        }
        this.shutDown();
        if(exceptional) {
            setState(CocktailProgress.State.ERROR);
        } else {
            setState(CocktailProgress.State.CANCELLED);
        }

        Set<Pump> updatedPumps = this.getUpdatedPumps();
        Map<Pump, Integer> notUsedLiquidByPump = this.getNotUsedLiquid();
        for(Map.Entry<Pump, Integer> entry : notUsedLiquidByPump.entrySet()) {
            Pump pump = entry.getKey();
            Integer notUsedLiquid = entry.getValue();
            pump.setFillingLevelInMl(pump.getFillingLevelInMl() + notUsedLiquid);
        }
        updatedPumps.addAll(notUsedLiquidByPump.keySet());
        this.requestPumpPersist(updatedPumps);
        this.notifySubscribers();
    }

    public void continueProduction() {
        ManualFinishable worker;
        // only the check under the lock: finishing a step runs the pause before the next one
        synchronized (this) {
            if(!(this.currentProductionStepWorker instanceof ManualFinishable manualWorker)) {
                throw new IllegalStateException("No manual interaction required!");
            }
            if(this.state == CocktailProgress.State.READY_TO_START) {
                return;
            }
            if(!this.currentProductionStepWorker.isStarted()) {
                // between two steps: the next step is already current, but starts only after the pause
                this.continueRequested = true;
                return;
            }
            worker = manualWorker;
        }
        worker.continueProduction();
    }

    private void shutDown() {
        for(AbstractProductionStepWorker worker : this.productionStepWorkers) {
            worker.cancel();
        }
    }

    private void setState(CocktailProgress.State state) {
        this.previousState = this.state;
        this.state = state;
    }

    public boolean isFinished() {
        return this.state == CocktailProgress.State.FINISHED;
    }

    public boolean isCanceled() {
        return this.state == CocktailProgress.State.CANCELLED
                ||this.state == CocktailProgress.State.ERROR;
    }

    public boolean isRunning() {
        return this.state == CocktailProgress.State.RUNNING || this.state == CocktailProgress.State.MANUAL_ACTION_REQUIRED
                || this.state == CocktailProgress.State.MANUAL_INGREDIENT_ADD || this.state == CocktailProgress.State.CONTAINER_EMPTY;
    }

    public CocktailFactory subscribeProgress(Consumer<CocktailProgress> consumer) {
        this.subscribers.add(consumer);
        return this;
    }

    private void notifySubscribers() {
        for(Consumer<CocktailProgress> consumer : this.subscribers) {
            consumer.accept(getCocktailprogress());
        }
    }

    public CocktailProgress getCocktailprogress() {
        CocktailProgress cocktailprogress = new CocktailProgress();
        cocktailprogress.setUser(this.user);
        cocktailprogress.setRecipe(this.feasibleRecipe.getRecipe());
        cocktailprogress.setPreviousState(this.previousState);
        cocktailprogress.setState(this.state);
        cocktailprogress.setProgress(getProgressInPercent());

        if(this.currentProductionStepWorker instanceof ManualProductionStepWorker worker) {
            ManualStepProgress manualStepProgress = worker.getProgress();
            cocktailprogress.setCurrentIngredientsToAddManually(manualStepProgress.getIngredientsToBeAdded());
            cocktailprogress.setShowLoadCellValue(manualStepProgress.isShowLoadCellValue());
            cocktailprogress.setLoadCellValue(manualStepProgress.getLoadCellValue());
        }
        if(this.currentProductionStepWorker instanceof WrittenInstructionProductionStepWorker worker) {
            cocktailprogress.setWrittenInstruction(worker.getProgress().getMessage());
        }
        if(this.state == CocktailProgress.State.CONTAINER_EMPTY
                && this.currentProductionStepWorker instanceof AbstractPumpingProductionStepWorker worker) {
            cocktailprogress.setEmptyContainerIngredients(worker.getEmptyPumps().stream()
                    .map(x -> x.getCurrentIngredient().getName()).sorted().toList());
        }
        // the steps as the user sees them, each with the workers that execute it (pumping up belongs to none). Like the
        // workers, the ingredients of a step added by hand and the automatic ones are two steps: only one is current.
        record StepPart(ProductionStep productionStep, boolean manual) {}
        Map<StepPart, List<AbstractProductionStepWorker>> workersByStepPart = this.productionStepWorkers.stream()
                .filter(x -> x.getProductionStep() != null)
                .collect(Collectors.groupingBy(x -> new StepPart(x.getProductionStep(), x instanceof ManualProductionStepWorker),
                        LinkedHashMap::new, Collectors.toList()));
        cocktailprogress.setSteps(workersByStepPart.entrySet().stream()
                .map(x -> toProgressStep(x.getKey().productionStep(), x.getValue())).toList());
        return cocktailprogress;
    }

    private CocktailProgressStep toProgressStep(ProductionStep productionStep, List<AbstractProductionStepWorker> workers) {
        CocktailProgressStep step = new CocktailProgressStep();
        if(productionStep instanceof WrittenInstructionProductionStep wIPStep) {
            step.setType(CocktailProgressStep.Type.WRITTEN_INSTRUCTION);
            step.setMessage(wIPStep.getMessage());
        } else {
            step.setType(CocktailProgressStep.Type.ADD_INGREDIENTS);
            List<ProductionStepIngredient> manualIngredients = workers.stream()
                    .filter(x -> x instanceof ManualProductionStepWorker)
                    .flatMap(x -> ((ManualProductionStepWorker) x).getIngredients().stream()).toList();
            // the automatic part: the ingredients of the step that are on a pump
            List<ProductionStepIngredient> automaticIngredients = !manualIngredients.isEmpty() ? List.of()
                    : ((AddIngredientsProductionStep) productionStep).getStepIngredients().stream()
                    .filter(x -> x.getAmount() >= 1 && pumpedAmountByIngredientId.containsKey(x.getIngredient().getId()))
                    .toList();
            step.setManualIngredients(manualIngredients);
            step.setAutomaticIngredients(automaticIngredients);
        }
        if(this.state == CocktailProgress.State.FINISHED || workers.stream().allMatch(AbstractProductionStepWorker::isFinished)) {
            step.setState(CocktailProgressStep.State.DONE);
        } else if(workers.contains(this.currentProductionStepWorker)) {
            step.setState(CocktailProgressStep.State.CURRENT);
        } else {
            step.setState(CocktailProgressStep.State.UPCOMING);
        }
        return step;
    }

    private int getProgressInPercent() {
        if(this.state == CocktailProgress.State.READY_TO_START) {
            return 0;
        }
        if(this.state == CocktailProgress.State.FINISHED) {
            return 100;
        }

        final long TIME_FOR_MANUAL_PROGRESS = TimeUnit.SECONDS.toMillis(15);
        long timeNeeded = 0;
        long timeElapsed = 0;
        for(AbstractProductionStepWorker worker : this.productionStepWorkers) {
            if(worker instanceof ManualProductionStepWorker || worker instanceof WrittenInstructionProductionStepWorker) {
                timeNeeded += TIME_FOR_MANUAL_PROGRESS;
                if(worker.isFinished()) {
                    timeElapsed += TIME_FOR_MANUAL_PROGRESS;
                }

            } else if (worker instanceof AbstractPumpingProductionStepWorker pumpingWorker) {
                timeNeeded += pumpingWorker.getRequiredPumpingTime();
                if(worker.isFinished()) {
                    timeElapsed += pumpingWorker.getRequiredPumpingTime();
                } else if (pumpingWorker.isStarted()) {
                    timeElapsed += Math.round((pumpingWorker.getProgress().getPercentCompleted() / 100d)
                            * pumpingWorker.getRequiredPumpingTime());
                }

            }  else {
                throw new IllegalStateException("Unknown worker type!");
            }
        }
        return Math.round((((float) timeElapsed) / timeNeeded) * 100);
    }

    public static Map<Ingredient, Integer> getNeededAmountNeededPerIngredient(FeasibleRecipe recipe) {
        return recipe.getFeasibleProductionSteps().stream()
                .filter(x -> x instanceof AddIngredientsProductionStep)
                .map(x -> (AddIngredientsProductionStep) x)
                .flatMap(x -> x.getStepIngredients().stream())
                .collect(Collectors.toMap(ProductionStepIngredient::getIngredient, ProductionStepIngredient::getAmount, Integer::sum));
    }
}
