<template>
  <div>
    <div class="row items-center no-wrap q-gutter-sm">
      <div class="col text-subtitle1" style="opacity: 0.7">
        <template v-if="total !== null">{{ $t('page.order_history.count', total) }}</template>
      </div>
      <q-btn
        color="info"
        :label="$t('page.order_history.refresh_btn_label')"
        :loading="refreshing"
        no-caps
        @click="onRefresh"
      />
    </div>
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
          <c-order-history-item
            v-for="entry in entries"
            :key="entry.id"
            :entry="entry"
          />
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
  </div>
</template>

<script>
import CocktailService from '@/services/cocktail.service.js'
import COrderHistoryItem from '@/components/COrderHistoryItem.vue'
import { mapGetters } from 'vuex'

export default {
  name: 'OrderHistory',
  components: { COrderHistoryItem },
  data () {
    return {
      entries: [],
      total: null,
      refreshing: false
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
    }
  },
  computed: {
    ...mapGetters({
      hasCocktailProgress: 'cocktailProgress/hasCocktailProgress',
      color: 'appearance/getNormalColors'
    })
  }
}
</script>
