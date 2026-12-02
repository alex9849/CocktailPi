<template>
  <q-select
    :model-value="store.state.shoppingAdvisor.scope"
    @update:model-value="store.commit('shoppingAdvisor/update', { scope: $event })"
    :dark="colors.cardItemGroupDark"
    color="card-item-group"
    :options="options"
    :label="$t('page.shopping_advisor.scope.label')"
    emit-value
    map-options
    outlined
    dense
    options-dense
    data-test="scope"
  >
    <template v-slot:prepend>
      <q-icon :name="mdiFilterVariant" />
    </template>
    <template v-slot:option="{ opt, itemProps }">
      <q-item-label v-if="opt.header" header class="q-py-xs text-weight-medium">{{ opt.label }}</q-item-label>
      <q-item v-else v-bind="itemProps">
        <q-item-section :class="{ 'q-pl-md': opt.value !== 'all' }">{{ opt.label }}</q-item-section>
      </q-item>
    </template>
  </q-select>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { useStore } from 'vuex'
import { mdiFilterVariant } from '@mdi/js'

const { t } = useI18n()
const store = useStore()
const colors = computed(() => store.getters['appearance/getNormalColors'])

const options = computed(() => {
  const options = [{ label: t('page.shopping_advisor.scope.all'), value: 'all' }]
  const lists = { collection: store.state.shoppingAdvisor.collections, category: store.getters['category/getCategories'] }
  for (const [type, list] of Object.entries(lists).filter(([, list]) => list.length > 0)) {
    options.push({ label: t('page.shopping_advisor.scope.' + type), value: type, header: true, disable: true })
    list.forEach(item => options.push({ label: item.name, value: type + ':' + item.id }))
  }
  return options
})
</script>

<script>
/** The request fields of a scope: {collectionId} / {categoryId} / {} */
export function scopeRequest (scope) {
  const [type, id] = scope.split(':')
  return type === 'all' ? {} : { [type + 'Id']: Number(id) }
}
</script>
