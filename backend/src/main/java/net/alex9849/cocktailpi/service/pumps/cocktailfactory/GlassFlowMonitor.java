package net.alex9849.cocktailpi.service.pumps.cocktailfactory;

import net.alex9849.cocktailpi.model.pump.DcPump;
import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.pump.StepperPump;
import net.alex9849.cocktailpi.model.pump.Valve;

import java.util.*;
import java.util.stream.IntStream;

/**
 * Compares the weight of the glass with what the running pumps should deliver. Reports the running pumps if the glass
 * fills far too slowly for a while (their containers are probably empty), with what they have to pump extra after
 * the refill. Valves aren't calibrated: an open valve is reported if the glass doesn't fill at all. Also adjusts the
 * calibration of a DC or stepper pump that ran alone to the flow that has been measured, or its tube capacity to
 * what it pumped until the liquid arrived if it filled its empty tube alone. Flows are fitted robustly: touching, pushing or lifting the
 * glass for a moment neither pauses the production nor skews the calibration.
 */
public class GlassFlowMonitor {
    // flows are judged over at least this long and MIN_EXPECTED_ML (slow pumps need longer), at most MAX_WINDOW_MS
    static final long WINDOW_MS = 3000;
    static final long MAX_WINDOW_MS = 15000;
    // the glass has to fill too slowly for this long before the pumps are reported
    static final long EMPTY_PERSIST_MS = 3000;
    static final double MIN_EXPECTED_ML = 5;
    static final double EMPTY_FLOW_SHARE = 0.25;
    // a pump that runs alone is measured from this long after it started (liquid on the way, glass settling)
    static final long LEARN_SETTLE_MS = 1000;
    static final double LEARN_RATE = 0.25;
    // also how much more than its tube capacity a pump filling its empty tube alone pumps at most
    public static final double MAX_LEARN_DEVIATION = 1.5;
    // the liquid has arrived once the glass weighs this much more, and keeps rising, for this long
    static final double ARRIVAL_GRAMS = 2;
    static final long ARRIVAL_MS = 1000;
    static final double OUTLIER_GRAMS = 3;
    static final double MAX_OUTLIER_SHARE = 0.25;
    // the fit compares all pairs of samples: thinned out to this many
    static final int MAX_FIT_SAMPLES = 40;

    record Sample(long time, double grams, double expectedMl) {}

    private final boolean detectEmpty;
    private final boolean learn;
    private final List<Sample> window = new ArrayList<>();
    private final List<Sample> soloSamples = new ArrayList<>();
    private Pump soloPump;
    private Sample tubeStart;
    private final List<Sample> arrival = new ArrayList<>();
    private boolean tubeFilled;
    private long soloSince;
    private Long lastTime;
    private double expectedMl;
    // after a refill the tubes fill up first: until then nothing reaches the glass
    private double ignoreUntilMl;
    private Long tooSlowSince;
    private Long valveOpenSince;
    // where the window began when the glass started filling too slowly: what was expected since then has been missed
    private Sample dryFrom;

    public GlassFlowMonitor(boolean detectEmpty, boolean learn) {
        this.detectEmpty = detectEmpty;
        this.learn = learn;
    }

    /**
     * @param mlPerMsByRunningPump the pumps running right now with the flow their calibration promises, 0 for an open
     *                             valve
     * @return if the glass hasn't been filling for a while, the running pumps with the ml they have to pump extra once
     * refilled (refilling the tube and what they pumped dry), else an empty map
     */
    public Map<Pump, Double> onSample(long now, long grams, Map<Pump, Double> mlPerMsByRunningPump) {
        if (lastTime != null) {
            expectedMl += (now - lastTime) * mlPerMsByRunningPump.values().stream().mapToDouble(x -> x).sum();
        }
        lastTime = now;
        Sample sample = new Sample(now, grams, expectedMl);
        boolean primed = expectedMl >= ignoreUntilMl;
        if (learn) {
            Pump single = mlPerMsByRunningPump.size() == 1 ? mlPerMsByRunningPump.keySet().iterator().next() : null;
            if (isLearnable(single) && !single.isPumpedUp()) {
                trackTube(single, sample);
            } else {
                trackSolo(primed && isLearnable(single) ? single : null, sample);
            }
        }
        if (!detectEmpty) {
            return Map.of();
        }
        window.add(sample);
        window.subList(0, window.size() - recent(window).size()).clear();
        boolean valveOpen = mlPerMsByRunningPump.keySet().stream().anyMatch(Valve.class::isInstance);
        valveOpenSince = !valveOpen ? null : valveOpenSince == null ? now : valveOpenSince;
        boolean stalled = valveOpen ? doesNotRise(now)
                : !mlPerMsByRunningPump.isEmpty() && window.get(0).expectedMl() >= ignoreUntilMl && isTooSlow(window);
        if (!stalled) {
            tooSlowSince = null;
            return Map.of();
        }
        if (tooSlowSince == null) {
            tooSlowSince = now;
            dryFrom = window.get(0);
        }
        if (now - tooSlowSince < EMPTY_PERSIST_MS) {
            return Map.of();
        }
        double dryMl = Math.max(0, expectedMl - dryFrom.expectedMl() - (grams - dryFrom.grams()));
        double mlPerMs = mlPerMsByRunningPump.values().stream().mapToDouble(x -> x).sum();
        Map<Pump, Double> extraMlByPump = new HashMap<>();
        mlPerMsByRunningPump.forEach((pump, flow) -> extraMlByPump.put(pump,
                pump instanceof Valve ? 0 : pump.getTubeCapacityInMl() + dryMl * flow / mlPerMs));
        return extraMlByPump;
    }

    /** The production continues after the containers of the given pumps have been refilled. */
    public void onResume(Set<Pump> refilledPumps) {
        ignoreUntilMl = expectedMl + refilledPumps.stream().mapToDouble(Pump::getTubeCapacityInMl).sum();
        window.clear();
        soloSamples.clear();
        soloPump = null;
        tooSlowSince = null;
        valveOpenSince = null;
        lastTime = null;
    }

    /** Whether the liquid has arrived in the glass from a pump that filled its empty tube alone. */
    public boolean isTubeFilled() {
        return tubeFilled;
    }

    public void finish() {
        trackSolo(null, null);
    }

    /** The newest samples that span WINDOW_MS and MIN_EXPECTED_ML, but at most MAX_WINDOW_MS. */
    private static List<Sample> recent(List<Sample> samples) {
        Sample last = samples.get(samples.size() - 1);
        int from = samples.size() - 1;
        while (from > 0 && last.time() - samples.get(from - 1).time() <= MAX_WINDOW_MS
                && (last.time() - samples.get(from).time() < WINDOW_MS || last.expectedMl() - samples.get(from).expectedMl() < MIN_EXPECTED_ML)) {
            from--;
        }
        return samples.subList(from, samples.size());
    }

    private static boolean isTooSlow(List<Sample> samples) {
        Sample first = samples.get(0);
        Sample last = samples.get(samples.size() - 1);
        long span = last.time() - first.time();
        double expected = last.expectedMl() - first.expectedMl();
        if (expected < MIN_EXPECTED_ML || span < WINDOW_MS) {
            return false;
        }
        Double flow = robustFlow(samples);
        return flow != null && flow * span < EMPTY_FLOW_SHARE * expected;
    }

    /** Whether the glass hasn't risen by OUTLIER_GRAMS during the last WINDOW_MS that the valve has been open. */
    private boolean doesNotRise(long now) {
        if (now - valveOpenSince < WINDOW_MS) {
            return false;
        }
        Double flow = robustFlow(window.stream().filter(x -> x.time() >= now - WINDOW_MS).toList());
        return flow != null && flow * WINDOW_MS < OUTLIER_GRAMS;
    }

    /**
     * DC and stepper pumps, unless their ingredient has a pump time multiplier: a syrup's grams aren't its ml, and its
     * flow says nothing about the pump's calibration with water.
     */
    public static boolean isLearnable(Pump pump) {
        return (pump instanceof DcPump || pump instanceof StepperPump) && pump.getCurrentIngredient().getPumpTimeMultiplier() == 1;
    }

    private void trackTube(Pump pump, Sample sample) {
        if (tubeStart == null) {
            tubeStart = sample;
        }
        if (tubeFilled) {
            return;
        }
        if (sample.grams() - tubeStart.grams() < ARRIVAL_GRAMS) {
            arrival.clear();
            return;
        }
        arrival.add(sample);
        Sample first = arrival.get(0);
        Double flow = robustFlow(arrival);
        if (sample.time() - first.time() < ARRIVAL_MS || flow == null || flow <= 0) {
            return;
        }
        tubeFilled = true;
        // the tube held what had been pumped when the liquid arrived, except for what is in the glass already
        double capacity = first.expectedMl() - (first.grams() - tubeStart.grams());
        double tube = pump.getTubeCapacityInMl();
        if (capacity <= tube * MAX_LEARN_DEVIATION && capacity >= tube / MAX_LEARN_DEVIATION) {
            pump.setTubeCapacityInMl(Math.round(10 * (tube + LEARN_RATE * (capacity - tube))) / 10d);
        }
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
            // a container running dry at the end is no slow pump: the fit ignores a short dry tail and rejects a long one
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
    static Double robustFlow(List<Sample> samples) {
        int every = (samples.size() + MAX_FIT_SAMPLES - 1) / MAX_FIT_SAMPLES;
        List<Sample> list = IntStream.range(0, samples.size()).filter(i -> i % every == 0).mapToObj(samples::get).toList();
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
