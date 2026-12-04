package net.alex9849.cocktailpi.endpoints;

import jakarta.validation.Valid;
import net.alex9849.cocktailpi.model.cocktail.CocktailProgress;
import net.alex9849.cocktailpi.model.cocktail.OrderQueueEntry;
import net.alex9849.cocktailpi.model.recipe.CocktailOrderConfiguration;
import net.alex9849.cocktailpi.model.recipe.Recipe;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.payload.dto.cocktail.CocktailOrderConfigurationDto;
import net.alex9849.cocktailpi.payload.dto.cocktail.FeasibilityReportDto;
import net.alex9849.cocktailpi.payload.dto.cocktail.OrderQueueEntryDto;
import net.alex9849.cocktailpi.service.OrderHistoryService;
import net.alex9849.cocktailpi.service.OrderQueueService;
import net.alex9849.cocktailpi.service.PumpService;
import net.alex9849.cocktailpi.service.RecipeService;
import net.alex9849.cocktailpi.service.pumps.CocktailOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@PreAuthorize("hasAuthority('USER')")
@RequestMapping("/api/cocktail/")
public class CocktailEndpoint {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private CocktailOrderService cocktailOrderService;

    @Autowired
    private PumpService pumpService;

    @Autowired
    private OrderHistoryService orderHistoryService;

    @Autowired
    private OrderQueueService orderQueueService;

    @RequestMapping(value = "history", method = RequestMethod.GET)
    public ResponseEntity<?> getOrderHistory(@RequestParam(value = "page", defaultValue = "0") int page) {
        // every user sees the orders of all users
        return ResponseEntity.ok(orderHistoryService.getHistory(Math.max(page, 0)));
    }

    /** @param queueEntryId the queued order that is made: removed from the queue once the production started */
    @RequestMapping(value = "{recipeId}", method = RequestMethod.PUT)
    public ResponseEntity<?> orderCocktail(@PathVariable("recipeId") long recipeId,
                                           @RequestParam(value = "isIngredient", defaultValue = "false") boolean isIngredient,
                                           @RequestParam(value = "queueEntryId", required = false) Long queueEntryId,
                                           @Valid @RequestBody CocktailOrderConfigurationDto.Request.Create orderConfigDto) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Recipe recipe = getRecipe(recipeId, isIngredient, orderConfigDto);
        if(recipe == null) {
            return ResponseEntity.notFound().build();
        }
        if(queueEntryId != null) {
            OrderQueueEntry entry = orderQueueService.getById(queueEntryId);
            // already made (e.g. from another screen)
            if(entry == null) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            if(!Objects.equals(isIngredient ? entry.getIngredientId() : entry.getRecipeId(), recipeId)) {
                return ResponseEntity.badRequest().build();
            }
        }
        CocktailOrderConfiguration orderConfig = cocktailOrderService.fromDto(orderConfigDto);
        pumpService.orderCocktail(user, recipe, orderConfig);
        if(queueEntryId != null) {
            orderQueueService.delete(queueEntryId);
        }
        return ResponseEntity.accepted().build();
    }

    /** Every user may queue, also catalog users who can't order: the order is started later at the machine. */
    @PreAuthorize("hasAuthority('CATALOG')")
    @RequestMapping(value = "queue/{recipeId}", method = RequestMethod.POST)
    public ResponseEntity<?> queueCocktail(@PathVariable("recipeId") long recipeId,
                                           @RequestParam(value = "isIngredient", defaultValue = "false") boolean isIngredient,
                                           @Valid @RequestBody OrderQueueEntryDto.Request.Create queueEntryDto) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Recipe recipe = getRecipe(recipeId, isIngredient, queueEntryDto.getOrderConfiguration());
        if(recipe == null) {
            return ResponseEntity.notFound().build();
        }
        CocktailOrderConfiguration orderConfig = cocktailOrderService.fromDto(queueEntryDto.getOrderConfiguration());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new OrderQueueEntryDto.Response.Detailed(orderQueueService.add(user, queueEntryDto.getName(), recipe, orderConfig)));
    }

    @PreAuthorize("hasAuthority('CATALOG')")
    @RequestMapping(value = "queue/{id}", method = RequestMethod.DELETE)
    public ResponseEntity<?> deleteQueuedCocktail(@PathVariable("id") long id) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        OrderQueueEntry entry = orderQueueService.getById(id);
        if(entry == null) {
            return ResponseEntity.notFound().build();
        }
        // catalog users can't: guests share them
        boolean ownEntry = entry.getUserId() == user.getId() && user.getAuthorities().contains(ERole.ROLE_USER);
        if(!ownEntry && !user.getAuthorities().contains(ERole.ROLE_ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        orderQueueService.delete(id);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAuthority('PUMP_INGREDIENT_EDITOR')")
    @RequestMapping(value = "statistics", method = RequestMethod.GET)
    public ResponseEntity<?> getOrderStatistics(@RequestParam("from") long from, @RequestParam("to") long to) {
        return ResponseEntity.ok(orderHistoryService.getStatistics(from, to));
    }

    @RequestMapping(value = "tare", method = RequestMethod.PUT)
    public ResponseEntity<?> tareLoadCell() {
        if(!cocktailOrderService.tareLoadCellValue()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }

    // catalog users check the feasibility when they queue an order
    @PreAuthorize("hasAuthority('CATALOG')")
    @RequestMapping(value = "{recipeId}/feasibility", method = RequestMethod.PUT)
    public ResponseEntity<?> checkFeasibility(@PathVariable("recipeId") long recipeId,
                                              @Valid @RequestBody CocktailOrderConfigurationDto.Request.Create orderConfigDto,
                                              @RequestParam(value = "isIngredient", defaultValue = "false") boolean isIngredient) {
        Recipe recipe = getRecipe(recipeId, isIngredient, orderConfigDto);
        if(recipe == null) {
            return ResponseEntity.notFound().build();
        }
        CocktailOrderConfiguration orderConfig = cocktailOrderService.fromDto(orderConfigDto);
        return ResponseEntity.ok(new FeasibilityReportDto.Response.Detailed(cocktailOrderService.checkFeasibility(recipe, orderConfig).getFeasibilityReport()));
    }

    /** @return null if it doesn't exist or is locked by the event mode; fills in the default amount of the order */
    private Recipe getRecipe(long recipeId, boolean isIngredient, CocktailOrderConfigurationDto.Request.Create orderConfigDto) {
        Recipe recipe = isIngredient ? recipeService.getIngredientRecipe(recipeId) : recipeService.getById(recipeId);
        if(recipe != null && orderConfigDto.getAmountOrderedInMl() == null) {
            orderConfigDto.setAmountOrderedInMl((int) recipe.getDefaultGlass().getSize());
        }
        return recipe;
    }

    @RequestMapping(value = "", method = RequestMethod.DELETE)
    public ResponseEntity<?> cancelCocktail() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        CocktailProgress progress = cocktailOrderService.getCurrentCocktailProgress();
        if(progress == null) {
            return ResponseEntity.notFound().build();
        }
        if(!Objects.equals(progress.getUser().getId(), user.getId()) && !user.getAuthorities().contains(ERole.ROLE_ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if(!cocktailOrderService.cancelCocktailOrder()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }

    @RequestMapping(value = "continueproduction", method = RequestMethod.POST)
    public ResponseEntity<?> continueCocktailProduction() {
        cocktailOrderService.continueCocktailProduction();
        return ResponseEntity.accepted().build();
    }

}
