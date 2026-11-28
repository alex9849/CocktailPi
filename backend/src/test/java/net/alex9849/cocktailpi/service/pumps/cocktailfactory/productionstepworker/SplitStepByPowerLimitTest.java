package net.alex9849.cocktailpi.service.pumps.cocktailfactory.productionstepworker;

import net.alex9849.cocktailpi.model.pump.DcPump;
import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.recipe.ingredient.AutomatedIngredient;
import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;
import net.alex9849.cocktailpi.service.pumps.cocktailfactory.PumpPhase;
import net.alex9849.cocktailpi.service.pumps.cocktailfactory.PumpTimingStepCalculator;
import org.junit.jupiter.api.Test;

import java.util.*;

import static net.alex9849.cocktailpi.testsupport.TestData.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SplitStepByPowerLimitTest {
    private static final int MIN_PUMP_TIME = 500;
    private static final int MIN_BREAK_TIME = 300;

    private static DcPump pump(AutomatedIngredient ingredient, int fillingLevel, int power) {
        DcPump pump = dcPump(ingredient, fillingLevel, 1000); // 1000 ms per cl -> 100 ms per ml
        pump.setPowerConsumption(power);
        return pump;
    }

    private static List<PumpTimingStepCalculator> split(Set<Pump> pumps, Integer powerLimit, Object... ingredientAndAmount) {
        List<net.alex9849.cocktailpi.model.recipe.productionstep.ProductionStepIngredient> instructions = new ArrayList<>();
        for (int i = 0; i < ingredientAndAmount.length; i += 2) {
            instructions.add(stepIngredient((Ingredient) ingredientAndAmount[i], (Integer) ingredientAndAmount[i + 1]));
        }
        return AutomaticProductionStepWorker.splitStepByPowerLimit(pumps, instructions, MIN_PUMP_TIME, MIN_BREAK_TIME,
                new HashMap<>(), powerLimit);
    }

    /** ml dispensed per pump over all calculators (runtime / 100 ms per ml). */
    private static Map<Pump, Integer> mlPerPump(List<PumpTimingStepCalculator> calculators) {
        Map<Pump, Integer> result = new HashMap<>();
        for (PumpTimingStepCalculator calc : calculators) {
            for (PumpPhase phase : calc.getPumpPhases()) {
                result.merge(phase.getPump(), phase.runTime() / 100, Integer::sum);
            }
        }
        return result;
    }

    private static Set<Pump> pumpsUsedTogether(PumpTimingStepCalculator calc) {
        return calc.getUsedPumps();
    }

    @Test
    void withoutPowerLimitAllPumpsRunInOneStep() {
        AutomatedIngredient gin = automated("Gin");
        AutomatedIngredient tonic = automated("Tonic");
        DcPump ginPump = pump(gin, 500, 100);
        DcPump tonicPump = pump(tonic, 500, 100);

        List<PumpTimingStepCalculator> calculators = split(Set.of(ginPump, tonicPump), null, gin, 40, tonic, 100);

        assertThat(calculators).singleElement()
                .satisfies(c -> assertThat(pumpsUsedTogether(c)).containsExactlyInAnyOrder(ginPump, tonicPump));
    }

    @Test
    void pumpsThatFitIntoThePowerLimitRunTogether() {
        AutomatedIngredient gin = automated("Gin");
        AutomatedIngredient tonic = automated("Tonic");
        DcPump ginPump = pump(gin, 500, 100);
        DcPump tonicPump = pump(tonic, 500, 100);

        List<PumpTimingStepCalculator> calculators = split(Set.of(ginPump, tonicPump), 200, gin, 40, tonic, 100);

        assertThat(calculators).hasSize(1);
        assertThat(mlPerPump(calculators)).containsEntry(ginPump, 40).containsEntry(tonicPump, 100);
    }

    @Test
    void pumpsExceedingThePowerLimitRunInSeparateSteps() {
        AutomatedIngredient gin = automated("Gin");
        AutomatedIngredient tonic = automated("Tonic");
        DcPump ginPump = pump(gin, 500, 100);
        DcPump tonicPump = pump(tonic, 500, 100);

        List<PumpTimingStepCalculator> calculators = split(Set.of(ginPump, tonicPump), 150, gin, 40, tonic, 100);

        assertThat(calculators).hasSize(2);
        assertThat(calculators).allSatisfy(c -> assertThat(pumpsUsedTogether(c)).hasSize(1));
        assertThat(mlPerPump(calculators)).containsEntry(ginPump, 40).containsEntry(tonicPump, 100);
    }

    /**
     * Regression: an ingredient that is spread over two pumps which end up in different power groups was
     * requested with its full amount in the second group again.
     */
    @Test
    void ingredientSplitOverPowerGroupsIsDispensedExactlyOnce() {
        AutomatedIngredient juice = automated("Juice");
        DcPump first = pump(juice, 60, 100);
        DcPump second = pump(juice, 60, 100);

        List<PumpTimingStepCalculator> calculators = split(Set.of(first, second), 150, juice, 100);

        assertThat(calculators).hasSize(2);
        Map<Pump, Integer> ml = mlPerPump(calculators);
        assertThat(ml.values().stream().mapToInt(Integer::intValue).sum()).isEqualTo(100);
        assertThat(ml.values()).containsExactlyInAnyOrder(60, 40);
    }

    @Test
    void remainingFillingLevelsAreChainedThroughTheSteps() {
        AutomatedIngredient juice = automated("Juice");
        DcPump first = pump(juice, 60, 100);
        DcPump second = pump(juice, 60, 100);

        List<PumpTimingStepCalculator> calculators = split(Set.of(first, second), 150, juice, 100);

        Map<Pump, Integer> remaining = calculators.get(calculators.size() - 1).getRemainingFillingLevelByPump();
        assertThat(remaining.get(first) + remaining.get(second)).isEqualTo(20);
    }

    @Test
    void ingredientsThatCanOnlyBeAddedManuallyAreRejected() {
        Ingredient ice = manual("Ice", Ingredient.Unit.PIECE);

        assertThatThrownBy(() -> split(Set.of(), null, ice, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("manually");
    }

    @Test
    void ingredientsWithoutPumpAreRejected() {
        AutomatedIngredient gin = automated("Gin");

        assertThatThrownBy(() -> split(Set.of(), null, gin, 40))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not assigned to pumps");
    }
}
