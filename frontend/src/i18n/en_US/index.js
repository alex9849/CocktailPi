export default {
  errors: {
    field_required: 'Required',
    not_valid_url: 'Not a valid URL',
    min_letters: 'Min {nr} letters',
    max_letters: 'Max {nr} letters',
    min_metric: 'Min {nr} {metric}',
    max_metric: 'Max {nr} {metric}',
    positive: 'Must be positive'
  },
  header: {
    machine_name: 'CocktailPi',
    profile: {
      profile_btn_label: 'Profile',
      reload_btn_label: 'Reload',
      switch_user_btn_label: 'Switch User',
      logback_btn_label: 'Logback',
      logout_btn_label: 'Logout'
    },
    event_mode_chip: 'Event mode: {name}',
    event_mode_tooltip: 'Event mode "{name}": only admins see all recipes. Click to change.'
  },
  simple_header: {
    machine_name: 'CocktailPi',
    leave_sv_btn_label: 'Leave simple-view',
    go_to_cocktail_progress_btn_label: 'Go to details >>',
    switch_user_btn_label: 'Switch User',
    logback_btn_label: 'Logback',
    leave_sv_dialog: {
      headline: 'Leave simple view?',
      yes_btn_label: 'Yes',
      no_btn_label: 'No'
    },
    options_btn_label: 'Options'
  },
  simple_footer: {
    collections_btn_label: 'Collections',
    recipes_btn_label: 'Recipes',
    ingredients_btn_label: 'Ingredients'
  },
  common: {
    pump_fallback_name: 'Pump #{id}',
    close: 'Close',
    ok: 'OK',
    save: 'Save',
    abort: 'Abort',
    delete: 'Delete',
    unknown: 'Unknown',
    in_use: '(In use)',
    optional: 'Optional',
    pi4j_pins_link: 'Pi4J - Understanding the pins'
  },
  layout: {
    full_layout: {
      sidebar: {
        me: {
          label: 'Me',
          dashboard: 'Dashboard',
          simple_view: 'Simple view',
          bar: 'Bar',
          shopping_advisor: 'Shopping advisor',
          collections: 'Collections',
          my_recipes: 'My recipes',
          order_history: 'Order history'
        },
        cocktails: {
          label: 'Cocktails',
          category_all: 'All',
          ingredients: 'Ingredients'
        },
        administration: {
          label: 'Administration',
          user_mgmt: 'Users',
          ingredient_mgmt: 'Ingredients',
          category_mgmt: 'Categories',
          gpio_mgmt: 'GPIO',
          pump_mgmt: 'Pumps',
          glass_mgmt: 'Glasses',
          event_mgmt: 'Events',
          system_mgmt: 'System',
          import_export: 'Transfer'
        }
      },
      donate_btn_label: 'Donate',
      menu_btn_label: 'Menu'
    }
  },
  page: {
    order_statistics: {
      headline: 'Statistics',
      last_days: '{nr} days',
      custom_range: 'Custom',
      dispensed_headline: 'Dispensed ingredients',
      top_recipes_headline: 'Most ordered',
      no_orders: 'No orders in this period'
    },
    order_history: {
      headline: 'Order history',
      tab_history: 'History',
      count: '{n} order | {n} orders',
      refresh_btn_label: 'Refresh',
      repeat_btn_label: 'Repeat',
      no_orders: 'No orders yet',
      deleted_user: 'Deleted user',
      boost: 'Boost {nr}%',
      state: {
        finished: 'Finished',
        cancelled: 'Cancelled',
        error: 'Failed'
      }
    },
    login: {
      demo_hint: 'Demo login: {username} / {password}',
      demo_hint_password_only: 'Demo password: {password}',
      login_btn_label: 'Login',
      headline: 'Login',
      password_field_label: 'Password',
      username_field_label: 'Username',
      remember_me_label: 'Remember me',
      notifications: {
        switched_to_user: 'Switched to user: {username}',
        switched_back_to_user: 'Switched back to user: {username}'
      },
      errors: {
        credentials_invalid: 'Username or password wrong!',
        server_unreachable: 'Couldn\'t contact server!'
      },
      server_address_label: 'Server address'
    },
    bar: {
      headline: 'Ingredients owned',
      add_btn_label: 'Add ingredient',
      refresh_btn_label: 'Refresh',
      owned_table: {
        nr_ingredients_owned: '{nrIngredients} ingredient(s) in total',
        no_data_msg: 'No ingredients added',
        columns: {
          ingredient: 'Ingredient',
          alc_content: 'Alcohol content',
          actions: 'Actions'
        },
        delete_btn_tooltip: 'Delete'
      },
      add_dialog: {
        headline: 'Add Ingredient',
        ingredient_selector_label: 'Ingredient',
        abort_btn_label: 'Abort',
        save_btn_label: 'Save',
        required_error: 'Required'
      },
      notifications: {
        ingredient_added: 'Ingredient added successfully',
        ingredient_removed: 'Ingredient removed successfully'
      }
    },
    403: {
      go_home_btn_label: 'Go Home',
      message: "You don't have permission to see this page."
    },
    404: {
      go_home_btn_label: 'Go Home',
      message: 'Oops. Nothing here...'
    },
    shopping_advisor: {
      headline: 'Shopping advisor',
      mode_shopping: 'What should I buy?',
      mode_shopping_short: 'Buy',
      mode_pumps: 'What should I connect?',
      mode_pumps_short: 'Connect',
      mode_analysis: 'What do my recipes need?',
      mode_analysis_short: 'Recipes',
      no_recipes: 'There are no recipes yet.',
      empty_scope: 'This collection or category contains no recipes.',
      show_all: 'Show all {nr}',
      optimal: 'Best possible combination',
      example: 'e.g. {item}',
      undo: 'Undo',
      group: 'Group',
      pumpable: 'Pumpable',
      by_hand: 'Added by hand',
      status: {
        on_pump: 'On pump',
        in_bar: 'In bar',
        missing: 'Missing'
      },
      scope: {
        label: 'Recipes',
        all: 'All recipes',
        collection: 'Collections',
        category: 'Categories'
      },
      shopping: {
        count_label: 'Ingredients to buy',
        title: 'With these {count} ingredients you can make {gain} more recipe | With these {count} ingredients you can make {gain} more recipes',
        title_one: 'With this ingredient you can make {gain} more recipe | With this ingredient you can make {gain} more recipes',
        unused: 'Only {nr} ingredient makes a difference. | Only {nr} ingredients make a difference.',
        nothing_to_buy: 'Nothing to buy for these recipes.',
        unlocks: 'Unlocks {nr} recipe | Unlocks {nr} recipes',
        unlocks_after: 'After {steps}, additionally unlocks {nr} recipe | After {steps}, additionally unlocks {nr} recipes',
        together: 'Only helps together',
        add_to_bar: 'Add to my bar',
        added: '{name} added to your bar',
        exclude: 'Exclude',
        excluded: 'Excluded:',
        almost_headline: 'Missing just one ingredient',
        completes: 'completes {nr} | completes {nr}'
      },
      pumps: {
        free_label: 'Pumps to fill ({free} of {total} free)',
        only_owned_label: 'Only ingredients in my bar',
        all_in_use: 'All {total} pumps are in use. | All {total} pumps are in use.',
        pump_mgmt_btn: 'Pumps',
        title: 'Connect these {count} ingredients and {gain} more recipe runs fully automatically | Connect these {count} ingredients and {gain} more recipes run fully automatically',
        title_one: 'Connect this ingredient and {gain} more recipe runs fully automatically | Connect this ingredient and {gain} more recipes run fully automatically',
        new_suffix: '{nr} of them wasn\'t possible before | {nr} of them weren\'t possible before',
        caption: '{after} of {total} recipes fully automatic (now {before})',
        nothing: 'No ingredient makes another recipe possible.',
        nothing_owned: 'No ingredient from your bar makes another recipe possible.',
        free_pump: 'Free pump {nr}',
        automatic: 'makes {nr} recipe automatic | makes {nr} recipes automatic',
        automatic_new: 'makes {nr} recipe automatic ({new} new) | makes {nr} recipes automatic ({new} new)',
        source_buy: 'Buy',
        source_in_bar: 'From bar',
        connect_btn: 'Connect to pump',
        buying_no_better: 'Buying wouldn\'t do better here.',
        free_left: '{nr} pump stays free. | {nr} pumps stay free.',
        rule: 'Pumpable ingredients only count when they are on a pump.',
        recipes_headline: 'All recipes of the selection',
        newly_automatic: 'Become fully automatic',
        newly_possible: 'Possible for the first time',
        already_automatic: 'Already fully automatic',
        more_pumps: 'Need more pumps',
        unreachable: 'Need a hand-added ingredient you don\'t have',
        unreachable_owned: 'Need ingredients that aren\'t in your bar'
      },
      connect: {
        title: 'Connect {name}',
        save: 'Connect',
        abort: 'Cancel',
        pump: 'Free pump',
        buy_hint: 'Connect {name} once you\'ve bought it; the filling level stays 0 until then.',
        filling_label: 'Pump filling level in ml',
        filling_hint: 'Leave it at 0 if the bottle isn\'t connected yet; you can set it later on the pump.'
      },
      selection: {
        headline: 'Choose recipes',
        selected: '{selected} of {total} recipes selected',
        change: 'Change',
        search_label: 'Search',
        category_label: 'Category',
        collection_label: 'Collection',
        select_filtered: 'Select {nr} shown',
        deselect_filtered: 'Deselect shown'
      },
      analysis: {
        empty: 'Select recipes to see what they need.',
        title: '{missing} of {total} recipes can\'t be made yet',
        title_all: 'All {total} recipes can be made',
        caption: '{automatic} automatically · {withBar} with your bar',
        missing: 'Missing: {ingredients}',
        makeable_headline: 'Makeable recipes',
        recipes_automatic: 'Makeable automatically',
        recipes_with_bar: 'Makeable with your bar',
        ingredients_headline: 'Ingredients',
        filter_all: 'All',
        filter_missing: 'Missing',
        filter_available: 'Available',
        used_in: 'Used in {nr} recipe | Used in {nr} recipes',
        pumps_line: 'Fully automatic: {pumps} pump | Fully automatic: {pumps} pumps',
        pumps_caption: 'for {recipes} recipes · {connected} connected · you have {total}',
        pumps_none_automatable: 'None of these recipes can be made fully automatically.'
      }
    },
    collections: {
      headline: 'My collections',
      add_btn_label: 'Create collection',
      refresh_btn_label: 'Refresh',
      no_collections_msg: 'No collections found!',
      create_dialog: {
        headline: 'Create collection',
        name_field_label: 'Name',
        abort_btn_label: 'Abort',
        create_btn_label: 'Create'
      },
      default_description: 'My cool collection'
    },
    recipes: {
      my_recipes_headline: 'My recipes',
      all_recipes_headline: 'Public recipes',
      create_recipe_btn_label: 'Create recipe',
      refresh_btn_label: 'Refresh'
    },
    ingredient_recipes: {
      headline: 'Pumpable ingredients',
      no_ingredients_available: 'No ingredients assigned to pumps!',
      recipe: {
        ml_left: '{nr} ml left',
        alc_content: '{nr}% alcohol'
      }
    },
    user_mgmt: {
      headline: 'User Management',
      default_user_off_note: 'Autologin will be turned off',
      create_user_btn_label: 'Create user',
      login_with_password_only_label: 'Login with password only',
      refresh_users_btn_label: 'Refresh',
      edit_user_btn_tooltip: 'Edit',
      delete_user_btn_tooltip: 'Delete',
      user_table: {
        nr_users: '{nr} user(s) in total',
        columns: {
          username: 'Username',
          active: 'Active',
          role: 'Role',
          default_user_local: 'Autologin (local)',
          default_user_remote: 'Autologin (remote)',
          actions: 'Actions'
        }
      },
      delete_dialog: {
        headline: 'The following user will be deleted:'
      }
    },
    ingredient_mgmt: {
      headline: 'Ingredient Management',
      help_dialog: {
        ingredients: {
          headline: 'Ingredients:',
          text: 'Ingredients are concrete ingredients that can be directly added to a glass and can be bought from the ' +
            'supermarket. Ingredients can usually be assigned to a pump. '
        },
        groups: {
          headline: 'Ingredient groups:',
          text: ' Ingredient groups are groups that consist of multiple "child ingredients" or other ingredient groups. ' +
            'Recipes can contain ingredient groups. Before ordering such an recipe, the user has to replace that ' +
            'ingredient group with an ingredient that belongs to that group. The software automatically does that ' +
            'for the user, if such an ingredient was assigned to a pump or is marked as being in the \'Bar\'. ' +
            'Ingredients on pumps get preferred.\n' +
            '\n' +
            'Example: You have a specific ingredient called \'Whisky 08/15\'. This whisky is categorized under the ' +
            'ingredient group \'Bourbon\'. The group \'Bourbon\', in turn, falls under the broader category ' +
            '\'Whisky\'. There is an additional child ingredient group related to \'Whisky\' known as \'Scotch\'.\n' +
            '\n' +
            'You\'ve included \'Whisky 08/15\' in your bar\'s inventory. Due to the hierarchical structure, ' +
            'CocktailPi now recognizes that \'Whisky 08/15\' can be utilized not only in recipes that ' +
            'specifically require this ingredient, but also in various recipes that call for any type of \'Bourbon\' ' +
            'or \'Whisky\'. However, it\'s important to note that \'Whisky 08/15\' cannot substitute for recipes that ' +
            'specifically demand \'Scotch\' or other distinct ingredients. '
        },
        restriction_levels: {
          headline: 'Restriction levels:',
          text: 'Restriction levels work like clearances and decide which ingredients a user may use. Ingredients on the level "Public" are available to everyone. An ingredient on a higher level is only available to the users of that level or a higher one: a higher level is more restricted. Users on "Public" may only use the public ingredients, users on "Full access" and admins may use everything. Recipes with an unavailable ingredient are hidden.'
        },
        close_btn_label: 'Close'
      },
      restriction_levels: {
        headline: 'Restriction levels'
      },
      ingredient_groups: {
        headline: 'Ingredient groups',
        create_btn_label: 'Create group',
        refresh_btn_label: 'Refresh',
        group_table: {
          search_field_label: 'Search',
          columns: {
            group: 'Group',
            alc_content: 'Alcohol content',
            parent_group: 'Parent group',
            actions: 'Actions'
          },
          edit_btn_tooltip: 'Edit',
          delete_btn_tooltip: 'Delete'
        }
      },
      ingredients: {
        headline: 'Ingredients',
        create_btn_label: 'Create ingredient',
        refresh_btn_label: 'Refresh',
        ingredient_table: {
          search_field_label: 'Search',
          columns: {
            ingredient: 'Ingredient',
            type: 'Type',
            alc_content: 'Alcohol content',
            bottle_size: 'Bottle size',
            bottle_price: 'Bottle price',
            unit: 'Unit',
            pump_time_multiplier: 'Pump time multiplier',
            parent_group: 'Parent Group',
            actions: 'Actions'
          },
          edit_btn_tooltip: 'Edit',
          delete_btn_tooltip: 'Delete'
        }
      }
    },
    category_mgmt: {
      headline: 'Category Management',
      create_btn_label: 'Create category',
      refresh_btn_label: 'Refresh',
      no_data_msg: 'No categories found!',
      delete_dialog: {
        headline: 'The following categorie(s) will be deleted:',
        ok_btn_label: 'Delete',
        abort_btn_label: 'Abort'
      },
      category_table: {
        columns: {
          category: 'Category',
          actions: 'Actions'
        },
        edit_btn_tooltip: 'Edit',
        delete_btn_tooltip: 'Delete',
        nr_categories: '{nr} categorie(s) in total'
      },
      notifications: {
        category_updated: 'Category updated successfully',
        category_created: 'Category created successfully',
        category_deleted: 'Category deleted successfully'
      },
      create_dialog: {
        headline_edit: 'Edit category',
        headline_create: 'Create category',
        name_field_label: 'Name',
        save_btn_label: 'Save',
        abort_btn_label: 'Abort'
      }
    },
    gpio_mgmt: {
      headline: 'GPIO Management',
      status_box: {
        headline: 'Status',
        pin_box: {
          headline: 'Pin usage',
          pin_usage: 'Pin usage:',
          gpio_boards: 'GPIO boards:'
        },
        i2c_box: {
          headline: 'I2C',
          configure_btn_label: 'Configure',
          status: 'Status:',
          sda_pin: 'SDA-Pin:',
          scl_pin: 'SCL-Pin:'
        }
      },
      local_gpio_box: {
        headline: 'Local GPIOs:',
        no_boards_found: 'No boards found!'
      },
      i2c_expander_box: {
        add_btn_label: 'Add',
        headline: 'I2C GPIO Expanders:',
        i2c_disabled: 'I2C disabled!',
        no_expanders_found: 'No expanders found!'
      },
      delete_dialog: {
        headline: 'Delete {boardName}?',
        ok_btn_label: 'Delete',
        abort_btn_label: 'Abort'
      }
    },
    glass_mgmt: {
      headline: 'Glass Management',
      add_glass_btn_label: 'Create glass',
      refresh_btn_label: 'Refresh',
      glass_table: {
        columns: {
          name: 'Name',
          size: 'Size',
          empty_weight: 'Empty weight',
          default: 'Default',
          for_single_ingredients: 'For single ingredients',
          actions: 'Actions'
        },
        edit_btn_tooltip: 'Edit',
        delete_btn_tooltip: 'Delete',
        nr_glasses: '{nr} glasses in total'
      },
      notifications: {
        glass_updated: 'Glass updated successfully',
        glass_created: 'Glass created successfully'
      },
      edit_dialog: {
        headline_create: 'Create glass',
        headline_edit: 'Edit glass'
      },
      help_dialog: {
        headline: 'Glasses:',
        text: 'Different types of cocktails are typically served in various glass styles, each with its unique size. ' +
          'When placing a cocktail order, you have two options: you can either specify the desired liquid quantity ' +
          'for the machine to dispense or choose a specific glass type. If you opt for the latter, the machine will ' +
          'automatically dispense an amount of liquid that matches the selected glass\'s volume.\n\n' +
          'The liquid quantity that the machine should produce is always chosen by the ordering user. ' +
          'However, it is possible to assign each recipe a glass that is selected by default.\n\n' +
          'If no default glass has been selected for a particular recipe, the software will automatically default to ' +
          'using the predefined "default" glass.\n\n' +
          'It is possible to dispense single ingredients. The default glass for these orders can also be selected ' +
          'here using the "Use for single ingredients"-property.'
      },
      delete_dialog: {
        headline: 'Delete glass?'
      }
    },
    event_mgmt: {
      headline: 'Event Management',
      add_btn_label: 'Add action',
      refresh_btn_label: 'Refresh',
      delete_btn_label: 'Delete selected actions',
      action_table: {
        columns: {
          trigger: 'Trigger',
          description: 'Description',
          comment: 'Comment',
          groups: 'Execution-groups',
          status: 'Status',
          actions: 'Actions'
        },
        view_logs_btn_tooltip: 'View logs',
        edit_btn_tooltip: 'Edit',
        start_btn_tooltip: 'Start',
        delete_btn_tooltip: 'Delete',
        state_running: 'Running',
        state_stopped: 'Stopped',
        state_error: 'Error',
        kill_btn_label: 'Kill process'
      },
      delete_dialog: {
        headline: 'Delete Actions?'
      },
      edit_dialog: {
        headline_create: 'Create new action',
        headline_edit: 'Edit action'
      },
      notifications: {
        action_created: 'Action created successfully!',
        action_updated: 'Action updated successfully!'
      }
    },
    system_mgmt: {
      general_btn_label: 'General',
      network_btn_label: 'Network',
      recipes_btn_label: 'Recipes',
      system: {
        headline: 'System Management',
        shutdown_btn_label: 'Shutdown system',
        reverse_proxy_headline: 'Reverse proxy',
        reverse_proxy_label: 'Behind a reverse proxy',
        reverse_proxy_hint: 'Takes the client address from the X-Forwarded-For header to tell this device from remote devices (autologin). Only turn on if remote devices can reach CocktailPi through the proxy only.',
        shutdown_dialog: {
          headline: 'Shut down?',
          reboot_btn_label: 'Reboot',
          shutdown_btn_label: 'Shutdown',
          abort_btn_label: 'Abort'
        }
      },
      wifi: {
        headline: 'WiFi'
      },
      default_filter: {
        headline: 'Default filter',
        enable_btn_label: 'Enable',
        save_btn_label: 'Save',
        notifications: {
          settings_updated: 'Settings updated!'
        }
      },
      appearance: {
        headline: 'Appearance'
      },
      event_mode: {
        headline: 'Event mode',
        description: 'The selected collection becomes the menu: everyone except admins only sees and orders its recipes. Collections and single ingredients are hidden, new recipes are added to the collection.',
        enable_btn_label: 'Enable',
        collection_label: 'Menu (collection)',
        no_collections: 'No collections yet',
        save_btn_label: 'Save',
        notifications: {
          settings_updated: 'Settings updated!'
        }
      }
    },
    load_cell_mgmt: {
      headline: 'Load cell',
      hardware_settings: {
        headline: 'Load cell settings',
        enable_btn_label: 'Enable load cell',
        clk_pin_label: 'CLK-Pin',
        dt_pin_label: 'DT-Pin',
        save_btn_label: 'Save',
        cocktail_production_label: 'Cocktail production',
        glass_detection_label: 'Check if glass placed in dispensing area',
        glass_matching_label: 'Use measured weight to detect glass type',
        save_and_return_btn_label: 'Save & Return',
        update_success_message: 'Loadcell updated'
      },
      calibration: {
        headline: 'Calibration',
        calibrated_batch_yes: 'Ok',
        calibrated_batch_no: 'Missing',
        next_btn_label: 'Next',
        zero_point: {
          headline: 'Zero-Point Calibration (No Weight)',
          text: 'Ensure the dispensing area is empty. Press the Next button to record the load cell\'s zero-point measurement.'
        },
        known_weight: {
          headline: 'Known Weights Calibration',
          text: 'Place a known weight on the dispensing area. Enter the weight value in grams using the input field. Press the Next button to record the load cell\'s response to the known weight.',
          ref_weight_field_label: 'Reference weight (in g)'
        },
        validation: {
          headline: 'Validation Test',
          text: 'Place a random weight on the dispensing area. Press the Measure button to read the load cell and compare the measured value with the actual weight.',
          measure_btn_label: 'Measure',
          measure_field_label: 'Measurement',
          finish_and_return_btn_label: 'Finish & Return',
          start_over_btn_label: 'Start over'
        }
      }
    },
    power_limit_mgmt: {
      headline: 'Power limit',
      hardware_settings: {
        headline: 'Power limit settings',
        enable_btn_label: 'Enable power limit',
        power_limit_label: 'Power limit (in mW)',
        save_btn_label: 'Save',
        save_and_return_btn_label: 'Save & Return',
        update_success_message: 'Power limit updated'
      }
    },
    simple_collections: {
      headline: 'Collections',
      no_collections_msg: 'No collections found!'
    },
    simple_recipes: {
      headline: 'Recipes',
      no_data_msg: 'No recipes found!'
    },
    simple_ingredient_recipes: {
      headline: 'Pumpable Ingredients',
      no_data_msg: 'No ingredients assigned to pumps!'
    },
    simple_collection: {
      headline: 'Collection: {name}',
      no_data_msg: 'No recipes found!'
    },
    simple_cocktail_progress: {
      no_cocktail_in_progress: 'No cocktail is being prepared currently!',
      back_btn_label: 'Back',
      cancel_btn_label: 'Cancel order'
    },
    recipe_details: {
      breadcrumb: 'Recipes',
      edit_btn_label: 'Edit',
      produce_btn_label: 'Make cocktail',
      delete_btn_label: 'Delete',
      glass_label: '({ml}ml) {glass}',
      no_alc_label: 'No alcohol',
      alc_label: '{val}% vol.',
      alc_label_range: '{min_val}-{max_val}% vol.',
      description_headline: 'Description',
      glass_headline: 'Glass',
      alcohol_headline: 'Alcohol content',
      ingredients_headline: 'Ingredients',
      category_headline: 'Categories',
      more_btn_label: 'More actions',
      recipe_id: 'Recipe ID {id}',
      owner: 'by {name} · updated {date}',
      collections_headline: 'Collections',
      status_on_pump: 'Ready',
      status_by_hand: 'Add {n} by hand',
      status_not_available: 'Can\'t be made right now',
      status_missing: 'Missing: {names}',
      ingredient_by_hand: 'Add by hand',
      ingredient_not_available: 'Not available',
      not_in_bar: 'not in the bar',
      notifications: {
        recipe_deleted: 'Recipe deleted successfully'
      },
      delete_dialog: {
        headline: 'Are you sure, that you want to delete this recipe?',
        yes_btn_label: 'Delete',
        abort_btn_label: 'Abort'
      }
    },
    recipe_edit: {
      headline_new: 'Add Recipe',
      headline_edit: 'Edit Recipe',
      form: {
        name: 'Name',
        categories: 'Categories',
        image: 'Image',
        remove_image: 'Remove existing image',
        desc: 'Description',
        default_glass: 'Default glass'
      },
      save_btn_label: 'Create',
      update_btn_label: 'Update',
      abort_btn_label: 'Abort'
    },
    user_editor: {
      limits: {
        title: 'Consumption limits',
        hint: 'Only listed liquids are limited. All other accessible ingredients remain unlimited.',
        ingredient: 'Ingredient or group',
        amount: 'Amount',
        period: 'Period',
        daily: 'Daily',
        weekly: 'Weekly',
        monthly: 'Monthly',
        add: 'Add limit',
        remove: 'Remove limit',
        load_error: 'Could not load ingredients.'
      },
      headline_edit: 'Edit user',
      headline_profile: 'My profile',
      headline_create: 'Create user',
      form: {
        columns: {
          username: 'Username',
          password: 'Password',
          role: 'Role',
          locked: 'Locked',
          restriction_level: 'Restriction level'
        },
        default_user: {
          checkbox_local: 'Autologin (local)',
          checkbox_remote: 'Autologin (remote)',
          idle_timeout_label: 'Back to {username} after inactivity',
          idle_timeout_off: 'Off',
          idle_timeout_minutes: '{minutes} min',
          admin_warning: 'Everyone who can open CocktailPi gets admin rights without a password, e.g. to change pumps, ingredients and recipes or to shut down the system.',
          super_admin_warning: 'Everyone who can open CocktailPi gets full control without a password, including GPIO, events (Python scripts) and updates.'
        },
        save_btn_label: 'Save',
        abort_btn_label: 'Abort',
        edit_btn_label: 'Edit',
        roles: {
          catalog: 'Catalog',
          user: 'User',
          recipe_creator: 'Recipe-Creator',
          pump_ingredient_editor: 'Pump-Ingredient-Editor',
          admin: 'Admin',
          super_admin: 'Super-Admin'
        }
      },
      notifications: {
        user_created: 'User created successfully',
        user_updated: 'User updated successfully',
        profile_updated: 'Profile updated'
      }
    },
    i2c_mgmt: {
      headline: 'I2C configuration',
      form: {
        enable_label: 'Enable I2C',
        sda_pin_label: 'SDA Pin',
        scl_pin_label: 'SCL Pin',
        save_btn_label: 'Save',
        abort_btn_label: 'Abort'
      },
      tutorial: 'When enabling I2C two GPIO-pins on the local board get used up for the SDA and SCL pin of the I2C-bus. ' +
        'Some boards provide more then one I2C bus. The CocktailPi software only supports one I2C bus a the time.\n' +
        'This supported bus is the device at ' +
        '<div class="q-badge flex inline items-center no-wrap q-badge--single-line q-badge--outline text-black" role="status">/sys/bus/i2c/devices/i2c-1</div> ' +
        'on the underlying linux filesystem.\n' +
        'On normal Raspberry PIs the pins used for SDA and SCL are on normally <b>2 for SDA</b> and <b>3 for SCL</b>\n' +
        '\n' +
        'If you can\'t see the pins that you want to use here, make sure that you don\'t have them assigned to something already.' +
        '<br><br>' +
        '<b>The fields for the SDA and SCL pin don\'t influence the selected bus.</b>',
      configuration_warning: '<b><u>WARNING!!!:</b></u> Enabling and disabling the I2C-bus will trigger unix commands that configure the I2C ' +
        'bus. Make sure that SDA and SCL are selected correctly. Otherwise it can happen, that pins are in use as normal pins and I2C pins at the same time. This will crash the application!'
    },
    pump_setup: {
      headline: 'Pump Setup Assistant ({pumpName})',
      delete_btn_label: 'Delete Pump',
      name: {
        handle: 'Handle',
        headline: 'How should your pump be called?',
        pump_identifier_label: 'Pump identifier'
      },
      hw_pins: {
        handle: 'Hardware pins',
        headline: 'Select the pins that control the pump'
      },
      calibration: {
        handle: 'Calibrate',
        headline: 'Calibrate your pump',
        tube_capacity_label: 'Tube capacity (in ml)',
        tube_capacity_desc: 'The tube capacity determines how much liquid is needed to fill the hose that connects ' +
          'the liquid container with the dispensing part of your cocktail machine. This metric is used to ' +
          'accurately fill your hoses with liquid before actually producing a new drink. ' +
          'It is also used to empty your hoses (pump the liquid back into the container) if the machine has not ' +
          'been used for a while.',
        power_consumption_label: 'Power consumption (in mW)',
        power_consumption_desc: 'How much power does this pump require? CocktailPi only runs as many pumps ' +
          'concurrently as the power supply can power at the same time. This parameter only has an effect if the \'Power limit\' feature has been enabled!',
        power_consumption_link_text: 'Setup power limit',
        motor_tester: {
          headline: 'Motor tester',
          disable_reason_parameter_missing: 'Required pump-config parameter missing!',
          stepper_desc: 'Here you can test your motor and calculate the number of steps the motor needs to make to pump one cl. ' +
            'You can run the tester in two modes: ' +
            '<ul>' +
            '<li><b>Liquid:</b> Tell the motor how much liquid it should pump.</li>' +
            '<li><b>Steps:</b> Tell the motor how many steps it should take.</li>' +
            '</ul>' +
            'The tester is used to check and fine-tune your configuration.<br> ' +
            'You can also let the tester calculate the number of steps that the motor must make to pump one cl. ' +
            'For this, you have to measure the amount of liquid (in ml) that the pump pumped during your test. ' +
            'You can use a scale for that. Also make sure that your hoses are filled with liquid, as the tester ' +
            'does not take empty hoses or air bubbles into account! Afterwards a box will open, where you can enter your measurements. ' +
            'The tester will then correct the configuration according to your measurements.',
          dc_desc: 'Here you can test your motor and calculate the time it takes the motor to pump one cl.' +
            'You can run the tester in two modes:' +
            '<ul>\n' +
            '  <li><b>Liquid:</b> Tell the motor how much liquid it should pump.</li>' +
            '  <li><b>Time:</b> Tell the motor how long it should run.</li>' +
            '</ul>\n' +
            'The tester is used to check and fine-tune your configuration.<br>' +
            'You can also let the tester calculate the amount of time that the motor must run to pump one cl. ' +
            'For this, you have to measure the amount of liquid (in ml) that the pump pumped during your test. ' +
            'You can use a scale for that. Also make sure that your hoses are filled with liquid, as the tester ' +
            'does not take empty hoses or air bubbles into account! Afterwards a box will open, where you can enter your measurements. ' +
            'The tester will then correct the configuration according to your measurements!',
          valve_desc: 'Here you can test your valve and load cell. Note that the amount of liquid pumped is measured by the load cell. This means that only liquid that has been poured into the glass counts towards the amount dispensed. Unlike stepper or DC pumps, liquid that remains in the tubing isn’t counted.'
        }
      },
      state: {
        handle: 'State',
        headline: 'Pump state',
        pumped_up_label: 'Pumped up',
        pumped_up_desc: 'The "Pumped up"-field holds the information about the filling state of the hoses of a pump. ' +
          'If the hoses are not filled with liquid, the machine will fill them before producing a cocktail. ' +
          'This field is also used to find out from whose pumps the liquid should be pumped back into the ' +
          'container, if the machine is not used for a certain time.',
        filling_level_label: 'Current filling level',
        filling_level_desc: 'The current filling level of the container that is connected to the pump. ' +
          'This field is used to check if there is still enough liquid left ' +
          'to produce a cocktail of a certain size.',
        ingredient_label: 'Current ingredient',
        ingredient_desc: 'Optional: The ingredient that is currently connected to the pump.'
      },
      caption_complete: 'Complete',
      caption_optional: 'Optional',
      continue_step_btn_label: 'Continue',
      go_back_step_btn_label: 'Back',
      finish_setup_btn_label: 'Finish',
      delete_dialog: {
        headline: 'Delete {name}?',
        yes_btn_label: 'Delete'
      },
      notifications: {
        pump_deleted: '{name} deleted!'
      }
    },
    collection: {
      modify_recipes: 'Modify recipes',
      stop_modify_recipes: 'Stop modifying recipes',
      delete: 'Delete collection',
      add_recipe: 'Add recipe',
      delete_dialog: {
        ok_btn_label: 'Delete',
        headline: 'Delete collection \'{name}\'?'
      },
      form: {
        name: 'Name',
        image: 'Image',
        remove_img: 'Remove existing image',
        desc: 'Description',
        edit_btn_label: 'Edit',
        save_btn_label: 'Save',
        abort_btn_label: 'Abort'
      },
      notifications: {
        recipe_added: 'Recipe added successfully',
        recipe_removed: 'Recipe removed successfully',
        collection_updated: 'Collection updated successfully'
      },
      breadcrumb: 'Collections'
    },
    transfer: {
      headline: 'Transfer',
      export_btn_label: 'Export',
      import_btn_label: 'Import',
      backup_btn_label: 'Backup',
      backup: {
        download: {
          headline: 'Download backup',
          text: 'A complete copy of this machine: recipes, ingredients, pumps, settings and users (passwords only encrypted). Keep it to go back to this state later or to move CocktailPi to a new SD card.',
          btn_label: 'Download'
        },
        restore: {
          headline: 'Restore backup',
          text: 'Replaces the current database with the backup, including all users. CocktailPi then restarts and you log in with an account from the backup.',
          btn_label: 'Choose backup file',
          uploading: 'Uploading… {percent} %',
          last_restore_failed: 'The last restore ({date}) failed. The previous data was kept.'
        },
        restored_notification: 'Backup restored. Log in with an account from the backup.',
        restore_dialog: {
          headline: 'Restore backup?',
          created: 'Created {date}',
          recipes: '{n} recipe | {n} recipes',
          ingredients: '{n} ingredient | {n} ingredients',
          pumps: '{n} pump | {n} pumps',
          users: '{n} user | {n} users',
          warning: 'Replaces all data on this machine, including users. You\'ll log in again.',
          abort_btn_label: 'Cancel',
          restore_btn_label: 'Restore'
        },
        restarting: {
          headline: 'Restoring…',
          text: 'CocktailPi is restarting. This takes about a minute.'
        }
      },
      import: {
        stepper: {
          select_file: {
            label: 'Select file',
            select_file_btn_label: 'Select import file (.zip)',
            upload_btn_label: 'Upload'
          },
          import_selection: {
            label: 'Import selection',
            recipes: {
              headline: 'Recipes',
              selection_all: 'Import all',
              selection_selected: 'Import selected',
              selection_none: 'Import none'
            },
            collections: {
              headline: 'Collections',
              selection_all: 'Import all',
              selection_selected: 'Import selected',
              selection_none: 'Import none'
            },
            glasses: {
              headline: 'Glasses',
              selection_all: 'Import all',
              selection_none: 'Import none'
            },
            categories: {
              headline: 'Categories',
              selection_all: 'Import all',
              selection_none: 'Import none'
            },
            duplicates: {
              headline: 'Duplicate strategy',
              overwrite: 'Overwrite',
              skip: 'Skip',
              keep: 'Keep both'
            },
            start_import_btn_label: 'Start import',
            error_upload_file_first: 'Please upload an import file first.'
          },
          complete: {
            label: 'Done',
            successful: 'Import successful'
          }
        }
      },
      export: {
        recipes: {
          export_all: 'Export all recipes',
          export_selection: 'Export selected recipes',
          export_none: 'Export no recipes'
        },
        collections: {
          export_all: 'Export all collections',
          export_selection: 'Export selected collections',
          export_none: 'Export no collections'
        },
        download_btn_label: 'Download export'
      }
    },
    dashboard: {
      quotes: {
        q1: 'What a wonderful day for a cocktail!',
        q2: 'Let the evening beGIN...',
        q3: 'Keep calm and drink a cocktail!',
        q4: 'There’s always time for a cocktail!',
        q5: 'I’ll drink to that!',
        q6: 'Trust me, you can dance!',
        q7: 'Civilization begins with distillation.',
        q8: 'Every good story starts with whisky.',
        q9: 'A cocktail done right is like a meal in itself.',
        q10: 'Sip happens! Time to drink-tail.',
        q11: 'Shake it ’til you make it!',
        q12: 'When life throws lemons, catch them and make a cocktail.',
        q13: 'Shaken, not stirred.',
        q14: 'It’s cocktail o’clock.',
        q15: 'On cloud wine!',
        q16: 'Sip back and relax.'
      }
    },
    gpio_expander_edit: {
      headline_add: 'Add I2C GPIO expander',
      headline_edit: 'Edit I2C GPIO expander',
      board_name_label: 'Board name',
      board_type_label: 'Select board type',
      devices_headline: 'Reachable I2C devices / address',
      recheck_btn_label: 'Check again',
      probing: 'Probing addresses...',
      address: 'Address {dec} (0x{hex})',
      in_use_by: 'In use by {name}',
      no_devices: 'No devices connected to the I2C bus!'
    }
  },
  component: {
    recipe_collections_btn: {
      save: 'Save',
      saved: 'Saved',
      new_collection: 'New collection'
    },
    show_img_dialog: {
      close_btn_label: 'Close'
    },
    simple_recipe_card: {
      no_alc: 'No Alc.',
      percent_alc: '{percent}% Alc.',
      percent_range_alc: '{min} - {max}% Alc.'
    },
    simple_recipes_filter_drawer: {
      headline: 'Filter',
      open_btn_label: 'Filter',
      name_field_label: 'Name',
      contains_ingredients_field_label: 'Contains ingredients',
      order_by_selector_label: 'Order by',
      fabricable_box: {
        headline: 'Fabricable:',
        show_all: 'Show all',
        show_all_desc: 'Shows all recipes',
        fabricable_owned: 'Fabricable with owned ingredients',
        fabricable_owned_desc: 'Only shows recipes that can be produced with owned ingredients',
        fabricable_auto: 'Fabricable fully automatic',
        fabricable_auto_desc: 'Only shows recipes that can be produced fully automatic'
      },
      search_btn_label: 'Search',
      reset_btn_label: 'Reset'
    },
    simple_collection_card: {
      name: '{name}',
      nr_cocktails: '{nr} cocktail(s)',
      desc: '{desc}',
      owner: 'by {owner}'
    },
    recipe_search_list: {
      loading: 'Loading...'
    },
    recipe_list: {
      no_recipes_found: 'No recipes found!'
    },
    recipe_search_filter_card: {
      headline: 'Search-options',
      expert_search_label: 'Expert-search',
      cocktail_name_field_label: 'Search',
      fabricable_box: {
        headline: 'Fabricable:',
        show_all: 'Show all',
        fabricable_owned: 'Fabricable with owned ingredients',
        fabricable_auto: 'Fabricable fully automatic'
      },
      contains_ingredient_field_label: 'Contains ingredients',
      order_by_selector_label: 'Order by',
      reset_btn_label: 'Reset filters'
    },
    recipe_card: {
      owner_name: 'by {name}',
      ingredient_add_manually_tooltip: 'add manually',
      ingredient_not_owned_tooltip: 'not owned',
      no_alc: 'No Alc.',
      percent_alc: '{percent}% Alc.',
      percent_range_alc: '{min} - {max}% Alc.'
    },
    ingredient_list: {
      headline: 'Production-Steps',
      no_steps_added: 'No Production-Steps added!',
      alc_content: '{nr}% alcohol content',
      alc_content_range: '{min} - {max}% alcohol content',
      manual_instruction: 'Manual instruction:',
      tag_boostable: 'Boostable',
      tag_unscaled: 'Unscaled',
      edit_dialog: {
        edit_headline: 'Edit Production-Step',
        add_headline: 'Add Production-Step',
        save_btn_label: 'Save',
        abort_btn_label: 'Abort'
      }
    },
    prod_step_editor: {
      tab_ingredient: 'Ingredient',
      tab_instruction: 'Instruction'
    },
    prod_step_editor_ingredient: {
      amount: 'Amount',
      amount_in: 'Amount (in {metric})',
      scale_label: 'Scale with volume',
      boostable_label: 'Boostable'
    },
    prod_step_editor_instruction: {
      instruction_label: 'Instruction'
    },
    ingredient_selector: {
      default_label: 'Ingredient',
      alc_content: '{nr}% alcohol content',
      alc_content_range: '{min} - {max}% alcohol content'
    },
    make_cocktail_dialog: {
      previous_cocktail_finishing_msg: 'The previous cocktail is still finishing. Please try again in a few seconds.',
      headline: 'Order Cocktail',
      order_btn_label: 'Make cocktail · {nr} ml',
      price_value: 'Costs: {price}',
      close_btn_label: 'Close',
      ingredients_headline: 'Ingredients',
      refill_btn_label: 'Refill',
      ingredient: {
        missing: '{nr} {unit} missing',
        choose: 'Choose {name}',
        change: 'Change {name}',
        by_hand: 'Add by hand',
        by_hand_not_in_bar: 'Add by hand · not in the bar'
      },
      group_option: {
        on_pump: 'Automatically addable',
        in_bar: 'in bar',
        not_in_bar: 'not in bar'
      },
      blocked: {
        cocktail_running: 'A cocktail is being made right now',
        pumps_running: 'Pumps are running (cleaning or pumping up)',
        choose_ingredient: 'Choose the marked ingredient',
        not_enough_liquid: 'Not enough liquid left in a pump',
        no_glass: 'Place a glass in the dispensing area'
      }
    },
    make_cocktail_amount_to_produce: {
      glass_selector_label: 'Glass',
      badge_auto_detected: 'Auto detected',
      badge_recipe_default: 'Recipe default',
      badge_global_default: 'Global default',
      amount_to_produce_label: 'Amount to produce'
    },
    pump_status: {
      headline: 'Status',
      configure_btn: 'Configure',
      pumps: {
        headline: 'Pumps',
        pumps_installed: 'Pumps installed:',
        ingredients_installed: 'Ingredients installed:'
      },
      reverse_pumping: {
        headline: 'Reverse pumping',
        status: 'Status:',
        status_enabled: 'Enabled',
        status_disabled: 'Disabled',
        overshoot: 'Overshoot:',
        timer: 'Timer:',
        timer_no_timer_label: 'Never',
        overshoot_no_overshoot_label: 'No'
      },
      load_cell: {
        headline: 'Load cell',
        status: 'Status:',
        status_enabled: 'Enabled',
        status_disabled: 'Disabled',
        calibrated: 'Calibrated:',
        calibrated_yes: 'Yes',
        calibrated_no: 'No',
        check_glass_placed: 'Glass detection:',
        check_glass_placed_yes: 'Yes',
        check_glass_placed_no: 'No',
        match_glass: 'Glass matching:',
        match_glass_yes: 'Yes',
        match_glass_no: 'No'
      },
      power_limit: {
        headline: 'Power limit',
        status: 'Status:',
        status_enabled: 'Enabled',
        status_disabled: 'Disabled',
        limit_label: 'Limit:',
        limit_value: '{limit} mW'
      }
    },
    make_cocktail_customizer: {
      headline: 'Adjust',
      boost_label: 'Strength',
      boost_hint: 'More or less spirits, same amount in the glass',
      recipe_not_boostable: 'Recipe not boostable!',
      extra_label: 'Extra',
      extra_hint: 'Added at the end, on top of the amount',
      add_new_ingredient_btn_label: 'Add new ingredient',
      add_new_ingredient_headline: 'Add ingredient'
    },
    make_cocktail_pump_editor: {
      headline: 'Pumps',
      summary: '{ready} of {total} ready',
      needed_for_cocktail: 'Used for this cocktail',
      required_ingredient: 'Required ingredient',
      ingredient: 'Current Ingredient',
      filling_level: 'Level',
      pumped_up: 'Pumped Up',
      refill_btn_label: 'Fill',
      state_ready: 'Ready',
      state_incomplete: 'Incomplete'
    },
    pump_up_btn: {
      tooltip_up: 'Pump up',
      tooltip_back: 'Pump back'
    },
    pump_turn_on_btn: {
      tooltip_on: 'Turn on',
      tooltip_off: 'Turn off'
    },
    deleteWarning: {
      delete_btn_label: 'Delete',
      abort_btn_label: 'Abort',
      success_notification: 'Deleted successfully!',
      nothing_selected: 'Nothing selected!'
    },
    editDialog: {
      save_btn_label: 'Save',
      abort_btn_label: 'Abort'
    },
    ingredientGroupForm: {
      name: 'Name',
      parent_group: 'Parent group'
    },
    ingredient_group_mgmt: {
      create_btn_label: 'Create group',
      refresh_btn_label: 'Refresh',
      group_table: {
        search_field_label: 'Search',
        columns: {
          group: 'Group',
          alc_content: 'Alcohol content',
          parent_group: 'Parent group',
          actions: 'Actions'
        },
        edit_btn_tooltip: 'Edit',
        delete_btn_tooltip: 'Delete',
        delete_dialog: {
          headline: 'Delete group?',
          warning: 'This also removes the selected group from all associated recipes!'
        }
      },
      edit_headline: 'Edit group',
      create_headline: 'Create group',
      notifications: {
        group_created: 'Group created successfully',
        group_updated: 'Group updated successfully'
      }
    },
    ingredient_restriction_level_mgmt: {
      create_btn_label: 'Create level',
      refresh_btn_label: 'Refresh',
      level_table: {
        columns: {
          level: 'Level',
          name: 'Name',
          users: 'Users',
          ingredients: 'Ingredients',
          actions: 'Actions'
        },
        move_up_btn_tooltip: 'Move up',
        move_down_btn_tooltip: 'Move down',
        edit_btn_tooltip: 'Edit',
        delete_btn_tooltip: 'Delete',
        higher_is_more_restricted: 'A higher level is more restricted. Users may use the ingredients up to their level.'
      },
      create_headline: 'Create level',
      edit_headline: 'Edit level',
      delete_headline: 'Delete {name}?',
      public: 'Public',
      full_access: 'Full access',
      notifications: {
        level_created: 'Level created successfully',
        level_updated: 'Level updated successfully',
        level_deleted: 'Level deleted successfully'
      }
    },
    ingredient_mgmt: {
      create_btn_label: 'Create ingredient',
      refresh_btn_label: 'Refresh',
      ingredient_table: {
        search_field_label: 'Search',
        columns: {
          ingredient: 'Ingredient',
          type: 'Type',
          alc_content: 'Alcohol content',
          bottle_size: 'Bottle size',
          bottle_price: 'Bottle price',
          unit: 'Unit',
          pump_time_multiplier: 'Pump time multiplier',
          parent_group: 'Parent Group',
          has_image: 'Image',
          actions: 'Actions'
        },
        has_img_col: {
          no_label: 'No',
          yes_btn_label: 'Yes / Show'
        },
        edit_btn_tooltip: 'Edit',
        delete_btn_tooltip: 'Delete'
      },
      edit_dialog: {
        headline_create: 'Create ingredient',
        headline_edit: 'Edit ingredient'
      },
      delete_dialog: {
        headline: 'Delete Ingredient?',
        warning: 'This also removes the selected ingredient from all associated recipes!'
      },
      notifications: {
        ingredient_created: 'Ingredient created successfully',
        ingredient_updated: 'Ingredient updated successfully'
      }
    },
    ingredient_form: {
      restriction_level: 'Restriction level',
      name: 'Name',
      alc_content: 'Alcohol content',
      tab_automated: 'Automated',
      tab_manual: 'Manual',
      parent_group: 'Parent group',
      image: 'Image',
      remove_img: 'Remove existing image',
      bottle_size: 'Bottle size',
      bottle_price: 'Bottle price',
      pump_time_multiplier: 'Pump time multiplier',
      unit: 'Unit',
      units: {
        gram: 'gram (g)',
        milliliter: 'milliliter (ml)',
        piece: 'piece(s)',
        teaspoon: 'teaspoon(s)',
        tablespoon: 'tablespoon(s)'
      }
    },
    gpio_expander_expansion_item: {
      caption_local: 'Board: Local, Usage: {pinsUsed}/{pinsMax}',
      caption_i2c: 'Address: {addr}, Board: {board}, Usage: {pinsUsed}/{pinsMax}',
      i2c_backend_restarted: 'I2C backend restarted'
    },
    pump_mgmt: {
      headline: 'Pump Management',
      add_btn_label: 'Add',
      start_all_btn_label: 'Start all',
      stop_all_btn_label: 'Stop all',
      show_pump_details_btn_label: 'Show details',
      hide_pump_details_btn_label: 'Hide details',
      no_pumps_found: 'No pumps found!',
      notifications: {
        all_stopped: 'All pumps stopped!',
        all_started: 'All pumps started!'
      }
    },
    pump_setup_type_selector: {
      headline: 'What type of pump do you want to add?',
      dc_pump: 'DC Pump',
      valve: 'Valve',
      stepper_pump: 'Stepper Pump'
    },
    pump_card: {
      dc_pump: 'DC Pump',
      stepper_pump: 'Stepper Pump',
      valve: 'Valve',
      option_missing: '-- missing --',
      load_cell_not_calibrated: '-- not calibrated --',
      no_ingredient_placeholder: 'None',
      fallack_name: 'Pump #{id}',
      attr: {
        ingredient: 'Ingredient',
        filling_level: 'Filling level',
        time_per_cl: 'Time per Cl',
        enable_pin: 'Enable pin',
        running_state: 'Running state',
        tube_capacity: 'Tube capacity',
        steps_per_cl: 'Steps per Cl',
        acceleration: 'Acceleration',
        max_steps_per_second: 'Max steps per second',
        step_pin: 'Step pin',
        load_cell: 'Load cell',
        power_limit: 'Power consumption',
        power_limit_text: '{limit} mW'
      },
      pumpStates: {
        ready: 'Ready',
        incomplete: 'Incomplete',
        running: 'Running...',
        suspended: 'Suspended'
      },
      pumpUpStates: {
        pumped_up: 'Pumped Up',
        pumped_down: 'Pumped Down'
      },
      notifications: {
        pump_started: '{name} started!',
        pump_stopped: '{name} stopped!'
      }
    },
    reverse_pump_settings: {
      headline: 'Reverse pumping',
      form: {
        timer_options: {
          in_minutes: '{nr} Minutes',
          never: 'Never'
        },
        enable_label: 'Enable reverse pumping',
        vd_pin_headline: 'Voltage director pin',
        vd_pin_label: 'Director-Pin',
        forward_state_high_label: 'Forward state',
        overshoot_label: 'Overshoot',
        overshoot_hint: 'How strongly should number of ml be overshoot on pump back?',
        auto_pump_back_timer_label: 'Inactive time till automatic pump back',
        save_btn_label: 'Save & Return',
        forward_state: {
          high: 'High',
          low: 'Low'
        }
      },
      notifications: {
        updated: 'Settings updated!'
      }
    },
    pump_tester: {
      unknown_job_running: 'Unknown job running!',
      default_disable_reason: 'Disabled!',
      ref_metric: 'Metric:',
      metrics: {
        liquid: 'Liquid',
        liquid_pumped: 'Liquid pumped:',
        liquid_run_val_field: 'Ml to pump',
        steps: 'Steps',
        steps_made: 'Steps made:',
        steps_run_val_field: 'Steps to run',
        time: 'Time',
        time_taken: 'Time taken:',
        time_run_val_field: 'Ms to run',
        unknown_run_metric: 'Unknown metric'
      },
      true_liquid_pumped_field: 'Actual ml pumped',
      apply_per_cl_metric_value_btn_label: 'Apply',
      run_btn_label: 'Run',
      stop_btn_label: 'Stop',
      cancel_job_btn_label: 'Cancel job',
      should_value: '(target value)',
      steps_per_cl_label: 'steps/cl'
    },
    pump_setup_dc_hw_pins: {
      control_pin_label: 'Control Pin',
      control_pin_desc: 'A DC motor can be switched on and off by connecting it to and disconnecting it from a power source. ' +
        'This is usually done with the aid of a relay. The relay opens and closes the electronic circuit to which the motor is connected. ' +
        'The "BCM-Pin" field contains the BCM number of the pin that controls the relay.<br><br>' +
        '<b>Important:</b> For the local board, that belongs to the Raspberry Pi Pin-numbers don\'t necessarily correspond ' +
        'to GPIO numbers, but BCM numbers. BCM refers to the “Broadcom SOC channel” number, which is the numbering inside ' +
        'the chip which is used on the Raspberry Pi. ' +
        'These numbers changed between board versions. This link may help:',
      power_state_desc: 'Depending on our setup the motor might run either if the GPIO-pin that controls the pump is set to high or low. Please select the pin-state in which your pump would run in your configuration. ',
      power_state_label: 'Power state',
      power_state_options: {
        high: 'High',
        low: 'Low'
      }
    },
    pump_setup_dc_calibration: {
      time_per_cl_pin_label: 'Time per cl in ms',
      time_per_cl_pin_desc: '"Time per cl in ms" determines how many milliseconds (ms) the pump must run to pump one centiliter (cl). ' +
        'This value is used to determine how long the pump must run to pump the desired amount of liquid from the bottle.'
    },
    pump_setup_stepper_hw_pins: {
      step_pin_label: '(local) Step Pin',
      enable_pin_label: 'Enable Pin',
      pin_desc: 'A stepper motor driver usually has three important pins, that are used to control the motor.' +
        '<ul>' +
        '        <li>' +
        '          The step pin, which receives one pulse for each step the motor is to make.' +
        '        </li>' +
        '        <li>' +
        '          The enable pin. This pin decides whether the motor should be energized and thus actively ' +
        '          hold its current position or not.' +
        '        </li>' +
        '        <li>' +
        '          The direction pin. It decides on the direction that the motor takes. The direction that' +
        '          the motor is running to is decided by one single pin, that controls the direction for all motors. ' +
        '          That pin gets defined globally and is not part of this setup! ' +
        '          Please build your machine in a way that connects that pin with the direction logic of all ' +
        '          your motors.' +
        '        </li>' +
        '        <li>' +
        '          Your motor driver very likely also provides more pins (step resolution/sleep/...). Please ' +
        '          configure these statically in hardware!' +
        '        </li>' +
        '      </ul>' +
        '<b>Important:</b> For the local board, that belongs to the Raspberry Pi Pin-numbers don\'t necessarily correspond ' +
        '        to GPIO numbers, but BCM numbers. BCM refers to the “Broadcom SOC channel” number, which is the numbering inside ' +
        '        the chip which is used on the Raspberry Pi. ' +
        '        These numbers changed between board versions. This link may help:'
    },
    pump_setup_stepper_calibration: {
      acceleration_label: 'Acceleration',
      acceleration_desc: 'The acceleration field determines how fast the motor should accelerate or decelerate. ' +
        'If the acceleration is too high, the motor may skip steps when accelerating or take too many steps when decelerating. ' +
        'The acceleration is given in steps per second per second.',
      max_steps_per_second_label: 'Max steps per second',
      max_steps_per_second_desc: '<p>' +
        '        The "max steps per second"-field determines fast the motor should spin at max. ' +
        '        One revolution is normally divided into 200 steps. This can vary depending on the motor and motor ' +
        '        driver settings.' +
        '        If the value is too high, the motor may not be able to keep up and may skip steps or even not run at all. ' +
        '        If the value is too low, the motor will run slower than necessary.<br>' +
        '      </p>' +
        '      <p>' +
        '        The rule is:' +
        '      </p>' +
        '      <ul>' +
        '        <li>higher = faster motor</li>' +
        '        <li>lower = slower motor</li>' +
        '      </ul>',
      steps_per_cl_label: 'Steps per cl',
      steps_per_cl_desc: 'This field determines how many steps the motor must take to pump a cl.'
    },
    glass_form: {
      name: 'Name',
      size: 'Size (in ml)',
      empty_weight: 'Empty weight (in g)',
      default_checkbox: 'Default',
      use_for_single_ingredients_checkbox: 'Use for single ingredients',
      load_cell_measure_btn_label: 'Measure'
    },
    event_action_editor_form: {
      comment_label: 'Comment',
      execution_groups: {
        label: 'Execution-groups',
        write_to_create: 'Write to create new group...',
        create_new: '<b>Create new:</b> {group}'
      },
      trigger_label: 'Trigger',
      action: {
        label: 'Action',
        select_action: 'Select action to view options...',
        options: {
          call_url: 'Call URL',
          audio: 'Play audio file',
          python: 'Execute python script',
          nothing: 'Do nothing'
        },
        call_url: {
          request_method_label: 'Request method',
          url_label: 'URL'
        },
        audio: {
          file_label: 'Audio (max. 20 MB)',
          volume: 'Volume {nr}%',
          output_device_label: 'Output device',
          on_repeat_label: 'On repeat'
        },
        python: {
          desc: 'Executes a python file using python 3. ' +
            'You can also view the console output of your program in real-time.',
          install_lib_tip: 'New libraries can be installed using <b>&#60;root folder&#62;/venv/bin/pip3 install &#60;library&#62;</b>, where "root folder" corresponds to the folder containing the cocktailpi jar file. Please note that the venv folder is only created after the Python libraries have been scanned using the button below or a Python script has been executed via the event system.',
          fetching_libs: 'Fetching Libraries',
          lib_list_lib: 'Library',
          lib_list_version: 'Version',
          no_libs_found: 'No libraries installed',
          python_file_label: 'Python (max. 20 MB)'
        },
        nothing: {
          desc: 'This action does nothing. But it will cancel other running actions that don\'t share execution-groups with it.'
        }
      },
      installed_libs_label: 'Installed Python libraries',
      execution_groups_help: {
        headline: 'Execution groups',
        intro: 'Actions within the same execution group can be executed concurrently. There are 2 cases:',
        no_group_title: 'An action has no execution group:',
        no_group_text: 'The action won’t cancel any running actions. It also won’t be canceled by other starting actions. The action will only get canceled if it gets executed a second time.',
        shared_group_title: 'The action shares an execution group with another action:',
        shared_group_text: 'The action will cancel all other running actions (except the ones with no execution groups) that don’t share any execution groups with it. The action will also get canceled if it gets executed a second time. Actions with common execution groups can be executed concurrently.'
      }
    },
    cocktail_progress_toast: {
      region_label: 'Cocktail progress',
      show_details_label: 'Show details',
      minimize_btn_label: 'Minimize',
      expand_btn_label: 'Show progress',
      close_btn_label: 'Close',
      state: {
        running: 'Cocktail is being produced',
        manual_ingredient_add: 'Add by hand',
        manual_action_required: 'Action needed',
        finished: 'Cocktail is ready',
        cancelled: 'Production cancelled',
        error: 'Production failed'
      },
      cta_btn_label: 'Show'
    },
    cocktail_progress_dialog: {
      headline: 'Currently fabricated cocktail',
      close_btn_label: 'Close',
      show_recipe_btn_label: 'Show recipe',
      cancel_btn_label: 'Cancel',
      continue_btn_label: 'Continue',
      tare_btn_label: 'Tare',
      automatic_label: 'Added automatically',
      manual_label: 'Add by hand',
      instruction_label: 'Instruction',
      scale_label: 'Scale',
      error_hint: 'Check the pumps and ingredients, then try again.',
      scale_over: '{over} g too much',
      steps_done: '{n} step completed | {n} steps completed',
      steps_more: '{n} more step | {n} more steps',
      scale_target: 'of {target} g'
    },
    donation_disclaimer: {
      headline: 'Your support is needed!',
      headline_caption: 'Scroll down to close',
      donate_paypal_btn_label: 'Donate via PayPal',
      donate_github_btn_label: 'Donate via GitHub sponsors',
      headline_2: 'This software is free, but donations are appreciated!',
      introduction: 'This software is free, but still it took and takes a lot time to develop and maintain it. ' +
        'The developer of CocktailPi (me) develops it in his free time.',
      main_text: '<p>Here are some more reasons why you should donate:</p>' +
        '            <ul>\n' +
        '              <li>\n' +
        '                Users of this software usually spent large amounts of money on hardware (a Raspberry Pi, Pumps, a case,\n' +
        '                ...).\n' +
        '                Nevertheless this hardware wouldn\'t function if the CocktailPi software wouldn\'t exist.\n' +
        '              </li>\n' +
        '              <li>\n' +
        '                You might think that that someone else will donate, but sadly they think that too. Before adding this\n' +
        '                disclaimer I got around 50€ of donations in two years\n' +
        '              </li>\n' +
        '              <li>\n' +
        '                I usually don\'t get any feedback for the software. It doesn\'t collect any data. I have no idea how many\n' +
        '                people are out there using it.\n' +
        '                A donation and also "stars" on GitHub give me positive feedback and motivate me to continue working on\n' +
        '                CocktailPi.\n' +
        '              </li>\n' +
        '              <li>\n' +
        '                Developing this software causes costs. I as a developer often buy hardware, just to test\n' +
        '                if it would function with the device and make sense.\n' +
        '              </li>\n' +
        '            </ul>' +
        '            <p>\n' +
        '              Donating is entirely voluntary. While the software remains free to use, your contribution\n' +
        '              demonstrates your appreciation for the hard work and dedication, that were required to develop this software.\n' +
        '              A donation also motivates me to continue refining and expanding the software\'s capabilities.\n' +
        '            </p>\n' +
        '            <p>\n' +
        '              You can donate using GitHub Sponsors or Paypal. You can pick any amount that you think that the software\n' +
        '              is worth to you.\n' +
        '              You can also do monthly donations if you want to support me and my work over a period of time.\n' +
        '            </p>',
      action_box: {
        donated: {
          headline: 'Thank you for your donation!',
          caption: 'Your support keeps CocktailPi going.',
          close_btn: 'Close disclaimer',
          revert_btn: 'I want to be reminded again'
        },
        not_donated: {
          headline: 'Thank you very much!',
          donated_btn: 'I made a donation / Don\'t remind me',
          close_btn: 'No, remind me later'
        },
        lying_is_no_nice: {
          headline: 'It feels better to click this button when you have made a donation.',
          confirm_btn: 'Confirm',
          checkbox: 'I don\'t want to see this disclaimer again',
          go_back: 'Go back'
        }
      }
    },
    settings_appearance: {
      language: 'System language',
      recipe_page_size: 'Recipes per page',
      recipe_page_size_option: '{nr} Recipes',
      save_btn_label: 'Save',
      notifications: {
        settings_updated: 'Settings updated!'
      },
      kioskKeyboard: {
        headline: 'On-screen kiosk-keyboard',
        enable_label: 'Enable',
        layout_label: 'Keyboard layout'
      },
      colors: {
        interface: {
          headline: 'Interface colors',
          header: 'Header',
          sidebar: 'Sidebar',
          background: 'Background',
          btn_primary: 'Button / Primary',
          btn_navigation_active: 'Button / Navigation active',
          card_header: 'Card / Header',
          card_body: 'Card / Body',
          card_item_group: 'Card / Item group'
        },
        simple_view: {
          headline: 'Simple view colors',
          header: 'Header + Footer',
          sidebar: 'Sidebar',
          background: 'Background',
          btn_primary: 'Button / Primary',
          btn_navigation: 'Button / Navigation',
          btn_navigation_active: 'Button / Navigation active',
          cocktail_progress: 'Cocktail progress banner',
          card: 'Card'
        }
      },
      set_light_btn_label: 'Light',
      set_dark_btn_label: 'Dark',
      reset_btn_label: 'Reset'
    },
    collection_selection_table: {
      col: {
        name: 'Name',
        description: 'Description',
        size: 'Nr. recipes'
      },
      page_select_all: 'Select all on page',
      page_deselect_all: 'Deselect all on page',
      search_label: 'Search collections...',
      no_collections_found: 'No collections found',
      available_collections: 'Available collections'
    },
    recipe_selection_table: {
      col: {
        name: 'Name',
        categories: 'Categories',
        ingredient_count: 'Ingredients',
        alcohol_free: 'Alcohol free',
        alcohol_free_yes: 'Yes',
        alcohol_free_no: 'No'
      },
      page_select_all: 'Select all on page',
      page_deselect_all: 'Deselect all on page',
      search_label: 'Search recipes...',
      no_recipes_found: 'No recipes found',
      available_recipes: 'Available recipes',
      loading_recipes: 'Loading recipes...'
    },
    app_socket: {
      connection_lost: 'Connection lost! Reconnecting in: {seconds}',
      reconnect_btn_label: 'Reconnect now'
    },
    color_selector_field: {
      pick_btn_label: 'Pick'
    },
    cocktail_progress_bar: {
      done: 'Done!',
      cancelled: 'Cancelled!',
      error: 'Error!',
      manual_action: 'Manual action required! ({progress}%)'
    },
    gpio_selector: {
      board_label: 'Board',
      loading_boards: 'Loading boards...',
      select_board_first: 'Select a board first.',
      loading_pins: 'Loading pins...'
    },
    recipe_fabricable_icon: {
      fully_automatic: 'Fully automatic',
      semi_automatic: 'Semi-automatic',
      missing: 'Missing ingredients',
      fully_automatic_tooltip: 'The cocktail can be made automatically!',
      semi_automatic_tooltip: 'Some ingredients have to be added by hand!',
      missing_tooltip: 'Missing ingredients!'
    },
    settings_updater: {
      check_btn_label: 'Check for update',
      update_available: 'Update available:',
      perform_btn_label: 'Install update',
      no_update: 'No update available! You are using the newest version. :)',
      performing: 'Installing update!',
      do_not_power_down: 'Do not power down your system!'
    },
    settings_wifi: {
      not_available: 'WiFi settings are not available on this system. They need NetworkManager (Raspberry Pi OS Bookworm or newer).',
      status_headline: 'Status',
      wifi_label: 'WiFi',
      lan_label: 'LAN',
      hotspot_label: 'Hotspot',
      wifi_connected: 'Connected to {ssid}',
      not_connected: 'Not connected',
      hotspot_active: 'Active: {ssid}',
      hotspot_password: 'password: {password}',
      hotspot_off: 'Off',
      hotspot_hint: 'If CocktailPi has no network connection (neither WiFi nor LAN) for 2 minutes, it opens its own WiFi hotspot so that you can set up the WiFi from a phone. As soon as a saved network is in range again, it connects back. A hotspot started here stays on, also after a restart and with a network connection, until you stop it.',
      new_password_btn_label: 'New password',
      password_dialog: {
        headline: 'Give the hotspot a new password?',
        text: 'Devices connected to the hotspot have to join it again with the new password.'
      },
      start_hotspot_btn_label: 'Start hotspot',
      stop_hotspot_btn_label: 'Stop hotspot',
      networks_headline: 'Networks in range',
      scan_btn_label: 'Search',
      no_networks: 'No networks found',
      connected_badge: 'Connected',
      known_badge: 'Saved',
      known_headline: 'Saved networks',
      no_known: 'No saved networks',
      abort_btn_label: 'Cancel',
      connect_dialog: {
        headline: 'Connect to {ssid}',
        password_label: 'Password',
        password_rule: '8 to 63 characters',
        saved_password: 'The saved password is used.',
        open_network: 'This network is not protected by a password.',
        hotspot_warning: 'This turns the hotspot off: devices connected to the hotspot lose the connection to CocktailPi.',
        connect_btn_label: 'Connect'
      },
      forget_dialog: {
        headline: 'Forget {ssid}?',
        text: 'CocktailPi deletes the saved password and no longer connects to this network.',
        forget_btn_label: 'Forget'
      },
      notifications: {
        forgotten: 'Network forgotten',
        hotspot_started: 'Hotspot started',
        hotspot_stopped: 'Hotspot stopped',
        hotspot_password_reset: 'The hotspot has a new password'
      }
    },
    hotspot: {
      menu_item: 'Hotspot {ssid}',
      headline: 'CocktailPi hotspot',
      text: 'CocktailPi has no network connection and opened its own WiFi. Join it with your phone to set up the WiFi.',
      text_manual: 'CocktailPi has opened its own WiFi. Join it with your phone to reach CocktailPi.',
      step_join: '1. Join the WiFi',
      step_setup: '2. Open the setup page',
      step_open: '2. Open CocktailPi',
      ssid_label: 'Network',
      password_label: 'Password',
      setup_hint: 'Log in as an admin, then choose your WiFi.',
      change_wifi_btn_label: 'Set up WiFi',
      close_btn_label: 'Close'
    },
    pump_setup_valve_calibration: {
      explanation: 'A valve uses the integrated load cell to measure the dispensed amount of liquid. Once a load cell has been set up, no further action is required to fine-tune the dispensing unit. You can still test the accuracy of your setup here.',
      not_set_up: 'The load cell has <b>not</b> been set up and <b>not</b> been calibrated!',
      not_calibrated: 'The load cell has been set up, but <b>not</b> calibrated!',
      ready: 'The load cell has been set up and calibrated!',
      setup_btn_label: 'Set up load cell'
    }
  },
  constants: {
    recipe_order_options: {
      name_asc: 'Name asc',
      name_desc: 'Name desc',
      last_update_asc: 'Oldest update first',
      last_update_desc: 'Newest update first'
    },
    event_action_trigger_display_names: {
      cocktail_prod_started: 'Cocktail production started',
      cocktail_prod_manual_interaction_requested: 'Cocktail production manual interaction requested',
      cocktail_prod_manual_interaction_completed: 'Cocktail production manual interaction completed',
      cocktail_prod_finished: 'Cocktail production finished',
      cocktail_prod_canceled: 'Cocktail production canceled',
      application_started: 'Application started'
    }
  }
}
