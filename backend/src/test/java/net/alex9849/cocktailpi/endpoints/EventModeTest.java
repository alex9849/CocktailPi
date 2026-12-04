package net.alex9849.cocktailpi.endpoints;

import net.alex9849.cocktailpi.model.cocktail.CocktailProgress;
import net.alex9849.cocktailpi.model.cocktail.OrderHistoryEntry;
import net.alex9849.cocktailpi.repository.OptionsRepository;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.repository.OrderHistoryRepository;
import net.alex9849.cocktailpi.service.EventModeService;
import net.alex9849.cocktailpi.service.OrderQueueService;
import net.alex9849.cocktailpi.testsupport.ApiClient;
import net.alex9849.cocktailpi.testsupport.ApiClient.Response;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Event mode: one collection is the whole recipe inventory for everyone below admin.
 */
@IntegrationTest
class EventModeTest {
    private static final String PASSWORD = "secret123";

    @LocalServerPort
    private int port;

    @Autowired
    private OptionsRepository optionsRepository;

    @Autowired
    private OrderHistoryRepository orderHistoryRepository;

    @Autowired
    private OrderQueueService orderQueueService;

    private ApiClient superAdmin;
    private ApiClient admin;
    private ApiClient creator;
    private ApiClient user;
    private String suffix;
    private long ingredientId;
    private long inMenu;
    private long notInMenu;
    private long collectionId;

    @BeforeEach
    void setUp() {
        suffix = UUID.randomUUID().toString().substring(0, 6);
        superAdmin = ApiClient.login(port, "admin", "123456");
        admin = createUser("adm", ERole.ROLE_ADMIN);
        creator = createUser("cre", ERole.ROLE_RECIPE_CREATOR);
        user = createUser("usr", ERole.ROLE_USER);
        ingredientId = admin.multipart("POST", "/api/ingredient/", "ingredient", map("type", "automated",
                "name", "Gin " + suffix, "alcoholContent", 40, "bottleSize", 700, "pumpTimeMultiplier", 1,
                "unit", "ml")).id();
        inMenu = createRecipe(creator, "Menu " + suffix);
        notInMenu = createRecipe(creator, "Other " + suffix);
        collectionId = admin.post("/api/collection/", map("name", "Evening " + suffix, "description", "x",
                "completed", false)).id();
        assertThat(admin.post("/api/collection/" + collectionId + "/add", inMenu).status()).isEqualTo(200);
    }

    /** All integration tests share one database: never leave the event mode on. */
    @AfterEach
    void tearDown() {
        optionsRepository.delOption(EventModeService.REPO_KEY_COLLECTION_ID, false);
    }

    private static Map<String, Object> map(Object... keyValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    private ApiClient createUser(String prefix, ERole role) {
        String username = prefix + suffix;
        assertThat(superAdmin.post("/api/user/", map("username", username, "password", PASSWORD,
                "adminLevel", role.getLevel(), "accountNonLocked", true)).status()).isEqualTo(201);
        return ApiClient.login(port, username, PASSWORD);
    }

    private long createRecipe(ApiClient client, String name, Long... categoryIds) {
        long anyUserId = superAdmin.get("/api/user/current").id();
        Response response = client.multipart("POST", "/api/recipe/", "recipe", map("name", name, "ownerId", anyUserId,
                "description", "test", "categoryIds", List.of(categoryIds), "productionSteps", List.of(map("type", "addIngredients",
                        "stepIngredients", List.of(map("ingredientId", ingredientId, "amount", 50, "scale", true))))));
        assertThat(response.status()).isEqualTo(201);
        return response.id();
    }

    private void setEventMode(Long collectionId) {
        assertThat(admin.put("/api/system/settings/eventmode", collectionId == null ? "null" : collectionId).status())
                .isEqualTo(200);
    }

    private List<Long> listedIds(ApiClient client) {
        JsonNode content = client.get("/api/recipe/?searchName=" + suffix).body().get("content");
        return content.valueStream().map(r -> r.get("id").asLong()).toList();
    }

    private JsonNode eventMode() {
        return user.get("/api/system/settings/global").body().path("eventMode");
    }

    @Test
    void restrictedUsersOnlySeeTheCollection() {
        Map<String, Object> order = map("amountOrderedInMl", 250,
                "customisations", map("boost", 100, "additionalIngredients", List.of()),
                "productionStepReplacements", List.of(), "ingredientGroupReplacements", List.of());
        assertThat(user.put("/api/system/settings/eventmode", collectionId).status()).isEqualTo(403);
        long queued = user.post("/api/cocktail/queue/" + notInMenu, map("name", "x", "orderConfiguration", order)).id();
        setEventMode(collectionId);
        // can't be made during the event mode
        assertThat(orderQueueService.getAll()).noneMatch(x -> x.getId() == queued);
        assertThat(eventMode().get("collectionName").asString()).isEqualTo("Evening " + suffix);

        for (ApiClient restricted : List.of(user, creator)) {
            assertThat(listedIds(restricted)).containsExactly(inMenu);
            assertThat(restricted.get("/api/recipe/" + inMenu).status()).isEqualTo(200);
            assertThat(restricted.get("/api/recipe/" + notInMenu).status()).isEqualTo(404);
            assertThat(restricted.put("/api/cocktail/" + notInMenu, order).status()).isEqualTo(404);
            assertThat(restricted.put("/api/cocktail/" + notInMenu + "/feasibility", order).status()).isEqualTo(404);
            assertThat(restricted.post("/api/cocktail/queue/" + notInMenu, map("name", "x", "orderConfiguration", order))
                    .status()).isEqualTo(404);
            assertThat(restricted.put("/api/cocktail/" + ingredientId + "?isIngredient=true", order).status())
                    .isEqualTo(404);
            assertThat(restricted.get("/api/recipe/ingredient").body().isEmpty()).isTrue();
        }
        // admins are exempt
        assertThat(listedIds(admin)).containsExactlyInAnyOrder(inMenu, notInMenu);
        assertThat(admin.get("/api/recipe/" + notInMenu).status()).isEqualTo(200);

        setEventMode(null);
        assertThat(eventMode().isNull() || eventMode().isMissingNode()).isTrue();
        assertThat(listedIds(user)).containsExactlyInAnyOrder(inMenu, notInMenu);
    }

    @Test
    void restrictedUsersOnlySeeTheCategoriesOfTheMenu() {
        long menuCategory = admin.post("/api/category/", map("name", "Menu " + suffix)).id();
        long otherCategory = admin.post("/api/category/", map("name", "Other " + suffix)).id();
        long inMenuWithCategory = createRecipe(creator, "Sour " + suffix, menuCategory);
        createRecipe(creator, "Fizz " + suffix, otherCategory);
        assertThat(admin.post("/api/collection/" + collectionId + "/add", inMenuWithCategory).status()).isEqualTo(200);
        setEventMode(collectionId);

        assertThat(categoryIds(user)).contains(menuCategory).doesNotContain(otherCategory);
        assertThat(categoryIds(admin)).contains(menuCategory, otherCategory);
    }

    private List<Long> categoryIds(ApiClient client) {
        return client.get("/api/category/").body().valueStream().map(c -> c.get("id").asLong()).toList();
    }

    @Test
    void recipesCreatedDuringTheEventModeAreAddedToTheCollection() {
        setEventMode(collectionId);
        long created = createRecipe(creator, "New " + suffix);
        assertThat(listedIds(user)).containsExactlyInAnyOrder(inMenu, created);
        assertThat(creator.get("/api/recipe/" + created).status()).isEqualTo(200);
    }

    @Test
    void deletingTheCollectionTurnsTheEventModeOff() {
        setEventMode(collectionId);
        assertThat(admin.delete("/api/collection/" + collectionId).status()).isEqualTo(200);
        assertThat(eventMode().isNull() || eventMode().isMissingNode()).isTrue();
        assertThat(listedIds(user)).containsExactlyInAnyOrder(inMenu, notInMenu);
    }

    @Test
    void restrictedUsersOnlySeeTheOrdersOfTheMenu() {
        for (long recipeId : List.of(inMenu, notInMenu)) {
            OrderHistoryEntry entry = new OrderHistoryEntry();
            entry.setRecipeId(recipeId);
            entry.setRecipeName("Ordered " + suffix);
            entry.setOrderConfiguration(new OrderHistoryEntry.OrderConfiguration(100, 100, List.of(), List.of()));
            entry.setState(CocktailProgress.State.FINISHED);
            entry.setOrderedAt(System.currentTimeMillis());
            orderHistoryRepository.create(entry, Map.of(ingredientId, 50));
        }
        setEventMode(collectionId);

        assertThat(orderedRecipeIds(user)).containsExactly(inMenu);
        assertThat(orderedRecipeIds(admin)).containsExactlyInAnyOrder(inMenu, notInMenu);

        // the statistics are filtered the same way
        ApiClient editor = createUser("edi", ERole.ROLE_PUMP_INGREDIENT_EDITOR);
        assertThat(dispensedGin(editor)).isEqualTo(50);
        assertThat(dispensedGin(admin)).isEqualTo(100);
        JsonNode recipes = editor.get("/api/cocktail/statistics?from=0&to=" + Long.MAX_VALUE).body().get("recipes");
        assertThat(recipes.valueStream().map(x -> x.get("recipeId").asLong()).toList()).doesNotContain(notInMenu);
    }

    private long dispensedGin(ApiClient client) {
        return client.get("/api/cocktail/statistics?from=0&to=" + Long.MAX_VALUE).body().get("ingredients").valueStream()
                .filter(x -> x.get("name").asString().equals("Gin " + suffix)).findFirst().orElseThrow().get("amount").asLong();
    }

    private List<Long> orderedRecipeIds(ApiClient client) {
        return client.get("/api/cocktail/history").body().get("content").valueStream()
                .filter(x -> x.get("recipeName").asString().equals("Ordered " + suffix))
                .map(x -> x.get("recipeId").asLong()).toList();
    }

    @Test
    void theShoppingAdvisorIsOnlyAvailableToAdminsDuringTheEventMode() {
        ApiClient editor = createUser("edi", ERole.ROLE_PUMP_INGREDIENT_EDITOR);
        assertThat(editor.get("/api/shoppingadvisor/recipes").status()).isEqualTo(200);
        setEventMode(collectionId);
        assertThat(editor.get("/api/shoppingadvisor/recipes").status()).isEqualTo(403);
        assertThat(admin.get("/api/shoppingadvisor/recipes").status()).isEqualTo(200);
    }
}
