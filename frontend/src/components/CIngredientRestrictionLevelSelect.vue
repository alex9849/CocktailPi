<template>
  <q-select
    outlined
    map-options
    emit-value
    :model-value="modelValue"
    :options="options"
    :display-value="modelValue == null ? noneLabel : undefined"
    @update:model-value="$emit('update:modelValue', $event)"
  />
</template>

<script>
import { mapActions, mapGetters } from 'vuex'

export default {
  name: 'CIngredientRestrictionLevelSelect',
  props: {
    modelValue: {
      type: Number,
      default: null
    },
    // the option for no level (null)
    noneLabel: {
      type: String,
      required: true
    },
    exclude: {
      type: Number,
      default: null
    }
  },
  emits: ['update:modelValue'],
  created () {
    this.fetchRestrictionLevels()
  },
  methods: {
    ...mapActions({
      fetchRestrictionLevels: 'ingredientRestrictionLevel/fetchRestrictionLevels'
    })
  },
  computed: {
    ...mapGetters({
      restrictionLevels: 'ingredientRestrictionLevel/getRestrictionLevels'
    }),
    options () {
      return [{ value: null, label: this.noneLabel }, ...this.restrictionLevels
        .filter(level => level.id !== this.exclude)
        .map(level => ({ value: level.id, label: level.name }))]
    }
  }
}
</script>
