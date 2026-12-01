<template>
  <q-dialog
    :model-value="showDialog && !!progress"
    :maximized="isPhone"
    :transition-show="isPhone ? 'slide-up' : 'scale'"
    :transition-hide="isPhone ? 'slide-down' : 'scale'"
    @update:model-value="showDialog = $event"
  >
    <q-card
      class="bg-card-body text-card-body column no-wrap"
      :style="isPhone ? 'height: 100%' : 'width: 600px; max-width: 92vw; max-height: 80vh'"
      :dark="colors.cardBodyDark"
      data-test="cocktail-progress-dialog"
      :aria-label="$t('component.cocktail_progress_dialog.headline')"
      @pointerenter="pointerInside = true"
      @pointerleave="pointerInside = false; closeIfReleased()"
      @focusin="onFocusIn"
      @focusout="onFocusOut"
      @pointerdown="userInteracted = true"
      @keydown="userInteracted = true"
    >
      <c-cocktail-progress-header
        class="col-auto"
        style="padding: 16px 12px 16px 16px"
        :progress="progress"
        large
      >
        <div class="self-start row no-wrap">
          <q-btn
            flat
            round
            dense
            :icon="mdiOpenInNew"
            :aria-label="$t('component.cocktail_progress_dialog.show_recipe_btn_label')"
            :to="{ name: 'recipedetails', params: { id: progress.recipe.id } }"
            @click="showDialog = false"
          >
            <q-tooltip>{{ $t('component.cocktail_progress_dialog.show_recipe_btn_label') }}</q-tooltip>
          </q-btn>
          <q-btn
            flat
            round
            dense
            :icon="mdiClose"
            :aria-label="$t('component.cocktail_progress_dialog.close_btn_label')"
            @click="showDialog = false"
          >
            <q-tooltip>{{ $t('component.cocktail_progress_dialog.close_btn_label') }}</q-tooltip>
          </q-btn>
        </div>
      </c-cocktail-progress-header>
      <q-separator :dark="colors.cardBodyDark" />
      <div
        class="col q-pa-md scroll"
        style="min-height: 0"
      >
        <div
          v-if="progress.state === 'ERROR'"
          class="bg-card-item-group text-card-item-group row no-wrap items-center rounded-borders q-mb-md"
          style="padding: 12px 16px"
        >
          <q-icon
            :name="mdiAlertCircleOutline"
            size="24px"
          />
          <div class="q-pl-md text-body1">
            {{ $t('component.cocktail_progress_dialog.error_hint') }}
          </div>
        </div>
        <c-cocktail-progress-step-list :progress="progress" />
      </div>
      <q-separator :dark="colors.cardBodyDark" />
      <div
        class="col-auto row no-wrap items-center justify-end"
        :style="isPhone && 'padding-bottom: max(12px, env(safe-area-inset-bottom))'"
        style="padding: 12px 16px; gap: 16px"
      >
        <q-btn
          v-if="canCancel"
          unelevated
          no-caps
          color="negative"
          text-color="white"
          style="min-height: 40px; border-radius: 8px"
          :icon="mdiStop"
          :label="$t('component.cocktail_progress_dialog.cancel_btn_label')"
          :loading="canceling"
          :disable="continuing"
          @click="onCancel"
        />
        <!-- catalog users can't take part in a production -->
        <q-btn
          v-if="(isManual && isUser) || isEnded"
          unelevated
          no-caps
          size="lg"
          color="primary"
          text-color="primary"
          :class="{ col: isPhone }"
          style="min-width: 140px; border-radius: 8px; box-shadow: inset 0 0 0 1px currentColor"
          :icon-right="isManual ? mdiArrowRight : undefined"
          :label="$t('component.cocktail_progress_dialog.' + (isManual ? 'continue_btn_label' : 'close_btn_label'))"
          :loading="continuing"
          :disable="canceling"
          @click="isManual ? onContinue() : showDialog = false"
        />
      </div>
    </q-card>
  </q-dialog>
</template>

<script>
import { mapGetters } from 'vuex'
import { mdiAlertCircleOutline, mdiArrowRight, mdiClose, mdiOpenInNew, mdiStop } from '@mdi/js'
import CocktailService from '@/services/cocktail.service.js'
import cocktailProgressState from '@/mixins/cocktailProgressState.js'
import CCocktailProgressHeader from '@/components/cocktailprogress/CCocktailProgressHeader.vue'
import CCocktailProgressStepList from '@/components/cocktailprogress/CCocktailProgressStepList.vue'

/**
 * Production view of the cocktail that is being produced: overall progress, the production steps, continue and
 * cancel. Opened from the progress card, closes itself when the progress disappears unless the user interacts with it.
 */
export default {
  name: 'CCocktailProgressDialog',
  components: { CCocktailProgressHeader, CCocktailProgressStepList },
  mixins: [cocktailProgressState],
  data () {
    return {
      canceling: false,
      continuing: false,
      pointerInside: false,
      keyboardFocusInside: false,
      // tapped or typed in the dialog since it opened: it stays until the user closes it
      userInteracted: false,
      // the production that disappeared: still shown while the dialog closes or the user interacts with it
      heldProgress: null
    }
  },
  setup () {
    return { mdiAlertCircleOutline, mdiArrowRight, mdiClose, mdiOpenInNew, mdiStop }
  },
  watch: {
    currentProgress (value, oldValue) {
      this.heldProgress = value ? null : oldValue
      this.closeIfReleased()
    },
    showDialog (value) {
      if (!value) {
        this.pointerInside = false
        this.keyboardFocusInside = false
        this.userInteracted = false
      }
    }
  },
  methods: {
    onFocusIn (event) {
      // only keyboard focus counts, the dialog focuses itself when it opens
      this.keyboardFocusInside = !!event.target.matches?.(':focus-visible')
      this.userInteracted ||= this.keyboardFocusInside
    },
    onFocusOut (event) {
      if (!event.currentTarget.contains(event.relatedTarget)) {
        this.keyboardFocusInside = false
        this.closeIfReleased()
      }
    },
    closeIfReleased () {
      if (!this.currentProgress && !this.isInteracting) {
        this.showDialog = false
      }
    },
    onCancel () {
      this.canceling = true
      CocktailService.cancelCocktail()
        .finally(() => {
          this.canceling = false
        })
    },
    onContinue () {
      this.continuing = true
      CocktailService.continueProduction()
        .finally(() => {
          this.continuing = false
        })
    }
  },
  computed: {
    ...mapGetters({
      currentProgress: 'cocktailProgress/getCurrentProgress',
      currentUser: 'auth/getUser',
      isUser: 'auth/isUser',
      isAdmin: 'auth/isAdmin',
      colors: 'appearance/getNormalColors'
    }),
    showDialog: {
      get () {
        return this.$store.getters['cocktailProgress/isShowProgressDialog']
      },
      set (value) {
        this.$store.commit('cocktailProgress/setShowProgressDialog', value)
      }
    },
    isPhone () {
      return this.$q.screen.lt.sm
    },
    progress () {
      return this.currentProgress || this.heldProgress
    },
    isInteracting () {
      return this.userInteracted || this.pointerInside || this.keyboardFocusInside
    },
    canCancel () {
      return !this.isEnded && (this.isAdmin || this.currentUser.id === this.progress.userId)
    }
  }
}
</script>
