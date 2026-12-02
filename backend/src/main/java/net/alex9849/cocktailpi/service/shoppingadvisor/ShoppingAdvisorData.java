package net.alex9849.cocktailpi.service.shoppingadvisor;

import java.util.*;

/**
 * Snapshot for the shopping advisor. Same rules as the recipe filters "fabricable automatically" and "with the bar":
 * a required ingredient (possibly a group) is satisfied by one of its concrete leaves that is on a pump or in the bar.
 *
 * @param leaves  ingredient id -> its concrete (non-group) leaves; a concrete ingredient is its own leaf
 * @param recipes in display order
 * @param onPumps the automated ingredients that are assigned to a pump
 */
public record ShoppingAdvisorData(Map<Long, Ingredient> ingredients, Map<Long, List<Long>> leaves,
                                  List<Recipe> recipes, Set<Long> onPumps) {

    public enum Type { AUTOMATED, MANUAL, GROUP }

    public enum Status { ON_PUMP, IN_BAR, MISSING }

    public record Ingredient(long id, String name, Type type, boolean inBar, Integer bottleSize) {
    }

    /** @param ingredientIds the distinct ingredients as written in the recipe (possibly groups) */
    public record Recipe(long id, String name, List<Long> ingredientIds, List<Long> categoryIds,
                         List<Long> collectionIds) {
    }

    List<Long> leaves(long ingredientId) {
        return leaves.getOrDefault(ingredientId, List.of());
    }

    boolean pumpable(long leaf) {
        return ingredients.get(leaf).type() == Type.AUTOMATED;
    }

    /** The concrete ingredients the user has: on a pump or in the bar. */
    Set<Long> owned() {
        Set<Long> owned = new HashSet<>(onPumps);
        ingredients.values().stream()
                .filter(i -> i.type() != Type.GROUP && i.inBar())
                .forEach(i -> owned.add(i.id()));
        return owned;
    }

    /** Satisfied by an ingredient from the bar that can't be pumped, so it's added by hand. */
    boolean byHand(long ingredientId) {
        return leaves(ingredientId).stream().anyMatch(leaf -> !pumpable(leaf) && ingredients.get(leaf).inBar());
    }

    Status status(long ingredientId) {
        if (leaves(ingredientId).stream().anyMatch(onPumps::contains)) {
            return Status.ON_PUMP;
        }
        if (leaves(ingredientId).stream().anyMatch(leaf -> ingredients.get(leaf).inBar())) {
            return Status.IN_BAR;
        }
        return Status.MISSING;
    }
}
