package net.alex9849.cocktailpi.endpoints;

import net.alex9849.cocktailpi.repository.OptionsRepository;
import net.alex9849.cocktailpi.service.DefaultUserService;
import net.alex9849.cocktailpi.service.DefaultUserService.Origin;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.testsupport.ApiClient;
import net.alex9849.cocktailpi.testsupport.ApiClient.Response;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.messaging.converter.JacksonJsonMessageConverter;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.messaging.simp.stomp.ConnectionLostException;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The optional default user: requests without token are this user (password-less session), its restriction and what
 * happens when the setting or the user changes. Like the default glass it is a flag of the user (and its save request).
 */
@IntegrationTest
class DefaultUserTest {
    private static final String PASSWORD = "secret123";

    @LocalServerPort
    private int port;

    @Autowired
    private DefaultUserService defaultUserService;
    @Autowired
    private OptionsRepository optionsRepository;
    private ApiClient superAdmin;
    /** Sends no token: the default user, if one is active */
    private ApiClient anonymous;
    private String suffix;

    @BeforeEach
    void setUp() {
        suffix = UUID.randomUUID().toString().substring(0, 6);
        superAdmin = ApiClient.login(port, "admin", "123456");
        anonymous = ApiClient.anonymous(port);
    }

    /** All integration tests share one database: never leave a default user behind. */
    @AfterEach
    void tearDown() {
        for (Origin origin : Origin.values()) {
            optionsRepository.delOption(origin.repoKey, false);
        }
        optionsRepository.delOption(DefaultUserService.REPO_KEY_IDLE_TIMEOUT, false);
        optionsRepository.delOption(DefaultUserService.REPO_KEY_BEHIND_REVERSE_PROXY, false);
    }

    private static Map<String, Object> map(Object... keyValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    private String username(String prefix) {
        return prefix + suffix;
    }

    private long createUser(String prefix, ERole role) {
        Response response = superAdmin.post("/api/user/", map("username", username(prefix), "password", PASSWORD,
                "adminLevel", role.getLevel(), "accountNonLocked", true));
        assertThat(response.status()).as("create user " + prefix).isEqualTo(201);
        return response.id();
    }

    private Response updateUser(long id, String prefix, ERole role, boolean nonLocked) {
        return superAdmin.put("/api/user/" + id, map("updatePassword", false, "userDto",
                map("username", username(prefix), "password", "ignored", "adminLevel", role.getLevel(),
                        "accountNonLocked", nonLocked)));
    }

    /** Saves the user unchanged except for the default user flag of the local requests, like the user editor does. */
    private Response saveDefaultUser(long id, boolean defaultUser) {
        return saveDefaultUser(id, "defaultUserLocal", defaultUser);
    }

    /** @param flag defaultUserLocal or defaultUserRemote */
    private Response saveDefaultUser(long id, String flag, boolean defaultUser) {
        Response current = superAdmin.get("/api/user/" + id);
        assertThat(current.status()).isEqualTo(200);
        return superAdmin.put("/api/user/" + id, map("updatePassword", false, "userDto", map(
                "username", current.body().get("username").asString(), "password", "ignored",
                "adminLevel", current.body().get("adminLevel").asInt(),
                "accountNonLocked", current.body().get("accountNonLocked").asBoolean(), flag, defaultUser)));
    }

    private void setDefaultUser(long userId) {
        assertThat(saveDefaultUser(userId, true).status()).isEqualTo(200);
    }

    private Long withoutToken() {
        return withoutToken(anonymous);
    }

    /** @return the id of the user a request without token is authenticated as, null if it is unauthenticated */
    private Long withoutToken(ApiClient client) {
        Response current = client.get("/api/user/current");
        if (current.status() == 401) {
            return null;
        }
        assertThat(current.status()).isEqualTo(200);
        return current.body().get("id").asLong();
    }

    private Response saveProfile(ApiClient client, String prefix, ERole role) {
        return client.put("/api/user/current", map("updatePassword", true, "userDto",
                map("username", username(prefix), "password", "changed123", "adminLevel", role.getLevel(),
                        "accountNonLocked", true)));
    }

    @Test
    void aRequestWithoutTokenIsTheDefaultUser() {
        assertThat(withoutToken()).isNull();

        long id = createUser("guest", ERole.ROLE_USER);
        setDefaultUser(id);
        assertThat(withoutToken()).isEqualTo(id);
        // an invalid token is not treated as "no token"
        assertThat(ApiClient.withToken(port, "garbage").get("/api/user/current").status()).isEqualTo(401);
    }

    /** Like the default glass: marking a user replaces the previous one, unmarking turns the automatic login off. */
    @Test
    void markingAnotherUserReplacesTheDefaultUser() {
        long first = createUser("fst", ERole.ROLE_USER);
        long second = createUser("snd", ERole.ROLE_USER);
        setDefaultUser(first);

        assertThat(saveDefaultUser(second, true).status()).isEqualTo(200);
        assertThat(withoutToken()).isEqualTo(second);
        // a save without the flag keeps it
        assertThat(updateUser(second, "snd", ERole.ROLE_RECIPE_CREATOR, true).status()).isEqualTo(200);
        assertThat(withoutToken()).isEqualTo(second);

        assertThat(saveDefaultUser(second, false).status()).isEqualTo(200);
        assertThat(withoutToken()).isNull();
    }

    @Test
    void aLockedDefaultUserIsInactive() {
        long id = createUser("lck", ERole.ROLE_USER);
        setDefaultUser(id);

        assertThat(updateUser(id, "lck", ERole.ROLE_USER, false).status()).isEqualTo(200);
        assertThat(withoutToken()).isNull();

        assertThat(updateUser(id, "lck", ERole.ROLE_USER, true).status()).isEqualTo(200);
        assertThat(withoutToken()).isEqualTo(id);

        // the same in one save: marked and locked
        long other = createUser("lc2", ERole.ROLE_USER);
        assertThat(superAdmin.put("/api/user/" + other, map("updatePassword", false, "userDto", map(
                "username", username("lc2"), "password", "ignored", "adminLevel", ERole.ROLE_USER.getLevel(), "accountNonLocked", false,
                "defaultUserLocal", true))).status()).isEqualTo(200);
        assertThat(withoutToken()).isNull();
    }

    /** The automatic login applies to the whole machine: a user without admin rights can't turn it on for himself. */
    @Test
    void onlyAdminsConfigureTheAutomaticLogin() {
        long id = createUser("own", ERole.ROLE_USER);
        ApiClient user = ApiClient.login(port, username("own"), PASSWORD);
        assertThat(user.put("/api/user/current", map("updatePassword", false, "userDto", map(
                "username", username("own"), "password", "ignored", "adminLevel", ERole.ROLE_USER.getLevel(),
                "accountNonLocked", true, "defaultUserLocal", true, "defaultUserRemote", true,
                "defaultUserIdleTimeoutSeconds", 5))).status()).isEqualTo(200);
        assertThat(defaultUserService.getActiveDefaultUser(Origin.LOCAL)).isEmpty();
        assertThat(defaultUserService.getActiveDefaultUser(Origin.REMOTE)).isEmpty();
        assertThat(optionsRepository.getOption(DefaultUserService.REPO_KEY_IDLE_TIMEOUT)).isEmpty();

        // an admin may
        setDefaultUser(id);
        assertThat(withoutToken()).isEqualTo(id);
    }

    /** SQLite may hand out the id again: the next user must not become the default user. */
    @Test
    void deletingTheDefaultUserRemovesTheSetting() {
        long id = createUser("del", ERole.ROLE_USER);
        setDefaultUser(id);

        assertThat(superAdmin.delete("/api/user/" + id).status()).isEqualTo(204);
        createUser("nxt", ERole.ROLE_USER);
        assertThat(withoutToken()).isNull();
    }

    /** The only restriction without password: users that can't manage users can't edit their own profile. */
    @Test
    void withoutPasswordOnlyAdminsCanEditTheirProfile() {
        setDefaultUser(createUser("bar", ERole.ROLE_PUMP_INGREDIENT_EDITOR));
        assertThat(saveProfile(anonymous, "bar", ERole.ROLE_PUMP_INGREDIENT_EDITOR).status()).isEqualTo(403);

        setDefaultUser(createUser("adm", ERole.ROLE_ADMIN));
        assertThat(saveProfile(anonymous, "adm", ERole.ROLE_ADMIN).status()).isEqualTo(200);
    }

    private Origin originOf(String remoteAddress) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(remoteAddress);
        return defaultUserService.originOf(request);
    }

    /** Remote guests may get another (e.g. read-only) default user than the machine itself. */
    @Test
    void requestsFromThisMachineAndFromOtherDevicesHaveTheirOwnDefaultUser() {
        long local = createUser("loc", ERole.ROLE_USER);
        setDefaultUser(local);
        assertThat(originOf("192.168.1.20")).isEqualTo(Origin.REMOTE);
        assertThat(defaultUserService.getActiveDefaultUser(Origin.REMOTE)).isEmpty();

        long remote = createUser("rem", ERole.ROLE_CATALOG);
        assertThat(saveDefaultUser(remote, "defaultUserRemote", true).status()).isEqualTo(200);
        assertThat(defaultUserService.getActiveDefaultUser(originOf("192.168.1.20")).orElseThrow().getId())
                .isEqualTo(remote);
        assertThat(originOf("127.0.0.1")).isEqualTo(Origin.LOCAL);
        assertThat(originOf("0:0:0:0:0:0:0:1")).isEqualTo(Origin.LOCAL);
        assertThat(originOf("::ffff:127.0.0.1")).isEqualTo(Origin.LOCAL);
        // the test client runs on this machine
        assertThat(withoutToken()).isEqualTo(local);
        assertThat(anonymous.get("/api/auth/defaultuser").body().get("username").asString()).isEqualTo(username("loc"));
        assertThat(superAdmin.get("/api/user/" + remote).body().get("defaultUserRemote").asBoolean()).isTrue();
        assertThat(superAdmin.get("/api/user/" + remote).body().get("defaultUserLocal").asBoolean()).isFalse();
    }

    /** Behind a reverse proxy every request comes from the proxy: then the forwarded client address counts. */
    @Test
    void behindAReverseProxyTheForwardedAddressCounts() {
        long local = createUser("lop", ERole.ROLE_USER);
        long remote = createUser("rep", ERole.ROLE_CATALOG);
        setDefaultUser(local);
        assertThat(saveDefaultUser(remote, "defaultUserRemote", true).status()).isEqualTo(200);
        // the guest sends its own X-Forwarded-For pretending to be local, the proxy appends the real address
        ApiClient guest = ApiClient.forwardedFor(port, "127.0.0.1, 203.0.113.7");

        // without the setting the header is ignored, otherwise anyone could claim to be local
        assertThat(withoutToken(guest)).isEqualTo(local);

        assertThat(superAdmin.put("/api/auth/reverseproxy", true).status()).isEqualTo(200);
        assertThat(withoutToken(guest)).isEqualTo(remote);
        assertThat(guest.get("/api/auth/defaultuser").body().get("username").asString()).isEqualTo(username("rep"));
        assertThat(withoutToken(ApiClient.forwardedFor(port, "127.0.0.1"))).isEqualTo(local);
        // requests to the machine itself that don't pass the proxy
        assertThat(withoutToken()).isEqualTo(local);
    }

    // ---- websocket ----

    private WebSocketStompClient stompClient() {
        // like the frontend: STOMP over SockJS
        WebSocketStompClient client = new WebSocketStompClient(
                new SockJsClient(List.of(new WebSocketTransport(new StandardWebSocketClient()))));
        client.setMessageConverter(new JacksonJsonMessageConverter());
        return client;
    }

    /** @return the username of the STOMP session (CONNECTED frame), null if the connection is refused */
    private String stompUser(String token) throws Exception {
        return stompUser(token, new WebSocketHttpHeaders());
    }

    private String stompUser(String token, WebSocketHttpHeaders handshakeHeaders) throws Exception {
        StompHeaders connectHeaders = new StompHeaders();
        if (token != null) {
            connectHeaders.add("Authorization", "Bearer " + token);
        }
        BlockingQueue<String> user = new LinkedBlockingQueue<>();
        StompSession session;
        try {
            session = stompClient().connectAsync("http://localhost:" + port + "/websocket",
                    handshakeHeaders, connectHeaders, new StompSessionHandlerAdapter() {
                        @Override
                        public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                            user.add(connectedHeaders.getFirst("user-name"));
                        }
                    }).get(10, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            // an unauthenticated CONNECT is refused (WebSocketSecurityConfig)
            assertThat(e.getCause()).isInstanceOf(ConnectionLostException.class);
            return null;
        }
        try {
            return user.poll(10, TimeUnit.SECONDS);
        } finally {
            session.disconnect();
        }
    }

    @Test
    void aWebsocketConnectWithoutTokenIsTheDefaultUser() throws Exception {
        assertThat(stompUser(null)).isNull();

        setDefaultUser(createUser("wsu", ERole.ROLE_USER));
        assertThat(stompUser(null)).isEqualTo(username("wsu"));
        assertThat(stompUser("garbage")).isNull();

        assertThat(saveDefaultUser(createUser("wsr", ERole.ROLE_CATALOG), "defaultUserRemote", true).status())
                .isEqualTo(200);
        assertThat(superAdmin.put("/api/auth/reverseproxy", true).status()).isEqualTo(200);
        WebSocketHttpHeaders remote = new WebSocketHttpHeaders();
        remote.add("X-Forwarded-For", "203.0.113.7");
        assertThat(stompUser(null, remote)).isEqualTo(username("wsr"));
    }
}
