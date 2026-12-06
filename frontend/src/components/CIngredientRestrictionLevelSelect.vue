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
import IngredientRestrictionLevelService from '@/services/ingredient-restriction-level.service.js'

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
    }
  },
  emits: ['update:modelValue'],
  data () {
    return {
      // starts with the entry for no level (id null)
      restrictionLevels: []
    }
  },
  created () {
    IngredientRestrictionLevelService.getAllRestrictionLevels()
      .then(restrictionLevels => {
        this.restrictionLevels = restrictionLevels
      })
  },
  computed: {
    options () {
      return this.restrictionLevels
        .map(level => ({ value: level.id, label: level.name ?? this.noneLabel }))
    }
  }
}
</script>
