import axios from 'axios'
import { i18n } from '@/boot/i18n.js'

const API_PATH = 'api/ingredientrestrictionlevel/'

export const FULL_ACCESS_POSITION = 2147483647

class IngredientRestrictionLevelService {
  /**
   * Starts with Public (id null) and ends with Full access. Both are fixed: they can't be renamed, moved or deleted
   * and get their names from the translations.
   */
  getAllRestrictionLevels () {
    return axios.get(API_PATH)
      .then(response => response.data.map(level => {
        if (level.id === null) {
          return { ...level, name: i18n.global.t('component.ingredient_restriction_level_mgmt.public'), fixed: true }
        }
        if (level.position === FULL_ACCESS_POSITION) {
          return { ...level, name: i18n.global.t('component.ingredient_restriction_level_mgmt.full_access'), fixed: true }
        }
        return { ...level, fixed: false }
      }))
  }

  createRestrictionLevel (name) {
    return axios.post(API_PATH, { name })
  }

  updateRestrictionLevel (level) {
    return axios.put(API_PATH + String(level.id), level)
  }

  deleteRestrictionLevel (id) {
    return axios.delete(API_PATH + String(id))
  }
}

export default new IngredientRestrictionLevelService()
