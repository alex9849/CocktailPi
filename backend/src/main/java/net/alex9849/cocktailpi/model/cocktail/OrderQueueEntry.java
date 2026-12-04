package net.alex9849.cocktailpi.model.cocktail;

import lombok.Getter;
import lombok.Setter;

/** An order that was configured in advance and gets started later at the machine. */
@Getter @Setter
public class OrderQueueEntry {
    // short enough to be called out at the machine
    private long id;
    // who queued it: may delete it
    private long userId;
    // given by the guest, many guests can share one user
    private String name;
    private Long recipeId;
    // instead of recipeId for single ingredient orders
    private Long ingredientId;
    private String recipeName;
    private Long glassId;
    private OrderHistoryEntry.OrderConfiguration orderConfiguration;
    private long queuedAt;
}
