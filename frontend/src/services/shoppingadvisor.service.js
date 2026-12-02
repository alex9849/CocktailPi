import axios from 'axios'

const API_PATH = 'api/shoppingadvisor/'

class ShoppingAdvisorService {
  getRecipes () {
    return axios.get(API_PATH + 'recipes').then(response => response.data)
  }

  analyse (recipeIds) {
    return axios.post(API_PATH + 'analysis', { recipeIds }).then(response => response.data)
  }

  // scope: {collectionId} or {categoryId} or {} (all recipes)
  shopping (count, excludedIds, scope) {
    return axios.post(API_PATH + 'shopping', { count, excludedIds, ...scope }).then(response => response.data)
  }

  planPumps (freePumps, onlyOwned, scope) {
    return axios.post(API_PATH + 'pumps', { freePumps, onlyOwned, ...scope }).then(response => response.data)
  }
}

export default new ShoppingAdvisorService()
