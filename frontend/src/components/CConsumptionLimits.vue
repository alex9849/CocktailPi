<template>
  <q-card flat bordered class="bg-card-item-group text-card-item-group">
    <q-card-section class="q-gutter-y-md">
      <div class="text-h6">{{ $t('page.user_editor.limits.title') }}</div>
      <div class="text-caption">{{ $t('page.user_editor.limits.hint') }}</div>
      <q-banner v-if="loadFailed" rounded dense class="bg-negative text-white">
        {{ $t('page.user_editor.limits.load_error') }}
      </q-banner>
      <div v-for="(limit, index) in modelValue" :key="index">
        <div class="row q-col-gutter-sm items-start">
          <q-select
            class="col-12 col-sm-4"
            outlined
            :dark="dark"
            :disable="disable || loading || loadFailed"
            :loading="loading"
            :model-value="limit.ingredientId"
            @update:model-value="update(index, { ingredientId: $event })"
            use-input
            input-debounce="0"
            @filter="filterIngredients"
            :options="filteredIngredients"
            option-label="name"
            option-value="id"
            map-options
            emit-value
            :label="$t('page.user_editor.limits.ingredient')"
            :rules="[v => !!v]"
            hide-bottom-space
          />
          <q-input
            class="col-6 col-sm-2"
            outlined
            :dark="dark"
            :disable="disable"
            type="number"
            :min="limit.displayUnit === 'oz' ? 0.04 : 1"
            :step="limit.displayUnit === 'oz' ? 0.01 : 1"
            :model-value="limit.displayUnit === 'oz' ? (limit.displayAmount ?? Number((limit.amountMl / 29.5735295625).toFixed(2))) : limit.amountMl"
            @update:model-value="setAmount(index, $event)"
            :label="$t('page.user_editor.limits.amount')"
            :rules="[() => Number.isSafeInteger(limit.amountMl) && limit.amountMl > 0 && limit.amountMl <= 2147483647]"
            hide-bottom-space
          />
          <q-select
            class="col-6 col-sm-2"
            outlined
            :dark="dark"
            :disable="disable"
            :model-value="limit.displayUnit || 'ml'"
            @update:model-value="update(index, { displayUnit: $event, displayAmount: undefined })"
            :options="[{ label: 'ml', value: 'ml' }, { label: 'US fl oz', value: 'oz' }]"
            emit-value
            map-options
          />
          <q-select
            class="col-6 col-sm-3"
            outlined
            :dark="dark"
            :disable="disable"
            :model-value="limit.period"
            @update:model-value="update(index, { period: $event })"
            :options="periods"
            emit-value
            map-options
            :label="$t('page.user_editor.limits.period')"
          />
          <div class="col-12 col-sm-1">
            <q-btn flat round color="negative" :icon="mdiDelete" :disable="disable"
                   :aria-label="$t('page.user_editor.limits.remove')" @click="remove(index)"/>
          </div>
        </div>
      </div>
      <q-btn unelevated no-caps color="positive" :icon="mdiPlus"
             :disable="disable || loading || loadFailed"
             :label="$t('page.user_editor.limits.add')" @click="add"/>
    </q-card-section>
  </q-card>
</template>

<script>
import IngredientService from '@/services/ingredient.service.js'
import { mdiDelete, mdiPlus } from '@mdi/js'

export default {
  name: 'CConsumptionLimits',
  props: {
    modelValue: { type: Array, default: () => [] },
    dark: Boolean,
    disable: Boolean
  },
  emits: ['update:modelValue'],
  setup () {
    return { mdiDelete, mdiPlus }
  },
  data () {
    return { ingredients: [], filteredIngredients: [], loading: true, loadFailed: false }
  },
  computed: {
    periods () {
      return ['DAILY', 'WEEKLY', 'MONTHLY'].map(value => ({
        value,
        label: this.$t('page.user_editor.limits.' + value.toLowerCase())
      }))
    }
  },
  async mounted () {
    try {
      this.ingredients = (await IngredientService.getIngredients())
        .filter(i => i.type === 'group' || i.type === 'automated' || i.unit === 'ml')
        .sort((a, b) => a.name.localeCompare(b.name))
      this.filteredIngredients = this.ingredients
    } catch {
      this.loadFailed = true
    } finally {
      this.loading = false
    }
  },
  methods: {
    filterIngredients (value, update) {
      update(() => {
        const search = value.toLowerCase()
        this.filteredIngredients = this.ingredients.filter(
          ingredient => ingredient.name.toLowerCase().includes(search)
        )
      })
    },
    update (index, changes) {
      this.$emit('update:modelValue', this.modelValue.map((limit, i) => i === index ? { ...limit, ...changes } : limit))
    },
    setAmount (index, value) {
      const amount = Number(value)
      const oz = this.modelValue[index].displayUnit === 'oz'
      this.update(index, { amountMl: oz ? Math.floor(amount * 29.5735295625) : amount, displayAmount: value })
    },
    add () {
      this.$emit('update:modelValue', [...this.modelValue, { ingredientId: null, amountMl: null, period: 'DAILY' }])
    },
    remove (index) {
      this.$emit('update:modelValue', this.modelValue.filter((_, i) => i !== index))
    }
  }
}
</script>
