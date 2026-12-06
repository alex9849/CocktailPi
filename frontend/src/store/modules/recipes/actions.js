import RecipeService from '@/services/recipe.service.js'

export const fetchRecipes = ({ commit, getters }, { page, filter, userId, collectionId, categoryId, orderBy, route }) => {
  return RecipeService.getRecipes(
    page,
    userId,
    collectionId,
    filter.fabricable,
    filter.containsIngredients,
    filter.query,
    categoryId,
    orderBy
  ).then(response => {
    // the list was reset to another route while the request was running
    if (route && !getters.isCachedRoute(route)) {
      return
    }
    commit('addRecipes', response.content)
    commit('setPagination', { page: response.number, totalPages: response.totalPages })
  })
}
