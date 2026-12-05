<template>
  <TopButtonArranger :title="$t('ingredient_access.label')" tag="h6">
    <q-btn
      :disable="busy || !loaded"
      color="positive"
      :label="$t('ingredient_access.create')"
      no-caps
      @click="edit(null)"
    />
    <q-btn
      :disable="busy"
      :loading="busy"
      color="info"
      :label="$t('component.ingredient_mgmt.refresh_btn_label')"
      no-caps
      @click="refresh"
    />
  </TopButtonArranger>
  <div class="q-py-md">
    <div class="text-caption q-mb-sm">{{ $t('ingredient_access.hierarchy_hint') }}</div>
    <q-banner v-if="error && !showEdit && !showDelete" rounded dense class="text-white bg-red-5 q-mb-sm">{{ error }}</q-banner>
    <q-table
      data-test="ingredient-access-table"
      :dark="color.cardBodyDark"
      :columns="columns"
      :rows="rows"
      :loading="busy"
      :pagination="{rowsPerPage: 0}"
      row-key="id"
      hide-bottom
    >
      <template v-slot:body-cell-actions="props">
        <q-td :props="props" class="q-pa-md q-gutter-x-sm">
          <template v-if="props.row.id !== 0">
            <q-btn
              flat round dense icon="keyboard_arrow_up"
              :disable="busy || !loaded || props.row.id === tiers[0]?.id"
              :aria-label="$t('ingredient_access.move_up')"
              @click="move(props.row.id, -1)"
            >
              <q-tooltip>{{ $t('ingredient_access.move_up') }}</q-tooltip>
            </q-btn>
            <q-btn
              flat round dense icon="keyboard_arrow_down"
              :disable="busy || !loaded || props.row.id === tiers[tiers.length - 1]?.id"
              :aria-label="$t('ingredient_access.move_down')"
              @click="move(props.row.id, 1)"
            >
              <q-tooltip>{{ $t('ingredient_access.move_down') }}</q-tooltip>
            </q-btn>
            <q-btn
              :icon="mdiPencilOutline"
              :style="{backgroundColor: '#31ccec'}"
              dense rounded text-color="white"
              :disable="busy || !loaded"
              :aria-label="$t('ingredient_access.rename')"
              @click="edit(props.row)"
            >
              <q-tooltip>{{ $t('ingredient_access.rename') }}</q-tooltip>
            </q-btn>
            <q-btn
              :icon="mdiDelete"
              color="red" dense rounded
              :disable="busy || !loaded"
              :aria-label="$t('common.delete')"
              @click="confirmDelete(props.row)"
            >
              <q-tooltip>{{ $t('common.delete') }}</q-tooltip>
            </q-btn>
          </template>
          <q-icon v-else :name="mdiLock" size="sm">
            <q-tooltip>{{ $t('ingredient_access.default_hint') }}</q-tooltip>
          </q-icon>
        </q-td>
      </template>
      <template v-slot:loading>
        <q-inner-loading :dark="color.cardBodyDark" color="info" showing/>
      </template>
    </q-table>
    <div class="text-caption q-mt-sm">{{ $t('ingredient_access.default_hint') }}</div>
  </div>
  <c-edit-dialog
    v-model:show="showEdit"
    :title="$t(editId ? 'ingredient_access.rename' : 'ingredient_access.create')"
    :saving="busy"
    :error-message="error"
    :valid="name.trim().length > 0 && name.trim().length <= 40"
    @click-save="saveName"
  >
    <q-input v-model="name" outlined :dark="color.cardBodyDark" :disable="busy" :label="$t('ingredient_access.name')" maxlength="40"/>
  </c-edit-dialog>
  <c-edit-dialog
    v-if="deleting"
    v-model:show="showDelete"
    :title="$t('ingredient_access.delete_title', { name: deleting.name })"
    :saving="busy"
    :error-message="error"
    :valid="(!deleting.users || users !== null) && (!deleting.ingredients || ingredients !== null)"
    :save-btn-label="$t('common.delete')"
    @click-save="remove"
  >
    <div class="q-gutter-y-md">
      <div>{{ $t('ingredient_access.assignments', { users: deleting.users, ingredients: deleting.ingredients }) }}</div>
      <q-select v-if="deleting.users" v-model="users" :options="replacementOptions" outlined map-options emit-value :dark="color.cardBodyDark" :disable="busy" :label="$t('ingredient_access.reassign_users')"/>
      <q-select v-if="deleting.ingredients" v-model="ingredients" :options="replacementOptions" outlined map-options emit-value :dark="color.cardBodyDark" :disable="busy" :label="$t('ingredient_access.reassign_ingredients')"/>
      <q-banner v-if="users === 0 || ingredients === 0" rounded dense class="bg-warning text-black">{{ $t('ingredient_access.reassign_warning') }}</q-banner>
    </div>
  </c-edit-dialog>
</template>

<script>
import { mdiDelete, mdiLock, mdiPencilOutline } from '@mdi/js'
import { mapGetters } from 'vuex'
import CEditDialog from '@/components/CEditDialog.vue'
import TopButtonArranger from '@/components/TopButtonArranger.vue'
import IngredientAccessService from '@/services/ingredient-access.service.js'

export default {
  name: 'CIngredientAccessManagement',
  components: { CEditDialog, TopButtonArranger },
  emits: ['changed'],
  setup () { return { mdiDelete, mdiLock, mdiPencilOutline } },
  data () {
    return { tiers: [], busy: false, loaded: false, error: '', showEdit: false, editId: null, name: '', showDelete: false, deleting: null, users: null, ingredients: null }
  },
  computed: {
    ...mapGetters({ color: 'appearance/getNormalColors' }),
    columns () {
      return [
        { name: 'name', label: this.$t('ingredient_access.name'), field: 'name', align: 'center' },
        { name: 'users', label: this.$t('layout.full_layout.sidebar.administration.user_mgmt'), field: 'users', align: 'center' },
        { name: 'ingredients', label: this.$t('layout.full_layout.sidebar.administration.ingredient_mgmt'), field: 'ingredients', align: 'center' },
        { name: 'actions', label: this.$t('component.ingredient_mgmt.ingredient_table.columns.actions'), field: '', align: 'center' }
      ]
    },
    rows () {
      return [...this.tiers, { id: 0, name: this.$t('ingredient_access.unrestricted'), users: '—', ingredients: '—' }]
    },
    replacementOptions () {
      return [{ value: 0, label: this.$t('ingredient_access.unrestricted') }, ...this.tiers
        .filter(tier => tier.id !== this.deleting?.id).map(tier => ({ value: tier.id, label: tier.name }))]
    }
  },
  mounted () { this.refresh() },
  methods: {
    refresh () {
      return this.run()
    },
    async run (action) {
      this.busy = true
      this.error = ''
      let changed = false
      try {
        if (action) {
          await action()
          changed = true
          this.$emit('changed')
        }
        this.tiers = await IngredientAccessService.list()
        this.loaded = true
        return true
      } catch (error) {
        this.error = error.response?.data?.message || this.$t('ingredient_access.load_error')
        if (changed || !action) this.loaded = false
        return changed
      } finally {
        this.busy = false
      }
    },
    edit (tier) {
      this.error = ''
      this.editId = tier?.id ?? null
      this.name = tier?.name ?? ''
      this.showEdit = true
    },
    async saveName () {
      if (await this.run(() => this.editId ? IngredientAccessService.rename(this.editId, this.name) : IngredientAccessService.create(this.name))) this.showEdit = false
    },
    move (id, direction) {
      const ids = this.tiers.map(tier => tier.id)
      const index = ids.indexOf(id)
      const target = index + direction
      if (index < 0 || target < 0 || target >= ids.length) return
      const previous = ids[index]
      ids[index] = ids[target]
      ids[target] = previous
      this.run(() => IngredientAccessService.reorder(ids))
    },
    confirmDelete (tier) {
      this.error = ''
      this.deleting = tier
      this.users = null
      this.ingredients = null
      this.showDelete = true
    },
    async remove () {
      if (await this.run(() => IngredientAccessService.remove(this.deleting.id, this.users, this.ingredients))) this.showDelete = false
    }
  }
}
</script>
