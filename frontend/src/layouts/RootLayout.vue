<template>
  <q-layout>
    <q-page-container>
        <router-view />
    </q-page-container>
  </q-layout>
</template>

<script>
import { mapGetters, mapMutations } from 'vuex'
import store from '../store/index.js'
import { setKeyboardAccent, setupKeyboard } from '../services/keyboard/content/keyboard/keyboardScript.js'

export default {
  name: 'RootLayout',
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
  computed: {
    ...mapGetters({
      normalColors: 'appearance/getNormalColors',
      svColors: 'appearance/getSvColors'
    }),
    // The on-screen keyboard takes the primary button colour of the active mode as accent; light or dark it picks
    // from the page itself
    keyboardAccent () {
      const colors = this.$route.path.startsWith('/simple') ? this.svColors : this.normalColors
      return { color: colors.btnPrimary, text: colors.btnPrimaryText }
    }
  },
  watch: {
    keyboardAccent: {
      immediate: true,
      handler (accent) {
        setKeyboardAccent(accent.color, accent.text)
      }
    }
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
