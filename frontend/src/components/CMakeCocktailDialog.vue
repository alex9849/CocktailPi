<template>
  <q-dialog
    :model-value="show"
    ref="mcDialog"
    maximized
    persistent
    :transition-duration="400"
    transition-show="slide-up"
    transition-hide="slide-down"
    @update:model-value="$emit('update:show', $event)"
  >
    <q-card
      class="text-center q-pb-lg bg-background text-background"
    >
      <q-card-section class="q-gutter-md">
        <q-toolbar>
          <q-toolbar-title>
            <div class="text-weight-medium">{{ $t('component.make_cocktail_dialog.headline') }}</div>
            <div class="text-weight-light">{{ recipe.name }}</div>
          </q-toolbar-title>
          <q-btn flat
                 round
                 size="lg"
                 dense
                 icon="close"
                 v-close-popup
          />
        </q-toolbar>
        <q-separator
          :dark="color.backgroundDark"
        />
      </q-card-section>
      <q-card-section class="page-content">
        <c-make-cocktail-dialog-amount-to-produce
          :class="{ 'disabled no-pointer-events': ordering }"
          v-model:model-value="v.amountToProduce.$model"
          :recipe-default-glass="recipe.defaultGlass"
          :default-value-no-glass="250"
        />
        <div class="q-gutter-y-sm">
          <q-btn
            class="q-mt-md"
            color="positive"
            size="lg"
            no-caps
            @click="onMakeCocktail()"
            :disable="!cocktailOrderable"
            :loading="ordering"
          >
            {{ $t('component.make_cocktail_dialog.order_btn_label', {nr: feasibilityReport.totalAmountInMl}) }}
          </q-btn>
          <div
            v-if="feasibilityReportValid"
            class="text-subtitle2"
          >
            {{ totalPriceLabel }}
          </div>
          <c-make-cocktail-dialog-ingredient-group-replacements
            :class="{ 'disabled no-pointer-events': ordering }"
            v-if="feasibilityReportValid"
            :ingredient-group-replacements="feasibilityReport.ingredientGroupReplacements"
            :all-ingredient-groups-replaced="feasibilityReport.allIngredientGroupsReplaced"
            @ReplacementUpdate="onReplacementUpdate($event.toReplaceId, $event.replacement)"
          />
          <c-make-cocktail-dialog-pumps-in-use
            :pumps-occupied="anyPumpOccupied"
          />
          <c-make-cocktail-dialog-no-glass-error
            v-if="feasibilityReport.failNoGlass"
          />
          <c-make-cocktail-dialog-insufficient-ingredients
            v-if="feasibilityReportValid"
            :required-ingredients="feasibilityReport.requiredIngredients"
          />
          <c-make-cocktail-dialog-recipe-customiser
            :class="{ 'disabled no-pointer-events': ordering }"
            :customisations="customisations"
            :disable-boosting="!recipe.boostable"
            @update:customisations="onCustomisationsUpdate($event)"
          />
          <c-make-cocktail-dialog-pump-editor
            :class="{ 'disabled no-pointer-events': ordering }"
            v-if="isUserPumpIngredientEditor"
            :needed-ingredients="feasibilityReport.requiredIngredients.map(x => x.ingredient)"
          />
        </div>
      </q-card-section>
      <q-card-actions
        align="center"
      >
        <q-btn
          color="positive"
          size="lg"
          no-caps
          @click="onMakeCocktail()"
          :disable="!cocktailOrderable"
          :loading="ordering"
        >
          {{ $t('component.make_cocktail_dialog.order_btn_label', {nr: feasibilityReport.totalAmountInMl}) }}
        </q-btn>
        <div
          v-if="feasibilityReportValid"
          class="text-subtitle2 full-width text-center"
        >
          {{ totalPriceLabel }}
        </div>
      </q-card-actions>
    </q-card>
  </q-dialog>
</template>

<script>
import CocktailService from '../services/cocktail.service.js'
import { mapGetters } from 'vuex'
import { mdiAlertOutline, mdiPlay, mdiPlusThick, mdiPlus, mdiMinusThick, mdiMinus, mdiClose } from '@mdi/js'
import { maxValue, minValue, required } from '@vuelidate/validators'
import useVuelidate from '@vuelidate/core'
import CMakeCocktailDialogInsufficientIngredients from '@/components/CMakeCocktailDialogInsufficientIngredients.vue'
import CMakeCocktailDialogPumpEditor from '@/components/CMakeCocktailDialogPumpEditor.vue'
import CMakeCocktailDialogIngredientGroupReplacements from '@/components/CMakeCocktailDialogIngredientGroupReplacements.vue'
import CMakeCocktailDialogPumpsInUse from '@/components/CMakeCocktailDialogPumpsInUse.vue'
import CMakeCocktailDialogRecipeCustomiser from '@/components/CMakeCocktailDialogRecipeCustomiser.vue'
import WebsocketService from '@/services/websocket.service.js'
import CMakeCocktailDialogAmountToProduce from '@/components/CMakeCocktailDialogAmountToProduce.vue'
import CMakeCocktailDialogNoGlassError from '@/components/CMakeCocktailDialogNoGlassError.vue'

export default {
  name: 'CMakeCocktailDialog',
  components: {
    CMakeCocktailDialogNoGlassError,
    CMakeCocktailDialogAmountToProduce,
    CMakeCocktailDialogRecipeCustomiser,
    CMakeCocktailDialogPumpsInUse,
    CMakeCocktailDialogIngredientGroupReplacements,
    CMakeCocktailDialogPumpEditor,
    CMakeCocktailDialogInsufficientIngredients
  },
  props: {
    show: {
      type: Boolean,
      required: false
    },
    recipe: {
      type: Object,
      required: true
    }
  },
  emits: ['update:show', 'postOrder'],
  data () {
    return {
      amountToProduce: '',
      dispensingAreaEmpty: false,
      feasibilityReportValid: false,
      feasibilityReport: {
        ingredientGroupReplacements: [],
        requiredIngredients: [],
        feasible: false,
        totalAmountInMl: 0,
        totalPrice: null
      },
      checkingFeasibility: true,
      // the order is being sent: loading order buttons, the order options are locked
      ordering: false,
      pumpEditorExpanded: false,
      customisations: {
        boost: 100,
        additionalIngredients: []
      },
      runningStateByPumpId: new Map()
    }
  },
  setup () {
    return {
      v: useVuelidate(),
      mdiPlay,
      mdiPlusThick,
      mdiPlus,
      mdiMinusThick,
      mdiMinus,
      mdiAlertOutline,
      mdiClose
    }
  },
  mounted () {
    this.detectedGlassValid = false
    WebsocketService.subscribe(this, '/user/topic/dispensingarea', glass => {
      const state = JSON.parse(glass.body)
      this.dispensingAreaEmpty = state.areaEmpty
    }, true)
  },
  unmounted () {
    for (const id of this.allPumpIds) {
      WebsocketService.unsubscribe(this, '/user/topic/pump/runningstate/' + String(id))
    }
    WebsocketService.unsubscribe(this, '/user/topic/dispensingarea')
  },
  watch: {
    recipe: {
      immediate: true,
      handler (newValue) {
        if (!newValue) {
          return
        }
        this.customisations.boost = 100
        this.customisations.additionalIngredients.slice(0, this.customisations.additionalIngredients.length)
        this.tryCheckFeasibility()
      }
    },
    amountToProduce: {
      handler () {
        this.tryCheckFeasibility()
      }
    },
    getPumpLayout: {
      handler () {
        this.tryCheckFeasibility()
      }
    },
    dispensingAreaEmpty: {
      handler () {
        this.tryCheckFeasibility()
      }
    },
    allPumpIds: {
      immediate: true,
      handler (newVal, oldVal) {
        if (!oldVal) {
          oldVal = []
        }
        const oldValSet = new Set(oldVal)
        const intersectSet = new Set(newVal.filter(x => oldValSet.has(x)))
        const toUnsubscribe = oldVal.filter(x => !intersectSet.has(x))
        const toSubscribe = newVal.filter(x => !intersectSet.has(x))

        for (const id of toUnsubscribe) {
          WebsocketService.unsubscribe(this, '/user/topic/pump/runningstate/' + String(id))
          this.runningStateByPumpId.delete(id)
        }
        for (const id of toSubscribe) {
          WebsocketService.subscribe(this, '/user/topic/pump/runningstate/' + String(id), (data) => {
            this.runningStateByPumpId.set(id, JSON.parse(data.body))
          }, true)
        }
      }
    }
  },
  methods: {
    tryCheckFeasibility (orderConfig = this.getCurrentOrderConfigurationDto()) {
      if (!this.recipe || !this.getPumpLayout || !this.amountToProduce) {
        return
      }
      this.checkFeasibility(orderConfig)
    },
    onCustomisationsUpdate (customisations) {
      this.customisations = customisations
      this.tryCheckFeasibility()
    },
    onReplacementUpdate (toReplaceId, replacement) {
      const config = this.getCurrentOrderConfigurationDto()
      for (const ingredientGroupReplacement of config.ingredientGroupReplacements) {
        if (ingredientGroupReplacement.ingredientGroupId === toReplaceId) {
          ingredientGroupReplacement.replacementId = replacement?.id
        }
      }
      this.checkFeasibility(config)
    },
    getCurrentOrderConfigurationDto () {
      const config = {
        amountOrderedInMl: this.amountToProduce,
        customisations: {
          boost: this.customisations.boost,
          additionalIngredients: []
        }
      }
      const newReplacements = []
      for (const ingredientGroupReplacement of this.feasibilityReport.ingredientGroupReplacements) {
        newReplacements.push({
          ingredientGroupId: ingredientGroupReplacement.ingredientGroup.id,
          replacementId: ingredientGroupReplacement?.selectedReplacement?.id
        })
      }
      for (const additionalIngredient of this.customisations.additionalIngredients) {
        if (additionalIngredient.amount > 0) {
          config.customisations.additionalIngredients.push({
            ingredientId: additionalIngredient.ingredient.id,
            amount: additionalIngredient.amount
          })
        }
      }
      config.ingredientGroupReplacements = newReplacements
      return config
    },
    checkFeasibility (orderConfig) {
      this.checkingFeasibility = true
      CocktailService.checkFeasibility(this.recipe.id, orderConfig, this.isIngredientRecipe)
        .then(report => {
          this.feasibilityReport = report
          this.feasibilityReportValid = true

          const additionalIngredientIds = new Set()
          this.customisations.additionalIngredients.forEach(x => additionalIngredientIds.add(x.ingredient.id))
          for (const requiredIngredient of report.requiredIngredients) {
            const ingredient = requiredIngredient.ingredient
            if (ingredient.type !== 'automated') {
              continue
            }
            if (additionalIngredientIds.has(ingredient.id)) {
              additionalIngredientIds.delete(ingredient.id)
              continue
            }
            if (ingredient.unit !== 'ml') {
              continue
            }
            this.customisations.additionalIngredients.push({
              ingredient,
              amount: 0,
              manualAdd: false
            })
          }
          this.customisations.additionalIngredients = this.customisations.additionalIngredients.filter(x => !additionalIngredientIds.has(x.ingredient.id) || x.manualAdd)
        }).finally(() => {
          this.checkingFeasibility = false
        })
    },
    onMakeCocktail () {
      this.ordering = true
      CocktailService.order(this.recipe.id, this.getCurrentOrderConfigurationDto(), this.isIngredientRecipe)
        .then(() => {
          this.$emit('postOrder')
        })
        .catch(error => {
          const message = error?.response?.data?.message
          if (!message) {
            throw error
          }
          // the backend keeps an ended production for a few seconds before it accepts the next order
          const busy = message.includes('already being fabricated')
          this.$q.notify({
            type: 'negative',
            message: busy ? this.$t('component.make_cocktail_dialog.previous_cocktail_finishing_msg') : message
          })
        })
        .finally(() => {
          this.ordering = false
        })
    }
  },
  computed: {
    ...mapGetters({
      isUserPumpIngredientEditor: 'auth/isPumpIngredientEditor',
      hasCocktailProgress: 'cocktailProgress/hasCocktailProgress',
      getPumpLayout: 'pumpLayout/getLayout',
      getPumpIngredients: 'pumpLayout/getPumpIngredients',
      color: 'appearance/getNormalColors'
    }),
    allPumpIds () {
      return this.getPumpLayout.map(x => x.id)
    },
    feasibilityOk () {
      return this.feasibilityReport.feasible && !this.checkingFeasibility
    },
    isIngredientRecipe () {
      return this.recipe.type === 'ingredientrecipe'
    },
    anyPumpOccupied () {
      let anyRunning = false
      for (const state of this.runningStateByPumpId.values()) {
        anyRunning ||= !!state.runningState
      }
      return anyRunning
    },
    cocktailOrderable () {
      return this.feasibilityOk &&
        !this.anyPumpOccupied &&
        !this.hasCocktailProgress &&
        !this.v.amountToProduce.$invalid
    },
    totalPriceLabel () {
      if (this.feasibilityReport.totalPrice === null || this.feasibilityReport.totalPrice === undefined) {
        return this.$t('component.make_cocktail_dialog.price_unavailable')
      }
      return this.$t('component.make_cocktail_dialog.price_value', {
        price: Number(this.feasibilityReport.totalPrice).toFixed(2)
      })
    }
  },
  validations () {
    return {
      amountToProduce: {
        required,
        minValue: minValue(10),
        maxValue: maxValue(5000)
      }
    }
  }
}
</script>
