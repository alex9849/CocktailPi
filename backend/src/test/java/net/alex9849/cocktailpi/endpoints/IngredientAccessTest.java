package net.alex9849.cocktailpi.endpoints;

import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.testsupport.ApiClient;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
class IngredientAccessTest {
    @LocalServerPort private int port;

    private static Map<String, Object> map(Object... values) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i += 2) result.put((String) values[i], values[i+1]);
        return result;
    }

    private long tier(ApiClient admin, String name) {
        assertThat(admin.post("/api/ingredientaccess/", map("name", name)).status()).isEqualTo(200);
        return admin.get("/api/ingredientaccess/").body().valueStream()
                .filter(t -> name.equals(t.get("name").asString())).findFirst().orElseThrow().get("id").asLong();
    }

    private long ingredient(ApiClient admin, String name, Long parent, long access) {
        var result = admin.multipart("POST", "/api/ingredient/", "ingredient", map("type", "automated", "name", name,
                "parentGroupId", parent, "alcoholContent", 40, "bottleSize", 700, "pumpTimeMultiplier", 1,
                "unit", "ml", "ingredientAccessId", access));
        assertThat(result.status()).isEqualTo(201);
        return result.id();
    }

    private long recipe(ApiClient admin, String name, long ingredient) {
        var result = admin.multipart("POST", "/api/recipe/", "recipe", map("name", name,
                "ownerId", admin.get("/api/user/current").id(), "description", "test", "categoryIds", List.of(),
                "productionSteps", List.of(map("type", "addIngredients", "stepIngredients", List.of(
                        map("ingredientId", ingredient, "amount", 50, "scale", true))))));
        assertThat(result.status()).isEqualTo(201);
        return result.id();
    }

    private Map<String, Object> order(List<?> replacements, List<?> extras) {
        return map("amountOrderedInMl", 100, "ingredientGroupReplacements", replacements,
                "customisations", map("boost", 100, "additionalIngredients", extras));
    }

    @Test
    void hierarchyMenuOrderProtectionAndReassignment() {
        ApiClient admin = ApiClient.login(port, "admin", "123456");
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        long low = tier(admin, "Low " + suffix);
        long high = tier(admin, "High " + suffix);
        var created = admin.post("/api/user/", map("username", "acc" + suffix, "password", "1234567",
                "adminLevel", ERole.ROLE_USER.getLevel(), "accountNonLocked", true, "ingredientAccessId", low));
        assertThat(created.status()).isEqualTo(201);
        long userId = created.id();
        ApiClient user = ApiClient.login(port, "acc" + suffix, "1234567");
        var group = admin.multipart("POST", "/api/ingredient/", "ingredient", map("type", "group", "name", "Group " + suffix));
        assertThat(group.status()).isEqualTo(201);
        long allowed = ingredient(admin, "Allowed " + suffix, group.id(), low);
        long restricted = ingredient(admin, "Restricted " + suffix, group.id(), high);
        long unrestricted = ingredient(admin, "Default " + suffix, null, 0);
        long a = recipe(admin, "Low " + suffix, allowed);
        long r = recipe(admin, "High " + suffix, restricted);
        long g = recipe(admin, "Group " + suffix, group.id());
        long u = recipe(admin, "Default " + suffix, unrestricted);
        try {
            assertThat(user.get("/api/ingredientaccess/").status()).isEqualTo(403);
            assertThat(user.get("/api/user/current").body().get("ingredientAccessId").asLong()).isEqualTo(low);
            assertThat(user.get("/api/recipe/?searchName=" + suffix).body().get("content").valueStream()
                    .map(x -> x.get("id").asLong()).toList()).containsExactlyInAnyOrder(a, g, u);
            assertThat(user.get("/api/recipe/" + r).status()).isEqualTo(404);
            assertThat(user.get("/api/recipe/" + r + "?forManagement=true").status()).isEqualTo(404);
            var rejectedOrder = user.put("/api/cocktail/" + r, order(List.of(), List.of()));
            assertThat(rejectedOrder.status()).as("Order response: %s", rejectedOrder.body()).isEqualTo(403);
            assertThat(user.put("/api/cocktail/" + r + "/feasibility", order(List.of(), List.of())).status()).isEqualTo(403);
            assertThat(user.put("/api/cocktail/" + restricted + "?isIngredient=true", order(List.of(), List.of())).status()).isEqualTo(403);
            assertThat(user.put("/api/cocktail/" + g, order(List.of(map("ingredientGroupId", group.id(), "replacementId", restricted)), List.of())).status()).isEqualTo(403);
            assertThat(user.put("/api/cocktail/" + a, order(List.of(), List.of(map("ingredientId", restricted, "amount", 10)))).status()).isEqualTo(403);
            assertThat(user.get("/api/ingredient/?groupChildrenGroupId=" + group.id() + "&forConsumption=true&filterIngredientGroups=true")
                    .body().valueStream().map(i -> i.get("id").asLong()).toList()).containsExactly(allowed);
            assertThat(user.put("/api/user/current", map("updatePassword", false, "userDto", map("username", "acc" + suffix,
                    "password", "1234567", "adminLevel", 1, "accountNonLocked", true, "ingredientAccessId", 0))).status()).isEqualTo(200);
            assertThat(user.get("/api/user/current").body().get("ingredientAccessId").asLong()).isEqualTo(low);
            // Deletion without reassignment must fail. Explicit reassignment is atomic.
            assertThat(admin.delete("/api/ingredientaccess/" + low, map()).status()).isEqualTo(400);
            assertThat(admin.delete("/api/ingredientaccess/" + low, map("users", high, "ingredients", 0)).status()).isEqualTo(200);
            assertThat(user.get("/api/user/current").body().get("ingredientAccessId").asLong()).isEqualTo(high);
            assertThat(user.get("/api/recipe/" + r).status()).isEqualTo(200);
        } finally {
            for (long id : List.of(a, r, g, u)) admin.delete("/api/recipe/" + id);
            for (long id : List.of(allowed, restricted, unrestricted, group.id())) admin.delete("/api/ingredient/" + id);
            admin.delete("/api/user/" + userId);
            admin.delete("/api/ingredientaccess/" + low, map("users", 0, "ingredients", 0));
            admin.delete("/api/ingredientaccess/" + high, map("users", 0, "ingredients", 0));
        }
    }
}
