<template>
  <q-list :dark="dark" class="rounded-borders">
    <q-item
      v-for="row in rows"
      :key="row.ingredient.id"
      :dark="dark"
      :style="large ? 'padding: 10px 16px; min-height: 64px' : 'padding: 8px 12px; min-height: 52px'"
    >
      <q-item-section avatar :style="{ minWidth: large ? '48px' : '40px' }">
        <q-avatar
          :size="large ? '38px' : '32px'"
          :font-size="large ? '24px' : '20px'"
          :icon="row.icon"
          :class="row.problemClass"
          :style="!row.problemClass && 'box-shadow: inset 0 0 0 1.5px currentColor'"
        />
      </q-item-section>
      <q-item-section style="min-width: 0">
        <c-ingredient-selector
          v-if="row.group && (!row.group.selectedReplacement || editingGroupId === row.group.ingredientGroup.id)"
          :dense="!large"
          outlined
          hide-bottom-space
          filter-ingredient-groups
          :class="{ 'od-field-warn': !row.group.selectedReplacement }"
          :dark="dark"
          :label="row.group.selectedReplacement ? row.group.ingredientGroup.name
            : $t('component.make_cocktail_dialog.ingredient.choose', { name: row.group.ingredientGroup.name })"
          :only-group-children="row.group.ingredientGroup.id"
          :selected="row.group.selectedReplacement"
          :no-input-options="groupOptions[row.group.ingredientGroup.id]"
          :loading="!groupOptions[row.group.ingredientGroup.id]"
          @update:selected="onReplacementSelected(row.group.ingredientGroup.id, $event)"
        >
          <template v-slot:afterIngredientName="{ scope }">
            <q-item-label caption>
              {{ $t('component.make_cocktail_dialog.group_option.' +
                (scope.opt.onPump ? 'on_pump' : scope.opt.inBar ? 'in_bar' : 'not_in_bar')) }}
            </q-item-label>
          </template>
        </c-ingredient-selector>
        <template v-else>
          <div class="row no-wrap items-center full-width">
            <q-item-label class="ellipsis" :class="large ? 'text-h6' : 'text-body1'" style="line-height: 1.3; min-width: 0">
              <!-- a chosen group member shows what it replaces: "Vodka → Absolut Vodka" -->
              <template v-if="row.group">
                <span style="opacity: 0.75">{{ row.group.ingredientGroup.name }}</span>
                <q-icon :name="mdiArrowRight" size="18px" class="q-mx-xs" style="opacity: 0.75" />
              </template>
              {{ row.ingredient.name }}
            </q-item-label>
            <q-btn
              v-if="row.group"
              flat
              round
              dense
              class="q-ml-xs"
              style="flex: none"
              :icon="mdiPencil"
              :aria-label="$t('component.make_cocktail_dialog.ingredient.change', { name: row.group.ingredientGroup.name })"
              @click="editingGroupId = row.group.ingredientGroup.id"
            />
          </div>
          <q-item-label v-if="row.caption" caption :class="{ 'text-weight-bold': row.problemClass }" style="color: inherit; opacity: 0.85">
            {{ row.caption }}
          </q-item-label>
        </template>
      </q-item-section>
      <q-item-section side style="color: inherit">
        <div class="row no-wrap items-center" style="gap: 12px">
          <span class="text-weight-bold" :class="large ? 'text-h6' : 'text-body1'">
            {{ row.amountRequired }} {{ row.ingredient.unit }}
          </span>
          <q-btn
            v-if="row.amountMissing > 0 && refillPumps(row.ingredient).length"
            unelevated
            no-caps
            :class="simple ? 'bg-sv-btn-primary text-sv-btn-primary' : 'bg-primary text-primary'"
            style="border-radius: 8px"
            :label="$t('component.make_cocktail_dialog.refill_btn_label')"
            :loading="refilling.has(row.ingredient.id)"
            @click="refill(row.ingredient)"
          />
        </div>
      </q-item-section>
    </q-item>
  </q-list>
</template>

<script>
import { mdiAlertCircle, mdiArrowRight, mdiCogs, mdiHandBackRight, mdiHelp, mdiPencil } from '@mdi/js'
import { mapGetters } from 'vuex'
import CIngredientSelector from '@/components/CIngredientSelector.vue'
import IngredientService from '@/services/ingredient.service.js'
import PumpService, { pumpDtoMapper } from '@/services/pump.service.js'

/**
 * What the cocktail consumes, from a pump or by hand. Problems are fixed in their row:
 * ingredient groups get a concrete ingredient, empty pumps can be refilled (pump ingredient editors).
 */
export default {
  name: 'CMakeCocktailDialogIngredients',
  components: { CIngredientSelector },
  props: {
    requiredIngredients: {
      type: Array,
      required: true
    },
    ingredientGroupReplacements: {
      type: Array,
      required: true
    },
    dark: {
      type: Boolean,
      default: false
    },
    simple: {
      type: Boolean,
      default: false
    },
    large: {
      type: Boolean,
      default: false
    }
  },
  emits: ['replacementUpdate'],
  setup () {
    return { mdiArrowRight, mdiPencil }
  },
  data () {
    return {
      // group whose chosen member is being changed
      editingGroupId: null,
      // all members of a group, offered without typing: the ones on a pump first, then the ones in the bar
      groupOptions: {},
      refilling: new Set()
    }
  },
  watch: {
    ingredientGroupReplacements: {
      immediate: true,
      handler (replacements) {
        const rank = x => x.onPump ? 0 : x.inBar ? 1 : 2
        for (const groupId of replacements.map(x => x.ingredientGroup.id).filter(id => !(id in this.groupOptions))) {
          this.groupOptions[groupId] = null
          IngredientService.getIngredientsFilter(null, null, null, true, groupId, false, false, false, true)
            .then(ingredients => {
              this.groupOptions[groupId] = ingredients.sort((a, b) => rank(a) - rank(b))
            })
        }
      }
    }
  },
  methods: {
    onReplacementSelected (groupId, replacement) {
      this.editingGroupId = null
      this.$emit('replacementUpdate', groupId, replacement)
    },
    refillPumps (ingredient) {
      return this.isPumpIngredientEditor
        ? this.getPumpLayout.filter(x => x.currentIngredient?.id === ingredient.id && x.currentIngredient.bottleSize)
        : []
    },
    refill (ingredient) {
      this.refilling.add(ingredient.id)
      Promise.all(this.refillPumps(ingredient).map(pump => PumpService.patchPump(pump.id, pumpDtoMapper.toPumpPatchDto({
        type: pump.type,
        removeFields: [],
        fillingLevelInMl: Number(pump.currentIngredient.bottleSize)
      }), false)))
        .finally(() => {
          this.refilling.delete(ingredient.id)
        })
    }
  },
  computed: {
    ...mapGetters({
      isPumpIngredientEditor: 'auth/isPumpIngredientEditor',
      getPumpLayout: 'pumpLayout/getLayout'
    }),
    rows () {
      const t = (key, values) => this.$t('component.make_cocktail_dialog.ingredient.' + key, values)
      return this.requiredIngredients.map(x => {
        const ingredient = x.ingredient
        const group = this.ingredientGroupReplacements.find(r =>
          r.ingredientGroup.id === ingredient.id || r.selectedReplacement?.id === ingredient.id)
        if (ingredient.type === 'group') {
          return { ...x, group, icon: mdiHelp, problemClass: 'bg-warning text-black' }
        }
        if (x.amountMissing > 0) {
          return {
            ...x,
            group,
            icon: mdiAlertCircle,
            problemClass: 'bg-negative text-white',
            caption: t('missing', { nr: x.amountMissing, unit: ingredient.unit })
          }
        }
        if (!ingredient.onPump) {
          return { ...x, group, icon: mdiHandBackRight, caption: t(ingredient.inBar ? 'by_hand' : 'by_hand_not_in_bar') }
        }
        return { ...x, group, icon: mdiCogs }
      })
    }
  }
}
</script>
