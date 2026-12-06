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
      <template v-slot:body-cell-actions="props">
        <!-- the entry without a level can't be changed -->
        <q-td
          key="actions"
          :props="props"
          class="q-pa-md"
        >
          <div class="q-gutter-x-sm">
            <q-btn
              :icon="mdiChevronUp"
              :disable="props.row.position <= 1"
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
              :disable="props.row.id === null || props.rowIndex === restrictionLevels.length - 1"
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
              :disable="props.row.id === null"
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
              :disable="props.row.id === null"
              dense
              rounded
              @click="showDeleteDialog(props.row, props.rowIndex)"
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
    >
      <c-ingredient-restriction-level-select
        v-model:model-value="deleteOptions.moveToId"
        class="q-pt-md"
        :dark="color.cardBodyDark"
        :disable="deleteOptions.deleting"
        :exclude="deleteOptions.level?.id"
        :label="$t('component.ingredient_restriction_level_mgmt.move_to_label')"
        :none-label="$t('component.ingredient_restriction_level_mgmt.unrestricted')"
      />
    </c-question>
  </div>
</template>

<script>
import { mdiChevronDown, mdiChevronUp, mdiDelete, mdiPencilOutline } from '@mdi/js'
import TopButtonArranger from '@/components/TopButtonArranger.vue'
import CEditDialog from '@/components/CEditDialog.vue'
import CQuestion from '@/components/CQuestion.vue'
import CIngredientRestrictionLevelSelect from '@/components/CIngredientRestrictionLevelSelect.vue'
import { mapActions, mapGetters } from 'vuex'

export default {
  name: 'CIngredientRestrictionLevelManagement',
  components: { TopButtonArranger, CEditDialog, CQuestion, CIngredientRestrictionLevelSelect },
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
          field: level => level.name ?? this.$t('component.ingredient_restriction_level_mgmt.unrestricted'),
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
          align: 'right'
        }
      ],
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
        level: null,
        moveToId: null
      }
    }
  },
  methods: {
    ...mapActions({
      fetchRestrictionLevels: 'ingredientRestrictionLevel/fetchRestrictionLevels',
      createRestrictionLevel: 'ingredientRestrictionLevel/createRestrictionLevel',
      updateRestrictionLevel: 'ingredientRestrictionLevel/updateRestrictionLevel',
      deleteRestrictionLevel: 'ingredientRestrictionLevel/deleteRestrictionLevel'
    }),
    fetchAll () {
      this.loading = true
      this.fetchRestrictionLevels()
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
      this.updateRestrictionLevel({ ...level, position: level.position + direction })
        .finally(() => {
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
        ? this.createRestrictionLevel(this.editOptions.level.name)
        : this.updateRestrictionLevel(this.editOptions.level)
      request
        .then(() => {
          this.$q.notify({
            type: 'positive',
            message: isNew
              ? this.$t('component.ingredient_restriction_level_mgmt.notifications.level_created')
              : this.$t('component.ingredient_restriction_level_mgmt.notifications.level_updated')
          })
          this.editOptions.show = false
        }, error => {
          this.editOptions.errorMessage = error.response.data.message
        })
        .finally(() => {
          this.editOptions.saving = false
        })
    },
    showDeleteDialog (level, index) {
      this.deleteOptions.level = level
      // the users and ingredients move to the less restricted level above by default
      this.deleteOptions.moveToId = this.restrictionLevels[index - 1].id
      this.deleteOptions.show = true
    },
    onClickDelete () {
      this.deleteOptions.deleting = true
      this.deleteRestrictionLevel({ id: this.deleteOptions.level.id, moveToId: this.deleteOptions.moveToId })
        .then(() => {
          this.$q.notify({
            type: 'positive',
            message: this.$t('component.ingredient_restriction_level_mgmt.notifications.level_deleted')
          })
          this.deleteOptions.show = false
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
      color: 'appearance/getNormalColors',
      restrictionLevels: 'ingredientRestrictionLevel/getRestrictionLevels'
    })
  },
  setup () {
    return {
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
