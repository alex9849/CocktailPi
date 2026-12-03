<template>
  <q-page
    class="column no-wrap page-content"
    :style-fn="pageStyle"
    :style="{ padding: wide ? '12px 16px' : '12px' }"
  >
    <h1
      v-if="progress"
      class="text-weight-bold ellipsis q-my-none"
      :class="wide ? 'text-h4 text-center' : 'text-h5'"
    >
      {{ progress.recipe.name }}
    </h1>
    <div
      class="col no-wrap"
      :class="wide ? 'row q-mt-md' : 'column q-mt-sm'"
      :style="wide && 'min-height: 0'"
      style="gap: 16px"
    >
      <!-- one line per step; a short list is centred, a long one scrolls with the current step in view -->
      <div
        v-if="showSteps"
        ref="steps"
        class="column no-wrap relative-position"
        :class="{ scroll: wide }"
        :style="wide && 'width: 40%'"
        style="gap: 6px"
      >
        <div
          v-for="(step, index) in steps"
          :key="index"
          class="row no-wrap items-center sop-step"
          :class="[
            { 'q-mt-auto': index === 0, 'q-mb-auto': index === steps.length - 1 },
            step.state === 'CURRENT' && ['text-weight-bold', currentStepClass]
          ]"
          :data-step-index="index"
        >
          <q-avatar
            size="30px"
            font-size="18px"
            class="text-weight-bold"
            :class="step.state === 'DONE' ? 'bg-sv-cocktailprogress text-sv-cocktailprogress' : 'sop-ring'"
            :icon="markerIcon(step)"
            aria-hidden="true"
          >
            {{ markerIcon(step) ? '' : index + 1 }}
          </q-avatar>
          <q-icon
            :name="stepParts(step)[0]?.icon"
            size="20px"
            class="q-ml-sm"
          />
          <div class="col ellipsis q-pl-xs">
            {{ stepParts(step).map(x => x.message || x.ingredients.map(y => y.ingredient.name).join(', ')).join(', ') }}
          </div>
        </div>
      </div>
      <!-- current step or result with the buttons below, centred alone when there is no step list;
           on a narrow screen its parts join the page column: step, step list, buttons -->
      <div
        class="column no-wrap"
        :class="{ col: wide }"
        :style="wide ? !showSteps && 'max-width: 560px; margin: 0 auto' : 'display: contents'"
        style="min-height: 0; gap: 12px"
      >
        <div
          class="column no-wrap justify-center text-center order-first"
          :class="wide ? 'col' : 'col-auto'"
          style="min-height: 0"
        >
          <template v-if="!progress">
            <q-icon
              :name="mdiGlassCocktailOff"
              size="72px"
              class="self-center"
            />
            <h1 class="text-h5 q-mt-md q-mb-none">{{ $t('page.simple_cocktail_progress.no_cocktail_in_progress') }}</h1>
          </template>
          <template v-else-if="isEnded">
            <q-avatar
              size="56px"
              font-size="38px"
              class="self-center"
              :icon="stateIcon"
              :class="{ 'bg-positive text-white': progress.state === 'FINISHED', 'bg-negative text-white': progress.state === 'ERROR' }"
              :style="progress.state === 'CANCELLED' && 'box-shadow: inset 0 0 0 3px currentColor'"
            />
            <div class="text-h5 q-mt-sm">{{ stateText }}</div>
            <div
              v-if="progress.state === 'ERROR'"
              class="text-body1 q-mt-sm"
            >
              {{ $t('component.cocktail_progress_dialog.error_hint') }}
            </div>
          </template>
          <div
            v-else
            class="column no-wrap scroll"
            style="min-height: 0; flex: 0 1 auto"
          >
            <!-- two cogs turning against each other while the machine works -->
            <div
              v-if="isRunning"
              class="self-center relative-position q-mb-sm"
              style="width: 50px; height: 44px"
              aria-hidden="true"
            >
              <q-icon
                :name="mdiCog"
                size="32px"
                class="absolute-bottom-left sop-spin"
              />
              <q-icon
                :name="mdiCog"
                size="23px"
                class="absolute-top-right sop-spin sop-spin--back"
              />
            </div>
            <template
              v-for="(part, partIndex) in currentParts"
              :key="partIndex"
            >
              <div
                class="row no-wrap items-center justify-center text-subtitle1 text-weight-medium"
                :class="{ 'q-mt-md': partIndex > 0 }"
              >
                <q-icon
                  v-if="!isRunning"
                  :name="part.icon"
                  size="22px"
                  class="q-mr-sm"
                />
                {{ $t('component.cocktail_progress_dialog.' + part.label) }}
              </div>
              <div
                v-if="part.message"
                class="text-h5 q-mt-xs"
                style="white-space: pre-line"
              >
                {{ part.message }}
              </div>
              <div
                v-for="(psi, psiIndex) in part.ingredients"
                :key="psiIndex"
                :class="part.manual || isRunning ? 'text-h5' : 'text-h6'"
                style="line-height: 1.35"
              >
                <span class="text-weight-bold">{{ psi.amount }} {{ psi.ingredient.unit }}</span>
                {{ psi.ingredient.name }}
              </div>
              <div
                v-if="part.manual && progress.state === 'MANUAL_INGREDIENT_ADD' && progress.showLoadCellValue"
                class="q-mt-md text-left"
                data-test="simple-progress-scale"
              >
                <div class="row no-wrap items-center">
                  <q-icon
                    :name="mdiScale"
                    size="32px"
                    :aria-label="$t('component.cocktail_progress_dialog.scale_label')"
                  />
                  <div class="col q-pl-sm">
                    <span class="text-h4 text-weight-bold cp-percent">{{ progress.loadCellValue }} g</span>
                    <span
                      v-if="scaleTarget > 0"
                      class="q-pl-sm text-subtitle1"
                    >{{ $t('component.cocktail_progress_dialog.scale_target', { target: scaleTarget }) }}</span>
                  </div>
                  <q-btn
                    outline
                    no-caps
                    size="lg"
                    class="text-weight-bold"
                    :icon="mdiRestart"
                    :label="$t('component.cocktail_progress_dialog.tare_btn_label')"
                    :loading="taring"
                    @click="onTare"
                  />
                </div>
                <!-- in the text colour, red and striped when overfilled -->
                <q-linear-progress
                  v-if="scaleTarget > 0"
                  class="q-mt-sm"
                  :value="Math.min(1, Math.max(0, progress.loadCellValue / scaleTarget))"
                  size="14px"
                  rounded
                  :dark="svColors.backgroundDark"
                  :stripe="scaleOver > 0"
                  :color="scaleOver > 0 ? 'negative' : undefined"
                  :style="scaleOver === 0 && 'color: inherit'"
                  :aria-label="$t('component.cocktail_progress_dialog.scale_label')"
                />
                <div
                  v-if="scaleOver > 0"
                  class="row no-wrap items-center text-subtitle1 text-weight-bold q-mt-xs"
                >
                  <q-icon
                    :name="mdiAlert"
                    size="24px"
                    color="negative"
                    class="q-mr-xs"
                  />
                  {{ $t('component.cocktail_progress_dialog.scale_over', { over: scaleOver }) }}
                </div>
              </div>
            </template>
          </div>
        </div>
        <!-- Continue fills the rest of the line, or a line of its own when the labels are too long -->
        <div
          class="row justify-center items-center q-mt-auto"
          style="gap: 12px"
        >
          <q-btn
            size="lg"
            no-caps
            unelevated
            no-wrap
            class="bg-sv-btn-primary text-sv-btn-primary q-px-sm"
            :icon="mdiArrowLeft"
            :label="$q.screen.gt.xs && !isManual ? $t('page.simple_cocktail_progress.back_btn_label') : undefined"
            :aria-label="$t('page.simple_cocktail_progress.back_btn_label')"
            @click="goBack"
          />
          <q-btn
            v-if="canCancel"
            size="lg"
            no-caps
            unelevated
            color="negative"
            text-color="white"
            no-wrap
            class="q-px-sm"
            :icon="mdiStop"
            :label="$t('page.simple_cocktail_progress.cancel_btn_label')"
            :loading="canceling"
            :disable="continuing"
            @click="onCancel"
          />
          <q-btn
            v-if="isManual"
            size="lg"
            no-caps
            unelevated
            no-wrap
            class="col-grow bg-sv-btn-primary text-sv-btn-primary text-weight-bold"
            :icon-right="mdiArrowRight"
            :label="$t('component.cocktail_progress_dialog.continue_btn_label')"
            :loading="continuing"
            :disable="canceling"
            @click="onContinue"
          />
        </div>
      </div>
    </div>
  </q-page>
</template>

<script>
import { mapGetters } from 'vuex'
import {
  mdiAlert, mdiArrowLeft, mdiArrowRight, mdiCheck, mdiCog, mdiGlassCocktailOff, mdiPause, mdiRestart, mdiScale, mdiStop
} from '@mdi/js'
import CocktailService from '@/services/cocktail.service.js'
import cocktailProgressState from '@/mixins/cocktailProgressState.js'

export default {
  name: 'SimpleOrderProgress',
  mixins: [cocktailProgressState],
  data () {
    return {
      canceling: false,
      continuing: false,
      taring: false,
      // the production the backend removed after its end: its result stays until the user leaves
      heldProgress: null
    }
  },
  setup () {
    return { mdiAlert, mdiArrowLeft, mdiArrowRight, mdiCog, mdiGlassCocktailOff, mdiRestart, mdiScale, mdiStop }
  },
  mounted () {
    this.scrollToCurrentStep()
  },
  watch: {
    currentProgress (value, oldValue) {
      this.heldProgress = value ? null : oldValue
    },
    currentStepIndex () {
      this.scrollToCurrentStep()
    }
  },
  computed: {
    ...mapGetters({
      currentProgress: 'cocktailProgress/getCurrentProgress',
      currentUser: 'auth/getUser',
      isAdmin: 'auth/isAdmin',
      svColors: 'appearance/getSvColors'
    }),
    progress () {
      return this.currentProgress || this.heldProgress
    },
    // landscape (kiosk, desktop): steps and current step side by side, filling the screen
    wide () {
      return this.$q.screen.width >= 600 && this.$q.screen.width > this.$q.screen.height
    },
    steps () {
      return this.progress?.steps || []
    },
    showSteps () {
      return this.steps.length > 1
    },
    currentStepIndex () {
      return this.steps.findIndex(x => x.state === 'CURRENT')
    },
    currentParts () {
      const step = this.steps[this.currentStepIndex]
      return step ? this.stepParts(step) : []
    },
    currentStepClass () {
      if (this.isEnded) {
        return null
      }
      return this.isManual ? 'bg-warning text-black' : 'bg-sv-cocktailprogress text-sv-cocktailprogress'
    },
    canCancel () {
      return !!this.progress && !this.isEnded && (this.isAdmin || this.currentUser?.id === this.progress.userId)
    }
  },
  methods: {
    pageStyle (offset, height) {
      return this.wide ? { height: (height - offset) + 'px' } : { minHeight: (height - offset) + 'px' }
    },
    markerIcon (step) {
      if (step.state === 'DONE') {
        return mdiCheck
      }
      if (step.state === 'CURRENT' && (this.isEnded || this.isManual)) {
        return this.isEnded ? this.stateIcon : mdiPause
      }
      return undefined
    },
    scrollToCurrentStep () {
      this.$nextTick(() => {
        const list = this.$refs.steps
        const row = list?.children[this.currentStepIndex]
        if (row) {
          list.scrollTop = row.offsetTop - (list.clientHeight - row.offsetHeight) / 2
        }
      })
    },
    goBack () {
      if (window.history.state?.back) {
        this.$router.back()
      } else {
        this.$router.push({ name: 'simplerecipes' })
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
    },
    onTare () {
      this.taring = true
      CocktailService.tareLoadCell()
        .finally(() => {
          this.taring = false
        })
    }
  }
}
</script>

<style scoped>
.sop-step {
  min-height: 42px;
  padding: 4px 10px 4px 6px;
  border-radius: 21px;
  font-size: 1.05rem;
}

/* inset shadow instead of a border: a border would push the number off centre */
.sop-ring {
  box-shadow: inset 0 0 0 2px currentColor;
}

.sop-spin {
  animation: sop-spin 4s linear infinite;
}

.sop-spin--back {
  animation-direction: reverse;
  animation-duration: 2.9s;
}

@keyframes sop-spin {
  to {
    transform: rotate(360deg);
  }
}

@media (prefers-reduced-motion: reduce) {
  .sop-spin {
    animation: none;
  }
}
</style>
