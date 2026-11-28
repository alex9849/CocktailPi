package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.recipe.Recipe;
import net.alex9849.cocktailpi.model.recipe.ingredient.AutomatedIngredient;
import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;
import net.alex9849.cocktailpi.model.recipe.ingredient.IngredientGroup;
import net.alex9849.cocktailpi.model.recipe.productionstep.AddIngredientsProductionStep;
import net.alex9849.cocktailpi.model.transfer.ImportConfirmRequest;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.payload.request.ExportRequest;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static net.alex9849.cocktailpi.testsupport.TestData.stepIngredient;
import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
class TransferServiceImportIntegrationTest {
    @Autowired
    private TransferService transferService;
    @Autowired
    private IngredientService ingredientService;
    @Autowired
    private RecipeService recipeService;
    @Autowired
    private UserService userService;

    private User admin() {
        return userService.getUsers().stream().filter(u -> u.getUsername().equalsIgnoreCase("admin")).findFirst().orElseThrow();
    }

    private Recipe createRecipe(String name, Ingredient ingredient) {
        AddIngredientsProductionStep step = new AddIngredientsProductionStep();
        step.setStepIngredients(new ArrayList<>(List.of(stepIngredient(ingredient, 40))));
        Recipe recipe = new Recipe();
        recipe.setName(name);
        recipe.setOwner(admin());
        recipe.setProductionSteps(new ArrayList<>(List.of(step)));
        recipe.setCategories(new ArrayList<>());
        return recipeService.createRecipe(recipe);
    }

    private static ImportConfirmRequest importEverything(ImportConfirmRequest.DuplicateMode mode) {
        ImportConfirmRequest request = new ImportConfirmRequest();
        ReflectionTestUtils.setField(request, "importAllRecipes", true);
        ReflectionTestUtils.setField(request, "importRecipeIds", List.of());
        ReflectionTestUtils.setField(request, "importAllCollections", true);
        ReflectionTestUtils.setField(request, "importCollectionIds", List.of());
        ReflectionTestUtils.setField(request, "importAllGlasses", true);
        ReflectionTestUtils.setField(request, "importAllCategories", true);
        ReflectionTestUtils.setField(request, "duplicateMode", mode);
        return request;
    }

    /**
     * Regression: the parent group of imported ingredients was not mapped to the ids of the target database.
     * The imported ingredient ended up in a wrong group (or the import failed).
     */
    @Test
    void importedIngredientsAreAssignedToTheImportedParentGroup() throws Exception {
        IngredientGroup group = new IngredientGroup();
        group.setName("Import Group");
        group = (IngredientGroup) ingredientService.createIngredient(group);
        AutomatedIngredient child = new AutomatedIngredient();
        child.setName("Import Child");
        child.setAlcoholContent(40);
        child.setBottleSize(700);
        child.setPumpTimeMultiplier(1);
        child.setParentGroup(group);
        child = (AutomatedIngredient) ingredientService.createIngredient(child);
        Recipe recipe = createRecipe("Import Recipe", child);

        ExportRequest exportRequest = new ExportRequest();
        exportRequest.setExportAllRecipes(false);
        exportRequest.setExportRecipeIds(List.of(recipe.getId()));
        exportRequest.setExportAllCollections(false);
        exportRequest.setExportCollectionIds(List.of());
        byte[] export = transferService.generateExport(exportRequest);

        // Simulate a different database: the exported ids now belong to other ingredients
        group.setName("Import Group (local)");
        ingredientService.updateIngredient(group);
        child.setName("Import Child (local)");
        ingredientService.updateIngredient(child);
        recipe.setName("Import Recipe (local)");
        recipeService.updateRecipe(recipe);

        long importId = transferService.newImport(new MockMultipartFile("file", "export.zip", "application/zip", export));
        transferService.confirmImport(importId, admin(), importEverything(ImportConfirmRequest.DuplicateMode.SKIP));

        Ingredient importedGroup = ingredientService.getByName("Import Group");
        Ingredient importedChild = ingredientService.getByName("Import Child");
        assertThat(importedGroup).isNotNull();
        assertThat(importedChild).isNotNull();
        assertThat(importedGroup.getId()).isNotEqualTo(group.getId());
        assertThat(importedChild.getParentGroupId()).isEqualTo(importedGroup.getId());
        assertThat(recipeService.getRecipeByName("Import Recipe")).singleElement()
                .satisfies(r -> assertThat(((AddIngredientsProductionStep) r.getProductionSteps().get(0))
                        .getStepIngredients().get(0).getIngredient().getId()).isEqualTo(importedChild.getId()));
    }
}
