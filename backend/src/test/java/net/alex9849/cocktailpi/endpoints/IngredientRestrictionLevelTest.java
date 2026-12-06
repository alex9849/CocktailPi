package net.alex9849.cocktailpi.endpoints;

import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.testsupport.ApiClient;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Users without a level may use everything, the levels further down are more restricted. An ingredient on a level is
 * available to the users of that level and the ones above, an ingredient without a level to everyone.
 */
@IntegrationTest
class IngredientRestrictionLevelTest {
    private static final String PASSWORD = "secret123";
    private static final Map<String, Object> ORDER = Map.of("amountOrderedInMl", 100, "ingredientGroupReplacements", List.of(),
            "customisations", Map.of("boost", 100, "additionalIngredients", List.of()));

    @LocalServerPort private int port;

    private ApiClient admin;
    private String suffix;
    private long high, low;
    private long group, lowIngredient, highIngredient, baseIngredient;
    private long lowRecipe, highRecipe, groupRecipe, baseRecipe;
    private final List<Long> users = new ArrayList<>();
    private final List<Long> levels = new ArrayList<>();

    @BeforeEach
    void setUp() {
        suffix = UUID.randomUUID().toString().substring(0, 6);
        admin = ApiClient.login(port, "admin", "123456");
        high = level("High " + suffix);
        low = level("Low " + suffix);
        group = ingredient(Map.of("type", "group", "name", "Group " + suffix));
        lowIngredient = ingredient("Low", group, low);
        highIngredient = ingredient("High", group, high);
        baseIngredient = ingredient("Base", null, null);
        lowRecipe = recipe("Low", lowIngredient);
        highRecipe = recipe("High", highIngredient);
        groupRecipe = recipe("Group", group);
        baseRecipe = recipe("Base", baseIngredient);
    }

    @AfterEach
    void tearDown() {
        for (long id : List.of(lowRecipe, highRecipe, groupRecipe, baseRecipe)) {
            admin.delete("/api/recipe/" + id);
        }
        for (long id : List.of(lowIngredient, highIngredient, baseIngredient, group)) {
            admin.delete("/api/ingredient/" + id);
        }
        users.forEach(id -> admin.delete("/api/user/" + id));
        levels.forEach(id -> admin.delete("/api/ingredientrestrictionlevel/" + id));
    }

    @Test
    void usersSeeTheRecipesOfTheirLevelAndTheLevelsAbove() {
        assertThat(recipes(user(ERole.ROLE_USER, low))).containsExactlyInAnyOrder(lowRecipe, groupRecipe, baseRecipe);
        assertThat(recipes(user(ERole.ROLE_USER, high))).containsExactlyInAnyOrder(lowRecipe, highRecipe, groupRecipe, baseRecipe);
    }

    @Test
    void usersWithoutLevelSeeEverything() {
        assertThat(recipes(user(ERole.ROLE_USER, null))).containsExactlyInAnyOrder(lowRecipe, highRecipe, groupRecipe, baseRecipe);
    }

    @Test
    void unavailableRecipesCannotBeOpenedOrOrdered() {
        ApiClient lowUser = user(ERole.ROLE_USER, low);
        assertThat(lowUser.get("/api/recipe/" + highRecipe).status()).isEqualTo(403);
        assertThat(lowUser.put("/api/cocktail/" + highRecipe + "/feasibility", ORDER).status()).isEqualTo(403);
        assertThat(lowUser.put("/api/cocktail/" + highRecipe, ORDER).status()).isEqualTo(403);
        assertThat(lowUser.put("/api/cocktail/" + highIngredient + "?isIngredient=true", ORDER).status()).isEqualTo(403);
    }

    @Test
    void groupsWithoutAvailableMembersAndTheirRecipesAreUnavailable() {
        long lockedGroup = ingredient(Map.of("type", "group", "name", "Locked group " + suffix));
        long lockedMember = ingredient("Locked member", lockedGroup, high);
        long lockedGroupRecipe = recipe("Locked group", lockedGroup);
        try {
            ApiClient lowUser = user(ERole.ROLE_USER, low);
            assertThat(lowUser.get("/api/ingredient/?autocomplete=Locked%20group%20" + suffix).body().valueStream().toList()).isEmpty();
            assertThat(lowUser.get("/api/ingredient/?autocomplete=Group%20" + suffix).body().valueStream()
                    .map(found -> found.get("id").asLong()).toList()).contains(group);
            assertThat(recipes(lowUser)).doesNotContain(lockedGroupRecipe).contains(groupRecipe);
            assertThat(lowUser.get("/api/recipe/" + lockedGroupRecipe).status()).isEqualTo(403);
        } finally {
            admin.delete("/api/recipe/" + lockedGroupRecipe);
            admin.delete("/api/ingredient/" + lockedMember);
            admin.delete("/api/ingredient/" + lockedGroup);
        }
    }

    @Test
    void unavailableIngredientsCannotBeChosenInAnOrder() {
        ApiClient lowUser = user(ERole.ROLE_USER, low);
        assertThat(lowUser.put("/api/cocktail/" + groupRecipe + "/feasibility", order(Map.of("ingredientGroupReplacements",
                List.of(Map.of("ingredientGroupId", group, "replacementId", highIngredient))))).status()).isEqualTo(400);
        assertThat(lowUser.put("/api/cocktail/" + lowRecipe + "/feasibility", order(Map.of("customisations", Map.of("boost", 100,
                "additionalIngredients", List.of(Map.of("ingredientId", highIngredient, "amount", 10)))))).status()).isEqualTo(400);
    }

    @Test
    void ingredientListsOnlyContainAvailableIngredients() {
        assertThat(user(ERole.ROLE_USER, low).get("/api/ingredient/?filterIngredientGroups=true&groupChildrenGroupId=" + group)
                .body().valueStream().map(i -> i.get("id").asLong()).toList()).containsExactly(lowIngredient);
    }

    @Test
    void automaticGroupReplacementSkipsUnavailableIngredients() {
        admin.put("/api/ingredient/" + lowIngredient + "/bar", null);
        admin.put("/api/ingredient/" + highIngredient + "/bar", null);
        assertThat(user(ERole.ROLE_USER, low).put("/api/cocktail/" + groupRecipe + "/feasibility", ORDER).body()
                .get("ingredientGroupReplacements").get(0).get("selectedReplacement").get("id").asLong()).isEqualTo(lowIngredient);
    }

    @Test
    void collectionsCountOnlyAvailableRecipes() {
        long collection = admin.post("/api/collection/", Map.of("name", "C" + suffix, "description", "x", "completed", false)).id();
        try {
            admin.post("/api/collection/" + collection + "/add", lowRecipe);
            admin.post("/api/collection/" + collection + "/add", highRecipe);
            assertThat(user(ERole.ROLE_USER, low).get("/api/collection/" + collection).body().get("size").asInt()).isEqualTo(1);
            assertThat(admin.get("/api/collection/" + collection).body().get("size").asInt()).isEqualTo(2);
        } finally {
            admin.delete("/api/collection/" + collection);
        }
    }

    @Test
    void movingALevelUpMakesTheIngredientsOfTheLevelsBelowAvailable() {
        ApiClient lowUser = user(ERole.ROLE_USER, low);
        assertThat(admin.put("/api/ingredientrestrictionlevel/" + low, Map.of("name", "Low " + suffix, "position", 1)).status()).isEqualTo(200);
        assertThat(recipes(lowUser)).contains(highRecipe);
    }

    @Test
    void levelsStartWithTheUsersAndIngredientsWithoutLevelAndCountTheirMembers() {
        user(ERole.ROLE_USER, low);
        List<JsonNode> levelList = admin.get("/api/ingredientrestrictionlevel/").body().valueStream().toList();
        assertThat(levelList.get(0).get("id").isNull()).isTrue();
        assertThat(levelList.get(0).get("position").asInt()).isZero();
        JsonNode lowLevel = levelList.stream().filter(level -> level.get("id").asLong() == low).findFirst().orElseThrow();
        assertThat(lowLevel.get("nrUsers").asInt()).isEqualTo(1);
        assertThat(lowLevel.get("nrIngredients").asInt()).isEqualTo(1);
    }

    @Test
    void levelNamesAreUniqueIgnoringCase() {
        assertThat(admin.post("/api/ingredientrestrictionlevel/", Map.of("name", "LOW " + suffix)).status()).isEqualTo(400);
    }

    @Test
    void levelsAreForAdminsOnly() {
        assertThat(user(ERole.ROLE_USER, low).get("/api/ingredientrestrictionlevel/").status()).isEqualTo(403);
    }

    @Test
    void usersCannotChangeTheirOwnLevel() {
        ApiClient lowUser = user(ERole.ROLE_USER, low);
        Map<String, Object> userDto = new HashMap<>(Map.of("username", lowUser.get("/api/user/current").body().get("username").asString(),
                "password", PASSWORD, "adminLevel", ERole.ROLE_USER.getLevel(), "accountNonLocked", true));
        userDto.put("restrictionLevelId", null);
        lowUser.put("/api/user/current", Map.of("updatePassword", false, "userDto", userDto));
        assertThat(lowUser.get("/api/user/current").body().get("restrictionLevelId").asLong()).isEqualTo(low);
    }

    @Test
    void deletingALevelRemovesItFromItsUsersAndIngredients() {
        ApiClient lowUser = user(ERole.ROLE_USER, low);
        assertThat(admin.delete("/api/ingredientrestrictionlevel/" + low).status()).isEqualTo(200);
        levels.remove(low);
        assertThat(lowUser.get("/api/user/current").body().get("restrictionLevelId").isNull()).isTrue();
        assertThat(admin.get("/api/ingredient/?autocomplete=Low%20" + suffix).body().get(0).get("restrictionLevelId").isNull()).isTrue();
    }

    private long level(String name) {
        ApiClient.Response response = admin.post("/api/ingredientrestrictionlevel/", Map.of("name", name));
        assertThat(response.status()).isEqualTo(201);
        levels.add(response.id());
        return response.id();
    }

    private long ingredient(String name, Long parent, Long level) {
        Map<String, Object> json = new HashMap<>(Map.of("type", "automated", "name", name + " " + suffix, "alcoholContent", 40,
                "bottleSize", 700, "pumpTimeMultiplier", 1, "unit", "ml"));
        json.put("parentGroupId", parent);
        json.put("restrictionLevelId", level);
        return ingredient(json);
    }

    private long ingredient(Map<String, Object> json) {
        ApiClient.Response response = admin.multipart("POST", "/api/ingredient/", "ingredient", json);
        assertThat(response.status()).isEqualTo(201);
        return response.id();
    }

    private long recipe(String name, long ingredient) {
        ApiClient.Response response = admin.multipart("POST", "/api/recipe/", "recipe", Map.of("name", name + " " + suffix,
                "ownerId", admin.get("/api/user/current").id(), "description", "test", "categoryIds", List.of(),
                "productionSteps", List.of(Map.of("type", "addIngredients", "stepIngredients", List.of(
                        Map.of("ingredientId", ingredient, "amount", 50, "scale", true))))));
        assertThat(response.status()).isEqualTo(201);
        return response.id();
    }

    private ApiClient user(ERole role, Long level) {
        String username = "u" + role.getLevel() + suffix + level;
        Map<String, Object> userDto = new HashMap<>(Map.of("username", username, "password", PASSWORD, "adminLevel", role.getLevel(),
                "accountNonLocked", true));
        userDto.put("restrictionLevelId", level);
        ApiClient.Response created = admin.post("/api/user/", userDto);
        assertThat(created.status()).isEqualTo(201);
        users.add(created.id());
        return ApiClient.login(port, username, PASSWORD);
    }

    private List<Long> recipes(ApiClient client) {
        return client.get("/api/recipe/?searchName=" + suffix).body().get("content")
                .valueStream().map(recipe -> recipe.get("id").asLong()).toList();
    }

    private static Map<String, Object> order(Map<String, Object> changes) {
        Map<String, Object> order = new HashMap<>(ORDER);
        order.putAll(changes);
        return order;
    }
}
