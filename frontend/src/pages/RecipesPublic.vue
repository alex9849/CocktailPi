<template>
  <q-page class="page-content" padding>
    <div>
      <top-button-arranger :title="$t('page.recipes.all_recipes_headline')">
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
      <div class="q-gutter-xs q-mt-sm" :class="{ 'overflow-auto text-no-wrap': $q.screen.xs }">
        <q-chip
          v-for="category in recipeCategories"
          :key="category.id"
          clickable
          :class="category.id === categoryId ? 'bg-primary text-primary' : 'bg-card-body text-card-body'"
          @click="$router.push(category.id === categoryId ? { name: 'publicrecipes' } : { name: 'publiccategoryrecipes', params: { cid: category.id } })"
        >
          {{ category.name }}
        </q-chip>
      </div>
      <div class="q-py-md">
        <c-recipe-search-list
          :category-id="categoryId"
          ref="recipeSearchList"
        />
      </div>
    </div>
  </q-page>
</template>

<script>
import CRecipeSearchList from '../components/CRecipeSearchList.vue'
import { mapGetters } from 'vuex'
import store from '../store/index.js'
import TopButtonArranger from '@/components/TopButtonArranger.vue'

export default {
  name: 'PublicRecipes',
  components: { TopButtonArranger, CRecipeSearchList },
  async beforeRouteEnter (to, from) {
    to.meta.category = store().getters['category/getCategories']
      .find(x => String(x.id) === String(to.params.cid))
    await store().dispatch('common/fetchDefaultFilter')
    return true
  },
  beforeRouteUpdate (to, from) {
    to.meta.category = store().getters['category/getCategories']
      .find(x => String(x.id) === String(to.params.cid))
    return true
  },
  methods: {
    onRefreshButton () {
      this.$refs.recipeSearchList.onClickSearch()
    }
  },
  computed: {
    ...mapGetters({
      recipeCategories: 'category/getCategories',
      isRecipeCreatorRole: 'auth/isRecipeCreator'
    }),
    categoryId () {
      if (this.$route.meta.category) {
        return this.$route.meta.category.id
      }
      return null
    }
  }
}
</script>

<style scoped>
</style>
