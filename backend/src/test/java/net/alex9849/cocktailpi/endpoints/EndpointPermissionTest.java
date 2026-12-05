package net.alex9849.cocktailpi.endpoints;

import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.authorization.method.PreAuthorizeAuthorizationManager;
import org.springframework.security.config.core.GrantedAuthorityDefaults;
import org.springframework.security.core.Authentication;
import org.springframework.security.util.SimpleMethodInvocation;
import org.springframework.web.client.RestClient;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.*;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the permission level of every REST endpoint against the specification below.
 * <p>
 * The {@code @PreAuthorize} rules are evaluated with the application's own security configuration, but the endpoints
 * are NOT invoked (an allowed {@code PUT /api/system/shutdown} would shut down the machine running the tests).
 * Endpoints that are missing in the specification fail the test, so new endpoints have to be classified.
 */
@IntegrationTest
class EndpointPermissionTest {
    /** Any logged-in user. */
    private static final String AUTHENTICATED = "AUTHENTICATED";
    /** No login required. */
    private static final String PUBLIC = "PUBLIC";

    private static final String CATALOG = "CATALOG";
    private static final String USER = "USER";
    private static final String RECIPE_CREATOR = "RECIPE_CREATOR";
    private static final String PUMP_INGREDIENT_EDITOR = "PUMP_INGREDIENT_EDITOR";
    private static final String ADMIN = "ADMIN";
    private static final String SUPER_ADMIN = "SUPER_ADMIN";

    /**
     * Minimum role per endpoint. Some endpoints additionally check ownership in code
     * (recipes, collections, users, cocktail orders) - that is covered by the CRUD tests.
     */
    private static final Map<String, String> REQUIRED_ROLE = Map.ofEntries(
            entry("POST /api/auth/login", PUBLIC),
            entry("GET /api/auth/refreshToken", AUTHENTICATED),
            entry("PUT /api/auth/passwordOnly", ADMIN),
            entry("GET /api/auth/defaultuser", PUBLIC),
            entry("GET /api/auth/reverseproxy", ADMIN),
            entry("PUT /api/auth/reverseproxy", ADMIN),

            entry("GET /api/category/", AUTHENTICATED),
            entry("GET /api/category/{id}", AUTHENTICATED),
            entry("POST /api/category/", ADMIN),
            entry("PUT /api/category/{id}", ADMIN),
            entry("DELETE /api/category/{id}", ADMIN),

            entry("PUT /api/cocktail/{recipeId}", USER),
            entry("PUT /api/cocktail/{recipeId}/feasibility", USER),
            entry("PUT /api/cocktail/tare", USER),
            entry("GET /api/cocktail/history", USER),
            entry("GET /api/cocktail/statistics", PUMP_INGREDIENT_EDITOR),
            entry("DELETE /api/cocktail/", USER),
            entry("POST /api/cocktail/continueproduction", USER),

            entry("GET /api/collection/", AUTHENTICATED),
            entry("GET /api/collection/{id}", AUTHENTICATED),
            entry("POST /api/collection/", USER),
            entry("PUT /api/collection/{id}", USER),
            entry("DELETE /api/collection/{id}", USER),
            entry("POST /api/collection/{id}/add", USER),
            entry("DELETE /api/collection/{id}/{recipeId}", USER),
            entry("GET /api/collection/{id}/image", PUBLIC),

            entry("GET /api/eventaction/", SUPER_ADMIN),
            entry("GET /api/eventaction/{id}", SUPER_ADMIN),
            entry("GET /api/eventaction/executiongroup", SUPER_ADMIN),
            entry("POST /api/eventaction/", SUPER_ADMIN),
            entry("PUT /api/eventaction/{id}", SUPER_ADMIN),
            entry("DELETE /api/eventaction/{id}", SUPER_ADMIN),
            entry("POST /api/eventaction/{id}/start", SUPER_ADMIN),
            entry("DELETE /api/eventaction/process/{id}", SUPER_ADMIN),

            entry("GET /api/glass/", AUTHENTICATED),
            entry("GET /api/glass/{id}", AUTHENTICATED),
            entry("POST /api/glass/", ADMIN),
            entry("PUT /api/glass/{id}", ADMIN),
            entry("DELETE /api/glass/{id}", ADMIN),

            entry("GET /api/gpio/", SUPER_ADMIN),
            entry("GET /api/gpio/{id}", SUPER_ADMIN),
            entry("GET /api/gpio/status", SUPER_ADMIN),
            entry("GET /api/gpio/{id}/pin", SUPER_ADMIN),
            entry("POST /api/gpio/", SUPER_ADMIN),
            entry("PUT /api/gpio/{id}", SUPER_ADMIN),
            entry("DELETE /api/gpio/{id}", SUPER_ADMIN),
            entry("POST /api/gpio/{id}/restart", SUPER_ADMIN),

            entry("GET /api/ingredientaccess/", ADMIN),
            entry("POST /api/ingredientaccess/", ADMIN),
            entry("PUT /api/ingredientaccess/{id}", ADMIN),
            entry("PUT /api/ingredientaccess/order", ADMIN),
            entry("DELETE /api/ingredientaccess/{id}", ADMIN),
            entry("GET /api/ingredient/", AUTHENTICATED), // full list without filter: ADMIN (checked in code)
            entry("GET /api/ingredient/export", ADMIN),
            entry("GET /api/ingredient/{id}/image", PUBLIC),
            entry("POST /api/ingredient/", ADMIN),
            entry("PUT /api/ingredient/{id}", ADMIN),
            entry("DELETE /api/ingredient/{id}", ADMIN),
            entry("PUT /api/ingredient/{id}/bar", PUMP_INGREDIENT_EDITOR),
            entry("DELETE /api/ingredient/{id}/bar", PUMP_INGREDIENT_EDITOR),

            entry("GET /api/pump/", AUTHENTICATED),
            entry("GET /api/pump/{id}", AUTHENTICATED),
            entry("POST /api/pump/", SUPER_ADMIN),
            entry("PATCH /api/pump/{id}", PUMP_INGREDIENT_EDITOR), // editable fields depend on the role
            entry("DELETE /api/pump/{id}", SUPER_ADMIN),
            entry("PUT /api/pump/{id}/pumpup", PUMP_INGREDIENT_EDITOR),
            entry("PUT /api/pump/{id}/pumpback", PUMP_INGREDIENT_EDITOR),
            entry("PUT /api/pump/{id}/runjob", ADMIN),
            entry("PUT /api/pump/start", PUMP_INGREDIENT_EDITOR),
            entry("PUT /api/pump/stop", PUMP_INGREDIENT_EDITOR),
            entry("GET /api/pump/jobmetrics/{id}", PUMP_INGREDIENT_EDITOR),

            entry("GET /api/pump/settings/reversepumping", ADMIN),
            entry("PUT /api/pump/settings/reversepumping", ADMIN), // changing the hardware config: SUPER_ADMIN (in code)
            entry("GET /api/pump/settings/loadcell", ADMIN),
            entry("PUT /api/pump/settings/loadcell", ADMIN),       // changing the hardware config: SUPER_ADMIN (in code)
            entry("GET /api/pump/settings/loadcell/read", ADMIN),
            entry("PUT /api/pump/settings/loadcell/calibratezero", ADMIN),
            entry("PUT /api/pump/settings/loadcell/calibratereference", ADMIN),
            entry("GET /api/pump/settings/powerlimit", ADMIN),
            entry("PUT /api/pump/settings/powerlimit", SUPER_ADMIN),

            entry("GET /api/recipe/", AUTHENTICATED),
            entry("GET /api/recipe/{id}", AUTHENTICATED),
            entry("GET /api/recipe/{id}/image", PUBLIC),
            entry("GET /api/recipe/ingredient", AUTHENTICATED),
            entry("GET /api/recipe/ingredient/{id}", AUTHENTICATED),
            entry("POST /api/recipe/", RECIPE_CREATOR),
            entry("PUT /api/recipe/{id}", RECIPE_CREATOR),
            entry("DELETE /api/recipe/{id}", RECIPE_CREATOR),

            entry("GET /api/shoppingadvisor/recipes", PUMP_INGREDIENT_EDITOR),
            entry("POST /api/shoppingadvisor/analysis", PUMP_INGREDIENT_EDITOR),
            entry("POST /api/shoppingadvisor/shopping", PUMP_INGREDIENT_EDITOR),
            entry("POST /api/shoppingadvisor/pumps", PUMP_INGREDIENT_EDITOR),

            entry("GET /api/system/version", PUBLIC),
            entry("GET /api/system/settings/appearance", PUBLIC),
            entry("GET /api/system/settings/appearance/language", AUTHENTICATED),
            entry("PUT /api/system/settings/appearance", ADMIN),
            entry("GET /api/system/settings/global", AUTHENTICATED),
            entry("GET /api/system/settings/defaultfilter", AUTHENTICATED),
            entry("PUT /api/system/settings/defaultfilter", ADMIN),
            entry("PUT /api/system/settings/eventmode", ADMIN),
            entry("PUT /api/system/settings/donated", AUTHENTICATED),
            entry("PUT /api/system/settings/sawdonationdisclaimer", AUTHENTICATED),
            entry("GET /api/system/settings/i2c", ADMIN),
            entry("PUT /api/system/settings/i2c", SUPER_ADMIN),
            entry("GET /api/system/i2cprobe", SUPER_ADMIN),
            entry("GET /api/system/pythonlibraries", SUPER_ADMIN),
            entry("GET /api/system/audiodevices", SUPER_ADMIN),
            entry("PUT /api/system/shutdown", ADMIN),
            entry("GET /api/system/checkupdate", SUPER_ADMIN),
            entry("POST /api/system/performupdate", SUPER_ADMIN),
            entry("GET /api/system/backup", SUPER_ADMIN),
            entry("POST /api/system/backup/restore", SUPER_ADMIN),
            entry("POST /api/system/backup/restore/confirm", SUPER_ADMIN),
            entry("GET /api/system/backup/restore", SUPER_ADMIN),

            entry("POST /api/transfer/import", ADMIN),
            entry("POST /api/transfer/import/{id}", ADMIN),
            entry("POST /api/transfer/export", ADMIN),
            entry("POST /api/transfer/export/recipes", ADMIN),

            // WiFi: ADMIN, while the hotspot runs also the default user at the machine (in code, see WifiEndpointTest)
            entry("GET /api/wifi/networks", AUTHENTICATED),
            entry("DELETE /api/wifi/known/{id}", AUTHENTICATED),
            entry("POST /api/wifi/connect", AUTHENTICATED),
            entry("PUT /api/wifi/hotspot", AUTHENTICATED),
            entry("DELETE /api/wifi/hotspot", AUTHENTICATED),
            entry("DELETE /api/wifi/hotspot/password", AUTHENTICATED),

            entry("GET /api/user/", ADMIN),
            entry("GET /api/user/{id}", AUTHENTICATED),   // other users: ADMIN (in code)
            entry("GET /api/user/current", AUTHENTICATED),
            entry("POST /api/user/", ADMIN),
            entry("PUT /api/user/{id}", AUTHENTICATED),   // other users: ADMIN (in code)
            entry("PUT /api/user/current", AUTHENTICATED),
            entry("DELETE /api/user/{id}", ADMIN)
    );

    private static final List<String> ROLE_ORDER = List.of(CATALOG, USER, RECIPE_CREATOR, PUMP_INGREDIENT_EDITOR, ADMIN, SUPER_ADMIN);

    @Autowired
    private RequestMappingHandlerMapping handlerMapping;
    @Autowired
    private GrantedAuthorityDefaults grantedAuthorityDefaults;
    @LocalServerPort
    private int port;

    /** "METHOD /path" -> handler method of all /api endpoints */
    private Map<String, HandlerMethod> endpoints() {
        Map<String, HandlerMethod> result = new TreeMap<>();
        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMapping.getHandlerMethods().entrySet()) {
            RequestMappingInfo info = entry.getKey();
            for (String pattern : info.getPatternValues()) {
                if (!pattern.startsWith("/api/")) {
                    continue;
                }
                for (var method : info.getMethodsCondition().getMethods()) {
                    result.put(method + " " + pattern.replace("//", "/"), entry.getValue());
                }
            }
        }
        return result;
    }

    private boolean isGranted(HandlerMethod handler, ERole role) {
        DefaultMethodSecurityExpressionHandler expressionHandler = new DefaultMethodSecurityExpressionHandler();
        expressionHandler.setDefaultRolePrefix(grantedAuthorityDefaults.getRolePrefix());
        PreAuthorizeAuthorizationManager manager = new PreAuthorizeAuthorizationManager();
        manager.setExpressionHandler(expressionHandler);

        User user = new User();
        user.setUsername("test-" + role.name());
        user.setAuthority(role);
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

        HandlerMethod resolved = handler.createWithResolvedBean();
        Object[] args = new Object[resolved.getMethod().getParameterCount()];
        AuthorizationResult result = manager.authorize(() -> authentication,
                new SimpleMethodInvocation(resolved.getBean(), resolved.getMethod(), args));
        return result == null || result.isGranted(); // no @PreAuthorize: any authenticated user
    }

    private static boolean shouldBeGranted(String requiredRole, ERole role) {
        if (requiredRole.equals(PUBLIC) || requiredRole.equals(AUTHENTICATED)) {
            return true;
        }
        return role.getLevel() >= ROLE_ORDER.indexOf(requiredRole);
    }

    @Test
    void everyEndpointHasAPermissionSpecification() {
        Set<String> actual = endpoints().keySet();

        assertThat(actual).as("endpoints without permission specification").isSubsetOf(REQUIRED_ROLE.keySet());
        assertThat(REQUIRED_ROLE.keySet()).as("specified endpoints that don't exist").isSubsetOf(actual);
    }

    @ParameterizedTest
    @EnumSource(ERole.class)
    void roleHasExactlyTheSpecifiedPermissions(ERole role) {
        List<String> violations = new ArrayList<>();
        endpoints().forEach((endpoint, handler) -> {
            String required = REQUIRED_ROLE.get(endpoint);
            if (required == null) {
                return; // reported by everyEndpointHasAPermissionSpecification
            }
            boolean expected = shouldBeGranted(required, role);
            boolean granted = isGranted(handler, role);
            if (expected != granted) {
                violations.add(endpoint + " (requires " + required + "): " + (granted ? "granted" : "denied"));
            }
        });

        assertThat(violations).as("permission violations for " + role).isEmpty();
    }

    /** Without login only the public endpoints are reachable. Rejected requests are never executed. */
    @Test
    void anonymousUsersCanOnlyAccessPublicEndpoints() {
        RestClient client = RestClient.builder().baseUrl("http://localhost:" + port).build();
        List<String> violations = new ArrayList<>();
        endpoints().keySet().forEach(endpoint -> {
            String required = REQUIRED_ROLE.get(endpoint);
            if (required == null || required.equals(PUBLIC)) {
                return;
            }
            String[] parts = endpoint.split(" ");
            String path = parts[1].replaceAll("\\{[^}]+}", "1");
            int status = client.method(HttpMethod.valueOf(parts[0])).uri(path)
                    .exchange((req, res) -> res.getStatusCode().value());
            if (status != 401) {
                violations.add(endpoint + " -> " + status);
            }
        });
        int versionStatus = client.get().uri("/api/system/version").exchange((req, res) -> res.getStatusCode().value());
        int appearanceStatus = client.get().uri("/api/system/settings/appearance").exchange((req, res) -> res.getStatusCode().value());

        assertThat(violations).as("protected endpoints reachable without login").isEmpty();
        assertThat(versionStatus).isEqualTo(200);
        assertThat(appearanceStatus).isEqualTo(200);
    }
}
