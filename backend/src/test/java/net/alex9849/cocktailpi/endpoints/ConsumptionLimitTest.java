package net.alex9849.cocktailpi.endpoints;

import net.alex9849.cocktailpi.model.FeasibilityReport;
import net.alex9849.cocktailpi.model.user.ConsumptionLimit;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.service.ConsumptionLimitService;
import net.alex9849.cocktailpi.service.IngredientService;
import net.alex9849.cocktailpi.testsupport.ApiClient;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.*;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

@IntegrationTest
class ConsumptionLimitTest {
    @LocalServerPort int port;
    @Autowired ConsumptionLimitService limits;
    @Autowired IngredientService ingredients;
    @Autowired JdbcTemplate jdbc;

    @Test
    void limitsApplyToIndividualAndGroupAcrossOrdersAndCannotBeChangedByUser() {
        ApiClient admin = ApiClient.login(port, "admin", "123456");
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        long group = createIngredient(admin, Map.of("type", "group", "name", "Soda " + suffix));
        long cola = createIngredient(admin, liquid("Cola " + suffix, group));
        long sprite = createIngredient(admin, liquid("Sprite " + suffix, group));
        long water = createIngredient(admin, Map.of("type", "automated", "name", "Water " + suffix,
                "alcoholContent", 0, "bottleSize", 1000, "pumpTimeMultiplier", 1));
        long userId = -1;
        try {
            var user = new HashMap<String, Object>(Map.of("username", "limit" + suffix, "password", "123456",
                    "adminLevel", ERole.ROLE_USER.getLevel(), "accountNonLocked", true));
            user.put("consumptionLimits", List.of(
                    Map.of("ingredientId", cola, "period", "DAILY", "amountMl", 200),
                    Map.of("ingredientId", group, "period", "DAILY", "amountMl", 300)));
            var created = admin.post("/api/user/", user);
            assertThat(created.status()).isEqualTo(201);
            userId = created.id();
            final long id = userId;
            assertThat(admin.get("/api/user/" + id).body().get("consumptionLimits").size()).isEqualTo(2);
            ApiClient client = ApiClient.login(port, "limit" + suffix, "123456");
            user.put("consumptionLimits", List.of());
            assertThat(client.put("/api/user/current", Map.of("userDto", user, "updatePassword", false)).status()).isEqualTo(200);
            assertThat(limits.get(id)).hasSize(2);

            long now = System.currentTimeMillis();
            long historyId = jdbc.queryForObject("""
                    INSERT INTO order_history(user_id, recipe_name, amount_ordered_ml, boost, state, ordered_at)
                    VALUES (?, 'Test', 100, 100, 'CANCELLED', ?) RETURNING id
                    """, Long.class, id, now);
            jdbc.update("INSERT INTO order_history_ingredients VALUES (?, ?, ?)", historyId, cola, 100);
            String first = limits.reserve(id, report(cola, 100), now);
            assertThatThrownBy(() -> limits.reserve(id, report(cola, 1), now))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> limits.reserve(id, report(sprite, 101), now))
                    .isInstanceOf(IllegalArgumentException.class);
            String second = limits.reserve(id, report(sprite, 100), now);
            String unrestricted = limits.reserve(id, report(water, 1000), now);
            limits.release(first);
            limits.release(second);
            limits.release(unrestricted);
            assertThat(limits.reserve(id, report(cola, 100), now)).isNotBlank();

            user.put("consumptionLimits", List.of(Map.of("ingredientId", cola, "period", "DAILY", "amountMl", -1)));
            assertThat(admin.put("/api/user/" + id, Map.of("userDto", user, "updatePassword", false)).status()).isEqualTo(400);
            assertThat(limits.get(id)).hasSize(2);
        } finally {
            if (userId != -1) {
                jdbc.update("DELETE FROM order_history WHERE user_id = ?", userId);
                admin.delete("/api/user/" + userId);
            }
            for (long id : List.of(cola, sprite, water, group)) admin.delete("/api/ingredient/" + id);
        }
    }

    @Test
    void calendarPeriodsUseLocalMidnightAndMonday() {
        ZoneId zone = ZoneId.of("America/Los_Angeles");
        long time = Instant.parse("2026-12-09T20:00:00Z").toEpochMilli();
        assertThat(ConsumptionLimit.Period.DAILY.start(time, zone)).isEqualTo(Instant.parse("2026-12-09T08:00:00Z").toEpochMilli());
        assertThat(ConsumptionLimit.Period.WEEKLY.start(time, zone)).isEqualTo(Instant.parse("2026-12-07T08:00:00Z").toEpochMilli());
        assertThat(ConsumptionLimit.Period.MONTHLY.start(time, zone)).isEqualTo(Instant.parse("2026-12-01T08:00:00Z").toEpochMilli());
    }

    private FeasibilityReport report(long ingredient, int amount) {
        var report = new FeasibilityReport();
        var item = new FeasibilityReport.RequiredIngredient();
        item.setIngredient(ingredients.getIngredient(ingredient));
        item.setAmountRequired(amount);
        report.setRequiredIngredients(Set.of(item));
        return report;
    }

    private static long createIngredient(ApiClient admin, Map<String, Object> dto) {
        var response = admin.multipart("POST", "/api/ingredient/", "ingredient", dto);
        assertThat(response.status()).isEqualTo(201);
        return response.id();
    }

    private static Map<String, Object> liquid(String name, long parent) {
        return Map.of("type", "automated", "name", name, "parentGroupId", parent,
                "alcoholContent", 0, "bottleSize", 1000, "pumpTimeMultiplier", 1);
    }
}
