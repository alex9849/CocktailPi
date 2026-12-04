<template>
  <q-item>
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
        {{ orderLabel }}
      </q-item-label>
      <q-item-label
        caption
        :style="{ color: captionColor }"
      >
        <template v-if="own">{{ orderedOn }}</template>
        <template v-else>
          {{ new Date(entry.orderedAt).toLocaleString() }} · {{ entry.username || $t('page.order_history.deleted_user') }}
        </template>
      </q-item-label>
    </q-item-section>
    <q-item-section side>
      <div class="column items-end q-gutter-xs">
        <q-badge
          v-if="!own"
          :color="stateColors[entry.state]"
          :label="$t('page.order_history.state.' + entry.state.toLowerCase())"
        />
        <q-btn
          color="positive"
          no-caps
          dense
          class="q-px-sm"
          :label="$t('page.order_history.repeat_btn_label')"
          :loading="loading"
          :disable="!(entry.recipeId || entry.ingredientId)"
          @click="onRepeat"
        />
      </div>
    </q-item-section>
    <c-make-cocktail-dialog
      v-if="repeat.show"
      show
      v-model:show="repeat.show"
      :recipe="repeat.recipe"
      :initial-order="repeat.order"
      @postOrder="onPostOrder"
    />
  </q-item>
</template>

<script>
import RecipeService from '@/services/recipe.service.js'
import CMakeCocktailDialog from '@/components/CMakeCocktailDialog.vue'
import { mapGetters } from 'vuex'
import { complementColor } from '@/mixins/utils.js'
import { date } from 'quasar'

export default {
  name: 'COrderHistoryItem',
  components: { CMakeCocktailDialog },
  props: {
    entry: {
      type: Object,
      required: true
    },
    // an order of the current user: only the day, without the user and the state
    own: {
      type: Boolean,
      default: false
    }
  },
  data () {
    return {
      loading: false,
      repeat: { show: false, recipe: null, order: null },
      stateColors: { FINISHED: 'positive', CANCELLED: 'grey-7', ERROR: 'negative' }
    }
  },
  computed: {
    ...mapGetters({
      color: 'appearance/getNormalColors'
    }),
    captionColor () {
      return complementColor(this.color.cardBody, 60)
    },
    orderedOn () {
      if (date.isSameDate(this.entry.orderedAt, Date.now(), 'day')) {
        return this.$t('component.order_history_item.today')
      }
      if (date.isSameDate(this.entry.orderedAt, date.subtractFromDate(Date.now(), { days: 1 }), 'day')) {
        return this.$t('component.order_history_item.yesterday')
      }
      return new Date(this.entry.orderedAt).toLocaleDateString()
    },
    orderLabel () {
      const config = this.entry.orderConfiguration
      const parts = [config.amountOrderedInMl + ' ml']
      if (this.entry.glassName) {
        parts.push(this.entry.glassName)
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
    }
  },
  methods: {
    onRepeat () {
      this.loading = true
      RecipeService.getRecipe(this.entry.recipeId || this.entry.ingredientId, !this.entry.recipeId)
        .then(recipe => {
          this.repeat.order = { ...this.entry.orderConfiguration, glassId: this.entry.glassId }
          this.repeat.recipe = recipe
          this.repeat.show = true
        }).finally(() => {
          this.loading = false
        })
    },
    onPostOrder () {
      this.repeat.show = false
      this.$store.commit('cocktailProgress/setShowProgressDialog', true)
    }
  }
}
</script>
