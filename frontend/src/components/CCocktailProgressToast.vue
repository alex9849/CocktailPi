<template>
  <div>
    <!-- lets the end of the page be scrolled above the card -->
    <div
      v-if="visible"
      :style="{ height: spacerHeight + 'px' }"
    />
    <q-page-sticky
      :position="expand ? 'bottom' : 'bottom-right'"
      :expand="expand"
      :offset="$q.screen.lt.sm ? [8, 8] : [16, 16]"
      class="cpt-sticky"
    >
      <!-- leaving, the card keeps its last content while it slides out -->
      <transition name="cpt-slide">
        <div
          v-if="visible"
          :class="{ 'cpt-anchor': !collapsed }"
          data-test="cocktail-progress-toast"
        >
          <q-resize-observer @resize="spacerHeight = $event.height + 16" />
          <span
            class="cpt-sr-only"
            aria-live="polite"
          >{{ stateText }}</span>
          <!-- own fade: Quasar's fade positions the leaving element absolutely, the card would collapse meanwhile -->
          <transition
            name="cpt-fade"
            mode="out-in"
          >
            <q-btn
              v-if="collapsed"
              rounded
              unelevated
              no-caps
              class="cpt-outline bg-card-body text-card-body shadow-10"
              :aria-label="$t('component.cocktail_progress_toast.expand_btn_label')"
              @click="collapsed = false"
            >
              <q-icon
                :name="stateIcon"
                size="20px"
                class="q-mr-sm"
              />
              <span
                class="ellipsis"
                style="max-width: 160px"
              >{{ progress.recipe.name }}</span>
              <span class="q-ml-sm text-weight-bold cp-percent">{{ Math.round(progress.progress) }}%</span>
              <q-icon
                :name="mdiChevronUp"
                size="20px"
                class="q-ml-xs"
              />
              <q-tooltip>{{ $t('component.cocktail_progress_toast.expand_btn_label') }}</q-tooltip>
            </q-btn>
            <q-card
              v-else
              class="cpt-outline bg-card-body text-card-body shadow-10 overflow-hidden"
              :class="{ 'cpt-glow': glow }"
              :dark="colors.cardBodyDark"
              role="region"
              :aria-label="$t('component.cocktail_progress_toast.region_label')"
              @animationend.self="glow = false"
            >
              <q-item
                clickable
                v-ripple
                style="padding: 12px"
                :aria-label="$t('component.cocktail_progress_toast.show_details_label')"
                @click="setShowProgressDialog(true)"
              >
                <c-cocktail-progress-header
                  class="col"
                  :progress="progress"
                >
                  <q-badge
                    v-if="isManual"
                    outline
                    color="card-body"
                    class="q-ml-sm text-body2 text-weight-bold"
                    :label="$t('component.cocktail_progress_toast.cta_btn_label')"
                    aria-hidden="true"
                  />
                  <q-icon
                    :name="mdiChevronRight"
                    size="20px"
                    class="q-ml-xs"
                  />
                  <!-- .stop: these buttons don't open the dialog -->
                  <div
                    class="q-pl-xs self-start row no-wrap"
                    @click.stop
                  >
                    <q-btn
                      v-if="!isManual && !isEnded"
                      flat
                      round
                      dense
                      :icon="mdiChevronDown"
                      :aria-label="$t('component.cocktail_progress_toast.minimize_btn_label')"
                      @click="collapsed = true"
                    >
                      <q-tooltip>{{ $t('component.cocktail_progress_toast.minimize_btn_label') }}</q-tooltip>
                    </q-btn>
                    <q-btn
                      v-if="isEnded"
                      flat
                      round
                      dense
                      :icon="mdiClose"
                      :aria-label="$t('component.cocktail_progress_toast.close_btn_label')"
                      @click="dismissed = true"
                    >
                      <q-tooltip>{{ $t('component.cocktail_progress_toast.close_btn_label') }}</q-tooltip>
                    </q-btn>
                  </div>
                </c-cocktail-progress-header>
              </q-item>
            </q-card>
          </transition>
        </div>
      </transition>
    </q-page-sticky>
  </div>
</template>

<script>
import { mapGetters, mapMutations } from 'vuex'
import { mdiChevronDown, mdiChevronRight, mdiChevronUp, mdiClose } from '@mdi/js'
import cocktailProgressState, { ENDED_STATES } from '@/mixins/cocktailProgressState.js'
import CCocktailProgressHeader from '@/components/cocktailprogress/CCocktailProgressHeader.vue'

/**
 * Floating card (bottom right, full width on phones) with the cocktail that is being produced. Clicking it opens the
 * production dialog. It can be minimized to a pill while the machine works on its own and disappears when the
 * backend removes the progress (5 s after the end) or the user closes the ended production.
 */
export default {
  name: 'CCocktailProgressToast',
  components: { CCocktailProgressHeader },
  mixins: [cocktailProgressState],
  data () {
    return {
      collapsed: false,
      dismissed: false,
      spacerHeight: 0,
      // the background breathes in the warning colour when the machine starts waiting for the user
      glow: false
    }
  },
  setup () {
    return { mdiChevronDown, mdiChevronRight, mdiChevronUp, mdiClose }
  },
  watch: {
    progress (progress, previous) {
      // a new order shows the full card again
      if (!previous || (progress && ENDED_STATES.includes(previous.state) && !this.isEnded)) {
        this.collapsed = false
        this.dismissed = false
      }
    },
    isManual (isManual) {
      if (isManual) {
        this.collapsed = false
        this.glow = true
      }
    }
  },
  methods: {
    ...mapMutations({
      setShowProgressDialog: 'cocktailProgress/setShowProgressDialog'
    })
  },
  computed: {
    ...mapGetters({
      progress: 'cocktailProgress/getCurrentProgress',
      colors: 'appearance/getNormalColors'
    }),
    visible () {
      return !!this.progress && !this.dismissed
    },
    expand () {
      return this.$q.screen.lt.sm && !this.collapsed
    }
  }
}
</script>

<style scoped>
.cpt-fade-enter-active,
.cpt-fade-leave-active {
  transition: opacity 0.15s ease;
}

.cpt-fade-enter-from,
.cpt-fade-leave-to {
  opacity: 0;
}

/* above the page and the header, below the mobile drawer, dialogs and notifications */
.cpt-sticky {
  z-index: 2500;
  padding: 0 env(safe-area-inset-right) env(safe-area-inset-bottom) env(safe-area-inset-left);
}

/* wide enough for the state text in one line; phones: full width */
.cpt-anchor {
  width: 380px;
  max-width: calc(100vw - 32px);
}

@media (max-width: 599.98px) {
  .cpt-anchor {
    width: 100%;
    max-width: none;
  }
}

/* same colour as the page cards: a thin outline in the text colour sets card and pill apart */
.cpt-outline {
  border: 1px solid color-mix(in srgb, currentColor 45%, transparent);
}

.cpt-sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  white-space: nowrap;
}

.cpt-slide-enter-active,
.cpt-slide-leave-active {
  transition: transform 0.35s cubic-bezier(0.2, 0.8, 0.2, 1), opacity 0.35s ease;
}

.cpt-slide-enter-from,
.cpt-slide-leave-to {
  transform: translateX(calc(100% + 32px));
  opacity: 0;
}

.cpt-glow {
  animation: cpt-glow 0.75s ease-in-out 3;
}

@keyframes cpt-glow {
  0%, 100% {
    box-shadow: inset 0 0 0 999px transparent;
  }
  50% {
    box-shadow: inset 0 0 0 999px color-mix(in srgb, var(--q-warning) 35%, transparent);
  }
}

@media (prefers-reduced-motion: reduce) {
  .cpt-glow {
    animation: none;
  }

  .cpt-slide-enter-from,
  .cpt-slide-leave-to {
    transform: none;
  }
}
</style>
