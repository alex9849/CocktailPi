import IngredientRestrictionLevelService from '@/services/ingredient-restriction-level.service.js'

export const fetchRestrictionLevels = ({ commit }) => {
  return IngredientRestrictionLevelService.getAllRestrictionLevels()
    .then(data => {
      commit('setRestrictionLevels', data)
      return data
    })
}

export const createRestrictionLevel = ({ dispatch }, name) => {
  return IngredientRestrictionLevelService.createRestrictionLevel(name)
    .then(() => dispatch('fetchRestrictionLevels'))
}

export const updateRestrictionLevel = ({ dispatch }, level) => {
  return IngredientRestrictionLevelService.updateRestrictionLevel(level)
    .then(() => dispatch('fetchRestrictionLevels'))
}

export const deleteRestrictionLevel = ({ dispatch }, { id, moveToId }) => {
  return IngredientRestrictionLevelService.deleteRestrictionLevel(id, moveToId)
    .then(() => dispatch('fetchRestrictionLevels'))
}
