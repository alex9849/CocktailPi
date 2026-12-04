package net.alex9849.cocktailpi.payload.dto.cocktail;

import lombok.*;
import net.alex9849.cocktailpi.model.cocktail.CocktailProgress;
import net.alex9849.cocktailpi.model.cocktail.CocktailProgressStep;
import net.alex9849.cocktailpi.payload.dto.recipe.RecipeDto;
import net.alex9849.cocktailpi.payload.dto.recipe.productionstep.ProductionStepIngredientDto;

import java.util.List;
import java.util.stream.Collectors;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CocktailProgressDto {
    public interface Recipe { RecipeDto.Response.SearchResult getRecipe(); }
    public interface Progress { int getProgress(); }
    public interface State { CocktailProgress.State getState(); }
    public interface CurrentIngredientsToAddManually { List<ProductionStepIngredientDto.Response.Detailed> getCurrentIngredientsToAddManually(); }
    public interface WrittenInstruction { String getWrittenInstruction(); }
    public interface LoadCellValue { long getLoadCellValue(); }
    public interface ShowLoadCellValue { boolean isShowLoadCellValue(); }
    public interface Steps { List<Response.Step> getSteps(); }
    public interface EmptyContainerIngredients { List<String> getEmptyContainerIngredients(); }


    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Response {

        @Getter @Setter @EqualsAndHashCode
        public static class Detailed implements Recipe, Progress, State, CurrentIngredientsToAddManually, WrittenInstruction,
                LoadCellValue, ShowLoadCellValue, Steps, EmptyContainerIngredients {
            RecipeDto.Response.SearchResult recipe;
            int progress;
            long userId;
            CocktailProgress.State state;
            List<ProductionStepIngredientDto.Response.Detailed> currentIngredientsToAddManually;
            String writtenInstruction;
            long loadCellValue;
            boolean showLoadCellValue;
            List<Step> steps;
            List<String> emptyContainerIngredients;

            public Detailed(CocktailProgress cocktailprogress) {
                this.emptyContainerIngredients = cocktailprogress.getEmptyContainerIngredients();
                this.progress = cocktailprogress.getProgress();
                this.state = cocktailprogress.getState();
                this.loadCellValue = cocktailprogress.getLoadCellValue();
                this.showLoadCellValue = cocktailprogress.isShowLoadCellValue();
                if(cocktailprogress.getCurrentIngredientsToAddManually() != null) {
                    this.currentIngredientsToAddManually = cocktailprogress.getCurrentIngredientsToAddManually()
                            .stream()
                            .map(ProductionStepIngredientDto.Response.Detailed::new)
                            .collect(Collectors.toList());
                }
                if(cocktailprogress.getWrittenInstruction() != null) {
                    this.writtenInstruction = cocktailprogress.getWrittenInstruction();
                }
                if(cocktailprogress.getRecipe() != null) {
                    this.recipe = RecipeDto.Response.SearchResult.toDto(cocktailprogress.getRecipe());
                }
                if(cocktailprogress.getUser() != null) {
                    this.userId = cocktailprogress.getUser().getId();
                }
                if(cocktailprogress.getSteps() != null) {
                    this.steps = cocktailprogress.getSteps().stream().map(Step::new).toList();
                }
            }
        }

        /** A production step of the cocktail that is being produced, with its state (done, current, upcoming). */
        @Getter @Setter @EqualsAndHashCode
        public static class Step {
            CocktailProgressStep.Type type;
            CocktailProgressStep.State state;
            List<ProductionStepIngredientDto.Response.Detailed> automaticIngredients;
            List<ProductionStepIngredientDto.Response.Detailed> manualIngredients;
            String message;

            public Step(CocktailProgressStep step) {
                this.type = step.getType();
                this.state = step.getState();
                this.message = step.getMessage();
                if(step.getAutomaticIngredients() != null) {
                    this.automaticIngredients = step.getAutomaticIngredients().stream()
                            .map(ProductionStepIngredientDto.Response.Detailed::new).toList();
                }
                if(step.getManualIngredients() != null) {
                    this.manualIngredients = step.getManualIngredients().stream()
                            .map(ProductionStepIngredientDto.Response.Detailed::new).toList();
                }
            }
        }
    }
}
