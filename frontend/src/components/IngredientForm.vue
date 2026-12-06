<template>
  <div
    class="q-gutter-y-sm"
  >
    <q-input
      :dark="color.cardBodyDark"
      :label="$t('component.ingredient_form.name')"
      outlined
      :disable="disable"
      :model-value="modelValue.name"
      hide-bottom-space
      :rules="[
                val => !v.modelValue.name.required.$invalid || $t('errors.field_required'),
                val => !v.modelValue.name.maxLength.$invalid || $t('errors.max_letters', {nr: 30}),
              ]"
      @update:model-value="e => setValue('name', e)"
    />
    <q-input
      :dark="color.cardBodyDark"
      :label="$t('component.ingredient_form.alc_content')"
      outlined
      :disable="disable"
      hide-bottom-space
      type="number"
      :model-value="modelValue.alcoholContent"
      :rules="[
                val => !v.modelValue.alcoholContent.required.$invalid || $t('errors.field_required'),
                val => !v.modelValue.alcoholContent.minValue.$invalid || $t('errors.positive'),
                val => !v.modelValue.alcoholContent.maxValue.$invalid || $t('errors.max_letters', {nr: 100})
              ]"
      @update:model-value="e => setValue('alcoholContent', e)"
    />
    <c-ingredient-restriction-level-select
      :dark="color.cardBodyDark"
      :label="$t('component.ingredient_form.restriction_level')"
      :none-label="$t('component.ingredient_form.no_restriction_level')"
      :disable="disable"
      hide-bottom-space
      :model-value="modelValue.restrictionLevelId"
      @update:model-value="e => setValue('restrictionLevelId', e)"
    />
    <div class="row"
         :style="{borderColor: 'grey'}"
         :class="{'rounded-borders q-card--bordered q-card--flat no-shadow q-pa-xs': modelValue.hasImage && !newImage && !removeImage}"
    >
      <div class="col">
        <q-toggle :label="$t('component.ingredient_form.remove_img')"
                  :dark="color.cardBodyDark"
                  color="red"
                  :disable="disable"
                  v-if="modelValue.hasImage && !newImage"
                  :model-value="removeImage"
                  @update:modelValue="onChangeRemoveImage($event)"
        />
        <q-file :label="$t('component.ingredient_form.image')"
                :dark="color.cardBodyDark"
                outlined
                bottom-slots
                :disable="disable"
                v-if="!removeImage"
                :model-value="newImage"
                @update:modelValue="onImageSelect($event)"
                max-file-size="20971520"
                accept="image/*"
                clearable
                hide-bottom-space
        >
          <template v-slot:prepend>
            <q-icon
              name="cloud_upload"
              @click.stop
            />
          </template>
        </q-file>
      </div>
    </div>
    <q-separator :dark="color.cardBodyDark" />
    <q-tabs
      class="text-teal"
      inline-label
      :model-value="modelValue.type"
      @update:model-value="e => setValue('type', e)"
    >
      <q-tab
        :icon="mdiCogs"
        name="automated"
        :label="$t('component.ingredient_form.tab_automated')"
      />
      <q-tab
        :icon="mdiHandPointingRight"
        name="manual"
        :label="$t('component.ingredient_form.tab_manual')"
      />
    </q-tabs>
    <q-tab-panels
      class="bg-transparent"
      :model-value="modelValue.type"
      @update:modelValue="$emit('update:modelValue', $event)"
      animated
    >
      <q-tab-panel
        name="automated"
        class="q-gutter-y-sm q-pa-none"
      >
        <c-ingredient-selector
          :dark="color.cardBodyDark"
          outlined
          :selected="parentGroup"
          hide-bottom-space
          clearable
          filter-automatic-ingredients
          filter-manual-ingredients
          :label="$t('component.ingredient_form.parent_group')"
          @update:selected="e => setParentGroup(e)"
        />
        <q-input
          :dark="color.cardBodyDark"
          :label="$t('component.ingredient_form.pump_time_multiplier')"
          outlined
          hide-bottom-space
          :disable="disable"
          :model-value="currentIngredientMultiplierString"
          :rules="[
                val => !v.modelValue.pumpTimeMultiplier.required.$invalid || $t('errors.field_required'),
                val => !v.modelValue.pumpTimeMultiplier.minValue.$invalid || $t('errors.positive'),
                val => !v.modelValue.pumpTimeMultiplier.maxValue.$invalid || $t('errors.max_metric', {nr: 10, metric: ''})
              ]"
          mask="#.##"
          @update:model-value="e => setValue('pumpTimeMultiplier', e)"
        />
        <q-input
          :dark="color.cardBodyDark"
          :label="$t('component.ingredient_form.bottle_size')"
          outlined
          hide-bottom-space
          :disable="disable"
          type="number"
          :model-value="modelValue.bottleSize"
          :rules="[
                val => !v.modelValue.bottleSize.required.$invalid || $t('errors.field_required'),
                val => !v.modelValue.bottleSize.minValue.$invalid || $t('errors.positive'),
              ]"
          @update:model-value="e => setValue('bottleSize', e)"
        />
        <q-input
          :dark="color.cardBodyDark"
          :label="$t('component.ingredient_form.bottle_price')"
          outlined
          :disable="disable"
          hide-bottom-space
          type="number"
          step="0.01"
          :model-value="modelValue.bottlePrice"
          :rules="[
                val => !v.modelValue.bottlePrice.minValue.$invalid || $t('errors.positive')
              ]"
          @update:model-value="e => setValue('bottlePrice', e)"
        />
      </q-tab-panel>
      <q-tab-panel
        name="manual"
        class="q-gutter-y-sm q-pa-none"
      >
        <c-ingredient-selector
          :dark="color.cardBodyDark"
          outlined
          :selected="parentGroup"
          clearable
          hide-bottom-space
          filter-automatic-ingredients
          filter-manual-ingredients
          :label="$t('component.ingredient_form.parent_group')"
          :disable="isDisableParentGroup"
          @update:selected="e => setParentGroup(e)"
        />
        <q-select
          :dark="color.cardBodyDark"
          clearable
          outlined
          hide-bottom-space
          :model-value="modelValue.unit"
          @update:model-value="e => setValue('unit', e)"
          :options="units"
          emit-value
          map-options
          :label="$t('component.ingredient_form.unit')"
          :disable="disable"
        />
        <q-input
          :dark="color.cardBodyDark"
          v-if="modelValue.unit === 'ml'"
          :label="$t('component.ingredient_form.bottle_size')"
          outlined
          hide-bottom-space
          :disable="disable"
          type="number"
          :model-value="modelValue.bottleSize"
          :rules="[
                val => !v.modelValue.bottleSize.minValue.$invalid || $t('errors.positive')
              ]"
          @update:model-value="e => setValue('bottleSize', e)"
        />
        <q-input
          :dark="color.cardBodyDark"
          :label="$t('component.ingredient_form.bottle_price')"
          outlined
          :disable="disable"
          hide-bottom-space
          type="number"
          step="0.01"
          :model-value="modelValue.bottlePrice"
          :rules="[
                val => !v.modelValue.bottlePrice.minValue.$invalid || $t('errors.positive')
              ]"
          @update:model-value="e => setValue('bottlePrice', e)"
        />
      </q-tab-panel>
    </q-tab-panels>
  </div>
</template>

<script>
import { mdiCogs, mdiHandPointingRight, mdiInformation } from '@mdi/js'
import { maxLength, maxValue, minValue, required, requiredIf } from '@vuelidate/validators'
import useVuelidate from '@vuelidate/core'
import CIngredientSelector from '@/components/CIngredientSelector.vue'
import CIngredientRestrictionLevelSelect from '@/components/CIngredientRestrictionLevelSelect.vue'
import { mapGetters } from 'vuex'

export default {
  name: 'IngredientForm',
  components: { CIngredientSelector, CIngredientRestrictionLevelSelect },
  props: {
    modelValue: {
      type: Object,
      required: true
    },
    newImage: {
      type: Object
    },
    removeImage: {
      type: Boolean,
      required: true
    },
    disable: {
      type: Boolean,
      default: false
    }
  },
  emits: ['update:modelValue', 'update:removeImage', 'update:newImage', 'invalid', 'valid'],
  data () {
    return {
      units: [
        { label: this.$t('component.ingredient_form.units.gram'), value: 'g' },
        { label: this.$t('component.ingredient_form.units.milliliter'), value: 'ml' },
        { label: this.$t('component.ingredient_form.units.piece'), value: 'piece(s)' },
        { label: this.$t('component.ingredient_form.units.teaspoon'), value: 'teaspoon(s)' },
        { label: this.$t('component.ingredient_form.units.tablespoon'), value: 'tablespoon(s)' }
      ]
    }
  },
  methods: {
    setValue (attribute, value) {
      this.v.modelValue[attribute].$model = value
      this.$emit('update:modelValue', this.modelValue)
    },
    setParentGroup (parentGroup) {
      this.v.modelValue.parentGroupId.$model = parentGroup?.id
      this.v.modelValue.parentGroupName.$model = parentGroup?.name
      this.$emit('update:modelValue', this.modelValue)
    },
    onImageSelect (img) {
      this.$emit('update:newImage', img)
      if (img) {
        this.onChangeRemoveImage(false)
      }
    },
    onChangeRemoveImage (isRemoveImage) {
      this.$emit('update:removeImage', isRemoveImage)
      if (isRemoveImage) {
        this.onImageSelect(null)
      }
    }
  },
  setup () {
    return {
      v: useVuelidate(),
      mdiInformation,
      mdiCogs,
      mdiHandPointingRight
    }
  },
  validations () {
    return {
      modelValue: {
        name: {
          required,
          maxLength: maxLength(30)
        },
        alcoholContent: {
          required,
          minValue: minValue(0),
          maxValue: maxValue(100)
        },
        type: {},
        parentGroupId: {},
        parentGroupName: {},
        pumpTimeMultiplier: {
          required: requiredIf(() => this.modelValue.type === 'automated'),
          minValue: minValue(0),
          maxValue: maxValue(10)
        },
        bottleSize: {
          required: requiredIf(() => this.modelValue.type === 'automated' ||
            (this.modelValue.type === 'manual' && this.modelValue.unit === 'ml')),
          minValue: minValue(0)
        },
        bottlePrice: {
          minValue: minValue(0)
        },
        restrictionLevelId: {},
        unit: {
          required: requiredIf(() => this.modelValue.type === 'manual')
        }
      }
    }
  },
  computed: {
    ...mapGetters({
      color: 'appearance/getNormalColors'
    }),
    currentIngredientMultiplierString: {
      get: function () {
        const multiplier = this.modelValue.pumpTimeMultiplier
        if (multiplier === undefined ||
          multiplier === null) {
          return null
        }
        let stringVal = '' + multiplier
        if (stringVal.match('^\\d+$')) {
          stringVal += '.0'
        }
        return stringVal
      }
    },
    parentGroup () {
      if (!this.modelValue.parentGroupId) {
        return null
      }
      return {
        id: this.modelValue.parentGroupId,
        name: this.modelValue.parentGroupName
      }
    },
    isDisableParentGroup () {
      return !!this.modelValue.unit &&
        this.modelValue.unit !== 'ml' &&
        this.modelValue.type === 'manual'
    }
  },
  watch: {
    'modelValue.unit': {
      handler (value) {
        if (this.modelValue.type === 'manual' && value && value !== 'ml') {
          this.setValue('bottleSize', null)
        }
      }
    },
    'v.modelValue.$invalid': {
      immediate: true,
      handler (value) {
        if (!value) {
          this.$emit('valid')
        } else {
          this.$emit('invalid')
        }
      }
    }
  }
}
</script>

<style scoped>

</style>
