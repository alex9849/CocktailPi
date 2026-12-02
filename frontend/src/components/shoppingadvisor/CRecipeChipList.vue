<template>
  <div class="sa-chips">
    <q-chip
      v-for="recipe in showAll || recipes.length <= limit + 1 ? recipes : recipes.slice(0, limit)"
      :key="recipe.id"
      dense
      square
      outline
      clickable
      class="text-card-item-group"
      @click="$router.push({ name: 'recipedetails', params: { id: recipe.id } })"
    >
      {{ recipe.name }}
    </q-chip>
    <q-btn
      v-if="!showAll && recipes.length > limit + 1"
      flat
      dense
      no-caps
      size="sm"
      :label="$t('page.shopping_advisor.show_all', { nr: recipes.length })"
      @click="showAll = true"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'

defineProps({
  // [{id, name}]
  recipes: { type: Array, required: true },
  limit: { type: Number, default: 12 }
})

const showAll = ref(false)
</script>
