package net.alex9849.cocktailpi.testsupport;

import net.alex9849.cocktailpi.model.pump.DcPump;
import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.pump.StepperPump;
import net.alex9849.cocktailpi.model.pump.Valve;
import net.alex9849.cocktailpi.model.recipe.ingredient.*;
import net.alex9849.cocktailpi.model.recipe.productionstep.ProductionStepIngredient;
import net.alex9849.motorlib.motor.AcceleratingStepper;
import net.alex9849.motorlib.motor.StepperDriver;
import net.alex9849.motorlib.pin.IOutputPin;
import net.alex9849.motorlib.pin.PinState;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Factory methods for plain domain objects used in unit tests. Fields that the production code
 * lazily loads through {@code SpringUtility.getBean(..)} are pre-filled, so no Spring context is needed.
 */
public final class TestData {
    private static final AtomicLong IDS = new AtomicLong(1000);

    private TestData() {
    }

    public static long nextId() {
        return IDS.incrementAndGet();
    }

    public static AutomatedIngredient automated(String name) {
        AutomatedIngredient ingredient = new AutomatedIngredient();
        ingredient.setId(nextId());
        ingredient.setName(name);
        ingredient.setPumpTimeMultiplier(1);
        ingredient.setBottleSize(700);
        ingredient.setAlcoholContent(0);
        setOnPump(ingredient, false);
        return ingredient;
    }

    public static AutomatedIngredient setOnPump(AutomatedIngredient ingredient, boolean onPump) {
        ReflectionTestUtils.setField(ingredient, "isOnPump", onPump);
        return ingredient;
    }

    public static ManualIngredient manual(String name, Ingredient.Unit unit) {
        ManualIngredient ingredient = new ManualIngredient();
        ingredient.setId(nextId());
        ingredient.setName(name);
        ingredient.setUnit(unit);
        return ingredient;
    }

    public static IngredientGroup group(String name, Ingredient... children) {
        IngredientGroup group = new IngredientGroup();
        group.setId(nextId());
        group.setName(name);
        ReflectionTestUtils.setField(group, "children", new HashSet<>(Arrays.asList(children)));
        for (Ingredient child : children) {
            child.setParentGroup(group);
        }
        return group;
    }

    public static DcPump dcPump(AutomatedIngredient ingredient, int fillingLevelInMl, int timePerClInMs) {
        DcPump pump = new DcPump();
        initPump(pump, ingredient, fillingLevelInMl);
        pump.setTimePerClInMs(timePerClInMs);
        return pump;
    }

    public static Valve valve(AutomatedIngredient ingredient, int fillingLevelInMl) {
        Valve valve = new Valve();
        initPump(valve, ingredient, fillingLevelInMl);
        return valve;
    }

    /**
     * A stepper pump whose motor driver works on no-op pins instead of GPIOs.
     */
    public static StepperPump stepperPump(AutomatedIngredient ingredient, int fillingLevelInMl, int stepsPerCl,
                                          int maxStepsPerSecond, int acceleration) {
        StepperPump pump = new FakeStepperPump();
        initPump(pump, ingredient, fillingLevelInMl);
        pump.setStepsPerCl(stepsPerCl);
        pump.setMaxStepsPerSecond(maxStepsPerSecond);
        pump.setAcceleration(acceleration);
        return pump;
    }

    private static void initPump(Pump pump, AutomatedIngredient ingredient, int fillingLevelInMl) {
        pump.setId(nextId());
        pump.setName("Pump " + pump.getId());
        pump.setCurrentIngredient(ingredient);
        pump.setFillingLevelInMl(fillingLevelInMl);
        pump.setTubeCapacityInMl(5d);
        pump.setPumpedUp(true);
    }

    public static ProductionStepIngredient stepIngredient(Ingredient ingredient, int amount, boolean scale, boolean boostable) {
        ProductionStepIngredient psi = new ProductionStepIngredient();
        psi.setIngredient(ingredient);
        psi.setAmount(amount);
        psi.setScale(scale);
        psi.setBoostable(boostable);
        return psi;
    }

    public static ProductionStepIngredient stepIngredient(Ingredient ingredient, int amount) {
        return stepIngredient(ingredient, amount, true, false);
    }

    public static List<Pump> pumps(Pump... pumps) {
        return new java.util.ArrayList<>(Arrays.asList(pumps));
    }

    public static class FakeStepperPump extends StepperPump {
        @Override
        public boolean isCanPump() {
            return getStepsPerCl() != null && getMaxStepsPerSecond() != null && getAcceleration() != null;
        }

        @Override
        public AcceleratingStepper genMotorDriver() {
            AcceleratingStepper stepper = new AcceleratingStepper(new StepperDriver(new NoopPin(), new NoopPin(), new NoopPin()));
            stepper.setMaxSpeed(getMaxStepsPerSecond());
            stepper.setAcceleration(getAcceleration());
            return stepper;
        }
    }

    public static class NoopPin implements IOutputPin {
        private boolean high;

        @Override
        public void digitalWrite(PinState value) {
            high = value == PinState.HIGH;
        }

        @Override
        public boolean isHigh() {
            return high;
        }

        @Override
        public void digitalWriteAndWait(PinState state) {
            digitalWrite(state);
        }

        @Override
        public void setWaitAfterWriteTimeNs(long waitAfterWriteTimeNs) {
        }
    }
}
