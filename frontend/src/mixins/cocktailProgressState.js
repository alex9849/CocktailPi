import {
  mdiAlertCircle, mdiBottleWineOutline, mdiCheck, mdiCogs, mdiHandBackRight, mdiPlay, mdiStop, mdiTextBoxOutline
} from '@mdi/js'
import cocktailPlaceholder from '@/assets/cocktail-solid.png'

const STATE_ICONS = {
  MANUAL_INGREDIENT_ADD: mdiHandBackRight,
  MANUAL_ACTION_REQUIRED: mdiHandBackRight,
  CONTAINER_EMPTY: mdiBottleWineOutline,
  FINISHED: mdiCheck,
  CANCELLED: mdiStop,
  ERROR: mdiAlertCircle
}

export const ENDED_STATES = ['FINISHED', 'CANCELLED', 'ERROR']

/** State of the cocktail progress in `this.progress` (may be null). */
export default {
  computed: {
    isRunning () {
      return !this.progress || ['RUNNING', 'READY_TO_START'].includes(this.progress.state)
    },
    isManual () {
      return ['MANUAL_INGREDIENT_ADD', 'MANUAL_ACTION_REQUIRED', 'CONTAINER_EMPTY'].includes(this.progress?.state)
    },
    isEnded () {
      return ENDED_STATES.includes(this.progress?.state)
    },
    stateIcon () {
      return STATE_ICONS[this.progress?.state] || mdiPlay
    },
    stateText () {
      const key = this.isRunning ? 'running' : this.progress.state.toLowerCase()
      return this.$t('component.cocktail_progress_toast.state.' + key)
    },
    imageUrl () {
      const recipe = this.progress.recipe
      if (!recipe.hasImage) {
        return cocktailPlaceholder
      }
      const timestamp = recipe.lastUpdate instanceof Date ? recipe.lastUpdate.getTime() : ''
      return this.$store.getters['auth/getFormattedServerAddress'] + '/api/recipe/' + recipe.id + '/image?timestamp=' +
        timestamp + '&width=150' + (recipe.type === 'ingredientrecipe' ? '&isIngredient=true' : '')
    },
    // grams expected on the scale: the ingredients to add in g or ml (about 1 g/ml)
    scaleTarget () {
      return (this.progress.currentIngredientsToAddManually || [])
        .filter(x => x.ingredient.unit === 'ml' || x.ingredient.unit === 'g')
        .reduce((sum, x) => sum + x.amount, 0)
    },
    scaleOver () {
      return this.scaleTarget > 0 ? Math.max(0, this.progress.loadCellValue - this.scaleTarget) : 0
    }
  },
  methods: {
    // what a production step consists of: an instruction, or ingredients added by hand and automatically. Paused
    // because the glass stopped filling, the current step starts with the ingredients whose containers to refill.
    stepParts (step) {
      if (step.type === 'WRITTEN_INSTRUCTION') {
        return [{ icon: mdiTextBoxOutline, label: 'instruction_label', message: step.message }]
      }
      const refill = step.state === 'CURRENT' && this.progress.state === 'CONTAINER_EMPTY'
        ? [{ icon: mdiBottleWineOutline, label: 'container_empty_label', message: this.progress.emptyContainerIngredients.join(', ') }]
        : []
      return refill.concat([
        { icon: mdiHandBackRight, label: 'manual_label', ingredients: step.manualIngredients, manual: true },
        { icon: mdiCogs, label: 'automatic_label', ingredients: step.automaticIngredients }
      ].filter(x => x.ingredients?.length > 0))
    }
  }
}
