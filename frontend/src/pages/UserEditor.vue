<template>
  <q-page padding>
    <div class="page-content">
      <h5>{{ headline }}</h5>
      <q-banner v-if="form.error !== ''" rounded dense class="text-white bg-red-5" style="margin: 3px">
        {{ form.error }}
      </q-banner>
      <q-card
        flat
        bordered
        class="q-pa-md bg-card-body text-card-body"
      >
        <q-form
          class="q-col-gutter-md"
          @submit.prevent="onClickSave"
        >
          <div class="col-12">
            <q-card
              flat
              bordered
              class="bg-card-item-group text-card-item-group"
            >
              <q-card-section
                class="q-gutter-y-md"
              >
                <q-input
                  outlined
                  :dark="color.cardItemGroupDark"
                  v-model:model-value="v.editUser.username.$model"
                  :disable="form.loading || form.disable"
                  hide-bottom-space
                  :label="$t('page.user_editor.form.columns.username')"
                />
                <q-input
                  outlined
                  :dark="color.cardItemGroupDark"
                  v-model:model-value="v.editUser.password.$model"
                  :disable="form.loading || form.disable"
                  hide-bottom-space
                  :label="$t('page.user_editor.form.columns.password')"
                  :type="form.showPassword? 'text':'password'"
                >
                  <template v-slot:append>
                    <q-icon :name="form.showPassword? mdiEyeOff:mdiEye"
                            class="cursor-pointer"
                            @mousedown.prevent
                            @click="form.showPassword = !form.showPassword"/>
                  </template>
                </q-input>
                <q-select
                  outlined
                  :dark="color.cardItemGroupDark"
                  v-model:model-value="v.editUser.adminLevel.$model"
                  map-options
                  emit-value
                  hide-bottom-space
                  v-if="!isSelfUser"
                  :options="availableRoles"
                  :disable="form.loading || form.disable"
                  :label="$t('page.user_editor.form.columns.role')"
                />
                <c-ingredient-restriction-level-select
                  v-if="!isSelfUser && editUser.adminLevel < Role.ADMIN"
                  :dark="color.cardItemGroupDark"
                  v-model:model-value="editUser.restrictionLevelId"
                  hide-bottom-space
                  :disable="form.loading || form.disable"
                  :label="$t('page.user_editor.form.columns.restriction_level')"
                />
                <q-checkbox
                  :dark="color.cardItemGroupDark"
                  v-if="!isSelfUser"
                  :model-value="!v.editUser.accountNonLocked.$model"
                  @update:model-value="e => v.editUser.accountNonLocked.$model = !e"
                  :disable="form.loading || form.disable"
                  :label="$t('page.user_editor.form.columns.locked')"
                />
                <!-- like the default glass: marking a user replaces the previous default user when saved -->
                <template v-if="!isProfile">
                  <q-checkbox
                    :dark="color.cardItemGroupDark"
                    v-model:model-value="editUser.defaultUserLocal"
                    :disable="form.loading || form.disable"
                    :label="$t('page.user_editor.form.default_user.checkbox_local')"
                  />
                  <q-checkbox
                    :dark="color.cardItemGroupDark"
                    v-model:model-value="editUser.defaultUserRemote"
                    :disable="form.loading || form.disable"
                    :label="$t('page.user_editor.form.default_user.checkbox_remote')"
                  />
                  <template v-if="isDefaultUser">
                    <q-banner
                      v-if="editUser.adminLevel >= Role.ADMIN"
                      class="q-my-sm bg-warning text-black"
                      rounded
                      dense
                    >
                      {{ editUser.adminLevel >= Role.SUPER_ADMIN
                        ? $t('page.user_editor.form.default_user.super_admin_warning')
                        : $t('page.user_editor.form.default_user.admin_warning') }}
                    </q-banner>
                    <q-select
                      outlined
                      :dark="color.cardItemGroupDark"
                      v-model:model-value="idleTimeoutSeconds"
                      :options="idleTimeoutOptions"
                      :disable="form.loading || form.disable"
                      :label="$t('page.user_editor.form.default_user.idle_timeout_label', { username: editUser.username })"
                      emit-value
                      map-options
                    />
                  </template>
                </template>
              </q-card-section>
            </q-card>
          </div>
          <div v-if="!isProfile" class="col-12">
            <c-consumption-limits
              v-model="editUser.consumptionLimits"
              :dark="color.cardItemGroupDark"
              :disable="form.loading || form.disable"
            />
          </div>
          <div class="col-12">
            <q-card-actions
              v-if="isProfile && !form.profileEdit"
              class="q-pa-none"
            >
              <q-btn
                style="width: 100px"
                color="grey"
                no-caps
                @click="form.profileEdit = true; form.disable = false"
                :label="$t('page.user_editor.form.edit_btn_label')"
              />
            </q-card-actions>
            <q-card-actions
              v-else
              class="q-pa-none"
            >
              <q-btn
                type="submit"
                style="width: 100px"
                color="positive"
                :label="$t('page.user_editor.form.save_btn_label')"
                no-caps
                :disable="v.editUser.$invalid"
                :loading="form.loading"
              />
              <q-btn
                style="width: 100px"
                color="negative"
                :label="$t('page.user_editor.form.abort_btn_label')"
                no-caps
                :disable="form.loading"
                @click="onClickAbort"
              />
            </q-card-actions>
          </div>
        </q-form>
      </q-card>
    </div>
  </q-page>
</template>

<script>
import CConsumptionLimits from '@/components/CConsumptionLimits.vue'
import UserService from '../services/user.service.js'
import { mapActions, mapGetters } from 'vuex'
import useVuelidate from '@vuelidate/core'
import { mdiEye, mdiEyeOff } from '@mdi/js'
import { maxLength, minLength, required } from '@vuelidate/validators'
import { Role } from '@/models/Role.js'
import CIngredientRestrictionLevelSelect from '@/components/CIngredientRestrictionLevelSelect.vue'

export default {
  name: 'UserEditor',
  components: { CIngredientRestrictionLevelSelect, CConsumptionLimits },
  data () {
    return {
      user: {
        username: '',
        password: '',
        adminLevel: '',
        accountNonLocked: true,
        restrictionLevelId: null
      },
      editUser: {
        id: -1,
        username: '',
        password: '',
        adminLevel: '',
        accountNonLocked: true,
        restrictionLevelId: null,
        consumptionLimits: [],
        defaultUserLocal: false,
        defaultUserRemote: false
      },
      // setting of the automatic login, saved together with the default user
      idleTimeoutSeconds: this.$store.getters['auth/getDefaultUser']?.idleTimeoutSeconds ?? 300,
      form: {
        disable: false,
        profileEdit: false,
        showPassword: false,
        loading: false,
        error: ''
      }
    }
  },
  async beforeRouteEnter (to, from) {
    if (to.name === 'usercreator') {
      return true
    }
    let user
    let disableForm = false
    try {
      if (to.name === 'myprofile') {
        disableForm = true
        user = await UserService.getMe()
      } else {
        user = await UserService.getUser(to.params.userId)
      }
    } catch (e) {
      if (e.response.status === 404) {
        return { name: '404Page' }
      }
    }
    return vm => {
      vm.user = user
      vm.user.password = ''
      vm.editUser = { ...user, consumptionLimits: user.consumptionLimits ?? [] }
      vm.editUser.password = ''
      vm.form.disable = disableForm
    }
  },
  setup () {
    return {
      v: useVuelidate(),
      Role,
      mdiEye,
      mdiEyeOff
    }
  },
  computed: {
    ...mapGetters({
      getUser: 'auth/getUser',
      isSuperAdmin: 'auth/isSuperAdmin',
      color: 'appearance/getNormalColors'
    }),
    availableRoles () {
      return Object.entries(Role)
        .filter(([, level]) => level < Role.SUPER_ADMIN || this.isSuperAdmin)
        .map(([name, level]) => ({ value: level, label: this.$t('page.user_editor.form.roles.' + name.toLowerCase()) }))
    },
    isDefaultUser () {
      return this.editUser.defaultUserLocal || this.editUser.defaultUserRemote
    },
    isNewUser () {
      return this.$route.name === 'usercreator'
    },
    isSelfUser () {
      return this.user.id === this.getUser.id
    },
    idleTimeoutOptions () {
      const options = [{ value: 0, label: this.$t('page.user_editor.form.default_user.idle_timeout_off') }]
      for (const minutes of [2, 5, 10, 15, 30]) {
        options.push({ value: minutes * 60, label: this.$t('page.user_editor.form.default_user.idle_timeout_minutes', { minutes }) })
      }
      return options
    },
    isProfile () {
      return this.$route.name === 'myprofile'
    },
    headline () {
      if (this.isNewUser) {
        return this.$t('page.user_editor.headline_create')
      }
      if (this.isProfile) {
        return this.$t('page.user_editor.headline_profile')
      }
      return this.$t('page.user_editor.headline_edit')
    }
  },
  methods: {
    ...mapActions({
      updateStoreUser: 'auth/fetchCurrentUser'
    }),
    onClickAbort () {
      if (this.isProfile) {
        this.form.profileEdit = false
        this.form.disable = true
        this.editUser = Object.assign({}, this.user)
      } else {
        this.$router.push({ name: 'usermanagement' })
      }
    },
    onClickSave () {
      if (this.v.editUser.$invalid) {
        return
      }
      this.form.loading = true
      const updateUser = Object.assign({}, this.editUser)
      if (!this.isProfile) {
        updateUser.consumptionLimits = this.editUser.consumptionLimits.map(({ ingredientId, amountMl, period }) => ({ ingredientId, amountMl, period }))
      }
      if (!this.isProfile) {
        updateUser.defaultUserIdleTimeoutSeconds = this.isDefaultUser ? this.idleTimeoutSeconds : null
      }
      const updatePassword = !!this.editUser.password || this.editUser.password !== ''
      if (!updatePassword) {
        updateUser.password = this.getRandomString(22)
      }

      let promise
      if (this.isNewUser) {
        promise = UserService.createUser(updateUser)
      } else {
        const updateRequest = {
          updatePassword,
          userDto: updateUser
        }
        if (this.$route.name === 'myprofile') {
          promise = UserService.updateMe(updateRequest)
        } else {
          promise = UserService.updateUser(updateRequest, this.editUser.id)
        }
      }
      if (this.isProfile) {
        promise = promise.then(() => {
          this.form.profileEdit = false
          this.form.error = ''
          this.updateStoreUser()
          this.$q.notify({
            type: 'positive',
            message: this.$t('page.user_editor.notifications.profile_updated')
          })
        })
      } else {
        promise = promise.then(() => {
          let msg
          if (this.isNewUser) {
            msg = this.$t('page.user_editor.notifications.user_created')
          } else {
            msg = this.$t('page.user_editor.notifications.user_updated')
          }
          this.$q.notify({
            type: 'positive',
            message: msg
          })
          return this.$store.dispatch('auth/fetchDefaultUser')
        })
        .then(async defaultUser => {
          // A session without password is the default user: if that changed, the session ends with it
          const user = this.$store.getters['auth/getUser']
          if (this.$store.getters['auth/isDefaultUserSession'] && defaultUser.username !== user.username) {
            const continues = await this.$store.dispatch('auth/logoutToDefaultUser')
            this.$router.replace({ name: continues ? 'dashboard' : 'login' })
            return
          }
          this.$router.push({ name: 'usermanagement' })
        })
      }

      promise.catch(error => {
        this.form.error = error.response?.data?.message ?? error.message
      })
        .finally(() => {
          this.form.loading = false
          if (this.isProfile) {
            this.form.disable = true
          }
        })
    },
    getRandomString (length) {
      const randomChars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789'
      let result = ''
      for (let i = 0; i < length; i++) {
        result += randomChars.charAt(Math.floor(Math.random() * randomChars.length))
      }
      return result
    }
  },
  validations () {
    const validations = {
      editUser: {
        username: {
          required,
          minLength: minLength(3),
          maxLength: maxLength(20)
        },
        password: {
          minLength: minLength(6),
          maxLength: maxLength(40)
        },
        adminLevel: {
          required
        },
        accountNonLocked: {}
      }
    }
    if (this.passwordRequired) {
      validations.editUser.password.required = required
    }
    return validations
  }
}
</script>

<style scoped>

</style>
