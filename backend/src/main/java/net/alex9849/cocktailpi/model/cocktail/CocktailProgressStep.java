package net.alex9849.cocktailpi.model.cocktail;

import lombok.Getter;
import lombok.Setter;
import net.alex9849.cocktailpi.model.recipe.productionstep.ProductionStepIngredient;

import java.util.List;

/**
 * One production step of the cocktail that is being produced, as shown to the user: what happens in it and how far
 * the production is with it.
 */
@Getter @Setter
public class CocktailProgressStep {
    private Type type;
    private State state;
    /** ADD_INGREDIENTS: ingredients that the machine pumps. */
    private List<ProductionStepIngredient> automaticIngredients;
    /** ADD_INGREDIENTS: ingredients that the user has to add by hand. */
    private List<ProductionStepIngredient> manualIngredients;
    /** WRITTEN_INSTRUCTION: the instruction. */
    private String message;

    public enum Type {
        ADD_INGREDIENTS, WRITTEN_INSTRUCTION
    }

    public enum State {
        DONE, CURRENT, UPCOMING
    }
}
