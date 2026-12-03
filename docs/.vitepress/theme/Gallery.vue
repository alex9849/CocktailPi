<script setup lang="ts">
import { computed } from 'vue'
import { withBase } from 'vitepress'
import { screenshots, SIZES } from './screenshots'

const props = withDefaults(defineProps<{ group: string; columns?: number }>(), { columns: 2 })

const items = computed(() =>
  (screenshots[props.group] ?? []).map((s) => ({
    ...s,
    src: withBase(`/img/screenshots/${s.file}`),
    zoomSrc: withBase(`/img/screenshots/full/${s.full ?? s.file}`),
    ...SIZES[s.size]
  }))
)
</script>

<template>
  <div class="cp-gallery" :style="{ '--cp-cols': columns }">
    <figure v-for="item in items" :key="item.file">
      <img :src="item.src" :data-zoom-src="item.zoomSrc" :alt="item.caption" :width="item.width" :height="item.height" loading="lazy" />
      <figcaption>{{ item.caption }}</figcaption>
    </figure>
  </div>
</template>
