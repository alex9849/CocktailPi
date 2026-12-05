<template>
  <q-expansion-item class="rounded-borders overflow-hidden" :dark="dark">
    <template v-slot:header>
      <q-item-section avatar style="min-width: 40px">
        <q-icon :name="mdiTune" size="24px" />
      </q-item-section>
      <q-item-section>
        <q-item-label class="text-subtitle2">{{ $t('component.make_cocktail_customizer.headline') }}</q-item-label>
        <q-item-label v-if="summary" caption style="color: inherit; opacity: 0.85">{{ summary }}</q-item-label>
      </q-item-section>
    </template>
    <q-separator :dark="dark" />
    <div class="q-px-md q-pt-sm q-pb-md">
      <div class="row items-baseline justify-between text-subtitle2">
        {{ $t('component.make_cocktail_customizer.boost_label') }}
        <b>{{ formatBoost(boost) }}</b>
      </div>
      <div class="text-caption" style="opacity: 0.85">
        {{ $t('component.make_cocktail_customizer.' + (disableBoosting ? 'recipe_not_boostable' : 'boost_hint')) }}
      </div>
      <q-slider
        v-model="boost"
        @change="emitUpdate({ boost })"
        class="q-px-sm"
        :dark="dark"
        :disable="disableBoosting"
        :style="{ color: simple ? 'var(--q-sv-btn-primary)' : 'var(--q-primary)' }"
        :min="0"
        :max="200"
        :step="10"
        markers
        snap
        track-size="8px"
        thumb-size="28px"
        :aria-label="$t('component.make_cocktail_customizer.boost_label')"
      />
      <div class="text-subtitle2 q-mt-sm">{{ $t('component.make_cocktail_customizer.extra_label') }}</div>
      <div class="text-caption q-mb-xs" style="opacity: 0.85">{{ $t('component.make_cocktail_customizer.extra_hint') }}</div>
      <div
        v-for="additional in customisations.additionalIngredients"
        :key="additional.ingredient.id"
        class="row no-wrap items-center"
        style="min-height: 44px"
      >
        <div class="col ellipsis text-body2">{{ additional.ingredient.name }}</div>
        <q-btn
          flat
          round
          :icon="mdiMinus"
          :disable="additional.amount <= 0"
          :aria-label="'-10 ml ' + additional.ingredient.name"
          @click="changeAmount(additional, -10)"
        />
        <div class="text-body1 text-weight-bold text-center" :style="{ width: '64px', opacity: additional.amount ? 1 : 0.6 }">
          {{ additional.amount }} ml
        </div>
        <q-btn
          flat
          round
          :icon="mdiPlus"
          :aria-label="'+10 ml ' + additional.ingredient.name"
          @click="changeAmount(additional, 10)"
        />
      </div>
      <c-ingredient-selector
        v-if="addingIngredient"
        class="q-mt-xs"
        dense
        outlined
        autofocus
        for-consumption
        filter-manual-ingredients
        filter-ingredient-groups
        :dark="dark"
        :label="$t('component.make_cocktail_customizer.add_new_ingredient_headline')"
        @update:selected="onAddIngredient"
      />
      <q-btn
        v-else
        flat
        no-caps
        class="q-mt-xs"
        :icon="mdiPlus"
        :label="$t('component.make_cocktail_customizer.add_new_ingredient_btn_label')"
        @click="addingIngredient = true"
      />
    </div>
  </q-expansion-item>
</template>

<script>
import { mdiMinus, mdiPlus, mdiTune } from '@mdi/js'
import CIngredientSelector from '@/components/CIngredientSelector.vue'

/** Strength (boost) and extra amounts of ingredients. */
export default {
  name: 'CMakeCocktailDialogRecipeCustomiser',
  components: { CIngredientSelector },
  props: {
    customisations: {
      type: Object,
      required: true
    },
    disableBoosting: {
      type: Boolean,
      default: false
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
  emits: ['update:customisations'],
  setup () {
    return { mdiMinus, mdiPlus, mdiTune }
  },
  data: () => {
    return {
      addingIngredient: false,
      // follows the slider while it is dragged, sent on release
      boost: 100
    }
  },
  watch: {
    'customisations.boost': {
      immediate: true,
      handler (value) {
        this.boost = value
      }
    }
  },
  computed: {
    // what is changed, shown while folded
    summary () {
      const boost = this.customisations.boost !== 100
        ? [this.$t('component.make_cocktail_customizer.boost_label') + ' ' + this.formatBoost(this.customisations.boost)]
        : []
      return boost.concat(this.customisations.additionalIngredients
        .filter(x => x.amount > 0)
        .map(x => '+' + x.amount + ' ml ' + x.ingredient.name))
        .join(' · ')
    }
  },
  methods: {
    formatBoost (value) {
      return (value > 100 ? '+' : '') + (value - 100) + ' %'
    },
    emitUpdate (changes) {
      this.$emit('update:customisations', { ...this.customisations, ...changes })
    },
    changeAmount (additional, delta) {
      this.emitUpdate({
        additionalIngredients: this.customisations.additionalIngredients
          .map(x => x === additional ? { ...x, amount: x.amount + delta } : x)
      })
    },
    onAddIngredient (ingredient) {
      this.addingIngredient = false
      if (ingredient && !this.customisations.additionalIngredients.some(x => x.ingredient.id === ingredient.id)) {
        this.emitUpdate({
          additionalIngredients: [...this.customisations.additionalIngredients, { ingredient, amount: 0, manualAdd: true }]
        })
      }
    }
  }
}
</script>
