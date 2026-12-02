package net.alex9849.cocktailpi.service.shoppingadvisor;

import java.util.*;
import java.util.stream.IntStream;

/**
 * Chooses up to {@code slots} candidates (ingredients to buy or to put on pumps) so that as many recipes as possible
 * are complete. A recipe is a list of clauses, a clause lists the candidates that satisfy it (a plain ingredient has
 * one, a group all of its products). This generalises maximum coverage (NP-hard): small instances are enumerated,
 * larger ones are solved greedily (the cheapest completion of a recipe per step, so ingredients that only help
 * together are added together), improved by swaps and by inserting completions of missing recipes, and perturbed
 * a few times (deterministically) to escape local optima.
 * <p>
 * Among equally good selections, more {@code preferred} candidates and then more covered clauses win. Candidates that
 * don't complete a recipe are dropped again (pumps stay free), unless they are fixed.
 */
class PumpSelectionOptimizer {
    static final long EXACT_LIMIT = 250_000;
    private static final int PERTURBATIONS = 20;

    /**
     * @param makeable per recipe: complete with the selection?
     * @param optimal  the number of complete recipes is proven to be the maximum
     */
    record Solution(int[] selected, boolean[] makeable, int makeableCount, boolean optimal) {
    }

    private final List<int[][]> recipes;
    private final boolean[] fixed;
    private final boolean[] preferred;
    private final int[][] clausesOf;
    private final int[] clauseRecipe;
    private final int[] firstClause;
    private final int[] popularity;

    private final boolean[] selected;
    private final int[] clauseCover;
    private final int[] openClauses;
    private int size;
    private int makeable;
    private int covered;
    private int preferredCount;

    /**
     * @param candidates number of candidates, identified by 0..candidates-1
     * @param recipes    per recipe its clauses; every clause has at least one candidate
     * @param fixed      candidates that are always selected (they take slots)
     * @param preferred  candidates to prefer if that doesn't cost a recipe
     */
    PumpSelectionOptimizer(int candidates, List<int[][]> recipes, Collection<Integer> fixed, boolean[] preferred) {
        this.recipes = recipes;
        this.fixed = new boolean[candidates];
        this.preferred = preferred;
        List<List<Integer>> clausesOf = new ArrayList<>();
        for (int c = 0; c < candidates; c++) {
            clausesOf.add(new ArrayList<>());
        }
        List<Integer> clauseRecipe = new ArrayList<>();
        popularity = new int[candidates];
        openClauses = new int[recipes.size()];
        firstClause = new int[recipes.size()];
        for (int r = 0; r < recipes.size(); r++) {
            firstClause[r] = clauseRecipe.size();
            Set<Integer> inRecipe = new HashSet<>();
            for (int[] clause : recipes.get(r)) {
                for (int c : clause) {
                    clausesOf.get(c).add(clauseRecipe.size());
                    inRecipe.add(c);
                }
                clauseRecipe.add(r);
            }
            inRecipe.forEach(c -> popularity[c]++);
            openClauses[r] = recipes.get(r).length;
            if (openClauses[r] == 0) {
                makeable++;
            }
        }
        this.clausesOf = clausesOf.stream().map(l -> l.stream().mapToInt(Integer::intValue).toArray()).toArray(int[][]::new);
        this.clauseRecipe = clauseRecipe.stream().mapToInt(Integer::intValue).toArray();
        clauseCover = new int[this.clauseRecipe.length];
        selected = new boolean[candidates];
        for (int c : fixed) {
            this.fixed[c] = true;
            add(c);
        }
    }

    Solution solve(int slots) {
        int[] useful = range().filter(c -> !fixed[c] && clausesOf[c].length > 0).toArray();
        boolean optimal = true;
        if (useful.length <= slots - size) {
            Arrays.stream(useful).forEach(this::add);
        } else if (combinations(useful.length, slots - size) <= EXACT_LIMIT) {
            int[] best = enumerate(useful, 0, slots - size, new long[]{Long.MIN_VALUE}, selection());
            restore(best);
        } else {
            greedy(slots, Set.of());
            improve(useful, slots);
            // iterated local search: drop a few candidates, refill without them, improve and keep the best
            int[] best = selection();
            long bestScore = score();
            for (int round = 0; round < PERTURBATIONS; round++) {
                restore(best);
                List<Integer> dropped = new ArrayList<>(Arrays.stream(best).filter(c -> !fixed[c]).boxed().toList());
                Collections.shuffle(dropped, new Random(round));
                dropped = dropped.subList(0, Math.min(dropped.size(), 1 + round % 3));
                dropped.forEach(this::remove);
                greedy(slots, new HashSet<>(dropped));
                improve(useful, slots);
                if (score() > bestScore) {
                    best = selection();
                    bestScore = score();
                }
            }
            restore(best);
            optimal = false;
        }
        prune();
        boolean[] recipeMakeable = new boolean[recipes.size()];
        for (int r = 0; r < recipes.size(); r++) {
            recipeMakeable[r] = openClauses[r] == 0;
        }
        return new Solution(selection(), recipeMakeable, makeable, optimal);
    }

    private void add(int c) {
        selected[c] = true;
        size++;
        preferredCount += preferred[c] ? 1 : 0;
        for (int cl : clausesOf[c]) {
            if (clauseCover[cl]++ == 0) {
                covered++;
                if (--openClauses[clauseRecipe[cl]] == 0) {
                    makeable++;
                }
            }
        }
    }

    private void remove(int c) {
        selected[c] = false;
        size--;
        preferredCount -= preferred[c] ? 1 : 0;
        for (int cl : clausesOf[c]) {
            if (--clauseCover[cl] == 0) {
                covered--;
                if (openClauses[clauseRecipe[cl]]++ == 0) {
                    makeable--;
                }
            }
        }
    }

    private long score() {
        return ((long) makeable << 42) + ((long) preferredCount << 21) + covered;
    }

    private IntStream range() {
        return IntStream.range(0, selected.length);
    }

    private int[] selection() {
        return range().filter(c -> selected[c]).toArray();
    }

    private void restore(int[] selection) {
        range().filter(c -> selected[c]).forEach(this::remove);
        Arrays.stream(selection).forEach(this::add);
    }

    private int[] enumerate(int[] useful, int start, int remaining, long[] bestScore, int[] best) {
        if (remaining == 0) {
            if (score() > bestScore[0]) {
                bestScore[0] = score();
                return selection();
            }
            return best;
        }
        for (int i = start; i <= useful.length - remaining; i++) {
            add(useful[i]);
            best = enumerate(useful, i + 1, remaining - 1, bestScore, best);
            remove(useful[i]);
        }
        return best;
    }

    /** Adds the cheapest completion of a recipe with the most recipes per candidate, while one fits and helps. */
    private void improve(int[] useful, int slots) {
        while (swap(useful) || insertCompletion(slots)) {
            // until no move improves the selection
        }
    }

    private void greedy(int slots, Set<Integer> tabu) {
        while (true) {
            int[] best = null;
            int bestGain = 0;
            long bestScore = 0;
            for (int r = 0; r < recipes.size(); r++) {
                int[] bundle = openClauses[r] == 0 ? null : bundle(r);
                if (bundle == null || bundle.length > slots - size || Arrays.stream(bundle).anyMatch(tabu::contains)) {
                    continue;
                }
                int before = makeable;
                Arrays.stream(bundle).forEach(this::add);
                int gain = makeable - before;
                long score = score();
                Arrays.stream(bundle).forEach(this::remove);
                long compare = best == null ? 1 : (long) gain * best.length - (long) bestGain * bundle.length;
                if (compare > 0 || compare == 0 && score > bestScore) {
                    best = bundle;
                    bestGain = gain;
                    bestScore = score;
                }
            }
            if (best == null) {
                return;
            }
            Arrays.stream(best).forEach(this::add);
        }
    }

    /** Greedy set cover of the open clauses of the recipe: preferred, then popular candidates first. */
    private int[] bundle(int recipe) {
        List<int[]> open = new ArrayList<>();
        int clause = firstClause[recipe];
        for (int[] options : recipes.get(recipe)) {
            if (clauseCover[clause++] == 0) {
                open.add(options);
            }
        }
        Set<Integer> bundle = new TreeSet<>();
        while (!open.isEmpty()) {
            Map<Integer, Integer> frequency = new HashMap<>();
            open.forEach(options -> Arrays.stream(options).forEach(c -> frequency.merge(c, 1, Integer::sum)));
            int best = frequency.keySet().stream().max(Comparator.<Integer>comparingInt(frequency::get)
                    .thenComparing(c -> preferred[c]).thenComparingInt(c -> popularity[c])
                    .thenComparing(Comparator.reverseOrder())).orElseThrow();
            bundle.add(best);
            open.removeIf(options -> Arrays.stream(options).anyMatch(c -> c == best));
        }
        return bundle.stream().mapToInt(Integer::intValue).toArray();
    }

    /**
     * Adds the cheapest completion of a missing recipe and drops the least useful candidates until it fits again.
     * Applies the first such move that improves the score.
     */
    private boolean insertCompletion(int slots) {
        for (int r = 0; r < recipes.size(); r++) {
            int[] bundle = openClauses[r] == 0 ? null : bundle(r);
            if (bundle == null || bundle.length > slots - range().filter(c -> fixed[c]).count()) {
                continue;
            }
            int[] before = selection();
            long scoreBefore = score();
            Arrays.stream(bundle).forEach(this::add);
            while (size > slots) {
                int cheapest = -1;
                long best = Long.MIN_VALUE;
                for (int c : selection()) {
                    if (!fixed[c] && Arrays.stream(bundle).noneMatch(b -> b == c)) {
                        remove(c);
                        if (score() > best) {
                            best = score();
                            cheapest = c;
                        }
                        add(c);
                    }
                }
                remove(cheapest);
            }
            if (score() > scoreBefore) {
                return true;
            }
            restore(before);
        }
        return false;
    }

    /** Applies the best exchange of a selected candidate for an unselected one, if it improves the score. */
    private boolean swap(int[] useful) {
        long bestScore = score();
        int bestOut = -1;
        int bestIn = -1;
        for (int out : selection()) {
            if (fixed[out]) {
                continue;
            }
            remove(out);
            for (int in : useful) {
                if (!selected[in] && in != out) {
                    add(in);
                    if (score() > bestScore) {
                        bestScore = score();
                        bestOut = out;
                        bestIn = in;
                    }
                    remove(in);
                }
            }
            add(out);
        }
        if (bestOut == -1) {
            return false;
        }
        remove(bestOut);
        add(bestIn);
        return true;
    }

    /** Removes candidates that don't complete any recipe, the least useful first. */
    private void prune() {
        while (true) {
            int worst = -1;
            long worstScore = Long.MIN_VALUE;
            for (int c : selection()) {
                if (fixed[c]) {
                    continue;
                }
                int before = makeable;
                remove(c);
                if (makeable == before && score() > worstScore) {
                    worst = c;
                    worstScore = score();
                }
                add(c);
            }
            if (worst == -1) {
                return;
            }
            remove(worst);
        }
    }

    /** n over k, at most {@code EXACT_LIMIT + 1}. */
    static long combinations(int n, int k) {
        long result = 1;
        for (int i = 1; i <= Math.min(k, n - k); i++) {
            result = result * (n - Math.min(k, n - k) + i) / i;
            if (result > EXACT_LIMIT) {
                return EXACT_LIMIT + 1;
            }
        }
        return result;
    }
}
