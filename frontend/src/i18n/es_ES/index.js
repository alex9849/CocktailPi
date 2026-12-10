export default {
  errors: {
    field_required: 'Obligatorio',
    not_valid_url: 'URL no válida',
    min_letters: 'Mín. {nr} letras',
    max_letters: 'Máx. {nr} letras',
    min_metric: 'Mín. {nr} {metric}',
    max_metric: 'Máx. {nr} {metric}',
    positive: 'Debe ser positivo'
  },
  header: {
    machine_name: 'CocktailPi',
    profile: {
      profile_btn_label: 'Perfil',
      reload_btn_label: 'Recargar',
      switch_user_btn_label: 'Cambiar usuario',
      logback_btn_label: 'Volver',
      logout_btn_label: 'Cerrar sesión'
    },
    event_mode_chip: 'Modo evento: {name}',
    event_mode_tooltip: 'Modo evento "{name}": solo los administradores ven todas las recetas. Haz clic para cambiarlo.'
  },
  simple_header: {
    machine_name: 'CocktailPi',
    leave_sv_btn_label: 'Salir de vista simple',
    go_to_cocktail_progress_btn_label: 'Ver detalles >>',
    switch_user_btn_label: 'Cambiar usuario',
    logback_btn_label: 'Volver',
    leave_sv_dialog: {
      headline: '¿Salir de la vista simple?',
      yes_btn_label: 'Sí',
      no_btn_label: 'No'
    },
    options_btn_label: 'Opciones'
  },
  simple_footer: {
    collections_btn_label: 'Colecciones',
    recipes_btn_label: 'Recetas',
    ingredients_btn_label: 'Ingredientes'
  },
  common: {
    pump_fallback_name: 'Bomba n.º {id}',
    close: 'Cerrar',
    ok: 'OK',
    save: 'Guardar',
    abort: 'Cancelar',
    delete: 'Eliminar',
    unknown: 'Desconocido',
    in_use: '(En uso)',
    optional: 'Opcional',
    pi4j_pins_link: 'Pi4J - Entender los pines'
  },
  layout: {
    full_layout: {
      sidebar: {
        me: {
          label: 'Yo',
          dashboard: 'Inicio',
          simple_view: 'Vista simple',
          bar: 'Bar',
          shopping_advisor: 'Asesor de compras',
          collections: 'Colecciones',
          my_recipes: 'Mis recetas',
          order_history: 'Historial'
        },
        cocktails: {
          label: 'Cócteles',
          category_all: 'Todos',
          ingredients: 'Ingredientes'
        },
        administration: {
          label: 'Administración',
          user_mgmt: 'Usuarios',
          ingredient_mgmt: 'Ingredientes',
          category_mgmt: 'Categorías',
          gpio_mgmt: 'GPIO',
          pump_mgmt: 'Bombas',
          glass_mgmt: 'Vasos',
          event_mgmt: 'Eventos',
          system_mgmt: 'Sistema',
          import_export: 'Transferir'
        }
      },
      donate_btn_label: 'Donar',
      menu_btn_label: 'Menú'
    }
  },
  page: {
    order_statistics: {
      headline: 'Estadísticas',
      last_days: '{nr} días',
      custom_range: 'Personalizado',
      dispensed_headline: 'Ingredientes servidos',
      top_recipes_headline: 'Más pedidos',
      no_orders: 'No hay pedidos en este periodo'
    },
    order_history: {
      headline: 'Historial de pedidos',
      tab_history: 'Historial',
      count: '{n} pedido | {n} pedidos',
      refresh_btn_label: 'Actualizar',
      repeat_btn_label: 'Repetir',
      no_orders: 'Aún no hay pedidos',
      deleted_user: 'Usuario eliminado',
      boost: 'Refuerzo {nr}%',
      state: {
        finished: 'Terminado',
        cancelled: 'Cancelado',
        error: 'Fallido'
      }
    },
    login: {
      demo_hint: 'Acceso a la demo: {username} / {password}',
      demo_hint_password_only: 'Contraseña de la demo: {password}',
      login_btn_label: 'Entrar',
      headline: 'Iniciar sesión',
      password_field_label: 'Contraseña',
      username_field_label: 'Usuario',
      remember_me_label: 'Recordarme',
      notifications: {
        switched_to_user: 'Cambiado al usuario: {username}',
        switched_back_to_user: 'De vuelta al usuario: {username}'
      },
      errors: {
        credentials_invalid: '¡Usuario o contraseña incorrectos!',
        server_unreachable: '¡No se pudo contactar con el servidor!'
      },
      server_address_label: 'Dirección del servidor'
    },
    bar: {
      headline: 'Ingredientes en el bar',
      add_btn_label: 'Añadir ingrediente',
      refresh_btn_label: 'Actualizar',
      owned_table: {
        nr_ingredients_owned: '{nrIngredients} ingrediente(s) en total',
        no_data_msg: 'No hay ingredientes añadidos',
        columns: {
          ingredient: 'Ingrediente',
          alc_content: 'Graduación',
          actions: 'Acciones'
        },
        delete_btn_tooltip: 'Eliminar'
      },
      add_dialog: {
        headline: 'Añadir ingrediente',
        ingredient_selector_label: 'Ingrediente',
        abort_btn_label: 'Cancelar',
        save_btn_label: 'Guardar',
        required_error: 'Obligatorio'
      },
      notifications: {
        ingredient_added: 'Ingrediente añadido',
        ingredient_removed: 'Ingrediente quitado'
      }
    },
    403: {
      go_home_btn_label: 'Ir al inicio',
      message: 'No tienes permiso para ver esta página.'
    },
    404: {
      go_home_btn_label: 'Ir al inicio',
      message: 'Vaya. Aquí no hay nada...'
    },
    shopping_advisor: {
      headline: 'Asesor de compras',
      mode_shopping: '¿Qué debo comprar?',
      mode_shopping_short: 'Comprar',
      mode_pumps: '¿Qué debo conectar?',
      mode_pumps_short: 'Conectar',
      mode_analysis: '¿Qué necesitan mis recetas?',
      mode_analysis_short: 'Recetas',
      no_recipes: 'Todavía no hay recetas.',
      empty_scope: 'Esta colección o categoría no contiene recetas.',
      show_all: 'Mostrar todo ({nr})',
      optimal: 'Mejor combinación posible',
      example: 'p. ej. {item}',
      undo: 'Deshacer',
      group: 'Grupo',
      pumpable: 'Bombeable',
      by_hand: 'Añadir a mano',
      status: {
        on_pump: 'En bomba',
        in_bar: 'En el bar',
        missing: 'Falta'
      },
      scope: {
        label: 'Recetas',
        all: 'Todas las recetas',
        collection: 'Colecciones',
        category: 'Categorías'
      },
      shopping: {
        count_label: 'Ingredientes a comprar',
        title: 'Con estos {count} ingredientes puedes preparar {gain} receta más | Con estos {count} ingredientes puedes preparar {gain} recetas más',
        title_one: 'Con este ingrediente puedes preparar {gain} receta más | Con este ingrediente puedes preparar {gain} recetas más',
        unused: 'Solo {nr} ingrediente marca la diferencia. | Solo {nr} ingredientes marcan la diferencia.',
        nothing_to_buy: 'No hay nada que comprar para estas recetas.',
        unlocks: 'Permite {nr} receta | Permite {nr} recetas',
        unlocks_after: 'Tras {steps}, permite además {nr} receta | Tras {steps}, permite además {nr} recetas',
        together: 'Solo sirve en conjunto',
        add_to_bar: 'Añadir a mi bar',
        added: 'Se añadió {name} a tu bar',
        exclude: 'Excluir',
        excluded: 'Excluidos:',
        almost_headline: 'Solo falta un ingrediente',
        completes: 'completa {nr} receta | completa {nr} recetas'
      },
      pumps: {
        free_label: 'Bombas a ocupar ({free} de {total} libres)',
        only_owned_label: 'Solo ingredientes de mi bar',
        all_in_use: 'Todas las bombas ({total}) están ocupadas. | Todas las bombas ({total}) están ocupadas.',
        pump_mgmt_btn: 'Bombas',
        title: 'Conecta estos {count} ingredientes y {gain} receta más será totalmente automática | Conecta estos {count} ingredientes y {gain} recetas más serán totalmente automáticas',
        title_one: 'Conecta este ingrediente y {gain} receta más será totalmente automática | Conecta este ingrediente y {gain} recetas más serán totalmente automáticas',
        new_suffix: '{nr} de ellas no era posible antes | {nr} de ellas no eran posibles antes',
        caption: '{after} de {total} recetas totalmente automáticas (ahora {before})',
        nothing: 'Ningún ingrediente hace posible otra receta.',
        nothing_owned: 'Ningún ingrediente de tu bar hace posible otra receta.',
        free_pump: 'Bomba libre {nr}',
        automatic: 'automatiza {nr} receta | automatiza {nr} recetas',
        automatic_new: 'automatiza {nr} receta (nuevas: {new}) | automatiza {nr} recetas (nuevas: {new})',
        source_buy: 'Comprar',
        source_in_bar: 'Del bar',
        connect_btn: 'Conectar a una bomba',
        buying_no_better: 'Comprar no mejoraría nada aquí.',
        free_left: 'Queda {nr} bomba libre. | Quedan {nr} bombas libres.',
        rule: 'Los ingredientes bombeables solo cuentan si están en una bomba.',
        recipes_headline: 'Todas las recetas de la selección',
        newly_automatic: 'Pasan a ser totalmente automáticas',
        newly_possible: 'Posibles por primera vez',
        already_automatic: 'Ya totalmente automáticas',
        more_pumps: 'Necesitan más bombas',
        unreachable: 'Necesitan un ingrediente a mano que no tienes',
        unreachable_owned: 'Necesitan ingredientes que no están en tu bar'
      },
      connect: {
        title: 'Conectar {name}',
        save: 'Conectar',
        abort: 'Cancelar',
        pump: 'Bomba libre',
        buy_hint: 'Conecta {name} cuando lo hayas comprado; hasta entonces, el nivel de llenado se queda en 0.',
        filling_label: 'Nivel de llenado de la bomba en ml',
        filling_hint: 'Déjalo en 0 si la botella aún no está conectada; puedes ajustarlo más tarde en la bomba.'
      },
      selection: {
        headline: 'Elegir recetas',
        selected: '{selected} de {total} recetas seleccionadas',
        change: 'Cambiar',
        search_label: 'Buscar',
        category_label: 'Categoría',
        collection_label: 'Colección',
        select_filtered: 'Seleccionar {nr} mostradas',
        deselect_filtered: 'Deseleccionar mostradas'
      },
      analysis: {
        empty: 'Selecciona recetas para ver qué necesitan.',
        title: '{missing} de {total} recetas aún no se pueden preparar',
        title_all: 'Las {total} recetas se pueden preparar',
        caption: '{automatic} automáticamente · {withBar} con tu bar',
        missing: 'Falta: {ingredients}',
        makeable_headline: 'Recetas preparables',
        recipes_automatic: 'Preparables automáticamente',
        recipes_with_bar: 'Preparables con tu bar',
        ingredients_headline: 'Ingredientes',
        filter_all: 'Todos',
        filter_missing: 'Faltan',
        filter_available: 'Disponibles',
        used_in: 'En {nr} receta | En {nr} recetas',
        pumps_line: 'Totalmente automático: {pumps} bomba | Totalmente automático: {pumps} bombas',
        pumps_caption: 'para {recipes} recetas · {connected} conectadas · tienes {total}',
        pumps_none_automatable: 'Ninguna de estas recetas se puede preparar de forma totalmente automática.'
      }
    },
    collections: {
      headline: 'Mis colecciones',
      add_btn_label: 'Crear colección',
      refresh_btn_label: 'Actualizar',
      no_collections_msg: '¡No se encontraron colecciones!',
      create_dialog: {
        headline: 'Crear colección',
        name_field_label: 'Nombre',
        abort_btn_label: 'Cancelar',
        create_btn_label: 'Crear'
      },
      default_description: 'Mi colección'
    },
    recipes: {
      my_recipes_headline: 'Mis recetas',
      all_recipes_headline: 'Recetas públicas',
      create_recipe_btn_label: 'Crear receta',
      refresh_btn_label: 'Actualizar'
    },
    ingredient_recipes: {
      headline: 'Ingredientes bombeables',
      no_ingredients_available: '¡No hay ingredientes asignados a bombas!',
      recipe: {
        ml_left: 'Quedan {nr} ml',
        alc_content: '{nr}% de alcohol'
      }
    },
    user_mgmt: {
      headline: 'Gestión de usuarios',
      default_user_off_note: 'Se desactivará el inicio de sesión automático',
      create_user_btn_label: 'Crear usuario',
      login_with_password_only_label: 'Entrar solo con contraseña',
      refresh_users_btn_label: 'Actualizar',
      edit_user_btn_tooltip: 'Editar',
      delete_user_btn_tooltip: 'Eliminar',
      user_table: {
        nr_users: '{nr} usuario(s) en total',
        columns: {
          username: 'Usuario',
          active: 'Activo',
          role: 'Rol',
          default_user_local: 'Autologin (local)',
          default_user_remote: 'Autologin (remoto)',
          actions: 'Acciones'
        }
      },
      delete_dialog: {
        headline: 'Se eliminará el siguiente usuario:'
      }
    },
    ingredient_mgmt: {
      headline: 'Gestión de ingredientes',
      help_dialog: {
        ingredients: {
          headline: 'Ingredientes:',
          text: 'Los ingredientes son ingredientes concretos que se pueden echar directamente en un vaso y se pueden comprar en el ' +
            'supermercado. Normalmente, los ingredientes se pueden asignar a una bomba. '
        },
        groups: {
          headline: 'Grupos de ingredientes:',
          text: ' Los grupos de ingredientes son grupos formados por varios "ingredientes hijo" u otros grupos de ingredientes. ' +
            'Las recetas pueden contener grupos de ingredientes. Antes de pedir una receta así, el usuario tiene que sustituir ese ' +
            'grupo por un ingrediente que pertenezca a él. El software lo hace automáticamente ' +
            'si uno de esos ingredientes está asignado a una bomba o marcado como disponible en el \'Bar\'. ' +
            'Se da preferencia a los ingredientes de las bombas.\n' +
            '\n' +
            'Ejemplo: tienes un ingrediente concreto llamado \'Whisky 08/15\'. Este whisky está clasificado en el ' +
            'grupo de ingredientes \'Bourbon\'. El grupo \'Bourbon\', a su vez, pertenece a la categoría más amplia ' +
            '\'Whisky\'. Existe además otro grupo hijo de \'Whisky\' llamado \'Scotch\'.\n' +
            '\n' +
            'Has añadido \'Whisky 08/15\' al inventario de tu bar. Gracias a la estructura jerárquica, ' +
            'CocktailPi sabe ahora que \'Whisky 08/15\' se puede usar no solo en las recetas que ' +
            'piden exactamente este ingrediente, sino también en las recetas que piden cualquier tipo de \'Bourbon\' ' +
            'o \'Whisky\'. Pero ten en cuenta que \'Whisky 08/15\' no puede sustituir a ingredientes en recetas que ' +
            'piden expresamente \'Scotch\' u otros ingredientes distintos. '
        },
        restriction_levels: {
          headline: 'Niveles de restricción:',
          text: 'Los niveles de restricción funcionan como autorizaciones y deciden qué ingredientes puede usar un usuario. Los ingredientes del nivel "Público" están disponibles para todos. Un ingrediente de un nivel superior solo está disponible para los usuarios de ese nivel o de uno superior: un nivel más alto está más restringido. Los usuarios en "Público" solo pueden usar los ingredientes públicos, los usuarios en "Acceso total" y los administradores todo. Las recetas con un ingrediente no disponible se ocultan.'
        },
        close_btn_label: 'Cerrar'
      },
      restriction_levels: {
        headline: 'Niveles de restricción'
      },
      ingredient_groups: {
        headline: 'Grupos de ingredientes',
        create_btn_label: 'Crear grupo',
        refresh_btn_label: 'Actualizar',
        group_table: {
          search_field_label: 'Buscar',
          columns: {
            group: 'Grupo',
            alc_content: 'Graduación',
            parent_group: 'Grupo padre',
            actions: 'Acciones'
          },
          edit_btn_tooltip: 'Editar',
          delete_btn_tooltip: 'Eliminar'
        }
      },
      ingredients: {
        headline: 'Ingredientes',
        create_btn_label: 'Crear ingrediente',
        refresh_btn_label: 'Actualizar',
        ingredient_table: {
          search_field_label: 'Buscar',
          columns: {
            ingredient: 'Ingrediente',
            type: 'Tipo',
            alc_content: 'Graduación',
            bottle_size: 'Tamaño de botella',
            bottle_price: 'Precio de botella',
            unit: 'Unidad',
            pump_time_multiplier: 'Multiplicador de tiempo',
            parent_group: 'Grupo padre',
            actions: 'Acciones'
          },
          edit_btn_tooltip: 'Editar',
          delete_btn_tooltip: 'Eliminar'
        }
      }
    },
    category_mgmt: {
      headline: 'Gestión de categorías',
      create_btn_label: 'Crear categoría',
      refresh_btn_label: 'Actualizar',
      no_data_msg: '¡No se encontraron categorías!',
      delete_dialog: {
        headline: 'Se eliminará(n) la(s) siguiente(s) categoría(s):',
        ok_btn_label: 'Eliminar',
        abort_btn_label: 'Cancelar'
      },
      category_table: {
        columns: {
          category: 'Categoría',
          actions: 'Acciones'
        },
        edit_btn_tooltip: 'Editar',
        delete_btn_tooltip: 'Eliminar',
        nr_categories: '{nr} categoría(s) en total'
      },
      notifications: {
        category_updated: 'Categoría actualizada',
        category_created: 'Categoría creada',
        category_deleted: 'Categoría eliminada'
      },
      create_dialog: {
        headline_edit: 'Editar categoría',
        headline_create: 'Crear categoría',
        name_field_label: 'Nombre',
        save_btn_label: 'Guardar',
        abort_btn_label: 'Cancelar'
      }
    },
    gpio_mgmt: {
      headline: 'Gestión de GPIO',
      status_box: {
        headline: 'Estado',
        pin_box: {
          headline: 'Uso de pines',
          pin_usage: 'Uso de pines:',
          gpio_boards: 'Placas GPIO:'
        },
        i2c_box: {
          headline: 'I2C',
          configure_btn_label: 'Configurar',
          status: 'Estado:',
          sda_pin: 'Pin SDA:',
          scl_pin: 'Pin SCL:'
        }
      },
      local_gpio_box: {
        headline: 'GPIO locales:',
        no_boards_found: '¡No se encontraron placas!'
      },
      i2c_expander_box: {
        add_btn_label: 'Añadir',
        headline: 'Expansores GPIO I2C:',
        i2c_disabled: '¡I2C desactivado!',
        no_expanders_found: '¡No se encontraron expansores!'
      },
      delete_dialog: {
        headline: '¿Eliminar {boardName}?',
        ok_btn_label: 'Eliminar',
        abort_btn_label: 'Cancelar'
      }
    },
    glass_mgmt: {
      headline: 'Gestión de vasos',
      add_glass_btn_label: 'Crear vaso',
      refresh_btn_label: 'Actualizar',
      glass_table: {
        columns: {
          name: 'Nombre',
          size: 'Tamaño',
          empty_weight: 'Peso en vacío',
          default: 'Predeterminado',
          for_single_ingredients: 'Para ingredientes sueltos',
          actions: 'Acciones'
        },
        edit_btn_tooltip: 'Editar',
        delete_btn_tooltip: 'Eliminar',
        nr_glasses: '{nr} vasos en total'
      },
      notifications: {
        glass_updated: 'Vaso actualizado',
        glass_created: 'Vaso creado'
      },
      edit_dialog: {
        headline_create: 'Crear vaso',
        headline_edit: 'Editar vaso'
      },
      help_dialog: {
        headline: 'Vasos:',
        text: 'Cada tipo de cóctel se suele servir en un estilo de vaso distinto, cada uno con su propio tamaño. ' +
          'Al pedir un cóctel tienes dos opciones: indicar la cantidad de líquido que debe servir ' +
          'la máquina o elegir un tipo de vaso concreto. Si eliges lo segundo, la máquina ' +
          'servirá automáticamente la cantidad de líquido que corresponde al volumen del vaso elegido.\n\n' +
          'La cantidad de líquido que debe preparar la máquina la elige siempre quien hace el pedido. ' +
          'Aun así, a cada receta se le puede asignar un vaso que se selecciona por defecto.\n\n' +
          'Si una receta no tiene vaso predeterminado, el software usará automáticamente ' +
          'el vaso marcado como "predeterminado".\n\n' +
          'También se pueden servir ingredientes sueltos. El vaso predeterminado para estos pedidos se puede elegir ' +
          'aquí con la propiedad "Usar para ingredientes sueltos".'
      },
      delete_dialog: {
        headline: '¿Eliminar vaso?'
      }
    },
    event_mgmt: {
      headline: 'Gestión de eventos',
      add_btn_label: 'Añadir acción',
      refresh_btn_label: 'Actualizar',
      delete_btn_label: 'Eliminar acciones elegidas',
      action_table: {
        columns: {
          trigger: 'Disparador',
          description: 'Descripción',
          comment: 'Comentario',
          groups: 'Grupos de ejecución',
          status: 'Estado',
          actions: 'Acciones'
        },
        view_logs_btn_tooltip: 'Ver registros',
        edit_btn_tooltip: 'Editar',
        start_btn_tooltip: 'Iniciar',
        delete_btn_tooltip: 'Eliminar',
        state_running: 'En marcha',
        state_stopped: 'Detenida',
        state_error: 'Error',
        kill_btn_label: 'Matar proceso'
      },
      delete_dialog: {
        headline: '¿Eliminar acciones?'
      },
      edit_dialog: {
        headline_create: 'Crear acción',
        headline_edit: 'Editar acción'
      },
      notifications: {
        action_created: '¡Acción creada!',
        action_updated: '¡Acción actualizada!'
      }
    },
    system_mgmt: {
      general_btn_label: 'General',
      network_btn_label: 'Red',
      recipes_btn_label: 'Recetas',
      system: {
        headline: 'Gestión del sistema',
        shutdown_btn_label: 'Apagar sistema',
        reverse_proxy_headline: 'Proxy inverso',
        reverse_proxy_label: 'Detrás de un proxy inverso',
        reverse_proxy_hint: 'Toma la dirección del cliente de la cabecera X-Forwarded-For para distinguir este dispositivo de los remotos (autologin). Actívalo solo si los dispositivos remotos solo pueden acceder a CocktailPi a través del proxy.',
        shutdown_dialog: {
          headline: '¿Apagar?',
          reboot_btn_label: 'Reiniciar',
          shutdown_btn_label: 'Apagar',
          abort_btn_label: 'Cancelar'
        }
      },
      wifi: {
        headline: 'Wi-Fi'
      },
      default_filter: {
        headline: 'Filtro predeterminado',
        enable_btn_label: 'Activar',
        save_btn_label: 'Guardar',
        notifications: {
          settings_updated: '¡Ajustes actualizados!'
        }
      },
      appearance: {
        headline: 'Apariencia'
      },
      event_mode: {
        headline: 'Modo evento',
        description: 'La colección elegida se convierte en la carta: todos excepto los administradores solo ven y piden sus recetas. Las colecciones y los ingredientes sueltos se ocultan y las recetas nuevas se añaden a la colección.',
        enable_btn_label: 'Activar',
        collection_label: 'Carta (colección)',
        no_collections: 'Aún no hay colecciones',
        save_btn_label: 'Guardar',
        notifications: {
          settings_updated: '¡Ajustes actualizados!'
        }
      }
    },
    load_cell_mgmt: {
      headline: 'Célula de carga',
      hardware_settings: {
        headline: 'Ajustes de la célula de carga',
        enable_btn_label: 'Activar célula de carga',
        clk_pin_label: 'Pin CLK',
        dt_pin_label: 'Pin DT',
        save_btn_label: 'Guardar',
        cocktail_production_label: 'Preparación de cócteles',
        glass_detection_label: 'Comprobar si hay un vaso en la zona de servido',
        glass_matching_label: 'Detectar el tipo de vaso por el peso medido',
        save_and_return_btn_label: 'Guardar y volver',
        update_success_message: 'Célula de carga actualizada'
      },
      calibration: {
        headline: 'Calibración',
        calibrated_batch_yes: 'OK',
        calibrated_batch_no: 'Falta',
        next_btn_label: 'Siguiente',
        zero_point: {
          headline: 'Calibración del punto cero (sin peso)',
          text: 'Asegúrate de que la zona de servido esté vacía. Pulsa el botón Siguiente para registrar la medición del punto cero de la célula de carga.'
        },
        known_weight: {
          headline: 'Calibración con peso conocido',
          text: 'Coloca un peso conocido en la zona de servido. Introduce el valor del peso en gramos en el campo de entrada. Pulsa el botón Siguiente para registrar la respuesta de la célula de carga al peso conocido.',
          ref_weight_field_label: 'Peso de referencia (en g)'
        },
        validation: {
          headline: 'Prueba de validación',
          text: 'Coloca un peso cualquiera en la zona de servido. Pulsa el botón Medir para leer la respuesta de la célula de carga y compararla con el peso real.',
          measure_btn_label: 'Medir',
          measure_field_label: 'Medición',
          finish_and_return_btn_label: 'Terminar y volver',
          start_over_btn_label: 'Empezar de nuevo'
        }
      }
    },
    power_limit_mgmt: {
      headline: 'Límite de potencia',
      hardware_settings: {
        headline: 'Ajustes del límite de potencia',
        enable_btn_label: 'Activar límite de potencia',
        power_limit_label: 'Límite de potencia (en mW)',
        save_btn_label: 'Guardar',
        save_and_return_btn_label: 'Guardar y volver',
        update_success_message: 'Límite de potencia actualizado'
      }
    },
    simple_collections: {
      headline: 'Colecciones',
      no_collections_msg: '¡No se encontraron colecciones!'
    },
    simple_recipes: {
      headline: 'Recetas',
      no_data_msg: '¡No se encontraron recetas!'
    },
    simple_ingredient_recipes: {
      headline: 'Ingredientes bombeables',
      no_data_msg: '¡No hay ingredientes asignados a bombas!'
    },
    simple_collection: {
      headline: 'Colección: {name}',
      no_data_msg: '¡No se encontraron recetas!'
    },
    simple_cocktail_progress: {
      no_cocktail_in_progress: '¡Ahora mismo no se está preparando ningún cóctel!',
      back_btn_label: 'Volver',
      cancel_btn_label: 'Cancelar pedido'
    },
    recipe_details: {
      breadcrumb: 'Recetas',
      edit_btn_label: 'Editar',
      produce_btn_label: 'Preparar cóctel',
      delete_btn_label: 'Eliminar',
      glass_label: '({ml}ml) {glass}',
      no_alc_label: 'Sin alcohol',
      alc_label: '{val}% vol.',
      alc_label_range: '{min_val}-{max_val}% vol.',
      description_headline: 'Descripción',
      glass_headline: 'Vaso',
      alcohol_headline: 'Graduación',
      ingredients_headline: 'Ingredientes',
      category_headline: 'Categorías',
      more_btn_label: 'Más acciones',
      recipe_id: 'ID de receta {id}',
      owner: 'de {name} · actualizada {date}',
      collections_headline: 'Colecciones',
      status_on_pump: 'Lista',
      status_by_hand: 'Añadir {n} a mano',
      status_not_available: 'No se puede preparar ahora',
      status_missing: 'Falta: {names}',
      ingredient_by_hand: 'Añadir a mano',
      ingredient_not_available: 'No disponible',
      not_in_bar: 'no está en el bar',
      notifications: {
        recipe_deleted: 'Receta eliminada'
      },
      delete_dialog: {
        headline: '¿Seguro que quieres eliminar esta receta?',
        yes_btn_label: 'Eliminar',
        abort_btn_label: 'Cancelar'
      }
    },
    recipe_edit: {
      headline_new: 'Añadir receta',
      headline_edit: 'Editar receta',
      form: {
        name: 'Nombre',
        categories: 'Categorías',
        image: 'Imagen',
        remove_image: 'Quitar imagen actual',
        desc: 'Descripción',
        default_glass: 'Vaso predeterminado'
      },
      save_btn_label: 'Crear',
      update_btn_label: 'Actualizar',
      abort_btn_label: 'Cancelar'
    },
    user_editor: {
      limits: {
        title: 'Límites de consumo',
        hint: 'Solo se limitan los líquidos indicados. Los demás ingredientes disponibles no tienen límite.',
        ingredient: 'Ingrediente o grupo',
        amount: 'Cantidad',
        period: 'Período',
        daily: 'Diario',
        weekly: 'Semanal',
        monthly: 'Mensual',
        add: 'Añadir límite',
        remove: 'Eliminar límite',
        load_error: 'No se pudieron cargar los ingredientes.'
      },
      headline_edit: 'Editar usuario',
      headline_profile: 'Mi perfil',
      headline_create: 'Crear usuario',
      form: {
        columns: {
          username: 'Usuario',
          password: 'Contraseña',
          role: 'Rol',
          locked: 'Bloqueado',
          restriction_level: 'Nivel de restricción'
        },
        default_user: {
          checkbox_local: 'Autologin (local)',
          checkbox_remote: 'Autologin (remoto)',
          idle_timeout_label: 'Volver a {username} tras inactividad',
          idle_timeout_off: 'No',
          idle_timeout_minutes: '{minutes} min',
          admin_warning: 'Cualquiera que pueda abrir CocktailPi obtiene derechos de administrador sin contraseña, p. ej. para cambiar bombas, ingredientes y recetas o para apagar el sistema.',
          super_admin_warning: 'Cualquiera que pueda abrir CocktailPi obtiene control total sin contraseña, incluidos GPIO, eventos (scripts de Python) y actualizaciones.'
        },
        save_btn_label: 'Guardar',
        abort_btn_label: 'Cancelar',
        edit_btn_label: 'Editar',
        roles: {
          catalog: 'Catálogo',
          user: 'Usuario',
          recipe_creator: 'Creador de recetas',
          pump_ingredient_editor: 'Editor de bombas',
          admin: 'Admin',
          super_admin: 'Superadmin'
        }
      },
      notifications: {
        user_created: 'Usuario creado',
        user_updated: 'Usuario actualizado',
        profile_updated: 'Perfil actualizado'
      }
    },
    i2c_mgmt: {
      headline: 'Configuración I2C',
      form: {
        enable_label: 'Activar I2C',
        sda_pin_label: 'Pin SDA',
        scl_pin_label: 'Pin SCL',
        save_btn_label: 'Guardar',
        abort_btn_label: 'Cancelar'
      },
      tutorial: 'Al activar I2C se ocupan dos pines GPIO de la placa local para los pines SDA y SCL del bus I2C. ' +
        'Algunas placas ofrecen más de un bus I2C. El software CocktailPi solo admite un bus I2C a la vez.\n' +
        'El bus admitido es el dispositivo ' +
        '<div class="q-badge flex inline items-center no-wrap q-badge--single-line q-badge--outline text-black" role="status">/sys/bus/i2c/devices/i2c-1</div> ' +
        'del sistema de archivos de Linux.\n' +
        'En una Raspberry Pi normal, los pines de SDA y SCL suelen ser el <b>2 para SDA</b> y el <b>3 para SCL</b>\n' +
        '\n' +
        'Si no ves aquí los pines que quieres usar, comprueba que no estén ya asignados a otra cosa.' +
        '<br><br>' +
        '<b>Los campos de los pines SDA y SCL no influyen en el bus seleccionado.</b>',
      configuration_warning: '<b><u>¡¡¡ATENCIÓN!!!:</b></u> Activar y desactivar el bus I2C ejecuta comandos de Unix que configuran el bus ' +
        'I2C. Asegúrate de que SDA y SCL estén bien seleccionados. Si no, puede ocurrir que unos pines se usen a la vez como pines normales y como pines I2C. ¡Esto hará que la aplicación falle!'
    },
    pump_setup: {
      headline: 'Asistente de bomba ({pumpName})',
      delete_btn_label: 'Eliminar bomba',
      name: {
        handle: 'Nombre',
        headline: '¿Cómo se debe llamar tu bomba?',
        pump_identifier_label: 'Nombre de la bomba'
      },
      hw_pins: {
        handle: 'Pines de hardware',
        headline: 'Elige los pines que controlan la bomba'
      },
      calibration: {
        handle: 'Calibrar',
        headline: 'Calibra tu bomba',
        tube_capacity_label: 'Capacidad del tubo (en ml)',
        tube_capacity_desc: 'La capacidad del tubo indica cuánto líquido hace falta para llenar el tubo que une ' +
          'el recipiente del líquido con la salida de tu máquina de cócteles. Este valor se usa para ' +
          'llenar con precisión los tubos de líquido antes de preparar una bebida nueva. ' +
          'También se usa para vaciar los tubos (devolver el líquido al recipiente) si la máquina no se ha ' +
          'usado durante un tiempo.',
        power_consumption_label: 'Consumo (en mW)',
        power_consumption_desc: '¿Cuánta potencia necesita esta bomba? CocktailPi solo hace funcionar a la vez tantas bombas ' +
          'como la fuente de alimentación pueda alimentar al mismo tiempo. ¡Este parámetro solo tiene efecto si la función \'Límite de potencia\' está activada!',
        power_consumption_link_text: 'Configurar límite de potencia',
        motor_tester: {
          headline: 'Probador del motor',
          disable_reason_parameter_missing: '¡Falta un parámetro obligatorio de la bomba!',
          stepper_desc: 'Aquí puedes probar tu motor y calcular el número de pasos que debe dar para bombear un cl. ' +
            'El probador tiene dos modos: ' +
            '<ul>' +
            '<li><b>Líquido:</b> indica al motor cuánto líquido debe bombear.</li>' +
            '<li><b>Pasos:</b> indica al motor cuántos pasos debe dar.</li>' +
            '</ul>' +
            'El probador sirve para comprobar y ajustar con precisión tu configuración.<br> ' +
            'También puedes dejar que el probador calcule el número de pasos que debe dar el motor para bombear un cl. ' +
            'Para ello tienes que medir la cantidad de líquido (en ml) que ha bombeado la bomba durante la prueba. ' +
            'Puedes usar una báscula. Asegúrate también de que los tubos estén llenos de líquido, ya que el probador ' +
            '¡no tiene en cuenta tubos vacíos ni burbujas de aire! Después se abrirá un cuadro donde podrás introducir tus mediciones. ' +
            'El probador corregirá entonces la configuración según tus mediciones.',
          dc_desc: 'Aquí puedes probar tu motor y calcular el tiempo que necesita para bombear un cl. ' +
            'El probador tiene dos modos:' +
            '<ul>\n' +
            '  <li><b>Líquido:</b> indica al motor cuánto líquido debe bombear.</li>' +
            '  <li><b>Tiempo:</b> indica al motor cuánto tiempo debe funcionar.</li>' +
            '</ul>\n' +
            'El probador sirve para comprobar y ajustar con precisión tu configuración.<br>' +
            'También puedes dejar que el probador calcule el tiempo que debe funcionar el motor para bombear un cl. ' +
            'Para ello tienes que medir la cantidad de líquido (en ml) que ha bombeado la bomba durante la prueba. ' +
            'Puedes usar una báscula. Asegúrate también de que los tubos estén llenos de líquido, ya que el probador ' +
            '¡no tiene en cuenta tubos vacíos ni burbujas de aire! Después se abrirá un cuadro donde podrás introducir tus mediciones. ' +
            '¡El probador corregirá entonces la configuración según tus mediciones!',
          valve_desc: 'Aquí puedes probar tu válvula y la célula de carga. Ten en cuenta que la cantidad bombeada la mide la célula de carga: solo cuenta el líquido que llega al vaso. A diferencia de las bombas paso a paso o DC, el líquido que queda en el tubo no se cuenta.'
        }
      },
      state: {
        handle: 'Estado',
        headline: 'Estado de la bomba',
        pumped_up_label: 'Cebada',
        pumped_up_desc: 'El campo "Cebada" indica si los tubos de una bomba están llenos. ' +
          'Si los tubos no están llenos de líquido, la máquina los llenará antes de preparar un cóctel. ' +
          'Este campo también se usa para saber de qué bombas hay que devolver el líquido al ' +
          'recipiente si la máquina no se usa durante cierto tiempo.',
        filling_level_label: 'Nivel de llenado actual',
        filling_level_desc: 'El nivel de llenado actual del recipiente conectado a la bomba. ' +
          'Este campo se usa para comprobar si queda suficiente líquido ' +
          'para preparar un cóctel de un tamaño determinado.',
        ingredient_label: 'Ingrediente actual',
        ingredient_desc: 'Opcional: el ingrediente que está conectado ahora a la bomba.'
      },
      caption_complete: 'Completo',
      caption_optional: 'Opcional',
      continue_step_btn_label: 'Continuar',
      go_back_step_btn_label: 'Atrás',
      finish_setup_btn_label: 'Terminar',
      delete_dialog: {
        headline: '¿Eliminar {name}?',
        yes_btn_label: 'Eliminar'
      },
      notifications: {
        pump_deleted: '¡{name} eliminada!'
      }
    },
    collection: {
      modify_recipes: 'Editar recetas',
      stop_modify_recipes: 'Dejar de editar recetas',
      delete: 'Eliminar colección',
      add_recipe: 'Añadir receta',
      delete_dialog: {
        ok_btn_label: 'Eliminar',
        headline: '¿Eliminar la colección \'{name}\'?'
      },
      form: {
        name: 'Nombre',
        image: 'Imagen',
        remove_img: 'Quitar imagen actual',
        desc: 'Descripción',
        edit_btn_label: 'Editar',
        save_btn_label: 'Guardar',
        abort_btn_label: 'Cancelar'
      },
      notifications: {
        recipe_added: 'Receta añadida',
        recipe_removed: 'Receta quitada',
        collection_updated: 'Colección actualizada'
      },
      breadcrumb: 'Colecciones'
    },
    transfer: {
      backup_btn_label: 'Copia de seguridad',
      backup: {
        download: {
          headline: 'Descargar copia de seguridad',
          text: 'Una copia completa de esta máquina: recetas, ingredientes, bombas, ajustes y usuarios (las contraseñas solo cifradas). Guárdala para volver más tarde a este estado o para pasar CocktailPi a una nueva tarjeta SD.',
          btn_label: 'Descargar'
        },
        restore: {
          headline: 'Restaurar copia de seguridad',
          text: 'Sustituye la base de datos actual por la copia de seguridad, incluidos todos los usuarios. Después CocktailPi se reinicia e inicias sesión con una cuenta de la copia.',
          btn_label: 'Elegir archivo de copia',
          uploading: 'Subiendo… {percent} %',
          last_restore_failed: 'La última restauración ({date}) falló. Se conservaron los datos anteriores.'
        },
        restored_notification: 'Copia de seguridad restaurada. Inicia sesión con una cuenta de la copia.',
        restore_dialog: {
          headline: '¿Restaurar la copia de seguridad?',
          created: 'Creada el {date}',
          recipes: '{n} receta | {n} recetas',
          ingredients: '{n} ingrediente | {n} ingredientes',
          pumps: '{n} bomba | {n} bombas',
          users: '{n} usuario | {n} usuarios',
          warning: 'Sustituye todos los datos de esta máquina, incluidos los usuarios. Tendrás que volver a iniciar sesión.',
          abort_btn_label: 'Cancelar',
          restore_btn_label: 'Restaurar'
        },
        restarting: {
          headline: 'Restaurando…',
          text: 'CocktailPi se está reiniciando. Esto tarda aproximadamente un minuto.'
        }
      },
      headline: 'Transferir',
      export_btn_label: 'Exportar',
      import_btn_label: 'Importar',
      import: {
        stepper: {
          select_file: {
            label: 'Elegir archivo',
            select_file_btn_label: 'Elegir archivo de importación (.zip)',
            upload_btn_label: 'Subir'
          },
          import_selection: {
            label: 'Selección',
            recipes: {
              headline: 'Recetas',
              selection_all: 'Importar todo',
              selection_selected: 'Importar selección',
              selection_none: 'No importar'
            },
            collections: {
              headline: 'Colecciones',
              selection_all: 'Importar todo',
              selection_selected: 'Importar selección',
              selection_none: 'No importar'
            },
            glasses: {
              headline: 'Vasos',
              selection_all: 'Importar todo',
              selection_none: 'No importar'
            },
            categories: {
              headline: 'Categorías',
              selection_all: 'Importar todo',
              selection_none: 'No importar'
            },
            duplicates: {
              headline: 'Duplicados',
              overwrite: 'Sobrescribir',
              skip: 'Omitir',
              keep: 'Conservar ambos'
            },
            start_import_btn_label: 'Iniciar importación',
            error_upload_file_first: 'Primero sube un archivo de importación.'
          },
          complete: {
            label: 'Listo',
            successful: 'Importación correcta'
          }
        }
      },
      export: {
        recipes: {
          export_all: 'Exportar todas las recetas',
          export_selection: 'Exportar recetas elegidas',
          export_none: 'No exportar recetas'
        },
        collections: {
          export_all: 'Exportar todas las colecciones',
          export_selection: 'Exportar colecciones elegidas',
          export_none: 'No exportar colecciones'
        },
        download_btn_label: 'Descargar exportación'
      }
    },
    dashboard: {
      quotes: {
        q1: '¡Qué día tan bonito para un cóctel!',
        q2: 'Que empiece la noche... ¡con GINebra!',
        q3: 'Keep calm y tómate un cóctel.',
        q4: '¡Siempre hay tiempo para un cóctel!',
        q5: '¡Brindo por eso!',
        q6: 'Créeme, ¡sabes bailar!',
        q7: 'La civilización empieza con la destilación.',
        q8: 'Toda buena historia empieza con un whisky.',
        q9: 'Un buen cóctel es casi una comida.',
        q10: '¡Un sorbito nunca viene mal!',
        q11: '¡Agítalo hasta que salga bien!',
        q12: 'Si la vida te da limones, haz un cóctel.',
        q13: 'Agitado, no revuelto.',
        q14: 'Es la hora del cóctel.',
        q15: '¡En la nube del vino!',
        q16: 'Relájate y disfruta.'
      }
    },
    gpio_expander_edit: {
      headline_add: 'Añadir expansor GPIO I2C',
      headline_edit: 'Editar expansor GPIO I2C',
      board_name_label: 'Nombre de la placa',
      board_type_label: 'Tipo de placa',
      devices_headline: 'Dispositivos I2C accesibles / dirección',
      recheck_btn_label: 'Comprobar de nuevo',
      probing: 'Comprobando direcciones...',
      address: 'Dirección {dec} (0x{hex})',
      in_use_by: 'En uso por {name}',
      no_devices: '¡No hay dispositivos conectados al bus I2C!'
    }
  },
  component: {
    recipe_collections_btn: {
      save: 'Guardar',
      saved: 'Guardada',
      new_collection: 'Nueva colección'
    },
    show_img_dialog: {
      close_btn_label: 'Cerrar'
    },
    simple_recipe_card: {
      no_alc: 'Sin alc.',
      percent_alc: '{percent}% alc.',
      percent_range_alc: '{min} - {max}% alc.'
    },
    simple_recipes_filter_drawer: {
      headline: 'Filtro',
      open_btn_label: 'Filtro',
      name_field_label: 'Nombre',
      contains_ingredients_field_label: 'Contiene ingredientes',
      order_by_selector_label: 'Ordenar por',
      fabricable_box: {
        headline: 'Preparable:',
        show_all: 'Mostrar todo',
        show_all_desc: 'Muestra todas las recetas',
        fabricable_owned: 'Preparable con ingredientes del bar',
        fabricable_owned_desc: 'Solo muestra recetas que se pueden preparar con ingredientes del bar',
        fabricable_auto: 'Preparable de forma automática',
        fabricable_auto_desc: 'Solo muestra recetas que se pueden preparar de forma totalmente automática'
      },
      search_btn_label: 'Buscar',
      reset_btn_label: 'Restablecer'
    },
    simple_collection_card: {
      name: '{name}',
      nr_cocktails: '{nr} cóctel(es)',
      desc: '{desc}',
      owner: 'de {owner}'
    },
    recipe_search_list: {
      loading: 'Cargando...'
    },
    recipe_list: {
      no_recipes_found: '¡No se encontraron recetas!'
    },
    recipe_search_filter_card: {
      headline: 'Opciones de búsqueda',
      expert_search_label: 'Búsqueda avanzada',
      cocktail_name_field_label: 'Buscar',
      fabricable_box: {
        headline: 'Preparable:',
        show_all: 'Mostrar todo',
        fabricable_owned: 'Preparable con ingredientes del bar',
        fabricable_auto: 'Preparable de forma automática'
      },
      contains_ingredient_field_label: 'Contiene ingredientes',
      order_by_selector_label: 'Ordenar por',
      reset_btn_label: 'Restablecer filtros'
    },
    recipe_card: {
      owner_name: 'de {name}',
      ingredient_add_manually_tooltip: 'añadir a mano',
      ingredient_not_owned_tooltip: 'no está en el bar',
      no_alc: 'Sin alc.',
      percent_alc: '{percent}% alc.',
      percent_range_alc: '{min} - {max}% alc.'
    },
    ingredient_list: {
      headline: 'Pasos de preparación',
      no_steps_added: '¡No hay pasos de preparación!',
      alc_content: '{nr}% de graduación',
      alc_content_range: '{min} - {max}% de graduación',
      manual_instruction: 'Instrucción manual:',
      tag_boostable: 'Reforzable',
      tag_unscaled: 'Sin escalar',
      edit_dialog: {
        edit_headline: 'Editar paso de preparación',
        add_headline: 'Añadir paso de preparación',
        save_btn_label: 'Guardar',
        abort_btn_label: 'Cancelar'
      }
    },
    prod_step_editor: {
      tab_ingredient: 'Ingrediente',
      tab_instruction: 'Instrucción'
    },
    prod_step_editor_ingredient: {
      amount: 'Cantidad',
      amount_in: 'Cantidad (en {metric})',
      scale_label: 'Escalar con el volumen',
      boostable_label: 'Reforzable'
    },
    prod_step_editor_instruction: {
      instruction_label: 'Instrucción'
    },
    ingredient_selector: {
      default_label: 'Ingrediente',
      alc_content: '{nr}% de graduación',
      alc_content_range: '{min} - {max}% de graduación'
    },
    make_cocktail_dialog: {
      previous_cocktail_finishing_msg: 'El cóctel anterior aún se está terminando. Inténtalo de nuevo en unos segundos.',
      headline: 'Pedir cóctel',
      order_btn_label: 'Preparar cóctel · {nr} ml',
      price_value: 'Coste: {price}',
      close_btn_label: 'Cerrar',
      ingredients_headline: 'Ingredientes',
      refill_btn_label: 'Rellenar',
      ingredient: {
        missing: 'Faltan {nr} {unit}',
        choose: 'Elegir {name}',
        change: 'Cambiar {name}',
        by_hand: 'Añadir a mano',
        by_hand_not_in_bar: 'Añadir a mano · no está en el bar'
      },
      group_option: {
        on_pump: 'Se añade automáticamente',
        in_bar: 'en el bar',
        not_in_bar: 'no está en el bar'
      },
      blocked: {
        cocktail_running: 'Ahora mismo se está preparando un cóctel',
        pumps_running: 'Hay bombas funcionando (limpieza o cebado)',
        choose_ingredient: 'Elige el ingrediente marcado',
        not_enough_liquid: 'No queda suficiente líquido en una bomba',
        no_glass: 'Coloca un vaso en la zona de servido'
      }
    },
    make_cocktail_amount_to_produce: {
      glass_selector_label: 'Vaso',
      badge_auto_detected: 'Detectado',
      badge_recipe_default: 'Predet. de la receta',
      badge_global_default: 'Predet. global',
      amount_to_produce_label: 'Cantidad a preparar'
    },
    pump_status: {
      headline: 'Estado',
      configure_btn: 'Configurar',
      pumps: {
        headline: 'Bombas',
        pumps_installed: 'Bombas instaladas:',
        ingredients_installed: 'Ingredientes conectados:'
      },
      reverse_pumping: {
        headline: 'Bombeo inverso',
        status: 'Estado:',
        status_enabled: 'Activado',
        status_disabled: 'Desactivado',
        overshoot: 'Exceso:',
        timer: 'Temporizador:',
        timer_no_timer_label: 'Nunca',
        overshoot_no_overshoot_label: 'No'
      },
      load_cell: {
        headline: 'Célula de carga',
        status: 'Estado:',
        status_enabled: 'Activada',
        status_disabled: 'Desactivada',
        calibrated: 'Calibrada:',
        calibrated_yes: 'Sí',
        calibrated_no: 'No',
        check_glass_placed: 'Detección de vaso:',
        check_glass_placed_yes: 'Sí',
        check_glass_placed_no: 'No',
        match_glass: 'Reconocer vaso:',
        match_glass_yes: 'Sí',
        match_glass_no: 'No'
      },
      power_limit: {
        headline: 'Límite de potencia',
        status: 'Estado:',
        status_enabled: 'Activado',
        status_disabled: 'Desactivado',
        limit_label: 'Límite:',
        limit_value: '{limit} mW'
      }
    },
    make_cocktail_customizer: {
      headline: 'Ajustar',
      boost_label: 'Intensidad',
      boost_hint: 'Más o menos alcohol, misma cantidad en el vaso',
      recipe_not_boostable: '¡La receta no se puede reforzar!',
      extra_label: 'Extra',
      extra_hint: 'Se añade al final, además de la cantidad',
      add_new_ingredient_btn_label: 'Añadir ingrediente',
      add_new_ingredient_headline: 'Añadir ingrediente'
    },
    make_cocktail_pump_editor: {
      headline: 'Bombas',
      summary: '{ready} de {total} listas',
      needed_for_cocktail: 'Usadas para este cóctel',
      required_ingredient: 'Ingrediente necesario',
      ingredient: 'Ingrediente actual',
      filling_level: 'Nivel',
      pumped_up: 'Cebada',
      refill_btn_label: 'Llenar',
      state_ready: 'Lista',
      state_incomplete: 'Incompleta'
    },
    pump_up_btn: {
      tooltip_up: 'Cebar',
      tooltip_back: 'Vaciar'
    },
    pump_turn_on_btn: {
      tooltip_on: 'Encender',
      tooltip_off: 'Apagar'
    },
    deleteWarning: {
      delete_btn_label: 'Eliminar',
      abort_btn_label: 'Cancelar',
      success_notification: '¡Eliminado!',
      nothing_selected: '¡No hay nada seleccionado!'
    },
    editDialog: {
      save_btn_label: 'Guardar',
      abort_btn_label: 'Cancelar'
    },
    ingredientGroupForm: {
      name: 'Nombre',
      parent_group: 'Grupo padre'
    },
    ingredient_group_mgmt: {
      create_btn_label: 'Crear grupo',
      refresh_btn_label: 'Actualizar',
      group_table: {
        search_field_label: 'Buscar',
        columns: {
          group: 'Grupo',
          alc_content: 'Graduación',
          parent_group: 'Grupo padre',
          actions: 'Acciones'
        },
        edit_btn_tooltip: 'Editar',
        delete_btn_tooltip: 'Eliminar',
        delete_dialog: {
          headline: '¿Eliminar grupo?',
          warning: '¡Esto también quita el grupo seleccionado de todas las recetas asociadas!'
        }
      },
      edit_headline: 'Editar grupo',
      create_headline: 'Crear grupo',
      notifications: {
        group_created: 'Grupo creado',
        group_updated: 'Grupo actualizado'
      }
    },
    ingredient_restriction_level_mgmt: {
      create_btn_label: 'Crear nivel',
      refresh_btn_label: 'Actualizar',
      level_table: {
        columns: {
          level: 'Nivel',
          name: 'Nombre',
          users: 'Usuarios',
          ingredients: 'Ingredientes',
          actions: 'Acciones'
        },
        move_up_btn_tooltip: 'Subir',
        move_down_btn_tooltip: 'Bajar',
        edit_btn_tooltip: 'Editar',
        delete_btn_tooltip: 'Eliminar',
        higher_is_more_restricted: 'Un nivel más alto está más restringido. Los usuarios pueden usar los ingredientes hasta su nivel.'
      },
      create_headline: 'Crear nivel',
      edit_headline: 'Editar nivel',
      delete_headline: '¿Eliminar {name}?',
      public: 'Público',
      full_access: 'Acceso total',
      notifications: {
        level_created: 'Nivel creado',
        level_updated: 'Nivel actualizado',
        level_deleted: 'Nivel eliminado'
      }
    },
    ingredient_mgmt: {
      create_btn_label: 'Crear ingrediente',
      refresh_btn_label: 'Actualizar',
      ingredient_table: {
        search_field_label: 'Buscar',
        columns: {
          ingredient: 'Ingrediente',
          type: 'Tipo',
          alc_content: 'Graduación',
          bottle_size: 'Tamaño de botella',
          bottle_price: 'Precio de botella',
          unit: 'Unidad',
          pump_time_multiplier: 'Multiplicador de tiempo',
          parent_group: 'Grupo padre',
          has_image: 'Imagen',
          actions: 'Acciones'
        },
        has_img_col: {
          no_label: 'No',
          yes_btn_label: 'Sí / Ver'
        },
        edit_btn_tooltip: 'Editar',
        delete_btn_tooltip: 'Eliminar'
      },
      edit_dialog: {
        headline_create: 'Crear ingrediente',
        headline_edit: 'Editar ingrediente'
      },
      delete_dialog: {
        headline: '¿Eliminar ingrediente?',
        warning: '¡Esto también quita el ingrediente seleccionado de todas las recetas asociadas!'
      },
      notifications: {
        ingredient_created: 'Ingrediente creado',
        ingredient_updated: 'Ingrediente actualizado'
      }
    },
    ingredient_form: {
      restriction_level: 'Nivel de restricción',
      name: 'Nombre',
      alc_content: 'Graduación',
      tab_automated: 'Automático',
      tab_manual: 'Manual',
      parent_group: 'Grupo padre',
      image: 'Imagen',
      remove_img: 'Quitar imagen actual',
      bottle_size: 'Tamaño de botella',
      bottle_price: 'Precio de botella',
      pump_time_multiplier: 'Multiplicador de tiempo',
      unit: 'Unidad',
      units: {
        gram: 'gramo (g)',
        milliliter: 'mililitro (ml)',
        piece: 'unidad(es)',
        teaspoon: 'cucharadita(s)',
        tablespoon: 'cucharada(s)'
      }
    },
    gpio_expander_expansion_item: {
      caption_local: 'Placa: local, uso: {pinsUsed}/{pinsMax}',
      caption_i2c: 'Dirección: {addr}, placa: {board}, uso: {pinsUsed}/{pinsMax}',
      i2c_backend_restarted: 'Backend I2C reiniciado'
    },
    pump_mgmt: {
      headline: 'Gestión de bombas',
      add_btn_label: 'Añadir',
      start_all_btn_label: 'Iniciar todas',
      stop_all_btn_label: 'Parar todas',
      show_pump_details_btn_label: 'Ver detalles',
      hide_pump_details_btn_label: 'Ocultar detalles',
      no_pumps_found: '¡No se encontraron bombas!',
      notifications: {
        all_stopped: '¡Todas las bombas paradas!',
        all_started: '¡Todas las bombas iniciadas!'
      }
    },
    pump_setup_type_selector: {
      headline: '¿Qué tipo de bomba quieres añadir?',
      dc_pump: 'Bomba DC',
      valve: 'Válvula',
      stepper_pump: 'Bomba paso a paso'
    },
    pump_card: {
      dc_pump: 'Bomba DC',
      stepper_pump: 'Bomba paso a paso',
      valve: 'Válvula',
      option_missing: '-- falta --',
      load_cell_not_calibrated: '-- sin calibrar --',
      no_ingredient_placeholder: 'Ninguno',
      fallack_name: 'Bomba n.º {id}',
      attr: {
        ingredient: 'Ingrediente',
        filling_level: 'Nivel de llenado',
        time_per_cl: 'Tiempo por cl',
        enable_pin: 'Pin de activación',
        running_state: 'Estado de marcha',
        tube_capacity: 'Capacidad del tubo',
        steps_per_cl: 'Pasos por cl',
        acceleration: 'Aceleración',
        max_steps_per_second: 'Máx. pasos por segundo',
        step_pin: 'Pin de paso',
        load_cell: 'Célula de carga',
        power_limit: 'Consumo',
        power_limit_text: '{limit} mW'
      },
      pumpStates: {
        ready: 'Lista',
        incomplete: 'Incompleta',
        running: 'En marcha...',
        suspended: 'En pausa'
      },
      pumpUpStates: {
        pumped_up: 'Cebada',
        pumped_down: 'Vaciada'
      },
      notifications: {
        pump_started: '¡{name} iniciada!',
        pump_stopped: '¡{name} parada!'
      }
    },
    reverse_pump_settings: {
      headline: 'Bombeo inverso',
      form: {
        timer_options: {
          in_minutes: '{nr} minutos',
          never: 'Nunca'
        },
        enable_label: 'Activar bombeo inverso',
        vd_pin_headline: 'Pin de dirección de tensión',
        vd_pin_label: 'Pin de dirección',
        forward_state_high_label: 'Estado hacia delante',
        overshoot_label: 'Exceso',
        overshoot_hint: '¿Cuántos ml de más se deben bombear al vaciar?',
        auto_pump_back_timer_label: 'Inactividad hasta el vaciado automático',
        save_btn_label: 'Guardar y volver',
        forward_state: {
          high: 'High',
          low: 'Low'
        }
      },
      notifications: {
        updated: '¡Ajustes actualizados!'
      }
    },
    pump_tester: {
      unknown_job_running: '¡Hay una tarea desconocida en marcha!',
      default_disable_reason: '¡Desactivado!',
      ref_metric: 'Métrica:',
      metrics: {
        liquid: 'Líquido',
        liquid_pumped: 'Líquido bombeado:',
        liquid_run_val_field: 'Ml a bombear',
        steps: 'Pasos',
        steps_made: 'Pasos dados:',
        steps_run_val_field: 'Pasos a dar',
        time: 'Tiempo',
        time_taken: 'Tiempo empleado:',
        time_run_val_field: 'Ms de funcionamiento',
        unknown_run_metric: 'Métrica desconocida'
      },
      true_liquid_pumped_field: 'Ml bombeados reales',
      apply_per_cl_metric_value_btn_label: 'Aplicar',
      run_btn_label: 'Iniciar',
      stop_btn_label: 'Parar',
      cancel_job_btn_label: 'Cancelar tarea',
      should_value: '(valor objetivo)',
      steps_per_cl_label: 'pasos/cl'
    },
    pump_setup_dc_hw_pins: {
      control_pin_label: 'Pin de control',
      control_pin_desc: 'Un motor DC se enciende y se apaga conectándolo y desconectándolo de una fuente de alimentación. ' +
        'Normalmente se hace con un relé. El relé abre y cierra el circuito eléctrico al que está conectado el motor. ' +
        'El campo "Pin BCM" contiene el número BCM del pin que controla el relé.<br><br>' +
        '<b>Importante:</b> en la placa local de la Raspberry Pi, los números de pin no corresponden necesariamente ' +
        'a los números GPIO, sino a los números BCM. BCM se refiere al número de "canal SOC de Broadcom", que es la numeración interna ' +
        'del chip que usa la Raspberry Pi. ' +
        'Estos números han cambiado entre versiones de la placa. Este enlace puede ayudarte:',
      power_state_desc: 'Según tu montaje, el motor puede funcionar cuando el pin GPIO que controla la bomba está en high o en low. Elige el estado del pin en el que tu bomba funciona con tu configuración. ',
      power_state_label: 'Estado de encendido',
      power_state_options: {
        high: 'High',
        low: 'Low'
      }
    },
    pump_setup_dc_calibration: {
      time_per_cl_pin_label: 'Tiempo por cl en ms',
      time_per_cl_pin_desc: '"Tiempo por cl en ms" indica cuántos milisegundos (ms) debe funcionar la bomba para bombear un centilitro (cl). ' +
        'Este valor se usa para calcular cuánto tiempo debe funcionar la bomba para sacar de la botella la cantidad de líquido deseada.'
    },
    pump_setup_stepper_hw_pins: {
      step_pin_label: 'Pin de paso (local)',
      enable_pin_label: 'Pin de activación',
      pin_desc: 'Un controlador de motor paso a paso suele tener tres pines importantes que se usan para controlar el motor.' +
        '<ul>' +
        '        <li>' +
        '          El pin de paso, que recibe un pulso por cada paso que debe dar el motor.' +
        '        </li>' +
        '        <li>' +
        '          El pin de activación. Este pin decide si el motor debe recibir corriente y así mantener ' +
        '          activamente su posición actual o no.' +
        '        </li>' +
        '        <li>' +
        '          El pin de dirección. Decide el sentido de giro del motor. El sentido de giro' +
        '          lo decide un único pin que controla la dirección de todos los motores. ' +
        '          Ese pin se define de forma global y no forma parte de esta configuración. ' +
        '          Monta tu máquina de forma que ese pin esté conectado a la lógica de dirección de todos ' +
        '          tus motores.' +
        '        </li>' +
        '        <li>' +
        '          Es muy probable que tu controlador de motor tenga más pines (resolución de paso/sleep/...). ' +
        '          ¡Configúralos de forma fija en el hardware!' +
        '        </li>' +
        '      </ul>' +
        '<b>Importante:</b> en la placa local de la Raspberry Pi, los números de pin no corresponden necesariamente ' +
        '        a los números GPIO, sino a los números BCM. BCM se refiere al número de "canal SOC de Broadcom", que es la numeración interna ' +
        '        del chip que usa la Raspberry Pi. ' +
        '        Estos números han cambiado entre versiones de la placa. Este enlace puede ayudarte:'
    },
    pump_setup_stepper_calibration: {
      acceleration_label: 'Aceleración',
      acceleration_desc: 'El campo de aceleración indica lo rápido que debe acelerar o frenar el motor. ' +
        'Si la aceleración es demasiado alta, el motor puede saltarse pasos al acelerar o dar pasos de más al frenar. ' +
        'La aceleración se indica en pasos por segundo al cuadrado.',
      max_steps_per_second_label: 'Máx. pasos por segundo',
      max_steps_per_second_desc: '<p>' +
        '        El campo "Máx. pasos por segundo" indica lo rápido que debe girar el motor como máximo. ' +
        '        Una vuelta suele dividirse en 200 pasos. Esto puede variar según el motor y la configuración ' +
        '        del controlador.' +
        '        Si el valor es demasiado alto, puede que el motor no dé abasto y se salte pasos o incluso no gire. ' +
        '        Si el valor es demasiado bajo, el motor girará más despacio de lo necesario.<br>' +
        '      </p>' +
        '      <p>' +
        '        La regla es:' +
        '      </p>' +
        '      <ul>' +
        '        <li>más alto = motor más rápido</li>' +
        '        <li>más bajo = motor más lento</li>' +
        '      </ul>',
      steps_per_cl_label: 'Pasos por cl',
      steps_per_cl_desc: 'Este campo indica cuántos pasos debe dar el motor para bombear un cl.'
    },
    glass_form: {
      name: 'Nombre',
      size: 'Tamaño (en ml)',
      empty_weight: 'Peso en vacío (en g)',
      default_checkbox: 'Predeterminado',
      use_for_single_ingredients_checkbox: 'Usar para ingredientes sueltos',
      load_cell_measure_btn_label: 'Medir'
    },
    event_action_editor_form: {
      comment_label: 'Comentario',
      execution_groups: {
        label: 'Grupos de ejecución',
        write_to_create: 'Escribe para crear un grupo...',
        create_new: '<b>Crear nuevo:</b> {group}'
      },
      trigger_label: 'Disparador',
      action: {
        label: 'Acción',
        select_action: 'Elige una acción para ver sus opciones...',
        options: {
          call_url: 'Llamar a URL',
          audio: 'Reproducir audio',
          python: 'Ejecutar script de Python',
          nothing: 'No hacer nada'
        },
        call_url: {
          request_method_label: 'Método de petición',
          url_label: 'URL'
        },
        audio: {
          file_label: 'Audio (máx. 20 MB)',
          volume: 'Volumen {nr}%',
          output_device_label: 'Dispositivo de salida',
          on_repeat_label: 'En bucle'
        },
        python: {
          desc: 'Ejecuta un archivo de Python con Python 3. ' +
            'También puedes ver en tiempo real la salida de consola de tu programa.',
          install_lib_tip: 'Puedes instalar bibliotecas nuevas con <b>&#60;carpeta raíz&#62;/venv/bin/pip3 install &#60;biblioteca&#62;</b>, donde "carpeta raíz" es la carpeta que contiene el archivo jar de cocktailpi. Ten en cuenta que la carpeta venv solo se crea después de escanear las bibliotecas de Python con el botón de abajo o de ejecutar un script de Python mediante el sistema de eventos.',
          fetching_libs: 'Obteniendo bibliotecas',
          lib_list_lib: 'Biblioteca',
          lib_list_version: 'Versión',
          no_libs_found: 'No hay bibliotecas instaladas',
          python_file_label: 'Python (máx. 20 MB)'
        },
        nothing: {
          desc: 'Esta acción no hace nada. Pero cancela otras acciones en marcha que no compartan grupos de ejecución con ella.'
        }
      },
      installed_libs_label: 'Bibliotecas de Python instaladas',
      execution_groups_help: {
        headline: 'Grupos de ejecución',
        intro: 'Las acciones del mismo grupo de ejecución pueden ejecutarse a la vez. Hay 2 casos:',
        no_group_title: 'Una acción no tiene grupo de ejecución:',
        no_group_text: 'La acción no cancela ninguna acción en marcha. Tampoco la cancelan otras acciones que se inician. Solo se cancela si se ejecuta por segunda vez.',
        shared_group_title: 'La acción comparte un grupo de ejecución con otra acción:',
        shared_group_text: 'La acción cancela todas las demás acciones en marcha (excepto las que no tienen grupo de ejecución) que no compartan ningún grupo de ejecución con ella. También se cancela si se ejecuta por segunda vez. Las acciones con grupos de ejecución en común pueden ejecutarse a la vez.'
      }
    },
    cocktail_progress_toast: {
      region_label: 'Progreso del cóctel',
      show_details_label: 'Ver detalles',
      minimize_btn_label: 'Minimizar',
      expand_btn_label: 'Ver progreso',
      close_btn_label: 'Cerrar',
      state: {
        running: 'Preparando el cóctel',
        manual_ingredient_add: 'Añadir a mano',
        manual_action_required: 'Acción necesaria',
        finished: 'El cóctel está listo',
        cancelled: 'Preparación cancelada',
        error: 'Preparación fallida'
      },
      cta_btn_label: 'Ver'
    },
    cocktail_progress_dialog: {
      headline: 'Cóctel en preparación',
      close_btn_label: 'Cerrar',
      show_recipe_btn_label: 'Ver receta',
      cancel_btn_label: 'Cancelar',
      continue_btn_label: 'Continuar',
      tare_btn_label: 'Tarar',
      automatic_label: 'Añadido automáticamente',
      manual_label: 'Añadir a mano',
      instruction_label: 'Instrucción',
      scale_label: 'Báscula',
      error_hint: 'Revisa las bombas y los ingredientes y vuelve a intentarlo.',
      scale_over: '{over} g de más',
      steps_done: '{n} paso completado | {n} pasos completados',
      steps_more: '{n} paso más | {n} pasos más',
      scale_target: 'de {target} g'
    },
    donation_disclaimer: {
      headline: '¡Necesito tu apoyo!',
      headline_caption: 'Desplázate hacia abajo para cerrar',
      donate_paypal_btn_label: 'Donar con PayPal',
      donate_github_btn_label: 'Donar con GitHub Sponsors',
      headline_2: 'Este software es gratuito, ¡pero se agradecen las donaciones!',
      introduction: 'Este software es gratuito, pero aun así ha costado y sigue costando mucho tiempo desarrollarlo y mantenerlo. ' +
        'El desarrollador de CocktailPi (yo) lo desarrolla en su tiempo libre.',
      main_text: '<p>Aquí tienes algunas razones más para donar:</p>' +
        '            <ul>\n' +
        '              <li>\n' +
        '                Quienes usan este software suelen gastar mucho dinero en hardware (una Raspberry Pi, bombas, una carcasa,\n' +
        '                ...).\n' +
        '                Sin embargo, ese hardware no funcionaría si no existiera el software CocktailPi.\n' +
        '              </li>\n' +
        '              <li>\n' +
        '                Quizá pienses que ya donará otra persona, pero por desgracia los demás piensan lo mismo. Antes de añadir este\n' +
        '                aviso recibí unos 50€ en donaciones en dos años\n' +
        '              </li>\n' +
        '              <li>\n' +
        '                Normalmente no recibo ningún comentario sobre el software. No recopila ningún dato. No tengo ni idea de cuántas\n' +
        '                personas lo usan.\n' +
        '                Una donación y también las "estrellas" en GitHub me dan una respuesta positiva y me motivan a seguir trabajando en\n' +
        '                CocktailPi.\n' +
        '              </li>\n' +
        '              <li>\n' +
        '                Desarrollar este software cuesta dinero. Como desarrollador, a menudo compro hardware solo para probar\n' +
        '                si funcionaría con el dispositivo y si tiene sentido.\n' +
        '              </li>\n' +
        '            </ul>' +
        '            <p>\n' +
        '              Donar es totalmente voluntario. El software sigue siendo gratuito, pero tu aportación\n' +
        '              demuestra que valoras el trabajo y la dedicación que ha hecho falta para desarrollarlo.\n' +
        '              Una donación también me motiva a seguir mejorando y ampliando las funciones del software.\n' +
        '            </p>\n' +
        '            <p>\n' +
        '              Puedes donar con GitHub Sponsors o PayPal. Elige la cantidad que creas que vale\n' +
        '              el software para ti.\n' +
        '              También puedes hacer donaciones mensuales si quieres apoyarme a mí y a mi trabajo durante un tiempo.\n' +
        '            </p>',
      action_box: {
        donated: {
          headline: '¡Gracias por tu donación!',
          caption: 'Tu apoyo mantiene vivo CocktailPi.',
          close_btn: 'Cerrar aviso',
          revert_btn: 'Quiero que me lo recuerdes'
        },
        not_donated: {
          headline: '¡Muchísimas gracias!',
          donated_btn: 'He donado / No recordar',
          close_btn: 'No, recuérdamelo luego'
        },
        lying_is_no_nice: {
          headline: 'Se siente mejor pulsar este botón cuando has hecho una donación.',
          confirm_btn: 'Confirmar',
          checkbox: 'No quiero volver a ver este aviso',
          go_back: 'Volver'
        }
      }
    },
    settings_appearance: {
      language: 'Idioma del sistema',
      recipe_page_size: 'Recetas por página',
      recipe_page_size_option: '{nr} recetas',
      save_btn_label: 'Guardar',
      notifications: {
        settings_updated: '¡Ajustes actualizados!'
      },
      kioskKeyboard: {
        headline: 'Teclado en pantalla (quiosco)',
        enable_label: 'Activar',
        layout_label: 'Distribución del teclado'
      },
      colors: {
        interface: {
          headline: 'Colores de la interfaz',
          header: 'Cabecera',
          sidebar: 'Barra lateral',
          background: 'Fondo',
          btn_primary: 'Botón / Principal',
          btn_navigation_active: 'Botón / Navegación activa',
          card_header: 'Tarjeta / Cabecera',
          card_body: 'Tarjeta / Cuerpo',
          card_item_group: 'Tarjeta / Grupo de elementos'
        },
        simple_view: {
          headline: 'Colores de la vista simple',
          header: 'Cabecera + pie',
          sidebar: 'Barra lateral',
          background: 'Fondo',
          btn_primary: 'Botón / Principal',
          btn_navigation: 'Botón / Navegación',
          btn_navigation_active: 'Botón / Navegación activa',
          cocktail_progress: 'Banner de progreso',
          card: 'Tarjeta'
        }
      },
      set_light_btn_label: 'Claro',
      set_dark_btn_label: 'Oscuro',
      reset_btn_label: 'Restablecer'
    },
    collection_selection_table: {
      col: {
        name: 'Nombre',
        description: 'Descripción',
        size: 'N.º recetas'
      },
      page_select_all: 'Seleccionar toda la página',
      page_deselect_all: 'Deseleccionar la página',
      search_label: 'Buscar colecciones...',
      no_collections_found: 'No se encontraron colecciones',
      available_collections: 'Colecciones disponibles'
    },
    recipe_selection_table: {
      col: {
        name: 'Nombre',
        categories: 'Categorías',
        ingredient_count: 'Ingredientes',
        alcohol_free: 'Sin alcohol',
        alcohol_free_yes: 'Sí',
        alcohol_free_no: 'No'
      },
      page_select_all: 'Seleccionar toda la página',
      page_deselect_all: 'Deseleccionar la página',
      search_label: 'Buscar recetas...',
      no_recipes_found: 'No se encontraron recetas',
      available_recipes: 'Recetas disponibles',
      loading_recipes: 'Cargando recetas...'
    },
    app_socket: {
      connection_lost: '¡Conexión perdida! Reconectando en: {seconds}',
      reconnect_btn_label: 'Reconectar ya'
    },
    color_selector_field: {
      pick_btn_label: 'Elegir'
    },
    cocktail_progress_bar: {
      done: '¡Listo!',
      cancelled: '¡Cancelado!',
      error: '¡Error!',
      manual_action: '¡Acción manual necesaria! ({progress}%)'
    },
    gpio_selector: {
      board_label: 'Placa',
      loading_boards: 'Cargando placas...',
      select_board_first: 'Elige primero una placa.',
      loading_pins: 'Cargando pines...'
    },
    recipe_fabricable_icon: {
      fully_automatic: 'Automático',
      semi_automatic: 'Semiautomático',
      missing: 'Faltan ingredientes',
      fully_automatic_tooltip: '¡El cóctel se puede preparar automáticamente!',
      semi_automatic_tooltip: '¡Algunos ingredientes hay que añadirlos a mano!',
      missing_tooltip: '¡Faltan ingredientes!'
    },
    settings_updater: {
      check_btn_label: 'Buscar actualización',
      update_available: 'Actualización disponible:',
      perform_btn_label: 'Instalar actualización',
      no_update: '¡No hay actualizaciones! Ya tienes la versión más reciente. :)',
      performing: '¡Instalando actualización!',
      do_not_power_down: '¡No apagues el sistema!'
    },
    settings_wifi: {
      not_available: 'La configuración Wi-Fi no está disponible en este sistema. Necesita NetworkManager (Raspberry Pi OS Bookworm o posterior).',
      status_headline: 'Estado',
      wifi_label: 'Wi-Fi',
      lan_label: 'LAN',
      hotspot_label: 'Punto de acceso',
      wifi_connected: 'Conectado a {ssid}',
      not_connected: 'No conectado',
      hotspot_active: 'Activo: {ssid}',
      hotspot_password: 'contraseña: {password}',
      hotspot_off: 'Desactivado',
      hotspot_hint: 'Si CocktailPi no tiene conexión de red (ni Wi-Fi ni LAN) durante 2 minutos, abre su propio punto de acceso Wi-Fi para que puedas configurar el Wi-Fi desde un móvil. En cuanto una red guardada vuelve a estar al alcance, se conecta de nuevo a ella. Un punto de acceso iniciado aquí sigue activo, también tras un reinicio y con conexión de red, hasta que lo detengas.',
      new_password_btn_label: 'Nueva contraseña',
      password_dialog: {
        headline: '¿Dar una nueva contraseña al punto de acceso?',
        text: 'Los dispositivos conectados al punto de acceso tienen que volver a conectarse con la nueva contraseña.'
      },
      start_hotspot_btn_label: 'Iniciar punto de acceso',
      stop_hotspot_btn_label: 'Detener punto de acceso',
      networks_headline: 'Redes al alcance',
      scan_btn_label: 'Buscar',
      no_networks: 'No se han encontrado redes',
      connected_badge: 'Conectado',
      known_badge: 'Guardada',
      known_headline: 'Redes guardadas',
      no_known: 'No hay redes guardadas',
      abort_btn_label: 'Cancelar',
      connect_dialog: {
        headline: 'Conectar a {ssid}',
        password_label: 'Contraseña',
        password_rule: 'De 8 a 63 caracteres',
        saved_password: 'Se usa la contraseña guardada.',
        open_network: 'Esta red no está protegida con contraseña.',
        hotspot_warning: 'Esto desactiva el punto de acceso: los dispositivos conectados a él pierden la conexión con CocktailPi.',
        connect_btn_label: 'Conectar'
      },
      forget_dialog: {
        headline: '¿Olvidar {ssid}?',
        text: 'CocktailPi borra la contraseña guardada y ya no se conecta a esta red.',
        forget_btn_label: 'Olvidar'
      },
      notifications: {
        forgotten: 'Red olvidada',
        hotspot_started: 'Punto de acceso iniciado',
        hotspot_stopped: 'Punto de acceso detenido',
        hotspot_password_reset: 'El punto de acceso tiene una nueva contraseña'
      }
    },
    hotspot: {
      menu_item: 'Punto de acceso {ssid}',
      headline: 'Punto de acceso de CocktailPi',
      text: 'CocktailPi no tiene conexión de red y ha abierto su propio Wi-Fi. Conecta tu móvil a él para configurar el Wi-Fi.',
      text_manual: 'CocktailPi ha abierto su propio Wi-Fi. Conecta tu móvil a él para acceder a CocktailPi.',
      step_join: '1. Conéctate al Wi-Fi',
      step_setup: '2. Abre la página de configuración',
      step_open: '2. Abre CocktailPi',
      ssid_label: 'Red',
      password_label: 'Contraseña',
      setup_hint: 'Inicia sesión como administrador y elige tu Wi-Fi.',
      change_wifi_btn_label: 'Configurar Wi-Fi',
      close_btn_label: 'Cerrar'
    },
    pump_setup_valve_calibration: {
      explanation: 'Una válvula usa la célula de carga integrada para medir la cantidad de líquido servida. Una vez configurada la célula de carga, no hace falta ajustar más la unidad de servido. Aun así, aquí puedes probar la precisión de tu montaje.',
      not_set_up: '¡La célula de carga <b>no</b> está configurada ni calibrada!',
      not_calibrated: '¡La célula de carga está configurada, pero <b>no</b> calibrada!',
      ready: '¡La célula de carga está configurada y calibrada!',
      setup_btn_label: 'Configurar célula de carga'
    }
  },
  constants: {
    recipe_order_options: {
      name_asc: 'Nombre (A-Z)',
      name_desc: 'Nombre (Z-A)',
      last_update_asc: 'Más antiguas primero',
      last_update_desc: 'Más recientes primero'
    },
    event_action_trigger_display_names: {
      cocktail_prod_started: 'Preparación de cóctel iniciada',
      cocktail_prod_manual_interaction_requested: 'Preparación de cóctel: acción manual requerida',
      cocktail_prod_manual_interaction_completed: 'Preparación de cóctel: acción manual completada',
      cocktail_prod_finished: 'Preparación de cóctel terminada',
      cocktail_prod_canceled: 'Preparación de cóctel cancelada',
      application_started: 'Aplicación iniciada'
    }
  }
}
