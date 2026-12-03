<template>
  <!-- with a title the button group stays next to the headline only as long as it fits as a whole -->
  <div v-if="title" class="row items-center">
    <component :is="tag" class="q-mr-md" style="flex: 1 1 auto">
      {{ title }}
      <slot name="title-append"/>
    </component>
    <div class="col-shrink" :class="centerButtons ? 'q-mx-auto' : 'q-ml-auto'">
      <div class="row q-gutter-sm" :class="justify">
        <slot/>
      </div>
    </div>
  </div>
  <div v-else class="row q-gutter-sm" :class="justify">
    <slot/>
  </div>
</template>

<script>
export default {
  name: 'TopButtonArranger',
  props: {
    title: {
      type: String,
      default: ''
    },
    tag: {
      type: String,
      default: 'h5'
    }
  },
  computed: {
    centerButtons () {
      return this.$q.screen.width < 500
    },
    justify () {
      return this.centerButtons ? 'justify-center' : 'justify-end'
    }
  }
}
</script>
