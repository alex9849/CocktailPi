package net.alex9849.cocktailpi.service.wifi;

import net.alex9849.cocktailpi.service.wifi.HotspotFallback.Action;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class HotspotFallbackTest {
    private static final Instant START = Instant.parse("2026-12-03T10:00:00Z");
    private final HotspotFallback fallback = new HotspotFallback();

    private static Instant at(long seconds) {
        return START.plusSeconds(seconds);
    }

    /** neither WiFi nor LAN, no hotspot */
    private Action offline(long seconds) {
        return fallback.decide(at(seconds), false, false, false, false);
    }

    @Test
    void startsTheHotspotAfterTwoMinutesWithoutNetwork() {
        assertThat(offline(0)).isEqualTo(Action.NONE);
        assertThat(offline(60)).isEqualTo(Action.NONE);
        assertThat(offline(119)).isEqualTo(Action.NONE);
        assertThat(offline(120)).isEqualTo(Action.START_HOTSPOT);
    }

    @Test
    void neverStartsWithLanOrWifi() {
        for (long s = 0; s < 3600; s += 10) {
            assertThat(fallback.decide(at(s), false, true, false, false)).isEqualTo(Action.NONE);
            assertThat(fallback.decide(at(s), true, false, false, false)).isEqualTo(Action.NONE);
        }
    }

    @Test
    void aDropRestartsTheDelay() {
        assertThat(offline(0)).isEqualTo(Action.NONE);
        assertThat(offline(100)).isEqualTo(Action.NONE);
        assertThat(fallback.decide(at(110), true, false, false, false)).isEqualTo(Action.NONE);
        // dropped again at 1000s: two minutes from there
        assertThat(offline(1000)).isEqualTo(Action.NONE);
        assertThat(offline(1110)).isEqualTo(Action.NONE);
        assertThat(offline(1120)).isEqualTo(Action.START_HOTSPOT);
    }

    @Test
    void looksForKnownNetworksWhileTheAutomaticHotspotRuns() {
        Duration interval = HotspotFallback.KNOWN_CHECK_INTERVAL;
        assertThat(fallback.decide(at(0), false, false, true, false)).isEqualTo(Action.NONE);
        assertThat(fallback.decide(at(interval.toSeconds() - 1), false, false, true, false)).isEqualTo(Action.NONE);
        assertThat(fallback.decide(at(interval.toSeconds()), false, false, true, false))
                .isEqualTo(Action.CHECK_KNOWN_NETWORKS);
        assertThat(fallback.decide(at(interval.toSeconds() + 10), false, false, true, false)).isEqualTo(Action.NONE);
        assertThat(fallback.decide(at(2 * interval.toSeconds()), false, false, true, false))
                .isEqualTo(Action.CHECK_KNOWN_NETWORKS);
    }

    @Test
    void leavesAManualHotspotAlone() {
        for (long s = 0; s < 3600; s += 10) {
            assertThat(fallback.decide(at(s), false, false, true, true)).isEqualTo(Action.NONE);
            assertThat(fallback.decide(at(s), false, true, true, true)).isEqualTo(Action.NONE);
        }
    }

    @Test
    void stopsTheAutomaticHotspotWhenLanIsConnected() {
        assertThat(fallback.decide(at(0), false, false, true, false)).isEqualTo(Action.NONE);
        assertThat(fallback.decide(at(10), false, true, true, false)).isEqualTo(Action.STOP_HOTSPOT);
    }

    @Test
    void theDelayStartsAgainAfterTheHotspotWasStoppedOrAReset() {
        assertThat(fallback.decide(at(0), false, false, true, false)).isEqualTo(Action.NONE);
        // a user stopped the hotspot at 50s
        fallback.reset();
        assertThat(offline(50)).isEqualTo(Action.NONE);
        assertThat(offline(169)).isEqualTo(Action.NONE);
        assertThat(offline(170)).isEqualTo(Action.START_HOTSPOT);
    }
}
