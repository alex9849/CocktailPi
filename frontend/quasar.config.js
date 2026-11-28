// Configuration for your app
// https://v2.quasar.dev/quasar-cli-vite/quasar-config-file

import { fileURLToPath } from 'node:url'
import { defineConfig } from '#q-app'

// The keyboard submodule does `import cssURL from './contentScript.css'` and only
// injects a <link> if the default export is truthy (webpack resolved it to undefined
// and bundled the CSS globally). Vite has no default export for plain CSS imports,
// so this plugin keeps the CSS as a regular (bundled) side-effect import and adds
// an `undefined` default export.
const keyboardCssFile = fileURLToPath(new URL('./src/services/keyboard/content/keyboard/contentScript.css', import.meta.url))
const keyboardCssProxyId = '\0keyboard-content-script-css'

function keyboardCssDefaultExport () {
  return {
    name: 'cocktailpi:keyboard-css-default-export',
    enforce: 'pre',
    async resolveId (source, importer, options) {
      if (source !== './contentScript.css' || !importer) {
        return null
      }
      const resolved = await this.resolve(source, importer, { ...options, skipSelf: true })
      if (resolved?.id === keyboardCssFile) {
        return keyboardCssProxyId
      }
      return null
    },
    load (id) {
      if (id === keyboardCssProxyId) {
        return `import ${JSON.stringify(keyboardCssFile)}\nexport default undefined\n`
      }
      return null
    }
  }
}

export default defineConfig((/* ctx */) => {
  return {
    // https://v2.quasar.dev/quasar-cli-vite/prefetch-feature
    // preFetch: true,

    // app boot file (/src/boot)
    // --> boot files are part of "main.js"
    // https://v2.quasar.dev/quasar-cli-vite/boot-files
    boot: [
      'axios',
      'store',
      'i18n'
    ],

    // https://v2.quasar.dev/quasar-cli-vite/quasar-config-file#css
    css: [
      'app.sass'
    ],

    // https://github.com/quasarframework/quasar/tree/dev/extras
    extras: [
      'roboto-font', // optional, you are not bound to it
      'material-icons' // optional, you are not bound to it
    ],

    // Full list of options: https://v2.quasar.dev/quasar-cli-vite/quasar-config-file#build
    build: {
      // browser: 'baseline-widely-available' (default)
      // target: { browser: [] },

      vueRouterMode: 'history', // available values: 'hash', 'history'

      // the app is written with the Options API (app-vite v3 disables it by default)
      vueOptionsAPI: true,

      // dist/spa is copied into the backend jar (see backend/pom.xml)
      // distDir: 'dist/spa',

      define: {
        // sockjs-client references the Node.js "global" object
        global: 'globalThis'
      },

      vitePlugins: [
        keyboardCssDefaultExport(),

        // lint during dev (browser overlay + terminal) and fail the build on lint errors
        ['vite-plugin-checker', {
          eslint: {
            lintCommand: 'eslint -c ./eslint.config.js "./src*/**/*.{js,mjs,cjs,vue}"',
            useFlatConfig: true
          }
        }, { server: false }]
      ]
    },

    // Full list of options: https://v2.quasar.dev/quasar-cli-vite/quasar-config-file#devserver
    devServer: {
      port: 8081,
      open: true, // opens browser window automatically
      // proxy all dev-server requests starting with /api and /websocket to the Spring Boot backend
      proxy: {
        '/api': {
          target: 'http://localhost:8080',
          changeOrigin: true
        },
        '/websocket': {
          target: 'http://localhost:8080',
          ws: true
        }
      }
    },

    // https://v2.quasar.dev/quasar-cli-vite/quasar-config-file#framework
    framework: {
      // iconSet: 'material-icons', // Quasar icon set
      // lang: 'en-US', // Quasar language pack
      cssAddon: true,

      config: {
        notify: {
          progress: true,
          position: 'bottom',
          timeout: 2500
        }
      },

      // Quasar plugins
      plugins: ['Notify']
    },

    // https://v2.quasar.dev/options/animations
    animations: 'all',

    // Full list of options: https://v2.quasar.dev/quasar-cli-vite/developing-cordova-apps/configuring-cordova
    cordova: {}
  }
})
