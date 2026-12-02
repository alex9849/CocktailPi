package net.alex9849.cocktailpi.payload.dto.shoppingadvisor;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import net.alex9849.cocktailpi.service.shoppingadvisor.ShoppingAdvisorData;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ShoppingAdvisorDto {
    private interface Id { long getId(); }
    private interface Name { String getName(); }
    private interface Status { ShoppingAdvisorData.Status getStatus(); }
    private interface Type { ShoppingAdvisorData.Type getType(); }
    private interface Pumpable { boolean isPumpable(); }
    private interface RecipeIds { @NotNull List<@NotNull Long> getRecipeIds(); }
    private interface Count { @Min(1) @Max(50) int getCount(); }
    private interface CollectionId { Long getCollectionId(); }
    private interface CategoryId { Long getCategoryId(); }
    private interface ExcludedIds { @NotNull List<@NotNull Long> getExcludedIds(); }
    private interface FreePumps { @Min(0) @Max(1000) int getFreePumps(); }
    private interface OnlyOwned { boolean isOnlyOwned(); }
    private interface Options { List<Response.IngredientRef> getOptions(); }
    private interface MissingIngredientIds { List<Long> getMissingIngredientIds(); }
    private interface RecipeCount { int getRecipeCount(); }
    private interface Ingredients { List<Response.IngredientUsage> getIngredients(); }
    private interface RecipeStatuses { List<Response.RecipeStatus> getRecipes(); }
    private interface AutomatableCount { int getAutomatableCount(); }
    private interface PumpsNeeded { List<Response.IngredientRef> getPumpsNeeded(); }
    private interface Group { Response.GroupRef getGroup(); }
    private interface Items { List<Response.ShoppingItem> getItems(); }
    private interface RecipeRefs { List<Response.RecipeRef> getRecipes(); }
    private interface MakeableBefore { int getMakeableBefore(); }
    private interface MakeableAfter { int getMakeableAfter(); }
    private interface Optimal { boolean isOptimal(); }
    private interface UnusedCount { int getUnusedCount(); }
    private interface Steps { List<Response.ShoppingStep> getSteps(); }
    private interface AlmostThere { List<Response.AlmostThere> getAlmostThere(); }
    private interface Source { Response.Source getSource(); }
    private interface Automatic { int getAutomatic(); }
    private interface NewlyPossible { int getNewlyPossible(); }
    private interface BottleSize { Integer getBottleSize(); }
    private interface Outcome { Response.Outcome getOutcome(); }
    private interface FreePumpsLeft { int getFreePumpsLeft(); }
    private interface Suggestion { List<Response.PumpIngredient> getSuggestion(); }
    private interface PlannedRecipes { List<Response.PlannedRecipe> getRecipes(); }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Request {
        @Getter @Setter @EqualsAndHashCode
        public static class Analysis implements RecipeIds {
            List<Long> recipeIds;

            public Analysis() {}

            public Analysis(List<Long> recipeIds) {
                this.recipeIds = recipeIds;
            }
        }

        // collectionId and categoryId both null: all recipes
        @Getter @Setter @EqualsAndHashCode
        public static class Shopping implements Count, CollectionId, CategoryId, ExcludedIds {
            int count;
            Long collectionId;
            Long categoryId;
            List<Long> excludedIds;

            public Shopping() {}

            public Shopping(int count, Long collectionId, Long categoryId, List<Long> excludedIds) {
                this.count = count;
                this.collectionId = collectionId;
                this.categoryId = categoryId;
                this.excludedIds = excludedIds;
            }
        }

        @Getter @Setter @EqualsAndHashCode
        public static class PumpPlan implements FreePumps, OnlyOwned, CollectionId, CategoryId {
            int freePumps;
            boolean onlyOwned;
            Long collectionId;
            Long categoryId;

            public PumpPlan() {}

            public PumpPlan(int freePumps, boolean onlyOwned, Long collectionId, Long categoryId) {
                this.freePumps = freePumps;
                this.onlyOwned = onlyOwned;
                this.collectionId = collectionId;
                this.categoryId = categoryId;
            }
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Response {
        @Getter @Setter @EqualsAndHashCode
        public static class RecipeRef implements Id, Name {
            long id;
            String name;

            public RecipeRef(long id, String name) {
                this.id = id;
                this.name = name;
            }
        }

        @Getter @Setter @EqualsAndHashCode
        public static class IngredientRef implements Id, Name, ShoppingAdvisorDto.Status {
            long id;
            String name;
            ShoppingAdvisorData.Status status;

            public IngredientRef(long id, String name, ShoppingAdvisorData.Status status) {
                this.id = id;
                this.name = name;
                this.status = status;
            }
        }

        @Getter @Setter @EqualsAndHashCode
        public static class GroupRef implements Id, Name {
            long id;
            String name;

            public GroupRef(long id, String name) {
                this.id = id;
                this.name = name;
            }
        }

        @Getter @Setter @EqualsAndHashCode
        public static class IngredientUsage implements Id, Name, Type, ShoppingAdvisorDto.Status, Pumpable, RecipeIds,
                Options {
            long id;
            String name;
            ShoppingAdvisorData.Type type;
            ShoppingAdvisorData.Status status;
            boolean pumpable;
            List<Long> recipeIds;
            List<IngredientRef> options;

            public IngredientUsage(long id, String name, ShoppingAdvisorData.Type type, ShoppingAdvisorData.Status status,
                                   boolean pumpable, List<Long> recipeIds, List<IngredientRef> options) {
                this.id = id;
                this.name = name;
                this.type = type;
                this.status = status;
                this.pumpable = pumpable;
                this.recipeIds = recipeIds;
                this.options = options;
            }
        }

        @Getter @Setter @EqualsAndHashCode
        public static class RecipeStatus implements Id, Name, ShoppingAdvisorDto.Status, MissingIngredientIds {
            long id;
            String name;
            ShoppingAdvisorData.Status status;
            List<Long> missingIngredientIds;

            public RecipeStatus(long id, String name, ShoppingAdvisorData.Status status, List<Long> missingIngredientIds) {
                this.id = id;
                this.name = name;
                this.status = status;
                this.missingIngredientIds = missingIngredientIds;
            }
        }

        @Getter @Setter @EqualsAndHashCode
        public static class Analysis implements RecipeCount, Ingredients, RecipeStatuses, AutomatableCount, PumpsNeeded {
            int recipeCount;
            List<IngredientUsage> ingredients;
            List<RecipeStatus> recipes;
            int automatableCount;
            List<IngredientRef> pumpsNeeded;

            public Analysis(int recipeCount, List<IngredientUsage> ingredients, List<RecipeStatus> recipes,
                            int automatableCount, List<IngredientRef> pumpsNeeded) {
                this.recipeCount = recipeCount;
                this.ingredients = ingredients;
                this.recipes = recipes;
                this.automatableCount = automatableCount;
                this.pumpsNeeded = pumpsNeeded;
            }
        }

        @Getter @Setter @EqualsAndHashCode
        public static class ShoppingItem implements Id, Name, Pumpable, Group {
            long id;
            String name;
            boolean pumpable;
            GroupRef group;

            public ShoppingItem(long id, String name, boolean pumpable, GroupRef group) {
                this.id = id;
                this.name = name;
                this.pumpable = pumpable;
                this.group = group;
            }
        }

        // the recipes become makeable once this and all previous purchases are bought
        @Getter @Setter @EqualsAndHashCode
        public static class ShoppingStep implements Items, RecipeRefs {
            List<ShoppingItem> items;
            List<RecipeRef> recipes;

            public ShoppingStep(List<ShoppingItem> items, List<RecipeRef> recipes) {
                this.items = items;
                this.recipes = recipes;
            }
        }

        @Getter @Setter @EqualsAndHashCode
        public static class AlmostThere implements Id, Name, RecipeRefs {
            long id;
            String name;
            List<RecipeRef> recipes;

            public AlmostThere(long id, String name, List<RecipeRef> recipes) {
                this.id = id;
                this.name = name;
                this.recipes = recipes;
            }
        }

        @Getter @Setter @EqualsAndHashCode
        public static class Shopping implements RecipeCount, MakeableBefore, MakeableAfter, Optimal, UnusedCount, Steps,
                ShoppingAdvisorDto.AlmostThere {
            int recipeCount;
            int makeableBefore;
            int makeableAfter;
            boolean optimal;
            int unusedCount;
            List<ShoppingStep> steps;
            List<AlmostThere> almostThere;

            public Shopping(int recipeCount, int makeableBefore, int makeableAfter, boolean optimal, int unusedCount,
                            List<ShoppingStep> steps, List<AlmostThere> almostThere) {
                this.recipeCount = recipeCount;
                this.makeableBefore = makeableBefore;
                this.makeableAfter = makeableAfter;
                this.optimal = optimal;
                this.unusedCount = unusedCount;
                this.steps = steps;
                this.almostThere = almostThere;
            }
        }

        public enum Source { IN_BAR, BUY }

        @Getter @Setter @EqualsAndHashCode
        public static class PumpIngredient implements Id, Name, ShoppingAdvisorDto.Source, Automatic, NewlyPossible,
                RecipeRefs, Group, BottleSize {
            long id;
            String name;
            Source source;
            int automatic;
            int newlyPossible;
            List<RecipeRef> recipes;
            GroupRef group;
            Integer bottleSize;

            public PumpIngredient(long id, String name, Source source, int automatic, int newlyPossible,
                                  List<RecipeRef> recipes, GroupRef group, Integer bottleSize) {
                this.id = id;
                this.name = name;
                this.source = source;
                this.automatic = automatic;
                this.newlyPossible = newlyPossible;
                this.recipes = recipes;
                this.group = group;
                this.bottleSize = bottleSize;
            }
        }

        public enum Outcome { NEW, NEW_POSSIBLE, ALREADY, MORE_PUMPS, UNREACHABLE }

        @Getter @Setter @EqualsAndHashCode
        public static class PlannedRecipe implements Id, Name, ShoppingAdvisorDto.Outcome {
            long id;
            String name;
            Outcome outcome;

            public PlannedRecipe(long id, String name, Outcome outcome) {
                this.id = id;
                this.name = name;
                this.outcome = outcome;
            }
        }

        @Getter @Setter @EqualsAndHashCode
        public static class PumpPlan implements RecipeCount, MakeableBefore, MakeableAfter, Optimal, FreePumpsLeft,
                Suggestion, PlannedRecipes {
            int recipeCount;
            int makeableBefore;
            int makeableAfter;
            boolean optimal;
            int freePumpsLeft;
            List<PumpIngredient> suggestion;
            List<PlannedRecipe> recipes;

            public PumpPlan(int recipeCount, int makeableBefore, int makeableAfter, boolean optimal, int freePumpsLeft,
                            List<PumpIngredient> suggestion, List<PlannedRecipe> recipes) {
                this.recipeCount = recipeCount;
                this.makeableBefore = makeableBefore;
                this.makeableAfter = makeableAfter;
                this.optimal = optimal;
                this.freePumpsLeft = freePumpsLeft;
                this.suggestion = suggestion;
                this.recipes = recipes;
            }
        }
    }
}
