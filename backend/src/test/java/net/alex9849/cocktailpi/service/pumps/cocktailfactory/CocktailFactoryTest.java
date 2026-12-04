package net.alex9849.cocktailpi.service.pumps.cocktailfactory;

import net.alex9849.cocktailpi.model.LoadCell;
import net.alex9849.cocktailpi.model.cocktail.CocktailProgress;
import net.alex9849.cocktailpi.model.cocktail.CocktailProgressStep;
import net.alex9849.cocktailpi.model.pump.DcPump;
import net.alex9849.cocktailpi.model.pump.LoadCellReader;
import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.pump.StepperPump;
import net.alex9849.cocktailpi.model.pump.Valve;
import net.alex9849.cocktailpi.model.recipe.FeasibleRecipe;
import net.alex9849.cocktailpi.model.recipe.Recipe;
import net.alex9849.cocktailpi.model.recipe.ingredient.AutomatedIngredient;
import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;
import net.alex9849.cocktailpi.model.recipe.productionstep.AddIngredientsProductionStep;
import net.alex9849.cocktailpi.model.recipe.productionstep.ProductionStep;
import net.alex9849.cocktailpi.model.recipe.productionstep.ProductionStepIngredient;
import net.alex9849.cocktailpi.model.recipe.productionstep.WrittenInstructionProductionStep;
import net.alex9849.cocktailpi.payload.dto.system.settings.LoadCellSettingsDto;
import net.alex9849.cocktailpi.service.LoadCellService;
import net.alex9849.cocktailpi.service.pumps.cocktailfactory.productionstepworker.*;
import net.alex9849.cocktailpi.testsupport.SpringBeans;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static net.alex9849.cocktailpi.testsupport.TestData.*;
import static org.assertj.core.api.Assertions.*;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

class CocktailFactoryTest {

    private ApplicationContext context;

    @BeforeEach
    void setUp() {
        context = SpringBeans.install(); // LoadCellService mock -> no load cell
    }

    @AfterEach
    void tearDown() {
        SpringBeans.uninstall();
    }

    private static AddIngredientsProductionStep step(ProductionStepIngredient... ingredients) {
        AddIngredientsProductionStep step = new AddIngredientsProductionStep();
        step.setStepIngredients(new ArrayList<>(List.of(ingredients)));
        return step;
    }

    private static WrittenInstructionProductionStep instruction(String message) {
        WrittenInstructionProductionStep step = new WrittenInstructionProductionStep();
        step.setMessage(message);
        return step;
    }

    private static FeasibleRecipe feasible(ProductionStep... steps) {
        Recipe recipe = new Recipe();
        recipe.setId(nextId());
        recipe.setName("Recipe");
        FeasibleRecipe feasibleRecipe = new FeasibleRecipe();
        feasibleRecipe.setRecipe(recipe);
        feasibleRecipe.setFeasibleProductionSteps(new ArrayList<>(List.of(steps)));
        return feasibleRecipe;
    }

    @SuppressWarnings("unchecked")
    private static List<AbstractProductionStepWorker> workers(CocktailFactory factory) {
        return (List<AbstractProductionStepWorker>) ReflectionTestUtils.getField(factory, "productionStepWorkers");
    }

    private static List<Class<?>> workerTypes(CocktailFactory factory) {
        return workers(factory).stream().<Class<?>>map(Object::getClass).toList();
    }

    @Test
    void createsOneWorkerPerStepTypeWithPumpUpFirst() {
        AutomatedIngredient vodka = automated("Vodka");
        AutomatedIngredient notOnPump = automated("Grenadine");
        DcPump pump = dcPump(vodka, 500, 1000);
        pump.setPumpedUp(false);

        CocktailFactory factory = new CocktailFactory(feasible(
                step(stepIngredient(vodka, 40), stepIngredient(notOnPump, 10)),
                instruction("Shake it"),
                step(stepIngredient(manual("Lime", Ingredient.Unit.PIECE), 1))),
                null, Set.of(pump), null);

        assertThat(workerTypes(factory)).containsExactly(
                PumpUpProductionStepWorker.class,
                ManualProductionStepWorker.class,     // Grenadine has no pump -> added manually
                AutomaticProductionStepWorker.class,
                WrittenInstructionProductionStepWorker.class,
                ManualProductionStepWorker.class);
        assertThat(factory.getCocktailprogress().getState()).isEqualTo(CocktailProgress.State.READY_TO_START);
        assertThat(factory.getCocktailprogress().getProgress()).isZero();
    }

    @Test
    void progressListsTheStepsWithAutomaticAndManualIngredients() {
        AutomatedIngredient vodka = automated("Vodka");
        AutomatedIngredient notOnPump = automated("Grenadine");
        DcPump pump = dcPump(vodka, 500, 1000);
        pump.setPumpedUp(false);

        CocktailFactory factory = new CocktailFactory(feasible(
                step(stepIngredient(vodka, 40), stepIngredient(notOnPump, 10)),
                instruction("Shake it"),
                step(stepIngredient(vodka, 0))),  // nothing to do -> not listed
                null, Set.of(pump), null);

        // the first step is split: first the ingredients added by hand, then the automatic ones
        List<CocktailProgressStep> steps = factory.getCocktailprogress().getSteps();
        assertThat(steps).extracting(CocktailProgressStep::getType).containsExactly(
                CocktailProgressStep.Type.ADD_INGREDIENTS, CocktailProgressStep.Type.ADD_INGREDIENTS,
                CocktailProgressStep.Type.WRITTEN_INSTRUCTION);
        assertThat(steps.get(0).getManualIngredients()).extracting(x -> x.getIngredient().getName()).containsExactly("Grenadine");
        assertThat(steps.get(0).getAutomaticIngredients()).isEmpty();
        assertThat(steps.get(1).getAutomaticIngredients()).extracting(x -> x.getIngredient().getName()).containsExactly("Vodka");
        assertThat(steps.get(1).getManualIngredients()).isEmpty();
        assertThat(steps.get(2).getMessage()).isEqualTo("Shake it");
        // the pump up worker is current and belongs to no step
        assertThat(steps).extracting(CocktailProgressStep::getState).containsOnly(CocktailProgressStep.State.UPCOMING);

        // the manual worker of the first step becomes current: only the part added by hand is current
        ReflectionTestUtils.setField(factory, "currentProductionStepWorker", workers(factory).get(1));
        assertThat(factory.getCocktailprogress().getSteps()).extracting(CocktailProgressStep::getState).containsExactly(
                CocktailProgressStep.State.CURRENT, CocktailProgressStep.State.UPCOMING, CocktailProgressStep.State.UPCOMING);

        // then the pumps: the part added by hand is done
        ReflectionTestUtils.setField(workers(factory).get(1), "finished", true);
        ReflectionTestUtils.setField(factory, "currentProductionStepWorker", workers(factory).get(2));
        assertThat(factory.getCocktailprogress().getSteps()).extracting(CocktailProgressStep::getState).containsExactly(
                CocktailProgressStep.State.DONE, CocktailProgressStep.State.CURRENT, CocktailProgressStep.State.UPCOMING);
    }

    @Test
    void ingredientsWithZeroAmountAreSkipped() {
        AutomatedIngredient juice = automated("Juice");
        DcPump pump = dcPump(juice, 500, 1000);

        CocktailFactory factory = new CocktailFactory(feasible(
                step(stepIngredient(juice, 0), stepIngredient(manual("Ice", Ingredient.Unit.PIECE), 0)),
                instruction("Serve")), null, Set.of(pump), null);

        assertThat(workerTypes(factory)).containsExactly(WrittenInstructionProductionStepWorker.class);
    }

    @Test
    void emptyRecipeIsRejected() {
        assertThatThrownBy(() -> new CocktailFactory(feasible(), null, Set.of(), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void fillingLevelsAreReservedOnCreationAndRestoredOnCancel() {
        AutomatedIngredient vodka = automated("Vodka");
        AutomatedIngredient lime = automated("Lime");
        AutomatedIngredient soda = automated("Soda");
        DcPump vodkaPump = dcPump(vodka, 500, 1075);        // odd timing -> ml <-> runtime rounding
        StepperPump limePump = stepperPump(lime, 300, 2000, 4000, 8000);
        Valve sodaValve = valve(soda, 1000);
        List<Pump> pumps = List.of(vodkaPump, limePump, sodaValve);

        CocktailFactory factory = new CocktailFactory(feasible(
                step(stepIngredient(vodka, 33), stepIngredient(lime, 17), stepIngredient(soda, 120))),
                null, new HashSet<>(pumps), null);

        assertThat(vodkaPump.getFillingLevelInMl()).isEqualTo(467);
        assertThat(limePump.getFillingLevelInMl()).isEqualTo(283);
        assertThat(sodaValve.getFillingLevelInMl()).isEqualTo(880);

        List<Set<Pump>> persisted = new ArrayList<>();
        ReflectionTestUtils.setField(factory, "onRequestPumpPersist", (java.util.function.Consumer<Set<Pump>>) persisted::add);
        factory.cancelCocktail(false);

        assertThat(vodkaPump.getFillingLevelInMl()).isEqualTo(500);
        assertThat(limePump.getFillingLevelInMl()).isEqualTo(300);
        assertThat(sodaValve.getFillingLevelInMl()).isEqualTo(1000);
        assertThat(persisted).singleElement().satisfies(p -> assertThat(p).containsAll(pumps));
        assertThat(factory.getCocktailprogress().getState()).isEqualTo(CocktailProgress.State.CANCELLED);
    }

    @Test
    void ingredientSpreadOverTwoPumpsUsesTheEmptierPumpFirst() {
        AutomatedIngredient juice = automated("Juice");
        DcPump almostEmpty = dcPump(juice, 50, 1000);
        DcPump full = dcPump(juice, 700, 1000);

        new CocktailFactory(feasible(step(stepIngredient(juice, 120))), null, Set.of(almostEmpty, full), null);

        assertThat(almostEmpty.getFillingLevelInMl()).isZero();
        assertThat(full.getFillingLevelInMl()).isEqualTo(630);
    }

    @Test
    void cancellingTwiceIsRejected() {
        CocktailFactory factory = new CocktailFactory(feasible(instruction("Shake")), null, Set.of(), null);
        factory.cancelCocktail(true);

        assertThat(factory.getCocktailprogress().getState()).isEqualTo(CocktailProgress.State.ERROR);
        assertThatThrownBy(() -> factory.cancelCocktail(false)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(factory::makeCocktail).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void manualStepsAreRunThroughUntilTheCocktailIsFinished() {
        CocktailFactory factory = new CocktailFactory(feasible(instruction("Shake"), instruction("Serve")),
                null, Set.of(), null);
        List<CocktailProgress> progress = new ArrayList<>();
        factory.subscribeProgress(progress::add);

        factory.continueProduction(); // ignored before the cocktail has been started
        assertThat(factory.getCocktailprogress().getState()).isEqualTo(CocktailProgress.State.READY_TO_START);
        factory.makeCocktail();
        CocktailProgress afterStart = factory.getCocktailprogress();
        assertThat(afterStart.getState()).isEqualTo(CocktailProgress.State.MANUAL_ACTION_REQUIRED);
        assertThat(afterStart.getWrittenInstruction()).isEqualTo("Shake");
        assertThat(afterStart.getProgress()).isZero();

        factory.continueProduction();
        assertThat(factory.getCocktailprogress().getWrittenInstruction()).isEqualTo("Serve");
        assertThat(factory.getCocktailprogress().getProgress()).isEqualTo(50);

        factory.continueProduction();
        assertThat(factory.isFinished()).isTrue();
        assertThat(factory.getCocktailprogress().getProgress()).isEqualTo(100);
        assertThat(progress).last().satisfies(p -> assertThat(p.getState()).isEqualTo(CocktailProgress.State.FINISHED));
        assertThatThrownBy(() -> factory.cancelCocktail(false)).isInstanceOf(IllegalStateException.class);
    }

    /**
     * Regression: between two steps the factory pauses for 300 ms. A cancellation during that pause made the
     * factory start the next (already cancelled) worker, which threw an IllegalStateException.
     */
    @Test
    void cancellingBetweenTwoStepsDoesNotStartTheNextStep() throws Exception {
        CocktailFactory factory = new CocktailFactory(feasible(instruction("Shake"), instruction("Serve")),
                null, Set.of(), null);
        factory.makeCocktail();
        List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());
        Thread finishingStep = new Thread(factory::continueProduction); // runs the 300 ms pause
        finishingStep.setUncaughtExceptionHandler((t, e) -> errors.add(e));

        finishingStep.start();
        Thread.sleep(100);
        factory.cancelCocktail(false);
        finishingStep.join(2000);

        assertThat(errors).isEmpty();
        assertThat(factory.getCocktailprogress().getState()).isEqualTo(CocktailProgress.State.CANCELLED);
        assertThat(workers(factory).get(1).isStarted()).isFalse();
    }

    /**
     * Regression: a continue that arrived during the 300 ms pause before a manual step was ignored,
     * so the order waited forever once the step had started.
     */
    @Test
    void continuingBetweenTwoStepsFinishesTheNextStepOnceItStarts() throws Exception {
        CocktailFactory factory = new CocktailFactory(feasible(instruction("Shake"), instruction("Serve")),
                null, Set.of(), null);
        factory.makeCocktail();
        Thread finishingStep = new Thread(factory::continueProduction); // runs the 300 ms pause

        finishingStep.start();
        Thread.sleep(100);
        assertThat(workers(factory).get(1).isStarted()).isFalse();
        factory.continueProduction();
        finishingStep.join(2000);

        assertThat(factory.isFinished()).isTrue();
    }

    /**
     * Regression: cancel() held the worker lock while waiting for the pumping thread, and that thread needed the
     * same lock to stop the pumps when it finished at that moment -> DELETE /api/cocktail/ hung forever.
     */
    @Test
    void cancellingWhileThePumpUpStepFinishesDoesNotDeadlock() {
        CocktailFactory factory = new CocktailFactory(feasible(instruction("Shake")), null, Set.of(), null);
        PumpUpProductionStepWorker worker = new PumpUpProductionStepWorker(factory, Set.of(), null, null);
        AtomicReference<Thread> canceller = new AtomicReference<>();
        CountDownLatch finishing = new CountDownLatch(1);
        // the pump up worker persists the pumps at the start of onFinish(): hold its thread there
        // until cancel() has taken the worker lock and waits for that thread
        ReflectionTestUtils.setField(factory, "onRequestPumpPersist", (Consumer<Set<Pump>>) pumps -> {
            finishing.countDown();
            while (canceller.get() == null || canceller.get().getState() != Thread.State.WAITING) {
                Thread.onSpinWait();
            }
        });

        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
            worker.start();
            finishing.await();
            Thread cancelling = new Thread(worker::cancel);
            cancelling.setDaemon(true);
            canceller.set(cancelling);
            cancelling.start();
            cancelling.join();
        });
        assertThat(worker.isCancelled()).isTrue();
        assertThat(worker.isFinished()).isFalse();
    }

    @Test
    void onlyFinishedManualStepsCountAsDispensedWhenCancelled() {
        Ingredient lime = manual("Lime", Ingredient.Unit.PIECE);
        Ingredient mint = manual("Mint", Ingredient.Unit.PIECE);
        CocktailFactory factory = new CocktailFactory(feasible(step(stepIngredient(lime, 2)), instruction("Muddle"),
                step(stepIngredient(mint, 5))), null, Set.of(), null);
        factory.makeCocktail();
        factory.continueProduction(); // lime added

        factory.cancelCocktail(false);

        assertThat(factory.getDispensedAmountByIngredientId()).containsOnly(Map.entry(lime.getId(), 2));
    }

    @Test
    void neededAmountIsSummedUpPerIngredientOverAllSteps() {
        AutomatedIngredient juice = automated("Juice");
        AutomatedIngredient vodka = automated("Vodka");

        Map<Ingredient, Integer> needed = CocktailFactory.getNeededAmountNeededPerIngredient(feasible(
                step(stepIngredient(juice, 100), stepIngredient(vodka, 40)),
                instruction("Shake"),
                step(stepIngredient(juice, 50))));

        assertThat(needed).containsOnly(Map.entry(juice, 150), Map.entry(vodka, 40));
    }

    @Test
    void pausesWhileTheGlassDoesNotFillAndContinuesOnceRefilled() {
        // a calibrated load cell under a glass that stays empty
        LoadCellReader reader = Mockito.mock(LoadCellReader.class);
        Mockito.when(reader.readCurrent(Mockito.anyInt())).thenReturn(CompletableFuture.completedFuture(0L));
        LoadCell loadCell = Mockito.mock(LoadCell.class);
        Mockito.when(loadCell.isCalibrated()).thenReturn(true);
        Mockito.when(loadCell.getLoadCellReader()).thenReturn(reader);
        LoadCellSettingsDto.Duplex.DispensingArea settings = new LoadCellSettingsDto.Duplex.DispensingArea();
        settings.setDetectEmptyContainers(true);
        LoadCellService loadCellService = Mockito.mock(LoadCellService.class);
        Mockito.when(loadCellService.getLoadCell()).thenReturn(loadCell);
        Mockito.when(loadCellService.getDispensingAreaSettings()).thenReturn(settings);
        SpringBeans.register(context, LoadCellService.class, loadCellService);
        AutomatedIngredient gin = automated("Gin");
        StepperPump pump = stepperPump(gin, 1000, 1000, 2000, 100000); // 20 ml/s, 25 s for 500 ml

        CocktailFactory factory = new CocktailFactory(feasible(step(stepIngredient(gin, 500))), null, Set.of(pump), null);
        factory.makeCocktail();
        try {
            AtomicLong stepsMade = new AtomicLong();
            await().atMost(Duration.ofSeconds(15)).pollInterval(Duration.ofMillis(5)).until(() -> {
                stepsMade.accumulateAndGet(pump.getMotorDriver().getCurrentPosition(), Math::max);
                return factory.getCocktailprogress().getState() == CocktailProgress.State.CONTAINER_EMPTY;
            });
            assertThat(factory.getCocktailprogress().getEmptyContainerIngredients()).containsExactly("Gin");
            // the pump stands still, released, and pumps the 5 ml tube and what it pumped dry on top of the 500 ml;
            // 100 steps per ml, about 6 s at 20 ml/s were pumped dry
            await().pollDelay(Duration.ofMillis(300)).until(() -> true);
            long position = pump.getMotorDriver().getCurrentPosition();
            await().pollDelay(Duration.ofMillis(300)).until(() -> true);
            assertThat(pump.getMotorDriver().getCurrentPosition()).isEqualTo(position);
            assertThat(pump.getMotorDriver().isEnabled()).isFalse();
            assertThat(stepsMade.get() + pump.getMotorDriver().distanceToGo()).isGreaterThan(50_000 + (5 + 50) * 100);

            factory.continueProduction();

            await().atMost(Duration.ofSeconds(2)).until(() -> factory.getCocktailprogress().getState() == CocktailProgress.State.RUNNING);
            await().atMost(Duration.ofSeconds(2)).until(() -> pump.getMotorDriver().getCurrentPosition() != 0);
        } finally {
            factory.cancelCocktail(false);
        }
    }

    @Test
    void aPumpFillingItsEmptyTubeAloneStopsOnceTheLiquidArrivesAndLearnsTheTubeCapacity() {
        AutomatedIngredient gin = automated("Gin");
        StepperPump pump = stepperPump(gin, 1000, 1000, 400, 100000); // 4 ml/s
        pump.setTubeCapacityInMl(10d);
        pump.setPumpedUp(false);
        // the tube really holds 8 ml: from then on the glass fills
        LoadCellReader reader = Mockito.mock(LoadCellReader.class);
        Mockito.when(reader.readCurrent(Mockito.anyInt())).thenAnswer(x -> CompletableFuture.completedFuture(
                Math.max(0, pump.getMotorDriver().getCurrentPosition() / 100 - 8)));
        LoadCell loadCell = Mockito.mock(LoadCell.class);
        Mockito.when(loadCell.isCalibrated()).thenReturn(true);
        Mockito.when(loadCell.getLoadCellReader()).thenReturn(reader);
        LoadCellSettingsDto.Duplex.DispensingArea settings = new LoadCellSettingsDto.Duplex.DispensingArea();
        settings.setLearnFlowRates(true);
        LoadCellService loadCellService = Mockito.mock(LoadCellService.class);
        Mockito.when(loadCellService.getLoadCell()).thenReturn(loadCell);
        Mockito.when(loadCellService.getDispensingAreaSettings()).thenReturn(settings);
        SpringBeans.register(context, LoadCellService.class, loadCellService);

        CocktailFactory factory = new CocktailFactory(feasible(step(stepIngredient(gin, 100))), null, Set.of(pump), null);
        factory.makeCocktail();
        try {
            await().atMost(Duration.ofSeconds(10)).until(pump::isPumpedUp);
            // stopped after about 11 ml instead of the 15 ml it could have pumped; a quarter of the way to 8 ml
            assertThat(pump.getMotorDriver().getCurrentPosition()).isLessThan(1300);
            assertThat(pump.getTubeCapacityInMl()).isCloseTo(9.5, within(0.2));
        } finally {
            factory.cancelCocktail(false);
        }
    }
}
