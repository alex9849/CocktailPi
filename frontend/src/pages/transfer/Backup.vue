<template>
  <q-card
    flat
    bordered
    class="bg-card-body text-card-body q-pa-md"
  >
    <div class="row q-col-gutter-md">
      <div class="col-12 col-md-6">
        <q-card
          class="full-height column bg-card-item-group text-card-item-group"
          :dark="color.cardItemGroupDark"
          flat
          bordered
        >
          <q-card-section class="col q-gutter-y-sm">
            <div class="text-subtitle1 text-weight-medium">
              <q-icon
                :name="mdiDatabaseExport"
                size="sm"
                class="q-mr-sm"
              />
              {{ $t('page.transfer.backup.download.headline') }}
            </div>
            <p class="text-body2">{{ $t('page.transfer.backup.download.text') }}</p>
          </q-card-section>
          <q-card-actions
            align="right"
            class="q-pa-md q-pt-none"
          >
            <q-btn
              color="primary"
              :label="$t('page.transfer.backup.download.btn_label')"
              :loading="downloading"
              :disable="busy && !downloading"
              @click="onDownload"
            />
          </q-card-actions>
        </q-card>
      </div>
      <div class="col-12 col-md-6">
        <q-card
          class="full-height column bg-card-item-group text-card-item-group"
          :dark="color.cardItemGroupDark"
          flat
          bordered
        >
          <q-card-section class="col q-gutter-y-sm">
            <div class="text-subtitle1 text-weight-medium">
              <q-icon
                :name="mdiDatabaseImport"
                size="sm"
                class="q-mr-sm"
              />
              {{ $t('page.transfer.backup.restore.headline') }}
            </div>
            <p class="text-body2">{{ $t('page.transfer.backup.restore.text') }}</p>
            <q-banner
              v-if="restoreFailedAt"
              rounded
              dense
              class="bg-negative text-white text-weight-medium"
            >
              {{ $t('page.transfer.backup.restore.last_restore_failed', { date: new Date(restoreFailedAt).toLocaleString() }) }}
            </q-banner>
          </q-card-section>
          <q-card-actions
            align="right"
            class="q-pa-md q-pt-none"
          >
            <q-btn
              color="primary"
              :label="$t('page.transfer.backup.restore.btn_label')"
              :loading="uploadProgress !== null"
              :percentage="uploadProgress"
              :disable="busy && uploadProgress === null"
              @click="openFilePicker({ accept: '.db', onChange: files => onFileSelected(files[0]) })"
            >
              <template #loading>
                <q-spinner class="on-left" />
                {{ $t('page.transfer.backup.restore.uploading', { percent: Math.round(uploadProgress) }) }}
              </template>
            </q-btn>
          </q-card-actions>
        </q-card>
      </div>
    </div>
  </q-card>
  <c-question
    :show="!!upload"
    :question="$t('page.transfer.backup.restore_dialog.headline')"
    :loading="restoring"
    ok-color="negative"
    :ok-button-text="$t('page.transfer.backup.restore_dialog.restore_btn_label')"
    :abort-button-text="$t('page.transfer.backup.restore_dialog.abort_btn_label')"
    @update:show="onCancel"
    @click-abort="onCancel"
    @click-ok="onConfirm"
  >
    <div
      v-if="upload"
      class="q-pt-md q-gutter-y-sm"
    >
      <div class="text-subtitle1 text-weight-medium">
        {{ $t('page.transfer.backup.restore_dialog.created', { date: new Date(upload.lastModified).toLocaleString() }) }}
      </div>
      <div class="text-body2">
        {{ countsText }}
      </div>
      <div class="row no-wrap items-start justify-center text-left text-weight-medium text-negative q-pt-sm">
        <q-icon
          :name="mdiAlertOutline"
          size="sm"
          class="q-mr-sm"
        />
        <span>{{ $t('page.transfer.backup.restore_dialog.warning') }}</span>
      </div>
    </div>
  </c-question>
  <q-dialog
    :model-value="restarting"
    persistent
  >
    <q-card class="full-width text-center">
      <q-card-section class="q-gutter-y-md">
        <h5>{{ $t('page.transfer.backup.restarting.headline') }}</h5>
        <q-spinner size="lg" />
        <p class="q-mb-none">
          {{ $t('page.transfer.backup.restarting.text') }}
        </p>
      </q-card-section>
    </q-card>
  </q-dialog>
</template>

<script>
import { mdiAlertOutline, mdiDatabaseExport, mdiDatabaseImport } from '@mdi/js'
import { useFilePicker } from 'quasar'
import CQuestion from '@/components/CQuestion.vue'
import { mapGetters } from 'vuex'
import SystemService from '@/services/system.service.js'
import WebsocketService from '@/services/websocket.service.js'

export default {
  name: 'TransferBackup',
  components: { CQuestion },
  setup () {
    return { openFilePicker: useFilePicker().openFilePicker }
  },
  data () {
    return {
      restoreFailedAt: null,
      downloading: false,
      // in percent while uploading
      uploadProgress: null,
      // the uploaded file and its content ({ lastModified, counts }) until confirmed or cancelled
      upload: null,
      restoring: false,
      restarting: false
    }
  },
  created () {
    this.mdiAlertOutline = mdiAlertOutline
    this.mdiDatabaseExport = mdiDatabaseExport
    this.mdiDatabaseImport = mdiDatabaseImport
    SystemService.getRestoreFailedAt().then(failedAt => {
      this.restoreFailedAt = failedAt
    })
  },
  computed: {
    ...mapGetters({
      color: 'appearance/getNormalColors'
    }),
    busy () {
      return this.downloading || this.uploadProgress !== null || !!this.upload
    },
    countsText () {
      return Object.entries(this.upload.counts)
        // no line break within "3 users"
        .map(([table, n]) => this.$t('page.transfer.backup.restore_dialog.' + table, n).replaceAll(' ', ' '))
        .join(' · ')
    }
  },
  methods: {
    onDownload () {
      this.downloading = true
      SystemService.downloadBackup()
        .finally(() => {
          this.downloading = false
        })
    },
    onFileSelected (file) {
      this.uploadProgress = 0
      SystemService.uploadRestore(file, progress => {
        this.uploadProgress = progress
      })
        .then(counts => {
          this.upload = { lastModified: file.lastModified, counts }
        })
        .finally(() => {
          this.uploadProgress = null
        })
    },
    onCancel () {
      if (!this.restoring) {
        this.upload = null
      }
    },
    async onConfirm () {
      this.restoring = true
      try {
        await SystemService.confirmRestore()
      } catch {
        return
      } finally {
        this.restoring = false
      }
      // The connection loss is expected: no reconnect banner
      WebsocketService.disconnectWebsocket()
      this.upload = null
      this.restarting = true
      await SystemService.waitForRestart()
      if (await SystemService.getRestoreFailedAt({ onErrorNotify: false }).catch(() => null)) {
        // The previous data was kept: the reload shows the failure
        location.reload()
        return
      }
      await this.$store.dispatch('auth/logout')
      // A full reload: appearance and language come from the restored database
      location.assign(this.$router.resolve({ name: 'login', query: { restored: 1 } }).href)
    }
  }
}
</script>
