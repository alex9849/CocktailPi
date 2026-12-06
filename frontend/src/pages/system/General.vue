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
  <q-card
    bordered
    class="bg-card-body text-card-body q-pa-md q-mt-md"
  >
    <q-form
      class="q-col-gutter-md"
      @submit.prevent="onClickSaveDefaultFilter"
    >
      <div class="row">
        <q-card
          class="col bg-card-item-group text-card-item-group"
          :dark="colors.cardItemGroupDark"
          flat
          bordered
        >
          <q-card-section class="q-gutter-y-sm">
            <p class="text-subtitle2">{{ $t('page.system_mgmt.default_filter.headline') }}</p>
            <q-card
              class="bg-card-item-group text-card-item-group"
              :dark="colors.cardItemGroupDark"
              bordered
              flat
            >
              <q-toggle
                :dark="colors.cardItemGroupDark"
                :label="$t('page.system_mgmt.default_filter.enable_btn_label')"
                color="green"
                :disable="defaultFilter.saving"
                v-model="defaultFilter.data.enable"
              />
            </q-card>
            <c-fabricable-filter
              v-if="defaultFilter.data.enable"
              :disable="defaultFilter.saving"
              v-model="defaultFilter.data.filter.fabricable"
            />
          </q-card-section>
        </q-card>
      </div>
      <div class="row justify-end">
        <q-btn
          :label="$t('page.system_mgmt.default_filter.save_btn_label')"
          :loading="defaultFilter.saving"
          color="green"
          @click="onClickSaveDefaultFilter"
        />
      </div>
    </q-form>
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
import CFabricableFilter from '@/components/CFabricableFilter.vue'

export default {
  name: 'SystemGeneral',
  components: { CSettingsUpdater, CQuestion, CFabricableFilter },
  async beforeRouteEnter (to, from) {
    const defaultFilter = await SystemService.getDefaultFilter()
    return vm => {
      vm.defaultFilter.data = defaultFilter
    }
  },
  data: () => {
    return {
      defaultFilter: {
        saving: false,
        data: {
          enable: false,
          filter: {
            fabricable: ''
          }
        }
      },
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
      isSuperAdmin: 'auth/isSuperAdmin',
      colors: 'appearance/getNormalColors'
    })
  },
  methods: {
    onClickSaveDefaultFilter () {
      if (this.defaultFilter.saving) {
        return
      }
      this.defaultFilter.saving = true
      SystemService.setDefaultFilter(this.defaultFilter.data)
        .then((x) => {
          this.defaultFilter.data = x
          this.$q.notify({
            type: 'positive',
            message: this.$t('page.system_mgmt.default_filter.notifications.settings_updated')
          })
        })
        .finally(x => {
          this.defaultFilter.saving = false
        })
    },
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
