<template>
  <q-page
    padding
    class="page-content"
  >
    <h5>
      {{ $t('page.order_history.headline') }}
      <span v-if="total !== null" class="text-subtitle1" style="opacity: 0.7">
        · {{ $t('page.order_history.count', total) }}
      </span>
    </h5>
    <top-button-arranger>
      <q-btn
        color="info"
        :label="$t('page.order_history.refresh_btn_label')"
        :loading="refreshing"
        no-caps
        @click="onRefresh"
      />
    </top-button-arranger>
    <!-- newest first; the next 20 are loaded when scrolling near the end -->
    <q-infinite-scroll
      ref="scroll"
      :offset="500"
      @load="onLoad"
    >
      <q-card
        flat
        bordered
        :dark="color.cardBodyDark"
        class="bg-card-body text-card-body q-mt-md"
      >
        <q-list
          separator
          :dark="color.cardBodyDark"
        >
          <q-item
            v-for="entry in entries"
            :key="entry.id"
          >
            <q-item-section>
              <q-item-label class="text-subtitle1">
                <router-link
                  v-if="entry.recipeId"
                  class="text-card-body"
                  :to="{ name: 'recipedetails', params: { id: entry.recipeId } }"
                >
                  {{ entry.recipeName }}
                </router-link>
                <!-- the recipe (or the ingredient) was deleted meanwhile -->
                <span v-else :class="{ 'text-strike': !entry.ingredientId }">{{ entry.recipeName }}</span>
              </q-item-label>
              <q-item-label :style="{ color: captionColor }">
                {{ orderLabel(entry) }}
              </q-item-label>
              <q-item-label
                caption
                :style="{ color: captionColor }"
              >
                {{ new Date(entry.orderedAt).toLocaleString() }}
                · {{ entry.username || $t('page.order_history.deleted_user') }}
              </q-item-label>
            </q-item-section>
            <q-item-section side>
              <div class="column items-end q-gutter-xs">
                <q-badge
                  :color="stateColors[entry.state]"
                  :label="$t('page.order_history.state.' + entry.state.toLowerCase())"
                />
                <q-btn
                  color="positive"
                  no-caps
                  dense
                  class="q-px-sm"
                  :label="$t('page.order_history.repeat_btn_label')"
                  :loading="repeat.loadingId === entry.id"
                  :disable="repeat.loadingId !== null || !(entry.recipeId || entry.ingredientId)"
                  @click="onRepeat(entry)"
                />
              </div>
            </q-item-section>
          </q-item>
          <q-item v-if="total === 0">
            <q-item-section>{{ $t('page.order_history.no_orders') }}</q-item-section>
          </q-item>
        </q-list>
        <q-inner-loading
          :showing="refreshing"
          :dark="color.cardBodyDark"
          color="info"
        />
      </q-card>
      <template v-slot:loading>
        <div class="row justify-center q-my-md">
          <q-spinner-dots color="info" size="40px" />
        </div>
      </template>
    </q-infinite-scroll>
    <c-make-cocktail-dialog
      v-if="repeat.show"
      show
      v-model:show="repeat.show"
      :recipe="repeat.recipe"
      :initial-order="repeat.order"
      @postOrder="onPostOrder"
    />
  </q-page>
</template>

<script>
import CocktailService from '@/services/cocktail.service.js'
import RecipeService from '@/services/recipe.service.js'
import CMakeCocktailDialog from '@/components/CMakeCocktailDialog.vue'
import { mapGetters } from 'vuex'
import { complementColor } from '@/mixins/utils.js'
import TopButtonArranger from '@/components/TopButtonArranger.vue'

export default {
  name: 'OrderHistory',
  components: { CMakeCocktailDialog, TopButtonArranger },
  data () {
    return {
      entries: [],
      total: null,
      refreshing: false,
      repeat: { loadingId: null, show: false, recipe: null, order: null },
      stateColors: { FINISHED: 'positive', CANCELLED: 'grey-7', ERROR: 'negative' }
    }
  },
  watch: {
    hasCocktailProgress (newVal) {
      if (!newVal) {
        this.reload()
      }
    }
  },
  methods: {
    onRefresh () {
      // like the bar: the spinner stays long enough to see that it reloaded
      this.refreshing = true
      setTimeout(this.reload, 500)
    },
    // starts again with the newest orders; the old list stays until the first page is there
    reload () {
      this.refreshing = true
      this.$refs.scroll.reset()
      this.$refs.scroll.resume()
      this.$refs.scroll.trigger()
    },
    onLoad (index, done) {
      CocktailService.getHistory(index - 1)
        .then(history => {
          this.entries = index === 1 ? history.content : this.entries.concat(history.content)
          this.total = history.totalElements
          done(index >= history.totalPages)
        })
        .catch(() => done(true))
        .finally(() => {
          this.refreshing = false
        })
    },
    orderLabel (entry) {
      const config = entry.orderConfiguration
      const parts = [config.amountOrderedInMl + ' ml']
      if (entry.glassName) {
        parts.push(entry.glassName)
      }
      if (config.boost !== 100) {
        parts.push(this.$t('page.order_history.boost', { nr: (config.boost > 100 ? '+' : '') + (config.boost - 100) }))
      }
      for (const x of config.additionalIngredients) {
        parts.push('+ ' + x.ingredient.name + ' ' + x.amount + ' ml')
      }
      for (const x of config.ingredientGroupReplacements) {
        parts.push(x.ingredientGroup.name + ': ' + (x.selectedReplacement?.name || '-'))
      }
      return parts.join(' · ')
    },
    onRepeat (entry) {
      this.repeat.loadingId = entry.id
      RecipeService.getRecipe(entry.recipeId || entry.ingredientId, !entry.recipeId)
        .then(recipe => {
          this.repeat.order = { ...entry.orderConfiguration, glassId: entry.glassId }
          this.repeat.recipe = recipe
          this.repeat.show = true
        }).finally(() => {
          this.repeat.loadingId = null
        })
    },
    onPostOrder () {
      this.repeat.show = false
      this.$store.commit('cocktailProgress/setShowProgressDialog', true)
    }
  },
  computed: {
    ...mapGetters({
      hasCocktailProgress: 'cocktailProgress/hasCocktailProgress',
      color: 'appearance/getNormalColors'
    }),
    captionColor () {
      return complementColor(this.color.cardBody, 60)
    }
  }
}
</script>
