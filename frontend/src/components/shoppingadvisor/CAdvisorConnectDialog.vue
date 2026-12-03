<template>
  <c-edit-dialog
    :show="show"
    @update:show="$emit('update:show', $event)"
    :title="$t('page.shopping_advisor.connect.title', { name: ingredient?.name })"
    :save-btn-label="$t('page.shopping_advisor.connect.save')"
    :abort-btn-label="$t('page.shopping_advisor.connect.abort')"
    :saving="saving"
    :valid="pumpId !== null && Number.isInteger(fillingLevel) && fillingLevel >= 0"
    @clickSave="connect"
  >
    <div class="text-left" data-test="connect-dialog">
      <q-banner v-if="ingredient?.source === 'BUY'" dense rounded class="bg-warning text-black q-mb-md">
        {{ $t('page.shopping_advisor.connect.buy_hint', { name: ingredient.name }) }}
      </q-banner>
      <div class="q-mb-md">
        <div class="text-weight-medium q-mb-xs">{{ $t('page.shopping_advisor.connect.pump') }}</div>
        <q-option-group v-model="pumpId" :options="pumpOptions" type="radio" :dark="colors.cardBodyDark" :disable="saving" />
      </div>
      <div>
        <!-- like the refill of a pump in the order dialog -->
        <div class="row no-wrap items-center">
          <q-input
            v-model.number="fillingLevel"
            class="col"
            type="number"
            min="0"
            suffix="ml"
            outlined
            dense
            hide-bottom-space
            :dark="colors.cardBodyDark"
            :label="$t('page.shopping_advisor.connect.filling_label')"
            :disable="saving"
          />
          <q-btn v-if="ingredient?.bottleSize" dense class="q-ml-xs" color="green" :disable="saving" @click="fillingLevel = ingredient.bottleSize">
            <div class="q-gutter-xs row">
              <q-icon class="text-white">
                <img style="filter: brightness(0) invert(1);" src="~@/assets/icons/refill-bottle.svg"/>
              </q-icon>
              <p>{{ $t('component.make_cocktail_pump_editor.refill_btn_label') }}</p>
            </div>
          </q-btn>
        </div>
        <div class="text-caption q-mt-xs" style="opacity: 0.8">{{ $t('page.shopping_advisor.connect.filling_hint') }}</div>
      </div>
    </div>
  </c-edit-dialog>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useStore } from 'vuex'
import CEditDialog from '@/components/CEditDialog.vue'
import PumpService, { pumpDtoMapper } from '@/services/pump.service.js'

const props = defineProps({
  show: { type: Boolean, required: true },
  // {id, name, source, bottleSize}
  ingredient: { type: Object, default: null },
  // the n-th suggestion: the n-th free pump is preselected
  suggestedIndex: { type: Number, default: 0 }
})
const emit = defineEmits(['update:show'])

const { t } = useI18n()
const store = useStore()
const colors = computed(() => store.getters['appearance/getNormalColors'])

const pumpId = ref(null)
const fillingLevel = ref(0)
const saving = ref(false)

const freePumps = computed(() => store.getters['pumpLayout/getLayout'].filter(p => !p.currentIngredient))
const pumpTypes = { dc: 'dc_pump', stepper: 'stepper_pump', valve: 'valve' }
const pumpOptions = computed(() => freePumps.value.map(p => ({
  value: p.id,
  label: (p.name || t('common.pump_fallback_name', { id: p.id })) + ' · ' + t('component.pump_card.' + pumpTypes[p.type])
})))

watch(() => props.show, show => {
  if (show) {
    pumpId.value = freePumps.value[Math.min(props.suggestedIndex, freePumps.value.length - 1)].id
    fillingLevel.value = 0
  }
})

// the same request as the pump editor in the order dialog
async function connect () {
  const pump = freePumps.value.find(p => p.id === pumpId.value)
  saving.value = true
  try {
    await PumpService.patchPump(pump.id, pumpDtoMapper.toPumpPatchDto({
      type: pump.type,
      currentIngredient: { id: props.ingredient.id },
      fillingLevelInMl: fillingLevel.value
    }))
    emit('update:show', false)
    // the connected pump was one of the planned free pumps (unset: all free pumps, that follows by itself)
    const planned = store.state.shoppingAdvisor.freePumps
    store.commit('shoppingAdvisor/update', {
      freePumps: planned == null ? planned : Math.max(1, planned - 1),
      revision: store.state.shoppingAdvisor.revision + 1
    })
  } catch (error) {
    // shown by the axios interceptor
  } finally {
    saving.value = false
  }
}
</script>
