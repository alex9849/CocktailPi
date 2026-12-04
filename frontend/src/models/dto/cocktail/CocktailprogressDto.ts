declare module 'CocktailProgressDto/Response' {
  import RecipeDtoResponse from 'RecipeDto/Response'
  import ProductionStepIngredientDtoResponse from 'ProductionStepIngredientDto/Response'
  import CocktailProgressState from 'CocktailProgressState'

  export interface Detailed {
    recipe: RecipeDtoResponse.SearchResult;
    progress: number;
    userId: bigint;
    state: CocktailProgressState.State;
    currentIngredientsToAddManually: ProductionStepIngredientDtoResponse.Detailed[];
    writtenInstruction: string;
    loadCellValue: number;
    showLoadCellValue: boolean;
    steps: Step[];
    emptyContainerIngredients: string[];
  }

  export interface Step {
    type: 'ADD_INGREDIENTS' | 'WRITTEN_INSTRUCTION';
    state: 'DONE' | 'CURRENT' | 'UPCOMING';
    automaticIngredients: ProductionStepIngredientDtoResponse.Detailed[];
    manualIngredients: ProductionStepIngredientDtoResponse.Detailed[];
    message: string;
  }
}

declare module 'CocktailProgressState' {
  export enum State {
    RUNNING, MANUAL_INGREDIENT_ADD, MANUAL_ACTION_REQUIRED, CONTAINER_EMPTY, CANCELLED, FINISHED, ERROR, READY_TO_START
  }
}
