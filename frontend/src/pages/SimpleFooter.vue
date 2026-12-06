<template>
  <q-footer
    v-if="footerLinks.length"
    class="bg-sv-header text-sv-header shadow-3"
    bordered
  >
    <!-- an app-like tab bar only on phone-sized screens, plain buttons elsewhere -->
    <div
      v-if="$q.screen.gt.xs"
      class="page-content row justify-evenly q-pa-sm"
    >
      <q-btn
        v-for="link in footerLinks"
        :key="link.to.name"
        :to="link.to"
        :icon="link.icon"
        :label="link.label"
        no-caps
        no-wrap
        class="col-3 col-md-2"
        :class="isActive(link) ? 'bg-sv-navigation-active text-sv-navigation-active' : 'bg-sv-navigation text-sv-navigation'"
      />
    </div>
    <q-tabs
      v-else
      no-caps
      dense
      align="justify"
      indicator-color="transparent"
    >
      <q-route-tab
        v-for="link in footerLinks"
        :key="link.to.name"
        :to="link.to"
      >
        <q-icon
          :name="link.icon"
          size="24px"
          class="rounded-borders q-px-lg q-py-xs"
          :class="isActive(link) ? 'bg-sv-navigation-active text-sv-navigation-active' : 'bg-sv-navigation text-sv-navigation'"
        />
        <div :class="{ 'text-weight-bold': isActive(link) }">{{ link.label }}</div>
      </q-route-tab>
    </q-tabs>
  </q-footer>
</template>

<script>
import { mdiBookmarkMultiple, mdiBottleTonic, mdiGlassCocktail } from '@mdi/js'
import { mapGetters } from 'vuex'

export default {
  name: 'SimpleFooter',
  methods: {
    // a collection belongs to the collections
    isActive (link) {
      return this.$route.name === link.to.name || (link.to.name === 'simplecollections' && this.$route.name === 'simplecollection')
    }
  },
  computed: {
    ...mapGetters({
      isUser: 'auth/isUser',
      isEventModeRestricted: 'common/isEventModeRestricted'
    }),
    footerLinks () {
      const links = [{
        label: this.$t('simple_footer.collections_btn_label'),
        icon: mdiBookmarkMultiple,
        to: { name: 'simplecollections' }
      }, {
        label: this.$t('simple_footer.recipes_btn_label'),
        icon: mdiGlassCocktail,
        to: { name: 'simplerecipes' }
      }]
      // ingredients can only be ordered
      if (this.isUser) {
        links.push({
          label: this.$t('simple_footer.ingredients_btn_label'),
          icon: mdiBottleTonic,
          to: { name: 'simpleingredientrecipes' }
        })
      }
      const permitted = links.filter(x => !this.isEventModeRestricted || !this.$router.resolve(x.to).meta.eventModeRedirect)
      // a single tab has nothing to switch to (event mode: only the recipes)
      return permitted.length > 1 ? permitted : []
    }
  }
}
</script>
