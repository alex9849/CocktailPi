<template>
  <q-page class="page-content" padding>
    <h5>{{ $t('page.ingredient_mgmt.headline') }}
      <q-btn
        :icon="mdiInformation"
        dense
        flat
        round
        color="background-info-icon"
        @click="showHelp = true"
      >
      </q-btn>
    </h5>
    <c-ingredient-group-management :title="$t('page.ingredient_mgmt.ingredient_groups.headline')"/>
    <c-ingredient-management
      ref="ingredients"
      :title="$t('page.ingredient_mgmt.ingredients.headline')"
      @changed="$refs.access.refresh()"
    />
    <c-ingredient-access-management ref="access" @changed="$refs.ingredients.fetchAll()"/>
    <q-dialog
      v-model:model-value="showHelp"
    >
      <q-card>
        <q-card-section>
          <h6>{{ $t('page.ingredient_mgmt.help_dialog.ingredients.headline') }}</h6>
          <p style="white-space: pre-line">
            {{ $t('page.ingredient_mgmt.help_dialog.ingredients.text') }}
          </p>
          <h6>{{ $t('page.ingredient_mgmt.help_dialog.groups.headline') }}</h6>
          <p style="white-space: pre-line">
            {{ $t('page.ingredient_mgmt.help_dialog.groups.text') }}
          </p>
        </q-card-section>
        <q-card-section class="row justify-center">
          <q-btn
            class="col-auto"
            color="grey"
            @click="showHelp = false"
          >
            {{ $t('page.ingredient_mgmt.help_dialog.close_btn_label') }}
          </q-btn>
        </q-card-section>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script>
import CIngredientManagement from '@/components/CIngredientManagement.vue'
import CIngredientAccessManagement from '@/components/CIngredientAccessManagement.vue'
import CIngredientGroupManagement from '@/components/CIngredientGroupManagement.vue'
import { mdiInformation } from '@mdi/js'

export default {
  name: 'IngredientManagement',
  components: { CIngredientGroupManagement, CIngredientManagement, CIngredientAccessManagement },
  data: () => {
    return {
      showHelp: false
    }
  },
  created () {
    this.mdiInformation = mdiInformation
  }
}
</script>

<style scoped>
</style>
