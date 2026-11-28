package net.alex9849.cocktailpi.service;

import com.sun.net.httpserver.HttpServer;
import net.alex9849.cocktailpi.model.system.update.CheckUpdateResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The update check runs against a local fake of the GitHub releases API, which pages its results like GitHub does.
 */
class SystemServiceUpdateCheckTest {
    private HttpServer server;
    private SystemService systemService;
    /** newest first, like the GitHub API */
    private final List<String> releases = new ArrayList<>();

    @BeforeEach
    void setUp() throws Exception {
        releases.add("{\"tag_name\": \"4.0.0\", \"draft\": true, \"prerelease\": false}");
        releases.add("{\"tag_name\": \"4.0.0-rc1\", \"draft\": false, \"prerelease\": true}");
        for (int i = 134; i >= 0; i--) {
            releases.add("{\"tag_name\": \"1." + i + ".0\", \"draft\": false, \"prerelease\": false}");
        }
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/releases", exchange -> {
            Map<String, String> query = java.util.Arrays.stream(exchange.getRequestURI().getQuery().split("&"))
                    .map(p -> p.split("=")).collect(Collectors.toMap(p -> p[0], p -> p[1]));
            int perPage = Integer.parseInt(query.getOrDefault("per_page", "30"));
            int page = Integer.parseInt(query.getOrDefault("page", "1"));
            List<String> content = releases.stream().skip((long) (page - 1) * perPage).limit(perPage).toList();
            byte[] body = ("[" + String.join(",", content) + "]").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();

        systemService = new SystemService();
        ReflectionTestUtils.setField(systemService, "releasesUrl",
                "http://127.0.0.1:" + server.getAddress().getPort() + "/releases");
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    private CheckUpdateResult checkUpdateFrom(String installedVersion) {
        ReflectionTestUtils.setField(systemService, "appVersion", installedVersion);
        return systemService.checkUpdate();
    }

    /** Regression: only the first page (30 newest releases) was read, older installations couldn't update. */
    @Test
    void oldInstallationsOnLaterPagesFindAnUpdate() {
        CheckUpdateResult result = checkUpdateFrom("1.3.0"); // on the second page

        assertThat(result.isUpdateAvailable()).isTrue();
        assertThat(result.getNewestVersion()).isEqualTo("1.134.0"); // drafts and pre-releases are skipped
    }

    @Test
    void newestVersionHasNoUpdate() {
        CheckUpdateResult result = checkUpdateFrom("1.134.0");

        assertThat(result.isUpdateAvailable()).isFalse();
        assertThat(result.getNewestVersion()).isEqualTo("1.134.0");
    }

    @Test
    void unknownVersionHasNoUpdatePath() {
        assertThatThrownBy(() -> checkUpdateFrom("1.0.0-SNAPSHOT"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Couldn't find own version");
    }
}
