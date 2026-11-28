package net.alex9849.cocktailpi.repository;

import net.alex9849.cocktailpi.model.pump.DcPump;
import net.alex9849.cocktailpi.model.recipe.Recipe;
import net.alex9849.cocktailpi.model.recipe.ingredient.*;
import net.alex9849.cocktailpi.model.recipe.productionstep.AddIngredientsProductionStep;
import net.alex9849.cocktailpi.model.recipe.productionstep.ProductionStepIngredient;
import net.alex9849.cocktailpi.service.IngredientService;
import net.alex9849.cocktailpi.service.RecipeService;
import net.alex9849.cocktailpi.service.UserService;
import net.alex9849.cocktailpi.service.pumps.PumpDataService;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static net.alex9849.cocktailpi.testsupport.TestData.stepIngredient;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * The recipe filters are implemented in SQL (incl. recursive ingredient group views), so they are tested against SQLite.
 */
@IntegrationTest
class RecipeRepositoryFilterIntegrationTest {
    @Autowired
    private RecipeRepository recipeRepository;
    @Autowired
    private RecipeService recipeService;
    @Autowired
    private IngredientService ingredientService;
    @Autowired
    private PumpDataService pumpDataService;
    @Autowired
    private UserService userService;

    private IngredientGroup rum;           // group with children
    private AutomatedIngredient whiteRum;  // child of rum, on a pump
    private ManualIngredient darkRum;      // child of rum, in the bar
    private AutomatedIngredient grenadine; // neither on a pump nor in the bar

    private long groupRecipe;          // uses the group "rum"
    private long barRecipe;            // uses dark rum (manual, in bar)
    private long missingRecipe;        // uses white rum + grenadine

    @BeforeEach
    void setUp() {
        String suffix = " " + UUID.randomUUID().toString().substring(0, 8);
        rum = new IngredientGroup();
        rum.setName("Rum" + suffix);
        rum = (IngredientGroup) ingredientService.createIngredient(rum);

        whiteRum = automated("White Rum" + suffix);
        whiteRum.setParentGroup(rum);
        whiteRum = (AutomatedIngredient) ingredientService.createIngredient(whiteRum);

        darkRum = new ManualIngredient();
        darkRum.setName("Dark Rum" + suffix);
        darkRum.setUnit(Ingredient.Unit.MILLILITER);
        darkRum.setParentGroup(rum);
        darkRum = (ManualIngredient) ingredientService.createIngredient(darkRum);
        ingredientService.setInBar(darkRum.getId(), true);

        grenadine = (AutomatedIngredient) ingredientService.createIngredient(automated("Grenadine" + suffix));

        DcPump pump = new DcPump();
        pump.setCurrentIngredient(whiteRum);
        pump.setFillingLevelInMl(500);
        pumpDataService.createPump(pump);

        groupRecipe = recipe("Group recipe" + suffix, rum);
        barRecipe = recipe("Bar recipe" + suffix, darkRum);
        missingRecipe = recipe("Missing recipe" + suffix, whiteRum, grenadine);
    }

    private static AutomatedIngredient automated(String name) {
        AutomatedIngredient ingredient = new AutomatedIngredient();
        ingredient.setName(name);
        ingredient.setBottleSize(700);
        ingredient.setPumpTimeMultiplier(1);
        return ingredient;
    }

    private long recipe(String name, Ingredient... ingredients) {
        List<ProductionStepIngredient> stepIngredients = new ArrayList<>(Arrays.stream(ingredients)
                .map(i -> stepIngredient(i, 40)).toList());
        AddIngredientsProductionStep step = new AddIngredientsProductionStep();
        step.setStepIngredients(stepIngredients);
        Recipe recipe = new Recipe();
        recipe.setName(name);
        recipe.setOwner(userService.getUsers().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase("admin")).findFirst().orElseThrow());
        recipe.setProductionSteps(new ArrayList<>(List.of(step)));
        recipe.setCategories(new ArrayList<>());
        return recipeService.createRecipe(recipe).getId();
    }

    @Test
    void fullyAutomaticRecipesOnlyUseIngredientsOnPumps() {
        assertThat(recipeRepository.getIdsOfFullyAutomaticallyFabricableRecipes())
                .contains(groupRecipe)          // the group can be replaced by the white rum on the pump
                .doesNotContain(barRecipe, missingRecipe);
    }

    @Test
    void recipesWithAllIngredientsInBarOrOnPumps() {
        assertThat(recipeRepository.getIdsOfRecipesWithAllIngredientsInBarOrOnPumps())
                .contains(groupRecipe, barRecipe)
                .doesNotContain(missingRecipe);
    }

    @Test
    void filteringByAGroupFindsRecipesUsingTheGroupOrAnyChild() {
        assertThat(recipeRepository.getIdsWithIngredients(rum.getId()))
                .contains(groupRecipe, barRecipe, missingRecipe);
    }

    @Test
    void filteringByMultipleIngredientsRequiresAllOfThem() {
        assertThat(recipeRepository.getIdsWithIngredients(rum.getId(), grenadine.getId()))
                .containsExactly(missingRecipe);
        assertThat(recipeRepository.getIdsWithIngredients(darkRum.getId()))
                .contains(barRecipe)
                .doesNotContain(groupRecipe, missingRecipe);
    }
}
