package net.alex9849.cocktailpi.model.cocktail;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import net.alex9849.cocktailpi.model.FeasibilityReport;
import net.alex9849.cocktailpi.model.recipe.CocktailOrderConfiguration;
import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;

import java.util.List;

@Getter @Setter
public class OrderHistoryEntry {
    private long id;
    // only stored: the history shows the username
    @JsonIgnore
    private Long userId;
    private String username;
    // null after the recipe got deleted
    private Long recipeId;
    // instead of recipeId for single ingredient orders
    private Long ingredientId;
    private String recipeName;
    private Long glassId;
    private String glassName;
    private OrderConfiguration orderConfiguration;
    private CocktailProgress.State state;
    private long orderedAt;

    // id is null after the ingredient got deleted
    public record Ref(Long id, String name) {
        static Ref of(Ingredient ingredient) {
            return ingredient == null ? null : new Ref(ingredient.getId(), ingredient.getName());
        }
    }
    public record AdditionalIngredient(Ref ingredient, int amount) {}
    // selectedReplacement is null if the group wasn't replaced yet (queued orders)
    public record Replacement(Ref ingredientGroup, Ref selectedReplacement) {}
    public record OrderConfiguration(int amountOrderedInMl, int boost, List<AdditionalIngredient> additionalIngredients,
                                     List<Replacement> ingredientGroupReplacements) {
        /** @param report of the order, it contains the resolved ingredient group replacements */
        public static OrderConfiguration of(CocktailOrderConfiguration orderConfig, FeasibilityReport report) {
            CocktailOrderConfiguration.Customisations customisations = orderConfig.getCustomisations();
            return new OrderConfiguration(orderConfig.getAmountOrderedInMl(), customisations.getBoost(),
                    customisations.getAdditionalIngredients().stream()
                            .map(x -> new AdditionalIngredient(Ref.of(x.getIngredient()), x.getAmount())).toList(),
                    report.getIngredientGroupReplacements().stream()
                            .map(x -> new Replacement(Ref.of(x.getIngredientGroup()), Ref.of(x.getSelectedReplacement()))).toList());
        }
    }
}
