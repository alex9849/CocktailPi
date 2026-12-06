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
 * A level works like a clearance: users may use the ingredients without a level and the ones up to their own level.
 * Users without a level only the ingredients without one, admins everything.
 */
@IntegrationTest
class IngredientRestrictionLevelTest {
    private static final String PASSWORD = "secret123";
    private static final Map<String, Object> ORDER = Map.of("amountOrderedInMl", 100, "ingredientGroupReplacements", List.of(),
            "customisations", Map.of("boost", 100, "additionalIngredients", List.of()));

    @LocalServerPort private int port;

    private ApiClient admin;
    private String suffix;
    private long restricted, superRestricted;
    private long group, restrictedIngredient, superIngredient, baseIngredient;
    private long restrictedRecipe, superRecipe, groupRecipe, baseRecipe;
    private final List<Long> users = new ArrayList<>();
    private final List<Long> levels = new ArrayList<>();

    @BeforeEach
    void setUp() {
        suffix = UUID.randomUUID().toString().substring(0, 6);
        admin = ApiClient.login(port, "admin", "123456");
        restricted = level("Restricted " + suffix);
        superRestricted = level("Super " + suffix);
        group = ingredient(Map.of("type", "group", "name", "Group " + suffix));
        restrictedIngredient = ingredient("Restricted", group, restricted);
        superIngredient = ingredient("Super", group, superRestricted);
        baseIngredient = ingredient("Base", null, null);
        restrictedRecipe = recipe("Restricted", restrictedIngredient);
        superRecipe = recipe("Super", superIngredient);
        groupRecipe = recipe("Group", group);
        baseRecipe = recipe("Base", baseIngredient);
    }

    @AfterEach
    void tearDown() {
        for (long id : List.of(restrictedRecipe, superRecipe, groupRecipe, baseRecipe)) {
            admin.delete("/api/recipe/" + id);
        }
        for (long id : List.of(restrictedIngredient, superIngredient, baseIngredient, group)) {
            admin.delete("/api/ingredient/" + id);
        }
        users.forEach(id -> admin.delete("/api/user/" + id));
        levels.forEach(id -> admin.delete("/api/ingredientrestrictionlevel/" + id));
    }

    @Test
    void usersSeeTheRecipesWithIngredientsUpToTheirLevel() {
        assertThat(recipes(user(ERole.ROLE_USER, restricted))).containsExactlyInAnyOrder(restrictedRecipe, groupRecipe, baseRecipe);
        assertThat(recipes(user(ERole.ROLE_USER, superRestricted))).containsExactlyInAnyOrder(restrictedRecipe, superRecipe, groupRecipe, baseRecipe);
    }

    @Test
    void usersWithoutLevelOnlySeeTheRecipesWithIngredientsWithoutLevel() {
        assertThat(recipes(user(ERole.ROLE_USER, null))).containsExactly(baseRecipe);
    }

    @Test
    void fullAccessUsersSeeEverything() {
        long fullAccess = fullAccessLevel().get("id").asLong();
        long fullAccessIngredient = ingredient("Full access", null, fullAccess);
        long fullAccessRecipe = recipe("Full access", fullAccessIngredient);
        try {
            assertThat(recipes(user(ERole.ROLE_USER, fullAccess))).containsExactlyInAnyOrder(restrictedRecipe, superRecipe, groupRecipe,
                    baseRecipe, fullAccessRecipe);
            assertThat(recipes(user(ERole.ROLE_USER, superRestricted))).doesNotContain(fullAccessRecipe);
        } finally {
            admin.delete("/api/recipe/" + fullAccessRecipe);
            admin.delete("/api/ingredient/" + fullAccessIngredient);
        }
    }

    @Test
    void fullAccessStaysTheLastLevelAndCannotBeChanged() {
        List<JsonNode> levelList = admin.get("/api/ingredientrestrictionlevel/").body().valueStream().toList();
        JsonNode fullAccess = levelList.get(levelList.size() - 1);
        assertThat(fullAccess.get("position").asInt()).isEqualTo(Integer.MAX_VALUE);
        assertThat(levelList.get(levelList.size() - 2).get("id").asLong()).isEqualTo(superRestricted);
        assertThat(admin.put("/api/ingredientrestrictionlevel/" + fullAccess.get("id").asLong(),
                Map.of("name", "Renamed " + suffix, "position", 1)).status()).isEqualTo(400);
        assertThat(admin.delete("/api/ingredientrestrictionlevel/" + fullAccess.get("id").asLong()).status()).isEqualTo(400);
        assertThat(admin.put("/api/ingredientrestrictionlevel/" + restricted,
                Map.of("name", "Restricted " + suffix, "position", 99)).status()).isEqualTo(200);
        assertThat(fullAccessLevel().get("id").asLong())
                .isEqualTo(fullAccess.get("id").asLong());
    }

    @Test
    void adminsSeeEverything() {
        assertThat(recipes(user(ERole.ROLE_ADMIN, null))).containsExactlyInAnyOrder(restrictedRecipe, superRecipe, groupRecipe, baseRecipe);
    }

    @Test
    void unavailableRecipesCannotBeOpenedOrOrdered() {
        ApiClient restrictedUser = user(ERole.ROLE_USER, restricted);
        assertThat(restrictedUser.get("/api/recipe/" + superRecipe).status()).isEqualTo(403);
        assertThat(restrictedUser.put("/api/cocktail/" + superRecipe + "/feasibility", ORDER).status()).isEqualTo(403);
        assertThat(restrictedUser.put("/api/cocktail/" + superRecipe, ORDER).status()).isEqualTo(403);
        assertThat(restrictedUser.put("/api/cocktail/" + superIngredient + "?isIngredient=true", ORDER).status()).isEqualTo(403);
    }

    @Test
    void unavailableIngredientsCannotBeChosenInAnOrder() {
        ApiClient restrictedUser = user(ERole.ROLE_USER, restricted);
        assertThat(restrictedUser.put("/api/cocktail/" + groupRecipe + "/feasibility", order(Map.of("ingredientGroupReplacements",
                List.of(Map.of("ingredientGroupId", group, "replacementId", superIngredient))))).status()).isEqualTo(400);
        assertThat(restrictedUser.put("/api/cocktail/" + restrictedRecipe + "/feasibility", order(Map.of("customisations", Map.of("boost", 100,
                "additionalIngredients", List.of(Map.of("ingredientId", superIngredient, "amount", 10)))))).status()).isEqualTo(400);
    }

    @Test
    void ingredientListsOnlyContainAvailableIngredients() {
        assertThat(user(ERole.ROLE_USER, restricted).get("/api/ingredient/?filterIngredientGroups=true&groupChildrenGroupId=" + group)
                .body().valueStream().map(i -> i.get("id").asLong()).toList()).containsExactly(restrictedIngredient);
    }

    @Test
    void groupsWithoutAvailableMembersAndTheirRecipesAreUnavailable() {
        long lockedGroup = ingredient(Map.of("type", "group", "name", "Locked group " + suffix));
        long lockedMember = ingredient("Locked member", lockedGroup, superRestricted);
        long lockedGroupRecipe = recipe("Locked group", lockedGroup);
        try {
            ApiClient restrictedUser = user(ERole.ROLE_USER, restricted);
            assertThat(restrictedUser.get("/api/ingredient/?autocomplete=Locked%20group%20" + suffix).body().valueStream().toList()).isEmpty();
            assertThat(restrictedUser.get("/api/ingredient/?autocomplete=Group%20" + suffix).body().valueStream()
                    .map(found -> found.get("id").asLong()).toList()).contains(group);
            assertThat(recipes(restrictedUser)).doesNotContain(lockedGroupRecipe).contains(groupRecipe);
            assertThat(restrictedUser.get("/api/recipe/" + lockedGroupRecipe).status()).isEqualTo(403);
        } finally {
            admin.delete("/api/recipe/" + lockedGroupRecipe);
            admin.delete("/api/ingredient/" + lockedMember);
            admin.delete("/api/ingredient/" + lockedGroup);
        }
    }

    @Test
    void automaticGroupReplacementSkipsUnavailableIngredients() {
        admin.put("/api/ingredient/" + restrictedIngredient + "/bar", null);
        admin.put("/api/ingredient/" + superIngredient + "/bar", null);
        assertThat(user(ERole.ROLE_USER, restricted).put("/api/cocktail/" + groupRecipe + "/feasibility", ORDER).body()
                .get("ingredientGroupReplacements").get(0).get("selectedReplacement").get("id").asLong()).isEqualTo(restrictedIngredient);
    }

    @Test
    void collectionsCountOnlyAvailableRecipes() {
        long collection = admin.post("/api/collection/", Map.of("name", "C" + suffix, "description", "x", "completed", false)).id();
        try {
            admin.post("/api/collection/" + collection + "/add", restrictedRecipe);
            admin.post("/api/collection/" + collection + "/add", superRecipe);
            assertThat(user(ERole.ROLE_USER, restricted).get("/api/collection/" + collection).body().get("size").asInt()).isEqualTo(1);
            assertThat(admin.get("/api/collection/" + collection).body().get("size").asInt()).isEqualTo(2);
        } finally {
            admin.delete("/api/collection/" + collection);
        }
    }

    @Test
    void movingALevelUpGivesItsUsersTheIngredientsOfTheLevelsItPasses() {
        ApiClient restrictedUser = user(ERole.ROLE_USER, restricted);
        int superPosition = admin.get("/api/ingredientrestrictionlevel/").body().valueStream()
                .filter(level -> level.get("id").asLong() == superRestricted).findFirst().orElseThrow().get("position").asInt();
        assertThat(admin.put("/api/ingredientrestrictionlevel/" + restricted, Map.of("name", "Restricted " + suffix,
                "position", superPosition)).status()).isEqualTo(200);
        assertThat(recipes(restrictedUser)).contains(superRecipe);
    }

    @Test
    void levelsStartWithTheUsersAndIngredientsWithoutLevelAndCountTheirMembers() {
        user(ERole.ROLE_USER, superRestricted);
        List<JsonNode> levelList = admin.get("/api/ingredientrestrictionlevel/").body().valueStream().toList();
        assertThat(levelList.get(0).get("id").isNull()).isTrue();
        assertThat(levelList.get(0).get("position").asInt()).isZero();
        JsonNode superLevel = levelList.stream().filter(level -> level.get("id").asLong() == superRestricted).findFirst().orElseThrow();
        assertThat(superLevel.get("nrUsers").asInt()).isEqualTo(1);
        assertThat(superLevel.get("nrIngredients").asInt()).isEqualTo(1);
    }

    @Test
    void theSeedDataMarksTheAlcoholicIngredients() {
        JsonNode alcohol = admin.get("/api/ingredientrestrictionlevel/").body().valueStream()
                .filter(level -> "Alcohol".equals(level.get("name").asString())).findFirst().orElseThrow();
        assertThat(ingredientLevel("Absolut Vodka")).isEqualTo(alcohol.get("id").asLong());
        assertThat(ingredientLevel("Orange Juice")).isNull();
    }

    @Test
    void levelNamesAreUniqueIgnoringCase() {
        assertThat(admin.post("/api/ingredientrestrictionlevel/", Map.of("name", "SUPER " + suffix)).status()).isEqualTo(400);
    }

    @Test
    void levelsAreForAdminsOnly() {
        assertThat(user(ERole.ROLE_USER, restricted).get("/api/ingredientrestrictionlevel/").status()).isEqualTo(403);
    }

    @Test
    void usersCannotChangeTheirOwnLevel() {
        ApiClient restrictedUser = user(ERole.ROLE_USER, restricted);
        Map<String, Object> userDto = new HashMap<>(Map.of("username", restrictedUser.get("/api/user/current").body().get("username").asString(),
                "password", PASSWORD, "adminLevel", ERole.ROLE_USER.getLevel(), "accountNonLocked", true));
        userDto.put("restrictionLevelId", superRestricted);
        restrictedUser.put("/api/user/current", Map.of("updatePassword", false, "userDto", userDto));
        assertThat(restrictedUser.get("/api/user/current").body().get("restrictionLevelId").asLong()).isEqualTo(restricted);
    }

    @Test
    void deletingALevelRemovesItFromItsUsersAndIngredients() {
        ApiClient superUser = user(ERole.ROLE_USER, superRestricted);
        assertThat(admin.delete("/api/ingredientrestrictionlevel/" + superRestricted).status()).isEqualTo(200);
        levels.remove(superRestricted);
        assertThat(superUser.get("/api/user/current").body().get("restrictionLevelId").isNull()).isTrue();
        assertThat(admin.get("/api/ingredient/?autocomplete=Super%20" + suffix).body().get(0).get("restrictionLevelId").isNull()).isTrue();
    }

    private Long ingredientLevel(String name) {
        JsonNode ingredient = admin.get("/api/ingredient/?autocomplete=" + name.replace(" ", "%20")).body().valueStream()
                .filter(found -> name.equals(found.get("name").asString())).findFirst().orElseThrow();
        return ingredient.get("restrictionLevelId").isNull() ? null : ingredient.get("restrictionLevelId").asLong();
    }

    private JsonNode fullAccessLevel() {
        List<JsonNode> levelList = admin.get("/api/ingredientrestrictionlevel/").body().valueStream().toList();
        return levelList.get(levelList.size() - 1);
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
