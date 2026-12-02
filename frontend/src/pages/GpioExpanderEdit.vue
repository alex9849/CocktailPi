<template>
  <q-page class="page-content" padding>
    <h5>{{ isNew ? $t('page.gpio_expander_edit.headline_add') : $t('page.gpio_expander_edit.headline_edit') }}</h5>
    <q-card
      flat
      bordered
      class="q-pa-md bg-card-body text-card-body"
    >
      <q-form
        class="q-col-gutter-md"
        @submit.prevent="saveGpioBoard"
      >
        <div class="col-12">
          <q-card
            flat
            bordered
            class="q-pa-md bg-card-item-group text-card-item-group"
          >
            <c-assistant-container>
              <template v-slot:fields>
                <q-input
                  :dark="color.cardItemGroupDark"
                  :label="$t('page.gpio_expander_edit.board_name_label')"
                  outlined
                  hide-bottom-space
                  v-model:model-value="v.expander.name.$model"
                  :disable="saving"
                />
                <q-select
                  :dark="color.cardItemGroupDark"
                  :disable="!isNew || saving"
                  :label="$t('page.gpio_expander_edit.board_type_label')"
                  v-model:model-value="v.expander.boardModel.$model"
                  :options="i2cExpanderBoardTypes"
                  emit-value
                  map-options
                  outlined
                  hide-bottom-space
                />
              </template>
            </c-assistant-container>
          </q-card>
        </div>
        <div class="col-12">
          <q-card
            flat
            bordered
            class="q-pa-md bg-card-item-group text-card-item-group"
          >
            <c-assistant-container>
              <template v-slot:fields>
                <q-card
                  :dark="color.cardItemGroupDark"
                  class="bg-card-item-group text-card-item-group"
                  bordered
                  flat
                >
                  <q-card-section class="q-gutter-sm">
                    <div
                      class="row justify-end items-center"
                    >
                      <div class="col-grow">
                        <p class="text-weight-medium text-body1">{{ $t('page.gpio_expander_edit.devices_headline') }}</p>
                      </div>
                      <div class="col-shrink">
                        <q-btn
                          class="bg-info text-white"
                          :icon="mdiSync"
                          @click="fetchI2cProbe"
                          :disable="i2cProber.loading"
                          dense
                          no-caps
                          :label="$t('page.gpio_expander_edit.recheck_btn_label')"
                        />
                      </div>
                    </div>
                    <q-card
                      v-if="i2cProber.loading"
                      flat
                      bordered
                      :dark="color.cardItemGroupDark"
                      class="bg-card-item-group text-card-item-group"
                    >
                      <q-card-section class="q-gutter-md">
                        <div class="row justify-center">
                            <q-spinner class="col" size="xl" />
                        </div>
                        <div class="row justify-center">
                          {{ $t('page.gpio_expander_edit.probing') }}
                        </div>
                      </q-card-section>
                    </q-card>
                    <q-list
                      :dark="color.cardItemGroupDark"
                      v-if="!i2cProber.loading && i2cProber.probe.length !== 0"
                      bordered
                      separator
                      class="rounded-borders"
                    >
                      <q-item
                        :dark="color.cardItemGroupDark"
                        v-for="i2cDevice in i2cProber.probe"
                        :key="i2cDevice.address"
                        clickable
                        @click="() => {v.expander.address.$model = i2cDevice.address}"
                        :v-ripple="false"
                        :disable="i2cDevice.inUse && i2cDevice.resource.id !== expander.id"
                      >
                        <q-item-section avatar>
                          <q-radio
                            :dark="color.cardItemGroupDark"
                            :model-value="v.expander.address.$model"
                            @update:modelValue="v.expander.address.$model = $event"
                            :val="i2cDevice.address"
                            dense
                            :disable="i2cDevice.inUse && i2cDevice.resource.id !== expander.id"
                          >
                            <template v-slot:default>
                              {{ $t('page.gpio_expander_edit.address', { dec: i2cDevice.address, hex: i2cDevice.address.toString(16) }) }}
                            </template>
                          </q-radio>
                        </q-item-section>
                        <q-item-section
                          v-if="i2cDevice.inUse && i2cDevice.resource.id !== expander.id"
                          class="text-italic text-grey-7"
                        >
                          {{ $t('common.in_use') }}
                        </q-item-section>
                        <q-item-section
                          v-if="i2cDevice.inUse"
                        >
                          <q-item-label caption>
                            {{ $t('page.gpio_expander_edit.in_use_by', { name: i2cDevice.resource.name }) }}
                          </q-item-label>
                        </q-item-section>
                      </q-item>
                    </q-list>
                    <q-card
                      v-if="!i2cProber.loading && i2cProber.probe.length === 0"
                      flat
                      bordered
                      :dark="color.cardItemGroupDark"
                      class="bg-card-item-group text-card-item-group"
                    >
                      <q-card-section
                        class="flex justify-center items-center"
                      >
                        <p>
                          <q-icon
                            size="md"
                            :name="mdiAlert"
                          />
                          {{ $t('page.gpio_expander_edit.no_devices') }}
                        </p>
                      </q-card-section>
                    </q-card>
                  </q-card-section>
                </q-card>
              </template>
            </c-assistant-container>
          </q-card>
        </div>
        <div class="col">
          <q-card-actions class="q-pa-none">
            <q-btn
              style="width: 100px"
              color="positive"
              :label="$t('common.save')"
              :loading="saving"
              :disable="v.expander.$invalid"
              @click="saveGpioBoard"
            />
            <q-btn
              style="width: 100px"
              color="negative"
              :label="$t('common.abort')"
              :disable="saving"
              @click="$router.push({name: 'gpiomanagement'})"
            />
          </q-card-actions>
        </div>
      </q-form>
    </q-card>
  </q-page>
</template>

<script>

import CAssistantContainer from '@/components/CAssistantContainer.vue'
import { mdiAlert, mdiSync } from '@mdi/js'
import SystemService from '@/services/system.service.js'
import { i2cExpanderBoardTypes } from '@/mixins/constants.js'
import GpioService, { gpioBoardDtoMapper } from '@/services/gpio.service.js'
import { required } from '@vuelidate/validators'
import useVuelidate from '@vuelidate/core'
import { mapGetters } from 'vuex'

export default {
  name: 'GpioExpanderEdit',
  created () {
    this.mdiAlert = mdiAlert
    this.mdiSync = mdiSync
    this.fetchI2cProbe()
  },
  async beforeRouteEnter (to, from) {
    if (to.name === 'gpioexpandereditor') {
      let board
      try {
        board = await GpioService.getBoard(to.params.id)
      } catch (e) {
        if (e.response.status === 404) {
          return { name: '404Page' }
        }
      }
      return vm => {
        vm.expander = board
      }
    }
    return true
  },
  components: { CAssistantContainer },
  mixins: [i2cExpanderBoardTypes],
  data: () => {
    return {
      i2cProber: {
        loading: true,
        probe: []
      },
      saving: false,
      expander: {
        id: -1,
        name: '',
        address: '',
        boardModel: '',
        type: 'i2c'
      }
    }
  },
  setup () {
    return {
      v: useVuelidate()
    }
  },
  methods: {
    saveGpioBoard () {
      if (this.v.expander.$invalid) {
        return
      }
      let promise
      this.saving = true
      if (this.isNew) {
        promise = GpioService.createGpioBoard(gpioBoardDtoMapper.toGpioBoardDto(this.expander))
      } else {
        promise = GpioService.updateGpioBoard(this.expander.id, gpioBoardDtoMapper.toGpioBoardDto(this.expander))
      }
      promise
        .then(() => {
          this.$router.push({ name: 'gpiomanagement' })
        })
        .finally(() => {
          this.saving = false
        })
    },
    fetchI2cProbe () {
      this.i2cProber.loading = true
      return SystemService.getI2CProbe()
        .then(x => {
          this.i2cProber.probe = x
        })
        .catch(() => {
          // e.g. I2C disabled: the error message is already shown by the axios interceptor
          this.i2cProber.probe = []
        })
        .finally(() => {
          this.i2cProber.loading = false
        })
    }
  },
  computed: {
    isNew () {
      return this.$route.name === 'gpioexpanderadd'
    },
    ...mapGetters({
      color: 'appearance/getNormalColors'
    })
  },
  validations () {
    return {
      expander: {
        name: {
          required
        },
        address: {
          required
        },
        boardModel: {
          required
        }
      }
    }
  }
}
</script>

<style scoped>

</style>
