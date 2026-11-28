<script setup lang="ts">
import { withBase } from 'vitepress'
</script>

<template>
  <div class="cp-legal">
    <a :href="withBase('/imprint')">Impressum / Imprint</a>
    <span>·</span>
    <a :href="withBase('/privacy')">Datenschutz / Privacy</a>
  </div>
</template>
