package net.alex9849.cocktailpi.config;

import net.alex9849.cocktailpi.testsupport.ApiClient;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** A login token is only accepted while its user exists, isn't locked and is the user it was issued for. */
@IntegrationTest
class TokenValidationTest {
    private static final String PASSWORD = "secret123";

    @LocalServerPort
    private int port;

    private ApiClient superAdmin;

    @BeforeEach
    void setUp() {
        superAdmin = ApiClient.login(port, "admin", "123456");
    }

    private static Map<String, Object> user(String username, boolean nonLocked) {
        return Map.of("username", username, "password", PASSWORD, "adminLevel", 0, "accountNonLocked", nonLocked);
    }

    private String createUser() {
        String username = "tok" + UUID.randomUUID().toString().substring(0, 6);
        assertThat(superAdmin.post("/api/user/", user(username, true)).status()).isEqualTo(201);
        return username;
    }

    @Test
    void lockingAUserRejectsItsExistingToken() {
        String username = createUser();
        ApiClient client = ApiClient.login(port, username, PASSWORD);
        long id = client.get("/api/user/current").id();

        assertThat(superAdmin.put("/api/user/" + id, Map.of("updatePassword", false,
                "userDto", user(username, false))).status()).isEqualTo(200);

        assertThat(client.get("/api/user/current").status()).isEqualTo(401);
    }

    @Test
    void tokenOfADeletedUserIsRejectedForTheNextUserWithTheSameId() {
        // SQLite gives the id of the deleted newest user to the next one
        ApiClient oldClient = ApiClient.login(port, createUser(), PASSWORD);
        long oldId = oldClient.get("/api/user/current").id();
        assertThat(superAdmin.delete("/api/user/" + oldId).status()).isEqualTo(204);
        long newId = ApiClient.login(port, createUser(), PASSWORD).get("/api/user/current").id();
        assertThat(newId).as("precondition: id reused").isEqualTo(oldId);

        assertThat(oldClient.get("/api/user/current").status()).isEqualTo(401);
    }
}
