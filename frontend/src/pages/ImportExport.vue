<template>
  <q-btn-toggle
    :model-value="$route.name"
    @update:model-value="name => $router.push({ name })"
    no-caps
    rounded
    unelevated
    toggle-color="primary"
    toggle-text-color="primary"
    class="bg-card-body text-card-body q-mb-md"
    :options="tabs"
  />
  <router-view />
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
const { t } = useI18n()
const store = useStore()
const router = useRouter()

const tabs = computed(() => [{
  value: 'export',
  label: t('page.transfer.export_btn_label')
}, {
  value: 'import',
  label: t('page.transfer.import_btn_label')
}, {
  value: 'backup',
  label: t('page.transfer.backup_btn_label')
}].filter(tab => (router.resolve({ name: tab.value }).meta.reqLevel ?? 0) <= store.getters['auth/getAdminLevel']))
</script>
