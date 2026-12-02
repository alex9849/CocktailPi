<template>
  <q-page class="page-content" padding>
    <h5>{{ $t('page.shopping_advisor.headline') }}</h5>
    <q-card flat bordered class="bg-card-item-group text-card-item-group q-mb-md overflow-hidden" :dark="colors.cardItemGroupDark">
      <q-btn-toggle
        :model-value="state.mode"
        @update:model-value="store.commit('shoppingAdvisor/update', { mode: $event })"
        :options="modes"
        spread
        no-caps
        unelevated
        :stack="$q.screen.xs"
        class="sa-modes"
        color="card-item-group"
        text-color="card-item-group"
        toggle-color="primary"
        toggle-text-color="primary"
      />
    </q-card>
    <div v-if="!state.recipes" class="row justify-center q-pa-xl">
      <q-spinner color="info" size="40px" />
    </div>
    <q-card v-else-if="state.recipes.length === 0" bordered class="bg-card-body text-card-body" :dark="colors.cardBodyDark">
      <q-card-section class="text-center text-subtitle1 q-pa-lg">{{ $t('page.shopping_advisor.no_recipes') }}</q-card-section>
    </q-card>
    <c-advisor-shopping v-else-if="state.mode === 'shopping'" />
    <c-advisor-pump-plan v-else-if="state.mode === 'pumps'" />
    <c-advisor-analysis v-else />
  </q-page>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useStore } from 'vuex'
import { useQuasar } from 'quasar'
import { mdiCartOutline, mdiPump, mdiFormatListChecks } from '@mdi/js'
import CAdvisorShopping from '@/components/shoppingadvisor/CAdvisorShopping.vue'
import CAdvisorPumpPlan from '@/components/shoppingadvisor/CAdvisorPumpPlan.vue'
import CAdvisorAnalysis from '@/components/shoppingadvisor/CAdvisorAnalysis.vue'
import ShoppingAdvisorService from '@/services/shoppingadvisor.service.js'
import CollectionService from '@/services/collection.service.js'

const { t } = useI18n()
const store = useStore()
const $q = useQuasar()
const state = computed(() => store.state.shoppingAdvisor)
const colors = computed(() => store.getters['appearance/getNormalColors'])

const icons = { shopping: mdiCartOutline, pumps: mdiPump, analysis: mdiFormatListChecks }
// phones: short labels
const modes = computed(() => Object.entries(icons).map(([value, icon]) => ({
  value,
  icon,
  attrs: { 'data-test': 'mode-' + value },
  label: t('page.shopping_advisor.mode_' + value + ($q.screen.lt.sm ? '_short' : ''))
})))

// "Recipes" in the breadcrumb of a recipe opened from here leads back to the advisor (its state is in the store)
onMounted(() => store.commit('common/setLastRecipeListRoute', { name: 'shoppingadvisor' }))

// always refreshed: recipes may have changed
Promise.all([ShoppingAdvisorService.getRecipes(), CollectionService.getCollections()])
  .then(([recipes, collections]) => store.commit('shoppingAdvisor/update', { recipes, collections }))
</script>

<style scoped>
.sa-modes :deep(.q-btn) {
  min-height: 48px;
}
</style>
