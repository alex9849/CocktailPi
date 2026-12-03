package net.alex9849.cocktailpi.service.wifi;

import net.alex9849.cocktailpi.config.security.AuthTokenFilter;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.payload.dto.wifi.WifiDto;
import net.alex9849.cocktailpi.service.DefaultUserService;
import net.alex9849.cocktailpi.service.WebSocketService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiPredicate;

import static org.assertj.core.api.Assertions.assertThat;

/** Parsing of real nmcli output (NetworkManager 1.52 on a Raspberry Pi 5), the access rule and what the clients are sent. */
class WifiServiceTest {
    private static final String DEVICES_CONNECTED = """
            GENERAL.DEVICE:eth0
            GENERAL.TYPE:ethernet
            GENERAL.STATE:100 (connected)
            GENERAL.CONNECTION:netplan-eth0
            GENERAL.HWADDR:2C:CF:67:5B:97:E2
            IP4.ADDRESS[1]:192.168.178.65/24

            GENERAL.DEVICE:wlan0
            GENERAL.TYPE:wifi
            GENERAL.STATE:100 (connected)
            GENERAL.CONNECTION:netplan-wlan0-HierKlicken
            GENERAL.HWADDR:2C:CF:67:5B:97:E3
            IP4.ADDRESS[1]:192.168.178.51/24
            IP4.ADDRESS[2]:192.168.178.52/24

            GENERAL.DEVICE:lo
            GENERAL.TYPE:loopback
            GENERAL.STATE:100 (connected (externally))
            GENERAL.CONNECTION:lo
            GENERAL.HWADDR:00:00:00:00:00:00
            IP4.ADDRESS[1]:127.0.0.1/8

            GENERAL.DEVICE:p2p-dev-wlan0
            GENERAL.TYPE:wifi-p2p
            GENERAL.STATE:30 (disconnected)
            GENERAL.CONNECTION:
            GENERAL.HWADDR:
            """;

    private static final String DEVICES_HOTSPOT_NO_LAN = """
            GENERAL.DEVICE:eth0
            GENERAL.TYPE:ethernet
            GENERAL.STATE:20 (unavailable)
            GENERAL.CONNECTION:
            GENERAL.HWADDR:2C:CF:67:5B:97:E2

            GENERAL.DEVICE:wlan0
            GENERAL.TYPE:wifi
            GENERAL.STATE:100 (connected)
            GENERAL.CONNECTION:CocktailPi-Hotspot
            GENERAL.HWADDR:2C:CF:67:5B:97:E3
            IP4.ADDRESS[1]:10.42.0.1/24
            """;

    private static final String DEVICES_WIFI_CONNECTING = """
            GENERAL.DEVICE:wlan0
            GENERAL.TYPE:wifi
            GENERAL.STATE:50 (connecting (configuring))
            GENERAL.CONNECTION:netplan-wlan0-HierKlicken
            GENERAL.HWADDR:2C:CF:67:5B:97:E3
            """;

    private static final String WIFI_LIST = """
             :GaesteHierKlicken:80:WPA2
             :HierKlicken:80:WPA2
             :Adeligen:70:WPA2 WPA3
             ::69:WPA2
            *:HierKlicken:68:WPA2
             :Cafe\\:Free:40:
             :Back\\\\slash:30:--
            """;

    @Test
    void splitsEscapedTerseFields() {
        assertThat(Nmcli.splitTerse("*:Cafe\\:Free:40:WPA2")).containsExactly("*", "Cafe:Free", "40", "WPA2");
        assertThat(Nmcli.splitTerse(" :a\\\\b::")).containsExactly(" ", "a\\b", "", "");
    }

    @Test
    void parsesConnectedWifiAndLan() {
        WifiService.NetState state = WifiService.parseNetState(DEVICES_CONNECTED);
        assertThat(state.wifiDevice()).isEqualTo("wlan0");
        assertThat(state.wifiMac()).isEqualTo("2C:CF:67:5B:97:E3");
        assertThat(state.wifiConnected()).isTrue();
        assertThat(state.wifiIp()).isEqualTo("192.168.178.51");
        assertThat(state.hotspotActive()).isFalse();
        assertThat(state.lanConnected()).isTrue();
        assertThat(state.lanIp()).isEqualTo("192.168.178.65");
    }

    @Test
    void theHotspotIsNoWifiConnection() {
        WifiService.NetState state = WifiService.parseNetState(DEVICES_HOTSPOT_NO_LAN);
        assertThat(state.hotspotActive()).isTrue();
        assertThat(state.wifiConnected()).isFalse();
        assertThat(state.wifiIp()).isEqualTo("10.42.0.1");
        assertThat(state.lanConnected()).isFalse();
        assertThat(state.lanIp()).isNull();
    }

    @Test
    void connectingIsNotConnected() {
        WifiService.NetState state = WifiService.parseNetState(DEVICES_WIFI_CONNECTING);
        assertThat(state.wifiConnected()).isFalse();
        assertThat(state.hotspotActive()).isFalse();
        assertThat(state.wifiIp()).isNull();
    }

    @Test
    void withoutWifiDeviceThereIsNoWifi() {
        WifiService.NetState state = WifiService.parseNetState("""
                GENERAL.DEVICE:eth0
                GENERAL.TYPE:ethernet
                GENERAL.STATE:100 (connected)
                GENERAL.CONNECTION:Wired
                IP4.ADDRESS[1]:10.0.0.2/8
                """);
        assertThat(state.wifiDevice()).isNull();
        assertThat(state.lanConnected()).isTrue();
    }

    @Test
    void listsEachNetworkOnceTheConnectedFirst() {
        List<WifiDto.Response.Network> networks = WifiService.parseNetworks(WIFI_LIST);
        assertThat(networks).extracting(WifiDto.Response.Network::getSsid)
                .containsExactly("HierKlicken", "GaesteHierKlicken", "Adeligen", "Cafe:Free", "Back\\slash");
        WifiDto.Response.Network connected = networks.get(0);
        assertThat(connected.isActive()).isTrue();
        assertThat(connected.getSignal()).isEqualTo(80);
        assertThat(connected.isSecured()).isTrue();
        assertThat(networks.get(2).isSecured()).isTrue();
        assertThat(networks.get(3).isSecured()).isFalse();
        assertThat(networks.get(4).isSecured()).isFalse();
    }

    @Test
    void reportsTheErrorWithoutTheWarnings() {
        Nmcli.NmcliException e = new Nmcli.NmcliException("Warning: password for '802-11-wireless-security.psk' not "
                + "given in 'passwd-file' and nmcli cannot ask without '--ask' option.\n"
                + "Error: Connection activation failed: Secrets were required, but not provided.\n");
        assertThat(WifiService.errorOf(e)).isEqualTo("Connection activation failed: Secrets were required, but not provided.");
    }

    @Test
    void theHotspotIsNamedAfterTheMacAddress() {
        assertThat(WifiService.hotspotSsid("2C:CF:67:5B:97:e3")).isEqualTo("CocktailPi-97E3");
    }

    // --- who may change the WiFi ---

    /** Like a real session: the roles of the user (see User#getAuthorities) and the marker of a password-less session */
    private static Authentication session(boolean passwordLess, ERole role) {
        User user = new User();
        user.setAuthority(role);
        List<GrantedAuthority> granted = new ArrayList<>(user.getAuthorities());
        if (passwordLess) {
            granted.add(new SimpleGrantedAuthority(AuthTokenFilter.DEFAULT_USER_SESSION));
        }
        return new UsernamePasswordAuthenticationToken("user", null, granted);
    }

    private static MockHttpServletRequest from(String address) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(address);
        return request;
    }

    private static WifiService service(boolean hotspotActive) {
        WifiService service = new WifiService();
        DefaultUserService defaultUserService = new DefaultUserService() {
            @Override
            public boolean isBehindReverseProxy() {
                return false;
            }
        };
        ReflectionTestUtils.setField(service, "defaultUserService", defaultUserService);
        if (hotspotActive) {
            ReflectionTestUtils.setField(service, "hotspotState", WifiService.parseNetState(DEVICES_HOTSPOT_NO_LAN));
        }
        return service;
    }

    @Test
    void adminsMayAlwaysManage() {
        assertThat(service(false).mayManage(session(false, ERole.ROLE_ADMIN), from("192.168.1.20"))).isTrue();
    }

    @Test
    void theDefaultUserAtTheMachineMayManageWhileTheHotspotRuns() {
        assertThat(service(true).mayManage(session(true, ERole.ROLE_USER), from("127.0.0.1"))).isTrue();
        assertThat(service(false).mayManage(session(true, ERole.ROLE_USER), from("127.0.0.1"))).isFalse();
    }

    @Test
    void theSameRuleForWebSocketSessions() {
        assertThat(service(true).mayManage(session(true, ERole.ROLE_USER), DefaultUserService.Origin.LOCAL)).isTrue();
        assertThat(service(true).mayManage(session(true, ERole.ROLE_USER), DefaultUserService.Origin.REMOTE)).isFalse();
        assertThat(service(false).mayManage(session(true, ERole.ROLE_USER), DefaultUserService.Origin.LOCAL)).isFalse();
        assertThat(service(false).mayManage(session(false, ERole.ROLE_ADMIN), (DefaultUserService.Origin) null)).isTrue();
    }

    @Test
    void otherSessionsMayNotManage() {
        // the default user of remote devices
        assertThat(service(true).mayManage(session(true, ERole.ROLE_USER), from("10.42.0.23"))).isFalse();
        // a password session at the machine
        assertThat(service(true).mayManage(session(false, ERole.ROLE_USER), from("127.0.0.1"))).isFalse();
        assertThat(service(true).mayManage(null, from("127.0.0.1"))).isFalse();
    }

    // --- what the clients are sent over the WebSocket ---

    /** Answers device show with {@link #devices}, saved connections: none, the networks in range: {@link #WIFI_LIST} */
    private static class FakeNmcli extends Nmcli {
        String devices = DEVICES_CONNECTED;
        final List<String> calls = new ArrayList<>();

        @Override
        public String run(String... args) {
            calls.add(String.join(" ", args));
            List<String> command = Arrays.asList(args);
            if (command.contains("device") && command.contains("show")) {
                return devices;
            }
            if (command.contains("wifi") && command.contains("list")) {
                return WIFI_LIST;
            }
            return "";
        }
    }

    private static class FakeWebSocket extends WebSocketService {
        final List<WifiDto.Response.Update> sent = new ArrayList<>();

        @Override
        public synchronized void broadcastWifi(WifiDto.Response.Update update,
                                               BiPredicate<Principal, DefaultUserService.Origin> mayManage) {
            sent.add(update);
        }
    }

    private static WifiService pushingService(FakeNmcli nmcli, FakeWebSocket webSocket, boolean enabled) {
        WifiService service = new WifiService();
        ReflectionTestUtils.setField(service, "isEnabled", enabled);
        ReflectionTestUtils.setField(service, "nmcli", nmcli);
        ReflectionTestUtils.setField(service, "webSocketService", webSocket);
        // the checks of the first run (saved networks, restarting a manual hotspot) are done
        ReflectionTestUtils.setField(service, "retriesChecked", true);
        return service;
    }

    @Test
    void theClientsAreSentTheStateOnlyWhenItChanged() {
        FakeNmcli nmcli = new FakeNmcli();
        FakeWebSocket webSocket = new FakeWebSocket();
        WifiService service = pushingService(nmcli, webSocket, true);

        service.checkConnection();
        assertThat(webSocket.sent).hasSize(1);
        WifiDto.Response.Update update = webSocket.sent.get(0);
        assertThat(update.getHotspot()).isNull();
        assertThat(update.getStatus().isWifiConnected()).isTrue();
        assertThat(update.getStatus().getSsid()).isEqualTo("HierKlicken");
        assertThat(update.getKnown()).isEmpty();

        // nothing changed: one nmcli call (the device state), nothing sent, the subscribers get the last state
        nmcli.calls.clear();
        service.checkConnection();
        assertThat(nmcli.calls).hasSize(1);
        assertThat(webSocket.sent).hasSize(1);
        assertThat(service.getUpdate()).isSameAs(update);
        assertThat(nmcli.calls).hasSize(1);

        nmcli.devices = DEVICES_WIFI_CONNECTING;
        service.checkConnection();
        assertThat(webSocket.sent).hasSize(2);
        assertThat(webSocket.sent.get(1).getStatus().isWifiConnected()).isFalse();
    }

    @Test
    void withoutWifiTheClientsAreSentNotAvailableWithoutNmcliCalls() {
        FakeNmcli nmcli = new FakeNmcli();
        FakeWebSocket webSocket = new FakeWebSocket();
        WifiService service = pushingService(nmcli, webSocket, false);

        WifiDto.Response.Update update = service.getUpdate();
        assertThat(update.getHotspot()).isNull();
        assertThat(update.getStatus().isAvailable()).isFalse();
        service.checkConnection();
        service.checkConnection();
        assertThat(webSocket.sent).containsExactly(update);
        assertThat(nmcli.calls).isEmpty();
    }

    @Test
    void onlyAdminsAreSentTheStatusAndTheSavedNetworks() {
        WifiDto.Response.Hotspot hotspot = new WifiDto.Response.Hotspot("CocktailPi-97E3", "abcd2345ef", null, false);
        WifiDto.Response.Update update = new WifiDto.Response.Update(hotspot, new WifiDto.Response.Status(true, false,
                null, null, "10.42.0.1", false, null), List.of(new WifiDto.Response.KnownNetwork("id", "Home", false)));
        assertThat(update.forUser(true)).isSameAs(update);
        WifiDto.Response.Update forUser = update.forUser(false);
        assertThat(forUser.getHotspot()).isEqualTo(hotspot);
        assertThat(forUser.getStatus()).isNull();
        assertThat(forUser.getKnown()).isNull();
    }
}
