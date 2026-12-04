package net.alex9849.cocktailpi.model.cocktail;

import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;

import java.util.List;

/** finishedOrders: the number of all finished orders, recipes: the most ordered ones only */
public record OrderStatistics(long finishedOrders, List<DispensedIngredient> ingredients, List<OrderedRecipe> recipes) {
    public record DispensedIngredient(String name, Ingredient.Unit unit, long amount) {}
    public record OrderedRecipe(Long recipeId, Long ingredientId, String recipeName, long count) {}
}
