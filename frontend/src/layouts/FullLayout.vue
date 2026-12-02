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
        <q-expansion-item
          :dark="colors.sidebarDark"
          v-for="(section, index) in permittedSidebarItems"
          :label="section.label"
          :icon="section.icon"
          :key="index"
          expand-separator
          default-opened
        >
          <q-item
            v-for="(subsection, subindex) in section.subSections"
            style="padding-top: 5px; padding-bottom: 5px; min-height: 30px;"
            active-class="bg-navigation-active text-navigation-active"
            :inset-level="0.4"
            :key="subindex"
            clickable
            :exact="subsection.exact"
            @click="() => {
                if(!desktopMode) {
                  leftDrawerOpen = false;
                }
              }"
            :to="subsection.to"
          >
            <q-item-section avatar style="min-width: 0">
              <q-icon :name="mdiChevronRight"/>
            </q-item-section>
            <q-item-section>
              {{ subsection.label }}
            </q-item-section>
          </q-item>
        </q-expansion-item>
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
  mdiChevronRight,
  mdiCogs,
  mdiEarth,
  mdiGithub,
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
      categories: [],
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
    this.mdiChevronRight = mdiChevronRight
    this.mdiPiggyBank = mdiPiggyBank
    this.mdiGlassCocktail = mdiGlassCocktail
  },
  unmounted () {
    window.removeEventListener('resize', this.handleResize)
  },
  watch: {
    recipeCategories: {
      immediate: true,
      handler (newValue) {
        this.categories = newValue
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
      recipeCategories: 'category/getCategories',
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
      const sidebarItems = []
      for (const item of this.sidebarItems) {
        if (item.reqLevel <= this.getAdminLevel) {
          sidebarItems.push({
            ...item,
            subSections: item.subSections
              .filter(x => x.reqLevel <= this.getAdminLevel)
              .filter(x => !this.isEventModeRestricted || !this.$router.resolve(x.to).meta.eventModeRedirect)
          })
        }
      }
      return sidebarItems
    },
    sidebarItems () {
      const sidebarItems = [
        {
          label: this.$t('layout.full_layout.sidebar.me.label').toUpperCase(),
          icon: mdiAccount,
          reqLevel: Role.CATALOG,
          subSections: [
            {
              reqLevel: Role.CATALOG,
              label: this.$t('layout.full_layout.sidebar.me.dashboard'),
              to: { name: 'dashboard' },
              exact: false
            }, {
              reqLevel: Role.CATALOG,
              label: this.$t('layout.full_layout.sidebar.me.simple_view'),
              to: { name: this.isEventModeRestricted ? 'simplerecipes' : 'simplecollections' },
              exact: false
            }, {
              reqLevel: Role.USER,
              label: this.$t('layout.full_layout.sidebar.me.bar'),
              to: { name: 'bar' },
              exact: false
            }, {
              reqLevel: Role.PUMP_INGREDIENT_EDITOR,
              label: this.$t('layout.full_layout.sidebar.me.shopping_advisor'),
              to: { name: 'shoppingadvisor' },
              exact: false
            }, {
              reqLevel: Role.CATALOG,
              label: this.$t('layout.full_layout.sidebar.me.collections'),
              to: { name: 'collections' },
              exact: false
            }, {
              label: this.$t('layout.full_layout.sidebar.me.my_recipes'),
              reqLevel: Role.RECIPE_CREATOR,
              to: { name: 'myrecipes' },
              exact: false
            }, {
              reqLevel: Role.USER,
              label: this.$t('layout.full_layout.sidebar.me.order_history'),
              to: { name: 'orderhistory' },
              exact: false
            }
          ]
        }, {
          label: this.$t('layout.full_layout.sidebar.cocktails.label').toUpperCase(),
          icon: mdiEarth,
          reqLevel: Role.CATALOG,
          subSections: [
            {
              label: this.$t('layout.full_layout.sidebar.cocktails.category_all'),
              to: { name: 'publicrecipes' },
              exact: true,
              reqLevel: Role.CATALOG
            }, {
              label: this.$t('layout.full_layout.sidebar.cocktails.ingredients'),
              to: { name: 'ingredientrecipes' },
              exact: true,
              reqLevel: Role.USER
            }
          ]
        }, {
          label: this.$t('layout.full_layout.sidebar.administration.label').toUpperCase(),
          icon: mdiCogs,
          reqLevel: Role.ADMIN,
          subSections: [
            {
              label: this.$t('layout.full_layout.sidebar.administration.user_mgmt'),
              reqLevel: Role.ADMIN,
              to: { name: 'usermanagement' },
              exact: false
            }, {
              label: this.$t('layout.full_layout.sidebar.administration.ingredient_mgmt'),
              reqLevel: Role.ADMIN,
              to: { name: 'ingredientmanagement' },
              exact: false
            }, {
              label: this.$t('layout.full_layout.sidebar.administration.category_mgmt'),
              reqLevel: Role.ADMIN,
              to: { name: 'categorymanagement' },
              exact: false
            }, {
              label: this.$t('layout.full_layout.sidebar.administration.gpio_mgmt'),
              reqLevel: Role.SUPER_ADMIN,
              to: { name: 'gpiomanagement' },
              exact: false
            }, {
              label: this.$t('layout.full_layout.sidebar.administration.pump_mgmt'),
              reqLevel: Role.ADMIN,
              to: { name: 'pumpmanagement' },
              exact: false
            }, {
              label: this.$t('layout.full_layout.sidebar.administration.glass_mgmt'),
              reqLevel: Role.ADMIN,
              to: { name: 'glassmanagement' },
              exact: false
            }, {
              label: this.$t('layout.full_layout.sidebar.administration.event_mgmt'),
              reqLevel: Role.SUPER_ADMIN,
              to: { name: 'eventmanagement' },
              exact: false
            }, {
              label: this.$t('layout.full_layout.sidebar.administration.system_mgmt'),
              reqLevel: Role.ADMIN,
              to: { name: 'systemmanagement' },
              exact: false
            }, {
              label: this.$t('layout.full_layout.sidebar.administration.import_export'),
              reqLevel: Role.ADMIN,
              to: { name: 'importexport' },
              exact: false
            }
          ]
        }
      ]

      sidebarItems[1].subSections = [
        {
          label: this.$t('layout.full_layout.sidebar.cocktails.category_all'),
          to: { name: 'publicrecipes' },
          exact: true,
          reqLevel: Role.CATALOG
        }
      ]
      for (const category of this.categories) {
        sidebarItems[1].subSections.push({
          label: category.name,
          reqLevel: Role.CATALOG,
          to: { name: 'publiccategoryrecipes', params: { cid: category.id } },
          exact: true
        })
      }
      sidebarItems[1].subSections.push({
        label: this.$t('layout.full_layout.sidebar.cocktails.ingredients'),
        to: { name: 'ingredientrecipes' },
        exact: true,
        reqLevel: Role.USER
      })

      return sidebarItems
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
