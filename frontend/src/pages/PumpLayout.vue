<template>
  <q-page class="page-content" padding>
    <q-btn-toggle
      v-if="tabs.length > 1"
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
  </q-page>
</template>

<script>
import { mapGetters } from 'vuex'
import PumpSettingsService from '@/services/pumpsettings.service.js'

export default {
  name: 'PumpLayout',
  data: () => ({
    reversePumpingEnabled: false,
    loadCellEnabled: false
  }),
  created () {
    PumpSettingsService.getReversePumpSettings().then(data => { this.reversePumpingEnabled = !!data.enable })
    PumpSettingsService.getLoadCell().then(data => { this.loadCellEnabled = !!data })
  },
  computed: {
    ...mapGetters({
      isSuperAdmin: 'auth/isSuperAdmin'
    }),
    // admins only configure what a super admin has enabled
    tabs () {
      return [
        { value: 'pumpmanagement', label: this.$t('component.pump_mgmt.headline') },
        { value: 'reversepumpsettings', label: this.$t('component.reverse_pump_settings.headline'), show: this.reversePumpingEnabled || this.isSuperAdmin },
        { value: 'loadcellsettings', label: this.$t('page.load_cell_mgmt.headline'), show: this.loadCellEnabled || this.isSuperAdmin },
        { value: 'powerlimitsettings', label: this.$t('page.power_limit_mgmt.headline'), show: this.isSuperAdmin }
      ].filter(tab => tab.show ?? true)
    }
  }
}
</script>
