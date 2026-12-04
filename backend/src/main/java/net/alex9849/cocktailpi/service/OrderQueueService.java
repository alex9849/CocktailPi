package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.cocktail.OrderHistoryEntry;
import net.alex9849.cocktailpi.model.cocktail.OrderQueueEntry;
import net.alex9849.cocktailpi.model.recipe.CocktailOrderConfiguration;
import net.alex9849.cocktailpi.model.recipe.IngredientRecipe;
import net.alex9849.cocktailpi.model.recipe.Recipe;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.repository.OrderQueueRepository;
import net.alex9849.cocktailpi.service.pumps.CocktailOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/** Orders configured in advance (e.g. on a phone) that are started later at the machine. Every change is broadcast. */
// not transactional: the broadcasts must not announce changes that get rolled back
@Service
public class OrderQueueService {

    @Autowired
    private OrderQueueRepository orderQueueRepository;

    @Autowired
    private CocktailOrderService cocktailOrderService;

    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private EventModeService eventModeService;

    /** During the event mode only the orders of recipes on the menu: the others can't be made */
    public List<OrderQueueEntry> getAll() {
        return orderQueueRepository.findAll(eventModeService.getCollectionId().orElse(null));
    }

    public OrderQueueEntry add(User user, String name, Recipe recipe, CocktailOrderConfiguration orderConfig) {
        OrderQueueEntry entry = new OrderQueueEntry();
        entry.setUserId(user.getId());
        entry.setName(name.trim());
        if (recipe instanceof IngredientRecipe) {
            entry.setIngredientId(recipe.getId());
        } else {
            entry.setRecipeId(recipe.getId());
        }
        entry.setGlassId(orderConfig.getGlass() == null ? null : orderConfig.getGlass().getId());
        // the feasibility report resolves the names of the ingredient groups and their replacements
        entry.setOrderConfiguration(OrderHistoryEntry.OrderConfiguration.of(orderConfig,
                cocktailOrderService.checkFeasibility(recipe, orderConfig).getFeasibilityReport()));
        entry.setQueuedAt(System.currentTimeMillis());
        orderQueueRepository.create(entry);
        webSocketService.broadcastOrderQueue(getAll());
        return entry;
    }

    public OrderQueueEntry getById(long id) {
        return orderQueueRepository.findById(id).orElse(null);
    }

    public void delete(long id) {
        if (orderQueueRepository.delete(id)) {
            webSocketService.broadcastOrderQueue(getAll());
        }
    }
}
