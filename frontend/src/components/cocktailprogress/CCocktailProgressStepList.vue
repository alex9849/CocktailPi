<template>
  <!-- no dark prop: QList would force white text, the steps keep the card's text colour -->
  <q-list>
    <q-item
      v-for="row in rows"
      :key="row.key"
      class="cpsl-row"
      :class="{ 'cpsl-row--open': open[row.group] }"
      :data-test="row.group && 'cocktail-progress-steps-' + row.group"
      :data-step-index="row.step && row.index"
    >
      <div class="cpsl-marker">
        <!-- an opened group has no marker, its steps show their own -->
        <q-avatar
          v-if="!open[row.group]"
          size="28px"
          :font-size="row.marker.icon ? '16px' : '13px'"
          :icon="row.marker.icon"
          :color="row.marker.color"
          :text-color="row.marker.color === 'warning' ? 'black' : row.marker.color"
          class="text-weight-bold"
          :class="row.marker.class"
          aria-hidden="true"
        >
          {{ row.marker.icon ? '' : row.index + 1 }}
        </q-avatar>
      </div>
      <q-item
        v-if="row.group"
        clickable
        v-ripple
        class="col rounded-borders text-weight-medium"
        style="min-height: 0; padding: 8px 12px"
        :aria-expanded="String(open[row.group])"
        @click="open[row.group] = !open[row.group]"
      >
        <q-item-section>{{ $t('component.cocktail_progress_dialog.steps_' + row.group, row.count) }}</q-item-section>
        <q-item-section
          side
          style="color: inherit"
        >
          <q-icon
            :name="open[row.group] ? mdiChevronUp : mdiChevronDown"
            size="20px"
          />
        </q-item-section>
      </q-item>
      <div
        v-else
        class="col"
        style="min-width: 0; padding: 8px 12px; border-radius: 8px"
        :class="row.boxClass"
      >
        <template
          v-for="(part, partIndex) in stepParts(row.step)"
          :key="partIndex"
        >
          <div
            class="cpsl-caption row no-wrap items-center"
            :class="{ 'q-mt-sm': partIndex > 0 }"
          >
            <q-icon
              :name="part.icon"
              size="16px"
              class="q-mr-xs"
            />
            {{ $t('component.cocktail_progress_dialog.' + part.label) }}
          </div>
          <div
            v-if="part.message"
            style="white-space: pre-line"
            :class="{ 'text-subtitle1': row.step.state === 'CURRENT' }"
          >
            {{ part.message }}
          </div>
          <div
            v-for="(psi, psiIndex) in part.ingredients"
            :key="psiIndex"
            style="padding: 1px 0"
            :class="{ 'text-subtitle1 text-weight-bold': part.manual && row.addingByHand }"
          >
            <span class="text-weight-bold">{{ psi.amount }} {{ psi.ingredient.unit }}</span>
            {{ psi.ingredient.name }}
          </div>
          <!-- live load cell reading; on the warning box, so everything is black or red -->
          <div
            v-if="part.manual && row.addingByHand && progress.showLoadCellValue"
            style="margin-top: 12px"
            data-test="cocktail-progress-scale"
          >
            <q-separator class="q-mb-sm" />
            <div class="row no-wrap items-center">
              <q-icon
                :name="mdiScale"
                size="24px"
                :aria-label="$t('component.cocktail_progress_dialog.scale_label')"
              />
              <div class="col q-pl-sm">
                <span class="text-h5 text-weight-bold cp-percent">{{ progress.loadCellValue }} g</span>
                <span
                  v-if="scaleTarget > 0"
                  class="q-pl-xs text-body2"
                >{{ $t('component.cocktail_progress_dialog.scale_target', { target: scaleTarget }) }}</span>
                <div
                  v-if="scaleOver > 0"
                  class="row no-wrap items-center text-body2 text-weight-bold q-mt-xs"
                >
                  <q-icon
                    :name="mdiAlert"
                    size="18px"
                    color="negative"
                    class="q-mr-xs"
                  />
                  {{ $t('component.cocktail_progress_dialog.scale_over', { over: scaleOver }) }}
                </div>
              </div>
              <q-btn
                outline
                no-caps
                color="black"
                style="min-height: 40px; font-weight: 600"
                :icon="mdiRestart"
                :label="$t('component.cocktail_progress_dialog.tare_btn_label')"
                :loading="taring"
                @click="onTare"
              />
            </div>
            <q-linear-progress
              v-if="scaleTarget > 0"
              class="q-mt-sm"
              :value="Math.max(0, Math.min(1, progress.loadCellValue / scaleTarget))"
              size="8px"
              rounded
              :stripe="scaleOver > 0"
              :color="scaleOver > 0 ? 'negative' : 'black'"
              track-color="white"
              :aria-label="$t('component.cocktail_progress_dialog.scale_label')"
            />
          </div>
        </template>
      </div>
    </q-item>
  </q-list>
</template>

<script>
import {
  mdiAlert, mdiAlertCircle, mdiCheck, mdiChevronDown, mdiChevronUp, mdiDotsHorizontal, mdiPause, mdiRestart, mdiScale,
  mdiStop
} from '@mdi/js'
import CocktailService from '@/services/cocktail.service.js'
import cocktailProgressState from '@/mixins/cocktailProgressState.js'

/**
 * Production steps of the progress dialog: [N completed] current, next 2 (phones: 1) [N more]. The collapsed groups
 * open on tap, the current step is kept in view.
 */
export default {
  name: 'CCocktailProgressStepList',
  mixins: [cocktailProgressState],
  props: {
    progress: {
      type: Object,
      required: true
    }
  },
  data () {
    return {
      open: { done: false, more: false },
      taring: false
    }
  },
  setup () {
    return { mdiAlert, mdiChevronDown, mdiChevronUp, mdiRestart, mdiScale }
  },
  mounted () {
    this.scrollToCurrentStep()
  },
  watch: {
    currentStepIndex () {
      this.scrollToCurrentStep()
    }
  },
  computed: {
    currentStepIndex () {
      return (this.progress.steps || []).findIndex(x => x.state === 'CURRENT')
    },
    rows () {
      const steps = (this.progress.steps || []).map((step, index) => ({ key: index, step, index, ...this.stepLook(step) }))
      const done = steps.filter(x => x.step.state === 'DONE')
      const rest = steps.filter(x => x.step.state !== 'DONE')
      const rows = []
      if (done.length > 0) {
        rows.push({ key: 'done', group: 'done', count: done.length, marker: { icon: mdiCheck, color: 'primary' } })
        if (this.open.done) {
          rows.push(...done)
        }
      }
      const shownCount = (rest[0]?.step.state === 'CURRENT' ? 1 : 0) + (this.$q.screen.lt.sm ? 1 : 2)
      // a single hidden step takes as much room as its summary: show it
      const hiddenCount = rest.length - shownCount
      if (hiddenCount < 2) {
        return rows.concat(rest)
      }
      rows.push(...(this.open.more ? rest : rest.slice(0, shownCount)))
      rows.push({ key: 'more', group: 'more', count: hiddenCount, marker: { icon: mdiDotsHorizontal, class: 'cpsl-ring' } })
      return rows
    }
  },
  methods: {
    // marker and box of a step; the current one is paused while waiting for the user, stopped after the end
    stepLook (step) {
      if (step.state === 'DONE') {
        return { marker: { icon: mdiCheck, color: 'primary' } }
      }
      if (step.state === 'UPCOMING') {
        return { marker: { class: 'cpsl-ring' } }
      }
      if (this.isEnded) {
        return { marker: { icon: this.progress.state === 'ERROR' ? mdiAlertCircle : mdiStop, color: 'primary' } }
      }
      if (this.isManual) {
        return {
          marker: { icon: mdiPause, color: 'warning' },
          boxClass: 'bg-warning text-black',
          addingByHand: this.progress.state === 'MANUAL_INGREDIENT_ADD'
        }
      }
      return { marker: { color: 'primary', class: 'cpsl-current' }, boxClass: 'bg-primary text-primary' }
    },
    onTare () {
      this.taring = true
      CocktailService.tareLoadCell()
        .finally(() => {
          this.taring = false
        })
    },
    scrollToCurrentStep () {
      this.$nextTick(() => {
        const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
        this.$el.querySelector(`[data-step-index="${this.currentStepIndex}"]`)
          ?.scrollIntoView({ block: 'nearest', behavior: reducedMotion ? 'auto' : 'smooth' })
      })
    }
  }
}
</script>

<style scoped>
.cpsl-row {
  position: relative;
  padding: 0 0 12px;
  min-height: 0;
}

/* line to the next marker */
.cpsl-row:not(:last-child):not(.cpsl-row--open)::before {
  content: '';
  position: absolute;
  left: 13px;
  top: 30px;
  bottom: 2px;
  width: 2px;
  border-radius: 1px;
  background: var(--q-card-header);
}

.cpsl-marker {
  flex: 0 0 28px;
  padding-top: 6px;
  margin-right: 12px;
}

/* inset shadow instead of a border: a border would push the number off centre */
.cpsl-ring {
  box-shadow: inset 0 0 0 2px currentColor;
}

.cpsl-current {
  box-shadow: 0 0 0 3px var(--q-card-header);
}

.cpsl-caption {
  font-size: 0.8rem;
  font-weight: 500;
  letter-spacing: 0.02em;
  margin-bottom: 2px;
}
</style>
