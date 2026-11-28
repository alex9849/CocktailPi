import { createI18n } from 'vue-i18n'
import { defineBoot } from '#q-app/wrappers'
import messages from 'src/i18n/index.js'

export const i18n = createI18n({
  legacy: false,
  locale: 'en_US',
  fallbackLocale: 'en_US',
  globalInjection: true,
  messages
})

export default defineBoot(({ app }) => {
  // Tell app to use the I18n instance
  app.use(i18n)
})
