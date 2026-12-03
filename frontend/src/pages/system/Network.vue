<template>
  <h5>{{ $t('page.system_mgmt.wifi.headline') }}</h5>
  <c-settings-wifi />
  <h5>{{ $t('page.system_mgmt.system.reverse_proxy_headline') }}</h5>
  <q-card
    bordered
    class="bg-card-body text-card-body q-pa-md"
  >
    <q-card
      class="bg-card-item-group text-card-item-group"
      :dark="color.cardItemGroupDark"
      flat
      bordered
    >
      <q-card-section class="q-gutter-y-sm">
        <p class="text-body2">{{ $t('page.system_mgmt.system.reverse_proxy_hint') }}</p>
        <q-card
          class="bg-card-item-group text-card-item-group"
          :dark="color.cardItemGroupDark"
          bordered
          flat
        >
          <q-toggle
            :dark="color.cardItemGroupDark"
            :model-value="behindReverseProxy.value"
            @update:model-value="toggleBehindReverseProxy"
            :disable="behindReverseProxy.saving"
            :label="$t('page.system_mgmt.system.reverse_proxy_label')"
            color="green"
          />
        </q-card>
      </q-card-section>
    </q-card>
  </q-card>
</template>

<script>
import { mapGetters } from 'vuex'
import AuthService from '@/services/auth.service.js'
import CSettingsWifi from '@/components/CSettingsWifi.vue'

export default {
  name: 'SystemNetwork',
  components: { CSettingsWifi },
  async beforeRouteEnter (to, from) {
    const behindReverseProxy = await AuthService.getBehindReverseProxy()
    return vm => {
      vm.behindReverseProxy.value = behindReverseProxy
    }
  },
  data: () => {
    return {
      behindReverseProxy: {
        value: false,
        saving: false
      }
    }
  },
  computed: {
    ...mapGetters({
      color: 'appearance/getNormalColors'
    })
  },
  methods: {
    toggleBehindReverseProxy (value) {
      this.behindReverseProxy.saving = true
      AuthService.setBehindReverseProxy(value)
        .then(saved => {
          this.behindReverseProxy.value = saved
        })
        .finally(() => {
          this.behindReverseProxy.saving = false
        })
    }
  }
}
</script>
