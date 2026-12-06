<template>
  <q-footer
    v-if="footerLinks.length"
    class="bg-sv-header text-sv-header shadow-3"
    bordered
  >
    <q-tabs
      no-caps
      dense
      align="justify"
      indicator-color="transparent"
      class="sv-nav q-mx-auto"
    >
      <q-route-tab
        v-for="link in footerLinks"
        :key="link.to.name"
        :to="link.to"
        :icon="link.icon"
        :label="link.label"
      />
    </q-tabs>
  </q-footer>
</template>

<script>
import { mdiBookmarkMultiple, mdiBottleTonic, mdiGlassCocktail } from '@mdi/js'
import { mapGetters } from 'vuex'

export default {
  name: 'SimpleFooter',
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

<style scoped>
.sv-nav {
  max-width: 600px;
}

.sv-nav :deep(.q-tab) {
  padding: 6px 0 4px;
}

/* the navigation colours mark the tabs as a pill behind the icon */
.sv-nav :deep(.q-tab__icon) {
  box-sizing: content-box;
  padding: 3px 18px;
  border-radius: 15px;
  background: var(--q-sv-btn-navigation);
  color: var(--q-sv-btn-navigation-text);
}

.sv-nav :deep(.q-tab--active .q-tab__icon) {
  background: var(--q-sv-btn-navigation-active);
  color: var(--q-sv-btn-navigation-active-text);
}
</style>
