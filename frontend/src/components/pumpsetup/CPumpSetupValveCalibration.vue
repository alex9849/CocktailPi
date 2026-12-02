<template>
  <c-assistant-container>
    <template v-slot:explanations>
      <p>
        {{ $t('component.pump_setup_valve_calibration.explanation') }}
      </p>
    </template>
    <template v-slot:fields>
      <div
        class="q-gutter-y-md"
      >
        <div class="row justify-center">
          <q-badge
            :color="hasLoadCellCalibrated ? 'positive' : 'warning'"
            style="font-size: 14px"
          >
            <q-icon :name="hasLoadCellCalibrated ? mdiCheck : mdiAlertOutline" size="lg" />
            <p v-if="!hasLoadCell" v-html="$t('component.pump_setup_valve_calibration.not_set_up')" />
            <p v-else-if="!hasLoadCellCalibrated" v-html="$t('component.pump_setup_valve_calibration.not_calibrated')" />
            <p v-else>{{ $t('component.pump_setup_valve_calibration.ready') }}</p>
          </q-badge>
        </div>
        <div class="row justify-center">
          <q-btn
            color="positive"
            :label="$t('component.pump_setup_valve_calibration.setup_btn_label')"
            :icon="mdiCogs"
            @click="$router.push({name: 'loadcellsettings'})"
          />
        </div>
      </div>
    </template>
  </c-assistant-container>
</template>

<script>
import { defineComponent } from 'vue'
import CAssistantContainer from '@/components/CAssistantContainer.vue'
import { mapGetters } from 'vuex'
import { mdiCogs, mdiCheck, mdiAlertOutline } from '@mdi/js'

export default defineComponent({
  name: 'CPumpSetupValveCalibration',
  components: { CAssistantContainer },
  props: {
    hasLoadCell: {
      type: Boolean,
      required: true
    },
    hasLoadCellCalibrated: {
      type: Boolean,
      required: true
    }
  },
  setup () {
    return {
      mdiCogs, mdiCheck, mdiAlertOutline
    }
  },
  computed: {
    ...mapGetters({
      color: 'appearance/getNormalColors'
    })
  }
})
</script>
