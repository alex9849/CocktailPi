<template>
  <!-- like the settings pages: a body card per group, the content on item group surfaces;
       more space between the groups (settings | result | missing one) than inside a group -->
  <q-card bordered class="bg-card-body text-card-body q-pa-md q-mb-lg" :dark="colors.cardBodyDark" data-test="controls">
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
          <q-card-section class="q-pt-sm q-pb-lg">
            <div class="text-subtitle2">{{ $t('page.shopping_advisor.shopping.count_label') }}</div>
            <q-slider
              :model-value="state.count"
              @update:model-value="update({ count: $event })"
              :min="1"
              :max="15"
              :dark="colors.cardItemGroupDark"
              color="orange"
              label
              label-always
              switch-label-side
              track-size="10px"
              thumb-size="25px"
              thumb-color="card-item-group"
              snap
              markers
              class="q-px-sm sa-slider"
              data-test="count"
            />
          </q-card-section>
        </q-card>
      </div>
      <div v-if="state.excluded.length > 0" class="col-12">
        <q-card flat bordered class="bg-card-item-group text-card-item-group" :dark="colors.cardItemGroupDark">
          <q-card-section class="sa-chips q-py-sm" data-test="excluded">
            <span>{{ $t('page.shopping_advisor.shopping.excluded') }}</span>
            <q-chip
              v-for="ingredient in state.excluded"
              :key="ingredient.id"
              dense
              square
              outline
              removable
              :dark="colors.cardItemGroupDark"
              class="text-card-item-group"
              @remove="update({ excluded: state.excluded.filter(i => i.id !== ingredient.id) })"
            >
              {{ ingredient.name }}
            </q-chip>
          </q-card-section>
        </q-card>
      </div>
    </div>
  </q-card>

  <div class="relative-position" style="min-height: 120px" data-test="shopping-result">
    <q-card v-if="result && result.recipeCount === 0" bordered class="bg-card-body text-card-body" :dark="colors.cardBodyDark">
      <q-card-section>{{ $t('page.shopping_advisor.empty_scope') }}</q-card-section>
    </q-card>
    <template v-else-if="result">
      <q-card bordered class="bg-card-body text-card-body q-pa-md" :dark="colors.cardBodyDark">
        <div data-test="summary">
          <div v-if="result.steps.length === 0" class="text-subtitle1">{{ $t('page.shopping_advisor.shopping.nothing_to_buy') }}</div>
          <i18n-t
            v-else
            tag="div"
            class="text-subtitle1"
            scope="global"
            :keypath="itemCount === 1 ? 'page.shopping_advisor.shopping.title_one' : 'page.shopping_advisor.shopping.title'"
            :plural="gain"
          >
            <template v-slot:count>{{ itemCount }}</template>
            <template v-slot:gain><b data-test="gain">{{ gain }}</b></template>
          </i18n-t>
          <div v-if="result.unusedCount > 0 && result.steps.length > 0" class="text-caption" style="opacity: 0.85" data-test="unused">
            {{ $t('page.shopping_advisor.shopping.unused', { nr: itemCount }, itemCount) }}
          </div>
          <!-- visible text: on the touchscreen of the machine nobody sees a tooltip -->
          <div v-if="result.optimal && result.steps.length > 0" class="text-caption row items-center no-wrap" style="opacity: 0.85" data-test="optimal">
            <q-icon :name="mdiCheckDecagram" size="16px" class="q-mr-xs" />{{ $t('page.shopping_advisor.optimal') }}
          </div>
        </div>

        <!-- one card per purchase; each one builds on the previous ones -->
        <div v-if="result.steps.length > 0" class="row q-col-gutter-md q-mt-none" data-test="shopping-list">
          <div v-for="(step, index) in result.steps" :key="index" class="col-12 col-sm-6 col-md-4">
            <q-card flat bordered class="bg-card-item-group text-card-item-group full-height column no-wrap" :dark="colors.cardItemGroupDark" :data-test="'step-' + index">
              <q-card-section class="q-pb-sm">
                <div class="row items-start no-wrap q-gutter-x-sm q-mb-sm">
                  <q-avatar size="28px" color="primary" text-color="primary" class="text-weight-bold text-body2">{{ index + 1 }}</q-avatar>
                  <div class="col">
                    <div class="text-subtitle1 text-weight-medium" style="line-height: 1.3">
                      <template v-for="(item, i) in step.items" :key="item.id">
                        <span v-if="i > 0"> + </span>
                        <q-icon :name="item.pumpable ? mdiPump : mdiHandBackRight" size="16px" class="q-mr-xs" style="opacity: 0.7" />{{ item.group ? item.group.name : item.name }}
                      </template>
                    </div>
                    <div v-if="details(step)" class="text-caption" style="opacity: 0.85">{{ details(step) }}</div>
                    <div class="text-caption" data-test="step-unlocks">
                      {{ index === 0
                        ? $t('page.shopping_advisor.shopping.unlocks', { nr: step.recipes.length }, step.recipes.length)
                        : $t('page.shopping_advisor.shopping.unlocks_after', { steps: index === 1 ? '1' : '1–' + index, nr: step.recipes.length }, step.recipes.length) }}
                    </div>
                  </div>
                </div>
                <c-recipe-chip-list :recipes="step.recipes" :limit="6" />
              </q-card-section>
              <q-card-actions align="right" class="q-pt-none q-px-md q-pb-sm" style="margin-top: auto">
                <q-btn
                  unelevated
                  dense
                  no-caps
                  color="negative"
                  class="q-px-sm"
                  :icon="mdiCancel"
                  :label="$t('page.shopping_advisor.shopping.exclude')"
                  :disable="loading || busy !== null"
                  data-test="exclude"
                  @click="step.items.length === 1 && exclude(step.items[0])"
                >
                  <q-menu v-if="step.items.length > 1" auto-close>
                    <q-list dense>
                      <q-item v-for="item in step.items" :key="item.id" clickable @click="exclude(item)">
                        <q-item-section>{{ (item.group || item).name }}</q-item-section>
                      </q-item>
                    </q-list>
                  </q-menu>
                </q-btn>
                <q-btn
                  unelevated
                  dense
                  no-caps
                  color="positive"
                  class="q-px-sm"
                  :icon="mdiGlassCocktail"
                  :label="$t('page.shopping_advisor.shopping.add_to_bar')"
                  :loading="busy === index"
                  :disable="loading || busy !== null && busy !== index"
                  data-test="add-to-bar"
                  @click="addToBar(step, index)"
                />
              </q-card-actions>
            </q-card>
          </div>
        </div>
      </q-card>

      <!-- one bottle away: the most valuable hint, shown open with the recipes it completes -->
      <q-card v-if="result.almostThere.length > 0" bordered class="bg-card-body text-card-body q-pa-md q-mt-lg" :dark="colors.cardBodyDark" data-test="almost-there">
        <div class="row items-center no-wrap q-mb-md">
          <div class="col text-subtitle1">{{ $t('page.shopping_advisor.shopping.almost_headline') }}</div>
          <div>{{ result.almostThere.length }}</div>
        </div>
        <q-card flat bordered class="bg-card-item-group text-card-item-group" :dark="colors.cardItemGroupDark">
          <q-list separator :dark="colors.cardItemGroupDark">
            <q-item
              v-for="entry in showAllAlmost ? result.almostThere : result.almostThere.slice(0, ALMOST_LIMIT)"
              :key="entry.id"
              :dark="colors.cardItemGroupDark"
            >
              <q-item-section>
                <q-item-label class="text-weight-medium">{{ entry.name }}</q-item-label>
                <q-item-label caption class="text-card-item-group q-mb-xs" style="opacity: 0.85">
                  {{ $t('page.shopping_advisor.shopping.completes', { nr: entry.recipes.length }, entry.recipes.length) }}
                </q-item-label>
                <c-recipe-chip-list :recipes="entry.recipes" :limit="6" />
              </q-item-section>
            </q-item>
          </q-list>
        </q-card>
        <div v-if="!showAllAlmost && result.almostThere.length > ALMOST_LIMIT" class="row justify-end q-mt-md">
          <q-btn
            outline
            dense
            no-caps
            class="q-px-sm"
            :label="$t('page.shopping_advisor.show_all', { nr: result.almostThere.length })"
            @click="showAllAlmost = true"
          />
        </div>
      </q-card>
    </template>
    <q-inner-loading :showing="loading" color="card-body" :dark="colors.cardBodyDark" />
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useStore } from 'vuex'
import { useI18n } from 'vue-i18n'
import { useQuasar } from 'quasar'
import { mdiPump, mdiHandBackRight, mdiGlassCocktail, mdiCancel, mdiCheckDecagram } from '@mdi/js'
import CAdvisorScopeSelect, { scopeRequest } from '@/components/shoppingadvisor/CAdvisorScopeSelect.vue'
import CRecipeChipList from '@/components/shoppingadvisor/CRecipeChipList.vue'
import ShoppingAdvisorService from '@/services/shoppingadvisor.service.js'
import IngredientService from '@/services/ingredient.service.js'
import { useAdvisorResult } from '@/components/shoppingadvisor/useAdvisorResult.js'

const { t } = useI18n()
const $q = useQuasar()
const store = useStore()
const state = computed(() => store.state.shoppingAdvisor)
const colors = computed(() => store.getters['appearance/getNormalColors'])

function update (values) {
  store.commit('shoppingAdvisor/update', values)
}

const { result, loading } = useAdvisorResult('shopping',
  computed(() => ({ count: state.value.count, scope: state.value.scope, excludedIds: state.value.excluded.map(i => i.id), revision: state.value.revision })),
  request => ShoppingAdvisorService.shopping(request.count, request.excludedIds, scopeRequest(request.scope)))

// ingredients shown of "missing just one" before "show all"
const ALMOST_LIMIT = 5
const showAllAlmost = ref(false)

const itemCount = computed(() => result.value.steps.reduce((n, step) => n + step.items.length, 0))
const gain = computed(() => result.value.makeableAfter - result.value.makeableBefore)

// "Pumpable · e.g. Salitos · Only helps together" (text, not a tooltip: touchscreen)
function details (step) {
  const how = item => t(item.pumpable ? 'page.shopping_advisor.pumpable' : 'page.shopping_advisor.by_hand')
  const parts = step.items.length === 1
    ? [how(step.items[0])]
    : step.items.map(item => (item.group || item).name + ': ' + how(item))
  parts.push(...step.items.filter(item => item.group).map(item => t('page.shopping_advisor.example', { item: item.name })))
  if (step.items.length > 1) {
    parts.push(t('page.shopping_advisor.shopping.together'))
  }
  return parts.join(' · ')
}

// what the card shows: the group if the recipes only need the product as a group
function exclude (item) {
  update({ excluded: [...state.value.excluded, item.group || { id: item.id, name: item.name }] })
}

// the step whose items are added to the bar, or 'undo': one bar request at a time
const busy = ref(null)

async function addToBar (step, index) {
  busy.value = index
  const previousCount = state.value.count
  try {
    for (const item of step.items) {
      await IngredientService.addToBar(item.id)
    }
    const notification = $q.notify({
      type: 'positive',
      group: false,
      message: t('page.shopping_advisor.shopping.added', { name: step.items.map(i => i.name).join(' + ') }),
      actions: [{ label: t('page.shopping_advisor.undo'), color: 'white', noDismiss: true, handler: () => undo(step.items, previousCount, notification) }]
    })
    // these are bought now
    update({ count: Math.max(1, previousCount - step.items.length) })
  } catch (error) {
    // shown by the axios interceptor
  } finally {
    busy.value = null
    update({ revision: state.value.revision + 1 })
  }
}

async function undo (items, previousCount, notification) {
  if (busy.value !== null) {
    return
  }
  busy.value = 'undo'
  notification({ timeout: 0, actions: [{ label: t('page.shopping_advisor.undo'), color: 'white', loading: true }] })
  try {
    for (const item of items) {
      await IngredientService.removeFromBar(item.id)
    }
    update({ count: previousCount })
  } catch (error) {
    // shown by the axios interceptor
  } finally {
    notification()
    busy.value = null
    update({ revision: state.value.revision + 1 })
  }
}
</script>
