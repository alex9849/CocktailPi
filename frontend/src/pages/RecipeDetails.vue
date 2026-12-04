<template>
  <q-page class="page-content" padding>
    <div class="row no-wrap items-center q-col-gutter-sm q-mb-md">
      <div class="col" style="overflow-wrap: anywhere">
        <h5 class="q-mb-none">{{ recipe.name }}</h5>
        <q-breadcrumbs separator="/" class="text-orange" active-color="secondary">
          <q-breadcrumbs-el :label="$t('page.recipe_details.breadcrumb')" :to="lastRecipeListRoute || { name: 'publicrecipes' }"/>
          <q-breadcrumbs-el :label="recipe.name" />
        </q-breadcrumbs>
      </div>
      <div class="col-auto row no-wrap items-center q-gutter-sm">
        <q-btn
          v-if="canEdit"
          round
          dense
          color="card-body"
          text-color="card-body"
          icon="more_vert"
          :aria-label="$t('page.recipe_details.more_btn_label')"
          :loading="deleting"
        >
          <q-menu class="bg-card-body text-card-body" :dark="color.cardBodyDark">
            <q-list :dark="color.cardBodyDark">
              <q-item clickable v-close-popup @click="deleteDialog = true">
                <q-item-section avatar>
                  <q-icon name="delete" />
                </q-item-section>
                <q-item-section>{{ $t('page.recipe_details.delete_btn_label') }}</q-item-section>
              </q-item>
              <q-separator :dark="color.cardBodyDark" />
              <q-item dense class="text-caption items-center">
                {{ $t('page.recipe_details.recipe_id', { id: recipe.id }) }}
              </q-item>
            </q-list>
          </q-menu>
        </q-btn>
        <c-recipe-collections-button
          v-if="loaded && isUserRole && !isEventModeRestricted"
          v-model="collections"
          :recipe-id="recipe.id"
          :disable="deleting"
        />
        <q-btn
          v-if="canEdit"
          no-caps
          color="card-body"
          text-color="card-body"
          icon="edit"
          :label="isPhone ? undefined : $t('page.recipe_details.edit_btn_label')"
          :to="{name: 'recipeedit', params: {id: recipe.id}}"
          :disable="deleting"
        />
        <q-btn
          v-if="!isPhone"
          no-caps
          color="primary"
          text-color="primary"
          :icon="orderBtn.icon"
          :label="orderBtn.label"
          :disable="deleting"
          @click="showMakeCocktailDialog = true"
        />
      </div>
    </div>
    <div class="row q-col-gutter-md items-start">
      <div class="col-12 col-sm-4 col-lg-5">
        <q-card class="bg-card-body text-card-body" :dark="color.cardBodyDark">
          <q-img
            v-if="recipe.hasImage"
            :src="$store.getters['auth/getFormattedServerAddress'] + '/api/recipe/' + recipe.id + '/image?timestamp=' + recipe.lastUpdate.getTime() + '&width=1000'"
            :ratio="imageHeight ? undefined : 16/10"
            :height="imageHeight"
            placeholder-src="~@/assets/cocktail-solid.png"
          />
          <q-img
            v-else
            src="~@/assets/cocktail-solid.png"
            :ratio="imageHeight ? undefined : 16/10"
            :height="imageHeight"
            fit="contain"
            class="bg-grey-6"
          />
          <q-card-section :class="{ 'text-center': isPhone }">
            <q-chip
              square
              dense
              :ripple="false"
              class="q-ma-none"
              :color="STATUS[recipeStatus].color"
              text-color="black"
              :icon="STATUS[recipeStatus].icon"
              data-test="recipe-status"
            >
              {{ recipeStatusLabel }}
            </q-chip>
            <div v-if="missingGroups.length" class="text-caption q-mt-xs">
              {{ $t('page.recipe_details.status_missing', { names: missingGroups.map(x => x.name).join(', ') }) }}
            </div>
            <div class="row items-center q-gutter-x-md q-mt-xs" :class="{ 'justify-center': isPhone }">
              <div>
                <q-icon name="local_bar" size="18px" />
                {{ alcoholLabel }}
              </div>
              <div v-if="recipe.defaultGlass">
                <q-icon name="wine_bar" size="18px" />
                {{ $t('page.recipe_details.glass_label', { ml: recipe.defaultGlass.size, glass: recipe.defaultGlass.name }) }}
              </div>
            </div>
            <template v-if="recipe.categories.length">
              <div class="text-subtitle2 q-mt-md">{{ $t('page.recipe_details.category_headline') }}</div>
              <q-chip
                v-for="cat in recipe.categories"
                :key="cat.id"
                outline
                clickable
                :dark="color.cardBodyDark"
                icon="label"
                class="text-card-body"
                :label="cat.name"
                @click="$router.push({ name: 'publiccategoryrecipes', params: { cid: cat.id } })"
              />
            </template>
            <template v-if="collections.length && !isEventModeRestricted">
              <div class="text-subtitle2 q-mt-md">{{ $t('page.recipe_details.collections_headline') }}</div>
              <q-chip
                v-for="collection in collections"
                :key="collection.id"
                outline
                clickable
                :dark="color.cardBodyDark"
                icon="bookmark_border"
                class="text-card-body"
                :label="collection.name"
                data-test="recipe-collection-chip"
                @click="$router.push({ name: 'collection', params: { id: collection.id } })"
              />
            </template>
          </q-card-section>
        </q-card>
      </div>
      <div class="col-12 col-sm-8 col-lg-7">
        <q-card class="bg-card-body text-card-body" :dark="color.cardBodyDark">
          <q-card-section>
            <div class="text-h6 q-mb-sm">
              <q-icon name="restaurant_menu" class="q-mr-xs" />
              {{ $t('page.recipe_details.ingredients_headline') }}
            </div>
            <q-list :dark="color.cardBodyDark" class="text-body1">
              <template v-for="(step, index) in recipe.productionSteps" :key="index">
                <div
                  v-if="recipe.productionSteps.length > 1"
                  class="row no-wrap items-center text-weight-bold q-mt-sm"
                  data-test="recipe-step-divider"
                >
                  {{ index + 1 }}
                  <q-separator :dark="color.cardBodyDark" class="col q-ml-sm" />
                </div>
                <q-item v-if="step.type === 'writtenInstruction'" dense class="q-px-none">
                  <q-item-section side class="q-pr-sm">
                    <q-icon name="chat_bubble_outline" size="20px" class="text-card-body" />
                  </q-item-section>
                  <q-item-section style="white-space: pre-line">{{ step.message }}</q-item-section>
                </q-item>
                <template v-else>
                  <q-item
                    v-for="stepIngredient in step.stepIngredients"
                    :key="stepIngredient.ingredient.id"
                    dense
                    class="q-px-none"
                    data-test="recipe-ingredient"
                    :data-status="ingredientStatus(stepIngredient.ingredient)"
                  >
                    <q-item-section side top class="q-pr-sm">
                      <q-avatar
                        size="20px"
                        font-size="14px"
                        class="status-dot q-mt-xs"
                        :color="STATUS[ingredientStatus(stepIngredient.ingredient)].color"
                        text-color="black"
                        :icon="STATUS[ingredientStatus(stepIngredient.ingredient)].icon"
                      />
                    </q-item-section>
                    <q-item-section top class="text-weight-medium" style="flex: none; min-width: 64px">
                      {{ stepIngredient.amount }} {{ stepIngredient.ingredient.unit }}
                    </q-item-section>
                    <q-item-section top>
                      {{ stepIngredient.ingredient.name }}
                      <div v-if="!stepIngredient.ingredient.onPump" class="text-caption">
                        {{ $t('page.recipe_details.ingredient_' + ingredientStatus(stepIngredient.ingredient)) }}
                        <q-badge
                          v-if="!stepIngredient.ingredient.inBar && ingredientStatus(stepIngredient.ingredient) === 'by_hand'"
                          color="warning"
                          text-color="black"
                          class="q-ml-xs"
                          :label="$t('page.recipe_details.not_in_bar')"
                        />
                      </div>
                    </q-item-section>
                  </q-item>
                </template>
              </template>
            </q-list>
          </q-card-section>
        </q-card>
        <q-card v-if="recipe.description" class="bg-card-body text-card-body q-mt-md" :dark="color.cardBodyDark">
          <q-card-section>
            <div class="text-h6 q-mb-xs">
              <q-icon name="description" class="q-mr-xs" />
              {{ $t('page.recipe_details.description_headline') }}
            </div>
            <div style="white-space: pre-line">{{ recipe.description }}</div>
          </q-card-section>
        </q-card>
      </div>
    </div>
    <div class="q-mt-md text-caption text-background">
      {{ $t('page.recipe_details.owner', { name: recipe.ownerName, date: new Date(recipe.lastUpdate).toLocaleDateString() }) }}
    </div>
    <!-- phones: "Make cocktail" stays reachable at the bottom of the screen -->
    <div v-if="isPhone" class="q-mt-sm q-pb-sm" style="position: sticky; bottom: 0">
      <q-btn
        no-caps
        size="lg"
        color="primary"
        text-color="primary"
        :icon="orderBtn.icon"
        class="full-width"
        :label="orderBtn.label"
        :disable="deleting"
        @click="showMakeCocktailDialog = true"
      />
    </div>
    <c-question
      v-model:show="deleteDialog"
      :loading="deleting"
      ok-color="red"
      :ok-button-text="$t('page.recipe_details.delete_dialog.yes_btn_label')"
      :abort-button-text="$t('page.recipe_details.delete_dialog.abort_btn_label')"
      :question="$t('page.recipe_details.delete_dialog.headline')"
      @clickOk="deleteRecipe"
      @clickAbort="deleteDialog = false"
    />
    <c-make-cocktail-dialog
      v-if="loaded && showMakeCocktailDialog"
      show
      v-model:show="showMakeCocktailDialog"
      :recipe="recipe"
      @postOrder="onPostOrder"
    />
  </q-page>
</template>

<script>
import RecipeService from '../services/recipe.service.js'
import CollectionService from '../services/collection.service.js'
import CQuestion from '../components/CQuestion.vue'
import { mapGetters } from 'vuex'
import CMakeCocktailDialog from '../components/CMakeCocktailDialog.vue'
import CRecipeCollectionsButton from '../components/CRecipeCollectionsButton.vue'
import { mdiCheckBold, mdiClose, mdiHandBackRight, mdiTrayPlus } from '@mdi/js'

// the colors of the ingredient chips on the recipe cards
const STATUS = {
  on_pump: { color: 'positive', icon: mdiCheckBold },
  by_hand: { color: 'warning', icon: mdiHandBackRight },
  not_available: { color: 'negative', icon: mdiClose }
}

export default {
  name: 'RecipeDetails',
  components: { CRecipeCollectionsButton, CMakeCocktailDialog, CQuestion },
  setup () {
    return { STATUS }
  },
  data () {
    return {
      recipe: {
        owner: {},
        productionSteps: [],
        categories: []
      },
      // the collections that contain the recipe
      collections: [],
      loaded: false,
      deleting: false,
      deleteDialog: false
    }
  },
  watch: {
    async 'recipe.id' (id) {
      this.collections = await CollectionService.getCollections(id)
    }
  },
  async beforeRouteEnter (to, from) {
    if ((from?.name === 'recipedetails' ||
        from?.name === 'recipeorder') && from?.params?.id === to?.params?.id) {
      return true
    }

    let recipe
    try {
      recipe = await RecipeService.getRecipe(to.params.id)
    } catch (e) {
      if (e.response.status === 404) {
        return { name: '404Page' }
      }
    }
    return vm => {
      vm.recipe = recipe
      vm.loaded = true
    }
  },
  async beforeRouteUpdate (to, from) {
    if (this.recipe.id !== Number.parseInt(to.params.id)) {
      try {
        this.recipe = await RecipeService.getRecipe(to.params.id)
      } catch (e) {
        if (e.response.status === 404) {
          return { name: '404Page' }
        }
      }
    }
    return true
  },
  methods: {
    onPostOrder () {
      // after the navigation: dialogs close when the route changes (the order dialog has its own route)
      this.$router.push({
        name: 'recipedetails',
        params: { id: this.$route.params.id }
      }).then(() => {
        this.$store.commit('cocktailProgress/setShowProgressDialog', true)
      })
    },
    async deleteRecipe () {
      this.deleting = true
      try {
        await RecipeService.deleteRecipe(this.recipe.id)
      } finally {
        this.deleting = false
      }
      this.deleteDialog = false
      this.$router.push({ name: 'publicrecipes' })
      this.$q.notify({
        type: 'positive',
        message: this.$t('page.recipe_details.notifications.recipe_deleted')
      })
    },
    // Ingredients that aren't on a pump are added by hand, an ingredient group only if one of its members is in the bar.
    ingredientStatus (ingredient) {
      if (ingredient.onPump) {
        return 'on_pump'
      }
      return ingredient.type === 'group' && !ingredient.inBar ? 'not_available' : 'by_hand'
    }
  },
  computed: {
    ...mapGetters({
      user: 'auth/getUser',
      isUserRole: 'auth/isUser',
      isAdminRole: 'auth/isAdmin',
      isRecipeCreatorRole: 'auth/isRecipeCreator',
      lastRecipeListRoute: 'common/getLastRecipeListRoute',
      color: 'appearance/getNormalColors',
      isEventModeRestricted: 'common/isEventModeRestricted'
    }),
    // catalog users can't order, but queue an order in the same dialog
    orderBtn () {
      return this.isUserRole
        ? { icon: 'play_arrow', label: this.$t('page.recipe_details.produce_btn_label') }
        : { icon: mdiTrayPlus, label: this.$t('component.make_cocktail_dialog.queue_btn_label') }
    },
    canEdit () {
      return this.isAdminRole || (this.user?.id === this.recipe.ownerId && this.isRecipeCreatorRole)
    },
    isPhone () {
      return this.$q.screen.xs
    },
    imageHeight () {
      if (this.isPhone) {
        return '160px'
      }
      return this.$q.screen.gt.md ? '300px' : undefined
    },
    ingredients () {
      const ingredients = this.recipe.productionSteps
        .flatMap(step => step.type === 'addIngredients' ? step.stepIngredients : [])
        .map(x => x.ingredient)
      return [...new Map(ingredients.map(x => [x.id, x])).values()]
    },
    missingGroups () {
      return this.ingredients.filter(x => this.ingredientStatus(x) === 'not_available')
    },
    byHandCount () {
      return this.ingredients.filter(x => !x.onPump).length
    },
    recipeStatus () {
      if (this.missingGroups.length) {
        return 'not_available'
      }
      return this.byHandCount ? 'by_hand' : 'on_pump'
    },
    recipeStatusLabel () {
      return this.$t('page.recipe_details.status_' + this.recipeStatus, { n: this.byHandCount })
    },
    showMakeCocktailDialog: {
      get () {
        return this.$route.name === 'recipeorder' && this.loaded
      },
      set (value) {
        const params = {
          id: this.$route.params.id
        }
        if (value) {
          this.$router.replace({
            name: 'recipeorder', params
          })
        } else {
          this.$router.replace({
            name: 'recipedetails', params
          })
        }
      }
    },
    alcoholLabel () {
      if (this.recipe.maxAlcoholContent === 0) {
        return this.$t('page.recipe_details.no_alc_label')
      }
      if (this.recipe.minAlcoholContent === this.recipe.maxAlcoholContent) {
        return this.$t('page.recipe_details.alc_label', { val: this.recipe.maxAlcoholContent })
      } else {
        return this.$t('page.recipe_details.alc_label_range', { min_val: this.recipe.minAlcoholContent, max_val: this.recipe.maxAlcoholContent })
      }
    }
  }
}
</script>

<style scoped>
/* a ring in the glyph color keeps the status dot visible on every card color */
.status-dot {
  box-shadow: inset 0 0 0 2px currentColor;
}
</style>
