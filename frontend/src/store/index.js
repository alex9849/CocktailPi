import { createStore } from 'vuex'
import auth from './modules/auth/index.js'
import cocktailProgress from './modules/cocktailprogress/index.js'
import pumpLayout from './modules/pumplayout/index.js'
import category from './modules/category/index.js'
import ingredientRestrictionLevel from './modules/ingredientRestrictionLevel/index.js'
import websocket from './modules/websocket/index.js'
import common from './modules/common/index.js'
import appearance from '@/store/modules/appearance/index.js'
import updater from '@/store/modules/updater/index.js'
import recipes from '@/store/modules/recipes/index.js'
import shoppingAdvisor from '@/store/modules/shoppingadvisor/index.js'

const store = createStore({
  modules: {
    auth,
    cocktailProgress,
    pumpLayout,
    category,
    ingredientRestrictionLevel,
    websocket,
    appearance,
    updater,
    common,
    recipes,
    shoppingAdvisor
  },

  // enable strict mode (adds overhead!)
  // for dev mode only
  strict: import.meta.env.QUASAR_DEV
})

export default function (/* { ssrContext } */) {
  return store
}

export {
  store
}
