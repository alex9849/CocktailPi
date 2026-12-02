package net.alex9849.cocktailpi.repository;

import jakarta.annotation.PostConstruct;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData.Ingredient;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData.Recipe;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData.Type;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.*;

@Component
public class ShoppingAdvisorRepository extends JdbcDaoSupport {
    @Autowired
    private DataSource dataSource;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    public ShoppingAdvisorData load() {
        Map<Long, Ingredient> ingredients = new HashMap<>();
        getJdbcTemplate().query("SELECT id, name, dtype, in_bar, bottle_size FROM ingredients", (RowCallbackHandler) rs -> {
            Type type = switch (rs.getString("dtype")) {
                case "AutomatedIngredient" -> Type.AUTOMATED;
                case "ManualIngredient" -> Type.MANUAL;
                default -> Type.GROUP;
            };
            int bottleSize = rs.getInt("bottle_size");
            ingredients.put(rs.getLong("id"), new Ingredient(rs.getLong("id"), rs.getString("name"), type,
                    rs.getBoolean("in_bar"), bottleSize > 0 ? bottleSize : null));
        });
        Map<Long, List<Long>> recipeIngredients = grouped(
                "SELECT DISTINCT recipe_id, ingredient_id FROM production_step_ingredients ORDER BY ingredient_id");
        Map<Long, List<Long>> categories = grouped("SELECT recipe_id, categories_id FROM recipe_categories");
        Map<Long, List<Long>> collections = grouped("SELECT recipe_id, collection_id FROM collection_recipes");
        List<Recipe> recipes = getJdbcTemplate().query("SELECT id, name FROM recipes ORDER BY lower(name), id",
                (rs, i) -> new Recipe(rs.getLong("id"), rs.getString("name"),
                        recipeIngredients.getOrDefault(rs.getLong("id"), List.of()),
                        categories.getOrDefault(rs.getLong("id"), List.of()),
                        collections.getOrDefault(rs.getLong("id"), List.of())));
        Set<Long> onPumps = new HashSet<>(getJdbcTemplate().queryForList("SELECT p.current_ingredient_id FROM pumps p " +
                "JOIN ingredients i ON i.id = p.current_ingredient_id AND i.dtype = 'AutomatedIngredient'", Long.class));
        return new ShoppingAdvisorData(ingredients,
                grouped("SELECT DISTINCT is_a, leaf FROM concrete_ingredient_dependencies ORDER BY leaf"),
                recipes, onPumps);
    }

    private Map<Long, List<Long>> grouped(String sql) {
        Map<Long, List<Long>> result = new HashMap<>();
        getJdbcTemplate().query(sql, (RowCallbackHandler) rs ->
                result.computeIfAbsent(rs.getLong(1), k -> new ArrayList<>()).add(rs.getLong(2)));
        return result;
    }
}
