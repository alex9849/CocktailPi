package net.alex9849.cocktailpi.endpoints;

import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.testsupport.ApiClient;
import net.alex9849.cocktailpi.testsupport.ApiClient.Response;
import net.alex9849.cocktailpi.utils.SpringUtility;
import net.alex9849.motorlib.motor.IMotor;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * The public demo: a fresh database seeded in demo mode (own application context). Settings that act on the host or
 * on every visitor can't be changed. The context is closed afterwards and the static {@link SpringUtility} context
 * of the shared integration tests restored.
 */
@DirtiesContext
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:sqlite:target/integration-test-demo-${random.uuid}.db",
        "alex9849.app.isRaspberryPi=false",
        "alex9849.app.demoMode=true",
        "alex9849.app.disableUpdater=true",
        "spring.jpa.show-sql=false"
})
class DemoModeTest {
    @LocalServerPort
    private int port;

    private static ApplicationContext previousContext;

    private ApiClient admin;

    /** Runs before this context starts: it registers itself in {@link SpringUtility}, used by model classes */
    @BeforeAll
    static void rememberContext() {
        previousContext = SpringUtility.getContext();
        resetMotorDrivers();
    }

    @AfterAll
    static void restoreContext() {
        ReflectionTestUtils.setField(SpringUtility.class, "applicationContext", previousContext);
        resetMotorDrivers();
    }

    /**
     * The motor drivers are cached statically by pump id. Both databases have pumps with the same ids, so the drivers
     * of one context must not be used for the pumps of the other.
     */
    @SuppressWarnings("unchecked")
    private static void resetMotorDrivers() {
        Map<Long, IMotor> drivers = (Map<Long, IMotor>) ReflectionTestUtils.getField(Pump.class, "motorDrivers");
        synchronized (drivers) {
            drivers.values().forEach(IMotor::shutdown);
            drivers.clear();
        }
    }

    @BeforeEach
    void setUp() {
        admin = ApiClient.login(port, "Admin", "123456");
    }

    private static Map<String, Object> map(Object... keyValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    private static void assertRejected(Response response, String message) {
        assertThat(response.status()).isEqualTo(400);
        assertThat(response.body().get("message").asString()).isEqualTo(message);
    }

    @Test
    void theLoginPageKnowsTheDemoMode() {
        assertThat(ApiClient.anonymous(port).get("/api/system/settings/appearance").body().get("demoMode").asBoolean())
                .isTrue();
    }

    @Test
    void seededPumpsCanMakeRecipesRightAway() {
        List<JsonNode> pumps = new ArrayList<>();
        admin.get("/api/pump/").body().forEach(pumps::add);
        List<JsonNode> filled = pumps.stream().filter(p -> p.get("currentIngredient") != null
                && !p.get("currentIngredient").isNull()).toList();
        assertThat(pumps).hasSize(8);
        assertThat(filled).hasSize(6).allSatisfy(p -> {
            assertThat(p.get("pumpedUp").asBoolean()).isTrue();
            assertThat(p.get("fillingLevelInMl").asInt()).isGreaterThanOrEqualTo(700);
        });
        assertThat(pumps).allSatisfy(p -> assertThat(p.get("powerConsumption").asInt()).isEqualTo(6000));
        // 4 of the 8 pumps can run at the same time, orders are split into several steps
        JsonNode powerLimit = admin.get("/api/pump/settings/powerlimit").body();
        assertThat(powerLimit.get("enable").asBoolean()).isTrue();
        assertThat(powerLimit.get("limit").asInt()).isEqualTo(24000);
        JsonNode reversePumping = admin.get("/api/pump/settings/reversepumping").body();
        assertThat(reversePumping.get("enable").asBoolean()).isTrue();
        assertThat(reversePumping.get("settings").get("directorPin").get("nr").asInt()).isEqualTo(12);

        JsonNode recipes = admin.get("/api/recipe/?fabricable=auto&searchName=Screwdriver").body().get("content");
        JsonNode screwdriver = null;
        for (JsonNode recipe : recipes) {
            if (recipe.get("name").asString().equals("Screwdriver")) {
                screwdriver = recipe;
            }
        }
        assertThat(screwdriver).as("Screwdriver can be made automatically").isNotNull();
        assertThat(admin.get("/api/recipe/?fabricable=auto").body().get("totalElements").asInt()).isGreaterThanOrEqualTo(10);

        long recipeId = screwdriver.get("id").asLong();
        Map<String, Object> order = map("amountOrderedInMl", 250,
                "customisations", map("boost", 100, "additionalIngredients", List.of()),
                "productionStepReplacements", List.of(), "ingredientGroupReplacements", List.of());
        assertThat(admin.put("/api/cocktail/" + recipeId + "/feasibility", order).status()).isEqualTo(200);
        int before = totalFillingLevel();
        try {
            assertThat(admin.put("/api/cocktail/" + recipeId, order).status()).isEqualTo(202);
            await().atMost(10, TimeUnit.SECONDS).until(() -> totalFillingLevel() < before);
        } finally {
            admin.delete("/api/cocktail/");
            admin.put("/api/pump/stop", null);
        }
    }

    private int totalFillingLevel() {
        int total = 0;
        for (JsonNode pump : admin.get("/api/pump/").body()) {
            total += pump.get("fillingLevelInMl").asInt();
        }
        return total;
    }

    @Test
    void wifiIsNotAvailable() {
        String message = "WiFi settings aren't available in demo-mode!";
        assertRejected(admin.get("/api/wifi/networks"), message);
        assertRejected(admin.post("/api/wifi/connect", map("ssid", "Home", "password", "secret123")), message);
        assertRejected(admin.delete("/api/wifi/known/some-id"), message);
        assertRejected(admin.put("/api/wifi/hotspot", null), message);
        assertRejected(admin.delete("/api/wifi/hotspot"), message);
        assertRejected(admin.delete("/api/wifi/hotspot/password"), message);
    }

    @Test
    void settingsForAllVisitorsCanNotBeChanged() {
        long collectionId = admin.post("/api/collection/", map("name", "Demo menu", "description", "x",
                "completed", false)).id();
        assertRejected(admin.put("/api/system/settings/eventmode", collectionId),
                "Event mode isn't available in demo-mode!");
        admin.delete("/api/collection/" + collectionId);
        assertRejected(admin.put("/api/system/settings/defaultfilter", map("enable", true,
                "filter", map("fabricable", "auto"))), "The default filter can't be changed in demo-mode!");

        long userId = admin.post("/api/user/", map("username", "demoguest", "password", "secret123",
                "adminLevel", ERole.ROLE_USER.getLevel(), "accountNonLocked", true)).id();
        try {
            assertRejected(admin.put("/api/user/" + userId, map("updatePassword", false, "userDto", map(
                    "username", "demoguest", "password", "ignored", "adminLevel", ERole.ROLE_USER.getLevel(),
                    "accountNonLocked", true, "defaultUserLocal", true))), "Not allowed in demo-mode!");
        } finally {
            admin.delete("/api/user/" + userId);
        }
    }

    @Test
    void hostSettingsAreRejected() {
        assertRejected(admin.put("/api/auth/reverseproxy", true), "Not allowed in demo-mode!");
        assertRejected(admin.put("/api/system/shutdown?isReboot=true", null), "System can't be shutdown in demo-mode!");
        String gpio = "GPIO boards can't be changed in demo-mode!";
        assertRejected(admin.post("/api/gpio/1/restart", null), gpio);
        assertRejected(admin.delete("/api/gpio/1"), gpio);
        String backup = "Backup and restore aren't available in demo mode!";
        assertRejected(admin.get("/api/system/backup"), backup);
        assertRejected(admin.post("/api/system/backup/restore/confirm", null), backup);
    }
}
