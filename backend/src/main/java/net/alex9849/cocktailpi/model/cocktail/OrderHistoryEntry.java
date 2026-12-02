package net.alex9849.cocktailpi.model.cocktail;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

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
    public record Ref(Long id, String name) {}
    public record AdditionalIngredient(Ref ingredient, int amount) {}
    public record Replacement(Ref ingredientGroup, Ref selectedReplacement) {}
    public record OrderConfiguration(int amountOrderedInMl, int boost, List<AdditionalIngredient> additionalIngredients,
                                     List<Replacement> ingredientGroupReplacements) {}
}
