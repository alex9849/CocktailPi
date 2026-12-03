<template>
  <q-card
    class="row items-center bg-transparent justify-start"
    flat
    bordered
  >
    <div class="col-shrink">
      <p class="q-px-sm" :style="{ color: labelColor }">
        {{ $t('component.recipe_search_filter_card.fabricable_box.headline') }}
      </p>
    </div>
    <div class="col-grow">
      <div class="row">
        <q-radio
          v-for="option in options"
          :key="option.val"
          :dark="color.cardItemGroupDark"
          :disable="disable"
          :label="$t('component.recipe_search_filter_card.fabricable_box.' + option.label)"
          :model-value="modelValue"
          @update:model-value="$emit('update:modelValue', $event)"
          :val="option.val"
          class="col-12 col-sm-4"
        />
      </div>
    </div>
  </q-card>
</template>

<script>
import { mapGetters } from 'vuex'
import { complementColor } from '@/mixins/utils.js'

/** "Fabricable:" with its three choices, in the recipe search and in the default filter settings. */
export default {
  name: 'CFabricableFilter',
  props: {
    modelValue: {
      type: String,
      default: ''
    },
    disable: Boolean
  },
  emits: ['update:modelValue'],
  created () {
    this.options = [
      { val: '', label: 'show_all' },
      { val: 'manual', label: 'fabricable_owned' },
      { val: 'auto', label: 'fabricable_auto' }
    ]
  },
  computed: {
    ...mapGetters({
      color: 'appearance/getNormalColors'
    }),
    labelColor () {
      return complementColor(this.color.cardItemGroup, 70)
    }
  }
}
</script>
