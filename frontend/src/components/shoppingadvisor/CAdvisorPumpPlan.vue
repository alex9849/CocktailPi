<template>
  <q-card v-if="maxFreePumps === 0" bordered class="bg-card-body text-card-body" :dark="colors.cardBodyDark" data-test="pump-empty">
    <q-card-section>
      <div>{{ $t('page.shopping_advisor.pumps.all_in_use', { total: pumpCount }, pumpCount) }}</div>
      <q-btn v-if="isAdmin" class="q-mt-sm" outline no-caps :icon="mdiPencilOutline" :label="$t('page.shopping_advisor.pumps.pump_mgmt_btn')" :to="{ name: 'pumpmanagement' }" />
    </q-card-section>
  </q-card>
  <template v-else>
    <!-- like the settings pages: a body card per group, the content on item group surfaces;
         more space between the groups (settings | plan | all recipes) than inside a group -->
    <q-card bordered class="bg-card-body text-card-body q-pa-md q-mb-lg" :dark="colors.cardBodyDark" data-test="pump-settings">
      <div class="row q-col-gutter-md">
        <div class="col-12 col-sm-6">
          <q-card flat bordered class="bg-card-item-group text-card-item-group full-height column justify-center" :dark="colors.cardItemGroupDark">
            <q-card-section>
              <c-advisor-scope-select />
            </q-card-section>
          </q-card>
        </div>
        <div class="col-12 col-sm-6">
          <q-card flat bordered class="bg-card-item-group text-card-item-group full-height" :dark="colors.cardItemGroupDark">
            <q-card-section class="q-pt-sm" :class="{ 'q-pb-lg': maxFreePumps > 1 }">
              <div class="row justify-between items-baseline text-subtitle2">
                {{ $t('page.shopping_advisor.pumps.free_label', { free: maxFreePumps, total: pumpCount }) }}
                <span v-if="maxFreePumps === 1" class="text-h6 text-weight-bold">1</span>
              </div>
              <q-slider
                v-if="maxFreePumps > 1"
                :model-value="freePumps"
                @update:model-value="update({ freePumps: $event })"
                :min="1"
                :max="maxFreePumps"
                :dark="colors.cardItemGroupDark"
                color="orange"
                label
                :label-always="!connect.show"
                switch-label-side
                track-size="10px"
                thumb-size="25px"
                thumb-color="card-item-group"
                snap
                markers
                class="q-px-sm sa-slider"
                data-test="free-pumps"
              />
            </q-card-section>
          </q-card>
        </div>
        <div class="col-12">
          <q-card flat bordered class="bg-card-item-group text-card-item-group" :dark="colors.cardItemGroupDark">
            <q-checkbox
              :model-value="state.onlyOwned"
              @update:model-value="update({ onlyOwned: $event })"
              :dark="colors.cardItemGroupDark"
              color="card-item-group"
              :label="$t('page.shopping_advisor.pumps.only_owned_label')"
              data-test="only-owned"
            />
          </q-card>
        </div>
      </div>
    </q-card>

    <div class="relative-position" style="min-height: 120px" data-test="pump-result">
      <q-card v-if="result && result.recipeCount === 0" bordered class="bg-card-body text-card-body" :dark="colors.cardBodyDark">
        <q-card-section>{{ $t('page.shopping_advisor.empty_scope') }}</q-card-section>
      </q-card>
      <template v-else-if="result">
        <q-card bordered class="bg-card-body text-card-body q-pa-md" :dark="colors.cardBodyDark">
          <div class="row items-center no-wrap q-gutter-x-sm" data-test="summary">
            <div class="col">
              <div class="text-subtitle1">
                <span v-if="result.suggestion.length === 0" data-test="nothing-to-connect">
                  {{ $t(state.onlyOwned ? 'page.shopping_advisor.pumps.nothing_owned' : 'page.shopping_advisor.pumps.nothing') }}
                </span>
                <template v-else>
                  <i18n-t
                    tag="span"
                    scope="global"
                    :keypath="result.suggestion.length === 1 ? 'page.shopping_advisor.pumps.title_one' : 'page.shopping_advisor.pumps.title'"
                    :plural="gain"
                  >
                    <template v-slot:count>{{ result.suggestion.length }}</template>
                    <template v-slot:gain><b data-test="gain">{{ gain }}</b></template>
                  </i18n-t>
                  <span v-if="newlyPossible > 0" data-test="newly-possible">,
                    {{ $t('page.shopping_advisor.pumps.new_suffix', { nr: newlyPossible }, newlyPossible) }}</span>
                </template>
              </div>
              <div class="text-caption" style="opacity: 0.85">
                {{ $t('page.shopping_advisor.pumps.caption', { after: result.makeableAfter, total: result.recipeCount, before: result.makeableBefore }) }}
              </div>
              <!-- visible text: on the touchscreen of the machine nobody sees a tooltip -->
              <div v-if="result.optimal && result.suggestion.length > 0" class="text-caption row items-center no-wrap" style="opacity: 0.85" data-test="optimal">
                <q-icon :name="mdiCheckDecagram" size="16px" class="q-mr-xs" />{{ $t('page.shopping_advisor.optimal') }}
              </div>
            </div>
            <q-btn v-if="isAdmin" outline dense no-caps class="q-px-sm" :icon="mdiPencilOutline" :label="$t('page.shopping_advisor.pumps.pump_mgmt_btn')" :to="{ name: 'pumpmanagement' }" />
          </div>

          <!-- one card per free pump -->
          <div v-if="result.suggestion.length > 0" class="row q-col-gutter-md q-mt-none" data-test="suggestion">
            <div v-for="(ingredient, index) in result.suggestion" :key="ingredient.id" class="col-12 col-sm-6 col-md-4">
              <q-card flat bordered class="bg-card-item-group text-card-item-group full-height column no-wrap" :dark="colors.cardItemGroupDark" :data-test="'suggestion-' + ingredient.id">
                <q-card-section class="q-pb-sm">
                  <div class="text-caption q-mb-sm" style="opacity: 0.85">{{ $t('page.shopping_advisor.pumps.free_pump', { nr: index + 1 }) }}</div>
                  <div class="row items-start no-wrap q-gutter-x-sm q-mb-sm">
                    <div class="col">
                      <div class="text-subtitle1 text-weight-medium" style="line-height: 1.3">{{ ingredient.group ? ingredient.group.name : ingredient.name }}</div>
                      <div class="text-caption" style="opacity: 0.85">{{ caption(ingredient) }}</div>
                    </div>
                    <q-chip dense square :ripple="false" :color="ingredient.source === 'BUY' ? 'negative' : 'warning'" :text-color="ingredient.source === 'BUY' ? 'white' : 'black'" class="q-ma-none">
                      {{ $t(ingredient.source === 'BUY' ? 'page.shopping_advisor.pumps.source_buy' : 'page.shopping_advisor.pumps.source_in_bar') }}
                    </q-chip>
                  </div>
                  <c-recipe-chip-list :recipes="ingredient.recipes" :limit="6" />
                </q-card-section>
                <q-card-actions align="right" class="q-pt-none q-px-md q-pb-sm" style="margin-top: auto">
                  <q-btn
                    unelevated
                    dense
                    no-caps
                    color="positive"
                    class="q-px-sm"
                    :icon="mdiPump"
                    :label="$t('page.shopping_advisor.pumps.connect_btn')"
                    :disable="loading"
                    data-test="connect"
                    @click="connect = { show: true, ingredient, index }"
                  />
                </q-card-actions>
              </q-card>
            </div>
          </div>
          <div v-if="result.suggestion.length > 0" class="text-caption q-pt-md q-gutter-y-sm" style="opacity: 0.85">
            <div v-if="!state.onlyOwned && result.suggestion.every(s => s.source !== 'BUY')">{{ $t('page.shopping_advisor.pumps.buying_no_better') }}</div>
            <div v-if="result.freePumpsLeft > 0" data-test="free-pumps-left">
              {{ $t('page.shopping_advisor.pumps.free_left', { nr: result.freePumpsLeft }, result.freePumpsLeft) }}
            </div>
            <div>{{ $t('page.shopping_advisor.pumps.rule') }}</div>
          </div>
        </q-card>

        <!-- what happens to every recipe of the selection -->
        <q-card bordered class="bg-card-body text-card-body q-mt-lg" :dark="colors.cardBodyDark" data-test="recipe-changes">
          <q-expansion-item :dark="colors.cardBodyDark" header-class="text-subtitle1">
            <template v-slot:header>
              <q-item-section>{{ $t('page.shopping_advisor.pumps.recipes_headline') }}</q-item-section>
              <q-item-section side class="text-card-body">{{ result.recipeCount }}</q-item-section>
            </template>
            <q-card-section class="q-pt-none">
              <q-card flat bordered class="bg-card-item-group text-card-item-group" :dark="colors.cardItemGroupDark">
                <q-card-section class="q-gutter-y-md">
                  <template v-for="group in outcomes" :key="group.outcome">
                    <div v-if="group.recipes.length > 0" :data-test="'recipes-' + group.outcome">
                      <div class="row items-center no-wrap q-gutter-x-sm q-mb-sm">
                        <q-avatar size="20px" font-size="0.7em" :color="group.color" :text-color="group.color === 'warning' ? 'black' : 'white'" :icon="group.icon" />
                        <span class="text-weight-medium">{{ group.label }}</span>
                        <span>{{ group.recipes.length }}</span>
                      </div>
                      <c-recipe-chip-list :recipes="group.recipes" :limit="20" />
                    </div>
                  </template>
                </q-card-section>
              </q-card>
            </q-card-section>
          </q-expansion-item>
        </q-card>
      </template>
      <q-inner-loading :showing="loading" color="card-body" :dark="colors.cardBodyDark" />
    </div>
    <c-advisor-connect-dialog v-model:show="connect.show" :ingredient="connect.ingredient" :suggested-index="connect.index" />
  </template>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { useStore } from 'vuex'
import {
  mdiPump, mdiPencilOutline, mdiPlusCircle, mdiStarCircle, mdiCheckCircle, mdiPlusBoxMultipleOutline,
  mdiCloseCircleOutline, mdiCheckDecagram
} from '@mdi/js'
import CAdvisorConnectDialog from '@/components/shoppingadvisor/CAdvisorConnectDialog.vue'
import CAdvisorScopeSelect, { scopeRequest } from '@/components/shoppingadvisor/CAdvisorScopeSelect.vue'
import CRecipeChipList from '@/components/shoppingadvisor/CRecipeChipList.vue'
import ShoppingAdvisorService from '@/services/shoppingadvisor.service.js'
import { useAdvisorResult } from '@/components/shoppingadvisor/useAdvisorResult.js'

const { t } = useI18n()
const store = useStore()
const state = computed(() => store.state.shoppingAdvisor)
const colors = computed(() => store.getters['appearance/getNormalColors'])
const isAdmin = computed(() => store.getters['auth/isAdmin'])

function update (values) {
  store.commit('shoppingAdvisor/update', values)
}

const pumpCount = computed(() => store.getters['pumpLayout/getLayout'].length)
const maxFreePumps = computed(() => store.getters['pumpLayout/getLayout'].filter(p => !p.currentIngredient).length)
// default: all free pumps
const freePumps = computed(() => Math.max(1, Math.min(state.value.freePumps ?? maxFreePumps.value, maxFreePumps.value)))

// while it's open, the slider's value label is hidden (it would be drawn above the dialog)
const connect = ref({ show: false, ingredient: null, index: 0 })

const { result, loading } = useAdvisorResult('pumps',
  computed(() => maxFreePumps.value === 0
    ? null
    : { freePumps: freePumps.value, onlyOwned: state.value.onlyOwned, scope: state.value.scope, revision: state.value.revision }),
  request => ShoppingAdvisorService.planPumps(request.freePumps, request.onlyOwned, scopeRequest(request.scope)))

const gain = computed(() => result.value.makeableAfter - result.value.makeableBefore)
const newlyPossible = computed(() => result.value.recipes.filter(r => r.outcome === 'NEW_POSSIBLE').length)

// "e.g. Dark Rum · makes 2 recipes automatic (1 new)"
function caption (ingredient) {
  const nr = ingredient.automatic
  const automatic = ingredient.newlyPossible > 0
    ? t('page.shopping_advisor.pumps.automatic_new', { nr, new: ingredient.newlyPossible }, nr)
    : t('page.shopping_advisor.pumps.automatic', { nr }, nr)
  return ingredient.group ? t('page.shopping_advisor.example', { item: ingredient.name }) + ' · ' + automatic : automatic
}

const outcomes = computed(() => [
  ['NEW', mdiPlusCircle, 'positive', 'newly_automatic'],
  ['NEW_POSSIBLE', mdiStarCircle, 'positive', 'newly_possible'],
  ['ALREADY', mdiCheckCircle, 'positive', 'already_automatic'],
  ['MORE_PUMPS', mdiPlusBoxMultipleOutline, 'warning', 'more_pumps'],
  ['UNREACHABLE', mdiCloseCircleOutline, 'negative', state.value.onlyOwned ? 'unreachable_owned' : 'unreachable']
].map(([outcome, icon, color, label]) => ({
  outcome,
  icon,
  color,
  label: t('page.shopping_advisor.pumps.' + label),
  recipes: result.value.recipes.filter(r => r.outcome === outcome)
})))
</script>
