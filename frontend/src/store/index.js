import { createStore } from 'vuex'
import auth from './modules/auth/index.js'
import cocktailProgress from './modules/cocktailprogress/index.js'
import pumpLayout from './modules/pumplayout/index.js'
import category from './modules/category/index.js'
import websocket from './modules/websocket/index.js'
import common from './modules/common/index.js'
import appearance from 'src/store/modules/appearance/index.js'
import updater from 'src/store/modules/updater/index.js'
import recipes from 'src/store/modules/recipes/index.js'

const store = createStore({
  modules: {
    auth,
    cocktailProgress,
    pumpLayout,
    category,
    websocket,
    appearance,
    updater,
    common,
    recipes
  },

  // enable strict mode (adds overhead!)
  // for dev mode only
  strict: process.env.DEV
})

export default function (/* { ssrContext } */) {
  return store
}

export {
  store
}
