package net.alex9849.cocktailpi.endpoints;

import net.alex9849.cocktailpi.model.cocktail.OrderQueueEntry;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.service.OrderQueueService;
import net.alex9849.cocktailpi.testsupport.ApiClient;
import net.alex9849.cocktailpi.testsupport.ApiClient.Response;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * Create / read / update / delete for every resource through the real REST API, including the ownership checks
 * that are implemented inside the endpoints.
 */
@IntegrationTest
class EndpointCrudTest {
    private static final String PASSWORD = "secret123";

    @LocalServerPort
    private int port;

    @Autowired
    private OrderQueueService orderQueueService;

    private ApiClient superAdmin;   // seeded "admin" user
    private ApiClient admin;
    private ApiClient editor;       // PUMP_INGREDIENT_EDITOR
    private ApiClient creator;      // RECIPE_CREATOR
    private ApiClient otherCreator;
    private ApiClient user;
    private String suffix;

    @BeforeEach
    void setUp() {
        suffix = UUID.randomUUID().toString().substring(0, 6);
        superAdmin = ApiClient.login(port, "admin", "123456");
        admin = createUser("adm", ERole.ROLE_ADMIN);
        editor = createUser("edi", ERole.ROLE_PUMP_INGREDIENT_EDITOR);
        creator = createUser("cre", ERole.ROLE_RECIPE_CREATOR);
        otherCreator = createUser("oth", ERole.ROLE_RECIPE_CREATOR);
        user = createUser("usr", ERole.ROLE_USER);
    }

    private ApiClient createUser(String prefix, ERole role) {
        String username = prefix + suffix;
        Response response = superAdmin.post("/api/user/", Map.of("username", username, "password", PASSWORD,
                "adminLevel", role.getLevel(), "accountNonLocked", true));
        assertThat(response.status()).as("create user " + username).isEqualTo(201);
        return ApiClient.login(port, username, PASSWORD);
    }

    private String name(String base) {
        return base + " " + suffix;
    }

    private static Map<String, Object> map(Object... keyValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    private long createIngredient(String name) {
        Response response = admin.multipart("POST", "/api/ingredient/", "ingredient", map(
                "type", "automated", "name", name, "alcoholContent", 40, "bottleSize", 700,
                "pumpTimeMultiplier", 1, "unit", "ml"));
        assertThat(response.status()).isEqualTo(201);
        return response.id();
    }

    /** The owner is always set to the requesting user by the backend, but the DTO needs an existing user id. */
    private Map<String, Object> recipeJson(String name, long ingredientId, int amount) {
        long anyUserId = superAdmin.get("/api/user/current").id();
        return map("name", name, "ownerId", anyUserId, "description", "test", "categoryIds", List.of(),
                "productionSteps", List.of(map("type", "addIngredients",
                        "stepIngredients", List.of(map("ingredientId", ingredientId, "amount", amount, "scale", true)))));
    }

    // ---------------------------------------------------------------------------------------------------------------

    @Test
    void glassCrud() {
        Response created = admin.post("/api/glass/", map("name", name("Glass"), "size", 250, "default", false,
                "useForSingleIngredients", false));
        assertThat(created.status()).isEqualTo(201);
        long id = created.id();

        assertThat(user.get("/api/glass/" + id).body().get("size").asInt()).isEqualTo(250);
        assertThat(user.get("/api/glass/").body().valueStream().map(g -> g.get("id").asLong())).contains(id);

        assertThat(admin.put("/api/glass/" + id, map("name", name("Glass"), "size", 300, "default", false,
                "useForSingleIngredients", false)).status()).isEqualTo(200);
        assertThat(user.get("/api/glass/" + id).body().get("size").asInt()).isEqualTo(300);

        assertThat(user.delete("/api/glass/" + id).status()).isEqualTo(403);
        assertThat(admin.delete("/api/glass/" + id).status()).isEqualTo(200);
        assertThat(user.get("/api/glass/" + id).status()).isEqualTo(404);
    }

    @Test
    void categoryCrud() {
        assertThat(user.post("/api/category/", map("name", name("Cat"))).status()).isEqualTo(403);
        long id = admin.post("/api/category/", map("name", name("Cat"))).id();

        assertThat(user.get("/api/category/" + id).body().get("name").asString()).isEqualTo(name("Cat"));
        assertThat(admin.put("/api/category/" + id, map("name", name("Cat2"))).status()).isEqualTo(200);
        assertThat(user.get("/api/category/").body().valueStream().map(c -> c.get("name").asString()))
                .contains(name("Cat2"));

        assertThat(admin.delete("/api/category/" + id).status()).isEqualTo(200);
        assertThat(user.get("/api/category/" + id).status()).isEqualTo(404);
    }

    @Test
    void ingredientCrudAndBar() {
        long id = createIngredient(name("Vodka"));

        Response found = user.get("/api/ingredient/?autocomplete=" + suffix);
        assertThat(found.status()).isEqualTo(200);
        assertThat(found.body().valueStream().map(i -> i.get("id").asLong())).containsExactly(id);
        // the unfiltered list of all ingredients is reserved for admins
        assertThat(user.get("/api/ingredient/").status()).isEqualTo(403);
        assertThat(admin.get("/api/ingredient/").status()).isEqualTo(200);

        Response updated = admin.multipart("PUT", "/api/ingredient/" + id, "ingredient", map(
                "type", "automated", "name", name("Vodka"), "alcoholContent", 38, "bottleSize", 1000,
                "pumpTimeMultiplier", 1, "unit", "ml"));
        assertThat(updated.status()).isEqualTo(200);

        assertThat(user.put("/api/ingredient/" + id + "/bar", null).status()).isEqualTo(403);
        assertThat(editor.put("/api/ingredient/" + id + "/bar", null).status()).isEqualTo(200);
        JsonNode inBar = user.get("/api/ingredient/?inBar=true").body();
        assertThat(inBar.valueStream().filter(i -> i.get("id").asLong() == id).findFirst().orElseThrow()
                .get("alcoholContent").asInt()).isEqualTo(38);
        assertThat(editor.delete("/api/ingredient/" + id + "/bar").status()).isEqualTo(200);
        assertThat(user.get("/api/ingredient/?inBar=true").body().valueStream().map(i -> i.get("id").asLong()))
                .doesNotContain(id);

        assertThat(admin.delete("/api/ingredient/" + id).status()).isEqualTo(200);
        assertThat(user.get("/api/ingredient/?autocomplete=" + suffix).body()).isEmpty();
    }

    @Test
    void recipeCrudWithOwnership() {
        long ingredientId = createIngredient(name("Juice"));

        assertThat(user.multipart("POST", "/api/recipe/", "recipe", recipeJson(name("R"), ingredientId, 100)).status())
                .isEqualTo(403);
        Response created = creator.multipart("POST", "/api/recipe/", "recipe", recipeJson(name("R"), ingredientId, 100));
        assertThat(created.status()).isEqualTo(201);
        long id = created.id();

        JsonNode recipe = user.get("/api/recipe/" + id).body();
        assertThat(recipe.get("name").asString()).isEqualTo(name("R"));
        assertThat(user.get("/api/recipe/?searchName=" + suffix).body().get("content")
                .valueStream().map(r -> r.get("id").asLong())).contains(id);

        // only the owner (or an admin) may change or delete a recipe
        assertThat(otherCreator.multipart("PUT", "/api/recipe/" + id, "recipe", recipeJson(name("R2"), ingredientId, 100))
                .status()).isEqualTo(403);
        assertThat(otherCreator.delete("/api/recipe/" + id).status()).isEqualTo(403);
        assertThat(creator.multipart("PUT", "/api/recipe/" + id, "recipe", recipeJson(name("R2"), ingredientId, 120))
                .status()).isEqualTo(200);
        assertThat(admin.multipart("PUT", "/api/recipe/" + id, "recipe", recipeJson(name("R3"), ingredientId, 120))
                .status()).isEqualTo(200);
        assertThat(user.get("/api/recipe/" + id).body().get("name").asString()).isEqualTo(name("R3"));

        assertThat(creator.delete("/api/recipe/" + id).status()).isEqualTo(200);
        assertThat(user.get("/api/recipe/" + id).status()).isEqualTo(404);
    }

    @Test
    void collectionCrudWithOwnership() {
        long ingredientId = createIngredient(name("Rum"));
        long recipeId = creator.multipart("POST", "/api/recipe/", "recipe", recipeJson(name("CR"), ingredientId, 50)).id();

        long id = user.post("/api/collection/", map("name", "C" + suffix, "description", "mine")).id();
        assertThat(user.post("/api/collection/" + id + "/add", recipeId).status()).isEqualTo(200);
        assertThat(user.get("/api/collection/" + id).body().get("size").asInt()).isEqualTo(1);
        assertThat(user.get("/api/recipe/?inCollection=" + id).body().get("content")
                .valueStream().map(r -> r.get("id").asLong())).containsExactly(recipeId);
        // collections are shared: everybody finds the ones that contain a recipe
        assertThat(otherCreator.get("/api/collection/?containsRecipe=" + recipeId).body()
                .valueStream().map(c -> c.get("id").asLong())).containsExactly(id);

        // other users must not change it, admins may
        assertThat(otherCreator.post("/api/collection/" + id + "/add", recipeId).status()).isEqualTo(403);
        assertThat(admin.post("/api/collection/" + id + "/add", recipeId).status()).isEqualTo(200);
        assertThat(otherCreator.multipart("PUT", "/api/collection/" + id, "collection",
                map("name", "X" + suffix, "description", "")).status()).isEqualTo(403);
        assertThat(otherCreator.delete("/api/collection/" + id + "/" + recipeId).status()).isEqualTo(403);
        assertThat(otherCreator.delete("/api/collection/" + id).status()).isEqualTo(403);

        assertThat(user.multipart("PUT", "/api/collection/" + id, "collection",
                map("name", "C2" + suffix, "description", "changed")).status()).isEqualTo(200);
        assertThat(user.get("/api/collection/" + id).body().get("name").asString()).isEqualTo("C2" + suffix);
        assertThat(user.delete("/api/collection/" + id + "/" + recipeId).status()).isEqualTo(200);
        assertThat(user.get("/api/collection/" + id).body().get("size").asInt()).isZero();
        assertThat(user.get("/api/collection/?containsRecipe=" + recipeId).body()).isEmpty();
        assertThat(user.delete("/api/collection/" + id).status()).isEqualTo(200);
        assertThat(user.get("/api/collection/" + id).status()).isEqualTo(404);
    }

    @Test
    void catalogUserCanOnlyRead() {
        ApiClient catalog = createUser("cat", ERole.ROLE_CATALOG);
        long ingredientId = createIngredient(name("Tonic"));
        long recipeId = creator.multipart("POST", "/api/recipe/", "recipe", recipeJson(name("Cat"), ingredientId, 50)).id();
        long collectionId = user.post("/api/collection/", map("name", "K" + suffix, "description", "")).id();
        user.post("/api/collection/" + collectionId + "/add", recipeId);

        assertThat(catalog.get("/api/recipe/" + recipeId).body().get("name").asString()).isEqualTo(name("Cat"));
        assertThat(catalog.get("/api/collection/" + collectionId).body().get("size").asInt()).isEqualTo(1);

        Map<String, Object> order = map("amountOrderedInMl", 250,
                "customisations", map("boost", 100, "additionalIngredients", List.of()),
                "productionStepReplacements", List.of(), "ingredientGroupReplacements", List.of());
        assertThat(catalog.put("/api/cocktail/" + recipeId, order).status()).isEqualTo(403);
        assertThat(catalog.post("/api/collection/", map("name", "L" + suffix, "description", "")).status())
                .isEqualTo(403);
    }

    @Test
    void pumpCrudWithRoleDependentFields() {
        long ingredientId = createIngredient(name("Gin"));
        assertThat(admin.post("/api/pump/", map("type", "dc")).status()).isEqualTo(403);
        long id = superAdmin.post("/api/pump/", map("type", "dc")).id();

        Response configured = superAdmin.patch("/api/pump/" + id, map("type", "dc", "name", name("P"),
                "timePerClInMs", 1000, "tubeCapacityInMl", 5, "isPowerStateHigh", true,
                "pin", map("boardId", 1, "nr", 17)));
        assertThat(configured.status()).isEqualTo(200);

        // a pump-ingredient-editor may only change filling level, ingredient and pumped-up state
        Response patched = editor.patch("/api/pump/" + id, map("type", "dc", "name", "renamed",
                "currentIngredientId", ingredientId, "fillingLevelInMl", 400, "timePerClInMs", 1));
        assertThat(patched.status()).isEqualTo(200);
        JsonNode pump = user.get("/api/pump/" + id).body();
        assertThat(pump.get("fillingLevelInMl").asInt()).isEqualTo(400);
        assertThat(pump.get("currentIngredient").get("id").asLong()).isEqualTo(ingredientId);
        assertThat(pump.get("name").asString()).isEqualTo(name("P"));
        assertThat(pump.get("timePerClInMs").asInt()).isEqualTo(1000);

        assertThat(editor.delete("/api/pump/" + id).status()).isEqualTo(403);
        assertThat(superAdmin.delete("/api/pump/" + id).status()).isEqualTo(200);
        assertThat(user.get("/api/pump/" + id).status()).isEqualTo(404);
    }

    /** The pump tester of the pump setup runs a pump for a time or for an amount (dc pump: 1000 ms per cl). */
    @Test
    void pumpTesterRunsForATimeAndForAnAmount() {
        long pumpId = superAdmin.post("/api/pump/", map("type", "dc")).id();
        superAdmin.patch("/api/pump/" + pumpId, map("type", "dc", "name", name("TestPump"), "timePerClInMs", 1000,
                "tubeCapacityInMl", 5, "isPowerStateHigh", true, "pin", map("boardId", 1, "nr", 26)));
        try {
            JsonNode byTime = runPumpTester(pumpId, "PUMP_TIME", 300);
            assertThat(byTime.get("timeElapsed").asLong()).isBetween(300L, 1000L);

            JsonNode byAmount = runPumpTester(pumpId, "PUMP_ML", 3);
            assertThat(byAmount.get("mlPumped").asLong()).isEqualTo(3);
            assertThat(byAmount.get("timeElapsed").asLong()).isBetween(300L, 1000L);
        } finally {
            superAdmin.put("/api/pump/stop", null);
            superAdmin.delete("/api/pump/" + pumpId);
        }
    }

    /** @return the metrics of the finished job */
    private JsonNode runPumpTester(long pumpId, String type, long amount) {
        Response started = admin.put("/api/pump/" + pumpId + "/runjob", map("type", type, "amount", amount));
        assertThat(started.status()).isEqualTo(201);
        String metrics = "/api/pump/jobmetrics/" + started.body().asLong();
        await().atMost(5, TimeUnit.SECONDS).until(() -> !superAdmin.get(metrics).body().get("stopTime").isNull());
        JsonNode job = superAdmin.get(metrics).body();
        assertThat(job.get("exceptional").asBoolean()).isFalse();
        return job;
    }

    @Test
    void userCrudWithRoleChecks() {
        long id = admin.post("/api/user/", map("username", "new" + suffix, "password", PASSWORD,
                "adminLevel", ERole.ROLE_USER.getLevel(), "accountNonLocked", true)).id();
        ApiClient newUser = ApiClient.login(port, "new" + suffix, PASSWORD);

        assertThat(newUser.get("/api/user/current").body().get("username").asString()).isEqualTo("new" + suffix);
        assertThat(newUser.get("/api/user/" + id).status()).isEqualTo(403);          // only admins use ids
        assertThat(newUser.get("/api/user/").status()).isEqualTo(403);
        // nobody can create users with a higher role than his own
        assertThat(admin.post("/api/user/", map("username", "sup" + suffix, "password", PASSWORD,
                "adminLevel", ERole.ROLE_SUPER_ADMIN.getLevel(), "accountNonLocked", true)).status()).isEqualTo(400);

        // users can't raise their own role
        Response selfUpdate = newUser.put("/api/user/current", map("updatePassword", false, "userDto",
                map("username", "new" + suffix, "password", "ignored", "adminLevel", ERole.ROLE_SUPER_ADMIN.getLevel(), "accountNonLocked", true)));
        assertThat(selfUpdate.status()).isEqualTo(200);
        assertThat(admin.get("/api/user/" + id).body().get("adminLevel").asInt()).isEqualTo(ERole.ROLE_USER.getLevel());

        assertThat(admin.put("/api/user/" + id, map("updatePassword", false, "userDto",
                map("username", "ren" + suffix, "password", "ignored", "adminLevel", ERole.ROLE_RECIPE_CREATOR.getLevel(), "accountNonLocked", true)))
                .status()).isEqualTo(200);
        assertThat(admin.get("/api/user/" + id).body().get("adminLevel").asInt()).isEqualTo(ERole.ROLE_RECIPE_CREATOR.getLevel());

        assertThat(admin.delete("/api/user/" + id).status()).isEqualTo(204);
        assertThat(admin.get("/api/user/" + id).status()).isEqualTo(404);
    }

    @Test
    void eventActionCrud() {
        Map<String, Object> action = map("type", "doNothing", "trigger", "COCKTAIL_PRODUCTION_FINISHED",
                "executionGroups", List.of(), "comment", name("Action"));
        assertThat(admin.multipart("POST", "/api/eventaction/", "eventAction", action).status()).isEqualTo(403);
        Response created = superAdmin.multipart("POST", "/api/eventaction/", "eventAction", action);
        assertThat(created.status()).isEqualTo(201);
        long id = created.id();

        action.put("comment", name("Changed"));
        assertThat(superAdmin.multipart("PUT", "/api/eventaction/" + id, "eventAction", action).status()).isEqualTo(200);
        assertThat(superAdmin.get("/api/eventaction/" + id).body().get("comment").asString()).isEqualTo(name("Changed"));
        assertThat(superAdmin.post("/api/eventaction/" + id + "/start", null).status()).isEqualTo(200);

        assertThat(superAdmin.delete("/api/eventaction/" + id).status()).isEqualTo(200);
        assertThat(superAdmin.get("/api/eventaction/" + id).status()).isEqualTo(404);
    }

    /** Reading a setting and writing it back unchanged must work. */
    @Test
    void settingsCanBeReadAndWritten() {
        for (String path : List.of("/api/system/settings/appearance", "/api/system/settings/defaultfilter",
                "/api/pump/settings/reversepumping", "/api/pump/settings/loadcell")) {
            Response current = superAdmin.get(path);
            assertThat(current.status()).as("GET " + path).isEqualTo(200);
            if (current.body() == null) {
                continue; // not configured (e.g. no load cell)
            }
            assertThat(superAdmin.put(path, current.body()).status()).as("PUT " + path).isBetween(200, 204);
            assertThat(superAdmin.get(path).body()).as("unchanged " + path).isEqualTo(current.body());
        }
        // power limit: enabled with a limit, disabled by sending no settings (like the frontend does)
        assertThat(superAdmin.put("/api/pump/settings/powerlimit", map("enable", true, "limit", 100000)).status())
                .isEqualTo(200);
        assertThat(superAdmin.get("/api/pump/settings/powerlimit").body().get("limit").asInt()).isEqualTo(100000);
        assertThat(superAdmin.put("/api/pump/settings/powerlimit", null).status()).isEqualTo(200);
        assertThat(superAdmin.get("/api/pump/settings/powerlimit").body().get("enable").asBoolean()).isFalse();

        assertThat(user.get("/api/system/settings/global").status()).isEqualTo(200);
        assertThat(superAdmin.get("/api/gpio/").body()).isNotEmpty(); // the local board
    }

    @Test
    void cocktailCanBeOrderedAndOnlyCancelledByTheOrderingUser() {
        long ingredientId = createIngredient(name("Lemonade"));
        long pumpId = superAdmin.post("/api/pump/", map("type", "dc")).id();
        superAdmin.patch("/api/pump/" + pumpId, map("type", "dc", "name", name("OrderPump"), "timePerClInMs", 1000,
                "tubeCapacityInMl", 5, "isPowerStateHigh", true, "pin", map("boardId", 1, "nr", 22),
                "currentIngredientId", ingredientId, "fillingLevelInMl", 1000, "isPumpedUp", true));
        long recipeId = creator.multipart("POST", "/api/recipe/", "recipe", recipeJson(name("Order"), ingredientId, 100)).id();
        Map<String, Object> order = map("amountOrderedInMl", 250,
                "customisations", map("boost", 100, "additionalIngredients", List.of()),
                "productionStepReplacements", List.of(), "ingredientGroupReplacements", List.of());

        try {
            Response feasibility = user.put("/api/cocktail/" + recipeId + "/feasibility", order);
            assertThat(feasibility.status()).isEqualTo(200);
            assertThat(feasibility.body().get("totalAmountInMl").asInt()).isEqualTo(250);

            assertThat(user.put("/api/cocktail/" + recipeId, order).status()).isEqualTo(202); // accepted, runs async
            await().atMost(5, TimeUnit.SECONDS).until(() ->
                    user.get("/api/pump/" + pumpId).body().get("fillingLevelInMl").asInt() == 750);

            assertThat(otherCreator.delete("/api/cocktail/").status()).isEqualTo(403);
            assertThat(user.delete("/api/cocktail/").status()).isEqualTo(200);
            // the liquid that wasn't pumped yet is given back
            await().atMost(5, TimeUnit.SECONDS).until(() ->
                    user.get("/api/pump/" + pumpId).body().get("fillingLevelInMl").asInt() > 750);
        } finally {
            superAdmin.put("/api/pump/stop", null);
            superAdmin.delete("/api/pump/" + pumpId);
        }
    }

    @Test
    void orderHistoryShowsAllOrdersToEveryone() {
        // the recipe needs the group, which gets the rum as replacement; the syrup is added on top
        long groupId = admin.multipart("POST", "/api/ingredient/", "ingredient", map("type", "group", "name", name("Grp"))).id();
        long rumId = admin.multipart("POST", "/api/ingredient/", "ingredient", map("type", "automated", "name", name("Rum"),
                "alcoholContent", 40, "bottleSize", 700, "pumpTimeMultiplier", 1, "unit", "ml", "parentGroupId", groupId)).id();
        long syrupId = createIngredient(name("Syrup"));
        long rumPumpId = createPump(name("HistoryPump"), 23, rumId);
        long syrupPumpId = createPump(name("SyrupPump"), 25, syrupId);
        long glassId = admin.post("/api/glass/", map("name", name("Gls"), "size", 200, "default", false,
                "useForSingleIngredients", false)).id();
        long recipeId = creator.multipart("POST", "/api/recipe/", "recipe", recipeJson(name("History"), groupId, 100)).id();
        Map<String, Object> order = map("amountOrderedInMl", 200, "glassId", glassId,
                "customisations", map("boost", 100, "additionalIngredients", List.of(map("ingredientId", syrupId, "amount", 15))),
                "ingredientGroupReplacements", List.of(map("ingredientGroupId", groupId, "replacementId", rumId)));
        try {
            orderWhenMachineIsFree(user, recipeId, order);
            await().atMost(10, TimeUnit.SECONDS).until(() -> !historyOf(user, name("History")).isEmpty()
                    && historyOf(user, name("History")).get(0).get("state").asString().equals("FINISHED"));

            JsonNode entry = historyOf(user, name("History")).get(0);
            assertThat(entry.get("username").asString()).isEqualTo("usr" + suffix);
            assertThat(entry.get("glassName").asString()).isEqualTo(name("Gls"));
            JsonNode config = entry.get("orderConfiguration");
            assertThat(config.get("amountOrderedInMl").asInt()).isEqualTo(200);
            assertThat(config.get("boost").asInt()).isEqualTo(100);
            assertThat(config.get("additionalIngredients")).hasSize(1);
            JsonNode additional = config.get("additionalIngredients").get(0);
            assertThat(additional.get("ingredient").get("id").asLong()).isEqualTo(syrupId);
            assertThat(additional.get("ingredient").get("name").asString()).isEqualTo(name("Syrup"));
            assertThat(additional.get("amount").asInt()).isEqualTo(15);
            assertThat(config.get("ingredientGroupReplacements")).hasSize(1);
            JsonNode replacement = config.get("ingredientGroupReplacements").get(0);
            assertThat(replacement.get("ingredientGroup").get("id").asLong()).isEqualTo(groupId);
            assertThat(replacement.get("ingredientGroup").get("name").asString()).isEqualTo(name("Grp"));
            assertThat(replacement.get("selectedReplacement").get("id").asLong()).isEqualTo(rumId);
            assertThat(replacement.get("selectedReplacement").get("name").asString()).isEqualTo(name("Rum"));
            assertThat(historyOf(admin, name("History"))).hasSize(1);
            assertThat(historyOf(otherCreator, name("History"))).hasSize(1);

            // a deleted ingredient keeps its name
            superAdmin.delete("/api/pump/" + syrupPumpId);
            assertThat(admin.delete("/api/ingredient/" + syrupId).status()).isEqualTo(200);
            JsonNode deleted = historyOf(user, name("History")).get(0).get("orderConfiguration")
                    .get("additionalIngredients").get(0).get("ingredient");
            assertThat(deleted.get("id").isNull()).isTrue();
            assertThat(deleted.get("name").asString()).isEqualTo(name("Syrup"));
        } finally {
            superAdmin.put("/api/pump/stop", null);
            superAdmin.delete("/api/pump/" + rumPumpId);
            superAdmin.delete("/api/pump/" + syrupPumpId);
        }
    }

    @Test
    void queuedOrderIsMadeAtTheMachineAndOnlyRemovedByItsCreatorOrAnAdmin() {
        ApiClient catalog = createUser("cat", ERole.ROLE_CATALOG);
        long ingredientId = createIngredient(name("Juice"));
        long pumpId = createPump(name("QueuePump"), 26, ingredientId);
        long recipeId = creator.multipart("POST", "/api/recipe/", "recipe", recipeJson(name("Queued"), ingredientId, 100)).id();
        Map<String, Object> order = map("amountOrderedInMl", 30,
                "customisations", map("boost", 100, "additionalIngredients", List.of()), "ingredientGroupReplacements", List.of());
        try {
            // catalog users can't order, but queue
            Response queued = catalog.post("/api/cocktail/queue/" + recipeId, map("name", " Anna ", "orderConfiguration", order));
            assertThat(queued.status()).isEqualTo(201);
            OrderQueueEntry entry = orderQueueService.getById(queued.id());
            assertThat(entry.getName()).isEqualTo("Anna");
            assertThat(entry.getRecipeName()).isEqualTo(name("Queued"));
            assertThat(entry.getOrderConfiguration().amountOrderedInMl()).isEqualTo(30);
            assertThat(user.delete("/api/cocktail/queue/" + entry.getId()).status()).isEqualTo(403);

            // only for the queued recipe
            long otherRecipeId = creator.multipart("POST", "/api/recipe/", "recipe", recipeJson(name("Other"), ingredientId, 100)).id();
            assertThat(user.put("/api/cocktail/" + otherRecipeId + "?queueEntryId=" + entry.getId(), order).status()).isEqualTo(400);

            // made at the machine by another user: removed from the queue
            await().atMost(15, TimeUnit.SECONDS).until(() ->
                    user.put("/api/cocktail/" + recipeId + "?queueEntryId=" + entry.getId(), order).status() == 202);
            assertThat(orderQueueService.getById(entry.getId())).isNull();
            await().atMost(10, TimeUnit.SECONDS).until(() -> !historyOf(user, name("Queued")).isEmpty());
            // a second screen can't make it again
            assertThat(user.put("/api/cocktail/" + recipeId + "?queueEntryId=" + entry.getId(), order).status()).isEqualTo(409);

            // the numbers aren't reused
            long own = user.post("/api/cocktail/queue/" + recipeId, map("name", "Ben", "orderConfiguration", order)).id();
            assertThat(own).isGreaterThan(entry.getId());
            assertThat(user.delete("/api/cocktail/queue/" + own).status()).isEqualTo(200);
            // catalog users share their user with other guests
            long guests = catalog.post("/api/cocktail/queue/" + recipeId, map("name", "Cleo", "orderConfiguration", order)).id();
            assertThat(catalog.delete("/api/cocktail/queue/" + guests).status()).isEqualTo(403);
            assertThat(admin.delete("/api/cocktail/queue/" + guests).status()).isEqualTo(200);
            assertThat(orderQueueService.getById(guests)).isNull();
        } finally {
            superAdmin.put("/api/pump/stop", null);
            superAdmin.delete("/api/pump/" + pumpId);
        }
    }

    private long createPump(String name, int pin, long ingredientId) {
        long pumpId = superAdmin.post("/api/pump/", map("type", "dc")).id();
        superAdmin.patch("/api/pump/" + pumpId, map("type", "dc", "name", name, "timePerClInMs", 10,
                "tubeCapacityInMl", 5, "isPowerStateHigh", true, "pin", map("boardId", 1, "nr", pin),
                "currentIngredientId", ingredientId, "fillingLevelInMl", 1000, "isPumpedUp", true));
        return pumpId;
    }

    private List<JsonNode> historyOf(ApiClient client, String recipeName) {
        return client.get("/api/cocktail/history").body().get("content").valueStream()
                .filter(x -> x.get("recipeName").asString().equals(recipeName)).toList();
    }

    @Test
    void statisticsSumUpWhatWasReallyDispensedAndCountFinishedOrders() throws InterruptedException {
        long from = System.currentTimeMillis();
        long ingredientId = createIngredient(name("Tonic"));
        long pumpId = superAdmin.post("/api/pump/", map("type", "dc")).id();
        superAdmin.patch("/api/pump/" + pumpId, map("type", "dc", "name", name("StatsPump"), "timePerClInMs", 1000,
                "tubeCapacityInMl", 5, "isPowerStateHigh", true, "pin", map("boardId", 1, "nr", 24),
                "currentIngredientId", ingredientId, "fillingLevelInMl", 1000, "isPumpedUp", true));
        long recipeId = creator.multipart("POST", "/api/recipe/", "recipe", recipeJson(name("Stats"), ingredientId, 100)).id();
        try {
            orderWhenMachineIsFree(user, recipeId, map("amountOrderedInMl", 10,
                    "customisations", map("boost", 100, "additionalIngredients", List.of()), "ingredientGroupReplacements", List.of()));
            await().atMost(10, TimeUnit.SECONDS).until(() -> !historyOf(user, name("Stats")).isEmpty());
            // the second order is cancelled while it is pumping
            orderWhenMachineIsFree(user, recipeId, map("amountOrderedInMl", 250,
                    "customisations", map("boost", 100, "additionalIngredients", List.of()), "ingredientGroupReplacements", List.of()));
            Thread.sleep(1500); // ~15 of 250 ml
            assertThat(user.delete("/api/cocktail/").status()).isEqualTo(200);
            await().atMost(10, TimeUnit.SECONDS).until(() -> historyOf(user, name("Stats")).size() == 2);

            String path = "/api/cocktail/statistics?from=" + from + "&to=" + System.currentTimeMillis();
            JsonNode statistics = editor.get(path).body();
            // the finished 10 ml plus the part of the cancelled order, which is what the filling level went down by
            int pumped = 1000 - user.get("/api/pump/" + pumpId).body().get("fillingLevelInMl").asInt();
            assertThat(pumped).isBetween(11, 259);
            assertThat(statistics.get("ingredients").valueStream().filter(x -> x.get("name").asString().equals(name("Tonic"))))
                    .singleElement().satisfies(x -> {
                        assertThat(x.get("amount").asInt()).isEqualTo(pumped);
                        assertThat(x.get("unit").asString()).isEqualTo("ml");
                    });
            assertThat(statistics.get("recipes").valueStream().filter(x -> x.get("recipeName").asString().equals(name("Stats"))))
                    .singleElement().satisfies(x -> assertThat(x.get("count").asInt()).isEqualTo(1));
        } finally {
            superAdmin.put("/api/pump/stop", null);
            superAdmin.delete("/api/pump/" + pumpId);
        }
    }

    /** The machine may still be blocked for a few seconds by the previous order. */
    private void orderWhenMachineIsFree(ApiClient client, long recipeId, Map<String, Object> order) {
        await().atMost(15, TimeUnit.SECONDS).until(() -> client.put("/api/cocktail/" + recipeId, order).status() == 202);
    }
}
