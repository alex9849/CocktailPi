package net.alex9849.cocktailpi.service.shoppingadvisor;

import net.alex9849.cocktailpi.payload.dto.shoppingadvisor.ShoppingAdvisorDto.Request;
import net.alex9849.cocktailpi.payload.dto.shoppingadvisor.ShoppingAdvisorDto.Response.*;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData.Ingredient;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData.Recipe;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData.Status;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData.Type;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class ShoppingAdvisorServiceTest {
    private final ShoppingAdvisorService service = new ShoppingAdvisorService();
    private final Map<Long, Ingredient> ingredients = new HashMap<>();
    private final Map<Long, List<Long>> leaves = new HashMap<>();
    private final Map<Long, Long> parents = new HashMap<>();
    private final List<Recipe> recipes = new ArrayList<>();
    private final Set<Long> onPumps = new HashSet<>();

    private long ingredient(String name, Type type, boolean inBar, Long parent) {
        long id = ingredients.size() + 1;
        ingredients.put(id, new Ingredient(id, name, type, inBar, null));
        if (parent != null) {
            parents.put(id, parent);
        }
        for (Long group = type == Type.GROUP ? null : id; group != null; group = parents.get(group)) {
            leaves.computeIfAbsent(group, k -> new ArrayList<>()).add(id);
        }
        return id;
    }

    private long automated(String name, boolean inBar) {
        return ingredient(name, Type.AUTOMATED, inBar, null);
    }

    private long recipe(String name, Long... ingredientIds) {
        long id = 100 + recipes.size();
        recipes.add(new Recipe(id, name, List.of(ingredientIds), List.of(), List.of()));
        return id;
    }

    private ShoppingAdvisorData data() {
        return new ShoppingAdvisorData(ingredients, leaves, recipes, onPumps);
    }

    private Shopping shopping(int count, Long... excluded) {
        return service.shopping(data(), new Request.Shopping(count, null, null, List.of(excluded)));
    }

    private static List<Long> ids(List<RecipeRef> refs) {
        return refs.stream().map(RecipeRef::getId).toList();
    }

    @Test
    void purchasesBuildOnEachOther() {
        long gin = automated("Gin", true);
        long tonic = automated("Tonic", false);
        long lime = automated("Lime", false);
        long soda = automated("Soda", false);
        long ginTonic = recipe("Gin Tonic", gin, tonic);
        long ginTonicLime = recipe("Gin Tonic Lime", gin, tonic, lime);
        long limeSoda = recipe("Lime Soda", lime, soda);

        Shopping result = shopping(3);

        assertThat(result.isOptimal()).isTrue();
        assertThat(result.getMakeableBefore()).isZero();
        assertThat(result.getMakeableAfter()).isEqualTo(3);
        // tonic alone helps, lime only after tonic, soda only after lime
        assertThat(result.getSteps()).extracting(s -> s.getItems().get(0).getId()).containsExactly(tonic, lime, soda);
        assertThat(result.getSteps()).extracting(s -> ids(s.getRecipes()))
                .containsExactly(List.of(ginTonic), List.of(ginTonicLime), List.of(limeSoda));
    }

    @Test
    void ingredientsThatOnlyHelpTogetherAreOnePurchase() {
        long rum = automated("Rum", false);
        long cola = automated("Cola", false);
        recipe("Cuba Libre", rum, cola);
        recipe("Rum Cola Light", rum, cola);

        Shopping result = shopping(2);

        assertThat(result.getSteps()).hasSize(1);
        assertThat(result.getSteps().get(0).getItems()).extracting(ShoppingItem::getId).containsExactlyInAnyOrder(rum, cola);
        assertThat(result.getSteps().get(0).getRecipes()).hasSize(2);
    }

    @Test
    void ingredientOnAPumpCountsAsAvailableEverywhere() {
        long vodka = automated("Vodka", false);
        long juice = automated("Juice", false);
        long lime = ingredient("Lime", Type.MANUAL, true, null);
        onPumps.add(vodka);
        long screwdriver = recipe("Screwdriver", vodka, juice, lime);
        long vodkaLime = recipe("Vodka Lime", vodka, lime);
        long vodkaJuice = recipe("Vodka Juice", vodka, juice);

        Shopping shopping = shopping(1);
        assertThat(shopping.getMakeableBefore()).isEqualTo(1);
        assertThat(shopping.getMakeableAfter()).isEqualTo(3);
        assertThat(shopping.getSteps()).extracting(s -> s.getItems().get(0).getId()).containsExactly(juice);

        PumpPlan plan = service.planPumps(data(), new Request.PumpPlan(1, true, null, null));
        assertThat(plan.getRecipes()).extracting(PlannedRecipe::getOutcome)
                .containsExactly(Outcome.UNREACHABLE, Outcome.ALREADY, Outcome.UNREACHABLE);

        Analysis analysis = service.analyse(data(), new Request.Analysis(List.of(screwdriver, vodkaLime, vodkaJuice)));
        assertThat(analysis.getRecipes()).extracting(RecipeStatus::getMissingIngredientIds)
                .containsExactly(List.of(juice), List.of(), List.of(juice));
        assertThat(analysis.getIngredients()).filteredOn(i -> i.getId() == vodka).extracting(IngredientUsage::getStatus)
                .containsExactly(Status.ON_PUMP);
        assertThat(analysis.getPumpsNeeded()).extracting(IngredientRef::getId).containsExactly(vodka, juice);
    }

    @Test
    void excludedIngredientsAndGroupsAreNotSuggested() {
        long gin = automated("Gin", true);
        long tonic = automated("Tonic", false);
        long rum = ingredient("Rum", Type.GROUP, false, null);
        long whiteRum = ingredient("White Rum", Type.AUTOMATED, false, rum);
        long darkRum = ingredient("Dark Rum", Type.AUTOMATED, false, rum);
        recipe("Gin Tonic", gin, tonic);
        recipe("Rum Shot", rum);
        recipe("Rum Tonic", rum, tonic);

        assertThat(shopping(2).getSteps()).flatExtracting(ShoppingStep::getItems).extracting(ShoppingItem::getId)
                .containsExactlyInAnyOrder(tonic, whiteRum);
        assertThat(shopping(2, whiteRum).getSteps()).flatExtracting(ShoppingStep::getItems).extracting(ShoppingItem::getId)
                .containsExactlyInAnyOrder(tonic, darkRum);

        Shopping withoutRum = shopping(2, rum);
        assertThat(withoutRum.getSteps()).flatExtracting(ShoppingStep::getItems).extracting(ShoppingItem::getId)
                .containsExactly(tonic);
        assertThat(withoutRum.getUnusedCount()).isEqualTo(1);
    }

    @Test
    void productNeededOnlyAsGroupIsNamedByTheGroup() {
        long rum = ingredient("Rum", Type.GROUP, false, null);
        long darkRum = ingredient("Dark Rum", Type.AUTOMATED, false, rum);
        recipe("Rum Shot", rum);

        ShoppingItem item = shopping(1).getSteps().get(0).getItems().get(0);

        assertThat(item.getId()).isEqualTo(darkRum);
        assertThat(item.getGroup()).isEqualTo(new GroupRef(rum, "Rum"));
    }

    @Test
    void pumpPlanKeepsConnectedIngredientsAndAddsByHandFromTheBar() {
        long vodka = automated("Vodka", false);
        long gin = automated("Gin", true);
        long tonic = automated("Tonic", false);
        long lime = ingredient("Lime", Type.MANUAL, true, null);
        long mint = ingredient("Mint", Type.MANUAL, false, null);
        onPumps.add(vodka);
        recipe("Vodka Lime", vodka, lime);
        recipe("Gin Lime", gin, lime);
        recipe("Gin Tonic", gin, tonic);
        recipe("Vodka Mint", vodka, mint);

        PumpPlan owned = service.planPumps(data(), new Request.PumpPlan(1, true, null, null));
        assertThat(owned.getSuggestion()).extracting(PumpIngredient::getId, PumpIngredient::getSource)
                .containsExactly(tuple(gin, Source.IN_BAR));
        assertThat(owned.getRecipes()).extracting(PlannedRecipe::getOutcome).containsExactly(Outcome.ALREADY, Outcome.NEW,
                Outcome.UNREACHABLE, Outcome.UNREACHABLE);

        PumpPlan buyingOne = service.planPumps(data(), new Request.PumpPlan(1, false, null, null));
        assertThat(buyingOne.getSuggestion()).extracting(PumpIngredient::getId).containsExactly(gin);
        assertThat(buyingOne.getRecipes()).extracting(PlannedRecipe::getOutcome).containsExactly(Outcome.ALREADY,
                Outcome.NEW, Outcome.MORE_PUMPS, Outcome.UNREACHABLE);

        PumpPlan buyingTwo = service.planPumps(data(), new Request.PumpPlan(2, false, null, null));
        assertThat(buyingTwo.getMakeableAfter()).isEqualTo(3);
        assertThat(buyingTwo.getSuggestion()).extracting(PumpIngredient::getSource).containsExactly(Source.IN_BAR, Source.BUY);
        assertThat(buyingTwo.getRecipes()).extracting(PlannedRecipe::getOutcome).containsExactly(Outcome.ALREADY,
                Outcome.NEW, Outcome.NEW_POSSIBLE, Outcome.UNREACHABLE);
    }

    @Test
    void heuristicFindsTheIngredientsThatOnlyHelpInPairs() {
        // 40 candidates, 6 slots: too many combinations to enumerate. Pairs (2k, 2k+1) complete 3 recipes each for
        // k < 3, every other candidate completes one recipe on its own.
        List<int[][]> recipes = new ArrayList<>();
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i < 3; i++) {
                recipes.add(new int[][]{{2 * k}, {2 * k + 1}});
            }
        }
        IntStream.range(6, 40).forEach(c -> recipes.add(new int[][]{{c}}));

        PumpSelectionOptimizer.Solution solution = new PumpSelectionOptimizer(40, recipes, List.of(), new boolean[40])
                .solve(6);

        assertThat(solution.optimal()).isFalse();
        assertThat(solution.selected()).containsExactly(0, 1, 2, 3, 4, 5);
        assertThat(solution.makeableCount()).isEqualTo(9);
    }
}
