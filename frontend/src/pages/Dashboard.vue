<template>
  <q-page class="row justify-center items-center page-content">
    <b class="quote" style="max-width: 100%">
      {{ randomQuote() }}
    </b>
  </q-page>
</template>

<script>

export default {
  name: 'Dashboard',
  data () {
    return {
      quoteCount: 16
    }
  },
  methods: {
    randomQuote () {
      return this.$t('page.dashboard.quotes.q' + (Math.floor(Math.random() * this.quoteCount) + 1))
    }
  }
}
</script>

<style scoped>
.quote {
  margin-left: -100%;
  margin-right: -100%;
  text-align: center;
  font-size: large;
  max-width: 100%;
}
</style>
