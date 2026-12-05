package net.alex9849.cocktailpi.endpoints;

import net.alex9849.cocktailpi.service.IngredientAccessService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ingredientaccess/")
@PreAuthorize("hasAuthority('ADMIN')")
public class IngredientAccessEndpoint {
    private final IngredientAccessService service;
    @org.springframework.beans.factory.annotation.Value("${alex9849.app.demoMode}")
    private boolean demoMode;
    private void checkDemo() {
        if (demoMode) throw new IllegalArgumentException("Ingredient access management is not available in demo-mode");
    }
    public IngredientAccessEndpoint(IngredientAccessService service) { this.service = service; }
    public record Name(String name) {}
    public record Reassignment(Long users, Long ingredients) {}

    @GetMapping("")
    public List<IngredientAccessService.Tier> list() { return service.list(); }
    @PostMapping("")
    public void create(@RequestBody Name name) { checkDemo(); service.create(name.name()); }
    @PutMapping("{id}")
    public void rename(@PathVariable long id, @RequestBody Name name) { checkDemo(); service.rename(id, name.name()); }
    @PutMapping("order")
    public void reorder(@RequestBody List<Long> ids) { checkDemo(); service.reorder(ids); }
    @DeleteMapping("{id}")
    public void delete(@PathVariable long id, @RequestBody Reassignment replacement) {
        checkDemo();
        service.delete(id, replacement.users(), replacement.ingredients());
    }
}
