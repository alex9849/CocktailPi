<template>
  <q-btn
    no-caps
    color="card-body"
    text-color="card-body"
    :icon="ownCount ? 'bookmark' : 'bookmark_border'"
    :label="$q.screen.xs ? undefined : $t(ownCount ? 'component.recipe_collections_btn.saved' : 'component.recipe_collections_btn.save')"
    :disable="disable"
    data-test="recipe-collections-btn"
  >
    <q-badge
      v-if="ownCount"
      rounded
      class="q-ml-sm"
      :style="{ background: color.cardBodyText, color: color.cardBody }"
      :label="ownCount"
    />
    <q-menu
      anchor="bottom right"
      self="top right"
      class="bg-card-body text-card-body"
      :dark="color.cardBodyDark"
      @before-show="loadCollections"
    >
      <q-list :dark="color.cardBodyDark" style="width: 260px">
        <q-item>
          <q-item-section>
            <q-input
              v-model="newName"
              dense
              outlined
              maxlength="20"
              color="card-body"
              :dark="color.cardBodyDark"
              :label="$t('component.recipe_collections_btn.new_collection')"
              :disable="creating"
              @keyup.enter="createCollection"
            >
              <template v-slot:append>
                <q-btn
                  round
                  flat
                  dense
                  icon="add"
                  :loading="creating"
                  :disable="!newName.trim()"
                  @click="createCollection"
                />
              </template>
            </q-input>
          </q-item-section>
        </q-item>
        <q-separator v-if="writableCollections.length" :dark="color.cardBodyDark" />
        <!-- collections are shared, but only the owner and admins may change one -->
        <q-item
          v-for="collection in writableCollections"
          :key="collection.id"
          tag="label"
          dense
          :dark="color.cardBodyDark"
        >
          <q-item-section side>
            <q-checkbox
              :model-value="modelValue.some(x => x.id === collection.id)"
              color="card-body"
              keep-color
              class="collection-checkbox"
              :dark="color.cardBodyDark"
              :disable="creating || pendingIds.includes(collection.id)"
              @update:model-value="toggle(collection, $event)"
            />
          </q-item-section>
          <q-item-section>
            <q-item-label>{{ collection.name }}</q-item-label>
            <q-item-label v-if="collection.ownerId !== user.id" caption>{{ collection.ownerName }}</q-item-label>
          </q-item-section>
          <q-item-section v-if="pendingIds.includes(collection.id)" side>
            <q-spinner size="16px" class="text-card-body" />
          </q-item-section>
        </q-item>
      </q-list>
    </q-menu>
  </q-btn>
</template>

<script>
import { mapGetters } from 'vuex'
import CollectionService from '@/services/collection.service.js'

export default {
  name: 'CRecipeCollectionsButton',
  props: {
    recipeId: {
      type: Number,
      required: true
    },
    // the collections that contain the recipe
    modelValue: {
      type: Array,
      required: true
    },
    disable: {
      type: Boolean,
      default: false
    }
  },
  emits: ['update:modelValue'],
  data () {
    return {
      collections: [],
      // collections whose change is being saved
      pendingIds: [],
      newName: '',
      creating: false
    }
  },
  computed: {
    ...mapGetters({
      user: 'auth/getUser',
      isAdmin: 'auth/isAdmin',
      color: 'appearance/getNormalColors'
    }),
    writableCollections () {
      return this.collections.filter(x => this.isAdmin || x.ownerId === this.user.id)
    },
    ownCount () {
      return this.modelValue.filter(x => x.ownerId === this.user.id).length
    }
  },
  methods: {
    async loadCollections () {
      this.collections = await CollectionService.getCollections()
    },
    async toggle (collection, add) {
      this.pendingIds.push(collection.id)
      try {
        if (add) {
          await CollectionService.addRecipeToCollection(collection.id, this.recipeId)
        } else {
          await CollectionService.removeRecipeFromCollection(collection.id, this.recipeId)
        }
        this.$emit('update:modelValue', add
          ? [...this.modelValue, collection]
          : this.modelValue.filter(x => x.id !== collection.id))
      } finally {
        this.pendingIds = this.pendingIds.filter(x => x !== collection.id)
      }
    },
    async createCollection () {
      if (!this.newName.trim() || this.creating) {
        return
      }
      this.creating = true
      let collection
      try {
        collection = CollectionService.afterCollectionLoad((await CollectionService.createCollection(this.newName.trim())).data)
      } finally {
        this.creating = false
      }
      this.collections.push(collection)
      this.newName = ''
      await this.toggle(collection, true)
    }
  }
}
</script>

<style scoped>
/* the box has the card's text color, the tick the card color */
.collection-checkbox :deep(.q-checkbox__svg) {
  color: var(--q-card-body);
}
</style>
