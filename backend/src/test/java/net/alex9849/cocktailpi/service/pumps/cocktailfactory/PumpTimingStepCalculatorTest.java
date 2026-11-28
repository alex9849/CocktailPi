package net.alex9849.cocktailpi.service.pumps.cocktailfactory;

import net.alex9849.cocktailpi.model.pump.DcPump;
import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.pump.StepperPump;
import net.alex9849.cocktailpi.model.pump.Valve;
import net.alex9849.cocktailpi.model.recipe.ingredient.AutomatedIngredient;
import net.alex9849.cocktailpi.service.pumps.cocktailfactory.productionstepworker.PumpStepIngredient;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.Collectors;

import static net.alex9849.cocktailpi.testsupport.TestData.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PumpTimingStepCalculatorTest {
    private static final int MIN_PUMP_TIME = 500;
    private static final int MIN_BREAK_TIME = 300;

    private static PumpTimingStepCalculator calculator(PumpStepIngredient... ingredients) {
        return new PumpTimingStepCalculator(new HashSet<>(List.of(ingredients)), MIN_PUMP_TIME, MIN_BREAK_TIME, new HashMap<>());
    }

    private static List<PumpPhase> phasesOf(PumpTimingStepCalculator calc, DcPump pump) {
        return calc.getPumpPhases().stream()
                .filter(p -> p.getPump() == pump)
                .sorted(Comparator.comparingInt(PumpPhase::getStartTime))
                .collect(Collectors.toList());
    }

    private static int totalRunTime(List<PumpPhase> phases) {
        return phases.stream().mapToInt(PumpPhase::runTime).sum();
    }

    @Test
    void singleDcPumpRunsContinuouslyForTheConvertedTime() {
        AutomatedIngredient vodka = automated("Vodka");
        DcPump pump = dcPump(vodka, 500, 1000); // 1000 ms per cl

        PumpTimingStepCalculator calc = calculator(new PumpStepIngredient(vodka, 50, pumps(pump)));

        assertThat(calc.getPumpPhases()).singleElement().satisfies(phase -> {
            assertThat(phase.getStartTime()).isZero();
            assertThat(phase.getStopTime()).isEqualTo(5000);
        });
        assertThat(calc.getRemainingFillingLevelByPump()).containsEntry(pump, 450);
    }

    @Test
    void pumpTimeMultiplierOfTheIngredientIsApplied() {
        AutomatedIngredient syrup = automated("Syrup");
        syrup.setPumpTimeMultiplier(1.5);
        DcPump pump = dcPump(syrup, 500, 1000);

        PumpTimingStepCalculator calc = calculator(new PumpStepIngredient(syrup, 20, pumps(pump)));

        assertThat(totalRunTime(phasesOf(calc, pump))).isEqualTo(3000);
    }

    @Test
    void ingredientIsTakenFromThePumpWithTheLowestFillingLevelFirst() {
        AutomatedIngredient rum = automated("Rum");
        DcPump almostEmpty = dcPump(rum, 30, 1000);
        DcPump full = dcPump(rum, 700, 1000);

        PumpTimingStepCalculator calc = calculator(new PumpStepIngredient(rum, 50, pumps(full, almostEmpty)));

        assertThat(calc.getRemainingFillingLevelByPump())
                .containsEntry(almostEmpty, 0)
                .containsEntry(full, 680);
        assertThat(totalRunTime(phasesOf(calc, almostEmpty))).isEqualTo(3000);
        assertThat(totalRunTime(phasesOf(calc, full))).isEqualTo(2000);
    }

    @Test
    void emptyPumpsAreSkipped() {
        AutomatedIngredient gin = automated("Gin");
        DcPump empty = dcPump(gin, 0, 1000);
        DcPump filled = dcPump(gin, 200, 1000);

        PumpTimingStepCalculator calc = calculator(new PumpStepIngredient(gin, 40, pumps(empty, filled)));

        assertThat(calc.getUsedPumps()).containsExactly(filled);
    }

    @Test
    void throwsIfThereIsNotEnoughLiquidLeft() {
        AutomatedIngredient gin = automated("Gin");
        DcPump pump = dcPump(gin, 30, 1000);

        assertThatThrownBy(() -> calculator(new PumpStepIngredient(gin, 40, pumps(pump))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Not enough liquid left");
    }

    @Test
    void alreadyConsumedFillingLevelsFromEarlierStepsAreRespected() {
        AutomatedIngredient gin = automated("Gin");
        DcPump pump = dcPump(gin, 100, 1000);
        Map<Pump, Integer> remaining = new HashMap<>(Map.of(pump, 20));

        assertThatThrownBy(() -> new PumpTimingStepCalculator(Set.of(new PumpStepIngredient(gin, 40, pumps(pump))),
                MIN_PUMP_TIME, MIN_BREAK_TIME, remaining))
                .hasMessageContaining("Not enough liquid left");
    }

    /**
     * "Virtual stirring": the pump with the longest runtime runs continuously, all other dc pumps are split
     * into multiple phases that are spread over the runtime of the longest pump.
     */
    @Test
    void shorterPumpsAreSpreadOverTheRuntimeOfTheLongestPump() {
        AutomatedIngredient juice = automated("Juice");
        AutomatedIngredient vodka = automated("Vodka");
        DcPump juicePump = dcPump(juice, 1000, 1000);
        DcPump vodkaPump = dcPump(vodka, 1000, 1000);

        PumpTimingStepCalculator calc = calculator(
                new PumpStepIngredient(juice, 100, pumps(juicePump)),  // 10 s
                new PumpStepIngredient(vodka, 20, pumps(vodkaPump)));  // 2 s

        List<PumpPhase> juicePhases = phasesOf(calc, juicePump);
        List<PumpPhase> vodkaPhases = phasesOf(calc, vodkaPump);

        assertThat(juicePhases).singleElement().satisfies(p -> {
            assertThat(p.getStartTime()).isZero();
            assertThat(p.getStopTime()).isEqualTo(10_000);
        });
        assertThat(vodkaPhases).hasSize(4); // 2000 ms / 500 ms minimal pump time
        assertThat(totalRunTime(vodkaPhases)).isEqualTo(2000);
        assertPhasesInsideAndSeparated(vodkaPhases, 10_000);
    }

    @Test
    void phasesWithTooShortBreaksAreMerged() {
        AutomatedIngredient juice = automated("Juice");
        AutomatedIngredient vodka = automated("Vodka");
        DcPump juicePump = dcPump(juice, 1000, 1000);
        DcPump vodkaPump = dcPump(vodka, 1000, 1000);

        // 4000 ms vs 3000 ms: 6 starts, the breaks (1000 / 7 ms) are shorter than the minimal break time
        PumpTimingStepCalculator calc = calculator(
                new PumpStepIngredient(juice, 40, pumps(juicePump)),
                new PumpStepIngredient(vodka, 30, pumps(vodkaPump)));

        List<PumpPhase> vodkaPhases = phasesOf(calc, vodkaPump);
        assertThat(vodkaPhases).hasSizeLessThan(6);
        assertThat(totalRunTime(vodkaPhases)).isEqualTo(3000);
        assertPhasesInsideAndSeparated(vodkaPhases, 4000);
    }

    @Test
    void runtimeIsNotLostWhenTheRuntimeIsNoMultipleOfTheMinimalPumpTime() {
        AutomatedIngredient juice = automated("Juice");
        AutomatedIngredient vodka = automated("Vodka");
        DcPump juicePump = dcPump(juice, 1000, 1000);
        DcPump vodkaPump = dcPump(vodka, 1000, 1075); // 21 cl -> 2257 ms

        PumpTimingStepCalculator calc = calculator(
                new PumpStepIngredient(juice, 100, pumps(juicePump)),
                new PumpStepIngredient(vodka, 21, pumps(vodkaPump)));

        List<PumpPhase> vodkaPhases = phasesOf(calc, vodkaPump);
        assertThat(totalRunTime(vodkaPhases)).isEqualTo(vodkaPump.getConvertMlToRuntime(21));
        assertPhasesInsideAndSeparated(vodkaPhases, 10_000);
    }

    @Test
    void valvesAreDispensedByWeight() {
        AutomatedIngredient soda = automated("Soda");
        Valve valve = valve(soda, 1000);

        PumpTimingStepCalculator calc = calculator(new PumpStepIngredient(soda, 120, pumps(valve)));

        assertThat(calc.getValvesToRequestedGrams()).containsExactly(Map.entry(valve, 120L));
        assertThat(calc.getPumpPhases()).isEmpty();
    }

    @Test
    void steppersGetStepsAndDcPumpsAreSpreadOverTheStepperRuntime() {
        AutomatedIngredient lime = automated("Lime");
        AutomatedIngredient vodka = automated("Vodka");
        StepperPump stepper = stepperPump(lime, 500, 2000, 1000, 2000); // 2000 steps per cl, slow
        DcPump vodkaPump = dcPump(vodka, 1000, 500);

        PumpTimingStepCalculator calc = calculator(
                new PumpStepIngredient(lime, 30, pumps(stepper)),     // 6000 steps -> > 6 s
                new PumpStepIngredient(vodka, 40, pumps(vodkaPump))); // 2 s

        assertThat(calc.getSteppersToComplete()).containsExactly(Map.entry(stepper, 6000L));
        List<PumpPhase> vodkaPhases = phasesOf(calc, vodkaPump);
        assertThat(vodkaPhases).hasSizeGreaterThan(1);
        assertThat(vodkaPhases.get(0).getStartTime()).isPositive();
        assertThat(totalRunTime(vodkaPhases)).isEqualTo(2000);
    }

    @Test
    void rejectsInvalidArguments() {
        AutomatedIngredient gin = automated("Gin");
        Set<PumpStepIngredient> ingredients = Set.of(new PumpStepIngredient(gin, 10, pumps(dcPump(gin, 100, 1000))));

        assertThatThrownBy(() -> new PumpTimingStepCalculator(ingredients, 0, MIN_BREAK_TIME, new HashMap<>()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PumpTimingStepCalculator(ingredients, MIN_PUMP_TIME, 0, new HashMap<>()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PumpTimingStepCalculator(Set.of(), MIN_PUMP_TIME, MIN_BREAK_TIME, new HashMap<>()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static void assertPhasesInsideAndSeparated(List<PumpPhase> phases, int longestRunTime) {
        for (int i = 0; i < phases.size(); i++) {
            PumpPhase phase = phases.get(i);
            assertThat(phase.getStartTime()).isGreaterThanOrEqualTo(0);
            assertThat(phase.getStopTime()).isLessThanOrEqualTo(longestRunTime);
            if (i > 0) {
                assertThat(phase.getStartTime() - phases.get(i - 1).getStopTime())
                        .as("break between phase %d and %d", i - 1, i)
                        .isGreaterThanOrEqualTo(MIN_BREAK_TIME);
            }
        }
    }
}
