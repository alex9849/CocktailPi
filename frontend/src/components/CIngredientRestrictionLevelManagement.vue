<template>
  <TopButtonArranger :title="title" tag="h6">
    <q-btn
      :disable="loading"
      color="positive"
      :label="$t('component.ingredient_restriction_level_mgmt.create_btn_label')"
      no-caps
      @click="showEditDialog(null)"
    />
    <q-btn
      :disable="loading"
      :loading="loading"
      color="info"
      :label="$t('component.ingredient_restriction_level_mgmt.refresh_btn_label')"
      no-caps
      @click="onRefresh"
    />
  </TopButtonArranger>
  <div class="q-py-md">
    <q-table
      :dark="color.cardBodyDark"
      :columns="columns"
      :loading="loading"
      :pagination="{rowsPerPage: 0}"
      :rows="restrictionLevels"
      hide-bottom
      hide-no-data
    >
      <template v-slot:body-cell-position="props">
        <q-td :props="props">
          <q-badge v-if="props.value !== FULL_ACCESS_POSITION" color="info" :label="props.value"/>
        </q-td>
      </template>
      <template v-slot:body-cell-actions="props">
        <!-- Public and Full access can't be changed -->
        <q-td
          key="actions"
          :props="props"
          class="q-pa-md"
        >
          <div class="q-gutter-x-sm">
            <q-btn
              :icon="mdiChevronUp"
              :disable="props.row.fixed || props.row.position === 1"
              dense
              flat
              round
              @click="move(props.row, -1)"
            >
              <q-tooltip>
                {{ $t('component.ingredient_restriction_level_mgmt.level_table.move_up_btn_tooltip') }}
              </q-tooltip>
            </q-btn>
            <q-btn
              :icon="mdiChevronDown"
              :disable="props.row.fixed || restrictionLevels[props.rowIndex + 1].fixed"
              dense
              flat
              round
              @click="move(props.row, 1)"
            >
              <q-tooltip>
                {{ $t('component.ingredient_restriction_level_mgmt.level_table.move_down_btn_tooltip') }}
              </q-tooltip>
            </q-btn>
            <q-btn
              :icon="mdiPencilOutline"
              :style="{backgroundColor: '#31ccec'}"
              :disable="props.row.fixed"
              dense
              rounded
              text-color="white"
              @click="showEditDialog(props.row)"
            >
              <q-tooltip>
                {{ $t('component.ingredient_restriction_level_mgmt.level_table.edit_btn_tooltip') }}
              </q-tooltip>
            </q-btn>
            <q-btn
              :icon="mdiDelete"
              color="red"
              :disable="props.row.fixed"
              dense
              rounded
              @click="showDeleteDialog(props.row)"
            >
              <q-tooltip>
                {{ $t('component.ingredient_restriction_level_mgmt.level_table.delete_btn_tooltip') }}
              </q-tooltip>
            </q-btn>
          </div>
        </q-td>
      </template>
      <template v-slot:bottom-row>
        <td colspan="100%" style="color: #b5b5b5">
          {{ $t('component.ingredient_restriction_level_mgmt.level_table.higher_is_more_restricted') }}
        </td>
      </template>
      <template v-slot:loading>
        <q-inner-loading
          :dark="color.cardBodyDark"
          color="info"
          showing
        />
      </template>
    </q-table>
    <c-edit-dialog
      v-model:show="editOptions.show"
      :error-message="editOptions.errorMessage"
      :saving="editOptions.saving"
      :title="editOptions.level.id === -1
        ? $t('component.ingredient_restriction_level_mgmt.create_headline')
        : $t('component.ingredient_restriction_level_mgmt.edit_headline')"
      :valid="!!editOptions.level.name.trim() && editOptions.level.name.length <= 40"
      @clickAbort="editOptions.show = false"
      @clickSave="onClickSave"
    >
      <q-input
        v-model:model-value="editOptions.level.name"
        :dark="color.cardBodyDark"
        :disable="editOptions.saving"
        :label="$t('component.ingredient_restriction_level_mgmt.level_table.columns.name')"
        :rules="[val => !!val.trim() || $t('errors.field_required'), val => val.length <= 40 || $t('errors.max_letters', {nr: 40})]"
        hide-bottom-space
        outlined
      />
    </c-edit-dialog>
    <c-question
      v-model:show="deleteOptions.show"
      :question="$t('component.ingredient_restriction_level_mgmt.delete_headline', {name: deleteOptions.level?.name})"
      ok-color="red"
      :ok-button-text="$t('common.delete')"
      :abort-button-text="$t('common.abort')"
      :loading="deleteOptions.deleting"
      @clickOk="onClickDelete"
      @clickAbort="deleteOptions.show = false"
    />
  </div>
</template>

<script>
import { mdiChevronDown, mdiChevronUp, mdiDelete, mdiPencilOutline } from '@mdi/js'
import TopButtonArranger from '@/components/TopButtonArranger.vue'
import CEditDialog from '@/components/CEditDialog.vue'
import CQuestion from '@/components/CQuestion.vue'
import IngredientRestrictionLevelService, { FULL_ACCESS_POSITION } from '@/services/ingredient-restriction-level.service.js'
import { mapGetters } from 'vuex'

export default {
  name: 'CIngredientRestrictionLevelManagement',
  components: { TopButtonArranger, CEditDialog, CQuestion },
  props: {
    title: {
      type: String,
      default: ''
    }
  },
  data () {
    return {
      columns: [
        {
          name: 'position',
          label: this.$t('component.ingredient_restriction_level_mgmt.level_table.columns.level'),
          field: 'position',
          align: 'center'
        },
        {
          name: 'name',
          label: this.$t('component.ingredient_restriction_level_mgmt.level_table.columns.name'),
          field: 'name',
          align: 'center'
        },
        {
          name: 'nrUsers',
          label: this.$t('component.ingredient_restriction_level_mgmt.level_table.columns.users'),
          field: 'nrUsers',
          align: 'center'
        },
        {
          name: 'nrIngredients',
          label: this.$t('component.ingredient_restriction_level_mgmt.level_table.columns.ingredients'),
          field: 'nrIngredients',
          align: 'center'
        },
        {
          name: 'actions',
          label: this.$t('component.ingredient_restriction_level_mgmt.level_table.columns.actions'),
          field: '',
          align: 'center',
          // as narrow as its buttons, so it sits at the right edge like the actions of the other tables
          headerStyle: 'width: 1px',
          style: 'width: 1px; white-space: nowrap'
        }
      ],
      // starts with the entry for no level (id null)
      restrictionLevels: [],
      loading: false,
      editOptions: {
        show: false,
        saving: false,
        errorMessage: '',
        level: { id: -1, name: '' }
      },
      deleteOptions: {
        show: false,
        deleting: false,
        level: null
      }
    }
  },
  methods: {
    fetchAll () {
      this.loading = true
      IngredientRestrictionLevelService.getAllRestrictionLevels()
        .then(restrictionLevels => {
          this.restrictionLevels = restrictionLevels
        })
        .finally(() => {
          this.loading = false
        })
    },
    onRefresh () {
      this.loading = true
      setTimeout(this.fetchAll, 500)
    },
    move (level, direction) {
      this.loading = true
      IngredientRestrictionLevelService.updateRestrictionLevel({ ...level, position: level.position + direction })
        .then(this.fetchAll, () => {
          this.loading = false
        })
    },
    showEditDialog (level) {
      this.editOptions.level = level ? { ...level } : { id: -1, name: '' }
      this.editOptions.errorMessage = ''
      this.editOptions.show = true
    },
    onClickSave () {
      this.editOptions.saving = true
      const isNew = this.editOptions.level.id === -1
      const request = isNew
        ? IngredientRestrictionLevelService.createRestrictionLevel(this.editOptions.level.name)
        : IngredientRestrictionLevelService.updateRestrictionLevel(this.editOptions.level)
      request
        .then(() => {
          this.$q.notify({
            type: 'positive',
            message: isNew
              ? this.$t('component.ingredient_restriction_level_mgmt.notifications.level_created')
              : this.$t('component.ingredient_restriction_level_mgmt.notifications.level_updated')
          })
          this.editOptions.show = false
          this.fetchAll()
        }, error => {
          this.editOptions.errorMessage = error.response.data.message
        })
        .finally(() => {
          this.editOptions.saving = false
        })
    },
    showDeleteDialog (level) {
      this.deleteOptions.level = level
      this.deleteOptions.show = true
    },
    onClickDelete () {
      this.deleteOptions.deleting = true
      IngredientRestrictionLevelService.deleteRestrictionLevel(this.deleteOptions.level.id)
        .then(() => {
          this.$q.notify({
            type: 'positive',
            message: this.$t('component.ingredient_restriction_level_mgmt.notifications.level_deleted')
          })
          this.deleteOptions.show = false
          this.fetchAll()
          this.$emit('deleted')
        })
        .finally(() => {
          this.deleteOptions.deleting = false
        })
    }
  },
  emits: ['deleted'],
  computed: {
    ...mapGetters({
      color: 'appearance/getNormalColors'
    })
  },
  setup () {
    return {
      FULL_ACCESS_POSITION,
      mdiChevronDown,
      mdiChevronUp,
      mdiDelete,
      mdiPencilOutline
    }
  },
  created () {
    this.fetchAll()
  }
}
</script>
