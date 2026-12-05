<template>
  <q-page class="page-content" padding>
    <TopButtonArranger :title="$t('page.user_mgmt.headline')">
      <q-btn
        color="positive"
        :label="$t('page.user_mgmt.create_user_btn_label')"
        no-caps
        :disable="isLoading"
        :to="{name: 'usercreator'}"
      />
      <q-btn
        color="info"
        :label="$t('page.user_mgmt.refresh_users_btn_label')"
        :disable="isLoading"
        :loading="isLoading"
        @click="onRefreshButton"
        no-caps
      />
      <!-- left of the buttons; below them where TopButtonArranger centres the buttons (< 500 px) -->
      <q-toggle
        :label="$t('page.user_mgmt.login_with_password_only_label')"
        :model-value="isLoginWithPasswordOnly"
        @update:model-value="toggleLoginWithPasswordOnly"
        :disable="isUpdatingPasswordOnlyLogin"
        label-left
        :class="$q.screen.width < 500 ? 'full-width justify-center' : 'order-first'"
      />
    </TopButtonArranger>
    <div
      class="q-py-md"
    >
      <q-table
        :dark="color.cardBodyDark"
        :rows="data"
        :columns="colums"
        hide-bottom
        ref="userTable"
        :loading="isLoading"
        :pagination="{rowsPerPage: 0, sortBy: 'id'}"
      >
        <template v-slot:body-cell-nonLocked="props">
          <q-td :props="props"
                key="nonLocked"
          >
            <q-icon
              v-if="props.row.accountNonLocked"
              size="sm"
              :name="mdiCheckCircle"
            />
            <q-icon
              v-else
              size="sm"
              :name="mdiCheckboxBlankCircleOutline"
            />
          </q-td>
        </template>
        <template
          v-for="column in ['defaultUserLocal', 'defaultUserRemote']"
          :key="column"
          v-slot:[`body-cell-${column}`]="props"
        >
          <q-td :props="props"
                :data-test="props.row[column] ? 'default-user-marked' : 'default-user-unmarked'"
          >
            <q-icon
              v-if="props.row[column]"
              size="sm"
              :name="mdiCheckCircle"
            />
            <q-icon
              v-else
              size="sm"
              :name="mdiCheckboxBlankCircleOutline"
            />
          </q-td>
        </template>
        <template v-slot:body-cell-role="props">
          <q-td
            key="role"
            :props="props"
          >
            {{ roleLabel(props.row.adminLevel) }}
          </q-td>
        </template>
        <template v-slot:body-cell-actions="props">
          <q-td
            class="q-pa-md q-gutter-x-sm"
            key="actions"
            :props="props"
          >
            <q-btn
              v-if="props.row.adminLevel <= getUser.adminLevel"
              :icon="mdiPencilOutline"
              text-color="white"
              :style="{backgroundColor: '#31ccec'}"
              @click="$router.push({name: 'usereditor', params: {
                userId: props.row.id
              }})"
              dense
              rounded
            >
              <q-tooltip>
                {{ $t('page.user_mgmt.edit_user_btn_tooltip') }}
              </q-tooltip>
            </q-btn>
            <q-btn
              :icon="mdiDelete"
              v-if="getUser.id !== props.row.id && props.row.adminLevel <= getUser.adminLevel"
              @click="() => $refs.deleteDialog.openForItems([props.row])"
              color="red"
              dense
              rounded
            >
              <q-tooltip>
                {{ $t('page.user_mgmt.delete_user_btn_tooltip') }}
              </q-tooltip>
            </q-btn>
          </q-td>
        </template>
        <template
          v-slot:bottom-row
        >
          <td
            style="color: #b5b5b5"
          >
            {{ $t('page.user_mgmt.user_table.nr_users', {nr: data.length}) }}
          </td>
          <td colspan="6"/>
        </template>
        <template
          v-slot:loading
        >
          <q-inner-loading
            :dark="color.cardBodyDark"
            showing
            color="info"
          />
        </template>
      </q-table>
    </div>
    <c-delete-warning
      ref="deleteDialog"
      :delete-method="deleteUser"
      :list-point-method="deleteListLabel"
      :headline="$t('page.user_mgmt.delete_dialog.headline')"
      @deleteFailure="fetchAll"
      @deleteSuccess="onDeleteSuccess"
    />
  </q-page>
</template>

<script>
import { mdiCheckboxBlankCircleOutline, mdiCheckCircle, mdiDelete, mdiPencilOutline } from '@mdi/js'
import { mapActions, mapGetters } from 'vuex'
import UserService from '../services/user.service.js'
import IngredientAccessService from '@/services/ingredient-access.service.js'
import TopButtonArranger from '@/components/TopButtonArranger.vue'
import CDeleteWarning from '@/components/CDeleteWarning.vue'
import AuthService from '@/services/auth.service.js'
import { Role } from '@/models/Role.js'

export default {
  name: 'UserManagement',
  components: { CDeleteWarning, TopButtonArranger },
  data () {
    return {
      isUpdatingPasswordOnlyLogin: false,
      isLoading: false,
      data: [],
      accessTiers: [],
      colums: [
        { name: 'username', label: this.$t('page.user_mgmt.user_table.columns.username'), field: 'username', align: 'center' },
        { name: 'nonLocked', label: this.$t('page.user_mgmt.user_table.columns.active'), field: 'nonLocked', align: 'center' },
        { name: 'role', label: this.$t('page.user_mgmt.user_table.columns.role'), field: 'role', align: 'center' },
        { name: 'ingredientAccess', label: this.$t('ingredient_access.label'), field: row => this.accessLabel(row.ingredientAccessId), align: 'center' },
        { name: 'defaultUserLocal', label: this.$t('page.user_mgmt.user_table.columns.default_user_local'), field: 'defaultUserLocal', align: 'center' },
        { name: 'defaultUserRemote', label: this.$t('page.user_mgmt.user_table.columns.default_user_remote'), field: 'defaultUserRemote', align: 'center' },
        { name: 'actions', label: this.$t('page.user_mgmt.user_table.columns.actions'), field: '', align: 'center' }
      ]
    }
  },
  created () {
    this.mdiCheckCircle = mdiCheckCircle
    this.mdiCheckboxBlankCircleOutline = mdiCheckboxBlankCircleOutline
    this.mdiDelete = mdiDelete
    this.mdiPencilOutline = mdiPencilOutline
    this.fetchAll()
  },
  computed: {
    ...mapGetters({
      getUser: 'auth/getUser',
      color: 'appearance/getNormalColors',
      isLoginWithPasswordOnly: 'appearance/getPasswordOnlyLogin'
    })
  },
  methods: {
    accessLabel (id) {
      if (id == null || Number(id) === 0) return this.$t('ingredient_access.unrestricted')
      return this.accessTiers.find(tier => tier.id === id)?.name ?? this.$t('common.unknown')
    },
    async fetchAccessTiers () {
      try {
        return await IngredientAccessService.list()
      } catch {
        this.$q.notify({ type: 'negative', message: this.$t('ingredient_access.load_error') })
        return []
      }
    },
    roleLabel (level) {
      return this.$t('page.user_editor.form.roles.' + Object.keys(Role).find(x => Role[x] === level).toLowerCase())
    },
    // list entry in the delete dialog: deleting the default user turns auto-login off
    deleteListLabel (user) {
      if (!user.defaultUserLocal && !user.defaultUserRemote) {
        return user.username
      }
      const note = this.$t('page.user_mgmt.default_user_off_note')
      return user.username + ' (' + note + ')'
    },
    ...mapActions({
      updateAppearance: 'appearance/fetchAppearanceSettings'
    }),
    toggleLoginWithPasswordOnly () {
      this.isUpdatingPasswordOnlyLogin = true
      AuthService.setPasswordOnly(!this.isLoginWithPasswordOnly)
        .then(() => {
          this.updateAppearance()
        })
        .finally(() => {
          this.isUpdatingPasswordOnlyLogin = false
        })
    },
    async fetchAll () {
      this.isLoading = true
      try {
        const [users, tiers] = await Promise.all([UserService.getAllUsers(), this.fetchAccessTiers()])
        this.data = users
        this.accessTiers = tiers
      } catch (error) {
        this.$q.notify({ type: 'negative', message: error.response?.data?.message || error.message })
      } finally {
        this.isLoading = false
      }
    },
    deleteUser (id) {
      return UserService.deleteUser(id)
    },
    onDeleteSuccess () {
      this.fetchAll()
    },
    onRefreshButton () {
      this.isLoading = true
      const vm = this
      setTimeout(() => {
        vm.fetchAll()
      }, 500)
    }
  }
}
</script>

<style scoped>
</style>
