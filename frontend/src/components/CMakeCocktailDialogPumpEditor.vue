<template>
  <q-expansion-item class="rounded-borders overflow-hidden" :dark="dark">
    <template v-slot:header>
      <q-item-section avatar style="min-width: 40px">
        <q-icon :name="mdiPump" size="24px" />
      </q-item-section>
      <q-item-section>
        <q-item-label class="text-subtitle2">{{ $t('component.make_cocktail_pump_editor.headline') }}</q-item-label>
        <q-item-label caption style="color: inherit; opacity: 0.85">
          {{ $t('component.make_cocktail_pump_editor.summary', { ready: getPumpLayout.filter(x => x.state === 'READY').length, total: getPumpLayout.length }) }}
        </q-item-label>
      </q-item-section>
    </template>
    <div style="display: grid; gap: 10px; padding: 4px 12px 12px">
      <section
        v-for="pump in getPumpLayout"
        :key="pump.id"
        class="od-pump"
        :class="{ 'od-pump--needed': usedPumps.includes(pump) }"
        :aria-label="pumpName(pump)"
      >
        <div class="row no-wrap items-center" style="gap: 10px; min-height: 32px">
          <q-icon :name="{ dc: mdiPump, valve: mdiPipeValve }[pump.type] || stepperMotor" size="22px" />
          <div class="col" style="min-width: 0">
            <div class="ellipsis text-subtitle1 text-weight-bold" style="line-height: 1.2">{{ pumpName(pump) }}</div>
            <div v-if="usedPumps.includes(pump)" class="text-caption" style="line-height: 1.2">
              {{ $t('component.make_cocktail_pump_editor.needed_for_cocktail') }}
            </div>
          </div>
          <q-badge :color="pump.state === 'READY' ? 'positive' : 'negative'" text-color="white" style="padding: 3px 8px">
            <q-icon :name="pump.state === 'READY' ? mdiCheckCircle : mdiAlertCircle" size="14px" class="q-mr-xs" />
            {{ $t('component.make_cocktail_pump_editor.' + (pump.state === 'READY' ? 'state_ready' : 'state_incomplete')) }}
          </q-badge>
        </div>
        <div class="row items-start" style="gap: 8px; margin-top: 10px">
          <c-ingredient-selector
            style="flex: 1 1 220px; min-width: 0"
            outlined
            dense
            clearable
            hide-bottom-space
            filter-manual-ingredients
            filter-ingredient-groups
            :dark="dark"
            :label="$t('component.make_cocktail_pump_editor.ingredient')"
            :selected="pump.currentIngredient"
            @update:selected="patchPump(pump, 'currentIngredient', $event)"
            :disable="pumpState(pump.id).occupied"
            :no-input-options="missingAutomaticIngredients"
            :loading="loading.has(pump.id + 'currentIngredient')"
          >
            <template v-slot:afterIngredientName="{ scope }">
              <q-item-label v-if="missingAutomaticIngredients.some(x => x.id === scope.opt.id)" caption>
                {{ $t('component.make_cocktail_pump_editor.required_ingredient') }}
              </q-item-label>
            </template>
          </c-ingredient-selector>
          <div class="row no-wrap" style="gap: 8px; flex: 1 0 220px; max-width: 280px">
            <q-input
              class="col"
              outlined
              dense
              hide-bottom-space
              type="number"
              suffix="ml"
              debounce="500"
              :dark="dark"
              :label="$t('component.make_cocktail_pump_editor.filling_level')"
              :model-value="pump.fillingLevelInMl"
              @update:model-value="patchPump(pump, 'fillingLevelInMl', Number($event))"
              :loading="loading.has(pump.id + 'fillingLevelInMl')"
              :disable="pumpState(pump.id).occupied || loading.has(pump.id + 'refill')"
            />
            <q-btn
              unelevated
              no-caps
              style="border-radius: 8px"
              :class="simple ? 'bg-sv-btn-primary text-sv-btn-primary' : 'bg-primary text-primary'"
              :label="$t('component.make_cocktail_pump_editor.refill_btn_label')"
              :loading="loading.has(pump.id + 'refill')"
              :disable="pumpState(pump.id).occupied || !pump.currentIngredient || loading.has(pump.id + 'fillingLevelInMl')"
              @click="patchPump(pump, 'fillingLevelInMl', Number(pump.currentIngredient.bottleSize), 'refill')"
            />
          </div>
        </div>
        <q-separator class="q-mt-sm" :dark="dark" />
        <div class="row items-center" style="gap: 6px 8px; padding-top: 6px">
          <c-pumped-up-icon-button
            class="col"
            style="min-width: 130px; margin-left: -8px"
            :pump-id="pump.id"
            :pump-type="pump.type"
            :disable="pumpState(pump.id).occupied"
            :is-pumping-up="pumpState(pump.id).inPumpUp"
            :label="$t('component.make_cocktail_pump_editor.pumped_up')"
          />
          <div class="row no-wrap" style="gap: 8px">
            <c-pump-up-button
              v-for="reversed in pump.canControlDirection ? [true, false] : [false]"
              :key="String(reversed)"
              v-bind="actionBtnProps"
              :label="$t('component.pump_up_btn.' + (reversed ? 'tooltip_back' : 'tooltip_up'))"
              :pump-id="pump.id"
              :current-pump-direction-reversed="!pumpState(pump.id).forward"
              :running="pumpState(pump.id).inPumpUp"
              :disable="pumpState(pump.id).occupied"
              :pump-up-direction-reversed="reversed"
            />
            <c-pump-turn-on-off-button
              v-bind="actionBtnProps"
              :label="$t('component.pump_turn_on_btn.' + (pumpState(pump.id).occupied ? 'tooltip_off' : 'tooltip_on'))"
              :pump="pump"
              :running="pumpState(pump.id).occupied"
            />
          </div>
        </div>
      </section>
    </div>
  </q-expansion-item>
</template>

<script>
import PumpService, { pumpDtoMapper } from '@/services/pump.service.js'
import { mapGetters } from 'vuex'
import CIngredientSelector from '@/components/CIngredientSelector.vue'
import CPumpUpButton from '@/components/CPumpUpButton.vue'
import CPumpTurnOnOffButton from '@/components/CPumpTurnOnOffButton.vue'
import CPumpedUpIconButton from '@/components/CPumpedUpIconButton.vue'
import { mdiAlertCircle, mdiCheckCircle, mdiPipeValve, mdiPump } from '@mdi/js'
import { stepperMotor } from '@/services/svg.service.js'

/** The pumps, editable by pump ingredient editors: ingredient, filling level, pumped up, pump up and run. */
export default {
  name: 'CMakeCocktailDialogPumpEditor',
  components: { CPumpedUpIconButton, CPumpTurnOnOffButton, CPumpUpButton, CIngredientSelector },
  props: {
    neededIngredients: {
      type: Array,
      required: true
    },
    runningStateByPumpId: {
      type: Map,
      required: true
    },
    dark: {
      type: Boolean,
      default: false
    },
    simple: {
      type: Boolean,
      default: false
    }
  },
  setup () {
    return {
      mdiAlertCircle,
      mdiCheckCircle,
      mdiPipeValve,
      mdiPump,
      stepperMotor,
      actionBtnProps: { unelevated: true, noCaps: true, padding: '4px 12px', style: 'border-radius: 8px; min-height: 36px' }
    }
  },
  data () {
    return {
      // pump id + changed attribute ('refill' for the refill button) of the running requests
      loading: new Set()
    }
  },
  methods: {
    pumpName (pump) {
      return pump.name ? pump.printName : ('#' + String(pump.id))
    },
    // value null removes the attribute
    patchPump (pump, attr, value, loadingKey = attr) {
      const patch = value === null
        ? { type: pump.type, removeFields: [attr] }
        : { type: pump.type, removeFields: [], [attr]: value }
      this.loading.add(pump.id + loadingKey)
      PumpService.patchPump(pump.id, pumpDtoMapper.toPumpPatchDto(patch), false)
        .finally(() => {
          this.loading.delete(pump.id + loadingKey)
        })
    },
    pumpState (id) {
      const state = this.runningStateByPumpId.get(id)?.runningState
      return {
        occupied: !!state,
        forward: !!state?.forward,
        inPumpUp: !!state && !state.runInfinity
      }
    }
  },
  computed: {
    ...mapGetters({
      getPumpLayout: 'pumpLayout/getLayout',
      getReadyPumpIngredients: 'pumpLayout/getReadyPumpIngredients'
    }),
    // per needed ingredient the first ready pump with it, the one the cocktail uses
    usedPumps () {
      return this.neededIngredients
        .map(ingredient => this.getPumpLayout.find(x => x.currentIngredient?.id === ingredient.id && x.state === 'READY'))
        .filter(x => x)
    },
    missingAutomaticIngredients () {
      return this.neededIngredients
        .filter(x => x.type === 'automated' && !this.getReadyPumpIngredients.some(y => x.id === y.id))
    }
  }
}
</script>

<style scoped>
.od-pump {
  border: 1px solid rgba(127, 127, 127, 0.55);
  border-radius: 10px;
  padding: 10px 12px 6px;
}
.od-pump--needed {
  border-left: 5px solid var(--q-positive);
  padding-left: 8px;
}
</style>
