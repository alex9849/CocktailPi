<template>
  <q-layout view="hHh LpR fFf" class="bg-black">
    <q-header class="bg-sv-header text-sv-header shadow-3">
      <div class="row justify-between">
        <div class="col-shrink flex items-center">
          <q-toolbar-title class="q-ma-sm items-center flex no-wrap">
            <q-icon
              size="md"
              :name="mdiGlassCocktail"
            />
            <span class="gt-xs q-ml-xs">{{ getProjectName }}</span>
          </q-toolbar-title>
        </div>
        <transition
          appear
          enter-active-class="animated slideInDown"
          leave-active-class="animated slideOutUp"
        >
          <div v-if="hasCocktailProgress" :class="$q.screen.xs ? 'q-px-lg' : 'q-px-xl'" class="col-grow trapezoid-middle bg-sv-cocktailprogress row no-wrap q-col-gutter-sm items-center justify-center">
            <div
              style="height: 100%"
              class="col-grow q-pl-none row items-center justify-center"
            >
              <c-cocktail-progress-bar
                rounded
                stripe
                :dark="color.cocktailProgressDark"
                class="col"
                size="31px"
              />
            </div>
            <transition
              enter-active-class="animated bounceIn"
              leave-active-class="animated bounceOut"
            >
              <div class="col-shrink"
                   v-if="$route.name !== 'simpleorderprogress'"
              >
                <q-btn
                  no-caps flat
                  dense
                  :style="{ 'backgroundColor': progressDetailsColor }"
                  :text-color="progressDetailsTextColor"
                  :aria-label="$t('simple_header.go_to_cocktail_progress_btn_label')"
                  :to="{name: 'simpleorderprogress'}"
                >
                  <span class="gt-xs">{{ $t('simple_header.go_to_cocktail_progress_btn_label') }}</span>
                  <q-icon class="lt-sm" :name="mdiChevronRight" />
                </q-btn>
              </div>
            </transition>
          </div>
        </transition>
        <div class="col-shrink flex items-center">
          <q-btn-dropdown
            noCaps
            unelevated
            :aria-label="$t('simple_header.options_btn_label')"
            class="bg-sv-navigation text-sv-navigation"
          >
            <template v-slot:label>
              <span class="gt-xs">{{ $t('simple_header.options_btn_label') }}</span>
              <q-icon class="lt-sm" :name="mdiMenu" />
            </template>
            <q-list
              separator
              bordered
              style="border-radius: 0px"
            >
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
              <q-item
                clickable
                @click="logback()"
                v-if="allowLogback"
              >
                <q-item-section
                  avatar
                >
                  <q-icon :name="mdiPower"/>
                </q-item-section>
                <q-item-section>
                  {{ $t('simple_header.logback_btn_label') }}
                </q-item-section>
              </q-item>
              <q-item
                v-else
                clickable
                @click="clickSwitchUser()"
              >
                <q-item-section avatar>
                  <q-icon :name="mdiAccountSwitchOutline"/>
                </q-item-section>
                <q-item-section>
                  {{ $t('simple_header.switch_user_btn_label') }}
                </q-item-section>
              </q-item>
              <q-item
                clickable
                @click="() => showLeaveDialog = true"
              >
                <q-item-section avatar>
                  <q-icon :name="mdiExitToApp"/>
                </q-item-section>
                <q-item-section>
                  {{ $t('simple_header.leave_sv_btn_label') }}
                </q-item-section>
              </q-item>
              <q-item
                v-if="!isHideDonationButton"
                clickable
                @click="setShowDonateDialog(true)"
              >
                <q-item-section avatar>
                  <q-icon :name="mdiPiggyBank"/>
                </q-item-section>
                <q-item-section>
                  {{ $t('layout.full_layout.donate_btn_label') }}
                </q-item-section>
              </q-item>
              <q-item>
                <q-item-section class="text-caption text-center">
                  ©%CURRENT_YEAR% Alexander Liggesmeyer
                </q-item-section>
              </q-item>
            </q-list>
          </q-btn-dropdown>
        </div>
      </div>
    </q-header>
    <c-question
      :ok-button-text="$t('simple_header.leave_sv_dialog.yes_btn_label')"
      ok-color="green"
      :abort-button-text="$t('simple_header.leave_sv_dialog.no_btn_label')"
      @clickOk="$router.push({name: 'dashboard'})"
      @clickAbort="showLeaveDialog = false"
      v-model:show="showLeaveDialog"
      :question="$t('simple_header.leave_sv_dialog.headline')"
    />
    <q-page-container class="bg-sv-background text-sv-background">
      <router-view />
    </q-page-container>
    <q-dialog
      v-model:model-value="showSwitchUserDialog"
    >
      <CLoginCard
        @login-success="handleLoginSuccess"
      />
    </q-dialog>
    <simple-footer />
  </q-layout>
</template>

<style scoped>
.trapezoid-middle {
  clip-path: polygon(0% 0%, 100% 0%, calc(100% - 40px) 100%, 40px 100%);
}
</style>

<script>

import SimpleFooter from '@/pages/SimpleFooter.vue'
import { mapGetters, mapMutations } from 'vuex'
import CCocktailProgressBar from '@/components/CCocktailProgressBar.vue'
import CQuestion from '@/components/CQuestion.vue'
import { colors } from 'quasar'
import { mdiGlassCocktail, mdiAccountSwitchOutline, mdiPower, mdiExitToApp, mdiAccessPoint, mdiChevronRight, mdiMenu, mdiPiggyBank } from '@mdi/js'
import CLoginCard from '@/components/CLoginCard.vue'
import { logback } from '@/mixins/logback.js'

export default {
  name: 'SimpleTouchLayout',
  components: { CLoginCard, CQuestion, CCocktailProgressBar, SimpleFooter },
  mixins: [logback],
  data: () => {
    return {
      showLeaveDialog: false,
      showSwitchUserDialog: false
    }
  },
  created () {
    this.mdiGlassCocktail = mdiGlassCocktail
    this.mdiAccountSwitchOutline = mdiAccountSwitchOutline
    this.mdiPower = mdiPower
    this.mdiExitToApp = mdiExitToApp
    this.mdiAccessPoint = mdiAccessPoint
    this.mdiChevronRight = mdiChevronRight
    this.mdiMenu = mdiMenu
    this.mdiPiggyBank = mdiPiggyBank
  },
  methods: {
    ...mapMutations({ setShowDonateDialog: 'common/setShowDonateDialog' }),
    clickSwitchUser () {
      this.showSwitchUserDialog = true
    },
    handleLoginSuccess () {
      this.showSwitchUserDialog = false
    }
  },
  computed: {
    ...mapGetters({
      hasCocktailProgress: 'cocktailProgress/hasCocktailProgress',
      color: 'appearance/getSvColors',
      getProjectName: 'common/getProjectName',
      hotspot: 'common/getHotspot',
      isHideDonationButton: 'common/isHideDonationButton'
    }),
    progressDetailsColor () {
      if (this.color.cocktailProgressDark) {
        return colors.lighten(this.color.cocktailProgress, 20)
      } else {
        return colors.lighten(this.color.cocktailProgress, -10)
      }
    },
    progressDetailsTextColor () {
      if (this.color.cocktailProgressDark) {
        return 'white'
      } else {
        return 'black'
      }
    }
  }
}
</script>
