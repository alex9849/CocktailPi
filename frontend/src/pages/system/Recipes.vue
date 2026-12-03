<template>
  <q-card
    bordered
    class="bg-card-body text-card-body q-pa-md q-mb-md"
  >
    <q-form
      class="q-col-gutter-md"
      @submit.prevent="onClickSaveDefaultFilter"
    >
      <div class="row">
        <q-card
          class="col bg-card-item-group text-card-item-group"
          :dark="color.cardItemGroupDark"
          flat
          bordered
        >
          <q-card-section class="q-gutter-y-sm">
            <p class="text-subtitle2">{{ $t('page.system_mgmt.default_filter.headline') }}</p>
            <q-card
              class="bg-card-item-group text-card-item-group"
              :dark="color.cardItemGroupDark"
              bordered
              flat
            >
              <q-toggle
                :dark="color.cardItemGroupDark"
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
  <q-card
    bordered
    class="bg-card-body text-card-body q-pa-md"
    data-test="event-mode-card"
  >
    <q-form
      class="q-col-gutter-md"
      @submit.prevent="onClickSaveEventMode"
    >
      <div class="row">
        <q-card
          class="col bg-card-item-group text-card-item-group"
          :dark="color.cardItemGroupDark"
          flat
          bordered
        >
          <q-card-section class="q-gutter-y-sm">
            <p class="text-subtitle2">{{ $t('page.system_mgmt.event_mode.headline') }}</p>
            <p class="text-body2">{{ $t('page.system_mgmt.event_mode.description') }}</p>
            <q-card
              class="bg-card-item-group text-card-item-group"
              :dark="color.cardItemGroupDark"
              bordered
              flat
            >
              <q-toggle
                :dark="color.cardItemGroupDark"
                :label="$t('page.system_mgmt.event_mode.enable_btn_label')"
                color="green"
                :disable="eventMode.saving"
                v-model="eventMode.enable"
                data-test="event-mode-toggle"
              />
            </q-card>
            <q-select
              v-if="eventMode.enable"
              outlined
              hide-bottom-space
              :dark="color.cardItemGroupDark"
              :label="$t('page.system_mgmt.event_mode.collection_label')"
              :options="eventMode.collections"
              option-label="name"
              option-value="id"
              emit-value
              map-options
              :disable="eventMode.saving"
              v-model="eventMode.collectionId"
              data-test="event-mode-collection"
            >
              <template v-slot:no-option>
                <q-item>
                  <q-item-section class="text-grey">
                    {{ $t('page.system_mgmt.event_mode.no_collections') }}
                  </q-item-section>
                </q-item>
              </template>
            </q-select>
          </q-card-section>
        </q-card>
      </div>
      <div class="row justify-end">
        <q-btn
          :label="$t('page.system_mgmt.event_mode.save_btn_label')"
          :loading="eventMode.saving"
          :disable="eventMode.enable && !eventMode.collectionId"
          color="green"
          data-test="event-mode-save"
          @click="onClickSaveEventMode"
        />
      </div>
    </q-form>
  </q-card>
</template>

<script>
import { mapGetters } from 'vuex'
import SystemService from '@/services/system.service.js'
import CollectionService from '@/services/collection.service.js'
import CFabricableFilter from '@/components/CFabricableFilter.vue'

export default {
  name: 'SystemRecipes',
  components: { CFabricableFilter },
  async beforeRouteEnter (to, from) {
    const [defaultFilter, collections] = await Promise.all([
      SystemService.getDefaultFilter(), CollectionService.getCollections()
    ])
    return vm => {
      vm.defaultFilter.data = defaultFilter
      const eventMode = vm.$store.getters['common/getEventMode']
      vm.eventMode.collections = collections
      vm.eventMode.enable = !!eventMode
      vm.eventMode.collectionId = eventMode?.collectionId ?? null
    }
  },
  data: () => {
    return {
      eventMode: {
        saving: false,
        enable: false,
        collectionId: null,
        collections: []
      },
      defaultFilter: {
        saving: false,
        data: {
          enable: false,
          filter: {
            fabricable: ''
          }
        }
      }
    }
  },
  computed: {
    ...mapGetters({
      color: 'appearance/getNormalColors'
    })
  },
  methods: {
    onClickSaveEventMode () {
      this.eventMode.saving = true
      SystemService.setEventMode(this.eventMode.enable ? this.eventMode.collectionId : null)
        .then(() => this.$store.dispatch('common/fetchGlobalSettings'))
        .then(() => {
          this.$q.notify({
            type: 'positive',
            message: this.$t('page.system_mgmt.event_mode.notifications.settings_updated')
          })
        })
        .finally(() => {
          this.eventMode.saving = false
        })
    },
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
    }
  }
}
</script>
