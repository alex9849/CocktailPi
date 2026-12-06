import { Role } from '@/models/Role.js'
import store from '../store/index.js'

async function redirectIfNotAuthenticated (to) {
  if (!store().getters['auth/isLoggedIn']) {
    // With a default user the client is that user. Navigate again so that the role checks run for it.
    if (await store().dispatch('auth/loginAsDefaultUser').then(() => true, () => false)) {
      return to.fullPath
    }
    const query = {
      redirectTo: to.fullPath
    }
    if (!query.redirectTo || query.redirectTo === '/') {
      delete query.redirectTo
    }
    return {
      name: 'login',
      query
    }
  }
  return true
}

function redirectIfAuthenticated (to) {
  if (to.query.logout === 'true') {
    return true
  }
  if (store().getters['auth/isLoggedIn']) {
    return { name: 'dashboard' }
  }
  return true
}

// meta.reqLevel: minimum admin level (see models/Role.js).
// Keep in sync with the menu in layouts/FullLayout.vue. Checked in router/index.js.
// meta.eventModeRedirect: the route is locked during the event mode (for non-admins) and redirects there.
const routes = [
  {
    path: '/',
    component: () => import('@/layouts/RootLayout.vue'),
    children: [
      {
        path: '/',
        component: () => import('@/layouts/LoggedInLayout.vue'),
        beforeEnter: redirectIfNotAuthenticated,
        children: [{
          path: '/',
          component: () => import('@/layouts/FullLayout.vue'),
          children: [{
            path: '',
            redirect: { name: 'dashboard' }
          }, {
            path: 'dashboard',
            component: () => import('@/pages/Dashboard.vue'),
            name: 'dashboard'
          }, {
            path: 'bar',
            component: () => import('@/pages/Bar.vue'),
            name: 'bar',
            meta: { reqLevel: Role.USER }
          }, {
            path: 'shopping-advisor',
            component: () => import('@/pages/ShoppingAdvisor.vue'),
            name: 'shoppingadvisor',
            meta: { reqLevel: Role.PUMP_INGREDIENT_EDITOR, eventModeRedirect: 'publicrecipes' }
          }, {
            path: 'collection/own',
            component: () => import('@/pages/Collections.vue'),
            name: 'collections',
            meta: { eventModeRedirect: 'publicrecipes' }
          }, {
            path: 'collection/:id',
            component: () => import('@/pages/Collection.vue'),
            name: 'collection',
            meta: { eventModeRedirect: 'publicrecipes' }
          }, {
            path: 'history',
            component: () => import('@/pages/OrderHistoryLayout.vue'),
            meta: { reqLevel: Role.USER },
            children: [{
              path: '',
              component: () => import('@/pages/OrderHistory.vue'),
              name: 'orderhistory'
            }, {
              path: 'statistics',
              component: () => import('@/pages/OrderStatistics.vue'),
              name: 'orderstatistics',
              meta: { reqLevel: Role.PUMP_INGREDIENT_EDITOR }
            }]
          }, {
            path: 'user/profile',
            component: () => import('@/pages/UserEditor.vue'),
            name: 'myprofile'
          }, {
            path: 'recipe/add',
            component: () => import('@/pages/RecipeEdit.vue'),
            name: 'recipeadd',
            meta: { reqLevel: Role.RECIPE_CREATOR }
          }, {
            path: 'recipe/own',
            component: () => import('@/pages/RecipesOwn.vue'),
            name: 'myrecipes',
            meta: { reqLevel: Role.RECIPE_CREATOR, eventModeRedirect: 'publicrecipes' }
          }, {
            path: 'recipe/public',
            component: () => import('@/pages/RecipesPublic.vue'),
            name: 'publicrecipes'
          }, {
            path: 'recipe/ingredients',
            component: () => import('@/pages/IngredientRecipes.vue'),
            name: 'ingredientrecipes',
            meta: { reqLevel: Role.USER, eventModeRedirect: 'publicrecipes' }
          }, {
            path: 'recipe/public/category/:cid',
            component: () => import('@/pages/RecipesPublic.vue'),
            name: 'publiccategoryrecipes'
          }, {
            path: 'recipe/:id',
            component: () => import('@/pages/RecipeDetails.vue'),
            name: 'recipedetails'
          }, {
            path: 'recipe/:id/order',
            component: () => import('@/pages/RecipeDetails.vue'),
            name: 'recipeorder',
            meta: { reqLevel: Role.USER }
          }, {
            path: 'recipe/:id/edit',
            component: () => import('@/pages/RecipeEdit.vue'),
            name: 'recipeedit',
            meta: { reqLevel: Role.RECIPE_CREATOR }
          }, {
            path: 'admin/ingredient',
            component: () => import('@/pages/IngredientManagement.vue'),
            name: 'ingredientmanagement',
            meta: { reqLevel: Role.ADMIN }
          }, {
            path: 'admin/user',
            component: () => import('@/pages/UserManagement.vue'),
            name: 'usermanagement',
            meta: { reqLevel: Role.ADMIN }
          }, {
            path: 'admin/user/create',
            component: () => import('@/pages/UserEditor.vue'),
            name: 'usercreator',
            meta: { reqLevel: Role.ADMIN }
          }, {
            path: 'admin/user/:userId/edit',
            component: () => import('@/pages/UserEditor.vue'),
            name: 'usereditor',
            meta: { reqLevel: Role.ADMIN }
          }, {
            path: 'admin/pump',
            component: () => import('@/pages/PumpLayout.vue'),
            meta: { reqLevel: Role.ADMIN },
            children: [{
              path: '',
              component: () => import('@/pages/PumpManagement.vue'),
              name: 'pumpmanagement'
            }, {
              path: 'settings/reversepumping',
              component: () => import('@/pages/ReversePumpSettings.vue'),
              name: 'reversepumpsettings'
            }, {
              path: 'settings/loadcell',
              component: () => import('@/pages/LoadCellSettings.vue'),
              name: 'loadcellsettings'
            }, {
              path: 'settings/powerlimit',
              component: () => import('@/pages/PowerLimitSettings.vue'),
              name: 'powerlimitsettings'
            }]
          }, {
            path: 'admin/pump/:pumpId/edit',
            component: () => import('@/pages/SetupPump.vue'),
            name: 'editpump',
            meta: { reqLevel: Role.ADMIN }
          }, {
            path: 'admin/category',
            component: () => import('@/pages/CategoryManagement.vue'),
            name: 'categorymanagement',
            meta: { reqLevel: Role.ADMIN }
          }, {
            path: 'admin/event',
            redirect: { name: 'eventmanagement' }
          }, {
            path: 'admin/gpio',
            component: () => import('@/pages/GpioLayout.vue'),
            meta: { reqLevel: Role.SUPER_ADMIN },
            children: [{
              path: '',
              component: () => import('@/pages/GpioManagement.vue'),
              name: 'gpiomanagement'
            }, {
              path: 'i2c',
              component: () => import('@/pages/I2CManagement.vue'),
              name: 'i2cmanagement'
            }, {
              path: 'actions',
              component: () => import('@/pages/EventManagement.vue'),
              name: 'eventmanagement'
            }]
          }, {
            path: 'admin/gpio/expander/new',
            component: () => import('@/pages/GpioExpanderEdit.vue'),
            name: 'gpioexpanderadd',
            meta: { reqLevel: Role.SUPER_ADMIN }
          }, {
            path: 'admin/gpio/expander/:id/edit',
            component: () => import('@/pages/GpioExpanderEdit.vue'),
            name: 'gpioexpandereditor',
            meta: { reqLevel: Role.SUPER_ADMIN }
          }, {
            path: 'admin/system',
            component: () => import('@/pages/SystemManagement.vue'),
            name: 'systemmanagement',
            redirect: { name: 'systemgeneral' },
            meta: { reqLevel: Role.ADMIN },
            children: [
              {
                path: 'general',
                component: () => import('@/pages/system/General.vue'),
                name: 'systemgeneral'
              }, {
                path: 'network',
                component: () => import('@/pages/system/Network.vue'),
                name: 'systemnetwork'
              }, {
                path: 'appearance',
                component: () => import('@/components/CSettingsAppearance.vue'),
                name: 'systemappearance'
              }, {
                path: 'event-mode',
                component: () => import('@/pages/system/EventMode.vue'),
                name: 'systemeventmode'
              }, {
                path: 'transfer',
                component: () => import('@/pages/ImportExport.vue'),
                name: 'importexport',
                redirect: { name: 'export' },
                children: [
                  {
                    path: 'import',
                    component: () => import('@/pages/transfer/Import.vue'),
                    name: 'import'
                  }, {
                    path: 'export',
                    component: () => import('@/pages/transfer/Export.vue'),
                    name: 'export'
                  }, {
                    path: 'backup',
                    component: () => import('@/pages/transfer/Backup.vue'),
                    name: 'backup',
                    meta: { reqLevel: Role.SUPER_ADMIN }
                  }
                ]
              }
            ]
          }, {
            path: 'admin/system/recipes',
            redirect: { name: 'systemeventmode' }
          }, {
            path: 'admin/transfer/:page?',
            redirect: to => ({ path: '/admin/system/transfer/' + (to.params.page ?? '') })
          }, {
            path: 'admin/glass',
            component: () => import('@/pages/GlassManagement.vue'),
            name: 'glassmanagement',
            meta: { reqLevel: Role.ADMIN }
          }
          ]
        }, {
          path: '/simple',
          component: () => import('@/layouts/SimpleTouchLayout.vue'),
          children: [{
            path: 'collection',
            component: () => import('@/pages/SimpleCollections.vue'),
            name: 'simplecollections',
            meta: { eventModeRedirect: 'simplerecipes' }
          }, {
            path: 'collection/:collectionId',
            component: () => import('@/pages/SimpleCollection.vue'),
            name: 'simplecollection',
            meta: { eventModeRedirect: 'simplerecipes' }
          }, {
            path: 'recipe',
            component: () => import('@/pages/SimpleRecipes.vue'),
            name: 'simplerecipes'
          }, {
            path: 'recipe/ingredients',
            component: () => import('@/pages/SimpleIngredientRecipes.vue'),
            name: 'simpleingredientrecipes',
            meta: { reqLevel: Role.USER, eventModeRedirect: 'simplerecipes' }
          }, {
            path: 'orderprogress',
            component: () => import('@/pages/SimpleOrderProgress.vue'),
            name: 'simpleorderprogress',
            meta: { reqLevel: Role.USER }
          }]
        }]
      }, {
        path: '/login',
        component: () => import('@/layouts/EmptyLayout.vue'),
        children: [
          {
            path: '',
            name: 'login',
            component: () => import('@/pages/Login.vue'),
            beforeEnter: redirectIfAuthenticated
          }
        ]
      },

      {
        path: '/access-denied',
        name: 'accessdenied',
        component: () => import('@/pages/Error403.vue')
      },

      // Always leave this as last one,
      // but you can also remove it
      {
        path: ':catchAll(.*)*',
        name: '404Page',
        component: () => import('@/pages/Error404.vue')
      }
    ]
  }
]

export default routes
