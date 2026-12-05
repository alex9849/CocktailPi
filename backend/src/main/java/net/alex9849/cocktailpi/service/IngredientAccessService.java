package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.recipe.Recipe;
import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;
import net.alex9849.cocktailpi.model.recipe.ingredient.IngredientGroup;
import net.alex9849.cocktailpi.model.recipe.productionstep.AddIngredientsProductionStep;
import net.alex9849.cocktailpi.model.recipe.CocktailOrderConfiguration;
import net.alex9849.cocktailpi.model.user.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/** Ingredient access is independent of system authorities. ID zero represents Unrestricted in the API. */
@Service
@Transactional
public class IngredientAccessService {
    public record Tier(long id, String name, int position, int users, int ingredients) {}
    private final JdbcTemplate jdbc;
    private final WebSocketService sockets;

    public IngredientAccessService(JdbcTemplate jdbc, WebSocketService sockets) {
        this.jdbc = jdbc;
        this.sockets = sockets;
    }

    private void invalidateAfterCommit() {
        org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
                new org.springframework.transaction.support.TransactionSynchronization() {
                    @Override public void afterCommit() { sockets.invalidateIngredientAccess(); }
                });
    }

    public List<Tier> list() {
        return jdbc.query("SELECT a.*, (SELECT count(*) FROM users WHERE ingredient_access_id=a.id) AS users, " +
                "(SELECT count(*) FROM ingredients WHERE ingredient_access_id=a.id) AS ingredients " +
                "FROM ingredient_access a ORDER BY position DESC, id DESC", (rs, n) -> new Tier(rs.getLong("id"),
                rs.getString("name"), rs.getInt("position"), rs.getInt("users"), rs.getInt("ingredients")));
    }

    private Long validate(Long id) {
        if (id == null || id == 0) return null;
        if (jdbc.queryForObject("SELECT count(*) FROM ingredient_access WHERE id=?", Integer.class, id) != 1) {
            throw new IllegalArgumentException("Unknown ingredient access classification");
        }
        return id;
    }

    private String validateName(String name, Long id) {
        if (name == null || name.isBlank() || name.trim().length() > 40 || name.trim().equalsIgnoreCase("Unrestricted")) {
            throw new IllegalArgumentException("Invalid ingredient access name");
        }
        String trimmed = name.trim();
        if (jdbc.queryForObject("SELECT count(*) FROM ingredient_access WHERE name=? COLLATE NOCASE AND id<>?",
                Integer.class, trimmed, id == null ? 0L : id) != 0) {
            throw new IllegalArgumentException("Ingredient access name already exists");
        }
        return trimmed;
    }

    public void create(String name) {
        jdbc.update("INSERT INTO ingredient_access(name, position) SELECT ?, coalesce(max(position),0)+1 FROM ingredient_access", validateName(name, null));
        invalidateAfterCommit();
    }

    public void rename(long id, String name) {
        requireCustom(id);
        jdbc.update("UPDATE ingredient_access SET name=? WHERE id=?", validateName(name, id), id);
        invalidateAfterCommit();
    }

    private void requireCustom(long id) {
        if (id == 0) throw new IllegalArgumentException("Unrestricted cannot be changed");
        validate(id);
    }

    public void reorder(List<Long> ids) {
        Set<Long> current = new HashSet<>(list().stream().map(Tier::id).toList());
        if (ids == null || ids.size() != current.size() || !current.equals(new HashSet<>(ids))) {
            throw new IllegalArgumentException("The order must include every custom classification exactly once");
        }
        for (int i = 0; i < ids.size(); i++) {
            jdbc.update("UPDATE ingredient_access SET position=? WHERE id=?", ids.size()-i, ids.get(i));
        }
        invalidateAfterCommit();
    }

    public void delete(long id, Long users, Long ingredients) {
        requireCustom(id);
        if (Objects.equals(users, id) || Objects.equals(ingredients, id)) throw new IllegalArgumentException("Select a different classification");
        if (users == null && jdbc.queryForObject("SELECT count(*) FROM users WHERE ingredient_access_id=?", Integer.class, id)>0
                || ingredients == null && jdbc.queryForObject("SELECT count(*) FROM ingredients WHERE ingredient_access_id=?", Integer.class, id)>0) {
            throw new IllegalArgumentException("Reassignment is required");
        }
        jdbc.update("UPDATE users SET ingredient_access_id=? WHERE ingredient_access_id=?", validate(users), id);
        jdbc.update("UPDATE ingredients SET ingredient_access_id=? WHERE ingredient_access_id=?", validate(ingredients), id);
        jdbc.update("DELETE FROM ingredient_access WHERE id=?", id);
        invalidateAfterCommit();
    }

    public long userTier(long id) {
        return jdbc.queryForObject("SELECT coalesce(ingredient_access_id,0) FROM users WHERE id=?", Long.class, id);
    }

    public Map<Long, Long> ingredientTiers() {
        Map<Long, Long> result = new HashMap<>();
        jdbc.query("SELECT id, coalesce(ingredient_access_id,0) AS access_id FROM ingredients", rs -> {
            result.put(rs.getLong("id"), rs.getLong("access_id"));
        });
        return result;
    }

    public void assignUser(long id, Long tier) {
        if (tier != null) {
            jdbc.update("UPDATE users SET ingredient_access_id=? WHERE id=?", validate(tier), id);
            invalidateAfterCommit();
        }
    }

    public void assignIngredient(long id, Long tier) {
        if (tier != null) {
            jdbc.update("UPDATE ingredients SET ingredient_access_id=? WHERE id=? AND dtype <> 'IngredientGroup'", validate(tier), id);
            invalidateAfterCommit();
        }
    }

    public User currentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof User user ? user : null;
    }

    /** Null means unrestricted; otherwise a snapshot of permitted concrete ingredients. */
    public Set<Long> allowedIngredients(User user) {
        if (user == null || userTier(user.getId()) == 0) return null;
        return new HashSet<>(jdbc.queryForList("SELECT i.id FROM ingredients i LEFT JOIN ingredient_access a ON a.id=i.ingredient_access_id " +
                "WHERE i.dtype <> 'IngredientGroup' AND (i.ingredient_access_id IS NULL OR a.position <= " +
                "(SELECT t.position FROM users u JOIN ingredient_access t ON t.id=u.ingredient_access_id WHERE u.id=?))", Long.class, user.getId()));
    }

    public boolean permits(Ingredient ingredient, Set<Long> allowed) {
        if (allowed == null) return true;
        if (ingredient instanceof IngredientGroup group) {
            return group.getAddableIngredientChildren().stream().anyMatch(i -> allowed.contains(i.getId()));
        }
        return allowed.contains(ingredient.getId());
    }

    public boolean permits(Recipe recipe, Set<Long> allowed) {
        return recipe.getProductionSteps().stream().filter(AddIngredientsProductionStep.class::isInstance)
                .map(AddIngredientsProductionStep.class::cast).flatMap(s -> s.getStepIngredients().stream())
                .allMatch(i -> permits(i.getIngredient(), allowed));
    }

    public Set<Long> visibleRecipes(User user) {
        if (user == null || userTier(user.getId()) == 0) return null;
        // The existing recursive view includes each concrete ingredient itself and every ancestor group.
        return new HashSet<>(jdbc.queryForList("""
                WITH allowed AS (
                  SELECT i.id FROM ingredients i LEFT JOIN ingredient_access a ON a.id=i.ingredient_access_id
                  WHERE i.dtype <> 'IngredientGroup' AND (i.ingredient_access_id IS NULL OR a.position <=
                    (SELECT t.position FROM users u JOIN ingredient_access t ON t.id=u.ingredient_access_id WHERE u.id=?))
                )
                SELECT r.id FROM recipes r WHERE NOT EXISTS (
                  SELECT 1 FROM production_step_ingredients psi WHERE psi.recipe_id=r.id AND NOT EXISTS (
                    SELECT 1 FROM concrete_ingredient_dependencies d JOIN allowed a ON a.id=d.leaf WHERE d.is_a=psi.ingredient_id
                  )
                )
                """, Long.class, user.getId()));
    }

    public Set<Long> validateOrder(User user, Recipe recipe, CocktailOrderConfiguration order) {
        Set<Long> allowed = allowedIngredients(user);
        if (!permits(recipe, allowed) || order.getProductionStepReplacements().values().stream()
                .filter(Objects::nonNull).anyMatch(i -> !permits(i, allowed)) || order.getCustomisations().getAdditionalIngredients()
                .stream().anyMatch(i -> !permits(i.getIngredient(), allowed))) {
            throw new AccessDeniedException("Ingredient access denied");
        }
        return allowed;
    }
}
