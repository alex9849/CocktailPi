// Configuration for your app
// https://v2.quasar.dev/quasar-cli-webpack/quasar-config-file

import { defineConfig } from '#q-app/wrappers'

export default defineConfig((/* ctx */) => {
  return {
    // https://v2.quasar.dev/quasar-cli-webpack/prefetch-feature
    // preFetch: true,

    // app boot file (/src/boot)
    // --> boot files are part of "main.js"
    // https://v2.quasar.dev/quasar-cli-webpack/boot-files
    boot: [
      'axios',
      'store',
      'i18n'
    ],

    // https://v2.quasar.dev/quasar-cli-webpack/quasar-config-file#css
    css: [
      'app.sass'
    ],

    // https://github.com/quasarframework/quasar/tree/dev/extras
    extras: [
      'roboto-font', // optional, you are not bound to it
      'material-icons' // optional, you are not bound to it
    ],

    // Full list of options: https://v2.quasar.dev/quasar-cli-webpack/quasar-config-file#build
    build: {
      vueRouterMode: 'history' // available values: 'hash', 'history'

      // webpackTranspile: false,
      // publicPath: '/',
      // webpackTranspileDependencies: [],
      // rtl: true,
      // preloadChunks: true,
      // webpackShowProgress: false,
      // gzip: true,
      // analyze: true,
      // extractCSS: false,

      // https://v2.quasar.dev/quasar-cli-webpack/handling-webpack
      // "chain" is a webpack-chain object https://github.com/sorrycc/webpack-chain
      // chainWebpack (/* chain */) {}
    },

    // https://v2.quasar.dev/quasar-cli-webpack/linter
    eslint: {
      warnings: true,
      errors: true
    },

    // Full list of options: https://v2.quasar.dev/quasar-cli-webpack/quasar-config-file#devserver
    devServer: {
      server: {
        type: 'http'
      },
      port: 8081,
      open: true, // opens browser window automatically
      // proxy all webpack dev-server requests starting with /api and /websocket to the Spring Boot backend
      proxy: [
        {
          context: ['/api'],
          target: 'http://localhost:8080',
          changeOrigin: true
        },
        {
          context: ['/websocket'],
          target: 'http://localhost:8080',
          ws: true
        }
      ]
    },

    // https://v2.quasar.dev/quasar-cli-webpack/quasar-config-file#framework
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

    // https://quasar.dev/options/animations
    animations: 'all',

    // Full list of options: https://v2.quasar.dev/quasar-cli-webpack/developing-cordova-apps/configuring-cordova
    cordova: {
      // noIosLegacyBuildFlag: true, // uncomment only if you know what you are doing
    }
  }
})
