package net.alex9849.cocktailpi.service.wifi;

import jakarta.servlet.http.HttpServletRequest;
import net.alex9849.cocktailpi.config.security.AuthTokenFilter;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.payload.dto.wifi.WifiDto;
import net.alex9849.cocktailpi.repository.OptionsRepository;
import net.alex9849.cocktailpi.service.DefaultUserService;
import net.alex9849.cocktailpi.service.WebSocketService;
import net.alex9849.cocktailpi.service.wifi.Nmcli.NmcliException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.security.Principal;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * WiFi through NetworkManager (nmcli; the backend runs as root). Without NetworkManager or a WiFi device (dev machine,
 * older OS) or in demo mode the feature is "not available" and nothing runs in the background. See
 * {@link HotspotFallback} for the automatic hotspot. Changes are pushed to the clients over the WebSocket
 * ({@link WebSocketService#WS_WIFI_DESTINATION}).
 */
@Service
public class WifiService {
    static final String HOTSPOT_CONNECTION = "CocktailPi-Hotspot";
    private static final String REPO_KEY_HOTSPOT_PASSWORD = "WIFI_HOTSPOT_PASSWORD";
    /** set while a hotspot started by a user runs: it is started again after a restart */
    private static final String REPO_KEY_HOTSPOT_MANUAL = "WIFI_HOTSPOT_MANUAL";
    private static final String PASSWORD_CHARS = "abcdefghijkmnpqrstuvwxyz23456789";
    private static final String CONNECT_WAIT_SECONDS = "45";
    private static final Logger logger = LoggerFactory.getLogger(WifiService.class);
    private static final WifiDto.Response.Status NOT_AVAILABLE =
            new WifiDto.Response.Status(false, false, null, null, null, false, null);

    @Value("${alex9849.app.demoMode}")
    private boolean isDemoMode;
    @Value("${alex9849.app.wifi.enabled:true}")
    private boolean isEnabled;
    /** For tests on a machine with cable: the automatic hotspot behaves as if the LAN wasn't connected. */
    @Value("${alex9849.app.wifi.ignoreLanForFallback:false}")
    private boolean ignoreLanForFallback;
    @Value("${server.port:8080}")
    private int port;

    @Autowired
    private Nmcli nmcli;
    @Autowired
    private OptionsRepository optionsRepository;
    @Autowired
    private DefaultUserService defaultUserService;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private WebSocketService webSocketService;

    private final HotspotFallback fallback = new HotspotFallback();
    /** Serializes all changes (users and the background check): nmcli calls on one device must not interleave. */
    private final Object lock = new Object();
    /** The network state from the last check while our hotspot runs, null if it doesn't. */
    private volatile NetState hotspotState;
    private volatile boolean hotspotManual;
    private boolean retriesChecked;
    /** What the clients were sent last, null before the first time */
    private volatile Snapshot snapshot;

    /** wifiConnected: as client (not as hotspot) */
    record NetState(String wifiDevice, String wifiMac, String wifiIp, boolean wifiConnected, boolean hotspotActive,
                    boolean lanConnected, String lanIp) {
    }

    /** A saved WiFi connection (id: its uuid) */
    record KnownNetwork(String id, String ssid, boolean active, boolean retryForever) {
    }

    /** state: the network state the update was read with, null if the feature is not available */
    record Snapshot(NetState state, WifiDto.Response.Update update) {
    }

    /** The status the clients were sent last (it is sent again whenever it changes): the answer to an action */
    public WifiDto.Response.Status getStatus() {
        return getUpdate().getStatus();
    }

    /** The current state (no nmcli call, except for the very first time) */
    public WifiDto.Response.Update getUpdate() {
        if (snapshot == null) {
            synchronized (lock) {
                if (snapshot == null) {
                    refreshQuietly();
                }
            }
        }
        return getLastUpdate();
    }

    /** What the clients were sent last, without waiting for anything (no lock, no nmcli call) */
    public WifiDto.Response.Update getLastUpdate() {
        Snapshot current = snapshot;
        return current != null ? current.update() : new WifiDto.Response.Update(null, NOT_AVAILABLE, List.of());
    }

    /** Scans (takes a few seconds) and lists the networks in range, the strongest first. */
    public List<WifiDto.Response.Network> scan() {
        NetState state = requireState();
        String ownSsid = hotspotSsid(state.wifiMac());
        return listNetworks(state.wifiDevice(), true).stream()
                .filter(n -> !n.getSsid().equals(ownSsid)).toList();
    }

    /**
     * Connects to a network. A known network is reused (with the new password, if one is given). If it fails, a new
     * connection is deleted again and a running hotspot is restarted.
     * @param password null: open network or the stored password of a known network
     */
    public void connect(String ssid, String password) {
        change(() -> {
            NetState state = requireState();
            List<KnownNetwork> before = readKnownNetworks();
            Optional<KnownNetwork> known = before.stream().filter(k -> k.ssid().equals(ssid)).findFirst();
            try {
                if (known.isPresent()) {
                    if (password != null) {
                        nmcli.run("connection", "modify", "uuid", known.get().id(), "wifi-sec.psk", password);
                    }
                    nmcli.run("-w", CONNECT_WAIT_SECONDS, "connection", "up", "uuid", known.get().id());
                } else {
                    // picks the security from the scan result
                    List<String> args = new ArrayList<>(List.of("-w", CONNECT_WAIT_SECONDS, "device", "wifi",
                            "connect", ssid, "ifname", state.wifiDevice()));
                    if (password != null) {
                        args.addAll(List.of("password", password));
                    }
                    nmcli.run(args.toArray(String[]::new));
                }
            } catch (NmcliException e) {
                logger.info("WiFi: connecting to {} failed: {}", ssid, e.getMessage());
                Set<String> ids = before.stream().map(KnownNetwork::id).collect(Collectors.toSet());
                readKnownNetworks().stream().filter(k -> !ids.contains(k.id())).forEach(k -> deleteQuietly(k.id()));
                if (state.hotspotActive()) {
                    startHotspotLocked(hotspotManual);
                }
                throw new IllegalArgumentException("Could not connect to " + ssid + ": " + errorOf(e));
            }
            logger.info("WiFi: connected to {}", ssid);
            makeKnownNetworksRetryForever();
            setHotspotManual(false);
            hotspotState = null;
            fallback.reset();
        });
    }

    public void forget(String id) {
        change(() -> {
            requireState();
            if (readKnownNetworks().stream().noneMatch(k -> k.id().equals(id))) {
                throw new IllegalArgumentException("Unknown network!");
            }
            nmcli.run("connection", "delete", "uuid", id);
            logger.info("WiFi: forgot network {}", id);
        });
    }

    public void startHotspot() {
        change(() -> startHotspotLocked(true));
    }

    public void stopHotspot() {
        change(() -> {
            requireState();
            stopHotspotLocked();
            fallback.reset();
        });
    }

    /** A new password for the hotspot. A running hotspot is restarted with it: its clients have to join again. */
    public void resetHotspotPassword() {
        change(() -> {
            NetState state = requireState();
            transactionTemplate.executeWithoutResult(tx -> optionsRepository.delOption(REPO_KEY_HOTSPOT_PASSWORD, false));
            logger.info("WiFi: new hotspot password");
            if (state.hotspotActive()) {
                startHotspotLocked(hotspotManual);
            }
        });
    }

    /** The running hotspot, null if there is none. Only over the WebSocket: logged-in users see it. */
    private WifiDto.Response.Hotspot hotspotInfo() {
        NetState state = hotspotState;
        if (state == null) {
            return null;
        }
        String setupUrl = state.wifiIp() == null ? null
                : "http://" + state.wifiIp() + (port == 80 ? "" : ":" + port) + "/admin/system/network";
        return new WifiDto.Response.Hotspot(hotspotSsid(state.wifiMac()), hotspotPassword(), setupUrl, hotspotManual);
    }

    public boolean mayManage(Authentication authentication, HttpServletRequest request) {
        return mayManage(authentication, defaultUserService.originOf(request));
    }

    /**
     * WiFi settings (also seeing the status and the saved networks) are for admins. While the hotspot is active, also
     * the default user at the machine (a password-less session from this device) may change them: so one gets out of
     * the hotspot on the touchscreen without a login. The same rule for requests and WebSocket sessions.
     * @param origin where the request or the WebSocket session comes from
     */
    public boolean mayManage(Principal user, DefaultUserService.Origin origin) {
        if (!(user instanceof Authentication authentication)) {
            return false;
        }
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        return authorities.contains(ERole.ROLE_ADMIN) || hotspotState != null
                && authorities.contains(new SimpleGrantedAuthority(AuthTokenFilter.DEFAULT_USER_SESSION))
                && origin == DefaultUserService.Origin.LOCAL;
    }

    /**
     * Every 10 s: the automatic hotspot (see {@link HotspotFallback}). The clients are sent the new state when the
     * network state changed (or the check started or stopped the hotspot).
     */
    @Scheduled(initialDelay = 10_000, fixedDelay = 10_000)
    public void checkConnection() {
        synchronized (lock) {
            NetState state = readNetStateOrNull();
            hotspotState = state != null && state.hotspotActive() ? state : null;
            NetState checkedHotspot = hotspotState;
            try {
                check(state);
            } finally {
                Snapshot last = snapshot;
                if (last == null || !Objects.equals(last.state(), state) || hotspotState != checkedHotspot) {
                    refreshQuietly();
                }
            }
        }
    }

    private void check(NetState state) {
        if (state == null) {
            return;
        }
        if (!retriesChecked) {
            makeKnownNetworksRetryForever();
            retriesChecked = true;
            // a hotspot started by a user stays on after a restart, also with a network connection
            if (!state.hotspotActive() && transactionTemplate.execute(tx ->
                    optionsRepository.getOption(REPO_KEY_HOTSPOT_MANUAL).isPresent())) {
                try {
                    startHotspotLocked(true);
                } catch (RuntimeException e) {
                    logger.warn("WiFi: restarting the hotspot failed: {}", e.getMessage());
                }
                return;
            }
        }
        HotspotFallback.Action action = fallback.decide(Instant.now(), state.wifiConnected(),
                state.lanConnected() && !ignoreLanForFallback, state.hotspotActive(), hotspotManual);
        try {
            switch (action) {
                case START_HOTSPOT -> {
                    logger.info("WiFi: no network connection for {}, starting the hotspot",
                            HotspotFallback.OFFLINE_DELAY);
                    startHotspotLocked(false);
                }
                case STOP_HOTSPOT -> {
                    logger.info("WiFi: LAN connected, stopping the hotspot");
                    stopHotspotLocked();
                }
                case CHECK_KNOWN_NETWORKS -> returnToKnownNetwork(state.wifiDevice());
                case NONE -> {
                }
            }
        } catch (RuntimeException e) {
            logger.warn("WiFi: {} failed: {}", action, e.getMessage());
        }
    }

    /**
     * While the automatic hotspot runs: if a known network is in range, the hotspot is stopped and the network
     * connected (restarted if none works). Two scans while the hotspot stays up: one sometimes sees only a part.
     */
    private void returnToKnownNetwork(String device) {
        List<KnownNetwork> known = readKnownNetworks();
        if (known.isEmpty()) {
            return;
        }
        Set<String> visible = new HashSet<>();
        for (int i = 0; i < 2; i++) {
            listNetworks(device, true).forEach(n -> visible.add(n.getSsid()));
        }
        List<KnownNetwork> candidates = known.stream().filter(k -> visible.contains(k.ssid())).toList();
        if (candidates.isEmpty()) {
            return;
        }
        stopHotspotLocked();
        for (KnownNetwork candidate : candidates) {
            try {
                nmcli.run("-w", CONNECT_WAIT_SECONDS, "connection", "up", "uuid", candidate.id());
                logger.info("WiFi: known network {} found, hotspot stopped", candidate.ssid());
                fallback.reset();
                return;
            } catch (NmcliException e) {
                logger.info("WiFi: connecting to the known network {} failed: {}", candidate.ssid(), e.getMessage());
            }
        }
        startHotspotLocked(false);
    }

    /** Runs a change by a user; the clients are sent the new state also when it failed (e.g. a restarted hotspot) */
    private void change(Runnable change) {
        synchronized (lock) {
            try {
                change.run();
            } finally {
                refreshQuietly();
            }
        }
    }

    /**
     * Reads the current state and sends it to all clients if it differs from what they were sent last. Called with
     * the lock held.
     */
    private Snapshot refresh() {
        NetState state = readNetStateOrNull();
        hotspotState = state != null && state.hotspotActive() ? state : null;
        WifiDto.Response.Update update = state == null
                ? new WifiDto.Response.Update(null, NOT_AVAILABLE, List.of())
                : new WifiDto.Response.Update(hotspotInfo(), statusOf(state), readKnownNetworks().stream()
                        .map(k -> new WifiDto.Response.KnownNetwork(k.id(), k.ssid(), k.active())).toList());
        Snapshot previous = snapshot;
        snapshot = new Snapshot(state, update);
        if (previous == null || !previous.update().equals(update)) {
            webSocketService.broadcastWifi(update, this::mayManage);
        }
        return snapshot;
    }

    private void refreshQuietly() {
        try {
            refresh();
        } catch (RuntimeException e) {
            logger.warn("WiFi: reading the state failed: {}", e.getMessage());
        }
    }

    private WifiDto.Response.Status statusOf(NetState state) {
        WifiDto.Response.Network active = !state.wifiConnected() ? null : listNetworks(state.wifiDevice(), false)
                .stream().filter(WifiDto.Response.Network::isActive).findFirst().orElse(null);
        return new WifiDto.Response.Status(true, state.wifiConnected(), active == null ? null : active.getSsid(),
                active == null ? null : active.getSignal(), state.wifiIp(), state.lanConnected(), state.lanIp());
    }

    private void startHotspotLocked(boolean manual) {
        NetState state = requireState();
        String ssid = hotspotSsid(state.wifiMac());
        deleteQuietly(HOTSPOT_CONNECTION);
        // pmf disabled: some clients can't join a brcmfmac access point with protected management frames
        nmcli.run("connection", "add", "type", "wifi", "ifname", state.wifiDevice(), "con-name", HOTSPOT_CONNECTION,
                "autoconnect", "no", "ssid", ssid, "802-11-wireless.mode", "ap", "802-11-wireless.band", "bg",
                "ipv4.method", "shared", "ipv6.method", "disabled", "wifi-sec.key-mgmt", "wpa-psk",
                "wifi-sec.psk", hotspotPassword(), "wifi-sec.proto", "rsn", "wifi-sec.pairwise", "ccmp",
                "wifi-sec.group", "ccmp", "wifi-sec.pmf", "disable");
        nmcli.run("-w", "30", "connection", "up", "id", HOTSPOT_CONNECTION);
        setHotspotManual(manual);
        fallback.reset();
        logger.info("WiFi: hotspot {} started{}", ssid, manual ? " by a user" : "");
        // the address (for the setup link) is assigned shortly after the activation
        for (int i = 0; i < 10 && (state = readNetState()).wifiIp() == null; i++) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        hotspotState = state.hotspotActive() ? state : null;
    }

    private void stopHotspotLocked() {
        try {
            nmcli.run("connection", "down", "id", HOTSPOT_CONNECTION);
            logger.info("WiFi: hotspot stopped");
        } catch (NmcliException e) {
            // wasn't active
        }
        hotspotState = null;
        setHotspotManual(false);
    }

    private void setHotspotManual(boolean manual) {
        hotspotManual = manual;
        transactionTemplate.executeWithoutResult(tx -> {
            if (manual) {
                optionsRepository.setOption(REPO_KEY_HOTSPOT_MANUAL, "true");
            } else {
                optionsRepository.delOption(REPO_KEY_HOTSPOT_MANUAL, false);
            }
        });
    }

    private String hotspotPassword() {
        return transactionTemplate.execute(tx -> optionsRepository.getOption(REPO_KEY_HOTSPOT_PASSWORD).orElseGet(() -> {
            SecureRandom random = new SecureRandom();
            StringBuilder password = new StringBuilder();
            for (int i = 0; i < 10; i++) {
                password.append(PASSWORD_CHARS.charAt(random.nextInt(PASSWORD_CHARS.length())));
            }
            optionsRepository.setOption(REPO_KEY_HOTSPOT_PASSWORD, password.toString());
            return password.toString();
        }));
    }

    private void deleteQuietly(String idOrName) {
        try {
            nmcli.run("connection", "delete", idOrName);
        } catch (NmcliException e) {
            // didn't exist
        }
    }

    /** Every user action starts here: in demo mode it is rejected, also if the host had a WiFi device. */
    private NetState requireState() {
        if (isDemoMode) {
            throw new IllegalArgumentException("WiFi settings aren't available in demo-mode!");
        }
        NetState state = readNetStateOrNull();
        if (state == null) {
            throw new IllegalStateException("WiFi settings are not available!");
        }
        return state;
    }

    /** @return null if the feature is not available */
    private NetState readNetStateOrNull() {
        if (!isEnabled || isDemoMode) {
            return null;
        }
        try {
            NetState state = readNetState();
            return state.wifiDevice() == null ? null : state;
        } catch (NmcliException e) {
            return null;
        }
    }

    private NetState readNetState() {
        return parseNetState(nmcli.run("-t", "-f",
                "GENERAL.DEVICE,GENERAL.TYPE,GENERAL.STATE,GENERAL.CONNECTION,GENERAL.HWADDR,IP4.ADDRESS",
                "device", "show"));
    }

    private List<WifiDto.Response.Network> listNetworks(String device, boolean rescan) {
        return parseNetworks(nmcli.run("-t", "-f", "IN-USE,SSID,SIGNAL,SECURITY", "device", "wifi", "list",
                "--rescan", rescan ? "yes" : "no", "ifname", device));
    }

    /**
     * NetworkManager gives up after a few failed attempts by default, and the router sometimes rejects the first
     * attempts after a boot. So all saved networks keep retrying, also the ones created outside of CocktailPi.
     */
    private void makeKnownNetworksRetryForever() {
        readKnownNetworks().stream().filter(k -> !k.retryForever()).forEach(k -> {
            try {
                nmcli.run("connection", "modify", "uuid", k.id(), "connection.autoconnect-retries", "0");
                logger.info("WiFi: {} keeps retrying to connect from now on", k.ssid());
            } catch (NmcliException e) {
                logger.warn("WiFi: couldn't set the retries of {}: {}", k.ssid(), e.getMessage());
            }
        });
    }

    /** The saved WiFi client connections (not the hotspot), the most recently used first */
    private List<KnownNetwork> readKnownNetworks() {
        List<KnownNetwork> known = new ArrayList<>();
        Nmcli.parseTable(nmcli.run("-t", "-f", "UUID,TYPE,ACTIVE,TIMESTAMP", "connection", "show")).stream()
                .filter(row -> row.size() >= 4 && row.get(1).equals("802-11-wireless"))
                .sorted(Comparator.comparing((List<String> row) -> parseLong(row.get(3))).reversed())
                .forEach(row -> {
                    Map<String, String> details = Nmcli.parseSections(nmcli.run("-t", "-f",
                            "802-11-wireless.ssid,802-11-wireless.mode,connection.autoconnect-retries",
                            "connection", "show", "uuid", row.get(0))).stream().findFirst().orElse(Map.of());
                    if (!"ap".equals(details.get("802-11-wireless.mode"))) {
                        known.add(new KnownNetwork(row.get(0), details.getOrDefault("802-11-wireless.ssid", ""),
                                row.get(2).equals("yes"), "0".equals(details.get("connection.autoconnect-retries"))));
                    }
                });
        return known;
    }

    static NetState parseNetState(String deviceShowOutput) {
        Map<String, String> wifi = null;
        Map<String, String> lan = null;
        for (Map<String, String> device : Nmcli.parseSections(deviceShowOutput)) {
            String type = device.getOrDefault("GENERAL.TYPE", "");
            if (type.equals("wifi") && (wifi == null || "wlan0".equals(device.get("GENERAL.DEVICE")))) {
                wifi = device;
            }
            if (type.equals("ethernet") && isConnected(device) && lan == null) {
                lan = device;
            }
        }
        if (wifi == null) {
            return new NetState(null, null, null, false, false, lan != null, ip(lan));
        }
        boolean wifiUp = isConnected(wifi);
        boolean hotspotActive = wifiUp && HOTSPOT_CONNECTION.equals(wifi.get("GENERAL.CONNECTION"));
        return new NetState(wifi.get("GENERAL.DEVICE"), wifi.get("GENERAL.HWADDR"), wifiUp ? ip(wifi) : null,
                wifiUp && !hotspotActive, hotspotActive, lan != null, ip(lan));
    }

    /** One entry per SSID (several access points of one network: the strongest), hidden networks left out. */
    static List<WifiDto.Response.Network> parseNetworks(String wifiListOutput) {
        Map<String, WifiDto.Response.Network> bySsid = new LinkedHashMap<>();
        for (List<String> row : Nmcli.parseTable(wifiListOutput)) {
            if (row.size() < 4 || row.get(1).isEmpty()) {
                continue;
            }
            String ssid = row.get(1);
            String security = row.get(3).trim();
            bySsid.merge(ssid, new WifiDto.Response.Network(ssid, (int) parseLong(row.get(2)),
                    !security.isEmpty() && !security.equals("--"), row.get(0).trim().equals("*")),
                    (a, b) -> new WifiDto.Response.Network(ssid, Math.max(a.getSignal(), b.getSignal()), a.isSecured(),
                            a.isActive() || b.isActive()));
        }
        return bySsid.values().stream().sorted(Comparator.comparing(WifiDto.Response.Network::isActive)
                .thenComparing(WifiDto.Response.Network::getSignal).reversed()).toList();
    }

    /** The last line of an nmcli error without its "Error: " prefix (the lines before are warnings). */
    static String errorOf(NmcliException e) {
        String[] lines = e.getMessage().strip().split("\n");
        return lines[lines.length - 1].replaceFirst("^Error: ", "");
    }

    /** "CocktailPi-" and the last 4 hex digits of the MAC address of the WiFi device */
    static String hotspotSsid(String mac) {
        String hex = mac == null ? "" : mac.replace(":", "").toUpperCase(Locale.ROOT);
        return "CocktailPi-" + (hex.length() >= 4 ? hex.substring(hex.length() - 4) : "0000");
    }

    private static boolean isConnected(Map<String, String> device) {
        return device.getOrDefault("GENERAL.STATE", "").startsWith("100 ");
    }

    private static String ip(Map<String, String> device) {
        String address = device == null ? null : device.get("IP4.ADDRESS");
        return address == null || address.isEmpty() ? null : address.replaceAll("/\\d+$", "");
    }

    private static long parseLong(String value) {
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
