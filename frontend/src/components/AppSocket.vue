<template>
  <q-dialog
    v-model:model-value="showReconnectDialog"
    position="top"
    seamless
  >
    <q-banner class="bg-orange text-white" inline-actions rounded>
      {{ $t('component.app_socket.connection_lost', { seconds: secondsTillWebsocketReconnect }) }}
      <template v-slot:avatar>
        <q-icon :name="mdiAlert"
        />
      </template>
      <template v-slot:action>
        <q-btn flat
               :label="$t('component.app_socket.reconnect_btn_label')"
               @click="connectWebsocket()"
        />
      </template>
    </q-banner>
  </q-dialog>
</template>

<script>
import { mapGetters, mapMutations } from 'vuex'
import WebsocketService from '../services/websocket.service.js'
import { mdiAlert } from '@mdi/js'

export default {
  name: 'AppSocket',
  setup () {
    return {
      mdiAlert
    }
  },
  mounted () {
    const vm = this
    WebsocketService.subscribe(this, '/user/topic/cocktailprogress', cocktailProgressMessage => {
      if (cocktailProgressMessage.body === 'DELETE') {
        vm.setCocktailProgress(null)
      } else {
        const progress = JSON.parse(cocktailProgressMessage.body)
        progress.recipe.lastUpdate = new Date(progress.recipe.lastUpdate)
        vm.setCocktailProgress(progress)
      }
    }, true)
    WebsocketService.subscribe(this, '/user/topic/pump/layout', layoutMessage => {
      vm.setPumpLayout(JSON.parse(layoutMessage.body))
    }, true)
    WebsocketService.subscribe(this, '/user/topic/uistateinfos', infoMessage => {
      if (infoMessage.body === 'INVALIDATE_CACHED_RECIPES') {
        if (['publicrecipes', 'myrecipes', 'collection'].includes(this.$route.name)) {
          return
        }
        vm.invalidateCachedRecipes()
      } else if (infoMessage.body === 'INVALIDATE_GLOBAL_SETTINGS') {
        vm.invalidateCachedRecipes()
        vm.$store.dispatch('category/fetchCategories')
        vm.$store.dispatch('common/fetchGlobalSettings').then(() => {
          const redirect = vm.$route.meta.eventModeRedirect
          if (redirect && vm.$store.getters['common/isEventModeRestricted']) {
            vm.$router.replace({ name: redirect })
          }
        })
      }
    }, false)
    WebsocketService.subscribe(this, '/user/topic/wifi', wifiMessage => {
      vm.$store.commit('common/setWifiUpdate', JSON.parse(wifiMessage.body))
    }, true)
    WebsocketService.subscribe(this, '/user/topic/orderqueue', queueMessage => {
      vm.$store.commit('common/setOrderQueue', JSON.parse(queueMessage.body))
    }, true)
  },
  methods: {
    ...mapMutations({
      setCocktailProgress: 'cocktailProgress/setCocktailProgress',
      setPumpLayout: 'pumpLayout/setLayout',
      invalidateCachedRecipes: 'recipes/reset'
    }),
    connectWebsocket () {
      WebsocketService.connectWebsocket()
    },
    disconnectWebsocket () {
      WebsocketService.unsubscribe(this, '/user/topic/cocktailprogress')
      WebsocketService.unsubscribe(this, '/user/topic/pump/layout')
      WebsocketService.unsubscribe(this, '/user/topic/uistateinfos')
      WebsocketService.unsubscribe(this, '/user/topic/wifi')
      WebsocketService.unsubscribe(this, '/user/topic/orderqueue')
      WebsocketService.disconnectWebsocket()
      // only for logged-in sessions
      this.$store.commit('common/setWifiUpdate', { hotspot: null, status: null, known: null })
      this.$store.commit('common/setOrderQueue', [])
    }
  },
  computed: {
    ...mapGetters({
      isLoggedIn: 'auth/isLoggedIn',
      showReconnectDialog: 'websocket/isShowReconnectDialog',
      secondsTillWebsocketReconnect: 'websocket/getSecondsTillWebsocketReconnect'
    })
  },
  watch: {
    isLoggedIn: {
      immediate: true,
      handler (val) {
        if (val) {
          this.connectWebsocket()
        } else {
          this.disconnectWebsocket()
        }
      }
    }
  },
  unmounted () {
    this.disconnectWebsocket()
  }
}
</script>

<style scoped>

</style>
