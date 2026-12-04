package net.alex9849.cocktailpi.service.pumps.cocktailfactory;

import net.alex9849.cocktailpi.model.pump.DcPump;
import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.pump.StepperPump;

import java.util.*;

/**
 * Compares the weight of the glass with what the running pumps should deliver. Reports the running pumps if the glass
 * fills far too slowly for a while (their containers are probably empty) and adjusts the calibration of a DC or stepper
 * pump that ran alone to the flow that has been measured. Flows are fitted robustly: touching, pushing or lifting the
 * glass for a moment neither pauses the production nor skews the calibration.
 */
public class GlassFlowMonitor {
    static final long WINDOW_MS = 3000;
    // the glass has to fill too slowly for this long before the pumps are reported
    static final long EMPTY_PERSIST_MS = 3000;
    static final double MIN_EXPECTED_ML = 5;
    static final double EMPTY_FLOW_SHARE = 0.25;
    // a pump that runs alone is measured from this long after it started (liquid on the way, glass settling)
    static final long LEARN_SETTLE_MS = 1000;
    static final double LEARN_RATE = 0.25;
    static final double MAX_LEARN_DEVIATION = 1.5;
    static final double OUTLIER_GRAMS = 3;
    static final double MAX_OUTLIER_SHARE = 0.25;

    record Sample(long time, double grams, double expectedMl) {}

    private final boolean detectEmpty;
    private final boolean learn;
    private final Deque<Sample> window = new ArrayDeque<>();
    private final List<Sample> soloSamples = new ArrayList<>();
    private Pump soloPump;
    private long soloSince;
    private Long lastTime;
    private double expectedMl;
    // after a refill the tubes fill up first: until then nothing reaches the glass
    private double ignoreUntilMl;
    private Long tooSlowSince;

    public GlassFlowMonitor(boolean detectEmpty, boolean learn) {
        this.detectEmpty = detectEmpty;
        this.learn = learn;
    }

    /**
     * @param mlPerMsByRunningPump the pumps running right now with the flow their calibration promises
     * @return the running pumps if the glass hasn't been filling for a while, else an empty set
     */
    public Set<Pump> onSample(long now, long grams, Map<Pump, Double> mlPerMsByRunningPump) {
        if (lastTime != null) {
            expectedMl += (now - lastTime) * mlPerMsByRunningPump.values().stream().mapToDouble(x -> x).sum();
        }
        lastTime = now;
        Sample sample = new Sample(now, grams, expectedMl);
        boolean primed = expectedMl >= ignoreUntilMl;
        if (learn) {
            Pump single = mlPerMsByRunningPump.size() == 1 ? mlPerMsByRunningPump.keySet().iterator().next() : null;
            trackSolo(primed && (single instanceof DcPump || single instanceof StepperPump) ? single : null, sample);
        }
        if (!detectEmpty) {
            return Set.of();
        }
        window.addLast(sample);
        while (now - window.getFirst().time() > WINDOW_MS) {
            window.removeFirst();
        }
        if (mlPerMsByRunningPump.isEmpty() || !isTooSlow()) {
            tooSlowSince = null;
            return Set.of();
        }
        if (tooSlowSince == null) {
            tooSlowSince = now;
        }
        if (now - tooSlowSince < EMPTY_PERSIST_MS) {
            return Set.of();
        }
        return new HashSet<>(mlPerMsByRunningPump.keySet());
    }

    /** The production continues after the containers of the given pumps have been refilled. */
    public void onResume(Set<Pump> refilledPumps) {
        ignoreUntilMl = expectedMl + refilledPumps.stream().mapToDouble(Pump::getTubeCapacityInMl).sum();
        window.clear();
        soloSamples.clear();
        soloPump = null;
        tooSlowSince = null;
        lastTime = null;
    }

    public void finish() {
        trackSolo(null, null);
    }

    private boolean isTooSlow() {
        Sample first = window.getFirst();
        Sample last = window.getLast();
        double expected = last.expectedMl() - first.expectedMl();
        if (first.expectedMl() < ignoreUntilMl || expected < MIN_EXPECTED_ML || last.time() - first.time() < WINDOW_MS / 2) {
            return false;
        }
        Double flow = robustFlow(window);
        return flow != null && flow * (last.time() - first.time()) < EMPTY_FLOW_SHARE * expected;
    }

    private void trackSolo(Pump pump, Sample sample) {
        if (pump != soloPump) {
            learnFromSolo();
            soloPump = pump;
            soloSince = sample == null ? 0 : sample.time();
        } else if (pump != null && sample.time() - soloSince >= LEARN_SETTLE_MS) {
            soloSamples.add(sample);
        }
    }

    private void learnFromSolo() {
        if (soloSamples.size() >= 2) {
            Sample first = soloSamples.get(0);
            Sample last = soloSamples.get(soloSamples.size() - 1);
            long span = last.time() - first.time();
            double expected = last.expectedMl() - first.expectedMl();
            Double flow = robustFlow(soloSamples);
            if (span >= WINDOW_MS && expected >= MIN_EXPECTED_ML && flow != null) {
                double factor = flow * span / expected;
                if (factor <= MAX_LEARN_DEVIATION && factor >= 1 / MAX_LEARN_DEVIATION) {
                    if (soloPump instanceof DcPump dcPump) {
                        dcPump.setTimePerClInMs(smoothed(dcPump.getTimePerClInMs(), factor));
                    } else if (soloPump instanceof StepperPump stepperPump) {
                        stepperPump.setStepsPerCl(smoothed(stepperPump.getStepsPerCl(), factor));
                    }
                }
            }
        }
        soloSamples.clear();
    }

    /** Moves a per-cl value (ms or steps) a bit towards what the measured flow factor says it should be. */
    private static int smoothed(int perCl, double factor) {
        return (int) Math.round(perCl + LEARN_RATE * (perCl / factor - perCl));
    }

    /**
     * Grams per ms the samples rise by: the median of the slopes between all pairs of samples, which a few peaks or dips
     * don't move. Null if more than a quarter of the samples lie more than OUTLIER_GRAMS off the fitted line: the glass
     * has been disturbed too much to tell.
     */
    static Double robustFlow(Collection<Sample> samples) {
        List<Sample> list = new ArrayList<>(samples);
        List<Double> slopes = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            for (int j = i + 1; j < list.size(); j++) {
                long dt = list.get(j).time() - list.get(i).time();
                if (dt != 0) {
                    slopes.add((list.get(j).grams() - list.get(i).grams()) / dt);
                }
            }
        }
        if (slopes.isEmpty()) {
            return null;
        }
        double slope = median(slopes);
        long t0 = list.get(0).time();
        List<Double> offsets = list.stream().map(x -> x.grams() - slope * (x.time() - t0)).toList();
        double offset = median(offsets);
        long outliers = offsets.stream().filter(x -> Math.abs(x - offset) > OUTLIER_GRAMS).count();
        return outliers > list.size() * MAX_OUTLIER_SHARE ? null : slope;
    }

    private static double median(List<Double> values) {
        List<Double> sorted = values.stream().sorted().toList();
        int mid = sorted.size() / 2;
        return sorted.size() % 2 == 0 ? (sorted.get(mid - 1) + sorted.get(mid)) / 2 : sorted.get(mid);
    }
}
