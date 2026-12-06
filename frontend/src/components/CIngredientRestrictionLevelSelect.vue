<template>
  <q-select
    outlined
    map-options
    emit-value
    :model-value="modelValue"
    :options="options"
    :display-value="modelValue == null ? $t('component.ingredient_restriction_level_mgmt.public') : undefined"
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
        .map(level => ({ value: level.id, label: level.name ?? this.$t('component.ingredient_restriction_level_mgmt.public') }))
    }
  }
}
</script>
