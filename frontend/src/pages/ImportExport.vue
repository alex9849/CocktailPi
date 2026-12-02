<template>
  <q-page class="page-content" padding>
    <h5 class="q-mb-md">{{ $t('page.transfer.headline') }}</h5>
    <q-card flat bordered class="bg-card-body text-card-body q-pa-md q-mb-md">
      <div class="row q-col-gutter-md">
        <div
          v-for="button in tiles"
          :key="button.routeName"
          class="col"
        >
          <router-link
            :to="{name: button.routeName}"
            class="no-link-format"
          >
            <q-card
              :dark="colors.cardItemGroupDark"
              flat
              bordered
              class="full-height"
              :class="[
                $q.screen.lt.sm ? 'q-pa-sm' : 'q-pa-md',
                $route.name === button.routeName ? 'bg-primary text-primary' : 'bg-card-item-group text-card-item-group'
              ]"
            >
              <div
                v-if="$q.screen.lt.sm"
                class="column items-center text-center"
              >
                <q-icon
                  :name="button.icon"
                  size="md"
                />
                <div class="text-subtitle1 text-weight-medium">{{ button.name }}</div>
              </div>
              <div
                v-else
                class="row no-wrap items-center"
              >
                <q-icon
                  :name="button.icon"
                  size="xl"
                  class="q-mr-md"
                />
                <div class="text-h6">{{ button.name }}</div>
              </div>
            </q-card>
          </router-link>
        </div>
      </div>
    </q-card>
    <router-view />
  </q-page>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
const { t } = useI18n()
const store = useStore()
const router = useRouter()

const colors = computed(() => store.getters['appearance/getNormalColors'])

const tiles = computed(() => [{
  icon: 'download',
  name: t('page.transfer.export_btn_label'),
  routeName: 'export'
}, {
  icon: 'upload',
  name: t('page.transfer.import_btn_label'),
  routeName: 'import'
}, {
  icon: 'settings_backup_restore',
  name: t('page.transfer.backup_btn_label'),
  routeName: 'backup'
}].filter(tile => (router.resolve({ name: tile.routeName }).meta.reqLevel ?? 0) <= store.getters['auth/getAdminLevel']))
</script>
