<template>
  <q-btn
    v-if="queue.length"
    v-bind="$attrs"
    no-caps
    :icon="mdiTrayFull"
    :label="$q.screen.gt.xs ? $t('component.order_queue.btn_label') : undefined"
    :aria-label="$t('component.order_queue.btn_label')"
    @click="show = true"
  >
    <q-badge color="info" text-color="dark" floating rounded :label="queue.length" />
  </q-btn>
  <q-dialog v-model="show">
    <q-card
      class="full-width"
      :class="surface.class"
      :dark="surface.dark"
      style="max-width: 560px"
    >
      <q-card-section class="row items-center no-wrap q-pb-sm">
        <div class="col text-h6">{{ $t('component.order_queue.headline') }}</div>
        <q-btn flat round :icon="mdiClose" :aria-label="$t('component.order_queue.close_btn_label')" v-close-popup />
      </q-card-section>
      <q-card-section class="q-pt-none" style="max-height: 75vh; overflow-y: auto">
        <div v-if="isUser && queue.length" class="text-body2 q-mb-sm" style="opacity: 0.7">
          {{ $t('component.order_queue.pick_hint') }}
        </div>
        <q-list :dark="surface.dark">
          <q-item
            v-for="entry in queue"
            :key="entry.id"
            :clickable="isUser && !busy"
            :class="itemClass"
            class="rounded-borders q-mb-xs"
            :style="isOwn(entry) ? { borderLeft: '6px solid var(--q-positive)' } : null"
            @click="isUser && !busy && onPick(entry)"
          >
            <q-item-section avatar>
              <div class="text-h6">#{{ entry.id }}</div>
            </q-item-section>
            <q-item-section style="min-width: 0">
              <q-item-label class="text-subtitle1 ellipsis">{{ entry.name }}</q-item-label>
              <q-item-label style="opacity: 0.7">
                {{ entry.recipeName }} · {{ entry.orderConfiguration.amountOrderedInMl }} ml
                · {{ new Date(entry.queuedAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) }}
              </q-item-label>
            </q-item-section>
            <q-item-section side>
              <q-spinner v-if="loadingId === entry.id" color="info" size="24px" />
              <q-btn
                v-else-if="(entry.userId === user.id && isUser) || isAdmin"
                flat
                round
                color="negative"
                :icon="mdiDelete"
                :aria-label="$t('component.order_queue.delete_btn_label', { nr: entry.id })"
                :loading="deletingId === entry.id"
                :disable="busy"
                @click.stop="onDelete(entry)"
              />
            </q-item-section>
          </q-item>
          <q-item v-if="!queue.length">
            <q-item-section style="opacity: 0.7">{{ $t('component.order_queue.empty') }}</q-item-section>
          </q-item>
        </q-list>
      </q-card-section>
    </q-card>
  </q-dialog>
  <c-make-cocktail-dialog
    v-if="make.show"
    ref="makeDialog"
    v-model:show="make.show"
    :recipe="make.recipe"
    :initial-order="make.order"
    :queue-entry="make.entry"
    :simple="simple"
    @postOrder="onPostOrder"
  />
</template>

<script>
import { mapGetters } from 'vuex'
import { mdiClose, mdiDelete, mdiTrayFull } from '@mdi/js'
import CocktailService from '@/services/cocktail.service.js'
import RecipeService from '@/services/recipe.service.js'
import CMakeCocktailDialog from '@/components/CMakeCocktailDialog.vue'

/** The queued orders: everyone sees them, users who may order pick one at the machine and make it. */
export default {
  name: 'COrderQueueButton',
  components: { CMakeCocktailDialog },
  inheritAttrs: false,
  props: {
    // in the simple view (kiosk), uses its colours
    simple: {
      type: Boolean,
      default: false
    }
  },
  data () {
    return {
      show: false,
      loadingId: null,
      deletingId: null,
      make: { show: false, recipe: null, order: null, entry: null }
    }
  },
  setup () {
    return { mdiClose, mdiDelete, mdiTrayFull }
  },
  watch: {
    // made or removed elsewhere meanwhile; while ordering it leaves the queue because of this order
    queue (queue) {
      if (this.make.show && !this.$refs.makeDialog?.ordering && !queue.some(x => x.id === this.make.entry.id)) {
        this.make.show = false
      }
    }
  },
  methods: {
    // queued in this browser or, with a password, by this user
    isOwn (entry) {
      return this.ownIds.includes(entry.id) || (!this.isDefaultUserSession && entry.userId === this.user.id)
    },
    onPick (entry) {
      this.loadingId = entry.id
      RecipeService.getRecipe(entry.recipeId || entry.ingredientId, !entry.recipeId)
        .then(recipe => {
          this.make = {
            show: true,
            recipe,
            order: { ...entry.orderConfiguration, glassId: entry.glassId },
            entry
          }
        }).finally(() => {
          this.loadingId = null
        })
    },
    onDelete (entry) {
      this.deletingId = entry.id
      CocktailService.deleteQueueEntry(entry.id)
        .finally(() => {
          this.deletingId = null
        })
    },
    onPostOrder () {
      this.make.show = false
      this.show = false
      if (this.simple) {
        this.$router.push({ name: 'simpleorderprogress' })
      } else {
        this.$store.commit('cocktailProgress/setShowProgressDialog', true)
      }
    }
  },
  computed: {
    ...mapGetters({
      queue: 'common/getOrderQueue',
      user: 'auth/getUser',
      isUser: 'auth/isUser',
      isAdmin: 'auth/isAdmin',
      isDefaultUserSession: 'auth/isDefaultUserSession',
      ownIds: 'common/getOwnQueueEntryIds',
      normalColors: 'appearance/getNormalColors',
      svColors: 'appearance/getSvColors'
    }),
    busy () {
      return this.loadingId !== null || this.deletingId !== null
    },
    surface () {
      return this.simple
        ? { class: 'bg-sv-background text-sv-background', dark: this.svColors.backgroundDark }
        : { class: 'bg-card-body text-card-body', dark: this.normalColors.cardBodyDark }
    },
    itemClass () {
      return this.simple ? 'bg-sv-card-primary text-sv-card-primary' : 'bg-card-item-group text-card-item-group'
    }
  }
}
</script>
