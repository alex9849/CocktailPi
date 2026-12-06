<template>
  <c-simple-recipes-filter-drawer
    v-model:filter="filter"
    @clickSearch="onClickSearch"
  />
  <q-infinite-scroll
    @load="onLoad"
    :offset="2000"
    ref="infiniteScroll"
    :disable="disableLoading"
  >
    <c-simple-recipe-list :recipes="recipes" />
    <template v-slot:loading>
      <div class="row justify-center q-my-md">
        <q-spinner size="50px" />
      </div>
    </template>
  </q-infinite-scroll>
</template>

<script>
import CSimpleRecipeList from '@/components/CSimpleRecipeList.vue'
import CSimpleRecipesFilterDrawer from '@/components/CSimpleRecipesFilterDrawer.vue'
import JsUtils from '@/services/JsUtils.js'
import { mapActions, mapGetters, mapMutations } from 'vuex'

// the cached infinite list of CRecipeSearchList, with the filter in the route
export default {
  name: 'SimpleRecipesSearchList',
  components: { CSimpleRecipesFilterDrawer, CSimpleRecipeList },
  props: {
    collectionId: Number
  },
  emits: ['empty'],
  data () {
    return {
      disableLoading: true,
      filter: this.routeFilter()
    }
  },
  mounted () {
    this.disableLoading = false
    this.updateRoute()
  },
  beforeUnmount () {
    this.setScrollPosition(window.scrollY)
    this.$refs.infiniteScroll.stop()
  },
  methods: {
    ...mapMutations('recipes', ['setScrollPosition', 'setApplicableRoute', 'reset']),
    ...mapActions('recipes', ['fetchRecipes']),
    routeFilter () {
      const query = this.$route.query
      const filter = {
        query: query.query || '',
        fabricable: query.fabricable || '',
        containsIngredients: [query.containsIngredients || []].flat(),
        orderBy: query.orderBy
      }
      const defaultFilter = this.$store.getters['common/getDefaultFilter']
      if (defaultFilter.enable && !Object.keys(query).length) {
        filter.fabricable = defaultFilter.filter.fabricable
      }
      return filter
    },
    loadCache () {
      if (this.isCachedRoute(this.$route)) {
        // delay by 2 ticks, because the router's scroll behaviour otherwise overwrites it
        this.$nextTick(() => {
          this.$nextTick(() => window.scrollTo({ top: this.scrollPosition, behavior: 'instant' }))
        })
        this.$refs.infiniteScroll.setIndex(this.pagination.page)
      } else {
        this.reset()
        this.setApplicableRoute(this.$route)
        this.$refs.infiniteScroll.reset()
      }
      this.$refs.infiniteScroll.resume()
      this.$refs.infiniteScroll.poll()
    },
    onLoad (index, done) {
      if (this.pagination.totalPages < index) {
        done(true)
        return
      }
      // the applied filter, not the one that is just being edited in the drawer
      const filter = this.routeFilter()
      this.fetchRecipes({
        page: index,
        filter,
        collectionId: this.collectionId,
        orderBy: filter.orderBy,
        route: this.$route
      }).then(() => done())
    },
    onClickSearch () {
      window.scrollTo({ top: 0 })
      this.reset()
      this.updateRoute()
    },
    updateRoute () {
      const query = JsUtils.cleanObject({ ...this.filter })
      this.$router.replace({ name: this.$route.name, query })
        .then(this.loadCache)
    }
  },
  watch: {
    // the backend reports no page at all for an empty result
    'pagination.totalPages': {
      handler (value) {
        this.$emit('empty', value === 0)
      },
      immediate: true
    }
  },
  computed: {
    ...mapGetters('recipes', ['pagination', 'scrollPosition', 'isCachedRoute']),
    ...mapGetters({
      recipes: 'recipes/cachedRecipes'
    })
  }
}
</script>
