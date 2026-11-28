<template>
  <q-dialog
    :model-value="show"
    persistent
    maximized
  >
    <q-card
      :dark="dark"
    >
      <q-card-section>
        <q-toolbar>
          <q-toolbar-title class="text-center">
            <p class="text-h3" style="white-space: initial">
              {{ $t('component.donation_disclaimer.headline') }}
            </p>
            <p class="text-weight-thin">
              {{ $t('component.donation_disclaimer.headline_caption') }}
              <q-icon :name="mdiChevronDoubleDown"/>
            </p>
          </q-toolbar-title>
          <!--q-btn flat
                 round
                 size="xl"
                 dense
                 icon="close"
                 @click="closeDialog"
          /-->
        </q-toolbar>
      </q-card-section>
      <q-separator
        :dark="dark"
      />
      <q-card-section style="font-size: 15px; max-width: 800px" class="page-content">
        <q-card
          flat
          bordered
          :dark="dark"
        >
          <q-card-section>
            <h6 class="text-center">
              {{ $t('component.donation_disclaimer.headline_2') }}
            </h6>
            <p>
              {{ $t('component.donation_disclaimer.introduction') }}
            </p>
            <div class="q-pa-md q-gutter-sm">
              <div class="row justify-center">
                <q-btn
                  style="width: 300px"
                  color="info"
                  :icon="mdiPaypal"
                  @click="clickDonatePaypal"
                >
                  {{ $t('component.donation_disclaimer.donate_paypal_btn_label') }}
                </q-btn>
              </div>
            </div>
            <div v-html="$t('component.donation_disclaimer.main_text')"/>
          </q-card-section>
          <q-card-section>
            <div class="q-gutter-sm">
              <div class="row justify-center">
                <q-btn
                  style="width: 300px"
                  color="info"
                  @click="clickDonatePaypal"
                  :icon="mdiPaypal"
                >
                  {{ $t('component.donation_disclaimer.donate_paypal_btn_label') }}
                </q-btn>
              </div>
            </div>
          </q-card-section>
          <q-separator
            :dark="dark"
          />
          <q-card-section>
            <div
              v-if="donationSettings.donated"
            >
              <div class="text-center">
                <p class="text-h5">
                  {{ $t('component.donation_disclaimer.action_box.donated.headline') }}
                </p>
                <p class="text-caption">
                  {{ $t('component.donation_disclaimer.action_box.donated.caption') }}
                </p>
              </div>
              <q-card-section>
                <div class="q-gutter-sm">
                  <div class="row justify-center">
                    <q-btn
                      color="positive"
                      style="width: 500px"
                      no-caps
                      :disable="loadingDonationModify"
                      @click="closeDialog"
                    >
                      {{ $t('component.donation_disclaimer.action_box.donated.close_btn') }}
                    </q-btn>
                  </div>
                  <div class="row justify-center">
                    <q-btn
                      color="negative"
                      style="width: 500px"
                      no-caps
                      :loading="loadingDonationModify"
                      @click="clickUndonate()"
                    >
                      {{ $t('component.donation_disclaimer.action_box.donated.revert_btn') }}
                    </q-btn>
                  </div>
                </div>
              </q-card-section>
            </div>
            <div
              v-else-if="!clickedDonated"
            >
              <p class="text-center text-h5">
                {{ $t('component.donation_disclaimer.action_box.not_donated.headline') }}
              </p>
              <q-card-section>
                <div class="q-gutter-sm">
                  <div class="row justify-center">
                    <q-btn
                      color="positive"
                      style="width: 500px"
                      no-caps
                      @click="clickedDonated = true"
                    >
                      {{ $t('component.donation_disclaimer.action_box.not_donated.donated_btn') }}
                    </q-btn>
                  </div>
                  <div class="row justify-center">
                    <q-btn
                      color="negative"
                      style="width: 500px"
                      no-caps
                      @click="closeDialog"
                    >
                      {{ $t('component.donation_disclaimer.action_box.not_donated.close_btn') }}
                    </q-btn>
                  </div>
                </div>
              </q-card-section>
            </div>
            <div v-else>
              <p class="text-center text-h5">
                {{ $t('component.donation_disclaimer.action_box.lying_is_no_nice.headline') }}
              </p>
              <q-card-section>
                <div class="q-gutter-sm">
                  <div class="row justify-center">
                    <q-checkbox
                      :dark="dark"
                      :label="$t('component.donation_disclaimer.action_box.lying_is_no_nice.checkbox')"
                      v-model:model-value="notLieCheckBox"
                    />
                  </div>
                  <div class="row justify-center">
                    <q-btn
                      color="positive"
                      style="width: 500px"
                      :disable="!notLieCheckBox"
                      :loading="loadingDonationModify"
                      no-caps
                      @click="clickConfirmDonate"
                    >
                      {{ $t('component.donation_disclaimer.action_box.lying_is_no_nice.confirm_btn') }}
                    </q-btn>
                  </div>
                  <div class="row justify-center">
                    <q-btn
                      color="grey"
                      :disable="loadingDonationModify"
                      style="width: 500px"
                      no-caps
                      @click="() => {clickedDonated = false; notLieCheckBox = false;}"
                    >
                      {{ $t('component.donation_disclaimer.action_box.lying_is_no_nice.go_back') }}
                    </q-btn>
                  </div>
                </div>
              </q-card-section>
            </div>
          </q-card-section>
        </q-card>
      </q-card-section>
    </q-card>
  </q-dialog>

</template>

<script>

import { mdiChevronDoubleDown, mdiEmoticon, mdiEmoticonExcited, mdiGithub } from '@mdi/js'

// PayPal logo from @mdi/js 4.x – brand icons were removed in @mdi/js 7
const mdiPaypal = "M8.32,21.97C8.21,21.92 8.08,21.76 8.06,21.65C8.03,21.5 8,21.76 8.66,17.56C9.26,13.76 9.25,13.82 9.33,13.71C9.46,13.54 9.44,13.54 10.94,13.53C12.26,13.5 12.54,13.5 13.13,13.41C16.38,12.96 18.39,11.05 19.09,7.75C19.13,7.53 19.17,7.34 19.18,7.34C19.18,7.33 19.25,7.38 19.33,7.44C20.36,8.22 20.71,9.66 20.32,11.58C19.86,13.87 18.64,15.39 16.74,16.04C15.93,16.32 15.25,16.43 14.05,16.46C13.25,16.5 13.23,16.5 13,16.65C12.83,16.82 12.84,16.79 12.45,19.2C12.18,20.9 12.08,21.45 12.04,21.55C11.97,21.71 11.83,21.85 11.67,21.93L11.56,22H10C8.71,22 8.38,22 8.32,21.97V21.97M3.82,19.74C3.63,19.64 3.5,19.47 3.5,19.27C3.5,19 6.11,2.68 6.18,2.5C6.27,2.32 6.5,2.13 6.68,2.06L6.83,2H10.36C14.27,2 14.12,2 15,2.2C17.62,2.75 18.82,4.5 18.37,7.13C17.87,10.06 16.39,11.8 13.87,12.43C13,12.64 12.39,12.7 10.73,12.7C9.42,12.7 9.32,12.71 9.06,12.85C8.8,13 8.59,13.27 8.5,13.6C8.46,13.67 8.23,15.07 7.97,16.7C7.71,18.33 7.5,19.69 7.5,19.72L7.47,19.78H5.69C4.11,19.78 3.89,19.78 3.82,19.74V19.74Z"
import { mapActions, mapGetters, mapMutations } from 'vuex'
import SystemService from '@/services/system.service.js'

export default {
  name: 'AppDonationDisclaimer',
  created () {
    this.mdiGithub = mdiGithub
    this.mdiPaypal = mdiPaypal
    this.mdiEmoticon = mdiEmoticon
    this.mdiEmoticonExcited = mdiEmoticonExcited
    this.mdiChevronDoubleDown = mdiChevronDoubleDown
  },
  data: () => {
    return {
      firstOpen: true,
      clickedDonated: false,
      notLieCheckBox: false,
      loadingDonationModify: false,
      timerTask: null
    }
  },
  computed: {
    ...mapGetters({
      show: 'common/isShowDonateDialog',
      donationSettings: 'common/getDonationSettings'
    }),
    dark () {
      return this.$route.path.includes('/simple/')
    }
  },
  watch: {
    show (val) {
      if (val) {
        this.firstOpen = false
        SystemService.setOpenedDonationDisclaimer()
      }
    },
    donationSettings: {
      immediate: true,
      handler (val) {
        if (this.timerTask !== null) {
          clearTimeout(this.timerTask)
          this.timerTask = null
        }
        if (val.showDisclaimer) {
          this.timerTask = setTimeout(() => {
            if (this.firstOpen) {
              this.setShowDonateDialog(true)
            }
          }, val.disclaimerDelay)
        }
      }
    }
  },
  methods: {
    ...mapMutations({
      setShowDonateDialog: 'common/setShowDonateDialog',
      openExternalLink: 'common/openExternalLink'
    }),
    ...mapActions({
      fetchGlobalSettings: 'common/fetchGlobalSettings'
    }),
    closeDialog () {
      this.clickedDonated = false
      this.setShowDonateDialog(false)
    },
    clickDonatePaypal () {
      this.openExternalLink('https://www.paypal.com/donate/?hosted_button_id=FQUPSE8DCXFMC')
    },
    clickConfirmDonate () {
      this.setDonated(true)
      this.notLieCheckBox = false
    },
    clickUndonate () {
      this.setDonated(false)
        .then(() => {
          this.clickedDonated = false
        })
    },
    setDonated (donated) {
      this.loadingDonationModify = true
      return SystemService.setDonated(donated)
        .then(() => {
          this.fetchGlobalSettings()
        })
        .finally(() => {
          this.loadingDonationModify = false
        })
    }
  }
}

</script>

<style scoped>

</style>
