package net.alex9849.cocktailpi.endpoints;

import jakarta.validation.Valid;
import net.alex9849.cocktailpi.payload.dto.shoppingadvisor.ShoppingAdvisorDto;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** For the users who can act on the suggestions: change the bar and the pump ingredients. */
@RestController
@RequestMapping("/api/shoppingadvisor/")
@PreAuthorize("hasAuthority('PUMP_INGREDIENT_EDITOR')")
public class ShoppingAdvisorEndpoint {

    @Autowired
    private ShoppingAdvisorService shoppingAdvisorService;

    @RequestMapping(path = "recipes", method = RequestMethod.GET)
    public ResponseEntity<?> getRecipes() {
        return ResponseEntity.ok(shoppingAdvisorService.getRecipes());
    }

    @RequestMapping(path = "analysis", method = RequestMethod.POST)
    public ResponseEntity<?> analyse(@Valid @RequestBody ShoppingAdvisorDto.Request.Analysis request) {
        return ResponseEntity.ok(shoppingAdvisorService.analyse(request));
    }

    @RequestMapping(path = "shopping", method = RequestMethod.POST)
    public ResponseEntity<?> shopping(@Valid @RequestBody ShoppingAdvisorDto.Request.Shopping request) {
        return ResponseEntity.ok(shoppingAdvisorService.shopping(request));
    }

    @RequestMapping(path = "pumps", method = RequestMethod.POST)
    public ResponseEntity<?> planPumps(@Valid @RequestBody ShoppingAdvisorDto.Request.PumpPlan request) {
        return ResponseEntity.ok(shoppingAdvisorService.planPumps(request));
    }
}
