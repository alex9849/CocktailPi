package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.FeasibilityReport;
import net.alex9849.cocktailpi.model.cocktail.CocktailProgress;
import net.alex9849.cocktailpi.model.cocktail.OrderHistoryEntry;
import net.alex9849.cocktailpi.model.cocktail.OrderStatistics;
import net.alex9849.cocktailpi.model.recipe.CocktailOrderConfiguration;
import net.alex9849.cocktailpi.model.recipe.IngredientRecipe;
import net.alex9849.cocktailpi.model.recipe.Recipe;
import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.repository.OrderHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class OrderHistoryService {
    private static final int PAGE_SIZE = 20;

    @Autowired
    private OrderHistoryRepository orderHistoryRepository;

    @Autowired
    private EventModeService eventModeService;

    public void record(User user, Recipe recipe, CocktailOrderConfiguration orderConfig, FeasibilityReport report,
                       CocktailProgress.State state, long orderedAt, Map<Long, Integer> dispensedAmountByIngredientId) {
        CocktailOrderConfiguration.Customisations customisations = orderConfig.getCustomisations();
        OrderHistoryEntry.OrderConfiguration configuration = new OrderHistoryEntry.OrderConfiguration(
                orderConfig.getAmountOrderedInMl(), customisations.getBoost(),
                customisations.getAdditionalIngredients().stream()
                        .map(x -> new OrderHistoryEntry.AdditionalIngredient(ref(x.getIngredient()), x.getAmount())).toList(),
                report.getIngredientGroupReplacements().stream()
                        .map(x -> new OrderHistoryEntry.Replacement(ref(x.getIngredientGroup()), ref(x.getSelectedReplacement()))).toList());

        OrderHistoryEntry entry = new OrderHistoryEntry();
        entry.setUserId(user.getId());
        if (recipe instanceof IngredientRecipe) {
            entry.setIngredientId(recipe.getId());
        } else {
            entry.setRecipeId(recipe.getId());
        }
        entry.setRecipeName(recipe.getName());
        entry.setGlassId(orderConfig.getGlass() == null ? null : orderConfig.getGlass().getId());
        entry.setOrderConfiguration(configuration);
        entry.setState(state);
        entry.setOrderedAt(orderedAt);
        orderHistoryRepository.create(entry, dispensedAmountByIngredientId);
    }

    @Autowired
    private ConsumptionLimitService consumptionLimitService;

    public void recordReserved(User user, Recipe recipe, CocktailOrderConfiguration orderConfig, FeasibilityReport report,
                               CocktailProgress.State state, long orderedAt, Map<Long, Integer> dispensed, String token) {
        record(user, recipe, orderConfig, report, state, orderedAt, dispensed);
        consumptionLimitService.release(token);
    }

    /** During the event mode only of the orders of recipes on the menu, like the history */
    public OrderStatistics getStatistics(long from, long to) {
        Long menuCollectionId = menuCollectionId();
        return new OrderStatistics(orderHistoryRepository.findDispensedIngredients(menuCollectionId, from, to),
                orderHistoryRepository.findMostOrderedRecipes(menuCollectionId, from, to, 10));
    }

    private static OrderHistoryEntry.Ref ref(Ingredient ingredient) {
        return new OrderHistoryEntry.Ref(ingredient.getId(), ingredient.getName());
    }

    /** The orders of all users, during the event mode only those of recipes on the menu */
    public Page<OrderHistoryEntry> getHistory(int page) {
        Long menuCollectionId = menuCollectionId();
        return new PageImpl<>(orderHistoryRepository.find(menuCollectionId, PAGE_SIZE, page * PAGE_SIZE),
                PageRequest.of(page, PAGE_SIZE), orderHistoryRepository.count(menuCollectionId));
    }

    /** @return the event mode collection if the current request is restricted to it, otherwise null */
    private Long menuCollectionId() {
        return eventModeService.isRestricted() ? eventModeService.getCollectionId().orElseThrow() : null;
    }
}
