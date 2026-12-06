package net.alex9849.cocktailpi.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * Users without a level may use every ingredient, ingredients without a level are available to everyone.
 * The further down a level is (the higher its position), the fewer ingredients its users may use:
 * an ingredient is available to the users of its level and of the levels above it.
 */
@Setter
@Getter
@EqualsAndHashCode
public class IngredientRestrictionLevel {
    private long id;
    private String name;
    private int position;
}
