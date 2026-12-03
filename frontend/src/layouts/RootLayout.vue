<template>
  <q-layout>
    <q-page-container>
        <router-view />
    </q-page-container>
    <app-hotspot />
  </q-layout>
</template>

<script>
import { mapMutations } from 'vuex'
import store from '../store/index.js'
import { setupKeyboard } from '../services/keyboard/content/keyboard/keyboardScript.js'
import AppHotspot from '@/components/AppHotspot.vue'

export default {
  name: 'RootLayout',
  components: { AppHotspot },
  beforeRouteEnter (to, from, next) {
    store().dispatch('appearance/fetchAppearanceSettings')
      .then(x => next())
  },
  created () {
    setupKeyboard()
    let isKiosk = Object.hasOwn(this.$route.query, 'isKiosk')
    let isMobile = Object.hasOwn(this.$route.query, 'isMobile')
    if (this.$route.redirectedFrom) {
      isKiosk |= Object.hasOwn(this.$route.redirectedFrom.query, 'isKiosk')
      isMobile |= Object.hasOwn(this.$route.redirectedFrom.query, 'isMobile')
    }
    this.setShowExternalLinksAsQrCode(!!isKiosk)
    if (isMobile) {
      this.$q.platform.is.mobile = true
    }
    this.setIsKiosk(isKiosk)
  },
  methods: {
    ...mapMutations({
      setShowExternalLinksAsQrCode: 'common/setShowExternalLinksAsQrCode',
      setIsKiosk: 'appearance/setIsKiosk'
    })
  }
}
</script>

<style scoped>

</style>
