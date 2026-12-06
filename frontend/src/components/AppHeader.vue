<template>
  <q-header
    reveal
    bordered
    class="bg-header text-header shadow-3"
  >
    <q-toolbar>
      <slot name="left" />
      <q-toolbar-title class="items-center flex">
        <router-link
          :to="{ name: 'dashboard' }"
          class="no-link-format"
        >
          <q-icon
            size="md"
            :name="mdiGlassCocktail"
          />
          <!-- the name gives way to the buttons on a phone -->
          {{ $q.screen.gt.xs ? getProjectName : '' }}
        </router-link>
      </q-toolbar-title>

      <!-- admins are exempt from the event mode: remind them that the others only see its collection -->
      <q-chip
        v-if="eventMode && isAdmin"
        clickable
        outline
        :icon="mdiPartyPopper"
        :label="$q.screen.gt.xs ? $t('header.event_mode_chip', { name: eventMode.collectionName }) : undefined"
        class="text-header"
        style="max-width: 320px"
        data-test="event-mode-chip"
        @click="$router.push({ name: 'systemeventmode' })"
      >
        <q-tooltip>{{ $t('header.event_mode_tooltip', { name: eventMode.collectionName }) }}</q-tooltip>
      </q-chip>
      <q-btn
        flat
        round
        dense
        :icon="mdiGestureTap"
        :aria-label="$t('header.simple_view')"
        data-test="simple-view-btn"
        :to="{ name: isEventModeRestricted ? 'simplerecipes' : 'simplecollections' }"
      >
        <q-tooltip>{{ $t('header.simple_view') }}</q-tooltip>
      </q-btn>
      <div>
        <q-btn-dropdown
          size="md"
          flat
          :label="$q.screen.gt.xs ? username : undefined"
          :icon="mdiAccountBox"
        >
          <q-list separator bordered style="border-radius: 0px">
            <q-item
              v-if="hotspot"
              clickable
              data-test="hotspot-menu-item"
              @click="$store.commit('common/setHotspotInfoOpen', true)"
            >
              <q-item-section avatar>
                <q-icon :name="mdiAccessPoint"/>
              </q-item-section>
              <q-item-section>
                {{ $t('component.hotspot.menu_item', { ssid: hotspot.ssid }) }}
              </q-item-section>
            </q-item>
            <!-- without password only users who manage users may edit their own profile -->
            <q-item
              v-if="!isDefaultUserSession || isAdmin"
              clickable
              :to="{name: 'myprofile'}"
            >
              <q-item-section avatar>
                <q-icon :name="mdiAccountBox"/>
              </q-item-section>
              <q-item-section>
                {{ $t('header.profile.profile_btn_label') }}
              </q-item-section>
            </q-item>
            <q-item clickable @click="reload()">
              <q-item-section avatar>
                <q-icon :name="mdiReload"/>
              </q-item-section>
              <q-item-section>
                {{ $t('header.profile.reload_btn_label') }}
              </q-item-section>
            </q-item>
            <q-item
              v-if="!allowLogback"
              clickable
              @click="clickSwitchUser()"
            >
              <q-item-section avatar>
                <q-icon :name="mdiAccountSwitchOutline"/>
              </q-item-section>
              <q-item-section>
                {{ $t('header.profile.switch_user_btn_label') }}
              </q-item-section>
            </q-item>
            <q-item
              clickable
              @click="logback()"
              v-if="allowLogback"
            >
              <q-item-section avatar>
                <q-icon :name="mdiPower"/>
              </q-item-section>
              <q-item-section>
                {{ $t('header.profile.logback_btn_label') }}
              </q-item-section>
            </q-item>
            <q-item
              clickable
              @click="logout()"
              v-else-if="!isDefaultUserSession"
            >
              <q-item-section avatar>
                <q-icon :name="mdiPower"/>
              </q-item-section>
              <q-item-section>
                {{ $t('header.profile.logout_btn_label') }}
              </q-item-section>
            </q-item>
          </q-list>

        </q-btn-dropdown>
      </div>
    </q-toolbar>
    <q-dialog
      v-model:model-value="showSwitchUserDialog"
    >
      <CLoginCard
        @login-success="handleLoginSuccess"
      />
    </q-dialog>
  </q-header>
</template>

<script>
import { mapGetters, mapMutations } from 'vuex'
import { mdiAccountBox, mdiReload, mdiAlert, mdiPower, mdiGlassCocktail, mdiAccountSwitchOutline, mdiPartyPopper, mdiAccessPoint, mdiGestureTap } from '@mdi/js'
import CLoginCard from '@/components/CLoginCard.vue'
import { logback } from '@/mixins/logback.js'

export default {
  name: 'AppHeader',
  components: { CLoginCard },
  mixins: [logback],
  data: () => {
    return {
      showSwitchUserDialog: false
    }
  },
  methods: {
    ...mapMutations({
      setAuthToken: 'auth/updateToken',
      setCurrentUser: 'auth/setCurrentUser'
    }),
    async logout () {
      await this.$router.push({ name: 'login', query: { logout: 'true' } })
      const defaultUser = await this.$store.dispatch('auth/logoutToDefaultUser')
      this.$router.replace({ name: defaultUser ? 'dashboard' : 'login' })
    },
    clickSwitchUser () {
      this.showSwitchUserDialog = true
    },
    handleLoginSuccess () {
      this.showSwitchUserDialog = false
    },
    reload () {
      let search = location.search
      const addParams = new Set()
      if (this.$q.platform.is.mobile) {
        addParams.add('isMobile')
      }
      if (this.$store.getters['common/showExternalLinksAsQrCode']) {
        addParams.add('isKiosk')
      }
      if (addParams.size > 0) {
        if (!search) {
          search += '?'
        } else {
          search += '&'
        }
        let first = true
        for (const val of addParams) {
          if (!first) {
            search += '&'
          }
          search += val
          first = false
        }
      }
      window.open(location.origin + location.pathname + search, '_self')
    }
  },
  watch: {
    getAdminLevel: {
      handler (newVal, oldVal) {
        if (oldVal > newVal && this.$route.name !== 'dashboard') {
          this.$router.push({ name: 'dashboard' })
        }
      }
    }
  },
  computed: {
    ...mapGetters({
      getAdminLevel: 'auth/getAdminLevel',
      user: 'auth/getUser',
      isLoggedIn: 'auth/isLoggedIn',
      isDefaultUserSession: 'auth/isDefaultUserSession',
      isAdmin: 'auth/isAdmin',
      colors: 'appearance/getNormalColors',
      getProjectName: 'common/getProjectName',
      eventMode: 'common/getEventMode',
      isEventModeRestricted: 'common/isEventModeRestricted',
      hotspot: 'common/getHotspot'
    }),
    username () {
      if (this.isLoggedIn) {
        return this.user.username
      }
      return ''
    }
  },
  setup () {
    return {
      mdiAccountBox,
      mdiPower,
      mdiAlert,
      mdiGlassCocktail,
      mdiReload,
      mdiAccountSwitchOutline,
      mdiPartyPopper,
      mdiAccessPoint,
      mdiGestureTap
    }
  }
}
</script>

<style scoped>

</style>
