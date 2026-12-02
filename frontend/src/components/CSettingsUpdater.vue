<template>
  <!-- next to the shutdown button; a found update or a running update gets its own line -->
  <div :class="isUpdateRunning || updateCandidate ? 'col-12' : 'col-auto'">
    <div
      class="column items-center q-gutter-sm"
      v-if="!isUpdateRunning && !updateCandidate"
    >
      <div>
        <q-btn
          size="xl"
          no-caps
          dense
          color="info"
          :icon="mdiUpdate()"
          :label="$t('component.settings_updater.check_btn_label')"
          @click="onCheckUpdate"
          :loading="searchUpdate"
        />
      </div>
      <q-banner
        v-if="errorMsg"
        rounded
        class="bg-negative text-white text-weight-bold"
      >
        {{ errorMsg }}
      </q-banner>
    </div>
    <q-card
      v-if="!isUpdateRunning && updateCandidate"
      class="bg-card-item-group text-card-item-group full-height text-center"
      :dark="color.cardItemGroupDark"
      flat
      bordered
    >
      <q-card-section
        v-if="updateCandidate.updateAvailable"
        class="row justify-center"
      >
        <div class="col-12 col-sm-10 col-md-8 col-lg-6">
          <div class="row items-center justify-center q-col-gutter-md">
            <div class="col-12 col-md-6">
              <h6>{{ $t('component.settings_updater.update_available') }}</h6>
              <p
                class="text-subtitle2"
              >
                v{{ updateCandidate.currentVersion }} -> v{{ updateCandidate.newestVersion }}
              </p>
            </div>
            <div class="col-12 col-md-6">
              <q-btn
                :loading="requestPerformUpdate"
                size="xl"
                no-caps
                dense
                color="info"
                :icon="mdiUpdate()"
                :label="$t('component.settings_updater.perform_btn_label')"
                @click="onPerformUpdate"
              />
            </div>
          </div>
        </div>
      </q-card-section>
      <q-card-section
        v-else
      >
        <p
          class="text-weight-medium"
        >
          {{ $t('component.settings_updater.no_update') }}
        </p>
      </q-card-section>
    </q-card>
    <q-card
      v-if="isUpdateRunning"
      class="bg-card-item-group text-card-item-group full-height"
      :dark="color.cardItemGroupDark"
      flat
      bordered
    >
      <q-card-section
        class="row q-col-gutter-md"
      >
        <div class="col-all text-center q-gutter-sm">
          <p class="text-h5">
            {{ $t('component.settings_updater.performing') }}
          </p>
          <q-badge
            color="warning"
            class="text-overline"
            style="font-size: 15px"
          >
            {{ $t('component.settings_updater.do_not_power_down') }}
          </q-badge>
        </div>
        <div class="col-all">
          <q-linear-progress
            :dark="color.cardItemGroupDark"
            query
            reverse
            rounded
            stripe
            color="info"
            size="xl"
          />
        </div>
      </q-card-section>
    </q-card>
  </div>
</template>

<script>

import { mapActions, mapGetters } from 'vuex'
import { mdiUpdate } from '@mdi/js'
import SystemService from '@/services/system.service.js'

export default {
  name: 'CSettingsUpdater',
  data () {
    return {
      requestPerformUpdate: false,
      searchUpdate: false,
      updateCandidate: '',
      errorMsg: ''
    }
  },
  methods: {
    mdiUpdate () {
      return mdiUpdate
    },
    onCheckUpdate () {
      this.searchUpdate = true
      this.errorMsg = ''
      this.updateCandidate = ''
      SystemService.getCheckUpdate()
        .then(data => {
          this.updateCandidate = data
        })
        .catch(err => {
          this.errorMsg = err?.response?.data?.message
        })
        .finally(() => {
          this.searchUpdate = false
        })
    },
    onPerformUpdate () {
      this.requestPerformUpdate = true
      this.performUpdate()
        .finally(() => {
          this.requestPerformUpdate = false
        })
    },
    ...mapActions({
      performUpdate: 'updater/performUpdate'
    })
  },
  computed: {
    ...mapGetters({
      color: 'appearance/getNormalColors',
      isUpdateRunning: 'updater/isUpdateRunning'
    })
  }
}
</script>

<style scoped>

</style>
