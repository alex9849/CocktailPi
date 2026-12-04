package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.cocktail.OrderHistoryEntry;
import net.alex9849.cocktailpi.model.cocktail.OrderQueueEntry;
import net.alex9849.cocktailpi.model.recipe.CocktailOrderConfiguration;
import net.alex9849.cocktailpi.model.recipe.IngredientRecipe;
import net.alex9849.cocktailpi.model.recipe.Recipe;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.repository.RecipeRepository;
import net.alex9849.cocktailpi.service.pumps.CocktailOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Orders configured in advance (e.g. on a phone) that are started later at the machine. Only in memory: the queue is
 * empty after a restart. Every change is broadcast.
 */
@Service
public class OrderQueueService {

    @Autowired
    private CocktailOrderService cocktailOrderService;

    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private EventModeService eventModeService;

    @Autowired
    private RecipeRepository recipeRepository;

    // by id, oldest first
    private final Map<Long, OrderQueueEntry> entries = new LinkedHashMap<>();
    private long lastId = 0;

    /** During the event mode only the orders of recipes on the menu: the others can't be made */
    public synchronized List<OrderQueueEntry> getAll() {
        Set<Long> menu = eventModeService.getCollectionId().map(recipeRepository::findIdsInCollection).orElse(null);
        return entries.values().stream().filter(x -> menu == null || menu.contains(x.getRecipeId())).toList();
    }

    public synchronized OrderQueueEntry add(User user, String name, Recipe recipe, CocktailOrderConfiguration orderConfig) {
        OrderQueueEntry entry = new OrderQueueEntry();
        entry.setId(++lastId);
        entry.setUserId(user.getId());
        entry.setName(name.trim());
        if (recipe instanceof IngredientRecipe) {
            entry.setIngredientId(recipe.getId());
        } else {
            entry.setRecipeId(recipe.getId());
        }
        entry.setRecipeName(recipe.getName());
        entry.setGlassId(orderConfig.getGlass() == null ? null : orderConfig.getGlass().getId());
        // the feasibility report resolves the names of the ingredient groups and their replacements
        entry.setOrderConfiguration(OrderHistoryEntry.OrderConfiguration.of(orderConfig,
                cocktailOrderService.checkFeasibility(recipe, orderConfig).getFeasibilityReport()));
        entry.setQueuedAt(System.currentTimeMillis());
        entries.put(entry.getId(), entry);
        webSocketService.broadcastOrderQueue(getAll());
        return entry;
    }

    public synchronized OrderQueueEntry getById(long id) {
        return entries.get(id);
    }

    public synchronized void delete(long id) {
        if (entries.remove(id) != null) {
            webSocketService.broadcastOrderQueue(getAll());
        }
    }
}
