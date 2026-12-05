<template>
  <q-select
    outlined
    :dark="dark"
    :disable="disable || loading || failed"
    :loading="loading"
    :model-value="modelValue ?? 0"
    :options="options"
    :label="$t('ingredient_access.label')"
    :hint="$t('ingredient_access.' + (ingredient ? 'ingredient_hint' : 'user_hint'))"
    map-options
    emit-value
    @update:model-value="$emit('update:modelValue', $event)"
  />
</template>

<script>
import IngredientAccessService from '@/services/ingredient-access.service.js'

export default {
  name: 'CIngredientAccessSelect',
  props: {
    modelValue: Number,
    ingredient: Boolean,
    dark: Boolean,
    disable: Boolean
  },
  emits: ['update:modelValue'],
  data () {
    return { tiers: [], loading: true, failed: false }
  },
  computed: {
    accessRevision () {
      return this.$store.getters['common/getIngredientAccessRevision']
    },
    options () {
      return [{ value: 0, label: this.$t('ingredient_access.unrestricted') },
        ...this.tiers.map(tier => ({ value: tier.id, label: tier.name }))]
    }
  },
  watch: {
    accessRevision () {
      this.loadTiers()
    }
  },
  mounted () {
    this.loadTiers()
  },
  methods: {
    async loadTiers () {
      this.loading = true
      this.failed = false
      try {
        this.tiers = await IngredientAccessService.list()
      } catch {
        this.failed = true
        this.$q.notify({ type: 'negative', message: this.$t('ingredient_access.load_error') })
      } finally {
        this.loading = false
      }
    }
  }
}
</script>
