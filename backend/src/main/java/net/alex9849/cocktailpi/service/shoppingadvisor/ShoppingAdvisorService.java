package net.alex9849.cocktailpi.service.shoppingadvisor;

import net.alex9849.cocktailpi.payload.dto.shoppingadvisor.ShoppingAdvisorDto.Request;
import net.alex9849.cocktailpi.payload.dto.shoppingadvisor.ShoppingAdvisorDto.Response;
import net.alex9849.cocktailpi.payload.dto.shoppingadvisor.ShoppingAdvisorDto.Response.*;
import net.alex9849.cocktailpi.repository.ShoppingAdvisorRepository;
import net.alex9849.cocktailpi.service.EventModeService;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData.Ingredient;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData.Recipe;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData.Status;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData.Type;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.stream.Collectors;

/**
 * Read-only planning: which ingredients to buy, which to connect to the free pumps (both in addition to what is
 * there) and what selected recipes need. Ingredients on a pump count as owned, whether they are in the bar or not.
 */
@Service
@Transactional(readOnly = true)
public class ShoppingAdvisorService {

    @Autowired
    private ShoppingAdvisorRepository repository;

    @Autowired
    private EventModeService eventModeService;

    public List<Recipe> getRecipes() {
        return load().recipes();
    }

    public Analysis analyse(Request.Analysis request) {
        return analyse(load(), request);
    }

    public Response.Shopping shopping(Request.Shopping request) {
        return shopping(load(), request);
    }

    public Response.PumpPlan planPumps(Request.PumpPlan request) {
        return planPumps(load(), request);
    }

    /** The event mode's menu is fixed: there is nothing to plan for restricted users. */
    private ShoppingAdvisorData load() {
        if (eventModeService.isRestricted()) {
            throw new AccessDeniedException("Not available in the event mode");
        }
        return repository.load();
    }

    Analysis analyse(ShoppingAdvisorData data, Request.Analysis request) {
        Set<Long> ids = new HashSet<>(request.getRecipeIds());
        List<Recipe> recipes = data.recipes().stream().filter(r -> ids.contains(r.id())).toList();
        Map<Long, List<Long>> usage = new TreeMap<>();
        List<RecipeStatus> statuses = new ArrayList<>();
        for (Recipe recipe : recipes) {
            recipe.ingredientIds().forEach(id -> usage.computeIfAbsent(id, k -> new ArrayList<>()).add(recipe.id()));
            List<Status> status = recipe.ingredientIds().stream().map(data::status).toList();
            List<Long> missing = recipe.ingredientIds().stream().filter(id -> data.status(id) == Status.MISSING).toList();
            statuses.add(new RecipeStatus(recipe.id(), recipe.name(), status.stream().allMatch(s -> s == Status.ON_PUMP)
                    ? Status.ON_PUMP : missing.isEmpty() ? Status.IN_BAR : Status.MISSING, missing));
        }
        List<IngredientUsage> ingredients = usage.entrySet().stream().map(e -> {
            Ingredient ingredient = data.ingredients().get(e.getKey());
            List<IngredientRef> options = ingredient.type() != Type.GROUP ? List.of()
                    : sortedRefs(data, data.leaves(ingredient.id()));
            return new IngredientUsage(ingredient.id(), ingredient.name(), ingredient.type(), data.status(ingredient.id()),
                    data.leaves(ingredient.id()).stream().anyMatch(data::pumpable), e.getValue(), options);
        }).sorted(Comparator.comparing((IngredientUsage u) -> -u.getRecipeIds().size()).thenComparing(u -> u.getName().toLowerCase()))
                .toList();

        // fully automatic: every ingredient from a pump, the ones that are connected already preferred
        Model model = new Model(recipes, id -> data.leaves(id).stream().filter(data::pumpable).toList());
        PumpSelectionOptimizer.Solution solution = model.solve(List.of(), data.onPumps(), model.ids.size());
        return new Analysis(recipes.size(), ingredients, statuses, model.recipes.size(),
                sortedRefs(data, model.idsOf(solution.selected())));
    }

    /** Which ingredients to buy so that, together with everything in the bar or on a pump, the most recipes can be made. */
    Response.Shopping shopping(ShoppingAdvisorData data, Request.Shopping request) {
        Set<Long> owned = data.owned();
        Set<Long> excluded = request.getExcludedIds().stream().flatMap(id -> data.leaves(id).stream())
                .collect(Collectors.toSet());
        Model model = new Model(scope(data, request.getCollectionId(), request.getCategoryId()), id ->
                data.leaves(id).stream().anyMatch(owned::contains) ? null
                        : data.leaves(id).stream().filter(leaf -> !excluded.contains(leaf)).toList());
        PumpSelectionOptimizer.Solution solution = model.solve(List.of(), Set.of(), request.getCount());

        List<ShoppingStep> steps = new ArrayList<>();
        Set<Long> bought = new HashSet<>();
        List<Long> remaining = new ArrayList<>(model.idsOf(solution.selected()));
        remaining.sort(Comparator.comparing(id -> data.ingredients().get(id).name().toLowerCase()));
        while (!remaining.isEmpty()) {
            List<Long> step = nextPurchase(model, bought, remaining);
            List<RecipeRef> unlocked = model.refs(r -> !model.complete(r, bought) && model.complete(r, union(bought, step)));
            bought.addAll(step);
            remaining.removeAll(step);
            steps.add(new ShoppingStep(step.stream().map(id -> new ShoppingItem(id, data.ingredients().get(id).name(),
                    data.pumpable(id), model.group(data, solution, id))).toList(), unlocked));
        }

        Map<Long, List<RecipeRef>> almostThere = new TreeMap<>();
        for (int r = 0; r < model.recipes.size(); r++) {
            if (model.clauses.get(r).length == 1 && !solution.makeable()[r]) {
                almostThere.computeIfAbsent(model.requirements.get(r).get(0), k -> new ArrayList<>()).add(model.ref(r));
            }
        }
        int makeableBefore = model.refs(r -> model.clauses.get(r).length == 0).size();
        return new Response.Shopping(model.recipes.size() + model.unreachable.size(), makeableBefore,
                solution.makeableCount(), solution.optimal(), request.getCount() - solution.selected().length, steps,
                almostThere.entrySet().stream()
                        .map(e -> new AlmostThere(e.getKey(), data.ingredients().get(e.getKey()).name(), e.getValue()))
                        .sorted(Comparator.comparing((AlmostThere a) -> -a.getRecipes().size())
                                .thenComparing(a -> a.getName().toLowerCase()))
                        .toList());
    }

    /**
     * The next purchase: the single ingredient or the cheapest completion of a recipe with the most recipes per
     * ingredient. If nothing helps alone, the rest is bought together.
     */
    private static List<Long> nextPurchase(Model model, Set<Long> bought, List<Long> remaining) {
        List<List<Long>> options = new ArrayList<>(remaining.stream().map(List::of).toList());
        for (int r = 0; r < model.recipes.size(); r++) {
            if (!model.complete(r, bought) && model.complete(r, union(bought, remaining))) {
                Set<Long> completion = new LinkedHashSet<>();
                for (int[] clause : model.clauses.get(r)) {
                    Set<Long> clauseIds = model.idsOf(clause).stream().collect(Collectors.toSet());
                    if (Collections.disjoint(clauseIds, bought) && Collections.disjoint(clauseIds, completion)) {
                        remaining.stream().filter(clauseIds::contains).findFirst().ifPresent(completion::add);
                    }
                }
                options.add(new ArrayList<>(completion));
            }
        }
        int before = model.refs(r -> model.complete(r, bought)).size();
        List<Long> best = List.copyOf(remaining);
        int bestGain = 0;
        for (List<Long> option : options) {
            int gain = model.refs(r -> model.complete(r, union(bought, option))).size() - before;
            if ((long) gain * best.size() > (long) bestGain * option.size()) {
                best = option;
                bestGain = gain;
            }
        }
        return best;
    }

    /**
     * Which ingredients to connect to the free pumps; the connected ones stay. A recipe counts if every ingredient
     * comes from a pump, only ingredients from the bar that can't be pumped are added by hand.
     */
    Response.PumpPlan planPumps(ShoppingAdvisorData data, Request.PumpPlan request) {
        Set<Long> owned = data.owned();
        List<Recipe> recipes = scope(data, request.getCollectionId(), request.getCategoryId());
        Model model = new Model(recipes, id -> data.byHand(id) ? null : data.leaves(id).stream()
                .filter(leaf -> data.pumpable(leaf) && (!request.isOnlyOwned() || owned.contains(leaf))).toList());
        List<Long> connected = data.onPumps().stream().filter(model.index::containsKey).toList();
        // on ties prefer ingredients from the bar over ones that have to be bought
        PumpSelectionOptimizer.Solution solution = model.solve(connected, owned, connected.size() + request.getFreePumps());
        Set<Long> impossibleNow = recipes.stream()
                .filter(recipe -> recipe.ingredientIds().stream().anyMatch(id -> data.leaves(id).stream().noneMatch(owned::contains)))
                .map(Recipe::id).collect(Collectors.toSet());
        Set<Long> connectedSet = new HashSet<>(connected);

        List<PumpIngredient> suggestion = new ArrayList<>();
        for (long id : model.idsOf(solution.selected())) {
            if (connectedSet.contains(id)) {
                continue;
            }
            Ingredient ingredient = data.ingredients().get(id);
            List<RecipeRef> unlocked = model.refs(r -> solution.makeable()[r] && !model.complete(r, connectedSet)
                    && Arrays.stream(model.clauses.get(r)).anyMatch(clause -> model.idsOf(clause).contains(id)));
            suggestion.add(new PumpIngredient(id, ingredient.name(), owned.contains(id) ? Source.IN_BAR : Source.BUY,
                    unlocked.size(), (int) unlocked.stream().filter(ref -> impossibleNow.contains(ref.getId())).count(),
                    unlocked, model.group(data, solution, id), ingredient.bottleSize()));
        }
        suggestion.sort(Comparator.comparing((PumpIngredient p) -> -p.getAutomatic()).thenComparing(p -> p.getName().toLowerCase()));

        List<PlannedRecipe> planned = new ArrayList<>();
        int makeableBefore = 0;
        for (Recipe recipe : recipes) {
            int r = model.recipes.indexOf(recipe);
            Outcome outcome = r == -1 ? Outcome.UNREACHABLE
                    : model.complete(r, connectedSet) ? Outcome.ALREADY
                    : !solution.makeable()[r] ? Outcome.MORE_PUMPS
                    : impossibleNow.contains(recipe.id()) ? Outcome.NEW_POSSIBLE : Outcome.NEW;
            makeableBefore += outcome == Outcome.ALREADY ? 1 : 0;
            planned.add(new PlannedRecipe(recipe.id(), recipe.name(), outcome));
        }
        return new Response.PumpPlan(recipes.size(), makeableBefore, solution.makeableCount(), solution.optimal(),
                request.getFreePumps() - suggestion.size(), suggestion, planned);
    }

    private static List<Recipe> scope(ShoppingAdvisorData data, Long collectionId, Long categoryId) {
        return data.recipes().stream()
                .filter(r -> (collectionId == null || r.collectionIds().contains(collectionId))
                        && (categoryId == null || r.categoryIds().contains(categoryId)))
                .toList();
    }

    private static List<IngredientRef> sortedRefs(ShoppingAdvisorData data, Collection<Long> ids) {
        return ids.stream()
                .map(id -> new IngredientRef(id, data.ingredients().get(id).name(), data.status(id)))
                .sorted(Comparator.comparing(IngredientRef::getStatus).thenComparing(i -> i.getName().toLowerCase()))
                .toList();
    }

    private static Set<Long> union(Collection<Long> a, Collection<Long> b) {
        Set<Long> union = new HashSet<>(a);
        union.addAll(b);
        return union;
    }

    /**
     * The optimizer's view of the recipes that can be completed: per recipe the requirements that are still open, per
     * requirement the ingredients (candidates) that satisfy it.
     */
    private static final class Model {
        final List<Recipe> recipes = new ArrayList<>();
        final List<int[][]> clauses = new ArrayList<>();
        final List<List<Long>> requirements = new ArrayList<>();
        final Set<Long> unreachable = new HashSet<>();
        final List<Long> ids = new ArrayList<>();
        final Map<Long, Integer> index = new HashMap<>();

        /** @param options per required ingredient: null if it's available anyway, else its candidates */
        Model(List<Recipe> scope, Function<Long, List<Long>> options) {
            for (Recipe recipe : scope) {
                List<int[]> recipeClauses = new ArrayList<>();
                List<Long> open = new ArrayList<>();
                for (long id : recipe.ingredientIds()) {
                    List<Long> candidates = options.apply(id);
                    if (candidates != null && candidates.isEmpty()) {
                        unreachable.add(recipe.id());
                    } else if (candidates != null) {
                        recipeClauses.add(candidates.stream().mapToInt(this::indexOf).toArray());
                        open.add(id);
                    }
                }
                if (!unreachable.contains(recipe.id())) {
                    recipes.add(recipe);
                    clauses.add(recipeClauses.toArray(int[][]::new));
                    requirements.add(open);
                }
            }
        }

        int indexOf(long id) {
            return index.computeIfAbsent(id, k -> {
                ids.add(k);
                return ids.size() - 1;
            });
        }

        List<Long> idsOf(int[] candidates) {
            return Arrays.stream(candidates).mapToObj(ids::get).toList();
        }

        PumpSelectionOptimizer.Solution solve(List<Long> fixed, Set<Long> preferred, int slots) {
            boolean[] preferredFlags = new boolean[ids.size()];
            for (int i = 0; i < ids.size(); i++) {
                preferredFlags[i] = preferred.contains(ids.get(i));
            }
            return new PumpSelectionOptimizer(ids.size(), clauses, fixed.stream().map(index::get).toList(),
                    preferredFlags).solve(slots);
        }

        boolean complete(int recipe, Set<Long> available) {
            return Arrays.stream(clauses.get(recipe)).allMatch(clause -> idsOf(clause).stream().anyMatch(available::contains));
        }

        RecipeRef ref(int recipe) {
            return new RecipeRef(recipes.get(recipe).id(), recipes.get(recipe).name());
        }

        List<RecipeRef> refs(IntPredicate filter) {
            List<RecipeRef> refs = new ArrayList<>();
            for (int r = 0; r < recipes.size(); r++) {
                if (filter.test(r)) {
                    refs.add(ref(r));
                }
            }
            return refs;
        }

        /**
         * How to name a selected ingredient: if the complete recipes only need it as (part of) groups, the most
         * specific of these groups. They are all on the ingredient's parent chain, so the one with the fewest
         * products is the most specific.
         */
        GroupRef group(ShoppingAdvisorData data, PumpSelectionOptimizer.Solution solution, long id) {
            Set<Long> needed = new HashSet<>();
            for (int r = 0; r < recipes.size(); r++) {
                for (int i = 0; solution.makeable()[r] && i < clauses.get(r).length; i++) {
                    if (idsOf(clauses.get(r)[i]).contains(id)) {
                        needed.add(requirements.get(r).get(i));
                    }
                }
            }
            if (needed.contains(id)) {
                return null;
            }
            return needed.stream().map(data.ingredients()::get).filter(i -> i.type() == Type.GROUP)
                    .min(Comparator.comparing((Ingredient i) -> data.leaves(i.id()).size()).thenComparing(Ingredient::id))
                    .map(i -> new GroupRef(i.id(), i.name())).orElse(null);
        }
    }
}
