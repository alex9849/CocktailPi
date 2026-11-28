<template>
  <q-page class="page-content" padding>
    <h5>{{ $t('page.recipes.my_recipes_headline') }}</h5>
    <top-button-arranger>
      <q-btn
        v-if="isRecipeCreatorRole"
        color="positive"
        :label="$t('page.recipes.create_recipe_btn_label')"
        no-caps
        :to="{name: 'recipeadd'}"
      />
      <q-btn
        color="info"
        :label="$t('page.recipes.refresh_btn_label')"
        no-caps
        @click="onRefreshButton"
      />
    </top-button-arranger>
    <div class="q-py-md">
      <c-recipe-search-list
        :only-own-recipes="true"
        ref="recipeSearchList"
      />
    </div>
  </q-page>
</template>

<script>
import CRecipeSearchList from '../components/CRecipeSearchList.vue'
import TopButtonArranger from '@/components/TopButtonArranger.vue'
import { mapGetters } from 'vuex'
import store from '../store/index.js'

export default {
  name: 'OwnRecipes',
  components: { TopButtonArranger, CRecipeSearchList },
  async beforeRouteEnter (to, from, next) {
    await store().dispatch('common/fetchDefaultFilter')
    next()
  },
  computed: {
    ...mapGetters({
      isRecipeCreatorRole: 'auth/isRecipeCreator'
    })
  },
  methods: {
    onRefreshButton () {
      this.$refs.recipeSearchList.onClickSearch()
    }
  }
}
</script>

<style scoped>

</style>
