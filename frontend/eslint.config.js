import js from '@eslint/js'
import globals from 'globals'
import pluginVue from 'eslint-plugin-vue'
import pluginQuasar from '@quasar/app-webpack/eslint'
import neostandard from 'neostandard'

export default [
  {
    /**
     * Ignore the following files.
     * Please note that pluginQuasar.configs.recommended() already ignores
     * the "node_modules" folder for you (and all other Quasar project
     * relevant folders and files).
     *
     * ESLint requires "ignores" key to be the only one in this object
     */
    ignores: [
      'src/services/keyboard/**', // git submodule
      'src/pages/ScaleSettings.vue' // empty, unused stub page
    ]
  },

  ...pluginQuasar.configs.recommended(),
  js.configs.recommended,

  /**
   * https://eslint.vuejs.org
   *
   * pluginVue.configs['flat/essential']
   *   -> base, plus rules to prevent errors or unintended behavior.
   */
  ...pluginVue.configs['flat/essential'],

  // JavaScript Standard Style (successor of eslint-config-standard)
  ...neostandard({ noJsx: true }),

  {
    languageOptions: {
      ecmaVersion: 'latest',
      sourceType: 'module',

      globals: {
        ...globals.browser,
        ...globals.node, // config files
        process: 'readonly', // process.env.*
        cordova: 'readonly',
        Capacitor: 'readonly',
        chrome: 'readonly'
      }
    },

    // add your custom rules here
    rules: {
      'vue/multi-word-component-names': 'off',
      'prefer-promise-reject-errors': 'off',

      // same settings as the previously used eslint-config-standard
      'no-unused-vars': ['error', { args: 'none', caughtErrors: 'none', ignoreRestSiblings: true, vars: 'all' }],
      'no-empty': ['error', { allowEmptyCatch: true }],
      'no-void': 'off',

      // allow debugger during development only
      'no-debugger': process.env.NODE_ENV === 'production' ? 'error' : 'off'
    }
  }
]
