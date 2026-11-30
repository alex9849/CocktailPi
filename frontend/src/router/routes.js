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

// meta.reqLevel: minimum admin level (0 user, 1 recipe creator, 2 pump ingredient editor, 3 admin, 4 super admin).
// Keep in sync with the menu in layouts/FullLayout.vue. Checked in router/index.js.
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
            name: 'bar'
          }, {
            path: 'collection/own',
            component: () => import('@/pages/Collections.vue'),
            name: 'collections'
          }, {
            path: 'collection/:id',
            component: () => import('@/pages/Collection.vue'),
            name: 'collection'
          }, {
            path: 'user/profile',
            component: () => import('@/pages/UserEditor.vue'),
            name: 'myprofile'
          }, {
            path: 'recipe/add',
            component: () => import('@/pages/RecipeEdit.vue'),
            name: 'recipeadd',
            meta: { reqLevel: 1 }
          }, {
            path: 'recipe/own',
            component: () => import('@/pages/RecipesOwn.vue'),
            name: 'myrecipes',
            meta: { reqLevel: 1 }
          }, {
            path: 'recipe/public',
            component: () => import('@/pages/RecipesPublic.vue'),
            name: 'publicrecipes'
          }, {
            path: 'recipe/ingredients',
            component: () => import('@/pages/IngredientRecipes.vue'),
            name: 'ingredientrecipes'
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
            name: 'recipeorder'
          }, {
            path: 'recipe/:id/edit',
            component: () => import('@/pages/RecipeEdit.vue'),
            name: 'recipeedit',
            meta: { reqLevel: 1 }
          }, {
            path: 'admin/ingredient',
            component: () => import('@/pages/IngredientManagement.vue'),
            name: 'ingredientmanagement',
            meta: { reqLevel: 3 }
          }, {
            path: 'admin/user',
            component: () => import('@/pages/UserManagement.vue'),
            name: 'usermanagement',
            meta: { reqLevel: 3 }
          }, {
            path: 'admin/user/create',
            component: () => import('@/pages/UserEditor.vue'),
            name: 'usercreator',
            meta: { reqLevel: 3 }
          }, {
            path: 'admin/user/:userId/edit',
            component: () => import('@/pages/UserEditor.vue'),
            name: 'usereditor',
            meta: { reqLevel: 3 }
          }, {
            path: 'admin/pump',
            component: () => import('@/pages/PumpManagement.vue'),
            name: 'pumpmanagement',
            meta: { reqLevel: 3 }
          }, {
            path: 'admin/pump/settings/reversepumping',
            component: () => import('@/pages/ReversePumpSettings.vue'),
            name: 'reversepumpsettings',
            meta: { reqLevel: 3 }
          }, {
            path: 'admin/pump/settings/loadcell',
            component: () => import('@/pages/LoadCellSettings.vue'),
            name: 'loadcellsettings',
            meta: { reqLevel: 3 }
          }, {
            path: 'admin/pump/settings/powerlimit',
            component: () => import('@/pages/PowerLimitSettings.vue'),
            name: 'powerlimitsettings',
            meta: { reqLevel: 3 }
          }, {
            path: 'admin/pump/:pumpId/edit',
            component: () => import('@/pages/SetupPump.vue'),
            name: 'editpump',
            meta: { reqLevel: 3 }
          }, {
            path: 'admin/category',
            component: () => import('@/pages/CategoryManagement.vue'),
            name: 'categorymanagement',
            meta: { reqLevel: 3 }
          }, {
            path: 'admin/event',
            component: () => import('@/pages/EventManagement.vue'),
            name: 'eventmanagement',
            meta: { reqLevel: 4 }
          }, {
            path: 'admin/gpio',
            component: () => import('@/pages/GpioManagement.vue'),
            name: 'gpiomanagement',
            meta: { reqLevel: 4 }
          }, {
            path: 'admin/gpio/i2c',
            component: () => import('@/pages/I2CManagement.vue'),
            name: 'i2cmanagement',
            meta: { reqLevel: 4 }
          }, {
            path: 'admin/gpio/expander/new',
            component: () => import('@/pages/GpioExpanderEdit.vue'),
            name: 'gpioexpanderadd',
            meta: { reqLevel: 4 }
          }, {
            path: 'admin/gpio/expander/:id/edit',
            component: () => import('@/pages/GpioExpanderEdit.vue'),
            name: 'gpioexpandereditor',
            meta: { reqLevel: 4 }
          }, {
            path: 'admin/system',
            component: () => import('@/pages/SystemManagement.vue'),
            name: 'systemmanagement',
            meta: { reqLevel: 3 }
          }, {
            path: 'admin/glass',
            component: () => import('@/pages/GlassManagement.vue'),
            name: 'glassmanagement',
            meta: { reqLevel: 3 }
          }, {
            path: 'admin/transfer',
            component: () => import('@/pages/ImportExport.vue'),
            name: 'importexport',
            meta: { reqLevel: 3 },
            children: [
              {
                path: 'import',
                component: () => import('@/pages/transfer/Import.vue'),
                name: 'import'
              }, {
                path: 'export',
                component: () => import('@/pages/transfer/Export.vue'),
                name: 'export'
              }
            ]
          }
          ]
        }, {
          path: '/simple',
          component: () => import('@/layouts/SimpleTouchLayout.vue'),
          children: [{
            path: 'collection',
            component: () => import('@/pages/SimpleCollections.vue'),
            name: 'simplecollections'
          }, {
            path: 'collection/:collectionId',
            component: () => import('@/pages/SimpleCollection.vue'),
            name: 'simplecollection'
          }, {
            path: 'recipe',
            component: () => import('@/pages/SimpleRecipes.vue'),
            name: 'simplerecipes'
          }, {
            path: 'recipe/ingredients',
            component: () => import('@/pages/SimpleIngredientRecipes.vue'),
            name: 'simpleingredientrecipes'
          }, {
            path: 'orderprogress',
            component: () => import('@/pages/SimpleOrderProgress.vue'),
            name: 'simpleorderprogress'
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
