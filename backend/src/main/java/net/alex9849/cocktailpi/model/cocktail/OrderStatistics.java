package net.alex9849.cocktailpi.model.cocktail;

import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;

import java.util.List;

public record OrderStatistics(List<DispensedIngredient> ingredients, List<OrderedRecipe> recipes) {
    public record DispensedIngredient(String name, Ingredient.Unit unit, long amount) {}
    public record OrderedRecipe(Long recipeId, Long ingredientId, String recipeName, long count) {}
}
