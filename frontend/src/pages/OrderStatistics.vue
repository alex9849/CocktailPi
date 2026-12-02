<template>
  <div>
    <div class="row items-center q-gutter-sm q-mb-md">
      <q-btn-toggle
        v-model="days"
        no-caps
        rounded
        unelevated
        toggle-color="primary"
        toggle-text-color="primary"
        class="bg-card-body text-card-body"
        :options="[7, 30, 365].map(nr => ({ value: nr, label: $t('page.order_statistics.last_days', { nr }) }))"
      />
      <q-btn
        no-caps
        rounded
        unelevated
        :icon="mdiCalendarRange"
        :label="days ? $t('page.order_statistics.custom_range') : customRange.from + ' – ' + customRange.to"
        :color="days ? 'card-body' : 'primary'"
        :text-color="days ? 'card-body' : 'primary'"
      >
        <q-popup-proxy>
          <q-date
            :model-value="customRange"
            @update:model-value="onCustomRange"
            range
            mask="YYYY-MM-DD"
            minimal
            color="positive"
            :dark="color.cardBodyDark"
          />
        </q-popup-proxy>
      </q-btn>
    </div>
    <div class="row q-col-gutter-md">
      <div class="col-12 col-md-7">
        <q-card
          flat
          bordered
          :dark="color.cardBodyDark"
          class="bg-card-body text-card-body"
        >
          <q-card-section class="bg-card-header text-card-header text-subtitle1 q-py-sm">
            {{ $t('page.order_statistics.dispensed_headline') }}
          </q-card-section>
          <q-list :dark="color.cardBodyDark">
            <q-item
              v-for="ingredient in statistics.ingredients"
              :key="ingredient.name"
            >
              <q-item-section>
                <q-item-label>{{ ingredient.name }}</q-item-label>
                <div class="bar q-mt-xs">
                  <div
                    class="bg-primary full-height"
                    :style="{ width: (100 * ingredient.amount / maxAmountByUnit[ingredient.unit]) + '%' }"
                  />
                </div>
              </q-item-section>
              <q-item-section
                side
                class="text-card-body"
              >
                {{ ingredient.amount }} {{ ingredient.unit }}
              </q-item-section>
            </q-item>
            <q-item v-if="!loading && statistics.ingredients.length === 0">
              <q-item-section>{{ $t('page.order_statistics.no_orders') }}</q-item-section>
            </q-item>
          </q-list>
          <q-inner-loading :showing="loading" />
        </q-card>
      </div>
      <div class="col-12 col-md-5">
        <q-card
          flat
          bordered
          :dark="color.cardBodyDark"
          class="bg-card-body text-card-body"
        >
          <q-card-section class="bg-card-header text-card-header text-subtitle1 q-py-sm">
            {{ $t('page.order_statistics.top_recipes_headline') }}
          </q-card-section>
          <q-list :dark="color.cardBodyDark">
            <q-item
              v-for="recipe in statistics.recipes"
              :key="recipe.recipeId + '-' + recipe.ingredientId + '-' + recipe.recipeName"
            >
              <q-item-section>
                <router-link
                  v-if="recipe.recipeId"
                  class="text-card-body"
                  :to="{ name: 'recipedetails', params: { id: recipe.recipeId } }"
                >
                  {{ recipe.recipeName }}
                </router-link>
                <template v-else>{{ recipe.recipeName }}</template>
              </q-item-section>
              <q-item-section
                side
                class="text-card-body"
              >
                {{ recipe.count }}×
              </q-item-section>
            </q-item>
            <q-item v-if="!loading && statistics.recipes.length === 0">
              <q-item-section>{{ $t('page.order_statistics.no_orders') }}</q-item-section>
            </q-item>
          </q-list>
        </q-card>
      </div>
    </div>
  </div>
</template>

<script>
import CocktailService from '@/services/cocktail.service.js'
import { mdiCalendarRange } from '@mdi/js'
import { mapGetters } from 'vuex'
import { date } from 'quasar'

const DAY = 24 * 60 * 60 * 1000

export default {
  name: 'OrderStatistics',
  data () {
    // the range is kept in the URL, so that it survives a visit of a recipe
    const query = this.$route.query
    return {
      days: query.from ? null : Number(query.days) || 7,
      customRange: {
        from: query.from || date.formatDate(Date.now() - 7 * DAY, 'YYYY-MM-DD'),
        to: query.to || date.formatDate(Date.now(), 'YYYY-MM-DD')
      },
      loading: false,
      statistics: { ingredients: [], recipes: [] }
    }
  },
  created () {
    this.mdiCalendarRange = mdiCalendarRange
  },
  watch: {
    rangeQuery: {
      immediate: true,
      handler (query) {
        this.$router.replace({ query })
        this.loadStatistics()
      }
    }
  },
  methods: {
    onCustomRange (range) {
      if (!range) {
        return
      }
      // a single selected day comes as string
      this.customRange = typeof range === 'string' ? { from: range, to: range } : range
      this.days = null
    },
    loadStatistics () {
      let from = Date.now() - this.days * DAY
      let to = Date.now()
      if (!this.days) {
        from = new Date(this.customRange.from + 'T00:00').getTime()
        to = new Date(this.customRange.to + 'T00:00').getTime() + DAY
      }
      this.loading = true
      CocktailService.getStatistics(from, to)
        .then(statistics => {
          this.statistics = statistics
        }).finally(() => {
          this.loading = false
        })
    }
  },
  computed: {
    ...mapGetters({
      color: 'appearance/getNormalColors'
    }),
    rangeQuery () {
      return this.days ? { days: this.days } : { ...this.customRange }
    },
    maxAmountByUnit () {
      const max = {}
      for (const ingredient of this.statistics.ingredients) {
        max[ingredient.unit] = Math.max(max[ingredient.unit] || 0, ingredient.amount)
      }
      return max
    }
  }
}
</script>

<style scoped>
.bar {
  height: 6px;
  border-radius: 3px;
  overflow: hidden;
}
</style>
