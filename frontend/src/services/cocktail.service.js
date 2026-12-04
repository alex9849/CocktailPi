import axios from 'axios'
import JsUtils from '@/services/JsUtils.js'

const API_PATH = 'api/cocktail/'

class CocktailService {
  order (recipeId, orderConfig, isIngredient = false) {
    let params = {
      isIngredient
    }
    params = JsUtils.cleanObject(params)
    // errors are shown by the caller (CMakeCocktailDialog), which explains a machine that is still busy
    return axios.put(API_PATH + String(recipeId), orderConfig, { params, onErrorNotify: false })
  }

  checkFeasibility (recipeId, orderConfig, isIngredient = false) {
    let params = {
      isIngredient
    }
    params = JsUtils.cleanObject(params)
    return axios.put(API_PATH + String(recipeId) + '/feasibility', orderConfig, { params })
      .then(response => response.data)
  }

  // userId: only the orders of that user
  getHistory (page, userId) {
    return axios.get(API_PATH + 'history', { params: { page, userId } })
      .then(response => response.data)
  }

  getStatistics (from, to) {
    return axios.get(API_PATH + 'statistics', { params: { from, to } })
      .then(response => response.data)
  }

  cancelCocktail () {
    return axios.delete(API_PATH)
  }

  continueProduction () {
    return axios.post(API_PATH + 'continueproduction')
  }

  tareLoadCell () {
    return axios.put(API_PATH + 'tare')
  }
}

export default new CocktailService()
