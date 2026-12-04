package net.alex9849.cocktailpi.service.pumps.cocktailfactory;

import net.alex9849.cocktailpi.model.pump.DcPump;
import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.pump.Valve;
import net.alex9849.cocktailpi.testsupport.TestData;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongToDoubleFunction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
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
        DcPump pump = TestData.dcPump(TestData.automated("Gin"), 1000, timePerClInMs);
        pump.setTubeCapacityInMl(10d);
        return pump;
    }

    /** Feeds the weight trace at every tick from {@code from} to {@code to}: when and what the monitor reported first. */
    private static Map.Entry<Long, Map<Pump, Double>> run(GlassFlowMonitor monitor, long from, long to, LongToDoubleFunction grams, Map<Pump, Double> flows) {
        for (long t = from; t <= to; t += TICK_MS) {
            Map<Pump, Double> extraMl = monitor.onSample(t, Math.round(grams.applyAsDouble(t)), flows);
            if (!extraMl.isEmpty()) {
                return Map.entry(t, extraMl);
            }
        }
        return null;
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
        Map.Entry<Long, Map<Pump, Double>> reported = run(monitor, 0, 20000, t -> touched(t, 0.005 * Math.min(t, 10000)), flows);

        long reportedAt = reported.getKey();
        assertThat(reportedAt).isBetween(10000 + GlassFlowMonitor.EMPTY_PERSIST_MS, 10000 + 2 * GlassFlowMonitor.WINDOW_MS + GlassFlowMonitor.EMPTY_PERSIST_MS);
        // to pump extra: the 10 ml tube and what was pumped dry since 10 s
        assertThat(reported.getValue().get(pump)).isCloseTo(10 + 0.005 * (reportedAt - 10000), within(3d));

        // refilled: the 10 ml tube fills for 2 s before anything reaches the glass again
        monitor.onResume(Set.of(pump));
        assertThat(run(monitor, 30000, 40000, t -> 50 + 0.005 * Math.max(0, t - 32000), flows)).isNull();
    }

    @Test
    void noticesASlowPumpRunningDry() {
        DcPump pump = pump(20000);
        GlassFlowMonitor monitor = new GlassFlowMonitor(true, false);

        // 0.5 ml/s: 5 ml take 10 s
        Map.Entry<Long, Map<Pump, Double>> reported = run(monitor, 0, 60000, t -> 0.0005 * Math.min(t, 20000), Map.of(pump, 0.0005));

        assertThat(reported).isNotNull();
        assertThat(reported.getKey()).isGreaterThan(20000 + GlassFlowMonitor.EMPTY_PERSIST_MS);
    }

    @Test
    void reportsAnOpenValveOnlyOnceTheGlassStopsRisingAtAll() {
        Valve valve = TestData.valve(TestData.automated("Gin"), 1000);
        GlassFlowMonitor monitor = new GlassFlowMonitor(true, false);

        // a slow 2 g/s and the touches don't matter, the glass standing still from 10 s on does
        Map.Entry<Long, Map<Pump, Double>> reported = run(monitor, 0, 30000, t -> touched(t, 0.002 * Math.min(t, 10000)), Map.of(valve, 0d));

        assertThat(reported.getKey()).isBetween(10000 + GlassFlowMonitor.EMPTY_PERSIST_MS, 10000 + GlassFlowMonitor.WINDOW_MS + GlassFlowMonitor.EMPTY_PERSIST_MS);
        assertThat(reported.getValue()).containsExactly(entry(valve, 0d));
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
    void learnsTheTubeCapacityWhenTheLiquidArrivesFromAnEmptyTubeDespiteATouch() {
        DcPump pump = pump(5000);
        pump.setPumpedUp(false);
        GlassFlowMonitor monitor = new GlassFlowMonitor(false, true);

        // 2 ml/s, the 10 ml tube really holds 8 ml: liquid from 4 s on
        run(monitor, 0, 3800, t -> touched(t, 0), Map.of(pump, 0.002));
        assertThat(monitor.isTubeFilled()).isFalse();
        run(monitor, 4000, 8000, t -> touched(t, 0.002 * (t - 4000)), Map.of(pump, 0.002));

        assertThat(monitor.isTubeFilled()).isTrue();
        // a quarter of the way to 8 ml
        assertThat(pump.getTubeCapacityInMl()).isCloseTo(9.5, within(0.2));
    }

    @Test
    void learnsNothingWhileOtherPumpsRunFromImplausibleFlowsARunThatEndedDryOrASyrup() {
        DcPump pump = pump(1000);
        DcPump other = pump(1000);
        DcPump syrup = pump(1000);
        syrup.getCurrentIngredient().setPumpTimeMultiplier(2);
        GlassFlowMonitor monitor = new GlassFlowMonitor(false, true);

        run(monitor, 0, 10000, t -> 0.016 * t, Map.of(pump, 0.01, other, 0.01));
        run(monitor, 11000, 20000, t -> 0.001 * t, Map.of(pump, 0.01));
        monitor.onSample(20500, 20, Map.of());
        // a plausible 80 % of the promised flow, but the container runs dry for the last 5 s
        run(monitor, 21000, 35000, t -> 0.008 * (Math.min(t, 30000) - 21000), Map.of(pump, 0.01));
        run(monitor, 36000, 46000, t -> 0.008 * (t - 36000), Map.of(syrup, 0.01));
        monitor.finish();

        assertThat(pump.getTimePerClInMs()).isEqualTo(1000);
        assertThat(other.getTimePerClInMs()).isEqualTo(1000);
        assertThat(syrup.getTimePerClInMs()).isEqualTo(1000);
    }
}
