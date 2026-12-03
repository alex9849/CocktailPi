<template>
  <app-socket
    ref="appSocket"
  />
  <router-view/>
  <app-donation-disclaimer
    ref="donationDisclaimer"
  />
  <app-qr-link />
  <app-hotspot />
</template>

<style scoped>
</style>

<script>

import { store } from '../store/index.js'
import AppSocket from '@/components/AppSocket.vue'
import AppHotspot from '@/components/AppHotspot.vue'
import AppQrLink from '@/components/AppQrLink.vue'
import AppDonationDisclaimer from '@/components/AppDonationDisclaimer.vue'

export default {
  name: 'LoggedInLayout',
  components: { AppDonationDisclaimer, AppHotspot, AppQrLink, AppSocket },
  beforeRouteEnter (to, from, next) {
    Promise.all([
      store.dispatch('category/fetchCategories'),
      store.dispatch('auth/fetchCurrentUser'),
      store.dispatch('common/fetchGlobalSettings'),
      store.dispatch('auth/fetchDefaultUser')
    ]).then(() => next())
      .catch(() => {
        const query = {
          redirectTo: to.fullPath
        }
        if (!query.redirectTo || query.redirectTo === '/') {
          delete query.redirectTo
        }
        store.dispatch('auth/logout')
          // the stored session isn't valid anymore: with a default user, continue as that user
          .then(() => store.dispatch('auth/loginAsDefaultUser'))
          .then(() => next(to.fullPath), () => next({
            name: 'login',
            query
          }))
      })
  },
  data () {
    return {
      lastActivity: Date.now()
    }
  },
  mounted () {
    // Idle logout: a session with password returns to the default user after its idle time
    for (const event of ['pointerdown', 'keydown', 'wheel']) {
      window.addEventListener(event, this.onActivity, true)
    }
    this.idleTimer = setInterval(this.checkIdle, 1000)
  },
  beforeUnmount () {
    for (const event of ['pointerdown', 'keydown', 'wheel']) {
      window.removeEventListener(event, this.onActivity, true)
    }
    clearInterval(this.idleTimer)
  },
  computed: {
    idleTimeoutMs () {
      const defaultUser = this.$store.getters['auth/getDefaultUser']
      if (this.$store.getters['auth/isDefaultUserSession'] || !defaultUser?.active) {
        return 0
      }
      return defaultUser.idleTimeoutSeconds * 1000
    }
  },
  methods: {
    onActivity () {
      this.lastActivity = Date.now()
    },
    checkIdle () {
      // only the tab the user looks at logs out
      if (!this.idleTimeoutMs || document.visibilityState !== 'visible') {
        this.lastActivity = Date.now()
        return
      }
      if (Date.now() - this.lastActivity > this.idleTimeoutMs) {
        // back to the default user, on the start page of the view
        this.lastActivity = Date.now()
        this.$store.dispatch('auth/logoutToDefaultUser')
          .then(() => this.$router.replace({ name: this.$route.path.startsWith('/simple') ? 'simplerecipes' : 'dashboard' }))
      }
    }
  }
}
</script>
