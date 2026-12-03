package net.alex9849.cocktailpi.service.wifi;

import java.time.Duration;
import java.time.Instant;

/**
 * Decides when the hotspot is started and stopped automatically. Pure logic: fed with the network state on every tick.
 * <ul>
 *     <li>No network (neither WiFi nor LAN) for {@link #OFFLINE_DELAY} (after the start or a drop): start the hotspot.</li>
 *     <li>While an automatically started hotspot runs: look for a known WiFi every {@link #KNOWN_CHECK_INTERVAL}.
 *     If LAN gets connected, it is stopped. A manually started hotspot is left alone.</li>
 * </ul>
 */
public class HotspotFallback {
    public static final Duration OFFLINE_DELAY = Duration.ofMinutes(2);
    public static final Duration KNOWN_CHECK_INTERVAL = Duration.ofMinutes(3);

    public enum Action { NONE, START_HOTSPOT, STOP_HOTSPOT, CHECK_KNOWN_NETWORKS }

    private Instant offlineSince;
    private Instant lastKnownCheck;

    /** wifiConnected: as client; hotspotManual: started by a user */
    public synchronized Action decide(Instant now, boolean wifiConnected, boolean lanConnected,
                                      boolean hotspotActive, boolean hotspotManual) {
        if (hotspotActive) {
            offlineSince = null;
            if (hotspotManual) {
                return Action.NONE;
            }
            if (lanConnected) {
                return Action.STOP_HOTSPOT;
            }
            if (lastKnownCheck == null) {
                lastKnownCheck = now;
            }
            if (!now.isBefore(lastKnownCheck.plus(KNOWN_CHECK_INTERVAL))) {
                lastKnownCheck = now;
                return Action.CHECK_KNOWN_NETWORKS;
            }
            return Action.NONE;
        }
        lastKnownCheck = null;
        if (wifiConnected || lanConnected) {
            offlineSince = null;
            return Action.NONE;
        }
        if (offlineSince == null) {
            offlineSince = now;
        }
        if (!now.isBefore(offlineSince.plus(OFFLINE_DELAY))) {
            offlineSince = null;
            return Action.START_HOTSPOT;
        }
        return Action.NONE;
    }

    /** A user changed the network (e.g. stopped the hotspot): the delay starts again. */
    public synchronized void reset() {
        offlineSince = null;
        lastKnownCheck = null;
    }
}
