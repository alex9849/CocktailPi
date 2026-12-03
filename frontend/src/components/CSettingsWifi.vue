<template>
  <q-card
    bordered
    class="bg-card-body text-card-body q-pa-md"
    data-test="wifi-card"
  >
    <div
      v-if="!status"
      class="row justify-center q-pa-md"
    >
      <q-spinner size="lg" />
    </div>
    <q-card
      v-else-if="!status.available"
      class="bg-card-item-group text-card-item-group"
      :dark="color.cardItemGroupDark"
      flat
      bordered
      data-test="wifi-not-available"
    >
      <q-card-section class="row no-wrap items-center q-gutter-x-sm">
        <q-icon
          :name="mdiWifiOff"
          size="sm"
        />
        <span class="text-body2">{{ $t('component.settings_wifi.not_available') }}</span>
      </q-card-section>
    </q-card>
    <div
      v-else
      class="row q-col-gutter-md"
    >
      <div class="col-12">
        <q-card
          class="bg-card-item-group text-card-item-group"
          :dark="color.cardItemGroupDark"
          flat
          bordered
          data-test="wifi-status"
        >
          <q-card-section class="q-pb-none">
            <div class="text-subtitle1 text-weight-medium">
              {{ $t('component.settings_wifi.status_headline') }}
            </div>
          </q-card-section>
          <q-list
            dense
            class="q-py-sm"
          >
            <q-item
              v-for="row in statusRows"
              :key="row.key"
            >
              <q-item-section avatar>
                <q-icon :name="row.icon" />
              </q-item-section>
              <q-item-section>
                <q-item-label caption>{{ $t('component.settings_wifi.' + row.key + '_label') }}</q-item-label>
                <q-item-label :data-test="'wifi-status-' + row.key">
                  {{ row.text }}
                  <span
                    v-if="row.detail"
                    class="text-caption"
                  >({{ row.detail }})</span>
                </q-item-label>
              </q-item-section>
            </q-item>
          </q-list>
          <q-card-section class="q-pt-none text-caption">
            {{ $t('component.settings_wifi.hotspot_hint') }}
          </q-card-section>
          <q-card-actions
            align="right"
            class="q-pa-md q-pt-none q-gutter-sm"
          >
            <q-btn
              color="grey"
              :label="$t('component.settings_wifi.new_password_btn_label')"
              :loading="busy === 'password'"
              :disable="!!busy"
              data-test="wifi-hotspot-password"
              @click="passwordDialog = true"
            />
            <q-btn
              :color="hotspot ? 'negative' : 'primary'"
              :label="$t(hotspot ? 'component.settings_wifi.stop_hotspot_btn_label' : 'component.settings_wifi.start_hotspot_btn_label')"
              :loading="busy === 'hotspot'"
              :disable="!!busy"
              :data-test="hotspot ? 'wifi-hotspot-stop' : 'wifi-hotspot-start'"
              @click="onToggleHotspot"
            />
          </q-card-actions>
        </q-card>
      </div>
      <div class="col-12 col-md-6">
        <q-card
          class="full-height column bg-card-item-group text-card-item-group"
          :dark="color.cardItemGroupDark"
          flat
          bordered
          data-test="wifi-networks"
        >
          <q-card-section class="q-pb-none">
            <div class="text-subtitle1 text-weight-medium">
              {{ $t('component.settings_wifi.networks_headline') }}
            </div>
          </q-card-section>
          <q-card-section class="col q-py-sm">
            <div
              v-if="busy === 'scan'"
              class="row justify-center q-pa-md"
            >
              <q-spinner size="md" />
            </div>
            <q-list
              v-else-if="inRange.length"
              dense
              separator
            >
              <q-item
                v-for="network in inRange"
                :key="network.ssid"
                :clickable="!network.active"
                :disable="!!busy && !network.active"
                data-test="wifi-network"
                @click="openConnect(network)"
              >
                <q-item-section avatar>
                  <q-icon :name="signalIcon(network.signal, network.secured)" />
                </q-item-section>
                <q-item-section class="ellipsis">{{ network.ssid }}</q-item-section>
                <q-item-section side>
                  <q-badge
                    v-if="network.active"
                    color="positive"
                    :label="$t('component.settings_wifi.connected_badge')"
                  />
                  <q-badge
                    v-else-if="network.known"
                    color="grey"
                    :label="$t('component.settings_wifi.known_badge')"
                  />
                </q-item-section>
              </q-item>
            </q-list>
            <p
              v-else
              class="text-body2 q-mb-none"
            >
              {{ $t('component.settings_wifi.no_networks') }}
            </p>
          </q-card-section>
          <q-card-actions
            align="right"
            class="q-pa-md q-pt-none"
          >
            <q-btn
              color="primary"
              :label="$t('component.settings_wifi.scan_btn_label')"
              :loading="busy === 'scan'"
              :disable="!!busy"
              data-test="wifi-scan"
              @click="scan"
            />
          </q-card-actions>
        </q-card>
      </div>
      <div class="col-12 col-md-6">
        <q-card
          class="full-height column bg-card-item-group text-card-item-group"
          :dark="color.cardItemGroupDark"
          flat
          bordered
          data-test="wifi-known"
        >
          <q-card-section class="q-pb-none">
            <div class="text-subtitle1 text-weight-medium">
              {{ $t('component.settings_wifi.known_headline') }}
            </div>
          </q-card-section>
          <q-card-section class="col q-py-sm">
            <q-list
              v-if="known.length"
              dense
              separator
            >
              <q-item
                v-for="network in known"
                :key="network.id"
                data-test="wifi-known-network"
              >
                <q-item-section class="ellipsis">{{ network.ssid }}</q-item-section>
                <q-item-section
                  v-if="network.active"
                  side
                >
                  <q-badge
                    color="positive"
                    :label="$t('component.settings_wifi.connected_badge')"
                  />
                </q-item-section>
                <q-item-section side>
                  <q-btn
                    flat
                    round
                    dense
                    :icon="mdiDeleteOutline"
                    :disable="!!busy"
                    data-test="wifi-forget"
                    @click="forgetDialog = network"
                  >
                    <q-tooltip>{{ $t('component.settings_wifi.forget_dialog.forget_btn_label') }}</q-tooltip>
                  </q-btn>
                </q-item-section>
              </q-item>
            </q-list>
            <p
              v-else
              class="text-body2 q-mb-none"
            >
              {{ $t('component.settings_wifi.no_known') }}
            </p>
          </q-card-section>
        </q-card>
      </div>
    </div>
  </q-card>
  <q-dialog
    :model-value="!!connectDialog"
    :persistent="busy === 'connect'"
    @update:model-value="connectDialog = null"
  >
    <q-card
      v-if="connectDialog"
      class="full-width"
      style="max-width: 450px"
      data-test="wifi-connect-dialog"
    >
      <q-form @submit.prevent="onConnect">
        <q-card-section class="q-gutter-y-md">
          <div class="text-h6 ellipsis">
            {{ $t('component.settings_wifi.connect_dialog.headline', { ssid: connectDialog.ssid }) }}
          </div>
          <q-input
            v-if="needsPassword"
            v-model="password"
            outlined
            autofocus
            :type="showPassword ? 'text' : 'password'"
            :label="$t('component.settings_wifi.connect_dialog.password_label')"
            :rules="[v => (v && v.length >= 8 && v.length <= 63) || $t('component.settings_wifi.connect_dialog.password_rule')]"
            lazy-rules
            :disable="busy === 'connect'"
            data-test="wifi-password"
          >
            <template #append>
              <q-icon
                :name="showPassword ? mdiEyeOff : mdiEye"
                class="cursor-pointer"
                @click="showPassword = !showPassword"
              />
            </template>
          </q-input>
          <p
            v-else
            class="text-body2 q-mb-none"
          >
            {{ connectDialog.known
              ? $t('component.settings_wifi.connect_dialog.saved_password')
              : $t('component.settings_wifi.connect_dialog.open_network') }}
          </p>
          <div
            v-if="hotspot"
            class="row no-wrap items-start text-body2 text-weight-medium"
          >
            <q-icon
              :name="mdiAlertOutline"
              size="sm"
              class="q-mr-sm"
            />
            <span>{{ $t('component.settings_wifi.connect_dialog.hotspot_warning') }}</span>
          </div>
        </q-card-section>
        <q-card-actions
          align="right"
          class="q-pa-md q-pt-none"
        >
          <q-btn
            color="grey"
            :label="$t('component.settings_wifi.abort_btn_label')"
            :disable="busy === 'connect'"
            @click="connectDialog = null"
          />
          <q-btn
            color="positive"
            type="submit"
            :label="$t('component.settings_wifi.connect_dialog.connect_btn_label')"
            :loading="busy === 'connect'"
            data-test="wifi-connect"
          />
        </q-card-actions>
      </q-form>
    </q-card>
  </q-dialog>
  <c-question
    :show="!!forgetDialog"
    :question="forgetDialog ? $t('component.settings_wifi.forget_dialog.headline', { ssid: forgetDialog.ssid }) : ''"
    :loading="busy === 'forget'"
    ok-color="negative"
    :ok-button-text="$t('component.settings_wifi.forget_dialog.forget_btn_label')"
    :abort-button-text="$t('component.settings_wifi.abort_btn_label')"
    @update:show="forgetDialog = null"
    @click-abort="forgetDialog = null"
    @click-ok="onForget"
  >
    <p class="q-pt-md q-mb-none text-body2">{{ $t('component.settings_wifi.forget_dialog.text') }}</p>
  </c-question>
  <c-question
    :show="passwordDialog"
    :question="$t('component.settings_wifi.password_dialog.headline')"
    :loading="busy === 'password'"
    ok-color="negative"
    :ok-button-text="$t('component.settings_wifi.new_password_btn_label')"
    :abort-button-text="$t('component.settings_wifi.abort_btn_label')"
    @update:show="passwordDialog = false"
    @click-abort="passwordDialog = false"
    @click-ok="onResetPassword"
  >
    <p class="q-pt-md q-mb-none text-body2">{{ $t('component.settings_wifi.password_dialog.text') }}</p>
  </c-question>
</template>

<script>
import {
  mdiAccessPoint, mdiAccessPointOff, mdiAlertOutline, mdiDeleteOutline, mdiEye, mdiEyeOff, mdiLanConnect,
  mdiLanDisconnect, mdiWifiOff, mdiWifiStrength1, mdiWifiStrength1Lock, mdiWifiStrength2, mdiWifiStrength2Lock,
  mdiWifiStrength3, mdiWifiStrength3Lock, mdiWifiStrength4, mdiWifiStrength4Lock
} from '@mdi/js'
import { mapGetters } from 'vuex'
import CQuestion from '@/components/CQuestion.vue'
import WifiService from '@/services/wifi.service.js'

const SIGNAL_ICONS = [mdiWifiStrength1, mdiWifiStrength2, mdiWifiStrength3, mdiWifiStrength4]
const SIGNAL_LOCK_ICONS = [mdiWifiStrength1Lock, mdiWifiStrength2Lock, mdiWifiStrength3Lock, mdiWifiStrength4Lock]

// WiFi status, networks in range, saved networks and the hotspot (network page and the hotspot screen)
export default {
  name: 'CSettingsWifi',
  components: { CQuestion },
  data () {
    return {
      // the networks in range from the last scan
      networks: [],
      // the running server call (status, scan, connect, forget, password, hotspot): locks all other actions
      busy: null,
      connectDialog: null,
      password: '',
      showPassword: false,
      forgetDialog: null,
      passwordDialog: false
    }
  },
  created () {
    Object.assign(this, { mdiAlertOutline, mdiDeleteOutline, mdiEye, mdiEyeOff, mdiWifiOff })
    // Admins have the status and the saved networks from the WebSocket (also changes made elsewhere: other clients,
    // the automatic hotspot). Otherwise (the autologin session while the hotspot runs) they are fetched.
    const loaded = this.status ? Promise.resolve() : this.run('status', this.reload)
    loaded.then(() => {
      if (this.status?.available) {
        this.scan()
      }
    })
  },
  computed: {
    ...mapGetters({
      color: 'appearance/getNormalColors',
      hotspot: 'common/getHotspot',
      status: 'common/getWifiStatus'
    }),
    known () {
      return this.$store.getters['common/getWifiKnown'] || []
    },
    // connected and saved from the current status and saved networks, not from the last scan
    inRange () {
      const { status, known } = this
      return this.networks.map(network => ({
        ...network,
        active: !!status?.wifiConnected && status.ssid === network.ssid,
        known: known.some(k => k.ssid === network.ssid)
      }))
    },
    needsPassword () {
      return this.connectDialog?.secured && !this.connectDialog.known
    },
    statusRows () {
      const { status, hotspot } = this
      const t = (key, values) => this.$t('component.settings_wifi.' + key, values)
      return [{
        key: 'wifi',
        icon: status.wifiConnected ? this.signalIcon(status.signal, false) : mdiWifiOff,
        text: status.wifiConnected ? t('wifi_connected', { ssid: status.ssid || '?' }) : t('not_connected'),
        detail: status.wifiConnected && status.wifiIp
      }, {
        key: 'lan',
        icon: status.lanConnected ? mdiLanConnect : mdiLanDisconnect,
        text: t(status.lanConnected ? 'connected_badge' : 'not_connected'),
        detail: status.lanConnected && status.lanIp
      }, {
        key: 'hotspot',
        icon: hotspot ? mdiAccessPoint : mdiAccessPointOff,
        text: hotspot ? t('hotspot_active', { ssid: hotspot.ssid }) : t('hotspot_off'),
        detail: hotspot && t('hotspot_password', { password: hotspot.password })
      }]
    }
  },
  methods: {
    signalIcon (signal, secured) {
      const icons = secured ? SIGNAL_LOCK_ICONS : SIGNAL_ICONS
      return icons[Math.min(3, Math.floor((signal ?? 0) / 25))]
    },
    run (busy, call) {
      this.busy = busy
      return call().finally(() => {
        this.busy = null
      })
    },
    reload () {
      return WifiService.getStatus().then(this.refresh)
    },
    // the status of an action and the saved networks (admins get both over the WebSocket as well)
    refresh (status) {
      this.$store.commit('common/setWifiStatus', status)
      return status.available ? this.reloadKnown() : null
    },
    reloadKnown () {
      return WifiService.getKnownNetworks().then(known => this.$store.commit('common/setWifiKnown', known))
    },
    scan () {
      return this.run('scan', () => WifiService.getNetworks()
        .then(networks => {
          this.networks = networks
        }))
    },
    openConnect (network) {
      this.password = ''
      this.showPassword = false
      this.connectDialog = network
    },
    onConnect () {
      const ssid = this.connectDialog.ssid
      this.run('connect', () => WifiService.connect(ssid, this.needsPassword ? this.password : null)
        .then(status => {
          this.connectDialog = null
          this.$q.notify({ type: 'positive', message: this.$t('component.settings_wifi.wifi_connected', { ssid }) })
          return this.refresh(status)
        })
        // e.g. a wrong password: the dialog stays open, the hotspot may have been restarted
        .catch(this.reload))
    },
    onForget () {
      const id = this.forgetDialog.id
      this.run('forget', () => WifiService.forget(id)
        .then(() => {
          this.forgetDialog = null
          this.$q.notify({ type: 'positive', message: this.$t('component.settings_wifi.notifications.forgotten') })
          return this.reloadKnown()
        }))
    },
    onResetPassword () {
      this.run('password', () => WifiService.resetHotspotPassword()
        .then(status => {
          this.passwordDialog = false
          this.$q.notify({ type: 'positive', message: this.$t('component.settings_wifi.notifications.hotspot_password_reset') })
          return this.refresh(status)
        }))
    },
    onToggleHotspot () {
      const start = !this.hotspot
      this.run('hotspot', () => WifiService.setHotspot(start)
        .then(status => {
          this.$q.notify({
            type: 'positive',
            message: this.$t(start ? 'component.settings_wifi.notifications.hotspot_started' : 'component.settings_wifi.notifications.hotspot_stopped')
          })
          return this.refresh(status)
        })
        .then(() => {
          // show right away how to join it, later it is in the user menu
          this.$store.commit('common/setHotspotInfoOpen', start)
        }))
    }
  }
}
</script>
