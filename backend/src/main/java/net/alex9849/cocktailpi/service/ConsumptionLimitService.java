package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.FeasibilityReport;
import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;
import net.alex9849.cocktailpi.model.recipe.ingredient.IngredientGroup;
import net.alex9849.cocktailpi.model.user.ConsumptionLimit;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.*;

@Service
@Transactional
public class ConsumptionLimitService {
    private final JdbcTemplate jdbc;
    private final IngredientService ingredients;

    public ConsumptionLimitService(JdbcTemplate jdbc, IngredientService ingredients) {
        this.jdbc = jdbc;
        this.ingredients = ingredients;
    }

    public List<ConsumptionLimit> get(long userId) {
        return jdbc.query("SELECT ingredient_id, period, amount_ml FROM user_consumption_limit WHERE user_id = ? ORDER BY ingredient_id, period",
                (rs, row) -> new ConsumptionLimit(rs.getLong(1), ConsumptionLimit.Period.valueOf(rs.getString(2)), rs.getInt(3)), userId);
    }

    /** Null means an older client has not supplied this field. Empty means remove all limits. */
    public void replace(long userId, List<ConsumptionLimit> limits) {
        if (limits == null) return;
        Set<String> keys = new HashSet<>();
        for (ConsumptionLimit limit : limits) {
            if (limit == null || limit.amountMl() <= 0 || limit.period() == null
                    || !keys.add(limit.ingredientId() + ":" + limit.period())) {
                throw new IllegalArgumentException("Invalid or duplicate consumption limit.");
            }
            Ingredient ingredient = ingredients.getIngredient(limit.ingredientId());
            if (ingredient == null || ingredient.getUnit() != Ingredient.Unit.MILLILITER) {
                throw new IllegalArgumentException("Consumption limits require a liquid ingredient or ingredient group.");
            }
        }
        jdbc.update("DELETE FROM user_consumption_limit WHERE user_id = ?", userId);
        for (ConsumptionLimit limit : limits) {
            jdbc.update("INSERT INTO user_consumption_limit VALUES (?, ?, ?, ?)",
                    userId, limit.ingredientId(), limit.period().name(), limit.amountMl());
        }
    }

    /** Called before production starts, under the machine's global production lock. */
    public String reserve(long userId, FeasibilityReport report, long orderedAt) {
        Map<Long, Integer> required = new HashMap<>();
        for (var item : report.getRequiredIngredients()) {
            if (item.getIngredient().getUnit() == Ingredient.Unit.MILLILITER && item.getAmountRequired() > 0) {
                required.merge(item.getIngredient().getId(), item.getAmountRequired(), Math::addExact);
            }
        }
        for (ConsumptionLimit limit : get(userId)) {
            Ingredient target = ingredients.getIngredient(limit.ingredientId());
            if (target == null) continue;
            Set<Long> ids = new HashSet<>();
            if (target instanceof IngredientGroup group) {
                group.getAddableIngredientChildren().stream()
                        .filter(i -> i.getUnit() == Ingredient.Unit.MILLILITER)
                        .forEach(i -> ids.add(i.getId()));
            } else if (target.getUnit() == Ingredient.Unit.MILLILITER) {
                ids.add(target.getId());
            }
            long requested = ids.stream().mapToLong(id -> required.getOrDefault(id, 0)).sum();
            if (requested == 0) continue;
            long start = limit.period().start(orderedAt, ZoneId.systemDefault());
            long used = 0;
            for (long id : ids) {
                used += jdbc.queryForObject("""
                        SELECT COALESCE(SUM(ohi.amount), 0) FROM order_history_ingredients ohi
                        JOIN order_history oh ON oh.id = ohi.order_id
                        WHERE oh.user_id = ? AND ohi.ingredient_id = ? AND oh.ordered_at >= ?
                        """, Long.class, userId, id, start);
                used += jdbc.queryForObject("""
                        SELECT COALESCE(SUM(amount_ml), 0) FROM consumption_reservation
                        WHERE user_id = ? AND ingredient_id = ? AND ordered_at >= ?
                        """, Long.class, userId, id, start);
            }
            if (used + requested > limit.amountMl()) {
                throw new IllegalArgumentException("Consumption limit reached for " + target.getName()
                        + " (" + limit.period().name() + "): " + Math.max(0, limit.amountMl() - used) + " ml remaining.");
            }
        }
        String token = UUID.randomUUID().toString();
        required.forEach((id, amount) -> jdbc.update("INSERT INTO consumption_reservation VALUES (?, ?, ?, ?, ?)",
                token, userId, id, orderedAt, amount));
        return token;
    }

    public void release(String token) {
        jdbc.update("DELETE FROM consumption_reservation WHERE token = ?", token);
    }
}
