import axios from 'axios'

const API_PATH = 'api/ingredientrestrictionlevel/'

class IngredientRestrictionLevelService {
  getAllRestrictionLevels () {
    return axios.get(API_PATH)
      .then(response => response.data)
  }

  createRestrictionLevel (name) {
    return axios.post(API_PATH, { name })
  }

  updateRestrictionLevel (level) {
    return axios.put(API_PATH + String(level.id), level)
  }

  /** moveToId: the level that gets the users and ingredients, null: none */
  deleteRestrictionLevel (id, moveToId) {
    return axios.delete(API_PATH + String(id), { params: { moveTo: moveToId ?? undefined } })
  }
}

export default new IngredientRestrictionLevelService()
