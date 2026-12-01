export const hasCocktailProgress = state => state.hasCocktailProgress
export const getCocktailProgress = state => state.cocktailProgress
export const isShowProgressDialog = state => state.isShowProgressDialog
export const getCurrentProgress = state => state.hasCocktailProgress ? state.cocktailProgress : null
