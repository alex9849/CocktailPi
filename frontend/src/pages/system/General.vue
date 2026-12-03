<template>
  <q-card
    bordered
    class="bg-card-body text-card-body"
  >
    <q-card-section>
      <div class="row justify-center items-start q-col-gutter-md">
        <div class="col-auto">
          <q-btn
            size="xl"
            :icon="mdiPower"
            no-caps
            dense
            color="red"
            @click="shutdown.dialog = true"
          >
            {{ $t('page.system_mgmt.system.shutdown_btn_label') }}
          </q-btn>
        </div>
        <c-settings-updater v-if="isSuperAdmin" />
      </div>
    </q-card-section>
  </q-card>
  <c-question
    v-model:show="shutdown.dialog"
    :question="$t('page.system_mgmt.system.shutdown_dialog.headline')"
    @clickAbort="shutdown.dialog = false"
    @clickOk="doShutdown"
    ok-color="red"
    :abort-button-text="$t('page.system_mgmt.system.shutdown_dialog.abort_btn_label')"
    :ok-button-text="$t('page.system_mgmt.system.shutdown_dialog.shutdown_btn_label')"
  >
    <template v-slot:buttons>
      <q-btn
        color="grey"
        @click="() => shutdown.dialog = false"
        style="width: 150px"
      >
        {{ $t('page.system_mgmt.system.shutdown_dialog.abort_btn_label') }}
      </q-btn>
      <q-btn
        color="warning"
        style="width: 150px"
        @click="doReboot"
      >
        {{ $t('page.system_mgmt.system.shutdown_dialog.reboot_btn_label') }}
      </q-btn>
      <q-btn
        color="red"
        style="width: 150px"
        @click="doShutdown"
      >
        {{ $t('page.system_mgmt.system.shutdown_dialog.shutdown_btn_label') }}
      </q-btn>
    </template>
  </c-question>
</template>

<script>
import { mdiPower } from '@mdi/js'
import { mapGetters } from 'vuex'
import CQuestion from '@/components/CQuestion.vue'
import CSettingsUpdater from '@/components/CSettingsUpdater.vue'
import SystemService from '@/services/system.service.js'

export default {
  name: 'SystemGeneral',
  components: { CSettingsUpdater, CQuestion },
  data: () => {
    return {
      shutdown: {
        dialog: false
      }
    }
  },
  created () {
    this.mdiPower = mdiPower
  },
  computed: {
    ...mapGetters({
      isSuperAdmin: 'auth/isSuperAdmin'
    })
  },
  methods: {
    doReboot () {
      SystemService.doShutdown(true)
        .finally(() => {
          this.shutdown.dialog = false
        })
    },
    doShutdown () {
      SystemService.doShutdown(false)
        .finally(() => {
          this.shutdown.dialog = false
        })
    }
  }
}
</script>
