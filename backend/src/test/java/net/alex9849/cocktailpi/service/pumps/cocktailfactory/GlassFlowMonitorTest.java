package net.alex9849.cocktailpi.service.pumps.cocktailfactory;

import net.alex9849.cocktailpi.model.pump.DcPump;
import net.alex9849.cocktailpi.model.pump.Pump;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongToDoubleFunction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class GlassFlowMonitorTest {
    private static final long TICK_MS = 200;

    /** The glass is touched (peak) and lifted (dip) for a moment. */
    private static double touched(long t, double grams) {
        if (t >= 2000 && t < 2400) {
            return grams + 60;
        }
        if (t >= 4000 && t < 4400) {
            return grams - 150;
        }
        return grams;
    }

    private static DcPump pump(int timePerClInMs) {
        DcPump pump = new DcPump();
        pump.setTimePerClInMs(timePerClInMs);
        pump.setTubeCapacityInMl(10d);
        return pump;
    }

    /** Feeds the weight trace at every tick from {@code from} to {@code to} and collects what the monitor reports. */
    private static List<Long> run(GlassFlowMonitor monitor, long from, long to, LongToDoubleFunction grams, Map<Pump, Double> flows) {
        List<Long> reportedAt = new ArrayList<>();
        for (long t = from; t <= to; t += TICK_MS) {
            Set<Pump> empty = monitor.onSample(t, Math.round(grams.applyAsDouble(t)), flows);
            if (!empty.isEmpty()) {
                assertThat(empty).isEqualTo(flows.keySet());
                reportedAt.add(t);
            }
        }
        return reportedAt;
    }

    @Test
    void robustFlowIgnoresAPeakAndADipButNotAGlassThatIsMostlyDisturbed() {
        List<GlassFlowMonitor.Sample> samples = new ArrayList<>();
        List<GlassFlowMonitor.Sample> lifted = new ArrayList<>();
        for (long t = 0; t <= 6000; t += TICK_MS) {
            samples.add(new GlassFlowMonitor.Sample(t, touched(t, 0.01 * t), 0));
            lifted.add(new GlassFlowMonitor.Sample(t, t > 3000 ? -200 : 0.01 * t, 0));
        }

        assertThat(GlassFlowMonitor.robustFlow(samples)).isCloseTo(0.01, within(0.0005));
        assertThat(GlassFlowMonitor.robustFlow(lifted)).isNull();
    }

    @Test
    void reportsThePumpsOnlyAfterTheGlassStoppedFillingForAWhileAndWaitsForTheTubeAfterARefill() {
        DcPump pump = pump(2000);
        Map<Pump, Double> flows = Map.of(pump, 0.005);
        GlassFlowMonitor monitor = new GlassFlowMonitor(true, false);

        // fills as expected, touched twice, then the container runs dry at 10 s
        List<Long> reported = run(monitor, 0, 20000, t -> touched(t, 0.005 * Math.min(t, 10000)), flows);

        assertThat(reported).isNotEmpty();
        assertThat(reported.get(0)).isBetween(10000 + GlassFlowMonitor.EMPTY_PERSIST_MS, 10000 + 2 * GlassFlowMonitor.WINDOW_MS + GlassFlowMonitor.EMPTY_PERSIST_MS);

        // refilled: the 10 ml tube fills for 2 s before anything reaches the glass again
        monitor.onResume(Set.of(pump));
        assertThat(run(monitor, 30000, 40000, t -> 50 + 0.005 * Math.max(0, t - 32000), flows)).isEmpty();
    }

    @Test
    void learnsTheFlowOfAPumpThatRanAloneDespiteATouch() {
        DcPump pump = pump(1000);
        GlassFlowMonitor monitor = new GlassFlowMonitor(false, true);

        // promised 10 ml/s, delivers 8 ml/s
        run(monitor, 0, 10000, t -> touched(t, 0.008 * t), Map.of(pump, 0.01));
        monitor.finish();

        // a quarter of the way from 1000 to 1250 ms/cl
        assertThat(pump.getTimePerClInMs()).isEqualTo(1063);
    }

    @Test
    void learnsNothingWhileOtherPumpsRunOrFromImplausibleFlows() {
        DcPump pump = pump(1000);
        DcPump other = pump(1000);
        GlassFlowMonitor monitor = new GlassFlowMonitor(false, true);

        run(monitor, 0, 10000, t -> 0.016 * t, Map.of(pump, 0.01, other, 0.01));
        run(monitor, 11000, 20000, t -> 0.001 * t, Map.of(pump, 0.01));
        monitor.finish();

        assertThat(pump.getTimePerClInMs()).isEqualTo(1000);
        assertThat(other.getTimePerClInMs()).isEqualTo(1000);
    }
}
