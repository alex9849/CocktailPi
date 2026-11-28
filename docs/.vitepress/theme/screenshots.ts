export interface Screenshot {
  /** file in /img/screenshots (preview) */
  file: string
  /** high resolution file in /img/screenshots/full, defaults to `file` */
  full?: string
  caption: string
}

const s = (file: string, caption: string, full?: string): Screenshot => ({ file, caption, full })

export const screenshots: Record<string, Screenshot[]> = {
  touch: [
    s('sv_recipes.png', 'Recipe overview'),
    s('order_dialog.png', 'Ordering a cocktail'),
    s('order_customizer.png', 'Customising an order'),
    s('order_production.png', 'Cocktail in production'),
    s('order_production_manual_interaction.png', 'Prompt to add an ingredient by hand'),
    s('sv_collections.png', 'Collections'),
    s('sv_pumpable_ingredients.png', 'Ingredients')
  ],
  admin: [
    s('recipes_desktop.png', 'Recipes'),
    s('recipe_details.png', 'Recipe details'),
    s('order_dialog_desktop.png', 'Order dialog'),
    s('management_pump.png', 'Pump management'),
    s('management_pump_setup.png', 'Pump setup assistant'),
    s('management_ingredients.png', 'Ingredients'),
    s('management_glass.png', 'Glasses'),
    s('management_gpio.png', 'GPIO & I²C expanders'),
    s('management_system.png', 'System settings'),
    s('management_user.png', 'User management'),
    s('desktop_login.png', 'Login', 'desktop_login.jpg')
  ],
  highlights: [
    s('sv_recipes.png', 'Touchscreen: recipe overview'),
    s('order_customizer.png', 'Touchscreen: customise your order'),
    s('recipes_desktop.png', 'Admin UI: recipes'),
    s('management_pump_setup.png', 'Admin UI: pump setup assistant')
  ]
}
