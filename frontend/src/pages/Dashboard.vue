<template>
  <q-page class="page-content" padding>
    <h5 class="q-mb-none">{{ $t('layout.full_layout.sidebar.me.dashboard') }}</h5>
    <div class="text-subtitle1 q-mb-md" style="opacity: 0.7">{{ quote }}</div>

    <!-- blocks without content are hidden; each one is shown from the role on that can act on it -->
    <template v-if="notices.length">
      <h6 class="q-mb-sm">{{ $t('page.dashboard.notices.headline') }}</h6>
      <q-card
        flat
        bordered
        :dark="color.cardBodyDark"
        class="bg-card-body text-card-body q-mb-lg"
      >
        <q-list
          separator
          :dark="color.cardBodyDark"
        >
          <q-item
            v-for="notice in notices"
            :key="notice.key"
          >
            <q-item-section side>
              <q-icon :name="mdiAlert" :color="notice.color" />
            </q-item-section>
            <q-item-section>
              <q-item-label>{{ notice.text }}</q-item-label>
              <q-item-label v-if="notice.caption" caption :style="{ color: captionColor }">{{ notice.caption }}</q-item-label>
            </q-item-section>
            <q-item-section side>
              <q-btn
                v-if="notice.label"
                :color="notice.to ? 'info' : 'positive'"
                no-caps
                dense
                class="q-px-sm"
                :label="notice.label"
                :to="notice.to"
                :loading="notice.loading"
                :disable="notice.disable"
                @click="notice.onClick?.()"
              />
            </q-item-section>
          </q-item>
        </q-list>
      </q-card>
    </template>

    <div
      v-if="today?.finishedOrders"
      class="row items-center q-gutter-sm q-mb-lg"
    >
      <div class="col text-subtitle1">
        {{ $t('page.dashboard.today', { cocktails: $t('page.dashboard.cocktails', today.finishedOrders), amount: dispensedMlToday }) }}
      </div>
      <q-btn
        color="info"
        no-caps
        :label="$t('page.dashboard.statistics_btn_label')"
        :to="{ name: 'orderstatistics' }"
      />
    </div>

    <template v-if="lastOrders.length">
      <h6 class="q-mb-sm">{{ $t('page.dashboard.order_again_headline') }}</h6>
      <q-card
        flat
        bordered
        :dark="color.cardBodyDark"
        class="bg-card-body text-card-body q-mb-lg"
      >
        <q-list
          separator
          :dark="color.cardBodyDark"
        >
          <c-order-history-item
            v-for="entry in lastOrders"
            :key="entry.id"
            :entry="entry"
            own
          />
        </q-list>
      </q-card>
    </template>

    <template v-if="makeableRecipes.length">
      <TopButtonArranger
        :title="$t('page.dashboard.makeable_headline')"
        tag="h6"
        class="q-mb-sm"
      >
        <q-btn
          color="info"
          no-caps
          :label="$t('page.dashboard.show_all_btn_label')"
          :to="{ name: 'publicrecipes', query: { fabricable: 'auto', orderBy: 'mostOrdered' } }"
        />
      </TopButtonArranger>
      <!-- on small or low screens a list, the full cards are tall there -->
      <q-card
        v-if="compact"
        flat
        bordered
        :dark="color.cardBodyDark"
        class="bg-card-body text-card-body"
      >
        <q-list
          separator
          :dark="color.cardBodyDark"
        >
          <q-item
            v-for="recipe in makeableRecipes.slice(0, 6)"
            :key="recipe.id"
            clickable
            :to="{ name: 'recipedetails', params: { id: recipe.id } }"
          >
            <q-item-section avatar>
              <q-img
                v-if="recipe.hasImage"
                :src="serverAddress + '/api/recipe/' + recipe.id + '/image?timestamp=' + recipe.lastUpdate.getTime() + '&width=100'"
                :ratio="1"
                width="48px"
                class="rounded-borders"
              />
              <q-img
                v-else
                src="~@/assets/cocktail-solid.png"
                :ratio="1"
                width="48px"
                fit="contain"
                class="rounded-borders bg-grey-6"
              />
            </q-item-section>
            <q-item-section>
              <q-item-label class="text-subtitle1">{{ recipe.name }}</q-item-label>
              <q-item-label caption lines="1" :style="{ color: captionColor }">
                {{ recipe.ingredients.map(x => x.name).join(' · ') }}
              </q-item-label>
            </q-item-section>
          </q-item>
        </q-list>
      </q-card>
      <c-recipe-list v-else :recipes="makeableRecipes.slice(0, 4)" />
    </template>
  </q-page>
</template>

<script>
import CocktailService from '@/services/cocktail.service.js'
import RecipeService from '@/services/recipe.service.js'
import PumpService from '@/services/pump.service.js'
import PumpSettingsService from '@/services/pumpsettings.service.js'
import COrderHistoryItem from '@/components/COrderHistoryItem.vue'
import CRecipeList from '@/components/CRecipeList.vue'
import TopButtonArranger from '@/components/TopButtonArranger.vue'
import { mapGetters } from 'vuex'
import WebsocketService from '@/services/websocket.service.js'
import { mdiAlert } from '@mdi/js'
import { complementColor } from '@/mixins/utils.js'

const QUOTE_COUNT = 16
// a pump is low below this share of the bottle size of its ingredient
const LOW_FILLING_LEVEL = 0.2

export default {
  name: 'Dashboard',
  components: { COrderHistoryItem, CRecipeList, TopButtonArranger },
  data () {
    return {
      quote: this.$t('page.dashboard.quotes.q' + (Math.floor(Math.random() * QUOTE_COUNT) + 1)),
      makeableRecipes: [],
      lastOrders: [],
      today: null,
      loadCellUncalibrated: false,
      refilling: new Set(),
      // a running pump can't be refilled
      runningStateByPumpId: new Map()
    }
  },
  created () {
    this.mdiAlert = mdiAlert
    if (this.isAdmin) {
      PumpSettingsService.getLoadCell().then(loadCell => {
        this.loadCellUncalibrated = !!loadCell && !loadCell.calibrated
      })
    }
    this.load()
  },
  unmounted () {
    for (const id of this.refillablePumpIds) {
      WebsocketService.unsubscribe(this, '/user/topic/pump/runningstate/' + String(id))
    }
  },
  watch: {
    refillablePumpIds: {
      immediate: true,
      handler (newVal, oldVal = []) {
        for (const id of oldVal.filter(x => !newVal.includes(x))) {
          WebsocketService.unsubscribe(this, '/user/topic/pump/runningstate/' + String(id))
          this.runningStateByPumpId.delete(id)
        }
        for (const id of newVal.filter(x => !oldVal.includes(x))) {
          WebsocketService.subscribe(this, '/user/topic/pump/runningstate/' + String(id), (data) => {
            this.runningStateByPumpId.set(id, JSON.parse(data.body))
          }, true)
        }
      }
    },
    // an order has ended
    hasCocktailProgress (newVal) {
      if (!newVal) {
        this.load()
      }
    }
  },
  computed: {
    ...mapGetters({
      user: 'auth/getUser',
      serverAddress: 'auth/getFormattedServerAddress',
      isUser: 'auth/isUser',
      isPumpIngredientEditor: 'auth/isPumpIngredientEditor',
      isAdmin: 'auth/isAdmin',
      pumps: 'pumpLayout/getLayout',
      hasCocktailProgress: 'cocktailProgress/hasCocktailProgress',
      color: 'appearance/getNormalColors'
    }),
    compact () {
      return this.$q.screen.lt.md || this.$q.screen.height <= 600
    },
    captionColor () {
      return complementColor(this.color.cardBody, 60)
    },
    dispensedMlToday () {
      return this.today.ingredients.filter(x => x.unit === 'ml').reduce((sum, x) => sum + x.amount, 0)
    },
    lowPumps () {
      if (!this.isPumpIngredientEditor) {
        return []
      }
      return this.pumps.filter(pump => pump.currentIngredient &&
        (pump.fillingLevelInMl === 0 || pump.fillingLevelInMl < pump.currentIngredient.bottleSize * LOW_FILLING_LEVEL))
    },
    // refilled to the bottle size, so only pumps whose ingredient has one
    refillablePumpIds () {
      return this.lowPumps.filter(x => x.currentIngredient.bottleSize > 0).map(x => x.id)
    },
    notices () {
      const notices = []
      for (const pump of this.lowPumps) {
        notices.push({
          key: 'low' + pump.id,
          color: pump.fillingLevelInMl === 0 ? 'negative' : 'warning',
          text: this.$t('page.dashboard.notices.' + (pump.fillingLevelInMl === 0 ? 'empty' : 'low'), {
            ingredient: pump.currentIngredient.name, amount: pump.fillingLevelInMl
          }),
          caption: pump.printName,
          ...(this.refillablePumpIds.includes(pump.id) && {
            label: this.$t('page.dashboard.notices.refill_btn_label'),
            loading: this.refilling.has(pump.id),
            disable: !!this.runningStateByPumpId.get(pump.id)?.runningState,
            onClick: () => this.onRefill(pump)
          })
        })
      }
      if (this.isAdmin) {
        const incomplete = this.pumps.filter(x => x.state !== 'READY').length
        if (incomplete) {
          notices.push({
            key: 'setup',
            color: 'warning',
            text: this.$t('page.dashboard.notices.incomplete', incomplete),
            label: this.$t('page.dashboard.notices.setup_btn_label'),
            to: { name: 'pumpmanagement' }
          })
        }
        if (this.loadCellUncalibrated) {
          notices.push({
            key: 'loadcell',
            color: 'warning',
            text: this.$t('page.dashboard.notices.load_cell'),
            label: this.$t('page.dashboard.notices.calibrate_btn_label'),
            to: { name: 'loadcellsettings' }
          })
        }
      }
      return notices
    }
  },
  methods: {
    // the popularity, the orders and the dispensed amounts change with every order
    load () {
      RecipeService.getRecipes(1, null, null, 'auto', null, null, null, 'mostOrdered')
        .then(page => {
          this.makeableRecipes = page.content
        })
      if (!this.isUser) {
        return
      }
      // the last three different finished orders, customisations included
      CocktailService.getHistory(0, this.user.id).then(history => {
        const seen = new Set()
        this.lastOrders = history.content.filter(x => {
          const key = JSON.stringify([x.recipeId, x.ingredientId, x.glassId, x.orderConfiguration])
          return x.state === 'FINISHED' && (x.recipeId || x.ingredientId) && !seen.has(key) && seen.add(key)
        }).slice(0, 3)
      })
      if (this.isPumpIngredientEditor) {
        const startOfDay = new Date().setHours(0, 0, 0, 0)
        CocktailService.getStatistics(startOfDay, Date.now()).then(statistics => {
          this.today = statistics
        })
      }
    },
    onRefill (pump) {
      this.refilling.add(pump.id)
      PumpService.patchPump(pump.id, { type: pump.type, fillingLevelInMl: pump.currentIngredient.bottleSize })
        .then(this.load)
        .finally(() => this.refilling.delete(pump.id))
    }
  }
}
</script>
