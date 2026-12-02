<template>
  <!-- like the settings pages: a body card per group, the content on item group surfaces;
       more space between the groups (selection | result | details) than inside a group -->
  <q-card bordered class="bg-card-body text-card-body q-mb-lg" :dark="colors.cardBodyDark" data-test="selection">
    <q-expansion-item :dark="colors.cardBodyDark" v-model="selectionOpen">
      <template v-slot:header>
        <q-item-section class="text-subtitle1" data-test="selection-count">
          {{ state.selectedIds.length === 0
            ? $t('page.shopping_advisor.selection.headline')
            : $t('page.shopping_advisor.selection.selected', { selected: state.selectedIds.length, total: state.recipes.length }) }}
        </q-item-section>
        <q-item-section v-if="!selectionOpen" side class="text-card-body">{{ $t('page.shopping_advisor.selection.change') }}</q-item-section>
      </template>
      <q-card-section class="q-pt-none">
        <q-card flat bordered class="bg-card-item-group text-card-item-group q-mb-md" :dark="colors.cardItemGroupDark">
          <q-card-section>
            <q-input
              class="q-mb-md"
              :model-value="filter.search"
              @update:model-value="setFilter({ search: $event || '' })"
              :dark="colors.cardItemGroupDark"
              color="card-item-group"
              outlined
              dense
              clearable
              debounce="200"
              :label="$t('page.shopping_advisor.selection.search_label')"
            >
              <template v-slot:prepend>
                <q-icon :name="mdiMagnify" />
              </template>
            </q-input>
            <div class="row q-col-gutter-md q-mb-md">
              <div v-for="select in filterSelects" :key="select.key" class="col-12 col-sm-6">
                <q-select
                  :model-value="filter[select.key]"
                  @update:model-value="setFilter({ [select.key]: $event })"
                  :dark="colors.cardItemGroupDark"
                  color="card-item-group"
                  :options="select.items.map(i => ({ label: i.name, value: i.id }))"
                  :label="select.label"
                  emit-value
                  map-options
                  outlined
                  dense
                  clearable
                />
              </div>
            </div>
            <div class="row justify-end q-gutter-sm">
              <q-btn
                outline
                no-caps
                dense
                class="q-px-sm"
                :icon="mdiCheckboxMultipleBlankOutline"
                :label="$t('page.shopping_advisor.selection.deselect_filtered')"
                :disable="state.selectedIds.length === 0"
                @click="select(state.selectedIds.filter(id => !filteredRecipes.some(r => r.id === id)))"
              />
              <q-btn
                outline
                no-caps
                dense
                class="q-px-sm"
                :icon="mdiCheckboxMultipleMarkedOutline"
                :label="$t('page.shopping_advisor.selection.select_filtered', { nr: filteredRecipes.length })"
                :disable="filteredRecipes.length === 0"
                @click="select([...new Set([...state.selectedIds, ...filteredRecipes.map(r => r.id)])]); selectionOpen = false"
              />
            </div>
          </q-card-section>
        </q-card>
        <q-card flat bordered class="bg-card-item-group text-card-item-group overflow-hidden" :dark="colors.cardItemGroupDark">
          <q-virtual-scroll
            :items="filteredRecipes"
            :style="{ height: $q.screen.lt.md ? '240px' : '320px' }"
            separator
            v-slot="{ item }"
          >
            <q-item :key="item.id" tag="label" dense clickable v-ripple :dark="colors.cardItemGroupDark">
              <q-item-section side>
                <q-checkbox
                  color="card-item-group"
                  :dark="colors.cardItemGroupDark"
                  :model-value="selected.has(item.id)"
                  @update:model-value="select($event ? [...state.selectedIds, item.id] : state.selectedIds.filter(id => id !== item.id))"
                  dense
                />
              </q-item-section>
              <q-item-section class="ellipsis">{{ item.name }}</q-item-section>
            </q-item>
          </q-virtual-scroll>
        </q-card>
      </q-card-section>
    </q-expansion-item>
  </q-card>

  <div class="relative-position" style="min-height: 120px" data-test="analysis-result">
    <q-card v-if="state.selectedIds.length === 0" bordered class="bg-card-body text-card-body" :dark="colors.cardBodyDark" data-test="analysis-empty">
      <q-card-section>{{ $t('page.shopping_advisor.analysis.empty') }}</q-card-section>
    </q-card>
    <template v-else-if="analysis">
      <q-card bordered class="bg-card-body text-card-body q-pa-md" :dark="colors.cardBodyDark">
        <div data-test="summary">
          <i18n-t
            :keypath="missing.length === 0 ? 'page.shopping_advisor.analysis.title_all' : 'page.shopping_advisor.analysis.title'"
            tag="div"
            class="text-subtitle1"
            scope="global"
          >
            <template v-slot:missing><b>{{ missing.length }}</b></template>
            <template v-slot:total>{{ analysis.recipeCount }}</template>
          </i18n-t>
          <div class="text-caption" style="opacity: 0.85">
            {{ $t('page.shopping_advisor.analysis.caption', { automatic: byStatus.ON_PUMP.length, withBar: byStatus.IN_BAR.length }) }}
          </div>
        </div>

        <!-- one card per recipe that can't be made yet -->
        <div v-if="missing.length > 0" class="row q-col-gutter-sm q-mt-none" data-test="missing-recipes">
          <div v-for="recipe in showAllMissing || missing.length <= 10 ? missing : missing.slice(0, 9)" :key="recipe.id" class="col-12 col-sm-6 col-md-4">
            <q-card flat bordered class="bg-card-item-group text-card-item-group full-height overflow-hidden" :dark="colors.cardItemGroupDark">
              <q-item clickable :to="{ name: 'recipedetails', params: { id: recipe.id } }" :dark="colors.cardItemGroupDark" class="q-pa-md full-height items-start">
                <q-item-section class="justify-start">
                  <div class="text-subtitle1 text-weight-medium" style="line-height: 1.3">{{ recipe.name }}</div>
                  <div class="text-caption" style="opacity: 0.85">
                    {{ $t('page.shopping_advisor.analysis.missing', { ingredients: recipe.missingIngredientIds.map(id => names[id]).join(', ') }) }}
                  </div>
                </q-item-section>
                <q-item-section side top class="text-card-item-group">
                  <q-icon :name="mdiChevronRight" size="sm" style="opacity: 0.7" />
                </q-item-section>
              </q-item>
            </q-card>
          </div>
        </div>
        <div v-if="!showAllMissing && missing.length > 10" class="row justify-end q-mt-md">
          <q-btn
            outline
            dense
            no-caps
            class="q-px-sm"
            :label="$t('page.shopping_advisor.show_all', { nr: missing.length })"
            @click="showAllMissing = true"
          />
        </div>
      </q-card>

      <q-card bordered class="bg-card-body text-card-body q-pa-md q-mt-lg" :dark="colors.cardBodyDark" data-test="analysis-details">
        <q-card flat bordered class="bg-card-item-group text-card-item-group overflow-hidden" :dark="colors.cardItemGroupDark">
          <q-list separator :dark="colors.cardItemGroupDark">
            <q-expansion-item v-if="byStatus.ON_PUMP.length + byStatus.IN_BAR.length > 0" :dark="colors.cardItemGroupDark">
              <template v-slot:header>
                <q-item-section>{{ $t('page.shopping_advisor.analysis.makeable_headline') }}</q-item-section>
                <q-item-section side class="text-card-item-group">{{ byStatus.ON_PUMP.length + byStatus.IN_BAR.length }}</q-item-section>
              </template>
              <q-card-section class="q-pt-none">
                <template v-for="group in makeableGroups" :key="group.status">
                  <div v-if="byStatus[group.status].length > 0" class="q-mb-md">
                    <div class="row items-center no-wrap q-gutter-x-sm q-mb-sm">
                      <q-avatar size="20px" font-size="0.7em" :color="statusColors[group.status]" :text-color="statusTextColors[group.status]" :icon="group.icon" />
                      <span class="text-weight-medium">{{ group.label }}</span>
                      <span>{{ byStatus[group.status].length }}</span>
                    </div>
                    <c-recipe-chip-list :recipes="byStatus[group.status]" :limit="20" />
                  </div>
                </template>
              </q-card-section>
            </q-expansion-item>

            <q-expansion-item :dark="colors.cardItemGroupDark" data-test="ingredient-list">
              <template v-slot:header>
                <q-item-section>{{ $t('page.shopping_advisor.analysis.ingredients_headline') }}</q-item-section>
                <q-item-section side class="text-card-item-group">{{ analysis.ingredients.length }}</q-item-section>
              </template>
              <div class="q-px-md q-pb-sm">
                <q-btn-toggle
                  :model-value="state.statusFilter"
                  @update:model-value="store.commit('shoppingAdvisor/update', { statusFilter: $event })"
                  no-caps
                  unelevated
                  color="card-item-group"
                  text-color="card-item-group"
                  toggle-color="primary"
                  toggle-text-color="primary"
                  style="border: 1px solid currentColor"
                  :options="['all', 'MISSING', 'available'].map(value => ({ value, label: $t('page.shopping_advisor.analysis.filter_' + value.toLowerCase()) }))"
                />
              </div>
              <template v-for="pumpable in [true, false]" :key="pumpable">
                <template v-if="filteredIngredients.some(i => i.pumpable === pumpable)">
                  <div class="q-px-md q-pt-sm q-pb-xs text-caption text-weight-medium row items-center q-gutter-x-sm">
                    <q-icon :name="pumpable ? mdiPump : mdiHandBackRight" size="16px" />
                    <span>{{ $t(pumpable ? 'page.shopping_advisor.pumpable' : 'page.shopping_advisor.by_hand') }}</span>
                  </div>
                  <q-list separator :dark="colors.cardItemGroupDark">
                    <q-expansion-item
                      v-for="ingredient in filteredIngredients.filter(i => i.pumpable === pumpable)"
                      :key="ingredient.id"
                      dense
                      :dark="colors.cardItemGroupDark"
                    >
                      <template v-slot:header>
                        <q-item-section>
                          <q-item-label>{{ ingredient.name }}</q-item-label>
                          <q-item-label caption class="text-card-item-group" style="opacity: 0.85">
                            {{ (ingredient.type === 'GROUP' ? $t('page.shopping_advisor.group') + ' · ' : '') +
                              $t('page.shopping_advisor.analysis.used_in', { nr: ingredient.recipeIds.length }, ingredient.recipeIds.length) }}
                          </q-item-label>
                        </q-item-section>
                        <q-item-section side>
                          <q-chip dense square :ripple="false" :color="statusColors[ingredient.status]" :text-color="statusTextColors[ingredient.status]" class="q-ma-none">
                            {{ $t('page.shopping_advisor.status.' + ingredient.status.toLowerCase()) }}
                          </q-chip>
                        </q-item-section>
                      </template>
                      <div class="q-px-md q-py-sm">
                        <div v-if="ingredient.type === 'GROUP'" class="sa-chips q-mb-sm">
                          <q-chip v-for="option in ingredient.options" :key="option.id" dense square :ripple="false" :color="statusColors[option.status]" :text-color="statusTextColors[option.status]">
                            {{ option.name }}
                          </q-chip>
                        </div>
                        <c-recipe-chip-list :recipes="ingredient.recipeIds.map(id => ({ id, name: recipeNames[id] }))" />
                      </div>
                    </q-expansion-item>
                  </q-list>
                </template>
              </template>
            </q-expansion-item>

            <q-expansion-item :dark="colors.cardItemGroupDark" data-test="pumps-needed">
              <template v-slot:header>
                <q-item-section>
                  <q-item-label>
                    {{ analysis.automatableCount > 0
                      ? $t('page.shopping_advisor.analysis.pumps_line', { pumps: analysis.pumpsNeeded.length }, analysis.pumpsNeeded.length)
                      : $t('page.shopping_advisor.analysis.pumps_none_automatable') }}
                  </q-item-label>
                  <q-item-label v-if="analysis.automatableCount > 0" caption class="text-card-item-group" style="opacity: 0.85">
                    {{ $t('page.shopping_advisor.analysis.pumps_caption', {
                      recipes: analysis.automatableCount,
                      connected: analysis.pumpsNeeded.filter(i => i.status === 'ON_PUMP').length,
                      total: store.getters['pumpLayout/getLayout'].length
                    }) }}
                  </q-item-label>
                </q-item-section>
              </template>
              <div class="sa-chips q-px-md q-py-sm">
                <q-chip v-for="ingredient in analysis.pumpsNeeded" :key="ingredient.id" dense square :ripple="false" :color="statusColors[ingredient.status]" :text-color="statusTextColors[ingredient.status]">
                  {{ ingredient.name }}
                </q-chip>
              </div>
            </q-expansion-item>
          </q-list>
        </q-card>
      </q-card>
    </template>
    <q-inner-loading :showing="loading" color="card-body" :dark="colors.cardBodyDark" />
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { useStore } from 'vuex'
import {
  mdiMagnify, mdiCheckboxMultipleMarkedOutline, mdiCheckboxMultipleBlankOutline, mdiPump, mdiHandBackRight,
  mdiCheckCircle, mdiGlassCocktail, mdiChevronRight
} from '@mdi/js'
import CRecipeChipList from '@/components/shoppingadvisor/CRecipeChipList.vue'
import ShoppingAdvisorService from '@/services/shoppingadvisor.service.js'
import { useAdvisorResult } from '@/components/shoppingadvisor/useAdvisorResult.js'

const { t } = useI18n()
const store = useStore()
const state = computed(() => store.state.shoppingAdvisor)
const colors = computed(() => store.getters['appearance/getNormalColors'])
const statusColors = { ON_PUMP: 'positive', IN_BAR: 'warning', MISSING: 'negative' }
const statusTextColors = { ON_PUMP: 'white', IN_BAR: 'black', MISSING: 'white' }

const selectionOpen = ref(state.value.selectedIds.length === 0)
const showAllMissing = ref(false)

function select (selectedIds) {
  store.commit('shoppingAdvisor/update', { selectedIds })
}

// --- selection

const filter = computed(() => state.value.selectionFilter)
const selected = computed(() => new Set(state.value.selectedIds))

function setFilter (values) {
  store.commit('shoppingAdvisor/update', { selectionFilter: { ...filter.value, ...values } })
}

const filterSelects = computed(() => [
  { key: 'categoryId', label: t('page.shopping_advisor.selection.category_label'), items: store.getters['category/getCategories'] },
  { key: 'collectionId', label: t('page.shopping_advisor.selection.collection_label'), items: state.value.collections }
])

function normalize (text) {
  return text.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase()
}

const filteredRecipes = computed(() => state.value.recipes.filter(r =>
  normalize(r.name).includes(normalize(filter.value.search)) &&
  (filter.value.categoryId === null || r.categoryIds.includes(filter.value.categoryId)) &&
  (filter.value.collectionId === null || r.collectionIds.includes(filter.value.collectionId))))

// --- analysis

const { result: analysis, loading } = useAdvisorResult('analysis',
  computed(() => state.value.selectedIds.length === 0
    ? null
    : { ids: [...state.value.selectedIds].sort((a, b) => a - b), revision: state.value.revision }),
  request => ShoppingAdvisorService.analyse(request.ids))

const recipeNames = computed(() => Object.fromEntries(state.value.recipes.map(r => [r.id, r.name])))
const names = computed(() => Object.fromEntries(analysis.value.ingredients.map(i => [i.id, i.name])))
const byStatus = computed(() => Object.fromEntries(Object.keys(statusColors)
  .map(status => [status, analysis.value.recipes.filter(r => r.status === status)])))
const missing = computed(() => byStatus.value.MISSING)

const makeableGroups = computed(() => [
  { status: 'ON_PUMP', icon: mdiCheckCircle, label: t('page.shopping_advisor.analysis.recipes_automatic') },
  { status: 'IN_BAR', icon: mdiGlassCocktail, label: t('page.shopping_advisor.analysis.recipes_with_bar') }
])

const filteredIngredients = computed(() => analysis.value.ingredients.filter(i =>
  state.value.statusFilter === 'all' || (i.status === 'MISSING') === (state.value.statusFilter === 'MISSING')))
</script>
