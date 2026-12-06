package net.alex9849.cocktailpi.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * Levels work like clearances: users may use the ingredients up to their level's position.
 * Public (no level, position 0) and Full access (the highest position) are fixed, the levels in between are managed.
 */
@Setter
@Getter
@EqualsAndHashCode
public class IngredientRestrictionLevel {
    /** null: the users without a level and the ingredients without a level, position 0 */
    private Long id;
    private String name;
    private int position;
    private int nrUsers;
    private int nrIngredients;

    public static final int FULL_ACCESS_POSITION = Integer.MAX_VALUE;

    /** Public and Full access can't be renamed, moved or deleted. */
    public boolean isFixed() {
        return id == null || position == FULL_ACCESS_POSITION;
    }
}
