<template>
  <q-layout view="hHh LpR fFf">
    <AppHeader>
      <template v-slot:left>
        <q-btn
          v-if="!desktopMode"
          flat
          dense
          round
          icon="menu"
          :aria-label="$t('layout.full_layout.menu_btn_label')"
          @click="leftDrawerOpen = !leftDrawerOpen"
        />
      </template>
    </AppHeader>
    <q-drawer
      :dark="colors.sidebarDark"
      :width="250"
      v-model="leftDrawerOpen"
      :behavior="desktopMode? 'desktop':'mobile'"
      persistent
      class="bg-sidebar shadow-5"
    >
      <q-list>
        <template
          v-for="section in permittedSidebarItems"
          :key="section.key"
        >
          <q-item
            v-if="section.to"
            clickable
            active-class="bg-navigation-active text-navigation-active"
            :to="section.to"
            @click="closeDrawerOnMobile"
          >
            <q-item-section avatar>
              <q-icon :name="section.icon"/>
            </q-item-section>
            <q-item-section>
              {{ section.label }}
            </q-item-section>
          </q-item>
          <q-expansion-item
            v-else
            :dark="colors.sidebarDark"
            :label="section.label"
            :icon="section.icon"
            :model-value="openedSection === section.key"
            @update:model-value="open => openedSection = open ? section.key : null"
            expand-separator
          >
            <q-item
              v-for="subsection in section.subSections"
              style="padding-top: 5px; padding-bottom: 5px; min-height: 30px;"
              active-class="bg-navigation-active text-navigation-active"
              :inset-level="0.4"
              :key="subsection.label"
              clickable
              :to="subsection.to"
              @click="closeDrawerOnMobile"
            >
              <q-item-section avatar style="min-width: 0">
                <q-icon :name="mdiChevronRight"/>
              </q-item-section>
              <q-item-section>
                {{ subsection.label }}
              </q-item-section>
            </q-item>
          </q-expansion-item>
        </template>
      </q-list>
      <q-card
        flat
        square
        :style="sidebarStyle"
      >
        <q-card-section>
          <div class="row justify-center text-h6 items-center">
            <q-icon
              size="md"
              :name="mdiGlassCocktail"
            />
            {{ getProjectName }}
          </div>
          <div class="row justify-center text-subtitle1">
            v%MAVEN_PROJECT_VERSION%
          </div>
          <div class="row justify-center text-subtitle2">©%CURRENT_YEAR% Alexander Liggesmeyer</div>
          <div
            class="row justify-center"
            v-if="!isHideProjectLinks"
          >
            <q-btn
              v-for="link in projectLinks"
              :key="link.link"
              round
              dense
              flat
              @click="openExternalLink(link.link)"
              :icon="link.icon"
            />
          </div>
          <div
            v-if="!isHideDonationButton"
            class="row justify-center"
          >
            <q-btn
              :label="$t('layout.full_layout.donate_btn_label')"
              :icon="mdiPiggyBank"
              color="orange-7"
              @click="clickDonate"
            />
          </div>
        </q-card-section>
      </q-card>

    </q-drawer>

    <q-page-container class="justify-center bg-background text-background">
      <router-view/>
      <c-cocktail-progress-toast />
    </q-page-container>
    <c-cocktail-progress-dialog />
  </q-layout>
</template>

<script>
import AppHeader from '../components/AppHeader.vue'
import CCocktailProgressToast from '@/components/CCocktailProgressToast.vue'
import CCocktailProgressDialog from '@/components/CCocktailProgressDialog.vue'
import {
  mdiAccount,
  mdiBottleWine,
  mdiChevronRight,
  mdiChip,
  mdiCogs,
  mdiEarth,
  mdiGestureTap,
  mdiGithub,
  mdiLibraryShelves,
  mdiViewDashboardOutline,
  mdiLinkedin,
  mdiPiggyBank,
  mdiWeb,
  mdiGlassCocktail
} from '@mdi/js'
import { mapGetters, mapMutations } from 'vuex'
import { Role } from '@/models/Role.js'

export default {
  name: 'FullLayout',

  components: { AppHeader, CCocktailProgressToast, CCocktailProgressDialog },

  data () {
    return {
      desktopModeBreakPoint: 1024,
      leftDrawerOpen: false,
      windowWidth: 0,
      openedSection: null,
      projectLinks: [{
        icon: mdiGithub,
        link: 'https://github.com/alex9849/CocktailPi/'
      }, {
        icon: mdiWeb,
        link: 'https://cocktailpi.org/'
      }, {
        icon: mdiLinkedin,
        link: 'https://www.linkedin.com/in/alexander-liggesmeyer/'
      }, {
        icon: mdiAccount,
        link: 'https://alexander.liggesmeyer.net/'
      }
      ]
    }
  },
  created () {
    window.addEventListener('resize', this.handleResize)
    this.handleResize()
    this.openedSection = this.activeSectionKey ?? this.permittedSidebarItems.find(item => item.subSections)?.key
    this.mdiChevronRight = mdiChevronRight
    this.mdiPiggyBank = mdiPiggyBank
    this.mdiGlassCocktail = mdiGlassCocktail
  },
  unmounted () {
    window.removeEventListener('resize', this.handleResize)
  },
  watch: {
    // only the group of the current page is open; the others are opened by hand
    activeSectionKey (key) {
      if (key) {
        this.openedSection = key
      }
    }
  },
  methods: {
    ...mapMutations({
      setShowDonateDialog: 'common/setShowDonateDialog',
      openExternalLink: 'common/openExternalLink'
    }),
    clickDonate () {
      this.setShowDonateDialog(true)
    },
    closeDrawerOnMobile () {
      if (!this.desktopMode) {
        this.leftDrawerOpen = false
      }
    },
    handleResize () {
      this.windowWidth = window.innerWidth
      if (this.windowWidth > this.desktopModeBreakPoint) {
        this.leftDrawerOpen = true
      }
    }
  },
  computed: {
    ...mapGetters({
      getUser: 'auth/getUser',
      getAdminLevel: 'auth/getAdminLevel',
      colors: 'appearance/getNormalColors',
      isHideDonationButton: 'common/isHideDonationButton',
      isHideProjectLinks: 'common/isHideProjectLinks',
      getProjectName: 'common/getProjectName',
      isEventModeRestricted: 'common/isEventModeRestricted'
    }),
    sidebarStyle () {
      return {
        backgroundColor: this.colors.sidebar//,
        // color: this.colors.sidebarText
      }
    },
    desktopMode () {
      return this.windowWidth > this.desktopModeBreakPoint
    },
    permittedSidebarItems () {
      return this.sidebarItems
        .filter(item => item.reqLevel <= this.getAdminLevel)
        .map(item => item.to
          ? item
          : {
              ...item,
              subSections: item.subSections
                .filter(x => x.reqLevel <= this.getAdminLevel)
                .filter(x => !this.isEventModeRestricted || !this.$router.resolve(x.to).meta.eventModeRedirect)
            })
        .filter(item => item.to || item.subSections.length > 0)
    },
    activeSectionKey () {
      // the dashboard is no group: the first group is open there
      return this.permittedSidebarItems
        .filter(item => item.key !== 'dashboard')
        .find(item => (item.subSections ?? [item]).some(x => this.$route.path.startsWith(this.$router.resolve(x.to).path)))?.key
    },
    sidebarItems () {
      const t = key => this.$t('layout.full_layout.sidebar.' + key)
      return [
        {
          key: 'dashboard',
          label: t('dashboard'),
          icon: mdiViewDashboardOutline,
          reqLevel: Role.CATALOG,
          to: { name: 'dashboard' }
        }, {
          key: 'simpleview',
          label: t('simple_view'),
          icon: mdiGestureTap,
          reqLevel: Role.CATALOG,
          to: { name: this.isEventModeRestricted ? 'simplerecipes' : 'simplecollections' }
        }, {
          key: 'cocktails',
          label: t('cocktails.label'),
          icon: mdiEarth,
          reqLevel: Role.CATALOG,
          subSections: [
            { reqLevel: Role.CATALOG, label: t('cocktails.recipes'), to: { name: 'publicrecipes' } },
            { reqLevel: Role.USER, label: t('cocktails.single_ingredients'), to: { name: 'ingredientrecipes' } },
            { reqLevel: Role.CATALOG, label: t('cocktails.collections'), to: { name: 'collections' } },
            { reqLevel: Role.USER, label: t('cocktails.order_history'), to: { name: 'orderhistory' } }
          ]
        }, {
          key: 'bar',
          label: t('bar.label'),
          icon: mdiBottleWine,
          reqLevel: Role.USER,
          subSections: [
            { reqLevel: Role.USER, label: t('bar.bar'), to: { name: 'bar' } },
            { reqLevel: Role.PUMP_INGREDIENT_EDITOR, label: t('bar.shopping_advisor'), to: { name: 'shoppingadvisor' } }
          ]
        }, {
          key: 'library',
          label: t('library.label'),
          icon: mdiLibraryShelves,
          reqLevel: Role.ADMIN,
          subSections: [
            { reqLevel: Role.ADMIN, label: t('library.ingredients'), to: { name: 'ingredientmanagement' } },
            { reqLevel: Role.ADMIN, label: t('library.categories'), to: { name: 'categorymanagement' } },
            { reqLevel: Role.ADMIN, label: t('library.glasses'), to: { name: 'glassmanagement' } }
          ]
        }, {
          key: 'machine',
          label: t('machine.label'),
          icon: mdiChip,
          reqLevel: Role.ADMIN,
          subSections: [
            { reqLevel: Role.ADMIN, label: t('machine.pumps'), to: { name: 'pumpmanagement' } },
            { reqLevel: Role.SUPER_ADMIN, label: t('machine.gpio'), to: { name: 'gpiomanagement' } },
            { reqLevel: Role.SUPER_ADMIN, label: t('machine.events'), to: { name: 'eventmanagement' } }
          ]
        }, {
          key: 'administration',
          label: t('administration.label'),
          icon: mdiCogs,
          reqLevel: Role.ADMIN,
          subSections: [
            { reqLevel: Role.ADMIN, label: t('administration.users'), to: { name: 'usermanagement' } },
            { reqLevel: Role.ADMIN, label: t('administration.event_mode'), to: { name: 'systemeventmode' } },
            { reqLevel: Role.ADMIN, label: t('administration.settings'), to: { name: 'systemmanagement' } }
          ]
        }
      ]
    }
  }
}
</script>

<style scoped>
a {
  text-decoration: none;
  color: inherit;
}
</style>
