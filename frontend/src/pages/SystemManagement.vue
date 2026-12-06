<template>
  <q-page class="page-content" padding>
    <h5 class="q-mb-md">{{ $t('page.system_mgmt.system.headline') }}</h5>
    <q-card flat bordered class="bg-card-body text-card-body q-pa-md q-mb-md">
      <div class="row q-col-gutter-md">
        <div
          v-for="button in tiles"
          :key="button.routeName"
          class="col-6 col-sm"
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
                $q.screen.lt.lg ? 'q-pa-sm' : 'q-pa-md',
                $route.matched.some(r => r.name === button.routeName) ? 'bg-primary text-primary' : 'bg-card-item-group text-card-item-group'
              ]"
            >
              <div :class="$q.screen.lt.lg ? 'column items-center text-center' : 'row no-wrap items-center'">
                <q-icon
                  :name="button.icon"
                  :size="$q.screen.lt.lg ? 'md' : 'xl'"
                  :class="{ 'q-mr-md': $q.screen.gt.md }"
                />
                <div :class="$q.screen.lt.lg ? 'text-subtitle1 text-weight-medium' : 'text-h6'">{{ button.name }}</div>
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
const { t } = useI18n()
const store = useStore()

const colors = computed(() => store.getters['appearance/getNormalColors'])

const tiles = computed(() => [{
  icon: 'settings',
  name: t('page.system_mgmt.general_btn_label'),
  routeName: 'systemgeneral'
}, {
  icon: 'wifi',
  name: t('page.system_mgmt.network_btn_label'),
  routeName: 'systemnetwork'
}, {
  icon: 'palette',
  name: t('page.system_mgmt.appearance.headline'),
  routeName: 'systemappearance'
}, {
  icon: 'celebration',
  name: t('page.system_mgmt.event_mode.headline'),
  routeName: 'systemeventmode'
}, {
  icon: 'settings_backup_restore',
  name: t('page.transfer.headline'),
  routeName: 'importexport'
}])
</script>
