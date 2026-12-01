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
          <q-item-section>
            <q-item-label>{{ opt.name }} · {{ opt.size }} ml</q-item-label>
            <q-item-label v-if="glassBadges(opt)" caption>{{ glassBadges(opt) }}</q-item-label>
          </q-item-section>
        </q-item>
      </template>
    </q-select>
    <q-input
      v-else
      class="col"
      type="number"
      outlined
      hide-bottom-space
      input-class="text-center text-h6"
      debounce="500"
      suffix="ml"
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
        <q-btn flat round :icon="mdiMinus" aria-label="-10 ml" :disable="modelValue < 20" @click="emitAmount(modelValue - 10)" />
      </template>
      <template v-slot:append>
        <q-btn flat round :icon="mdiPlus" aria-label="+10 ml" :disable="modelValue > 4990" @click="emitAmount(modelValue + 10)" />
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
import { mdiGlassCocktail, mdiMinus, mdiPlus } from '@mdi/js'

const DEFAULT_AMOUNT_NO_GLASS = 250

export default {
  name: 'CMakeCocktailDialogAmountToProduce',
  props: {
    modelValue: {
      required: true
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
  emits: ['update:modelValue'],
  data: () => {
    return {
      // glass on the load cell, undefined until the dispensing area state arrived
      detectedGlassId: undefined,
      loading: true,
      availableGlasses: [],
      selectedGlass: null,
      isGlassSelect: true
    }
  },
  setup () {
    return { mdiGlassCocktail, mdiMinus, mdiPlus }
  },
  created () {
    GlassService.getAllGlasses()
      .then(x => {
        this.availableGlasses = x.sort((a, b) => a.size - b.size)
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
    // no glass to preselect: free amount input
    dataLoaded () {
      if (!this.activeGlass) {
        this.isGlassSelect = false
        this.emitAmount(DEFAULT_AMOUNT_NO_GLASS)
      }
    }
  },
  computed: {
    dataLoaded () {
      return !this.loading && this.detectedGlassId !== undefined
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
