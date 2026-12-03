<template>
  <q-dialog
    :model-value="!!hotspot && showInfo"
    :maximized="$q.screen.lt.sm"
    @update:model-value="showInfo = $event"
  >
    <q-card
      v-if="hotspot"
      class="full-width"
      style="max-width: 760px"
      data-test="hotspot-dialog"
    >
      <q-card-section class="row no-wrap items-center q-pb-none">
        <q-icon
          :name="mdiAccessPoint"
          size="md"
          class="q-mr-sm"
        />
        <div class="text-h6">{{ $t('component.hotspot.headline') }}</div>
      </q-card-section>
      <q-card-section class="q-py-sm text-body2">
        {{ $t(hotspot.manual ? 'component.hotspot.text_manual' : 'component.hotspot.text') }}
      </q-card-section>
      <q-card-section class="row q-col-gutter-md justify-center q-py-sm">
        <div class="col-12 col-sm-6 column items-center text-center">
          <div class="text-subtitle1 text-weight-medium">{{ $t('component.hotspot.step_join') }}</div>
          <div
            class="bg-white q-my-sm"
            style="width: 200px; height: 200px"
            data-test="hotspot-qr-wifi"
            v-html="qrWifi"
          />
          <div class="text-body1">
            {{ $t('component.hotspot.ssid_label') }}: <b data-test="hotspot-ssid">{{ hotspot.ssid }}</b>
          </div>
          <div class="text-body1">
            {{ $t('component.hotspot.password_label') }}: <b data-test="hotspot-password">{{ hotspot.password }}</b>
          </div>
        </div>
        <div class="col-12 col-sm-6 column items-center text-center">
          <div class="text-subtitle1 text-weight-medium">{{ $t(hotspot.manual ? 'component.hotspot.step_open' : 'component.hotspot.step_setup') }}</div>
          <div
            class="bg-white q-my-sm"
            style="width: 200px; height: 200px"
            data-test="hotspot-qr-setup"
            v-html="qrSetup"
          />
          <div class="text-body1 text-weight-medium">{{ openUrl?.replace(/^https?:\/\//, '') }}</div>
          <div v-if="!hotspot.manual" class="text-caption">{{ $t('component.hotspot.setup_hint') }}</div>
        </div>
      </q-card-section>
      <q-card-actions
        align="right"
        class="q-pa-md q-gutter-sm"
      >
        <q-btn
          color="grey"
          :label="$t('component.hotspot.close_btn_label')"
          data-test="hotspot-close"
          @click="showInfo = false"
        />
        <q-btn
          v-if="canManageWifi"
          color="positive"
          :icon="mdiWifiCog"
          :label="$t('component.hotspot.change_wifi_btn_label')"
          data-test="hotspot-change-wifi"
          @click="openWifi"
        />
      </q-card-actions>
    </q-card>
  </q-dialog>
  <q-dialog
    :model-value="showWifi"
    maximized
    @update:model-value="showWifi = $event"
  >
    <q-card
      class="bg-background text-background"
      data-test="hotspot-wifi-dialog"
    >
      <q-card-section class="row items-center q-pb-none">
        <div class="text-h6">{{ $t('page.system_mgmt.wifi.headline') }}</div>
        <q-space />
        <q-btn
          color="grey"
          :label="$t('component.hotspot.close_btn_label')"
          @click="showWifi = false"
        />
      </q-card-section>
      <q-card-section>
        <c-settings-wifi />
      </q-card-section>
    </q-card>
  </q-dialog>
</template>

<script>
import { mdiAccessPoint, mdiWifiCog } from '@mdi/js'
import { mapGetters } from 'vuex'
import QRCode from 'qrcode'
import CSettingsWifi from '@/components/CSettingsWifi.vue'

// backslash-escapes the special characters of the WIFI: QR code format
function escapeWifi (value) {
  return value.replace(/([\\;,:"])/g, '\\$1')
}

function qrSvg (text) {
  return text ? QRCode.toString(text, { type: 'svg', margin: 1, errorCorrectionLevel: 'M' }) : Promise.resolve('')
}

// While CocktailPi runs its WiFi hotspot, every client (also the login page and the kiosk) shows how to join it and
// where to set up the WiFi. It opens by itself when the hotspot was started automatically or by this client, and from the user menu.
// "Set up WiFi" only for who may change the WiFi (common/canManageWifi).
export default {
  name: 'AppHotspot',
  components: { CSettingsWifi },
  data () {
    return {
      showWifi: false,
      qrWifi: '',
      qrSetup: ''
    }
  },
  created () {
    this.mdiAccessPoint = mdiAccessPoint
    this.mdiWifiCog = mdiWifiCog
  },
  unmounted () {
    clearInterval(this.timer)
  },
  computed: {
    ...mapGetters({
      hotspot: 'common/getHotspot',
      canManageWifi: 'common/canManageWifi',
      isAdmin: 'auth/isAdmin',
      socketConnected: 'websocket/isConnected'
    }),
    showInfo: {
      get () {
        return this.$store.getters['common/isHotspotInfoOpen']
      },
      set (value) {
        this.$store.commit('common/setHotspotInfoOpen', value)
      }
    },
    wifiQrText () {
      return this.hotspot && `WIFI:T:WPA;S:${escapeWifi(this.hotspot.ssid)};P:${escapeWifi(this.hotspot.password)};;`
    },
    /** A manually started hotspot is for using CocktailPi from a phone: its start page instead of the setup page */
    openUrl () {
      const url = this.hotspot?.setupUrl
      return url && this.hotspot.manual ? new URL(url).origin : url
    }
  },
  watch: {
    // Logged in, the hotspot comes over the WebSocket. Without it (login page, reconnecting) it is polled.
    socketConnected: {
      immediate: true,
      handler (connected) {
        clearInterval(this.timer)
        if (!connected) {
          this.poll()
          this.timer = setInterval(this.poll, 10000)
        }
      }
    },
    wifiQrText (text) {
      qrSvg(text).then(svg => { this.qrWifi = svg })
    },
    openUrl (url) {
      qrSvg(url).then(svg => { this.qrSetup = svg })
    },
    hotspot (hotspot, previous) {
      if (!hotspot) {
        this.showInfo = false
        this.showWifi = false
      } else if (!previous && !hotspot.manual) {
        this.showInfo = true
      }
    }
  },
  methods: {
    poll () {
      this.$store.dispatch('common/fetchHotspot').catch(() => {})
    },
    /** Admins go to the network settings. The autologin user at the machine may change the WiFi only while the
     * hotspot runs, without access to the settings pages: for them the WiFi settings open in a dialog. */
    openWifi () {
      this.showInfo = false
      if (this.isAdmin) {
        this.$router.push({ name: 'systemnetwork' })
      } else {
        this.showWifi = true
      }
    }
  }
}
</script>
