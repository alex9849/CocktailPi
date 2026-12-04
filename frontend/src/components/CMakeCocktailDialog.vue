<template>
  <q-dialog
    :model-value="show"
    persistent
    maximized
    transition-show="slide-up"
    transition-hide="slide-down"
    @update:model-value="$emit('update:show', $event)"
  >
    <q-card
      class="column no-wrap od-surface"
      :class="[surface.class, { 'od-wide': twoColumns }]"
      :dark="surface.dark"
    >
      <div
        class="row no-wrap items-center"
        :class="{ 'absolute-top-right': twoColumns }"
        :style="{ gap: '12px', zIndex: 1, padding: twoColumns ? '8px' : '10px 8px 10px 16px' }"
      >
        <template v-if="!twoColumns">
          <q-img :src="imageUrl" :ratio="1" no-spinner class="rounded-borders" style="width: 44px" />
          <div class="col" style="min-width: 0">
            <div class="text-caption" style="line-height: 1.2">{{ headline }}</div>
            <div class="text-h6 ellipsis" style="line-height: 1.3">{{ recipe.name }}</div>
          </div>
        </template>
        <q-btn
          flat
          round
          :icon="mdiClose"
          :size="large ? 'lg' : 'md'"
          :aria-label="$t('component.make_cocktail_dialog.close_btn_label')"
          :disable="ordering"
          v-close-popup
        />
      </div>
      <div class="col scroll od-scroll">
        <!-- phones: one column, the order button sticks to the bottom; wide screens: picture, amount and order button
             on the left (sticky), the details on the right -->
        <div class="od-layout" :style="layoutStyle">
          <div class="od-left" :style="leftStyle">
            <q-resize-observer v-if="twoColumns" @resize="leftHeight = $event.height" />
            <q-img v-if="twoColumns" :src="imageUrl" :ratio="16/9" no-spinner class="rounded-borders" />
            <c-make-cocktail-dialog-amount-to-produce
              v-model="v.amountToProduce.$model"
              v-model:glass-id="glassId"
              :class="{ 'disabled no-pointer-events': ordering }"
              :recipe-default-glass="recipe.defaultGlass"
              :dark="surface.dark"
              :simple="simple"
            />
            <div class="od-order" :class="surface.class">
              <div
                v-if="isUser && blockedHint"
                class="row no-wrap items-center q-mb-sm"
                :class="large ? 'text-body1' : 'text-body2'"
              >
                <q-icon :name="mdiAlertCircle" size="22px" class="q-mr-sm text-warning" />
                {{ blockedHint }}
              </div>
              <q-btn
                v-if="isUser"
                class="full-width"
                unelevated
                no-caps
                color="positive"
                :size="large ? 'xl' : 'lg'"
                :icon="mdiPlay"
                :style="{ borderRadius: '8px', minHeight: large ? '64px' : '52px' }"
                :label="$t('component.make_cocktail_dialog.order_btn_label', { nr: feasibilityReport.totalAmountInMl })"
                :disable="!cocktailOrderable"
                :loading="ordering"
                @click="onMakeCocktail"
              />
              <!-- catalog users can only queue: then it's the main button. The machine itself doesn't queue. -->
              <q-btn
                v-if="!queueEntry && !simple"
                class="full-width"
                :class="{ 'q-mt-sm': isUser }"
                unelevated
                no-caps
                color="info"
                text-color="dark"
                :size="isUser ? 'md' : (large ? 'xl' : 'lg')"
                :icon="mdiTrayPlus"
                :style="{ borderRadius: '8px' }"
                :label="$t('component.make_cocktail_dialog.queue_btn_label')"
                :disable="ordering || v.amountToProduce.$invalid"
                @click="onOpenQueueDialog"
              />
              <div
                v-if="feasibilityReportValid && feasibilityReport.totalPrice != null"
                class="text-center q-mt-xs"
                :class="large ? 'text-body2' : 'text-caption'"
              >
                {{ $t('component.make_cocktail_dialog.price_value', { price: feasibilityReport.totalPrice.toFixed(2) }) }}
              </div>
            </div>
          </div>
          <div class="col" style="min-width: 0">
            <div v-if="twoColumns" style="margin-bottom: 12px">
              <div :class="large ? 'text-subtitle1' : 'text-caption'" style="line-height: 1.2">{{ headline }}</div>
              <div :class="large ? 'text-h4' : 'text-h5'" style="line-height: 1.25; overflow-wrap: anywhere">{{ recipe.name }}</div>
            </div>
            <div :class="{ 'disabled no-pointer-events': ordering }">
              <div class="q-mb-xs" :class="large ? 'text-subtitle1' : 'text-subtitle2'">
                {{ $t('component.make_cocktail_dialog.ingredients_headline') }}
              </div>
              <c-make-cocktail-dialog-ingredients
                v-if="feasibilityReportValid"
                v-bind="box"
                :required-ingredients="feasibilityReport.requiredIngredients"
                :ingredient-group-replacements="feasibilityReport.ingredientGroupReplacements"
                :simple="simple"
                :large="large"
                @replacement-update="onReplacementUpdate"
              />
              <q-skeleton v-else type="rect" height="160px" :dark="surface.dark" />
              <c-make-cocktail-dialog-recipe-customiser
                v-bind="box"
                class="q-mt-md"
                :customisations="customisations"
                :disable-boosting="!recipe.boostable"
                :simple="simple"
                @update:customisations="onCustomisationsUpdate"
              />
              <c-make-cocktail-dialog-pump-editor
                v-if="isUserPumpIngredientEditor"
                v-bind="box"
                class="q-mt-sm"
                :needed-ingredients="feasibilityReport.requiredIngredients.map(x => x.ingredient)"
                :running-state-by-pump-id="runningStateByPumpId"
                :simple="simple"
              />
            </div>
          </div>
        </div>
      </div>
    </q-card>
    <c-edit-dialog
      v-model:show="queueDialog.show"
      :title="$t('component.make_cocktail_dialog.queue_dialog.headline')"
      :save-btn-label="$t('component.make_cocktail_dialog.queue_btn_label')"
      save-color="info"
      save-text-color="dark"
      :saving="queueDialog.saving"
      :valid="!!queueDialog.name.trim()"
      @clickSave="onQueue"
    >
      <q-input
        v-model="queueDialog.name"
        outlined
        autofocus
        maxlength="30"
        :dark="normalColors.cardBodyDark"
        :disable="queueDialog.saving"
        :label="$t('component.make_cocktail_dialog.queue_dialog.name_label')"
        :hint="$t('component.make_cocktail_dialog.queue_dialog.name_hint')"
      />
    </c-edit-dialog>
  </q-dialog>
</template>

<script>
import CocktailService from '../services/cocktail.service.js'
import { mapGetters } from 'vuex'
import { mdiAlertCircle, mdiClose, mdiPlay, mdiTrayPlus } from '@mdi/js'
import { maxValue, minValue, required } from '@vuelidate/validators'
import useVuelidate from '@vuelidate/core'
import cocktailPlaceholder from '@/assets/cocktail-solid.png'
import WebsocketService from '@/services/websocket.service.js'
import CMakeCocktailDialogAmountToProduce from '@/components/CMakeCocktailDialogAmountToProduce.vue'
import CMakeCocktailDialogIngredients from '@/components/CMakeCocktailDialogIngredients.vue'
import CMakeCocktailDialogRecipeCustomiser from '@/components/CMakeCocktailDialogRecipeCustomiser.vue'
import CMakeCocktailDialogPumpEditor from '@/components/CMakeCocktailDialogPumpEditor.vue'
import CEditDialog from '@/components/CEditDialog.vue'

/** `simple`: opened from the simple view (kiosk), uses its colours. */
export default {
  name: 'CMakeCocktailDialog',
  components: {
    CMakeCocktailDialogAmountToProduce,
    CMakeCocktailDialogIngredients,
    CMakeCocktailDialogRecipeCustomiser,
    CMakeCocktailDialogPumpEditor,
    CEditDialog
  },
  props: {
    show: {
      type: Boolean,
      required: false
    },
    recipe: {
      type: Object,
      required: true
    },
    simple: {
      type: Boolean,
      default: false
    },
    // pre-fills the dialog (order history): { amountOrderedInMl, glassId, boost, additionalIngredients, ingredientGroupReplacements }
    initialOrder: {
      type: Object,
      required: false
    },
    // the queued order that gets made: it leaves the queue when the production starts
    queueEntry: {
      type: Object,
      required: false
    }
  },
  emits: ['update:show', 'postOrder'],
  data () {
    return {
      amountToProduce: this.initialOrder?.amountOrderedInMl || '',
      // undefined: preselect a glass, null: free amount
      glassId: this.initialOrder?.glassId,
      leftHeight: 0,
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
      ordering: false,
      queueDialog: { show: false, name: '', saving: false },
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
      mdiAlertCircle,
      mdiClose,
      mdiPlay,
      mdiTrayPlus
    }
  },
  mounted () {
    WebsocketService.subscribe(this, '/user/topic/dispensingarea', glass => {
      this.dispensingAreaEmpty = JSON.parse(glass.body).areaEmpty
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
      handler () {
        this.customisations = {
          boost: this.initialOrder?.boost ?? 100,
          additionalIngredients: (this.initialOrder?.additionalIngredients || []).map(x => ({ ...x, manualAdd: true }))
        }
        this.tryCheckFeasibility()
      }
    },
    amountToProduce () {
      this.tryCheckFeasibility()
    },
    getPumpLayout () {
      this.tryCheckFeasibility()
    },
    dispensingAreaEmpty () {
      this.tryCheckFeasibility()
    },
    allPumpIds: {
      immediate: true,
      handler (newVal, oldVal = []) {
        for (const id of oldVal.filter(x => !newVal.includes(x))) {
          WebsocketService.unsubscribe(this, '/user/topic/pump/runningstate/' + String(id))
          this.runningStateByPumpId.delete(id)
        }
        for (const id of newVal.filter(x => !oldVal.includes(x))) {
          WebsocketService.subscribe(this, '/user/topic/pump/runningstate/' + String(id), (data) => {
            this.runningStateByPumpId.set(id, JSON.parse(data.body))
          }, true)
        }
      }
    }
  },
  methods: {
    tryCheckFeasibility (orderConfig = this.getCurrentOrderConfigurationDto()) {
      if (!this.amountToProduce) {
        return
      }
      this.checkingFeasibility = true
      CocktailService.checkFeasibility(this.recipe.id, orderConfig, this.isIngredientRecipe)
        .then(report => {
          this.feasibilityReport = report
          this.feasibilityReportValid = true
          // every automated ml ingredient of the recipe can get an extra amount, besides the ones added by the user
          const additional = this.customisations.additionalIngredients
          const required = report.requiredIngredients.map(x => x.ingredient)
            .filter(x => x.type === 'automated' && x.unit === 'ml')
          this.customisations.additionalIngredients = [
            ...additional.filter(x => x.manualAdd || required.some(r => r.id === x.ingredient.id)),
            ...required.filter(r => !additional.some(x => x.ingredient.id === r.id))
              .map(ingredient => ({ ingredient, amount: 0, manualAdd: false }))
          ]
        }).finally(() => {
          this.checkingFeasibility = false
        })
    },
    onCustomisationsUpdate (customisations) {
      this.customisations = customisations
      this.tryCheckFeasibility()
    },
    onReplacementUpdate (groupId, replacement) {
      const config = this.getCurrentOrderConfigurationDto()
      config.ingredientGroupReplacements.find(x => x.ingredientGroupId === groupId).replacementId = replacement?.id
      this.tryCheckFeasibility(config)
    },
    getCurrentOrderConfigurationDto () {
      return {
        amountOrderedInMl: this.amountToProduce,
        glassId: this.glassId,
        customisations: {
          boost: this.customisations.boost,
          additionalIngredients: this.customisations.additionalIngredients
            .filter(x => x.amount > 0)
            .map(x => ({ ingredientId: x.ingredient.id, amount: x.amount }))
        },
        ingredientGroupReplacements: (this.feasibilityReportValid || !this.initialOrder
          ? this.feasibilityReport
          : this.initialOrder).ingredientGroupReplacements.map(x => ({
          ingredientGroupId: x.ingredientGroup.id,
          replacementId: x.selectedReplacement?.id
        }))
      }
    },
    onMakeCocktail () {
      this.ordering = true
      CocktailService.order(this.recipe.id, this.getCurrentOrderConfigurationDto(), this.isIngredientRecipe, this.queueEntry?.id)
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
    },
    // without password many guests share the user: their last name instead
    onOpenQueueDialog () {
      const name = this.isDefaultUserSession ? localStorage.getItem('orderQueueName') || '' : this.user.username
      this.queueDialog = { show: true, name, saving: false }
    },
    onQueue () {
      this.queueDialog.saving = true
      CocktailService.queue(this.recipe.id, this.queueDialog.name, this.getCurrentOrderConfigurationDto(), this.isIngredientRecipe)
        .then(response => {
          localStorage.setItem('orderQueueName', this.queueDialog.name.trim())
          this.$store.commit('common/addOwnQueueEntryId', response.data.id)
          this.$q.notify({
            type: 'positive',
            message: this.$t('component.make_cocktail_dialog.queue_dialog.queued_msg', { nr: response.data.id })
          })
          this.queueDialog.show = false
          this.$emit('update:show', false)
        })
        .finally(() => {
          this.queueDialog.saving = false
        })
    }
  },
  computed: {
    ...mapGetters({
      user: 'auth/getUser',
      isUser: 'auth/isUser',
      isDefaultUserSession: 'auth/isDefaultUserSession',
      isUserPumpIngredientEditor: 'auth/isPumpIngredientEditor',
      hasCocktailProgress: 'cocktailProgress/hasCocktailProgress',
      getPumpLayout: 'pumpLayout/getLayout',
      normalColors: 'appearance/getNormalColors',
      svColors: 'appearance/getSvColors'
    }),
    headline () {
      return this.queueEntry
        ? '#' + this.queueEntry.id + ' ' + this.queueEntry.name
        : this.$t('component.make_cocktail_dialog.headline')
    },
    twoColumns () {
      return this.$q.screen.width >= 700
    },
    large () {
      return this.$q.screen.width >= 1200 && this.$q.screen.height >= 760
    },
    contentMaxWidth () {
      return this.large ? 1320 : 1180
    },
    // the 16:9 picture as wide as possible while picture, amount and order button still fit the height
    leftWidth () {
      const byWidth = (Math.min(this.$q.screen.width, this.contentMaxWidth) - 56) * (this.large ? 0.5 : 0.45)
      const byHeight = (this.$q.screen.height - 222) * 16 / 9
      return Math.round(Math.max(260, Math.min(byWidth, byHeight, 820)))
    },
    // wide screens: both columns are centred vertically together (CSS); content taller than the screen starts right
    // below the close button
    layoutStyle () {
      if (!this.twoColumns) {
        return null
      }
      return { maxWidth: this.contentMaxWidth + 'px', '--od-top': this.topSpace + 'px' }
    },
    // room for the close button above the content
    topSpace () {
      return this.large ? 64 : 56
    },
    // picture and order button stay vertically centred on the screen, also next to long recipes
    leftStyle () {
      if (!this.twoColumns) {
        return null
      }
      const top = Math.max(this.topSpace, Math.round((this.$q.screen.height - this.leftHeight) / 2))
      return { width: this.leftWidth + 'px', top: top + 'px' }
    },
    surface () {
      return this.simple
        ? { class: 'bg-sv-background text-sv-background', dark: this.svColors.backgroundDark }
        : { class: 'bg-card-body text-card-body', dark: this.normalColors.cardBodyDark }
    },
    // the boxes of ingredients, customisation and pumps
    box () {
      return this.simple
        ? { class: 'bg-sv-card-primary text-sv-card-primary', dark: this.svColors.cardPrimaryDark }
        : { class: 'bg-card-item-group text-card-item-group', dark: this.normalColors.cardItemGroupDark }
    },
    imageUrl () {
      if (!this.recipe.hasImage) {
        return cocktailPlaceholder
      }
      const timestamp = this.recipe.lastUpdate instanceof Date ? this.recipe.lastUpdate.getTime() : ''
      return this.$store.getters['auth/getFormattedServerAddress'] + '/api/recipe/' + this.recipe.id +
        '/image?timestamp=' + timestamp + '&width=600' + (this.isIngredientRecipe ? '&isIngredient=true' : '')
    },
    allPumpIds () {
      return this.getPumpLayout.map(x => x.id)
    },
    isIngredientRecipe () {
      return this.recipe.type === 'ingredientrecipe'
    },
    anyPumpOccupied () {
      return [...this.runningStateByPumpId.values()].some(x => !!x.runningState)
    },
    cocktailOrderable () {
      return this.feasibilityReport.feasible &&
        !this.checkingFeasibility &&
        !this.anyPumpOccupied &&
        !this.hasCocktailProgress &&
        !this.v.amountToProduce.$invalid
    },
    // why the order button is disabled, in one line; the fix is shown at the ingredient itself
    blockedHint () {
      const report = this.feasibilityReport
      const reason = (this.hasCocktailProgress && 'cocktail_running') ||
        (this.anyPumpOccupied && 'pumps_running') ||
        (this.feasibilityReportValid && (
          (!report.allIngredientGroupsReplaced && 'choose_ingredient') ||
          (report.requiredIngredients.some(x => x.amountMissing > 0) && 'not_enough_liquid') ||
          (report.failNoGlass && 'no_glass')))
      return reason && this.$t('component.make_cocktail_dialog.blocked.' + reason)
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

<style>
.od-layout {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 100%;
  padding: 4px 16px 0;
}
.od-left {
  display: contents;
}
/* phones: last in the column, sticks to the bottom */
.od-order {
  order: 1;
  position: sticky;
  bottom: 0;
  margin: auto -16px 0;
  padding: 10px 16px max(10px, env(safe-area-inset-bottom));
  border-top: 1px solid rgba(127, 127, 127, 0.35);
  z-index: 1;
}
.od-wide .od-scroll {
  display: flex;
  flex-direction: column;
}
.od-wide .od-layout {
  flex-direction: row;
  flex-shrink: 0;
  align-items: flex-start;
  gap: 24px;
  width: 100%;
  min-height: 0;
  margin: auto;
  padding: var(--od-top) 64px 16px 16px;
}
.od-wide .od-left {
  display: flex;
  flex-direction: column;
  flex: none;
  gap: 12px;
  position: sticky;
}
.od-wide .od-order {
  position: static;
  margin: 0;
  padding: 0;
  border: 0;
}
/* fields in the text colour of the surface they are on, readable in every colour scheme */
.od-surface .q-field--outlined :is(.q-field__label, .q-field__native, .q-field__input, .q-field__suffix, .q-field__marginal) {
  color: inherit;
}
.od-surface .q-field--outlined:not(.q-field--error) .q-field__control {
  color: inherit !important;
}
.od-surface .q-field--outlined .q-field__control:before {
  border-color: currentColor;
  opacity: 0.5;
}
/* an ingredient group still to be chosen */
.od-surface .od-field-warn .q-field__control:before {
  border: 2px solid var(--q-warning);
  opacity: 1;
}
.od-surface .od-field-warn .q-field__label {
  font-weight: 700;
}
</style>
