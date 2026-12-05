import RecipeService from '@/services/recipe.service.js'

export const fetchRecipes = ({ commit }, { page, filter, userId, collectionId, categoryId, orderBy, forManagement }) => {
  return RecipeService.getRecipes(
    page,
    userId,
    collectionId,
    filter.fabricable,
    filter.containsIngredients,
    filter.query,
    categoryId,
    orderBy,
    forManagement
  ).then(response => {
    commit('addRecipes', response.content)
    commit('setPagination', { page: response.number, totalPages: response.totalPages })
  })
}
