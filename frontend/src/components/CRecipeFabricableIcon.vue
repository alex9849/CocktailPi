<template>
  <div>
    <div v-if="asChip">
      <q-chip
        v-if="allIngredientsOnPump"
        color="green"
        outline
        square
        dense
      >
        {{ $t('component.recipe_fabricable_icon.fully_automatic') }}
      </q-chip>
      <q-chip
        v-else-if="allIngredientsOwned"
        color="warning"
        outline
        square
        dense
      >
        {{ $t('component.recipe_fabricable_icon.semi_automatic') }}
      </q-chip>
      <q-chip
        v-else
        color="negative"
        outline
        square
        dense
      >
        {{ $t('component.recipe_fabricable_icon.missing') }}
      </q-chip>
    </div>
    <div v-else class="row no-wrap items-center">
      <span class="text-caption q-mr-xs">
        {{ $t('component.recipe_fabricable_icon.' + (allIngredientsOnPump ? 'fully_automatic' : allIngredientsOwned ? 'semi_automatic' : 'missing')) }}
      </span>
      <q-icon
        v-if="allIngredientsOnPump"
        :name="mdiCheckBold"
        size="md"
        color="positive">
        <q-tooltip>
          {{ $t('component.recipe_fabricable_icon.fully_automatic_tooltip') }}
        </q-tooltip>
      </q-icon>
      <q-icon
        v-else-if="allIngredientsOwned"
        :name="mdiCheckBold"
        size="md"
        color="warning">
        <q-tooltip>
          {{ $t('component.recipe_fabricable_icon.semi_automatic_tooltip') }}
        </q-tooltip>
      </q-icon>
      <q-icon
        v-else
        :name="mdiClose"
        size="md"
        color="negative">
        <q-tooltip>
          {{ $t('component.recipe_fabricable_icon.missing_tooltip') }}
        </q-tooltip>
      </q-icon>
    </div>
  </div>
</template>

<script>
import { mdiAlert, mdiCheckBold, mdiClose } from '@mdi/js'

export default {
  name: 'CRecipeFabricableIcon',
  props: {
    ingredients: {
      type: Array,
      required: true
    },
    asChip: {
      type: Boolean,
      default: false
    }
  },
  created () {
    this.mdiCheckBold = mdiCheckBold
    this.mdiAlert = mdiAlert
    this.mdiClose = mdiClose
  },
  computed: {
    allIngredientsOwned () {
      for (const ingredient of this.ingredients) {
        if (!ingredient.inBar && !ingredient.onPump) {
          return false
        }
      }
      return true
    },
    allIngredientsOnPump () {
      for (const ingredient of this.ingredients) {
        if (!ingredient.onPump) {
          return false
        }
      }
      return true
    }
  }
}
</script>

<style scoped>

</style>
