package net.alex9849.cocktailpi.model.recipe;

import net.alex9849.cocktailpi.model.FeasibilityReport;
import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.recipe.ingredient.*;
import net.alex9849.cocktailpi.model.recipe.productionstep.AddIngredientsProductionStep;
import net.alex9849.cocktailpi.model.recipe.productionstep.ProductionStep;
import net.alex9849.cocktailpi.model.recipe.productionstep.ProductionStepIngredient;
import net.alex9849.cocktailpi.model.system.DispensingAreaState;
import net.alex9849.cocktailpi.service.GlassService;
import net.alex9849.cocktailpi.testsupport.SpringBeans;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;

import java.util.*;
import java.util.stream.Collectors;

import static net.alex9849.cocktailpi.testsupport.TestData.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;

class FeasibilityFactoryTest {
    private DispensingAreaState dispensingArea;

    @BeforeEach
    void setUp() {
        ApplicationContext context = SpringBeans.install();
        GlassService glassService = Mockito.mock(GlassService.class);
        dispensingArea = Mockito.mock(DispensingAreaState.class);
        when(glassService.getDispensingAreaState()).thenReturn(dispensingArea);
        SpringBeans.register(context, GlassService.class, glassService);
    }

    @AfterEach
    void tearDown() {
        SpringBeans.uninstall();
    }

    // ---------- helpers ----------

    private static AddIngredientsProductionStep step(ProductionStepIngredient... ingredients) {
        AddIngredientsProductionStep step = new AddIngredientsProductionStep();
        step.setStepIngredients(new ArrayList<>(List.of(ingredients)));
        return step;
    }

    private static Recipe recipe(ProductionStep... steps) {
        Recipe recipe = new Recipe();
        recipe.setId(nextId());
        recipe.setName("Recipe");
        recipe.setProductionSteps(new ArrayList<>(List.of(steps)));
        return recipe;
    }

    private static CocktailOrderConfiguration order(int amountInMl, int boost,
                                                    CocktailOrderConfiguration.Customisations.AdditionalIngredient... additional) {
        CocktailOrderConfiguration config = new CocktailOrderConfiguration();
        config.setAmountOrderedInMl(amountInMl);
        CocktailOrderConfiguration.Customisations customisations = new CocktailOrderConfiguration.Customisations();
        customisations.setBoost(boost);
        customisations.setAdditionalIngredients(new ArrayList<>(List.of(additional)));
        config.setCustomisations(customisations);
        return config;
    }

    private static CocktailOrderConfiguration.Customisations.AdditionalIngredient additional(AddableIngredient ingredient, int amount) {
        CocktailOrderConfiguration.Customisations.AdditionalIngredient ai = new CocktailOrderConfiguration.Customisations.AdditionalIngredient();
        ai.setIngredient(ingredient);
        ai.setAmount(amount);
        return ai;
    }

    private static Map<String, Integer> amountsByName(FeasibilityFactory factory) {
        Map<String, Integer> result = new LinkedHashMap<>();
        factory.getFeasibleRecipe().getFeasibleProductionSteps().stream()
                .filter(s -> s instanceof AddIngredientsProductionStep)
                .flatMap(s -> ((AddIngredientsProductionStep) s).getStepIngredients().stream())
                .forEach(psi -> result.merge(psi.getIngredient().getName(), psi.getAmount(), Integer::sum));
        return result;
    }

    private static Map<String, FeasibilityReport.RequiredIngredient> requiredByName(FeasibilityReport report) {
        return report.getRequiredIngredients().stream()
                .collect(Collectors.toMap(r -> r.getIngredient().getName(), r -> r));
    }

    // ---------- scaling & boost ----------

    @Test
    void scalableIngredientsAreScaledToTheOrderedAmount() {
        AutomatedIngredient vodka = automated("Vodka");
        AutomatedIngredient juice = automated("Juice");
        AutomatedIngredient syrup = automated("Syrup");
        Recipe recipe = recipe(step(
                stepIngredient(vodka, 40, true, false),
                stepIngredient(juice, 120, true, false),
                stepIngredient(syrup, 10, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(250, 100), List.of(
                dcPump(vodka, 700, 1000), dcPump(juice, 700, 1000), dcPump(syrup, 700, 1000)), null);

        assertThat(amountsByName(factory)).containsExactlyInAnyOrderEntriesOf(Map.of("Vodka", 60, "Juice", 180, "Syrup", 10));
        assertThat(factory.getFeasibilityReport().getTotalAmountInMl()).isEqualTo(250);
    }

    @Test
    void scalingRoundsDownSoTheGlassNeverOverflows() {
        AutomatedIngredient vodka = automated("Vodka");
        AutomatedIngredient juice = automated("Juice");
        Recipe recipe = recipe(step(stepIngredient(vodka, 40), stepIngredient(juice, 120)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(199, 100), List.of(), null);

        assertThat(factory.getFeasibilityReport().getTotalAmountInMl()).isBetween(199 - 2, 199);
    }

    @Test
    void boostIncreasesBoostableIngredientsButKeepsTheTotalAmount() {
        AutomatedIngredient vodka = automated("Vodka");
        AutomatedIngredient juice = automated("Juice");
        Recipe recipe = recipe(step(
                stepIngredient(vodka, 40, true, true),
                stepIngredient(juice, 120, true, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(240, 150), List.of(), null);

        // vodka boosted to 60 -> 60:120 scaled to 240 ml
        assertThat(amountsByName(factory)).containsExactlyInAnyOrderEntriesOf(Map.of("Vodka", 80, "Juice", 160));
    }

    @Test
    void boostOnANonBoostableRecipeIsRejected() {
        AutomatedIngredient juice = automated("Juice");
        Recipe recipe = recipe(step(stepIngredient(juice, 120, true, false)));

        assertThatThrownBy(() -> new FeasibilityFactory(recipe, order(200, 120), List.of(), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not boostable");
    }

    @Test
    void scaledIngredientsBecomeZeroIfUnscaledIngredientsAlreadyFillTheGlass() {
        AutomatedIngredient juice = automated("Juice");
        AutomatedIngredient syrup = automated("Syrup");
        Recipe recipe = recipe(step(stepIngredient(juice, 100, true, false), stepIngredient(syrup, 150, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(100, 100), List.of(), null);

        assertThat(amountsByName(factory)).containsEntry("Juice", 0).containsEntry("Syrup", 150);
    }

    @Test
    void nonLiquidIngredientsAreNeitherScaledNorCountedAsLiquid() {
        AutomatedIngredient juice = automated("Juice");
        ManualIngredient ice = manual("Ice", Ingredient.Unit.PIECE);
        ice.setInBar(true);
        Recipe recipe = recipe(step(stepIngredient(juice, 100), stepIngredient(ice, 3, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(200, 100), List.of(), null);

        assertThat(amountsByName(factory)).containsEntry("Juice", 200).containsEntry("Ice", 3);
        assertThat(factory.getFeasibilityReport().getTotalAmountInMl()).isEqualTo(200);
    }

    @Test
    void additionalIngredientsAreAddedUnscaledOnTopAsLastStep() {
        AutomatedIngredient juice = automated("Juice");
        AutomatedIngredient vodka = automated("Vodka");
        Recipe recipe = recipe(step(stepIngredient(juice, 100)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(200, 100, additional(vodka, 20)), List.of(), null);

        List<ProductionStep> steps = factory.getFeasibleRecipe().getFeasibleProductionSteps();
        assertThat(steps).hasSize(2);
        assertThat(((AddIngredientsProductionStep) steps.get(1)).getStepIngredients())
                .singleElement().satisfies(psi -> {
                    assertThat(psi.getIngredient()).isEqualTo(vodka);
                    assertThat(psi.getAmount()).isEqualTo(20);
                });
        assertThat(factory.getFeasibilityReport().getTotalAmountInMl()).isEqualTo(220);
    }

    @Test
    void duplicateIngredientsWithinAStepAreMerged() {
        AutomatedIngredient juice = automated("Juice");
        Recipe recipe = recipe(step(stepIngredient(juice, 50, false, false), stepIngredient(juice, 30, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(80, 100), List.of(), null);

        assertThat(((AddIngredientsProductionStep) factory.getFeasibleRecipe().getFeasibleProductionSteps().get(0))
                .getStepIngredients()).singleElement().satisfies(psi -> assertThat(psi.getAmount()).isEqualTo(80));
    }

    // ---------- ingredient group replacement ----------

    @Test
    void ingredientGroupIsReplacedWithTheUsersChoice() {
        AutomatedIngredient bacardi = automated("Bacardi");
        AutomatedIngredient havana = automated("Havana");
        IngredientGroup rum = group("Rum", bacardi, havana);
        Recipe recipe = recipe(step(stepIngredient(rum, 50, false, false)));
        CocktailOrderConfiguration config = order(50, 100);
        config.getProductionStepReplacements().put(rum.getId(), havana);

        FeasibilityFactory factory = new FeasibilityFactory(recipe, config, List.of(dcPump(havana, 500, 1000)), null);

        assertThat(amountsByName(factory)).containsOnlyKeys("Havana");
        assertThat(factory.getFeasibilityReport().getIngredientGroupReplacements()).singleElement()
                .satisfies(r -> assertThat(r.getSelectedReplacement()).isEqualTo(havana));
    }

    @Test
    void replacementThatIsNoChildOfTheGroupIsRejected() {
        AutomatedIngredient bacardi = automated("Bacardi");
        AutomatedIngredient vodka = automated("Vodka");
        IngredientGroup rum = group("Rum", bacardi);
        Recipe recipe = recipe(step(stepIngredient(rum, 50, false, false)));
        CocktailOrderConfiguration config = order(50, 100);
        config.getProductionStepReplacements().put(rum.getId(), vodka);

        assertThatThrownBy(() -> new FeasibilityFactory(recipe, config, List.of(), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("can't be replaced");
    }

    @Test
    void ingredientGroupIsAutomaticallyReplacedWithTheOnPumpChildWithTheMostLiquid() {
        AutomatedIngredient bacardi = setOnPump(automated("Bacardi"), true);
        AutomatedIngredient havana = setOnPump(automated("Havana"), true);
        ManualIngredient captain = manual("Captain", Ingredient.Unit.MILLILITER);
        captain.setInBar(true);
        IngredientGroup rum = group("Rum", bacardi, havana, captain);
        Recipe recipe = recipe(step(stepIngredient(rum, 50, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(50, 100),
                List.of(dcPump(bacardi, 100, 1000), dcPump(havana, 600, 1000)), null);

        assertThat(amountsByName(factory)).containsOnlyKeys("Havana");
    }

    @Test
    void ingredientGroupFallsBackToAChildInTheBar() {
        AutomatedIngredient bacardi = automated("Bacardi");
        ManualIngredient captain = manual("Captain", Ingredient.Unit.MILLILITER);
        captain.setInBar(true);
        IngredientGroup rum = group("Rum", bacardi, captain);
        Recipe recipe = recipe(step(stepIngredient(rum, 50, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(50, 100), List.of(), null);

        assertThat(amountsByName(factory)).containsOnlyKeys("Captain");
        assertThat(factory.getFeasibilityReport().isFeasible()).isTrue();
    }

    @Test
    void recipeIsNotFeasibleIfAGroupCantBeReplaced() {
        IngredientGroup rum = group("Rum", automated("Bacardi"));
        Recipe recipe = recipe(step(stepIngredient(rum, 50, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(50, 100), List.of(), null);

        assertThat(factory.getFeasibilityReport().isAllIngredientGroupsReplaced()).isFalse();
        assertThat(factory.getFeasibilityReport().isFeasible()).isFalse();
        assertThat(factory.getFeasibleRecipe()).isNull();
    }

    // ---------- required ingredients ----------

    @Test
    void missingAmountIsComputedOverAllPumpsWithTheIngredient() {
        AutomatedIngredient juice = automated("Juice");
        Recipe recipe = recipe(step(stepIngredient(juice, 200, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(200, 100),
                List.<Pump>of(dcPump(juice, 80, 1000), dcPump(juice, 70, 1000)), null);

        FeasibilityReport.RequiredIngredient required = requiredByName(factory.getFeasibilityReport()).get("Juice");
        assertThat(required.getAmountRequired()).isEqualTo(200);
        assertThat(required.getAmountMissing()).isEqualTo(50);
        assertThat(factory.getFeasibilityReport().isFeasible()).isFalse();
    }

    @Test
    void recipeIsFeasibleIfThePumpsHoldEnoughLiquid() {
        AutomatedIngredient juice = automated("Juice");
        Recipe recipe = recipe(step(stepIngredient(juice, 200, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(200, 100),
                List.<Pump>of(dcPump(juice, 150, 1000), dcPump(juice, 70, 1000)), null);

        assertThat(requiredByName(factory.getFeasibilityReport()).get("Juice").getAmountMissing()).isZero();
        assertThat(factory.getFeasibilityReport().isFeasible()).isTrue();
    }

    @Test
    void recipeIsNotFeasibleWithoutGlass() {
        when(dispensingArea.isAreaEmpty()).thenReturn(true);
        AutomatedIngredient juice = automated("Juice");
        Recipe recipe = recipe(step(stepIngredient(juice, 100, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(100, 100), List.of(dcPump(juice, 500, 1000)), null);

        assertThat(factory.getFeasibilityReport().isFailNoGlass()).isTrue();
        assertThat(factory.getFeasibilityReport().isFeasible()).isFalse();
    }

    // ---------- price ----------

    @Test
    void priceIsComputedFromBottlePriceAndBottleSize() {
        AutomatedIngredient vodka = automated("Vodka");
        vodka.setBottlePrice(14.0);
        vodka.setBottleSize(700);
        ManualIngredient lime = manual("Lime", Ingredient.Unit.PIECE);
        lime.setBottlePrice(0.25);
        lime.setInBar(true);
        Recipe recipe = recipe(step(stepIngredient(vodka, 50, false, false), stepIngredient(lime, 2, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(50, 100), List.of(), null);

        // 14.00 * 50 / 700 = 1.00, plus 2 * 0.25
        assertThat(factory.getFeasibilityReport().getTotalPrice()).isEqualTo(1.5);
    }

    @Test
    void priceIsUnknownIfAnIngredientHasNoPrice() {
        AutomatedIngredient vodka = automated("Vodka");
        vodka.setBottlePrice(14.0);
        AutomatedIngredient juice = automated("Juice");
        Recipe recipe = recipe(step(stepIngredient(vodka, 50, false, false), stepIngredient(juice, 100, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(150, 100), List.of(), null);

        assertThat(factory.getFeasibilityReport().getTotalPrice()).isNull();
    }

    /** Regression: bottle size 0 is allowed by the API and caused an ArithmeticException (division by zero). */
    @Test
    void priceIsUnknownIfTheBottleSizeIsZero() {
        AutomatedIngredient vodka = automated("Vodka");
        vodka.setBottlePrice(14.0);
        vodka.setBottleSize(0);
        Recipe recipe = recipe(step(stepIngredient(vodka, 50, false, false)));

        FeasibilityFactory factory = new FeasibilityFactory(recipe, order(50, 100), List.of(), null);

        assertThat(factory.getFeasibilityReport().getTotalPrice()).isNull();
    }
}
