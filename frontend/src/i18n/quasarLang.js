import { Lang } from 'quasar'

// Quasar's own language pack (date picker, table pagination, ...) for every UI language
const quasarLangPacks = {
  en_US: () => import('quasar/lang/en-US.js'),
  de: () => import('quasar/lang/de-DE.js'),
  da_DK: () => import('quasar/lang/da.js'),
  es_ES: () => import('quasar/lang/es.js'),
  fr_FR: () => import('quasar/lang/fr.js')
}

let requestedLanguage = null

export function setQuasarLanguage (language) {
  const loader = quasarLangPacks[language] || quasarLangPacks.en_US
  requestedLanguage = language
  return loader()
    .then(pack => {
      // A later language change may have overtaken this one
      if (requestedLanguage === language) {
        Lang.set(pack.default)
      }
    })
    .catch(() => {})
}
