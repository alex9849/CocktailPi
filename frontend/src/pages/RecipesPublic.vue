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
      <q-tabs
        :model-value="categoryId ?? 'all'"
        @update:model-value="onSelectCategory"
        :dark="color.cardBodyDark"
        class="bg-card-body text-card-body rounded-borders q-mt-sm"
        active-class="bg-primary text-primary"
        no-caps
        outside-arrows
        mobile-arrows
      >
        <q-tab
          name="all"
          :label="$t('page.recipes.all_categories')"
        />
        <q-tab
          v-for="category in recipeCategories"
          :key="category.id"
          :name="category.id"
          :label="category.name"
        />
      </q-tabs>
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
    onSelectCategory (id) {
      this.$router.push(id === 'all' ? { name: 'publicrecipes' } : { name: 'publiccategoryrecipes', params: { cid: id } })
    },
    onRefreshButton () {
      this.$refs.recipeSearchList.onClickSearch()
    }
  },
  computed: {
    ...mapGetters({
      recipeCategories: 'category/getCategories',
      color: 'appearance/getNormalColors',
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
