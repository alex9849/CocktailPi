export default {
  errors: {
    field_required: 'Obligatoire',
    not_valid_url: 'URL non valide',
    min_letters: 'Min. {nr} caractères',
    max_letters: 'Max. {nr} caractères',
    min_metric: 'Min. {nr} {metric}',
    max_metric: 'Max. {nr} {metric}',
    positive: 'Doit être positif'
  },
  header: {
    machine_name: 'CocktailPi',
    profile: {
      profile_btn_label: 'Profil',
      reload_btn_label: 'Recharger',
      switch_user_btn_label: 'Changer d’utilisateur',
      logback_btn_label: 'Revenir',
      logout_btn_label: 'Déconnexion'
    },
    event_mode_chip: 'Mode événement : {name}',
    event_mode_tooltip: 'Mode événement « {name} » : seuls les admins voient toutes les recettes. Cliquez pour modifier.'
  },
  simple_header: {
    machine_name: 'CocktailPi',
    leave_sv_btn_label: 'Quitter la vue simple',
    go_to_cocktail_progress_btn_label: 'Voir les détails >>',
    switch_user_btn_label: 'Changer d’utilisateur',
    logback_btn_label: 'Revenir',
    leave_sv_dialog: {
      headline: 'Quitter la vue simple ?',
      yes_btn_label: 'Oui',
      no_btn_label: 'Non'
    },
    options_btn_label: 'Options'
  },
  simple_footer: {
    collections_btn_label: 'Collections',
    recipes_btn_label: 'Recettes',
    ingredients_btn_label: 'Ingrédients'
  },
  common: {
    pump_fallback_name: 'Pompe n°{id}',
    close: 'Fermer',
    ok: 'OK',
    save: 'Enregistrer',
    abort: 'Annuler',
    delete: 'Supprimer',
    unknown: 'Inconnu',
    in_use: '(Utilisé)',
    optional: 'Facultatif',
    pi4j_pins_link: 'Pi4J - Comprendre les broches'
  },
  layout: {
    full_layout: {
      sidebar: {
        me: {
          label: 'Moi',
          dashboard: 'Tableau de bord',
          simple_view: 'Vue simple',
          bar: 'Bar',
          shopping_advisor: 'Conseiller d’achat',
          collections: 'Collections',
          my_recipes: 'Mes recettes',
          order_history: 'Historique'
        },
        cocktails: {
          label: 'Cocktails',
          category_all: 'Tous',
          ingredients: 'Ingrédients'
        },
        administration: {
          label: 'Administration',
          user_mgmt: 'Utilisateurs',
          ingredient_mgmt: 'Ingrédients',
          category_mgmt: 'Catégories',
          gpio_mgmt: 'GPIO',
          pump_mgmt: 'Pompes',
          glass_mgmt: 'Verres',
          event_mgmt: 'Événements',
          system_mgmt: 'Système',
          import_export: 'Transfert'
        }
      },
      donate_btn_label: 'Faire un don',
      menu_btn_label: 'Menu'
    }
  },
  page: {
    order_statistics: {
      headline: 'Statistiques',
      last_days: '{nr} jours',
      custom_range: 'Personnalisé',
      dispensed_headline: 'Ingrédients versés',
      top_recipes_headline: 'Les plus commandés',
      no_orders: 'Aucune commande sur cette période'
    },
    order_history: {
      headline: 'Historique des commandes',
      tab_history: 'Historique',
      count: '{n} commande | {n} commandes',
      refresh_btn_label: 'Actualiser',
      repeat_btn_label: 'Refaire',
      no_orders: 'Aucune commande pour l’instant',
      deleted_user: 'Utilisateur supprimé',
      boost: 'Boost {nr} %',
      state: {
        finished: 'Terminée',
        cancelled: 'Annulée',
        error: 'Échec'
      }
    },
    login: {
      demo_hint: 'Connexion démo : {username} / {password}',
      demo_hint_password_only: 'Mot de passe démo : {password}',
      login_btn_label: 'Connexion',
      headline: 'Connexion',
      password_field_label: 'Mot de passe',
      username_field_label: 'Nom d’utilisateur',
      remember_me_label: 'Se souvenir de moi',
      notifications: {
        switched_to_user: 'Connecté en tant que : {username}',
        switched_back_to_user: 'De retour en tant que : {username}'
      },
      errors: {
        credentials_invalid: 'Nom d’utilisateur ou mot de passe incorrect !',
        server_unreachable: 'Impossible de joindre le serveur !'
      },
      server_address_label: 'Adresse du serveur'
    },
    bar: {
      headline: 'Ingrédients disponibles',
      add_btn_label: 'Ajouter un ingrédient',
      refresh_btn_label: 'Actualiser',
      owned_table: {
        nr_ingredients_owned: '{nrIngredients} ingrédient(s) au total',
        no_data_msg: 'Aucun ingrédient ajouté',
        columns: {
          ingredient: 'Ingrédient',
          alc_content: 'Teneur en alcool',
          actions: 'Actions'
        },
        delete_btn_tooltip: 'Supprimer'
      },
      add_dialog: {
        headline: 'Ajouter un ingrédient',
        ingredient_selector_label: 'Ingrédient',
        abort_btn_label: 'Annuler',
        save_btn_label: 'Enregistrer',
        required_error: 'Obligatoire'
      },
      notifications: {
        ingredient_added: 'Ingrédient ajouté',
        ingredient_removed: 'Ingrédient retiré'
      }
    },
    403: {
      go_home_btn_label: 'Accueil',
      message: 'Vous n’avez pas l’autorisation de voir cette page.'
    },
    404: {
      go_home_btn_label: 'Accueil',
      message: 'Oups. Il n’y a rien ici...'
    },
    shopping_advisor: {
      headline: 'Conseiller d’achat',
      mode_shopping: 'Que dois-je acheter ?',
      mode_shopping_short: 'Acheter',
      mode_pumps: 'Que dois-je brancher ?',
      mode_pumps_short: 'Brancher',
      mode_analysis: 'Que faut-il à mes recettes ?',
      mode_analysis_short: 'Recettes',
      no_recipes: 'Il n’y a pas encore de recettes.',
      empty_scope: 'Cette collection ou catégorie ne contient aucune recette.',
      show_all: 'Tout afficher ({nr})',
      optimal: 'Meilleure combinaison possible',
      example: 'p. ex. {item}',
      undo: 'Annuler',
      group: 'Groupe',
      pumpable: 'Pompable',
      by_hand: 'À ajouter à la main',
      status: {
        on_pump: 'Sur pompe',
        in_bar: 'Dans le bar',
        missing: 'Manquant'
      },
      scope: {
        label: 'Recettes',
        all: 'Toutes les recettes',
        collection: 'Collections',
        category: 'Catégories'
      },
      shopping: {
        count_label: 'Ingrédients à acheter',
        title: 'Avec ces {count} ingrédients, vous pouvez réaliser {gain} recette de plus | Avec ces {count} ingrédients, vous pouvez réaliser {gain} recettes de plus',
        title_one: 'Avec cet ingrédient, vous pouvez réaliser {gain} recette de plus | Avec cet ingrédient, vous pouvez réaliser {gain} recettes de plus',
        unused: 'Seul {nr} ingrédient fait la différence. | Seuls {nr} ingrédients font la différence.',
        nothing_to_buy: 'Rien à acheter pour ces recettes.',
        unlocks: 'Permet {nr} recette | Permet {nr} recettes',
        unlocks_after: 'Après {steps}, permet en plus {nr} recette | Après {steps}, permet en plus {nr} recettes',
        together: 'Utile seulement ensemble',
        add_to_bar: 'Ajouter à mon bar',
        added: 'Ajouté à votre bar : {name}',
        exclude: 'Exclure',
        excluded: 'Exclus :',
        almost_headline: 'Il ne manque qu’un ingrédient',
        completes: 'complète {nr} recette | complète {nr} recettes'
      },
      pumps: {
        free_label: 'Pompes à remplir ({free} libres sur {total})',
        only_owned_label: 'Uniquement les ingrédients de mon bar',
        all_in_use: 'Toutes les pompes ({total}) sont occupées. | Toutes les pompes ({total}) sont occupées.',
        pump_mgmt_btn: 'Pompes',
        title: 'Branchez ces {count} ingrédients et {gain} recette de plus devient entièrement automatique | Branchez ces {count} ingrédients et {gain} recettes de plus deviennent entièrement automatiques',
        title_one: 'Branchez cet ingrédient et {gain} recette de plus devient entièrement automatique | Branchez cet ingrédient et {gain} recettes de plus deviennent entièrement automatiques',
        new_suffix: 'dont {nr} impossible auparavant | dont {nr} impossibles auparavant',
        caption: '{after} recettes sur {total} entièrement automatiques (actuellement {before})',
        nothing: 'Aucun ingrédient ne rend une autre recette réalisable.',
        nothing_owned: 'Aucun ingrédient de votre bar ne rend une autre recette réalisable.',
        free_pump: 'Pompe libre {nr}',
        automatic: 'automatise {nr} recette | automatise {nr} recettes',
        automatic_new: 'automatise {nr} recette (nouvelles : {new}) | automatise {nr} recettes (nouvelles : {new})',
        source_buy: 'Acheter',
        source_in_bar: 'Du bar',
        connect_btn: 'Brancher sur une pompe',
        buying_no_better: 'Acheter n’améliorerait rien ici.',
        free_left: '{nr} pompe reste libre. | {nr} pompes restent libres.',
        rule: 'Les ingrédients pompables ne comptent que s’ils sont sur une pompe.',
        recipes_headline: 'Toutes les recettes de la sélection',
        newly_automatic: 'Deviennent entièrement automatiques',
        newly_possible: 'Réalisables pour la première fois',
        already_automatic: 'Déjà entièrement automatiques',
        more_pumps: 'Nécessitent plus de pompes',
        unreachable: 'Nécessitent un ingrédient à ajouter à la main que vous n’avez pas',
        unreachable_owned: 'Nécessitent des ingrédients absents de votre bar'
      },
      connect: {
        title: 'Brancher {name}',
        save: 'Brancher',
        abort: 'Annuler',
        pump: 'Pompe libre',
        buy_hint: 'Branchez {name} après l’achat ; d’ici là, le niveau reste à 0.',
        filling_label: 'Niveau de la pompe en ml',
        filling_hint: 'Laissez 0 si la bouteille n’est pas encore branchée ; vous pourrez le définir plus tard sur la pompe.'
      },
      selection: {
        headline: 'Choisir des recettes',
        selected: '{selected} recettes sur {total} sélectionnées',
        change: 'Modifier',
        search_label: 'Rechercher',
        category_label: 'Catégorie',
        collection_label: 'Collection',
        select_filtered: 'Sélectionner les {nr} affichées',
        deselect_filtered: 'Désélectionner les affichées'
      },
      analysis: {
        empty: 'Sélectionnez des recettes pour voir ce dont elles ont besoin.',
        title: '{missing} recettes sur {total} ne sont pas encore réalisables',
        title_all: 'Les {total} recettes sont réalisables',
        caption: '{automatic} automatiquement · {withBar} avec votre bar',
        missing: 'Manquant : {ingredients}',
        makeable_headline: 'Recettes réalisables',
        recipes_automatic: 'Réalisables automatiquement',
        recipes_with_bar: 'Réalisables avec votre bar',
        ingredients_headline: 'Ingrédients',
        filter_all: 'Tous',
        filter_missing: 'Manquants',
        filter_available: 'Disponibles',
        used_in: 'Dans {nr} recette | Dans {nr} recettes',
        pumps_line: 'Entièrement automatique : {pumps} pompe | Entièrement automatique : {pumps} pompes',
        pumps_caption: 'pour {recipes} recettes · {connected} branchées · vous en avez {total}',
        pumps_none_automatable: 'Aucune de ces recettes n’est réalisable entièrement automatiquement.'
      }
    },
    collections: {
      headline: 'Mes collections',
      add_btn_label: 'Créer une collection',
      refresh_btn_label: 'Actualiser',
      no_collections_msg: 'Aucune collection trouvée !',
      create_dialog: {
        headline: 'Créer une collection',
        name_field_label: 'Nom',
        abort_btn_label: 'Annuler',
        create_btn_label: 'Créer'
      },
      default_description: 'Ma collection'
    },
    recipes: {
      my_recipes_headline: 'Mes recettes',
      all_recipes_headline: 'Recettes publiques',
      create_recipe_btn_label: 'Créer une recette',
      refresh_btn_label: 'Actualiser'
    },
    ingredient_recipes: {
      headline: 'Ingrédients sur pompes',
      no_ingredients_available: 'Aucun ingrédient attribué à une pompe !',
      recipe: {
        ml_left: 'Reste {nr} ml',
        alc_content: '{nr} % d’alcool'
      }
    },
    user_mgmt: {
      headline: 'Gestion des utilisateurs',
      default_user_off_note: 'La connexion automatique sera désactivée',
      create_user_btn_label: 'Créer un utilisateur',
      login_with_password_only_label: 'Connexion par mot de passe uniquement',
      refresh_users_btn_label: 'Actualiser',
      edit_user_btn_tooltip: 'Modifier',
      delete_user_btn_tooltip: 'Supprimer',
      user_table: {
        nr_users: '{nr} utilisateur(s) au total',
        columns: {
          username: 'Nom d’utilisateur',
          active: 'Actif',
          role: 'Rôle',
          default_user_local: 'Connexion auto (locale)',
          default_user_remote: 'Connexion auto (à distance)',
          actions: 'Actions'
        }
      },
      delete_dialog: {
        headline: 'L’utilisateur suivant sera supprimé :'
      }
    },
    ingredient_mgmt: {
      headline: 'Gestion des ingrédients',
      help_dialog: {
        ingredients: {
          headline: 'Ingrédients :',
          text: 'Les ingrédients sont des produits concrets que l’on peut verser directement dans un verre et acheter au ' +
            'supermarché. Un ingrédient peut généralement être attribué à une pompe. '
        },
        groups: {
          headline: 'Groupes d’ingrédients :',
          text: ' Les groupes d’ingrédients regroupent plusieurs « ingrédients enfants » ou d’autres groupes d’ingrédients. ' +
            'Les recettes peuvent contenir des groupes d’ingrédients. Avant de commander une telle recette, il faut remplacer ce ' +
            'groupe par un ingrédient qui en fait partie. Le logiciel le fait automatiquement ' +
            'pour l’utilisateur si un tel ingrédient est attribué à une pompe ou marqué comme présent dans le « Bar ». ' +
            'Les ingrédients sur pompes sont prioritaires.\n' +
            '\n' +
            'Exemple : vous avez un ingrédient précis appelé « Whisky 08/15 ». Ce whisky est classé dans le ' +
            'groupe d’ingrédients « Bourbon ». Le groupe « Bourbon » fait lui-même partie de la catégorie plus large ' +
            '« Whisky ». Il existe un autre groupe enfant de « Whisky » appelé « Scotch ».\n' +
            '\n' +
            'Vous avez ajouté « Whisky 08/15 » à votre bar. Grâce à cette structure hiérarchique, ' +
            'CocktailPi sait désormais que « Whisky 08/15 » peut servir non seulement dans les recettes qui ' +
            'demandent précisément cet ingrédient, mais aussi dans toutes les recettes qui demandent un « Bourbon » ' +
            'ou un « Whisky » quelconque. En revanche, « Whisky 08/15 » ne peut pas remplacer un ingrédient dans les recettes qui ' +
            'exigent spécifiquement un « Scotch » ou d’autres ingrédients distincts. '
        },
        restriction_levels: {
          headline: 'Niveaux de restriction :',
          text: 'Les niveaux de restriction fonctionnent comme des habilitations et décident quels ingrédients un utilisateur peut utiliser. Les ingrédients du niveau "Public" sont disponibles pour tous. Un ingrédient d\'un niveau supérieur n\'est disponible que pour les utilisateurs de ce niveau ou d\'un niveau supérieur : un niveau plus élevé est plus restreint. Les utilisateurs au niveau "Public" ne peuvent utiliser que les ingrédients publics, les utilisateurs au niveau "Accès complet" et les administrateurs tout. Les recettes avec un ingrédient indisponible sont masquées.'
        },
        close_btn_label: 'Fermer'
      },
      restriction_levels: {
        headline: 'Niveaux de restriction'
      },
      ingredient_groups: {
        headline: 'Groupes d’ingrédients',
        create_btn_label: 'Créer un groupe',
        refresh_btn_label: 'Actualiser',
        group_table: {
          search_field_label: 'Rechercher',
          columns: {
            group: 'Groupe',
            alc_content: 'Teneur en alcool',
            parent_group: 'Groupe parent',
            actions: 'Actions'
          },
          edit_btn_tooltip: 'Modifier',
          delete_btn_tooltip: 'Supprimer'
        }
      },
      ingredients: {
        headline: 'Ingrédients',
        create_btn_label: 'Créer un ingrédient',
        refresh_btn_label: 'Actualiser',
        ingredient_table: {
          search_field_label: 'Rechercher',
          columns: {
            ingredient: 'Ingrédient',
            type: 'Type',
            alc_content: 'Teneur en alcool',
            bottle_size: 'Taille de bouteille',
            bottle_price: 'Prix de bouteille',
            unit: 'Unité',
            pump_time_multiplier: 'Multiplicateur de temps de pompe',
            parent_group: 'Groupe parent',
            actions: 'Actions'
          },
          edit_btn_tooltip: 'Modifier',
          delete_btn_tooltip: 'Supprimer'
        }
      }
    },
    category_mgmt: {
      headline: 'Gestion des catégories',
      create_btn_label: 'Créer une catégorie',
      refresh_btn_label: 'Actualiser',
      no_data_msg: 'Aucune catégorie trouvée !',
      delete_dialog: {
        headline: 'La ou les catégories suivantes seront supprimées :',
        ok_btn_label: 'Supprimer',
        abort_btn_label: 'Annuler'
      },
      category_table: {
        columns: {
          category: 'Catégorie',
          actions: 'Actions'
        },
        edit_btn_tooltip: 'Modifier',
        delete_btn_tooltip: 'Supprimer',
        nr_categories: '{nr} catégorie(s) au total'
      },
      notifications: {
        category_updated: 'Catégorie mise à jour',
        category_created: 'Catégorie créée',
        category_deleted: 'Catégorie supprimée'
      },
      create_dialog: {
        headline_edit: 'Modifier la catégorie',
        headline_create: 'Créer une catégorie',
        name_field_label: 'Nom',
        save_btn_label: 'Enregistrer',
        abort_btn_label: 'Annuler'
      }
    },
    gpio_mgmt: {
      headline: 'Gestion des GPIO',
      status_box: {
        headline: 'État',
        pin_box: {
          headline: 'Utilisation des pins',
          pin_usage: 'Pins utilisés :',
          gpio_boards: 'Cartes GPIO :'
        },
        i2c_box: {
          headline: 'I2C',
          configure_btn_label: 'Configurer',
          status: 'État :',
          sda_pin: 'Pin SDA :',
          scl_pin: 'Pin SCL :'
        }
      },
      local_gpio_box: {
        headline: 'GPIO locaux :',
        no_boards_found: 'Aucune carte trouvée !'
      },
      i2c_expander_box: {
        add_btn_label: 'Ajouter',
        headline: 'Extensions GPIO I2C :',
        i2c_disabled: 'I2C désactivé !',
        no_expanders_found: 'Aucune extension trouvée !'
      },
      delete_dialog: {
        headline: 'Supprimer {boardName} ?',
        ok_btn_label: 'Supprimer',
        abort_btn_label: 'Annuler'
      }
    },
    glass_mgmt: {
      headline: 'Gestion des verres',
      add_glass_btn_label: 'Créer un verre',
      refresh_btn_label: 'Actualiser',
      glass_table: {
        columns: {
          name: 'Nom',
          size: 'Contenance',
          empty_weight: 'Poids à vide',
          default: 'Par défaut',
          for_single_ingredients: 'Pour ingrédients seuls',
          actions: 'Actions'
        },
        edit_btn_tooltip: 'Modifier',
        delete_btn_tooltip: 'Supprimer',
        nr_glasses: '{nr} verres au total'
      },
      notifications: {
        glass_updated: 'Verre mis à jour',
        glass_created: 'Verre créé'
      },
      edit_dialog: {
        headline_create: 'Créer un verre',
        headline_edit: 'Modifier le verre'
      },
      help_dialog: {
        headline: 'Verres :',
        text: 'Les différents cocktails sont généralement servis dans différents types de verres, chacun avec sa propre contenance. ' +
          'Lors d’une commande, vous avez deux possibilités : indiquer la quantité de liquide ' +
          'que la machine doit verser, ou choisir un type de verre. Dans ce second cas, la machine ' +
          'verse automatiquement une quantité correspondant à la contenance du verre choisi.\n\n' +
          'La quantité de liquide à produire est toujours choisie par la personne qui commande. ' +
          'Il est toutefois possible d’attribuer à chaque recette un verre sélectionné par défaut.\n\n' +
          'Si aucun verre par défaut n’a été choisi pour une recette, le logiciel utilise automatiquement ' +
          'le verre défini comme « par défaut ».\n\n' +
          'Il est possible de verser des ingrédients seuls. Le verre par défaut de ces commandes peut aussi être choisi ' +
          'ici grâce à la propriété « Pour ingrédients seuls ».'
      },
      delete_dialog: {
        headline: 'Supprimer le verre ?'
      }
    },
    event_mgmt: {
      headline: 'Gestion des événements',
      add_btn_label: 'Ajouter une action',
      refresh_btn_label: 'Actualiser',
      delete_btn_label: 'Supprimer la sélection',
      action_table: {
        columns: {
          trigger: 'Déclencheur',
          description: 'Description',
          comment: 'Commentaire',
          groups: 'Groupes d’exécution',
          status: 'État',
          actions: 'Actions'
        },
        view_logs_btn_tooltip: 'Voir les logs',
        edit_btn_tooltip: 'Modifier',
        start_btn_tooltip: 'Démarrer',
        delete_btn_tooltip: 'Supprimer',
        state_running: 'En cours',
        state_stopped: 'Arrêtée',
        state_error: 'Erreur',
        kill_btn_label: 'Tuer le processus'
      },
      delete_dialog: {
        headline: 'Supprimer les actions ?'
      },
      edit_dialog: {
        headline_create: 'Créer une action',
        headline_edit: 'Modifier l’action'
      },
      notifications: {
        action_created: 'Action créée !',
        action_updated: 'Action mise à jour !'
      }
    },
    system_mgmt: {
      general_btn_label: 'Général',
      network_btn_label: 'Réseau',
      recipes_btn_label: 'Recettes',
      system: {
        headline: 'Gestion du système',
        shutdown_btn_label: 'Éteindre le système',
        reverse_proxy_headline: 'Proxy inverse',
        reverse_proxy_label: 'Derrière un reverse proxy',
        reverse_proxy_hint: 'Lit l’adresse du client dans l’en-tête X-Forwarded-For pour distinguer cet appareil des appareils distants (connexion auto). À activer uniquement si les appareils distants ne peuvent joindre CocktailPi que via le proxy.',
        shutdown_dialog: {
          headline: 'Éteindre ?',
          reboot_btn_label: 'Redémarrer',
          shutdown_btn_label: 'Éteindre',
          abort_btn_label: 'Annuler'
        }
      },
      wifi: {
        headline: 'Wi-Fi'
      },
      default_filter: {
        headline: 'Filtre par défaut',
        enable_btn_label: 'Activer',
        save_btn_label: 'Enregistrer',
        notifications: {
          settings_updated: 'Paramètres mis à jour !'
        }
      },
      appearance: {
        headline: 'Apparence'
      },
      event_mode: {
        headline: 'Mode événement',
        description: 'La collection choisie devient la carte : tout le monde, sauf les admins, ne voit et ne commande que ses recettes. Les collections et les ingrédients seuls sont masqués, les nouvelles recettes sont ajoutées à la collection.',
        enable_btn_label: 'Activer',
        collection_label: 'Carte (collection)',
        no_collections: 'Aucune collection pour l’instant',
        save_btn_label: 'Enregistrer',
        notifications: {
          settings_updated: 'Paramètres mis à jour !'
        }
      }
    },
    load_cell_mgmt: {
      headline: 'Capteur de poids',
      hardware_settings: {
        headline: 'Réglages du capteur de poids',
        enable_btn_label: 'Activer le capteur de poids',
        clk_pin_label: 'Pin CLK',
        dt_pin_label: 'Pin DT',
        save_btn_label: 'Enregistrer',
        cocktail_production_label: 'Préparation des cocktails',
        glass_detection_label: 'Vérifier la présence d’un verre dans la zone de service',
        glass_matching_label: 'Reconnaître le type de verre grâce au poids mesuré',
        save_and_return_btn_label: 'Enregistrer et revenir',
        update_success_message: 'Capteur de poids mis à jour'
      },
      calibration: {
        headline: 'Étalonnage',
        calibrated_batch_yes: 'OK',
        calibrated_batch_no: 'Manquant',
        next_btn_label: 'Suivant',
        zero_point: {
          headline: 'Étalonnage du zéro (sans poids)',
          text: 'Assurez-vous que la zone de service est vide. Appuyez sur Suivant pour enregistrer la mesure du zéro du capteur de poids.'
        },
        known_weight: {
          headline: 'Étalonnage avec poids connu',
          text: 'Placez un poids connu dans la zone de service. Saisissez sa valeur en grammes dans le champ. Appuyez sur Suivant pour enregistrer la réponse du capteur à ce poids connu.',
          ref_weight_field_label: 'Poids de référence (en g)'
        },
        validation: {
          headline: 'Test de validation',
          text: 'Placez un poids quelconque dans la zone de service. Appuyez sur Mesurer pour lire la réponse du capteur et la comparer au poids réel.',
          measure_btn_label: 'Mesurer',
          measure_field_label: 'Mesure',
          finish_and_return_btn_label: 'Terminer et revenir',
          start_over_btn_label: 'Recommencer'
        }
      }
    },
    power_limit_mgmt: {
      headline: 'Limite de puissance',
      hardware_settings: {
        headline: 'Réglages de la limite de puissance',
        enable_btn_label: 'Activer la limite de puissance',
        power_limit_label: 'Limite de puissance (en mW)',
        save_btn_label: 'Enregistrer',
        save_and_return_btn_label: 'Enregistrer et revenir',
        update_success_message: 'Limite de puissance mise à jour'
      }
    },
    simple_collections: {
      headline: 'Collections',
      no_collections_msg: 'Aucune collection trouvée !'
    },
    simple_recipes: {
      headline: 'Recettes',
      no_data_msg: 'Aucune recette trouvée !'
    },
    simple_ingredient_recipes: {
      headline: 'Ingrédients sur pompes',
      no_data_msg: 'Aucun ingrédient attribué à une pompe !'
    },
    simple_collection: {
      headline: 'Collection : {name}',
      no_data_msg: 'Aucune recette trouvée !'
    },
    simple_cocktail_progress: {
      no_cocktail_in_progress: 'Aucun cocktail en préparation !',
      back_btn_label: 'Retour',
      cancel_btn_label: 'Annuler la commande'
    },
    recipe_details: {
      breadcrumb: 'Recettes',
      edit_btn_label: 'Modifier',
      produce_btn_label: 'Préparer',
      delete_btn_label: 'Supprimer',
      glass_label: '({ml} ml) {glass}',
      no_alc_label: 'Sans alcool',
      alc_label: '{val} % vol.',
      alc_label_range: '{min_val}-{max_val} % vol.',
      description_headline: 'Description',
      glass_headline: 'Verre',
      alcohol_headline: 'Teneur en alcool',
      ingredients_headline: 'Ingrédients',
      category_headline: 'Catégories',
      more_btn_label: 'Plus d’actions',
      recipe_id: 'Recette n°{id}',
      owner: 'par {name} · modifiée le {date}',
      collections_headline: 'Collections',
      status_on_pump: 'Prêt',
      status_by_hand: '{n} à ajouter à la main',
      status_not_available: 'Impossible pour l’instant',
      status_missing: 'Manque : {names}',
      ingredient_by_hand: 'À ajouter à la main',
      ingredient_not_available: 'Non disponible',
      not_in_bar: 'pas dans le bar',
      notifications: {
        recipe_deleted: 'Recette supprimée'
      },
      delete_dialog: {
        headline: 'Voulez-vous vraiment supprimer cette recette ?',
        yes_btn_label: 'Supprimer',
        abort_btn_label: 'Annuler'
      }
    },
    recipe_edit: {
      headline_new: 'Ajouter une recette',
      headline_edit: 'Modifier la recette',
      form: {
        name: 'Nom',
        categories: 'Catégories',
        image: 'Image',
        remove_image: 'Supprimer l’image actuelle',
        desc: 'Description',
        default_glass: 'Verre par défaut'
      },
      save_btn_label: 'Créer',
      update_btn_label: 'Mettre à jour',
      abort_btn_label: 'Annuler'
    },
    user_editor: {
      limits: {
        title: 'Limites de consommation',
        hint: 'Seuls les liquides indiqués sont limités. Les autres ingrédients accessibles restent illimités.',
        ingredient: 'Ingrédient ou groupe',
        amount: 'Quantité',
        period: 'Période',
        daily: 'Quotidien',
        weekly: 'Hebdomadaire',
        monthly: 'Mensuel',
        add: 'Ajouter une limite',
        remove: 'Supprimer la limite',
        load_error: 'Impossible de charger les ingrédients.'
      },
      headline_edit: 'Modifier l’utilisateur',
      headline_profile: 'Mon profil',
      headline_create: 'Créer un utilisateur',
      form: {
        columns: {
          username: 'Nom d’utilisateur',
          password: 'Mot de passe',
          role: 'Rôle',
          locked: 'Bloqué',
          restriction_level: 'Niveau de restriction'
        },
        default_user: {
          checkbox_local: 'Connexion auto (locale)',
          checkbox_remote: 'Connexion auto (à distance)',
          idle_timeout_label: 'Retour à {username} après inactivité',
          idle_timeout_off: 'Désactivé',
          idle_timeout_minutes: '{minutes} min',
          admin_warning: 'Toute personne pouvant ouvrir CocktailPi obtient les droits d’admin sans mot de passe, p. ex. pour modifier les pompes, les ingrédients et les recettes ou pour éteindre le système.',
          super_admin_warning: 'Toute personne pouvant ouvrir CocktailPi obtient le contrôle total sans mot de passe, y compris GPIO, événements (scripts Python) et mises à jour.'
        },
        save_btn_label: 'Enregistrer',
        abort_btn_label: 'Annuler',
        edit_btn_label: 'Modifier',
        roles: {
          catalog: 'Catalogue',
          user: 'Utilisateur',
          recipe_creator: 'Créateur de recettes',
          pump_ingredient_editor: 'Éditeur pompes/ingrédients',
          admin: 'Admin',
          super_admin: 'Super-admin'
        }
      },
      notifications: {
        user_created: 'Utilisateur créé',
        user_updated: 'Utilisateur mis à jour',
        profile_updated: 'Profil mis à jour'
      }
    },
    i2c_mgmt: {
      headline: 'Configuration I2C',
      form: {
        enable_label: 'Activer I2C',
        sda_pin_label: 'Pin SDA',
        scl_pin_label: 'Pin SCL',
        save_btn_label: 'Enregistrer',
        abort_btn_label: 'Annuler'
      },
      tutorial: 'Lorsque I2C est activé, deux pins GPIO de la carte locale sont réservés aux lignes SDA et SCL du bus I2C. ' +
        'Certaines cartes disposent de plusieurs bus I2C. Le logiciel CocktailPi ne prend en charge qu’un seul bus I2C à la fois.\n' +
        'Le bus pris en charge est le périphérique ' +
        '<div class="q-badge flex inline items-center no-wrap q-badge--single-line q-badge--outline text-black" role="status">/sys/bus/i2c/devices/i2c-1</div> ' +
        'du système de fichiers Linux sous-jacent.\n' +
        'Sur un Raspberry Pi standard, les pins utilisés pour SDA et SCL sont normalement le <b>2 pour SDA</b> et le <b>3 pour SCL</b>\n' +
        '\n' +
        'Si les pins que vous voulez utiliser n’apparaissent pas ici, vérifiez qu’ils ne sont pas déjà attribués à autre chose.' +
        '<br><br>' +
        '<b>Les champs SDA et SCL n’ont aucune influence sur le bus sélectionné.</b>',
      configuration_warning: '<b><u>ATTENTION !!! :</b></u> Activer ou désactiver le bus I2C déclenche des commandes Unix qui configurent le bus ' +
        'I2C. Vérifiez que SDA et SCL sont correctement sélectionnés. Sinon, des pins risquent d’être utilisés à la fois comme pins normaux et comme pins I2C. L’application plantera !'
    },
    pump_setup: {
      headline: 'Assistant de configuration ({pumpName})',
      delete_btn_label: 'Supprimer la pompe',
      name: {
        handle: 'Nom',
        headline: 'Comment voulez-vous nommer votre pompe ?',
        pump_identifier_label: 'Nom de la pompe'
      },
      hw_pins: {
        handle: 'Pins matériels',
        headline: 'Choisissez les pins qui commandent la pompe'
      },
      calibration: {
        handle: 'Étalonner',
        headline: 'Étalonnez votre pompe',
        tube_capacity_label: 'Volume du tuyau (en ml)',
        tube_capacity_desc: 'Le volume du tuyau correspond à la quantité de liquide nécessaire pour remplir le tuyau qui relie ' +
          'le récipient à la sortie de votre machine à cocktails. Cette valeur sert à ' +
          'remplir précisément vos tuyaux avant de préparer une nouvelle boisson. ' +
          'Elle sert aussi à vider vos tuyaux (renvoyer le liquide dans le récipient) si la machine n’a pas ' +
          'été utilisée depuis un moment.',
        power_consumption_label: 'Consommation (en mW)',
        power_consumption_desc: 'Quelle puissance cette pompe consomme-t-elle ? CocktailPi ne fait tourner simultanément ' +
          'que le nombre de pompes que l’alimentation peut supporter. Ce paramètre n’a d’effet que si la fonction « Limite de puissance » est activée !',
        power_consumption_link_text: 'Configurer la limite',
        motor_tester: {
          headline: 'Test du moteur',
          disable_reason_parameter_missing: 'Paramètre de configuration de la pompe manquant !',
          stepper_desc: 'Ici, vous pouvez tester votre moteur et calculer le nombre de pas nécessaires pour pomper un cl. ' +
            'Le test fonctionne selon deux modes : ' +
            '<ul>' +
            '<li><b>Liquide :</b> indiquez au moteur la quantité de liquide à pomper.</li>' +
            '<li><b>Pas :</b> indiquez au moteur le nombre de pas à effectuer.</li>' +
            '</ul>' +
            'Le test permet de vérifier et d’affiner votre configuration.<br> ' +
            'Il peut aussi calculer le nombre de pas que le moteur doit effectuer pour pomper un cl. ' +
            'Pour cela, mesurez la quantité de liquide (en ml) pompée pendant le test, ' +
            'par exemple avec une balance. Vérifiez aussi que vos tuyaux sont remplis de liquide, car le test ' +
            'ne tient compte ni des tuyaux vides ni des bulles d’air ! Une fenêtre s’ouvre ensuite pour saisir vos mesures. ' +
            'Le test corrige alors la configuration en fonction de vos mesures.',
          dc_desc: 'Ici, vous pouvez tester votre moteur et calculer le temps nécessaire pour pomper un cl. ' +
            'Le test fonctionne selon deux modes :' +
            '<ul>\n' +
            '  <li><b>Liquide :</b> indiquez au moteur la quantité de liquide à pomper.</li>' +
            '  <li><b>Temps :</b> indiquez au moteur combien de temps il doit tourner.</li>' +
            '</ul>\n' +
            'Le test permet de vérifier et d’affiner votre configuration.<br>' +
            'Il peut aussi calculer la durée pendant laquelle le moteur doit tourner pour pomper un cl. ' +
            'Pour cela, mesurez la quantité de liquide (en ml) pompée pendant le test, ' +
            'par exemple avec une balance. Vérifiez aussi que vos tuyaux sont remplis de liquide, car le test ' +
            'ne tient compte ni des tuyaux vides ni des bulles d’air ! Une fenêtre s’ouvre ensuite pour saisir vos mesures. ' +
            'Le test corrige alors la configuration en fonction de vos mesures !',
          valve_desc: 'Ici, vous pouvez tester votre vanne et le capteur de poids. La quantité pompée est mesurée par le capteur de poids : seul le liquide versé dans le verre est compté. Contrairement aux pompes pas à pas ou DC, le liquide resté dans le tuyau n’est pas compté.'
        }
      },
      state: {
        handle: 'État',
        headline: 'État de la pompe',
        pumped_up_label: 'Amorcée',
        pumped_up_desc: 'Le champ « Amorcée » indique si les tuyaux d’une pompe sont remplis. ' +
          'S’ils ne sont pas remplis de liquide, la machine les remplit avant de préparer un cocktail. ' +
          'Ce champ sert aussi à déterminer de quelles pompes le liquide doit être renvoyé dans le ' +
          'récipient si la machine n’est pas utilisée pendant un certain temps.',
        filling_level_label: 'Niveau actuel',
        filling_level_desc: 'Le niveau actuel du récipient relié à la pompe. ' +
          'Ce champ permet de vérifier s’il reste assez de liquide ' +
          'pour préparer un cocktail d’une certaine taille.',
        ingredient_label: 'Ingrédient actuel',
        ingredient_desc: 'Facultatif : l’ingrédient actuellement relié à la pompe.'
      },
      caption_complete: 'Terminé',
      caption_optional: 'Facultatif',
      continue_step_btn_label: 'Continuer',
      go_back_step_btn_label: 'Retour',
      finish_setup_btn_label: 'Terminer',
      delete_dialog: {
        headline: 'Supprimer {name} ?',
        yes_btn_label: 'Supprimer'
      },
      notifications: {
        pump_deleted: 'Pompe supprimée : {name}'
      }
    },
    collection: {
      modify_recipes: 'Modifier les recettes',
      stop_modify_recipes: 'Terminer les modifications',
      delete: 'Supprimer la collection',
      add_recipe: 'Ajouter une recette',
      delete_dialog: {
        ok_btn_label: 'Supprimer',
        headline: 'Supprimer la collection « {name} » ?'
      },
      form: {
        name: 'Nom',
        image: 'Image',
        remove_img: 'Supprimer l’image actuelle',
        desc: 'Description',
        edit_btn_label: 'Modifier',
        save_btn_label: 'Enregistrer',
        abort_btn_label: 'Annuler'
      },
      notifications: {
        recipe_added: 'Recette ajoutée',
        recipe_removed: 'Recette retirée',
        collection_updated: 'Collection mise à jour'
      },
      breadcrumb: 'Collections'
    },
    transfer: {
      backup_btn_label: 'Sauvegarde',
      backup: {
        download: {
          headline: 'Télécharger une sauvegarde',
          text: 'Une copie complète de cette machine : recettes, ingrédients, pompes, réglages et utilisateurs (mots de passe uniquement chiffrés). Conservez-la pour revenir plus tard à cet état ou pour installer CocktailPi sur une nouvelle carte SD.',
          btn_label: 'Télécharger'
        },
        restore: {
          headline: 'Restaurer une sauvegarde',
          text: 'Remplace la base de données actuelle par la sauvegarde, utilisateurs compris. CocktailPi redémarre ensuite et vous vous connectez avec un compte de la sauvegarde.',
          btn_label: 'Choisir le fichier de sauvegarde',
          uploading: 'Envoi… {percent} %',
          last_restore_failed: 'La dernière restauration ({date}) a échoué. Les données précédentes ont été conservées.'
        },
        restored_notification: 'Sauvegarde restaurée. Connectez-vous avec un compte de la sauvegarde.',
        restore_dialog: {
          headline: 'Restaurer la sauvegarde ?',
          created: 'Créée le {date}',
          recipes: '{n} recette | {n} recettes',
          ingredients: '{n} ingrédient | {n} ingrédients',
          pumps: '{n} pompe | {n} pompes',
          users: '{n} utilisateur | {n} utilisateurs',
          warning: 'Remplace toutes les données de cette machine, utilisateurs compris. Vous devrez vous reconnecter.',
          abort_btn_label: 'Annuler',
          restore_btn_label: 'Restaurer'
        },
        restarting: {
          headline: 'Restauration…',
          text: 'CocktailPi redémarre. Cela prend environ une minute.'
        }
      },
      headline: 'Transfert',
      export_btn_label: 'Exporter',
      import_btn_label: 'Importer',
      import: {
        stepper: {
          select_file: {
            label: 'Choisir un fichier',
            select_file_btn_label: 'Choisir le fichier d’import (.zip)',
            upload_btn_label: 'Envoyer'
          },
          import_selection: {
            label: 'Sélection',
            recipes: {
              headline: 'Recettes',
              selection_all: 'Tout importer',
              selection_selected: 'Importer la sélection',
              selection_none: 'Ne rien importer'
            },
            collections: {
              headline: 'Collections',
              selection_all: 'Tout importer',
              selection_selected: 'Importer la sélection',
              selection_none: 'Ne rien importer'
            },
            glasses: {
              headline: 'Verres',
              selection_all: 'Tout importer',
              selection_none: 'Ne rien importer'
            },
            categories: {
              headline: 'Catégories',
              selection_all: 'Tout importer',
              selection_none: 'Ne rien importer'
            },
            duplicates: {
              headline: 'En cas de doublon',
              overwrite: 'Écraser',
              skip: 'Ignorer',
              keep: 'Garder les deux'
            },
            start_import_btn_label: 'Lancer l’import',
            error_upload_file_first: 'Veuillez d’abord envoyer un fichier d’import.'
          },
          complete: {
            label: 'Terminé',
            successful: 'Import réussi'
          }
        }
      },
      export: {
        recipes: {
          export_all: 'Exporter toutes les recettes',
          export_selection: 'Exporter la sélection',
          export_none: 'N’exporter aucune recette'
        },
        collections: {
          export_all: 'Exporter toutes les collections',
          export_selection: 'Exporter la sélection',
          export_none: 'N’exporter aucune collection'
        },
        download_btn_label: 'Télécharger l’export'
      }
    },
    dashboard: {
      quotes: {
        q1: 'Quelle belle journée pour un cocktail !',
        q2: 'Que la soirée commence... au GIN !',
        q3: 'Keep calm et buvez un cocktail !',
        q4: 'Il y a toujours le temps pour un cocktail !',
        q5: 'J’y bois !',
        q6: 'Faites-moi confiance, vous savez danser !',
        q7: 'La civilisation commence avec la distillation.',
        q8: 'Toute bonne histoire commence par un whisky.',
        q9: 'Un cocktail bien fait est un repas à lui seul.',
        q10: 'Une petite gorgée ne fait jamais de mal !',
        q11: 'Shakez jusqu’à la perfection !',
        q12: 'Quand la vie vous donne des citrons, faites-en un cocktail.',
        q13: 'Au shaker, pas à la cuillère.',
        q14: 'C’est l’heure du cocktail.',
        q15: 'Sur un petit nuage de vin !',
        q16: 'Détendez-vous et savourez.'
      }
    },
    gpio_expander_edit: {
      headline_add: 'Ajouter une extension GPIO I2C',
      headline_edit: 'Modifier l’extension GPIO I2C',
      board_name_label: 'Nom de la carte',
      board_type_label: 'Type de carte',
      devices_headline: 'Appareils I2C accessibles / adresse',
      recheck_btn_label: 'Revérifier',
      probing: 'Recherche des adresses...',
      address: 'Adresse {dec} (0x{hex})',
      in_use_by: 'Utilisé par {name}',
      no_devices: 'Aucun appareil connecté au bus I2C !'
    }
  },
  component: {
    recipe_collections_btn: {
      save: 'Enregistrer',
      saved: 'Enregistrée',
      new_collection: 'Nouvelle collection'
    },
    show_img_dialog: {
      close_btn_label: 'Fermer'
    },
    simple_recipe_card: {
      no_alc: 'Sans alcool',
      percent_alc: '{percent} % alc.',
      percent_range_alc: '{min} - {max} % alc.'
    },
    simple_recipes_filter_drawer: {
      headline: 'Filtre',
      open_btn_label: 'Filtre',
      name_field_label: 'Nom',
      contains_ingredients_field_label: 'Contient les ingrédients',
      order_by_selector_label: 'Trier par',
      fabricable_box: {
        headline: 'Réalisable :',
        show_all: 'Tout afficher',
        show_all_desc: 'Affiche toutes les recettes',
        fabricable_owned: 'Réalisable avec les ingrédients disponibles',
        fabricable_owned_desc: 'Affiche uniquement les recettes réalisables avec les ingrédients disponibles',
        fabricable_auto: 'Réalisable entièrement automatiquement',
        fabricable_auto_desc: 'Affiche uniquement les recettes réalisables entièrement automatiquement'
      },
      search_btn_label: 'Rechercher',
      reset_btn_label: 'Réinitialiser'
    },
    simple_collection_card: {
      name: '{name}',
      nr_cocktails: '{nr} cocktail(s)',
      desc: '{desc}',
      owner: 'par {owner}'
    },
    recipe_search_list: {
      loading: 'Chargement...'
    },
    recipe_list: {
      no_recipes_found: 'Aucune recette trouvée !'
    },
    recipe_search_filter_card: {
      headline: 'Options de recherche',
      expert_search_label: 'Recherche avancée',
      cocktail_name_field_label: 'Rechercher',
      fabricable_box: {
        headline: 'Réalisable :',
        show_all: 'Tout afficher',
        fabricable_owned: 'Réalisable avec les ingrédients disponibles',
        fabricable_auto: 'Réalisable entièrement automatiquement'
      },
      contains_ingredient_field_label: 'Contient les ingrédients',
      order_by_selector_label: 'Trier par',
      reset_btn_label: 'Réinitialiser les filtres'
    },
    recipe_card: {
      owner_name: 'par {name}',
      ingredient_add_manually_tooltip: 'à ajouter à la main',
      ingredient_not_owned_tooltip: 'non disponible',
      no_alc: 'Sans alcool',
      percent_alc: '{percent} % alc.',
      percent_range_alc: '{min} - {max} % alc.'
    },
    ingredient_list: {
      headline: 'Étapes de préparation',
      no_steps_added: 'Aucune étape de préparation ajoutée !',
      alc_content: '{nr} % d’alcool',
      alc_content_range: '{min} - {max} % d’alcool',
      manual_instruction: 'Instruction manuelle :',
      tag_boostable: 'Renforçable',
      tag_unscaled: 'Quantité fixe',
      edit_dialog: {
        edit_headline: 'Modifier l’étape',
        add_headline: 'Ajouter une étape',
        save_btn_label: 'Enregistrer',
        abort_btn_label: 'Annuler'
      }
    },
    prod_step_editor: {
      tab_ingredient: 'Ingrédient',
      tab_instruction: 'Instruction'
    },
    prod_step_editor_ingredient: {
      amount: 'Quantité',
      amount_in: 'Quantité (en {metric})',
      scale_label: 'Adapter au volume',
      boostable_label: 'Renforçable'
    },
    prod_step_editor_instruction: {
      instruction_label: 'Instruction'
    },
    ingredient_selector: {
      default_label: 'Ingrédient',
      alc_content: '{nr} % d’alcool',
      alc_content_range: '{min} - {max} % d’alcool'
    },
    make_cocktail_dialog: {
      previous_cocktail_finishing_msg: 'Le cocktail précédent n’est pas encore terminé. Réessayez dans quelques secondes.',
      headline: 'Commander un cocktail',
      order_btn_label: 'Préparer · {nr} ml',
      price_value: 'Coût : {price}',
      close_btn_label: 'Fermer',
      ingredients_headline: 'Ingrédients',
      refill_btn_label: 'Remplir',
      ingredient: {
        missing: 'Manque {nr} {unit}',
        choose: 'Choisir : {name}',
        change: 'Changer : {name}',
        by_hand: 'À ajouter à la main',
        by_hand_not_in_bar: 'À la main · pas dans le bar'
      },
      group_option: {
        on_pump: 'Ajout automatique possible',
        in_bar: 'dans le bar',
        not_in_bar: 'pas dans le bar'
      },
      blocked: {
        cocktail_running: 'Un cocktail est en cours de préparation',
        pumps_running: 'Des pompes tournent (nettoyage ou amorçage)',
        choose_ingredient: 'Choisissez l’ingrédient signalé',
        not_enough_liquid: 'Pas assez de liquide dans une pompe',
        no_glass: 'Placez un verre dans la zone de service'
      }
    },
    make_cocktail_amount_to_produce: {
      glass_selector_label: 'Verre',
      badge_auto_detected: 'Détecté',
      badge_recipe_default: 'Défaut de la recette',
      badge_global_default: 'Défaut global',
      amount_to_produce_label: 'Quantité à préparer'
    },
    pump_status: {
      headline: 'État',
      configure_btn: 'Configurer',
      pumps: {
        headline: 'Pompes',
        pumps_installed: 'Pompes installées :',
        ingredients_installed: 'Ingrédients installés :'
      },
      reverse_pumping: {
        headline: 'Pompage inverse',
        status: 'État :',
        status_enabled: 'Activé',
        status_disabled: 'Désactivé',
        overshoot: 'Dépassement :',
        timer: 'Minuterie :',
        timer_no_timer_label: 'Jamais',
        overshoot_no_overshoot_label: 'Non'
      },
      load_cell: {
        headline: 'Capteur de poids',
        status: 'État :',
        status_enabled: 'Activé',
        status_disabled: 'Désactivé',
        calibrated: 'Étalonné :',
        calibrated_yes: 'Oui',
        calibrated_no: 'Non',
        check_glass_placed: 'Détection du verre :',
        check_glass_placed_yes: 'Oui',
        check_glass_placed_no: 'Non',
        match_glass: 'Reconnaissance du verre :',
        match_glass_yes: 'Oui',
        match_glass_no: 'Non'
      },
      power_limit: {
        headline: 'Limite de puissance',
        status: 'État :',
        status_enabled: 'Activée',
        status_disabled: 'Désactivée',
        limit_label: 'Limite :',
        limit_value: '{limit} mW'
      }
    },
    make_cocktail_customizer: {
      headline: 'Ajuster',
      boost_label: 'Intensité',
      boost_hint: 'Plus ou moins d’alcool fort, même quantité dans le verre',
      recipe_not_boostable: 'Recette non renforçable !',
      extra_label: 'Extra',
      extra_hint: 'Ajouté à la fin, en plus de la quantité',
      add_new_ingredient_btn_label: 'Ajouter un ingrédient',
      add_new_ingredient_headline: 'Ajouter un ingrédient'
    },
    make_cocktail_pump_editor: {
      headline: 'Pompes',
      summary: '{ready} sur {total} prêtes',
      needed_for_cocktail: 'Utilisée pour ce cocktail',
      required_ingredient: 'Ingrédient requis',
      ingredient: 'Ingrédient actuel',
      filling_level: 'Niveau',
      pumped_up: 'Amorcée',
      refill_btn_label: 'Remplir',
      state_ready: 'Prête',
      state_incomplete: 'Incomplète'
    },
    pump_up_btn: {
      tooltip_up: 'Amorcer',
      tooltip_back: 'Vidanger'
    },
    pump_turn_on_btn: {
      tooltip_on: 'Allumer',
      tooltip_off: 'Éteindre'
    },
    deleteWarning: {
      delete_btn_label: 'Supprimer',
      abort_btn_label: 'Annuler',
      success_notification: 'Supprimé !',
      nothing_selected: 'Aucune sélection !'
    },
    editDialog: {
      save_btn_label: 'Enregistrer',
      abort_btn_label: 'Annuler'
    },
    ingredientGroupForm: {
      name: 'Nom',
      parent_group: 'Groupe parent'
    },
    ingredient_group_mgmt: {
      create_btn_label: 'Créer un groupe',
      refresh_btn_label: 'Actualiser',
      group_table: {
        search_field_label: 'Rechercher',
        columns: {
          group: 'Groupe',
          alc_content: 'Teneur en alcool',
          parent_group: 'Groupe parent',
          actions: 'Actions'
        },
        edit_btn_tooltip: 'Modifier',
        delete_btn_tooltip: 'Supprimer',
        delete_dialog: {
          headline: 'Supprimer le groupe ?',
          warning: 'Le groupe sélectionné sera aussi retiré de toutes les recettes associées !'
        }
      },
      edit_headline: 'Modifier le groupe',
      create_headline: 'Créer un groupe',
      notifications: {
        group_created: 'Groupe créé',
        group_updated: 'Groupe mis à jour'
      }
    },
    ingredient_restriction_level_mgmt: {
      create_btn_label: 'Créer un niveau',
      refresh_btn_label: 'Actualiser',
      level_table: {
        columns: {
          level: 'Niveau',
          name: 'Nom',
          users: 'Utilisateurs',
          ingredients: 'Ingrédients',
          actions: 'Actions'
        },
        move_up_btn_tooltip: 'Monter',
        move_down_btn_tooltip: 'Descendre',
        edit_btn_tooltip: 'Modifier',
        delete_btn_tooltip: 'Supprimer',
        higher_is_more_restricted: 'Un niveau plus élevé est plus restreint. Les utilisateurs peuvent utiliser les ingrédients jusqu\'à leur niveau.'
      },
      create_headline: 'Créer un niveau',
      edit_headline: 'Modifier le niveau',
      delete_headline: 'Supprimer {name} ?',
      public: 'Public',
      full_access: 'Accès complet',
      notifications: {
        level_created: 'Niveau créé',
        level_updated: 'Niveau mis à jour',
        level_deleted: 'Niveau supprimé'
      }
    },
    ingredient_mgmt: {
      create_btn_label: 'Créer un ingrédient',
      refresh_btn_label: 'Actualiser',
      ingredient_table: {
        search_field_label: 'Rechercher',
        columns: {
          ingredient: 'Ingrédient',
          type: 'Type',
          alc_content: 'Teneur en alcool',
          bottle_size: 'Taille de bouteille',
          bottle_price: 'Prix de bouteille',
          unit: 'Unité',
          pump_time_multiplier: 'Multiplicateur de temps de pompe',
          parent_group: 'Groupe parent',
          has_image: 'Image',
          actions: 'Actions'
        },
        has_img_col: {
          no_label: 'Non',
          yes_btn_label: 'Oui / Afficher'
        },
        edit_btn_tooltip: 'Modifier',
        delete_btn_tooltip: 'Supprimer'
      },
      edit_dialog: {
        headline_create: 'Créer un ingrédient',
        headline_edit: 'Modifier l’ingrédient'
      },
      delete_dialog: {
        headline: 'Supprimer l’ingrédient ?',
        warning: 'L’ingrédient sélectionné sera aussi retiré de toutes les recettes associées !'
      },
      notifications: {
        ingredient_created: 'Ingrédient créé',
        ingredient_updated: 'Ingrédient mis à jour'
      }
    },
    ingredient_form: {
      restriction_level: 'Niveau de restriction',
      name: 'Nom',
      alc_content: 'Teneur en alcool',
      tab_automated: 'Automatique',
      tab_manual: 'Manuel',
      parent_group: 'Groupe parent',
      image: 'Image',
      remove_img: 'Supprimer l’image actuelle',
      bottle_size: 'Taille de bouteille',
      bottle_price: 'Prix de bouteille',
      pump_time_multiplier: 'Multiplicateur de temps de pompe',
      unit: 'Unité',
      units: {
        gram: 'gramme (g)',
        milliliter: 'millilitre (ml)',
        piece: 'pièce(s)',
        teaspoon: 'cuillère(s) à café',
        tablespoon: 'cuillère(s) à soupe'
      }
    },
    gpio_expander_expansion_item: {
      caption_local: 'Carte : locale, utilisation : {pinsUsed}/{pinsMax}',
      caption_i2c: 'Adresse : {addr}, carte : {board}, utilisation : {pinsUsed}/{pinsMax}',
      i2c_backend_restarted: 'Backend I2C redémarré'
    },
    pump_mgmt: {
      headline: 'Gestion des pompes',
      add_btn_label: 'Ajouter',
      start_all_btn_label: 'Tout démarrer',
      stop_all_btn_label: 'Tout arrêter',
      show_pump_details_btn_label: 'Afficher les détails',
      hide_pump_details_btn_label: 'Masquer les détails',
      no_pumps_found: 'Aucune pompe trouvée !',
      notifications: {
        all_stopped: 'Toutes les pompes sont arrêtées !',
        all_started: 'Toutes les pompes sont démarrées !'
      }
    },
    pump_setup_type_selector: {
      headline: 'Quel type de pompe voulez-vous ajouter ?',
      dc_pump: 'Pompe DC',
      valve: 'Vanne',
      stepper_pump: 'Pompe pas à pas'
    },
    pump_card: {
      dc_pump: 'Pompe DC',
      stepper_pump: 'Pompe pas à pas',
      valve: 'Vanne',
      option_missing: '-- manquant --',
      load_cell_not_calibrated: '-- non étalonné --',
      no_ingredient_placeholder: 'Aucun',
      fallack_name: 'Pompe n°{id}',
      attr: {
        ingredient: 'Ingrédient',
        filling_level: 'Niveau',
        time_per_cl: 'Temps par cl',
        enable_pin: 'Pin Enable',
        running_state: 'État de marche',
        tube_capacity: 'Volume du tuyau',
        steps_per_cl: 'Pas par cl',
        acceleration: 'Accélération',
        max_steps_per_second: 'Pas max. par seconde',
        step_pin: 'Pin Step',
        load_cell: 'Capteur de poids',
        power_limit: 'Consommation',
        power_limit_text: '{limit} mW'
      },
      pumpStates: {
        ready: 'Prête',
        incomplete: 'Incomplète',
        running: 'En marche...',
        suspended: 'Suspendue'
      },
      pumpUpStates: {
        pumped_up: 'Amorcée',
        pumped_down: 'Vidangée'
      },
      notifications: {
        pump_started: 'Pompe démarrée : {name}',
        pump_stopped: 'Pompe arrêtée : {name}'
      }
    },
    reverse_pump_settings: {
      headline: 'Pompage inverse',
      form: {
        timer_options: {
          in_minutes: '{nr} minutes',
          never: 'Jamais'
        },
        enable_label: 'Activer le pompage inverse',
        vd_pin_headline: 'Pin d’inversion de tension',
        vd_pin_label: 'Pin d’inversion',
        forward_state_high_label: 'État pour le sens normal',
        overshoot_label: 'Dépassement',
        overshoot_hint: 'De combien de ml faut-il dépasser lors de la vidange ?',
        auto_pump_back_timer_label: 'Inactivité avant vidange automatique',
        save_btn_label: 'Enregistrer et revenir',
        forward_state: {
          high: 'High',
          low: 'Low'
        }
      },
      notifications: {
        updated: 'Paramètres mis à jour !'
      }
    },
    pump_tester: {
      unknown_job_running: 'Tâche inconnue en cours !',
      default_disable_reason: 'Désactivé !',
      ref_metric: 'Mesure :',
      metrics: {
        liquid: 'Liquide',
        liquid_pumped: 'Liquide pompé :',
        liquid_run_val_field: 'ml à pomper',
        steps: 'Pas',
        steps_made: 'Pas effectués :',
        steps_run_val_field: 'Pas à effectuer',
        time: 'Temps',
        time_taken: 'Durée :',
        time_run_val_field: 'ms de fonctionnement',
        unknown_run_metric: 'Mesure inconnue'
      },
      true_liquid_pumped_field: 'ml réellement pompés',
      apply_per_cl_metric_value_btn_label: 'Appliquer',
      run_btn_label: 'Lancer',
      stop_btn_label: 'Arrêter',
      cancel_job_btn_label: 'Annuler la tâche',
      should_value: '(valeur cible)',
      steps_per_cl_label: 'pas/cl'
    },
    pump_setup_dc_hw_pins: {
      control_pin_label: 'Pin de commande',
      control_pin_desc: 'Un moteur DC s’allume et s’éteint en le reliant à une source d’alimentation ou en l’en déconnectant. ' +
        'On utilise généralement un relais pour cela. Le relais ouvre et ferme le circuit électrique auquel le moteur est relié. ' +
        'Le champ « BCM-Pin » contient le numéro BCM du pin qui commande le relais.<br><br>' +
        '<b>Important :</b> pour la carte locale du Raspberry Pi, les numéros de pin ne correspondent pas forcément ' +
        'aux numéros GPIO, mais aux numéros BCM. BCM désigne le numéro « Broadcom SOC channel », c’est-à-dire la numérotation interne ' +
        'de la puce utilisée sur le Raspberry Pi. ' +
        'Ces numéros ont changé selon les versions de la carte. Ce lien peut vous aider :',
      power_state_desc: 'Selon votre montage, le moteur tourne lorsque le pin GPIO qui commande la pompe est à High ou à Low. Choisissez l’état du pin dans lequel votre pompe tourne avec votre configuration. ',
      power_state_label: 'État de marche',
      power_state_options: {
        high: 'High',
        low: 'Low'
      }
    },
    pump_setup_dc_calibration: {
      time_per_cl_pin_label: 'Temps par cl en ms',
      time_per_cl_pin_desc: '« Temps par cl en ms » indique combien de millisecondes (ms) la pompe doit tourner pour pomper un centilitre (cl). ' +
        'Cette valeur sert à calculer combien de temps la pompe doit tourner pour pomper la quantité de liquide voulue depuis la bouteille.'
    },
    pump_setup_stepper_hw_pins: {
      step_pin_label: 'Pin Step (local)',
      enable_pin_label: 'Pin Enable',
      pin_desc: 'Un driver de moteur pas à pas possède généralement trois pins importants qui servent à commander le moteur.' +
        '<ul>' +
        '        <li>' +
        '          Le pin Step, qui reçoit une impulsion pour chaque pas que le moteur doit effectuer.' +
        '        </li>' +
        '        <li>' +
        '          Le pin Enable. Il détermine si le moteur est alimenté et maintient donc activement ' +
        '          sa position actuelle, ou non.' +
        '        </li>' +
        '        <li>' +
        '          Le pin Direction. Il détermine le sens de rotation du moteur. Le sens' +
        '          de rotation est défini par un seul pin, qui commande le sens de tous les moteurs. ' +
        '          Ce pin est défini globalement et ne fait pas partie de cette configuration ! ' +
        '          Construisez votre machine de façon à relier ce pin à la logique de direction de tous ' +
        '          vos moteurs.' +
        '        </li>' +
        '        <li>' +
        '          Votre driver possède très probablement d’autres pins (résolution des pas/sleep/...). ' +
        '          Configurez-les de façon fixe au niveau matériel !' +
        '        </li>' +
        '      </ul>' +
        '<b>Important :</b> pour la carte locale du Raspberry Pi, les numéros de pin ne correspondent pas forcément ' +
        '        aux numéros GPIO, mais aux numéros BCM. BCM désigne le numéro « Broadcom SOC channel », c’est-à-dire la numérotation interne ' +
        '        de la puce utilisée sur le Raspberry Pi. ' +
        '        Ces numéros ont changé selon les versions de la carte. Ce lien peut vous aider :'
    },
    pump_setup_stepper_calibration: {
      acceleration_label: 'Accélération',
      acceleration_desc: 'Le champ Accélération détermine la vitesse à laquelle le moteur accélère ou ralentit. ' +
        'Si l’accélération est trop élevée, le moteur peut sauter des pas en accélérant ou en faire trop en ralentissant. ' +
        'L’accélération est indiquée en pas par seconde par seconde.',
      max_steps_per_second_label: 'Pas max. par seconde',
      max_steps_per_second_desc: '<p>' +
        '        Le champ « Pas max. par seconde » détermine la vitesse de rotation maximale du moteur. ' +
        '        Un tour correspond normalement à 200 pas. Cela peut varier selon le moteur et les réglages ' +
        '        du driver.' +
        '        Si la valeur est trop élevée, le moteur risque de ne pas suivre, de sauter des pas, voire de ne pas tourner du tout. ' +
        '        Si la valeur est trop basse, le moteur tourne plus lentement que nécessaire.<br>' +
        '      </p>' +
        '      <p>' +
        '        La règle est :' +
        '      </p>' +
        '      <ul>' +
        '        <li>plus élevé = moteur plus rapide</li>' +
        '        <li>plus bas = moteur plus lent</li>' +
        '      </ul>',
      steps_per_cl_label: 'Pas par cl',
      steps_per_cl_desc: 'Ce champ indique combien de pas le moteur doit effectuer pour pomper un cl.'
    },
    glass_form: {
      name: 'Nom',
      size: 'Contenance (en ml)',
      empty_weight: 'Poids à vide (en g)',
      default_checkbox: 'Par défaut',
      use_for_single_ingredients_checkbox: 'Pour ingrédients seuls',
      load_cell_measure_btn_label: 'Mesurer'
    },
    event_action_editor_form: {
      comment_label: 'Commentaire',
      execution_groups: {
        label: 'Groupes d’exécution',
        write_to_create: 'Saisir un nom pour créer un groupe...',
        create_new: '<b>Créer :</b> {group}'
      },
      trigger_label: 'Déclencheur',
      action: {
        label: 'Action',
        select_action: 'Choisissez une action pour voir les options...',
        options: {
          call_url: 'Appeler une URL',
          audio: 'Lire un fichier audio',
          python: 'Exécuter un script Python',
          nothing: 'Ne rien faire'
        },
        call_url: {
          request_method_label: 'Méthode de requête',
          url_label: 'URL'
        },
        audio: {
          file_label: 'Audio (max. 20 Mo)',
          volume: 'Volume {nr} %',
          output_device_label: 'Périphérique de sortie',
          on_repeat_label: 'En boucle'
        },
        python: {
          desc: 'Exécute un fichier Python avec Python 3. ' +
            'Vous pouvez aussi suivre la sortie console de votre programme en temps réel.',
          install_lib_tip: 'Vous pouvez installer de nouvelles bibliothèques avec <b>&#60;dossier racine&#62;/venv/bin/pip3 install &#60;bibliothèque&#62;</b>, où « dossier racine » est le dossier qui contient le fichier jar de CocktailPi. Notez que le dossier venv n’est créé qu’une fois les bibliothèques Python analysées avec le bouton ci-dessous ou après l’exécution d’un script Python par le système d’événements.',
          fetching_libs: 'Récupération des bibliothèques',
          lib_list_lib: 'Bibliothèque',
          lib_list_version: 'Version',
          no_libs_found: 'Aucune bibliothèque installée',
          python_file_label: 'Python (max. 20 Mo)'
        },
        nothing: {
          desc: 'Cette action ne fait rien. Mais elle interrompt les autres actions en cours qui ne partagent aucun groupe d’exécution avec elle.'
        }
      },
      installed_libs_label: 'Bibliothèques Python installées',
      execution_groups_help: {
        headline: 'Groupes d’exécution',
        intro: 'Les actions d’un même groupe d’exécution peuvent s’exécuter en même temps. Il y a 2 cas :',
        no_group_title: 'Une action n’a pas de groupe d’exécution :',
        no_group_text: 'L’action n’annule aucune action en cours. Elle n’est pas non plus annulée par d’autres actions qui démarrent. Elle n’est annulée que si elle est exécutée une deuxième fois.',
        shared_group_title: 'L’action partage un groupe d’exécution avec une autre action :',
        shared_group_text: 'L’action annule toutes les autres actions en cours (sauf celles sans groupe d’exécution) qui ne partagent aucun groupe d’exécution avec elle. Elle est aussi annulée si elle est exécutée une deuxième fois. Les actions ayant des groupes d’exécution en commun peuvent s’exécuter en même temps.'
      }
    },
    cocktail_progress_toast: {
      region_label: 'Progression du cocktail',
      show_details_label: 'Afficher les détails',
      minimize_btn_label: 'Réduire',
      expand_btn_label: 'Voir la progression',
      close_btn_label: 'Fermer',
      state: {
        running: 'Cocktail en préparation',
        manual_ingredient_add: 'À ajouter à la main',
        manual_action_required: 'Action requise',
        finished: 'Cocktail prêt',
        cancelled: 'Préparation annulée',
        error: 'Échec de la préparation'
      },
      cta_btn_label: 'Afficher'
    },
    cocktail_progress_dialog: {
      headline: 'Cocktail en préparation',
      close_btn_label: 'Fermer',
      show_recipe_btn_label: 'Voir la recette',
      cancel_btn_label: 'Annuler',
      continue_btn_label: 'Continuer',
      tare_btn_label: 'Tarer',
      automatic_label: 'Ajouté automatiquement',
      manual_label: 'À ajouter à la main',
      instruction_label: 'Instruction',
      scale_label: 'Balance',
      error_hint: 'Vérifiez les pompes et les ingrédients, puis réessayez.',
      scale_over: '{over} g de trop',
      steps_done: '{n} étape terminée | {n} étapes terminées',
      steps_more: 'Encore {n} étape | Encore {n} étapes',
      scale_target: 'sur {target} g'
    },
    donation_disclaimer: {
      headline: 'Votre soutien compte !',
      headline_caption: 'Faites défiler pour fermer',
      donate_paypal_btn_label: 'Faire un don via PayPal',
      donate_github_btn_label: 'Faire un don via GitHub Sponsors',
      headline_2: 'Ce logiciel est gratuit, mais les dons sont les bienvenus !',
      introduction: 'Ce logiciel est gratuit, mais son développement et sa maintenance ont demandé et demandent encore beaucoup de temps. ' +
        'Le développeur de CocktailPi (moi) le développe sur son temps libre.',
      main_text: '<p>Voici quelques raisons supplémentaires de faire un don :</p>' +
        '            <ul>\n' +
        '              <li>\n' +
        '                Les utilisateurs de ce logiciel dépensent souvent beaucoup d’argent en matériel (un Raspberry Pi, des pompes, un boîtier,\n' +
        '                ...).\n' +
        '                Pourtant, ce matériel ne fonctionnerait pas sans le logiciel CocktailPi.\n' +
        '              </li>\n' +
        '              <li>\n' +
        '                Vous vous dites peut-être que quelqu’un d’autre fera un don, mais malheureusement les autres pensent la même chose. Avant d’ajouter ce\n' +
        '                message, j’avais reçu environ 50 € de dons en deux ans.\n' +
        '              </li>\n' +
        '              <li>\n' +
        '                Je n’ai généralement aucun retour sur le logiciel. Il ne collecte aucune donnée. Je ne sais pas combien de\n' +
        '                personnes l’utilisent.\n' +
        '                Un don, ainsi que des « étoiles » sur GitHub, me donnent un retour positif et me motivent à continuer à travailler sur\n' +
        '                CocktailPi.\n' +
        '              </li>\n' +
        '              <li>\n' +
        '                Développer ce logiciel coûte de l’argent. En tant que développeur, j’achète souvent du matériel uniquement pour tester\n' +
        '                s’il fonctionne avec la machine et s’il est pertinent.\n' +
        '              </li>\n' +
        '            </ul>' +
        '            <p>\n' +
        '              Faire un don est entièrement facultatif. Le logiciel reste gratuit, mais votre contribution\n' +
        '              montre que vous appréciez le travail et l’engagement qu’a demandés son développement.\n' +
        '              Un don me motive aussi à continuer d’améliorer et d’enrichir le logiciel.\n' +
        '            </p>\n' +
        '            <p>\n' +
        '              Vous pouvez faire un don via GitHub Sponsors ou PayPal, du montant que vous estimez\n' +
        '              juste pour le logiciel.\n' +
        '              Vous pouvez aussi faire des dons mensuels si vous souhaitez soutenir mon travail dans la durée.\n' +
        '            </p>',
      action_box: {
        donated: {
          headline: 'Merci pour votre don !',
          caption: 'Votre soutien fait vivre CocktailPi.',
          close_btn: 'Fermer ce message',
          revert_btn: 'Je veux un nouveau rappel'
        },
        not_donated: {
          headline: 'Merci beaucoup !',
          donated_btn: 'J’ai fait un don / Ne plus me le rappeler',
          close_btn: 'Non, me le rappeler plus tard'
        },
        lying_is_no_nice: {
          headline: 'On se sent mieux en cliquant sur ce bouton après avoir fait un don.',
          confirm_btn: 'Confirmer',
          checkbox: 'Je ne veux plus voir ce message',
          go_back: 'Retour'
        }
      }
    },
    settings_appearance: {
      language: 'Langue du système',
      recipe_page_size: 'Recettes par page',
      recipe_page_size_option: '{nr} recettes',
      save_btn_label: 'Enregistrer',
      notifications: {
        settings_updated: 'Paramètres mis à jour !'
      },
      kioskKeyboard: {
        headline: 'Clavier virtuel (kiosque)',
        enable_label: 'Activer',
        layout_label: 'Disposition du clavier'
      },
      colors: {
        interface: {
          headline: 'Couleurs de l’interface',
          header: 'En-tête',
          sidebar: 'Barre latérale',
          background: 'Arrière-plan',
          btn_primary: 'Bouton / Principal',
          btn_navigation_active: 'Bouton / Navigation active',
          card_header: 'Carte / En-tête',
          card_body: 'Carte / Contenu',
          card_item_group: 'Carte / Groupe d’éléments'
        },
        simple_view: {
          headline: 'Couleurs de la vue simple',
          header: 'En-tête + pied de page',
          sidebar: 'Barre latérale',
          background: 'Arrière-plan',
          btn_primary: 'Bouton / Principal',
          btn_navigation: 'Bouton / Navigation',
          btn_navigation_active: 'Bouton / Navigation active',
          cocktail_progress: 'Bandeau de progression',
          card: 'Carte'
        }
      },
      set_light_btn_label: 'Clair',
      set_dark_btn_label: 'Sombre',
      reset_btn_label: 'Réinitialiser'
    },
    collection_selection_table: {
      col: {
        name: 'Nom',
        description: 'Description',
        size: 'Nb de recettes'
      },
      page_select_all: 'Tout sélectionner sur la page',
      page_deselect_all: 'Tout désélectionner sur la page',
      search_label: 'Rechercher des collections...',
      no_collections_found: 'Aucune collection trouvée',
      available_collections: 'Collections disponibles'
    },
    recipe_selection_table: {
      col: {
        name: 'Nom',
        categories: 'Catégories',
        ingredient_count: 'Ingrédients',
        alcohol_free: 'Sans alcool',
        alcohol_free_yes: 'Oui',
        alcohol_free_no: 'Non'
      },
      page_select_all: 'Tout sélectionner sur la page',
      page_deselect_all: 'Tout désélectionner sur la page',
      search_label: 'Rechercher des recettes...',
      no_recipes_found: 'Aucune recette trouvée',
      available_recipes: 'Recettes disponibles',
      loading_recipes: 'Chargement des recettes...'
    },
    app_socket: {
      connection_lost: 'Connexion perdue ! Reconnexion dans : {seconds}',
      reconnect_btn_label: 'Reconnecter'
    },
    color_selector_field: {
      pick_btn_label: 'Choisir'
    },
    cocktail_progress_bar: {
      done: 'Terminé !',
      cancelled: 'Annulé !',
      error: 'Erreur !',
      manual_action: 'Action manuelle requise ! ({progress} %)'
    },
    gpio_selector: {
      board_label: 'Carte',
      loading_boards: 'Chargement des cartes...',
      select_board_first: 'Choisissez d’abord une carte.',
      loading_pins: 'Chargement des broches...'
    },
    recipe_fabricable_icon: {
      fully_automatic: 'Automatique',
      semi_automatic: 'Semi-automatique',
      missing: 'Ingrédients manquants',
      fully_automatic_tooltip: 'Le cocktail peut être préparé automatiquement !',
      semi_automatic_tooltip: 'Certains ingrédients sont à ajouter à la main !',
      missing_tooltip: 'Ingrédients manquants !'
    },
    settings_updater: {
      check_btn_label: 'Rechercher une mise à jour',
      update_available: 'Mise à jour disponible :',
      perform_btn_label: 'Installer la mise à jour',
      no_update: 'Aucune mise à jour disponible ! Vous utilisez la dernière version. :)',
      performing: 'Installation de la mise à jour !',
      do_not_power_down: 'N’éteignez pas le système !'
    },
    settings_wifi: {
      not_available: 'Les paramètres Wi-Fi ne sont pas disponibles sur ce système. Ils nécessitent NetworkManager (Raspberry Pi OS Bookworm ou plus récent).',
      status_headline: 'État',
      wifi_label: 'Wi-Fi',
      lan_label: 'LAN',
      hotspot_label: 'Point d’accès',
      wifi_connected: 'Connecté à {ssid}',
      not_connected: 'Non connecté',
      hotspot_active: 'Actif : {ssid}',
      hotspot_password: 'mot de passe : {password}',
      hotspot_off: 'Désactivé',
      hotspot_hint: 'Si CocktailPi n’a aucune connexion réseau (ni Wi-Fi ni LAN) pendant 2 minutes, il ouvre son propre point d’accès Wi-Fi pour que vous puissiez configurer le Wi-Fi depuis un téléphone. Dès qu’un réseau enregistré est de nouveau à portée, il s’y reconnecte. Un point d’accès démarré ici reste actif, même après un redémarrage et avec une connexion réseau, jusqu’à ce que vous l’arrêtiez.',
      new_password_btn_label: 'Nouveau mot de passe',
      password_dialog: {
        headline: 'Donner un nouveau mot de passe au point d’accès ?',
        text: 'Les appareils connectés au point d’accès doivent s’y reconnecter avec le nouveau mot de passe.'
      },
      start_hotspot_btn_label: 'Démarrer le point d’accès',
      stop_hotspot_btn_label: 'Arrêter le point d’accès',
      networks_headline: 'Réseaux à portée',
      scan_btn_label: 'Rechercher',
      no_networks: 'Aucun réseau trouvé',
      connected_badge: 'Connecté',
      known_badge: 'Enregistré',
      known_headline: 'Réseaux enregistrés',
      no_known: 'Aucun réseau enregistré',
      abort_btn_label: 'Annuler',
      connect_dialog: {
        headline: 'Se connecter à {ssid}',
        password_label: 'Mot de passe',
        password_rule: '8 à 63 caractères',
        saved_password: 'Le mot de passe enregistré est utilisé.',
        open_network: 'Ce réseau n’est pas protégé par un mot de passe.',
        hotspot_warning: 'Cela arrête le point d’accès : les appareils qui y sont connectés perdent la connexion à CocktailPi.',
        connect_btn_label: 'Se connecter'
      },
      forget_dialog: {
        headline: 'Oublier {ssid} ?',
        text: 'CocktailPi supprime le mot de passe enregistré et ne se connecte plus à ce réseau.',
        forget_btn_label: 'Oublier'
      },
      notifications: {
        forgotten: 'Réseau oublié',
        hotspot_started: 'Point d’accès démarré',
        hotspot_stopped: 'Point d’accès arrêté',
        hotspot_password_reset: 'Le point d’accès a un nouveau mot de passe'
      }
    },
    hotspot: {
      menu_item: 'Point d’accès {ssid}',
      headline: 'Point d’accès CocktailPi',
      text: 'CocktailPi n’a pas de connexion réseau et a ouvert son propre Wi-Fi. Connectez-y votre téléphone pour configurer le Wi-Fi.',
      text_manual: 'CocktailPi a ouvert son propre Wi-Fi. Connectez-y votre téléphone pour accéder à CocktailPi.',
      step_join: '1. Rejoindre le Wi-Fi',
      step_setup: '2. Ouvrir la page de configuration',
      step_open: '2. Ouvrir CocktailPi',
      ssid_label: 'Réseau',
      password_label: 'Mot de passe',
      setup_hint: 'Connectez-vous en tant qu’administrateur, puis choisissez votre Wi-Fi.',
      change_wifi_btn_label: 'Configurer le Wi-Fi',
      close_btn_label: 'Fermer'
    },
    pump_setup_valve_calibration: {
      explanation: 'Une vanne mesure la quantité de liquide servie à l’aide du capteur de poids intégré. Une fois le capteur de poids configuré, aucun autre réglage de l’unité de service n’est nécessaire. Vous pouvez tout de même tester ici la précision de votre installation.',
      not_set_up: 'Le capteur de poids n’est <b>pas</b> configuré ni étalonné !',
      not_calibrated: 'Le capteur de poids est configuré, mais <b>pas</b> étalonné !',
      ready: 'Le capteur de poids est configuré et étalonné !',
      setup_btn_label: 'Configurer le capteur de poids'
    }
  },
  constants: {
    recipe_order_options: {
      name_asc: 'Nom (A-Z)',
      name_desc: 'Nom (Z-A)',
      last_update_asc: 'Plus anciennes d’abord',
      last_update_desc: 'Plus récentes d’abord'
    },
    event_action_trigger_display_names: {
      cocktail_prod_started: 'Préparation du cocktail démarrée',
      cocktail_prod_manual_interaction_requested: 'Préparation du cocktail : action manuelle demandée',
      cocktail_prod_manual_interaction_completed: 'Préparation du cocktail : action manuelle terminée',
      cocktail_prod_finished: 'Préparation du cocktail terminée',
      cocktail_prod_canceled: 'Préparation du cocktail annulée',
      application_started: 'Application démarrée'
    }
  }
}
