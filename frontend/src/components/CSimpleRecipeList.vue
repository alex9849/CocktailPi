<template>
  <div>
    <c-make-cocktail-dialog
      :recipe="orderDialog.recipe"
      v-if="!!orderDialog.recipe"
      v-model:show="orderDialog.show"
      simple
      @postOrder="onPostOrder"
    />
    <div
      class="row justify-center"
      :class="$q.screen.xs ? 'q-col-gutter-sm' : 'q-col-gutter-lg'"
    >
      <div
        class="col-6 col-sm-4 col-md-3"
        :style="$q.screen.gt.md && 'width: 20%'"
        v-for="recipe in recipes"
        :key="recipe.id"
      >
        <c-simple-recipe-card
          style="height: 100%"
          :recipe="recipe"
          :is-ingredient-recipe="isIngredientRecipe"
          :dense="dense"
          :loading="orderDialog.loadingId === recipe.id"
          :class="{'disabled': orderDialog.loadingId !== null, 'clickable': isUser}"
          @click="isUser && openOrderDialog(recipe)"
        />
      </div>
    </div>
  </div>
</template>

<script>
import CSimpleRecipeCard from '@/components/CSimpleRecipeCard.vue'
import CMakeCocktailDialog from '@/components/CMakeCocktailDialog.vue'
import RecipeService from '@/services/recipe.service.js'
import { mapGetters } from 'vuex'
export default {
  name: 'CSimpleRecipeList',
  components: { CMakeCocktailDialog, CSimpleRecipeCard },
  props: {
    isIngredientRecipe: {
      type: Boolean,
      default: false
    },
    recipes: {
      type: Array,
      required: true
    },
    dense: {
      type: Boolean,
      default: false
    }
  },
  data: () => {
    return {
      orderDialog: {
        recipe: '',
        show: false,
        loadingId: null
      }
    }
  },
  computed: {
    // catalog users can't order
    ...mapGetters({
      isUser: 'auth/isUser'
    })
  },
  watch: {
    'orderDialog.show': {
      handler (newValue) {
        if (!newValue) {
          this.orderDialog.recipe = ''
        }
      }
    }
  },
  methods: {
    onPostOrder () {
      this.$router.push({ name: 'simpleorderprogress' })
    },
    openOrderDialog (recipe) {
      if (this.orderDialog.loadingId !== null) {
        return
      }
      this.orderDialog.loadingId = recipe.id
      RecipeService.getRecipe(recipe.id, recipe.type === 'ingredientrecipe')
        .then(recipe => {
          this.orderDialog.recipe = Object.assign({}, recipe)
          this.orderDialog.show = true
        }).finally(() => {
          this.orderDialog.loadingId = null
        })
    }
  }
}
</script>

<style scoped>
</style>
