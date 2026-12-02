<template>
  <div class="row no-wrap" style="gap: 8px">
    <q-skeleton v-if="loading" class="col" type="QInput" :dark="dark" />
    <q-select
      v-else-if="isGlassSelect"
      class="col"
      outlined
      hide-bottom-space
      options-dense
      :dark="dark"
      :model-value="activeGlass"
      @update:model-value="selectedGlass = $event"
      :label="$t('component.make_cocktail_amount_to_produce.glass_selector_label')"
      :options="availableGlasses"
      :option-label="x => x.name + ' (' + x.size + ' ml)'"
      :error="!activeGlass"
      :error-message="$t('errors.field_required')"
    >
      <template v-slot:selected-item="{ opt }">
        <span class="ellipsis">{{ opt.name }}&nbsp; <b>{{ opt.size }} ml</b></span>
      </template>
      <template v-slot:option="{ opt, itemProps }">
        <q-item v-bind="itemProps">
          <q-item-section>{{ opt.name }} · {{ opt.size }} ml</q-item-section>
          <!-- on the same line: every glass gets the same height -->
          <q-item-section v-if="glassBadges(opt)" side class="text-caption" style="color: inherit; opacity: 0.7">
            {{ glassBadges(opt) }}
          </q-item-section>
        </q-item>
      </template>
    </q-select>
    <q-input
      v-else
      class="col od-amount"
      type="number"
      outlined
      hide-bottom-space
      input-class="text-center text-h6"
      debounce="500"
      :dark="dark"
      :model-value="modelValue"
      @update:model-value="emitAmount(Number($event))"
      :aria-label="$t('component.make_cocktail_amount_to_produce.amount_to_produce_label')"
      :rules="[
        () => !!modelValue || $t('errors.field_required'),
        () => modelValue >= 10 || $t('errors.min_metric', {nr: 10, metric: 'ml'}),
        () => modelValue <= 5000 || $t('errors.max_metric', {nr: 5000, metric: 'ml'})
      ]"
    >
      <template v-slot:prepend>
        <q-btn flat round dense :icon="mdiMinusThick" aria-label="-50 ml" :disable="modelValue < 60" @click="emitAmount(modelValue - 50)" />
        <q-btn flat round dense :icon="mdiMinus" aria-label="-10 ml" :disable="modelValue < 20" @click="emitAmount(modelValue - 10)" />
      </template>
      <template v-slot:append>
        <q-btn flat round dense :icon="mdiPlus" aria-label="+10 ml" :disable="modelValue > 4990" @click="emitAmount(modelValue + 10)" />
        <q-btn flat round dense :icon="mdiPlusThick" aria-label="+50 ml" :disable="modelValue > 4950" @click="emitAmount(modelValue + 50)" />
      </template>
    </q-input>
    <q-btn-toggle
      v-if="availableGlasses.length !== 0"
      :model-value="isGlassSelect"
      @update:model-value="toggleGlassSelect"
      unelevated
      no-caps
      padding="0 12px"
      :toggle-color="simple ? 'sv-btn-primary' : 'primary'"
      :toggle-text-color="simple ? 'sv-btn-primary' : 'primary'"
      style="box-shadow: inset 0 0 0 1px currentColor"
      :options="[
        { value: true, icon: mdiGlassCocktail, attrs: { 'aria-label': $t('component.make_cocktail_amount_to_produce.glass_selector_label') } },
        { value: false, label: 'ml', attrs: { 'aria-label': $t('component.make_cocktail_amount_to_produce.amount_to_produce_label') } }
      ]"
    />
  </div>
</template>

<script>
import GlassService from '@/services/glass.service.js'
import WebsocketService from '@/services/websocket.service.js'
import { mdiGlassCocktail, mdiMinus, mdiMinusThick, mdiPlus, mdiPlusThick } from '@mdi/js'

const DEFAULT_AMOUNT_NO_GLASS = 250

export default {
  name: 'CMakeCocktailDialogAmountToProduce',
  props: {
    modelValue: {
      required: true
    },
    // v-model:glass-id, the ordered glass; initially undefined: preselect one, null: free amount
    glassId: {
      type: Number,
      required: false
    },
    recipeDefaultGlass: {
      type: Object,
      required: false
    },
    dark: {
      type: Boolean,
      default: false
    },
    simple: {
      type: Boolean,
      default: false
    }
  },
  emits: ['update:modelValue', 'update:glassId'],
  data () {
    return {
      // glass on the load cell, undefined until the dispensing area state arrived
      detectedGlassId: undefined,
      loading: true,
      availableGlasses: [],
      selectedGlass: null,
      isGlassSelect: this.glassId !== null
    }
  },
  setup () {
    return { mdiGlassCocktail, mdiMinus, mdiMinusThick, mdiPlus, mdiPlusThick }
  },
  created () {
    // the v-model echo of the preselected glass must not replace the glass to start with
    const glassId = this.glassId
    GlassService.getAllGlasses()
      .then(x => {
        this.availableGlasses = x.sort((a, b) => a.size - b.size)
        this.selectedGlass = x.find(glass => glass.id === glassId) || null
      })
      .finally(() => {
        this.loading = false
      })
  },
  mounted () {
    WebsocketService.subscribe(this, '/user/topic/dispensingarea', glass => {
      this.detectedGlassId = JSON.parse(glass.body).glass?.id ?? null
    }, true)
  },
  unmounted () {
    WebsocketService.unsubscribe(this, '/user/topic/dispensingarea')
  },
  methods: {
    emitAmount (val) {
      if (val !== this.modelValue) {
        this.$emit('update:modelValue', val)
      }
    },
    toggleGlassSelect (value) {
      this.isGlassSelect = value
      if (value) {
        this.emitAmount(this.activeGlass?.size)
      } else if (!this.modelValue) {
        this.emitAmount(DEFAULT_AMOUNT_NO_GLASS)
      }
    },
    glassBadges (glass) {
      const t = key => this.$t('component.make_cocktail_amount_to_produce.' + key)
      return [
        glass.id === this.recipeDefaultGlass?.id ? t('badge_recipe_default') : glass.default && t('badge_global_default'),
        glass.id === this.detectedGlassId && t('badge_auto_detected')
      ].filter(x => x).join(', ')
    }
  },
  watch: {
    activeGlass: {
      immediate: true,
      handler () {
        if (this.activeGlass && this.isGlassSelect) {
          this.emitAmount(this.activeGlass.size)
        }
      }
    },
    orderedGlassId: {
      immediate: true,
      handler (id) {
        this.$emit('update:glassId', id)
      }
    },
    // no glass to preselect: free amount input
    dataLoaded () {
      if (!this.activeGlass && this.isGlassSelect) {
        this.isGlassSelect = false
        this.emitAmount(DEFAULT_AMOUNT_NO_GLASS)
      }
    }
  },
  computed: {
    dataLoaded () {
      return !this.loading && this.detectedGlassId !== undefined
    },
    orderedGlassId () {
      return this.isGlassSelect ? this.activeGlass?.id ?? null : null
    },
    activeGlass () {
      return this.selectedGlass ||
        this.availableGlasses.find(x => x.id === this.detectedGlassId) ||
        this.recipeDefaultGlass ||
        this.availableGlasses.find(x => x.default) ||
        null
    }
  }
}
</script>

<style>
/* the ±10 / ±50 ml buttons replace the browser's spinner: it only takes space from the number */
.od-amount input::-webkit-inner-spin-button,
.od-amount input::-webkit-outer-spin-button {
  -webkit-appearance: none;
  margin: 0;
}
.od-amount input {
  -moz-appearance: textfield;
}
</style>
