<template>
  <q-page
    padding
    class="page-content"
  >
    <h5>{{ $t('page.order_history.headline') }}</h5>
    <!-- the statistics only from the pump ingredient editor upward; for everyone else the history is the whole page -->
    <q-btn-toggle
      v-if="isPumpIngredientEditor"
      :model-value="$route.name"
      @update:model-value="name => $router.push({ name })"
      no-caps
      rounded
      unelevated
      toggle-color="primary"
      toggle-text-color="primary"
      class="bg-card-body text-card-body q-mb-md"
      :options="[
        { value: 'orderhistory', label: $t('page.order_history.tab_history') },
        { value: 'orderstatistics', label: $t('page.order_statistics.headline') }
      ]"
    />
    <router-view />
  </q-page>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'OrderHistoryLayout',
  watch: {
    // like the recipe lists: "Recipes" on the recipe details page leads back here (with the selected range)
    $route: {
      immediate: true,
      handler (route) {
        if (['orderhistory', 'orderstatistics'].includes(route.name)) {
          this.$store.commit('common/setLastRecipeListRoute', { name: route.name, query: { ...route.query } })
        }
      }
    }
  },
  computed: {
    ...mapGetters({
      isPumpIngredientEditor: 'auth/isPumpIngredientEditor'
    })
  }
}
</script>
