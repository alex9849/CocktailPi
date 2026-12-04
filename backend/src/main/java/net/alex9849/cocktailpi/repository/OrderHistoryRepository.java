package net.alex9849.cocktailpi.repository;

import jakarta.annotation.PostConstruct;
import net.alex9849.cocktailpi.model.cocktail.CocktailProgress;
import net.alex9849.cocktailpi.model.cocktail.OrderHistoryEntry;
import net.alex9849.cocktailpi.model.cocktail.OrderHistoryEntry.AdditionalIngredient;
import net.alex9849.cocktailpi.model.cocktail.OrderHistoryEntry.OrderConfiguration;
import net.alex9849.cocktailpi.model.cocktail.OrderHistoryEntry.Ref;
import net.alex9849.cocktailpi.model.cocktail.OrderHistoryEntry.Replacement;
import net.alex9849.cocktailpi.model.cocktail.OrderStatistics;
import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class OrderHistoryRepository extends JdbcDaoSupport {

    @Autowired
    private DataSource dataSource;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    public OrderHistoryEntry create(OrderHistoryEntry entry, Map<Long, Integer> dispensedAmountByIngredientId) {
        return getJdbcTemplate().execute((ConnectionCallback<OrderHistoryEntry>) con -> {
            PreparedStatement pstmt = con.prepareStatement("INSERT INTO order_history (user_id, recipe_id, ingredient_id, " +
                    "recipe_name, glass_id, amount_ordered_ml, boost, state, ordered_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            OrderConfiguration config = entry.getOrderConfiguration();
            pstmt.setObject(1, entry.getUserId());
            pstmt.setObject(2, entry.getRecipeId());
            pstmt.setObject(3, entry.getIngredientId());
            pstmt.setString(4, entry.getRecipeName());
            pstmt.setObject(5, entry.getGlassId());
            pstmt.setInt(6, config.amountOrderedInMl());
            pstmt.setInt(7, config.boost());
            pstmt.setString(8, entry.getState().name());
            pstmt.setLong(9, entry.getOrderedAt());
            pstmt.execute();
            ResultSet rs = pstmt.getGeneratedKeys();
            rs.next();
            entry.setId(rs.getLong(1));

            PreparedStatement additionalPstmt = con.prepareStatement("INSERT INTO order_history_additional_ingredients " +
                    "(order_id, ingredient_id, ingredient_name, amount) VALUES (?, ?, ?, ?)");
            for (AdditionalIngredient additional : config.additionalIngredients()) {
                additionalPstmt.setLong(1, entry.getId());
                additionalPstmt.setLong(2, additional.ingredient().id());
                additionalPstmt.setString(3, additional.ingredient().name());
                additionalPstmt.setInt(4, additional.amount());
                additionalPstmt.addBatch();
            }
            additionalPstmt.executeBatch();

            PreparedStatement replacementPstmt = con.prepareStatement("INSERT INTO order_history_group_replacements " +
                    "(order_id, ingredient_group_id, ingredient_group_name, ingredient_id, ingredient_name) VALUES (?, ?, ?, ?, ?)");
            for (Replacement replacement : config.ingredientGroupReplacements()) {
                replacementPstmt.setLong(1, entry.getId());
                replacementPstmt.setLong(2, replacement.ingredientGroup().id());
                replacementPstmt.setString(3, replacement.ingredientGroup().name());
                replacementPstmt.setLong(4, replacement.selectedReplacement().id());
                replacementPstmt.setString(5, replacement.selectedReplacement().name());
                replacementPstmt.addBatch();
            }
            replacementPstmt.executeBatch();

            PreparedStatement ingredientPstmt = con.prepareStatement("INSERT INTO order_history_ingredients (order_id, ingredient_id, amount) VALUES (?, ?, ?)");
            for (Map.Entry<Long, Integer> dispensed : dispensedAmountByIngredientId.entrySet()) {
                ingredientPstmt.setLong(1, entry.getId());
                ingredientPstmt.setLong(2, dispensed.getKey());
                ingredientPstmt.setInt(3, dispensed.getValue());
                ingredientPstmt.addBatch();
            }
            ingredientPstmt.executeBatch();
            return entry;
        });
    }

    // menuCollectionId: only orders of recipes in that collection (event mode), null: all orders
    private static final String IN_MENU = "(? IS NULL OR oh.recipe_id IN " +
            "(SELECT recipe_id FROM collection_recipes WHERE collection_id = ?))";

    // userId: only the orders of that user, null: of all users
    private static final String OF_USER = "(? IS NULL OR oh.user_id = ?)";

    /** Newest first */
    public List<OrderHistoryEntry> find(Long menuCollectionId, Long userId, int limit, int offset) {
        return getJdbcTemplate().execute((ConnectionCallback<List<OrderHistoryEntry>>) con -> {
            PreparedStatement pstmt = con.prepareStatement("SELECT oh.*, u.username, g.name AS glass_name FROM order_history oh " +
                    "LEFT JOIN users u ON u.id = oh.user_id LEFT JOIN glasses g ON g.id = oh.glass_id " +
                    "WHERE " + IN_MENU + " AND " + OF_USER + " ORDER BY oh.ordered_at DESC, oh.id DESC LIMIT ? OFFSET ?");
            pstmt.setObject(1, menuCollectionId);
            pstmt.setObject(2, menuCollectionId);
            pstmt.setObject(3, userId);
            pstmt.setObject(4, userId);
            pstmt.setInt(5, limit);
            pstmt.setInt(6, offset);
            ResultSet rs = pstmt.executeQuery();
            List<OrderHistoryEntry> entries = new ArrayList<>();
            while (rs.next()) {
                entries.add(parseRs(rs));
            }
            if (entries.isEmpty()) {
                return entries;
            }
            // the additional ingredients and group replacements of all entries of the page, one query each
            Map<Long, OrderConfiguration> configById = entries.stream()
                    .collect(Collectors.toMap(OrderHistoryEntry::getId, OrderHistoryEntry::getOrderConfiguration));
            String inIds = configById.keySet().stream().map(String::valueOf).collect(Collectors.joining(",", "(", ")"));
            rs = con.prepareStatement("SELECT * FROM order_history_additional_ingredients WHERE order_id IN " + inIds +
                    " ORDER BY rowid").executeQuery();
            while (rs.next()) {
                configById.get(rs.getLong("order_id")).additionalIngredients().add(new AdditionalIngredient(
                        new Ref(getLongOrNull(rs, "ingredient_id"), rs.getString("ingredient_name")), rs.getInt("amount")));
            }
            rs = con.prepareStatement("SELECT * FROM order_history_group_replacements WHERE order_id IN " + inIds +
                    " ORDER BY rowid").executeQuery();
            while (rs.next()) {
                configById.get(rs.getLong("order_id")).ingredientGroupReplacements().add(new Replacement(
                        new Ref(getLongOrNull(rs, "ingredient_group_id"), rs.getString("ingredient_group_name")),
                        new Ref(getLongOrNull(rs, "ingredient_id"), rs.getString("ingredient_name"))));
            }
            return entries;
        });
    }

    public long count(Long menuCollectionId, Long userId) {
        return getJdbcTemplate().execute((ConnectionCallback<Long>) con -> {
            PreparedStatement pstmt = con.prepareStatement("SELECT count(*) FROM order_history oh WHERE " + IN_MENU + " AND " + OF_USER);
            pstmt.setObject(1, menuCollectionId);
            pstmt.setObject(2, menuCollectionId);
            pstmt.setObject(3, userId);
            pstmt.setObject(4, userId);
            ResultSet rs = pstmt.executeQuery();
            rs.next();
            return rs.getLong(1);
        });
    }

    public long countFinished(Long menuCollectionId, long from, long to) {
        return getJdbcTemplate().execute((ConnectionCallback<Long>) con -> {
            PreparedStatement pstmt = con.prepareStatement("SELECT count(*) FROM order_history oh " +
                    "WHERE state = 'FINISHED' AND ordered_at BETWEEN ? AND ? AND " + IN_MENU);
            pstmt.setLong(1, from);
            pstmt.setLong(2, to);
            pstmt.setObject(3, menuCollectionId);
            pstmt.setObject(4, menuCollectionId);
            ResultSet rs = pstmt.executeQuery();
            rs.next();
            return rs.getLong(1);
        });
    }

    /** Most dispensed first */
    public List<OrderStatistics.DispensedIngredient> findDispensedIngredients(Long menuCollectionId, long from, long to) {
        return getJdbcTemplate().execute((ConnectionCallback<List<OrderStatistics.DispensedIngredient>>) con -> {
            PreparedStatement pstmt = con.prepareStatement("SELECT i.name, i.unit, sum(ohi.amount) AS amount " +
                    "FROM order_history_ingredients ohi JOIN order_history oh ON oh.id = ohi.order_id " +
                    "JOIN ingredients i ON i.id = ohi.ingredient_id WHERE oh.ordered_at BETWEEN ? AND ? AND " + IN_MENU +
                    " GROUP BY i.id ORDER BY amount DESC, i.name");
            pstmt.setLong(1, from);
            pstmt.setLong(2, to);
            pstmt.setObject(3, menuCollectionId);
            pstmt.setObject(4, menuCollectionId);
            ResultSet rs = pstmt.executeQuery();
            List<OrderStatistics.DispensedIngredient> result = new ArrayList<>();
            while (rs.next()) {
                String unit = rs.getString("unit");
                // automated ingredients have no unit, they are always measured in ml
                result.add(new OrderStatistics.DispensedIngredient(rs.getString("name"),
                        unit == null ? Ingredient.Unit.MILLILITER : Ingredient.Unit.valueOf(unit), rs.getLong("amount")));
            }
            return result;
        });
    }

    /** Finished orders only, most ordered first */
    public List<OrderStatistics.OrderedRecipe> findMostOrderedRecipes(Long menuCollectionId, long from, long to, int limit) {
        return getJdbcTemplate().execute((ConnectionCallback<List<OrderStatistics.OrderedRecipe>>) con -> {
            // orders of deleted recipes (no ids anymore) are grouped by name
            PreparedStatement pstmt = con.prepareStatement("SELECT recipe_id, ingredient_id, max(recipe_name) AS recipe_name, " +
                    "count(*) AS count FROM order_history oh WHERE state = 'FINISHED' AND ordered_at BETWEEN ? AND ? AND " + IN_MENU +
                    " GROUP BY recipe_id, ingredient_id, CASE WHEN recipe_id IS NULL AND ingredient_id IS NULL THEN recipe_name END " +
                    "ORDER BY count DESC, recipe_name LIMIT ?");
            pstmt.setLong(1, from);
            pstmt.setLong(2, to);
            pstmt.setObject(3, menuCollectionId);
            pstmt.setObject(4, menuCollectionId);
            pstmt.setInt(5, limit);
            ResultSet rs = pstmt.executeQuery();
            List<OrderStatistics.OrderedRecipe> result = new ArrayList<>();
            while (rs.next()) {
                result.add(new OrderStatistics.OrderedRecipe(getLongOrNull(rs, "recipe_id"), getLongOrNull(rs, "ingredient_id"),
                        rs.getString("recipe_name"), rs.getLong("count")));
            }
            return result;
        });
    }

    private OrderHistoryEntry parseRs(ResultSet rs) throws SQLException {
        OrderHistoryEntry entry = new OrderHistoryEntry();
        entry.setId(rs.getLong("id"));
        entry.setUsername(rs.getString("username"));
        entry.setRecipeId(getLongOrNull(rs, "recipe_id"));
        entry.setIngredientId(getLongOrNull(rs, "ingredient_id"));
        entry.setRecipeName(rs.getString("recipe_name"));
        entry.setGlassId(getLongOrNull(rs, "glass_id"));
        entry.setGlassName(rs.getString("glass_name"));
        entry.setOrderConfiguration(new OrderConfiguration(rs.getInt("amount_ordered_ml"), rs.getInt("boost"),
                new ArrayList<>(), new ArrayList<>()));
        entry.setState(CocktailProgress.State.valueOf(rs.getString("state")));
        entry.setOrderedAt(rs.getLong("ordered_at"));
        return entry;
    }

    private static Long getLongOrNull(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }
}
