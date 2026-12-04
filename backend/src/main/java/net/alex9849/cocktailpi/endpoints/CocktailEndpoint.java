package net.alex9849.cocktailpi.endpoints;

import jakarta.validation.Valid;
import net.alex9849.cocktailpi.model.cocktail.CocktailProgress;
import net.alex9849.cocktailpi.model.recipe.CocktailOrderConfiguration;
import net.alex9849.cocktailpi.model.recipe.Recipe;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.payload.dto.cocktail.CocktailOrderConfigurationDto;
import net.alex9849.cocktailpi.payload.dto.cocktail.FeasibilityReportDto;
import net.alex9849.cocktailpi.service.OrderHistoryService;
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

    @RequestMapping(value = "history", method = RequestMethod.GET)
    public ResponseEntity<?> getOrderHistory(@RequestParam(value = "page", defaultValue = "0") int page,
                                             @RequestParam(value = "userId", required = false) Long userId) {
        // every user sees the orders of all users
        return ResponseEntity.ok(orderHistoryService.getHistory(Math.max(page, 0), userId));
    }

    @RequestMapping(value = "{recipeId}", method = RequestMethod.PUT)
    public ResponseEntity<?> orderCocktail(@PathVariable("recipeId") long recipeId,
                                           @RequestParam(value = "isIngredient", defaultValue = "false") boolean isIngredient,
                                           @Valid @RequestBody CocktailOrderConfigurationDto.Request.Create orderConfigDto) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Recipe recipe;
        if(isIngredient) {
            recipe = recipeService.getIngredientRecipe(recipeId);
        } else {
            recipe = recipeService.getById(recipeId);
        }
        if(recipe == null) {
            return ResponseEntity.notFound().build();
        }
        if(orderConfigDto.getAmountOrderedInMl() == null) {
            orderConfigDto.setAmountOrderedInMl((int) recipe.getDefaultGlass().getSize());
        }
        CocktailOrderConfiguration orderConfig = cocktailOrderService.fromDto(orderConfigDto);
        pumpService.orderCocktail(user, recipe, orderConfig);
        return ResponseEntity.accepted().build();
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

    @RequestMapping(value = "{recipeId}/feasibility", method = RequestMethod.PUT)
    public ResponseEntity<?> checkFeasibility(@PathVariable("recipeId") long recipeId,
                                              @Valid @RequestBody CocktailOrderConfigurationDto.Request.Create orderConfigDto,
                                              @RequestParam(value = "isIngredient", defaultValue = "false") boolean isIngredient) {
        Recipe recipe;
        if(isIngredient) {
            recipe = recipeService.getIngredientRecipe(recipeId);
        } else {
            recipe = recipeService.getById(recipeId);
        }
        if(recipe == null) {
            return ResponseEntity.notFound().build();
        }
        if(orderConfigDto.getAmountOrderedInMl() == null) {
            orderConfigDto.setAmountOrderedInMl((int) recipe.getDefaultGlass().getSize());
        }
        CocktailOrderConfiguration orderConfig = cocktailOrderService.fromDto(orderConfigDto);
        return ResponseEntity.ok(new FeasibilityReportDto.Response.Detailed(cocktailOrderService.checkFeasibility(recipe, orderConfig).getFeasibilityReport()));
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
