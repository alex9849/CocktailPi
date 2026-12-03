package net.alex9849.cocktailpi.endpoints;

import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.testsupport.ApiClient;
import net.alex9849.cocktailpi.testsupport.ApiClient.Response;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Without NetworkManager (tests, dev machines, demo) the WiFi settings are "not available": no errors, nothing changes.
 * Who may use them is checked in code (the hotspot rule for the default user is covered by WifiServiceTest).
 */
@IntegrationTest
class WifiEndpointTest {
    @LocalServerPort
    private int port;

    @Test
    void withoutNetworkManagerTheFeatureIsNotAvailable() {
        ApiClient admin = ApiClient.login(port, "admin", "123456");
        Response status = admin.get("/api/wifi/status");
        assertThat(status.status()).isEqualTo(200);
        assertThat(status.body().get("available").asBoolean()).isFalse();
        assertThat(status.body().hasNonNull("hotspot")).isFalse();

        Response connect = admin.post("/api/wifi/connect", Map.of("ssid", "Home", "password", "secret123"));
        assertThat(connect.status()).isEqualTo(400);
        assertThat(connect.body().get("message").asString()).isEqualTo("WiFi settings are not available!");
        assertThat(admin.put("/api/wifi/hotspot", null).status()).isEqualTo(400);
        assertThat(admin.delete("/api/wifi/hotspot/password").status()).isEqualTo(400);
        assertThat(admin.get("/api/wifi/networks").status()).isEqualTo(400);
    }

    @Test
    void withoutHotspotTheHotspotInfoIsEmpty() {
        assertThat(ApiClient.anonymous(port).get("/api/wifi/hotspot").status()).isEqualTo(204);
    }

    @Test
    void validatesTheConnectRequest() {
        ApiClient admin = ApiClient.login(port, "admin", "123456");
        assertThat(admin.post("/api/wifi/connect", Map.of("ssid", "Home", "password", "short")).status()).isEqualTo(400);
        assertThat(admin.post("/api/wifi/connect", Map.of("ssid", "", "password", "secret123")).status()).isEqualTo(400);
    }

    @Test
    void otherUsersMayNotChangeTheWifi() {
        ApiClient admin = ApiClient.login(port, "admin", "123456");
        String username = "wifi" + UUID.randomUUID().toString().substring(0, 6);
        long userId = admin.post("/api/user/", Map.of("username", username, "password", "secret123",
                "adminLevel", ERole.ROLE_PUMP_INGREDIENT_EDITOR.getLevel(), "accountNonLocked", true)).id();
        try {
            ApiClient user = ApiClient.login(port, username, "secret123");
            assertThat(user.get("/api/wifi/status").status()).isEqualTo(403);
            assertThat(user.get("/api/wifi/known").status()).isEqualTo(403);
            assertThat(user.put("/api/wifi/hotspot", null).status()).isEqualTo(403);
            assertThat(user.delete("/api/wifi/hotspot").status()).isEqualTo(403);
            assertThat(user.delete("/api/wifi/hotspot/password").status()).isEqualTo(403);
            assertThat(user.post("/api/wifi/connect", Map.of("ssid", "Home", "password", "secret123")).status())
                    .isEqualTo(403);
        } finally {
            admin.delete("/api/user/" + userId);
        }
    }
}
