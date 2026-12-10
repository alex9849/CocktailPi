export default {
  errors: {
    field_required: 'Påkrævet',
    not_valid_url: 'Ikke en gyldig URL',
    min_letters: 'Min {nr} bogstaver',
    max_letters: 'Max {nr} bogstaver',
    min_metric: 'Min {nr} {metric}',
    max_metric: 'Max {nr} {metric}',
    positive: 'Skal være positiv'
  },
  header: {
    machine_name: 'CocktailPi',
    profile: {
      profile_btn_label: 'Profil',
      reload_btn_label: 'Genindlæs',
      switch_user_btn_label: 'Skift bruger',
      logback_btn_label: 'Log tilbage',
      logout_btn_label: 'Log ud'
    },
    event_mode_chip: 'Eventtilstand: {name}',
    event_mode_tooltip: 'Eventtilstand "{name}": kun admins ser alle opskrifter. Klik for at ændre.'
  },
  simple_header: {
    machine_name: 'CocktailPi',
    leave_sv_btn_label: 'Forlad simpel-visning',
    go_to_cocktail_progress_btn_label: 'Gå til detaljer >>',
    switch_user_btn_label: 'Skift bruger',
    logback_btn_label: 'Log tilbage',
    leave_sv_dialog: {
      headline: 'Forlad simpel visning?',
      yes_btn_label: 'Ja',
      no_btn_label: 'Nej'
    },
    options_btn_label: 'Indstillinger'
  },
  simple_footer: {
    collections_btn_label: 'Samlinger',
    recipes_btn_label: 'Opskrifter',
    ingredients_btn_label: 'Ingredienser'
  },
  common: {
    pump_fallback_name: 'Pumpe #{id}',
    close: 'Luk',
    ok: 'OK',
    save: 'Gem',
    abort: 'Afbryd',
    delete: 'Slet',
    unknown: 'Ukendt',
    in_use: '(I brug)',
    optional: 'Valgfri',
    pi4j_pins_link: 'Pi4J - Forstå pinsene'
  },
  layout: {
    full_layout: {
      sidebar: {
        me: {
          label: 'Mig',
          dashboard: 'Dashboard',
          simple_view: 'Simpel visning',
          bar: 'Bar',
          shopping_advisor: 'Indkøbsrådgiver',
          collections: 'Samlinger',
          my_recipes: 'Mine opskrifter',
          order_history: 'Ordrehistorik'
        },
        cocktails: {
          label: 'Cocktails',
          category_all: 'Alle',
          ingredients: 'Ingredienser'
        },
        administration: {
          label: 'Administration',
          user_mgmt: 'Brugere',
          ingredient_mgmt: 'Ingredienser',
          category_mgmt: 'Kategorier',
          gpio_mgmt: 'GPIO',
          pump_mgmt: 'Pumper',
          glass_mgmt: 'Glas',
          event_mgmt: 'Begivenheder',
          system_mgmt: 'System',
          import_export: 'Overførsel'
        }
      },
      donate_btn_label: 'Donér',
      menu_btn_label: 'Menu'
    }
  },
  page: {
    order_statistics: {
      headline: 'Statistik',
      last_days: '{nr} dage',
      custom_range: 'Periode',
      dispensed_headline: 'Udskænkede ingredienser',
      top_recipes_headline: 'Mest bestilt',
      no_orders: 'Ingen ordrer i denne periode'
    },
    order_history: {
      headline: 'Ordrehistorik',
      tab_history: 'Historik',
      count: '{n} ordre | {n} ordrer',
      refresh_btn_label: 'Opdater',
      repeat_btn_label: 'Gentag',
      no_orders: 'Ingen ordrer endnu',
      deleted_user: 'Slettet bruger',
      boost: 'Boost {nr}%',
      state: {
        finished: 'Færdig',
        cancelled: 'Annulleret',
        error: 'Mislykkedes'
      }
    },
    login: {
      demo_hint: 'Demo-login: {username} / {password}',
      demo_hint_password_only: 'Demo-adgangskode: {password}',
      login_btn_label: 'Log ind',
      headline: 'Log ind',
      password_field_label: 'Adgangskode',
      username_field_label: 'Brugernavn',
      remember_me_label: 'Husk mig',
      notifications: {
        switched_to_user: 'Skiftet til bruger: {username}',
        switched_back_to_user: 'Skiftet tilbage til bruger: {username}'
      },
      errors: {
        credentials_invalid: 'Brugernavn eller adgangskode forkert!',
        server_unreachable: 'Kunne ikke kontakte serveren!'
      },
      server_address_label: 'Serveradresse'
    },
    bar: {
      headline: 'Ingredienser ejet',
      add_btn_label: 'Tilføj ingrediens',
      refresh_btn_label: 'Opdater',
      owned_table: {
        nr_ingredients_owned: '{nrIngredients} ingrediens(er) i alt',
        no_data_msg: 'Ingen ingredienser tilføjet',
        columns: {
          ingredient: 'Ingrediens',
          alc_content: 'Alkoholindhold',
          actions: 'Handlinger'
        },
        delete_btn_tooltip: 'Slet'
      },
      add_dialog: {
        headline: 'Tilføj Ingrediens',
        ingredient_selector_label: 'Ingrediens',
        abort_btn_label: 'Afbryd',
        save_btn_label: 'Gem',
        required_error: 'Påkrævet'
      },
      notifications: {
        ingredient_added: 'Ingrediens tilføjet succesfuldt',
        ingredient_removed: 'Ingrediens fjernet succesfuldt'
      }
    },
    403: {
      go_home_btn_label: 'Gå hjem',
      message: 'Du har ikke adgang til denne side.'
    },
    404: {
      go_home_btn_label: 'Gå hjem',
      message: 'Ups. Intet her...'
    },
    shopping_advisor: {
      headline: 'Indkøbsrådgiver',
      mode_shopping: 'Hvad skal jeg købe?',
      mode_shopping_short: 'Køb',
      mode_pumps: 'Hvad skal jeg tilslutte?',
      mode_pumps_short: 'Tilslut',
      mode_analysis: 'Hvad kræver mine opskrifter?',
      mode_analysis_short: 'Opskrifter',
      no_recipes: 'Der er ingen opskrifter endnu.',
      empty_scope: 'Denne samling eller kategori indeholder ingen opskrifter.',
      show_all: 'Vis alle {nr}',
      optimal: 'Bedst mulige kombination',
      example: 'f.eks. {item}',
      undo: 'Fortryd',
      group: 'Gruppe',
      pumpable: 'Kan pumpes',
      by_hand: 'I hånden',
      status: {
        on_pump: 'På pumpe',
        in_bar: 'I baren',
        missing: 'Mangler'
      },
      scope: {
        label: 'Opskrifter',
        all: 'Alle opskrifter',
        collection: 'Samlinger',
        category: 'Kategorier'
      },
      shopping: {
        count_label: 'Ingredienser at købe',
        title: 'Med disse {count} ingredienser kan du lave {gain} opskrift mere | Med disse {count} ingredienser kan du lave {gain} opskrifter mere',
        title_one: 'Med denne ingrediens kan du lave {gain} opskrift mere | Med denne ingrediens kan du lave {gain} opskrifter mere',
        unused: 'Kun {nr} ingrediens gør en forskel. | Kun {nr} ingredienser gør en forskel.',
        nothing_to_buy: 'Intet at købe til disse opskrifter.',
        unlocks: 'Gør {nr} opskrift mulig | Gør {nr} opskrifter mulige',
        unlocks_after: 'Efter {steps} gør den yderligere {nr} opskrift mulig | Efter {steps} gør den yderligere {nr} opskrifter mulige',
        together: 'Hjælper kun sammen',
        add_to_bar: 'Tilføj til min bar',
        added: '{name} tilføjet til din bar',
        exclude: 'Udelad',
        excluded: 'Udeladt:',
        almost_headline: 'Mangler kun én ingrediens',
        completes: 'fuldender {nr} | fuldender {nr}'
      },
      pumps: {
        free_label: 'Pumper at fylde ({free} af {total} ledige)',
        only_owned_label: 'Kun ingredienser fra min bar',
        all_in_use: 'Alle {total} pumper er i brug. | Alle {total} pumper er i brug.',
        pump_mgmt_btn: 'Pumper',
        title: 'Tilslut disse {count} ingredienser, og {gain} opskrift mere kører fuldautomatisk | Tilslut disse {count} ingredienser, og {gain} opskrifter mere kører fuldautomatisk',
        title_one: 'Tilslut denne ingrediens, og {gain} opskrift mere kører fuldautomatisk | Tilslut denne ingrediens, og {gain} opskrifter mere kører fuldautomatisk',
        new_suffix: '{nr} af dem var ikke mulig før | {nr} af dem var ikke mulige før',
        caption: '{after} af {total} opskrifter fuldautomatisk (nu {before})',
        nothing: 'Ingen ingrediens gør endnu en opskrift mulig.',
        nothing_owned: 'Ingen ingrediens fra din bar gør endnu en opskrift mulig.',
        free_pump: 'Ledig pumpe {nr}',
        automatic: 'gør {nr} opskrift automatisk | gør {nr} opskrifter automatisk',
        automatic_new: 'gør {nr} opskrift automatisk ({new} ny) | gør {nr} opskrifter automatisk ({new} nye)',
        source_buy: 'Køb',
        source_in_bar: 'Fra baren',
        connect_btn: 'Tilslut til pumpe',
        buying_no_better: 'Indkøb ville ikke give et bedre resultat her.',
        free_left: '{nr} pumpe forbliver ledig. | {nr} pumper forbliver ledige.',
        rule: 'Ingredienser, der kan pumpes, tæller kun på en pumpe.',
        recipes_headline: 'Alle opskrifter i udvalget',
        newly_automatic: 'Bliver fuldautomatiske',
        newly_possible: 'Mulige for første gang',
        already_automatic: 'Allerede fuldautomatiske',
        more_pumps: 'Kræver flere pumper',
        unreachable: 'Kræver en ingrediens i hånden, som du ikke har',
        unreachable_owned: 'Kræver ingredienser, der ikke er i din bar'
      },
      connect: {
        title: 'Tilslut {name}',
        save: 'Tilslut',
        abort: 'Annuller',
        pump: 'Ledig pumpe',
        buy_hint: 'Tilslut {name}, når du har købt den; indtil da forbliver fyldningsniveauet 0.',
        filling_label: 'Pumpens fyldningsniveau i ml',
        filling_hint: 'Lad det stå på 0, hvis flasken ikke er tilsluttet endnu; du kan sætte det senere på pumpen.'
      },
      selection: {
        headline: 'Vælg opskrifter',
        selected: '{selected} af {total} opskrifter valgt',
        change: 'Ændr',
        search_label: 'Søg',
        category_label: 'Kategori',
        collection_label: 'Samling',
        select_filtered: 'Vælg {nr} viste',
        deselect_filtered: 'Fravælg viste'
      },
      analysis: {
        empty: 'Vælg opskrifter for at se, hvad de kræver.',
        title: '{missing} af {total} opskrifter kan ikke laves endnu',
        title_all: 'Alle {total} opskrifter kan laves',
        caption: '{automatic} automatisk · {withBar} med din bar',
        missing: 'Mangler: {ingredients}',
        makeable_headline: 'Opskrifter, der kan laves',
        recipes_automatic: 'Kan laves automatisk',
        recipes_with_bar: 'Kan laves med din bar',
        ingredients_headline: 'Ingredienser',
        filter_all: 'Alle',
        filter_missing: 'Mangler',
        filter_available: 'Til rådighed',
        used_in: 'I {nr} opskrift | I {nr} opskrifter',
        pumps_line: 'Fuldautomatisk: {pumps} pumpe | Fuldautomatisk: {pumps} pumper',
        pumps_caption: 'til {recipes} opskrifter · {connected} tilsluttet · du har {total}',
        pumps_none_automatable: 'Ingen af disse opskrifter kan laves fuldautomatisk.'
      }
    },
    collections: {
      headline: 'Mine samlinger',
      add_btn_label: 'Opret samling',
      refresh_btn_label: 'Opdater',
      no_collections_msg: 'Ingen samlinger fundet!',
      create_dialog: {
        headline: 'Opret samling',
        name_field_label: 'Navn',
        abort_btn_label: 'Afbryd',
        create_btn_label: 'Opret'
      },
      default_description: 'Min seje samling'
    },
    recipes: {
      my_recipes_headline: 'Mine opskrifter',
      all_recipes_headline: 'Offentlige opskrifter',
      create_recipe_btn_label: 'Opret opskrift',
      refresh_btn_label: 'Opdater'
    },
    ingredient_recipes: {
      headline: 'Pumpbare ingredienser',
      no_ingredients_available: 'Ingen ingredienser tildelt pumper!',
      recipe: {
        ml_left: '{nr} mL tilbage',
        alc_content: '{nr}% alkohol'
      }
    },
    user_mgmt: {
      headline: 'Brugerstyring',
      default_user_off_note: 'Autologin bliver slået fra',
      create_user_btn_label: 'Opret bruger',
      login_with_password_only_label: 'Log ind med adgangskode kun',
      refresh_users_btn_label: 'Opdater',
      edit_user_btn_tooltip: 'Rediger',
      delete_user_btn_tooltip: 'Slet',
      user_table: {
        nr_users: '{nr} bruger(e) i alt',
        columns: {
          username: 'Brugernavn',
          active: 'Aktiv',
          role: 'Rolle',
          default_user_local: 'Autologin (lokal)',
          default_user_remote: 'Autologin (fjernadgang)',
          actions: 'Handlinger'
        }
      },
      delete_dialog: {
        headline: 'Følgende bruger vil blive slettet:'
      }
    },
    ingredient_mgmt: {
      headline: 'Ingrediensstyring',
      help_dialog: {
        ingredients: {
          headline: 'Ingredienser:',
          text: 'Ingredienser er konkrete ingredienser, der kan tilføjes direkte til et glas og kan købes i supermarkedet. Ingredienser kan normalt tildeles en pumpe.'
        },
        groups: {
          headline: 'Ingrediensgrupper:',
          text: 'Ingrediensgrupper er kategorier, der samler flere relaterede ingredienser eller andre undergrupper af ingredienser. I opskrifter, hvor der anvendes ingrediensgrupper, skal brugeren eller systemet erstatte gruppen med en specifik ingrediens, der hører til denne gruppe. Hvis en ingrediens allerede er tildelt til en automatisk pumpe eller er markeret som tilgængelig i baren, foretager systemet denne erstatning automatisk. Ingredienser, der er tilknyttet pumper, prioriteres i dette valg. \n\nLad os tage et eksempel for at illustrere dette: Forestil dig, at du har en ingrediens ved navn \'Whisky 08/15\', som er en type Bourbon. Bourbon er en undergruppe af den bredere kategori \'Whisky\'. Indenfor kategorien \'Whisky\' findes også en anden undergruppe kaldet \'Scotch\'. \n\nDu har tilføjet \'Whisky 08/15\' til lageret i din bar. CocktailPi genkender nu, at \'Whisky 08/15\' kan bruges i enhver opskrift, der kræver Bourbon eller Whisky generelt. Det er vigtigt at bemærke, at selvom \'Whisky 08/15\' falder under \'Whisky\'-kategorien, kan den ikke bruges i opskrifter, der specifikt kræver \'Scotch\' eller andre specifikke whiskyer, der ikke er Bourbon.'
        },
        restriction_levels: {
          headline: 'Begrænsningsniveauer:',
          text: 'Begrænsningsniveauer fungerer som adgangsniveauer og bestemmer, hvilke ingredienser en bruger må bruge. Ingredienser på niveauet "Offentlig" er tilgængelige for alle. En ingrediens på et højere niveau er kun tilgængelig for brugere på det niveau eller et højere: et højere niveau er mere begrænset. Brugere på "Offentlig" må kun bruge de offentlige ingredienser, brugere på "Fuld adgang" og administratorer alt. Opskrifter med en utilgængelig ingrediens skjules.'
        },
        close_btn_label: 'Luk'
      },
      restriction_levels: {
        headline: 'Begrænsningsniveauer'
      },
      ingredient_groups: {
        headline: 'Ingrediensgrupper',
        create_btn_label: 'Opret gruppe',
        refresh_btn_label: 'Opdater',
        group_table: {
          search_field_label: 'Søg',
          columns: {
            group: 'Gruppe',
            alc_content: 'Alkoholindhold',
            parent_group: 'Hovedgruppe',
            actions: 'Handlinger'
          },
          edit_btn_tooltip: 'Rediger',
          delete_btn_tooltip: 'Slet'
        }
      },
      ingredients: {
        headline: 'Ingredienser',
        create_btn_label: 'Opret ingrediens',
        refresh_btn_label: 'Opdater',
        ingredient_table: {
          search_field_label: 'Søg',
          columns: {
            ingredient: 'Ingrediens',
            type: 'Type',
            alc_content: 'Alkoholindhold',
            bottle_size: 'Flaskestørrelse',
            bottle_price: 'Flaskepris',
            unit: 'Enhed',
            pump_time_multiplier: 'Tidsmultiplikator for pumpe',
            parent_group: 'Hovedgruppe',
            actions: 'Handlinger'
          },
          edit_btn_tooltip: 'Rediger',
          delete_btn_tooltip: 'Slet'
        }
      }
    },
    category_mgmt: {
      headline: 'Kategoristyring',
      create_btn_label: 'Opret kategori',
      refresh_btn_label: 'Opdater',
      no_data_msg: 'Ingen kategorier fundet!',
      delete_dialog: {
        headline: 'Følgende kategori(er) vil blive slettet:',
        ok_btn_label: 'Slet',
        abort_btn_label: 'Afbryd'
      },
      category_table: {
        columns: {
          category: 'Kategori',
          actions: 'Handlinger'
        },
        edit_btn_tooltip: 'Rediger',
        delete_btn_tooltip: 'Slet',
        nr_categories: '{nr} kategori(er) i alt'
      },
      notifications: {
        category_updated: 'Kategori opdateret succesfuldt',
        category_created: 'Kategori oprettet succesfuldt',
        category_deleted: 'Kategori slettet succesfuldt'
      },
      create_dialog: {
        headline_edit: 'Rediger kategori',
        headline_create: 'Opret kategori',
        name_field_label: 'Navn',
        save_btn_label: 'Gem',
        abort_btn_label: 'Afbryd'
      }
    },
    gpio_mgmt: {
      headline: 'GPIO-styring',
      status_box: {
        headline: 'Status',
        pin_box: {
          headline: 'Pin brug',
          pin_usage: 'Pin brug:',
          gpio_boards: 'GPIO boards:'
        },
        i2c_box: {
          headline: 'I2C',
          configure_btn_label: 'Konfigurer',
          status: 'Status:',
          sda_pin: 'SDA-Pin:',
          scl_pin: 'SCL-Pin:'
        }
      },
      local_gpio_box: {
        headline: 'Lokale GPIOs:',
        no_boards_found: 'Ingen boards fundet!'
      },
      i2c_expander_box: {
        add_btn_label: 'Tilføj',
        headline: 'I2C GPIO Expandere:',
        i2c_disabled: 'I2C deaktiveret!',
        no_expanders_found: 'Ingen expandere fundet!'
      },
      delete_dialog: {
        headline: 'Slet {boardName}?',
        ok_btn_label: 'Slet',
        abort_btn_label: 'Afbryd'
      }
    },
    glass_mgmt: {
      headline: 'Glasstyring',
      add_glass_btn_label: 'Opret glas',
      refresh_btn_label: 'Opdater',
      glass_table: {
        columns: {
          name: 'Navn',
          size: 'Størrelse',
          empty_weight: 'Tomvægt',
          default: 'Standard',
          for_single_ingredients: 'Til enkelte ingredienser (Eg. shot)',
          actions: 'Handlinger'
        },
        edit_btn_tooltip: 'Rediger',
        delete_btn_tooltip: 'Slet',
        nr_glasses: '{nr} glas i alt'
      },
      notifications: {
        glass_updated: 'Glas opdateret succesfuldt',
        glass_created: 'Glas oprettet succesfuldt'
      },
      edit_dialog: {
        headline_create: 'Opret glas',
        headline_edit: 'Rediger glas'
      },
      help_dialog: {
        headline: 'Glas:',
        text: "Forskellige typer cocktails serveres typisk i forskellige glasstile, hver med sin unikke størrelse. Når du bestiller en cocktail, har du to muligheder: Du kan enten specificere den ønskede væskemængde, som maskinen skal dispensere, eller du kan vælge en specifik glastype. Hvis du vælger den sidstnævnte mulighed, vil maskinen automatisk dispensere den mængde væske, der passer til det valgte glas' volumen.\n\nBrugeren, der bestiller, vælger altid den ønskede væskemængde. Det er dog muligt at forbinde hver opskrift med et bestemt glas, som vælges som standard.\n\nHvis der ikke er valgt et standardglas for en bestemt opskrift, vil softwaren automatisk anvende det foruddefinerede 'standard' glas.\n\nDet er også muligt at dispensere enkelte ingredienser. For disse ordrer kan et standardglas ligeledes vælges under egenskaben 'Brug til enkelte ingredienser'."
      },
      delete_dialog: {
        headline: 'Slet glas?'
      }
    },
    event_mgmt: {
      headline: 'Begivenhedsstyring',
      add_btn_label: 'Tilføj handling',
      refresh_btn_label: 'Opdater',
      delete_btn_label: 'Slet valgte handlinger',
      action_table: {
        columns: {
          trigger: 'Udløser',
          description: 'Beskrivelse',
          comment: 'Kommentar',
          groups: 'Udførelsesgrupper',
          status: 'Status',
          actions: 'Handlinger'
        },
        view_logs_btn_tooltip: 'Vis logs',
        edit_btn_tooltip: 'Rediger',
        start_btn_tooltip: 'Start',
        delete_btn_tooltip: 'Slet',
        state_running: 'Kører',
        state_stopped: 'Stoppet',
        state_error: 'Fejl',
        kill_btn_label: 'Stop proces'
      },
      delete_dialog: {
        headline: 'Slet Handlinger?'
      },
      edit_dialog: {
        headline_create: 'Opret ny handling',
        headline_edit: 'Rediger handling'
      },
      notifications: {
        action_created: 'Handling oprettet succesfuldt!',
        action_updated: 'Handling opdateret succesfuldt!'
      }
    },
    system_mgmt: {
      general_btn_label: 'Generelt',
      network_btn_label: 'Netværk',
      recipes_btn_label: 'Opskrifter',
      system: {
        headline: 'Systemstyring',
        shutdown_btn_label: 'Luk systemet',
        reverse_proxy_headline: 'Reverse proxy',
        reverse_proxy_label: 'Bag en reverse proxy',
        reverse_proxy_hint: 'Læser klientadressen fra X-Forwarded-For-headeren for at skelne denne enhed fra andre enheder (autologin). Slå kun til, hvis andre enheder kun kan nå CocktailPi gennem proxyen.',
        shutdown_dialog: {
          headline: 'Luk ned?',
          reboot_btn_label: 'Genstart',
          shutdown_btn_label: 'Luk ned',
          abort_btn_label: 'Afbryd'
        }
      },
      wifi: {
        headline: 'Wi-Fi'
      },
      default_filter: {
        headline: 'Standardfilter',
        enable_btn_label: 'Aktivér',
        save_btn_label: 'Gem',
        notifications: {
          settings_updated: 'Indstillinger opdateret!'
        }
      },
      appearance: {
        headline: 'Udseende'
      },
      event_mode: {
        headline: 'Eventtilstand',
        description: 'Den valgte samling bliver til menukortet: alle undtagen admins ser og bestiller kun dens opskrifter. Samlinger og enkelte ingredienser skjules, nye opskrifter tilføjes til samlingen.',
        enable_btn_label: 'Aktivér',
        collection_label: 'Menukort (samling)',
        no_collections: 'Ingen samlinger endnu',
        save_btn_label: 'Gem',
        notifications: {
          settings_updated: 'Indstillinger opdateret!'
        }
      }
    },
    load_cell_mgmt: {
      headline: 'Vejecelle',
      hardware_settings: {
        headline: 'Vejecelle-indstillinger',
        enable_btn_label: 'Aktivér vejecelle',
        clk_pin_label: 'CLK-Pin',
        dt_pin_label: 'DT-Pin',
        save_btn_label: 'Gem',
        cocktail_production_label: 'Cocktailproduktion',
        glass_detection_label: 'Tjek om der står et glas i udleveringsområdet',
        glass_matching_label: 'Genkend glastypen ud fra den målte vægt',
        save_and_return_btn_label: 'Gem og tilbage',
        update_success_message: 'Vejecelle opdateret'
      },
      calibration: {
        headline: 'Kalibrering',
        calibrated_batch_yes: 'Ok',
        calibrated_batch_no: 'Mangler',
        next_btn_label: 'Næste',
        zero_point: {
          headline: 'Nulpunktskalibrering (uden vægt)',
          text: 'Sørg for, at udleveringsområdet er tomt. Tryk på Næste for at registrere vejecellens nulpunkt.'
        },
        known_weight: {
          headline: 'Kalibrering med kendt vægt',
          text: 'Læg en kendt vægt i udleveringsområdet. Indtast vægten i gram i feltet. Tryk på Næste for at registrere vejecellens måling af den kendte vægt.',
          ref_weight_field_label: 'Referencevægt (i g)'
        },
        validation: {
          headline: 'Valideringstest',
          text: 'Læg en vilkårlig vægt i udleveringsområdet. Tryk på Mål for at aflæse vejecellen og sammenlign resultatet med den faktiske vægt.',
          measure_btn_label: 'Mål',
          measure_field_label: 'Måling',
          finish_and_return_btn_label: 'Afslut og tilbage',
          start_over_btn_label: 'Start forfra'
        }
      }
    },
    power_limit_mgmt: {
      headline: 'Strømgrænse',
      hardware_settings: {
        headline: 'Strømgrænse-indstillinger',
        enable_btn_label: 'Aktivér strømgrænse',
        power_limit_label: 'Strømgrænse (i mW)',
        save_btn_label: 'Gem',
        save_and_return_btn_label: 'Gem og tilbage',
        update_success_message: 'Strømgrænse opdateret'
      }
    },
    simple_collections: {
      headline: 'Samlinger',
      no_collections_msg: 'Ingen samlinger fundet!'
    },
    simple_recipes: {
      headline: 'Opskrifter',
      no_data_msg: 'Ingen opskrifter fundet!'
    },
    simple_ingredient_recipes: {
      headline: 'Pumpbare Ingredienser',
      no_data_msg: 'Ingen ingredienser tildelt pumper!'
    },
    simple_collection: {
      headline: 'Samling: {name}',
      no_data_msg: 'Ingen opskrifter fundet!'
    },
    simple_cocktail_progress: {
      no_cocktail_in_progress: 'Der forberedes ingen cocktail i øjeblikket!',
      back_btn_label: 'Tilbage',
      cancel_btn_label: 'Annuller ordre'
    },
    recipe_details: {
      breadcrumb: 'Opskrifter',
      edit_btn_label: 'Rediger',
      produce_btn_label: 'Lav cocktail',
      delete_btn_label: 'Slet',
      glass_label: '({ml}ml) {glass}',
      no_alc_label: 'Uden alkohol',
      alc_label: '{val}% vol.',
      alc_label_range: '{min_val}-{max_val}% vol.',
      description_headline: 'Beskrivelse',
      glass_headline: 'Glas',
      alcohol_headline: 'Alkoholindhold',
      ingredients_headline: 'Ingredienser',
      category_headline: 'Kategorier',
      more_btn_label: 'Flere handlinger',
      recipe_id: 'Opskrift-ID {id}',
      owner: 'af {name} · opdateret {date}',
      collections_headline: 'Samlinger',
      status_on_pump: 'Klar',
      status_by_hand: '{n} tilsættes manuelt',
      status_not_available: 'Kan ikke laves lige nu',
      status_missing: 'Mangler: {names}',
      ingredient_by_hand: 'Tilsættes manuelt',
      ingredient_not_available: 'Ikke tilgængelig',
      not_in_bar: 'ikke i baren',
      notifications: {
        recipe_deleted: 'Opskrift slettet succesfuldt'
      },
      delete_dialog: {
        headline: 'Er du sikker på, at du vil slette denne opskrift?',
        yes_btn_label: 'Slet',
        abort_btn_label: 'Afbryd'
      }
    },
    recipe_edit: {
      headline_new: 'Tilføj Opskrift',
      headline_edit: 'Rediger Opskrift',
      form: {
        name: 'Navn',
        categories: 'Kategorier',
        image: 'Billede',
        remove_image: 'Fjern eksisterende billede',
        desc: 'Beskrivelse',
        default_glass: 'Standardglas'
      },
      save_btn_label: 'Opret',
      update_btn_label: 'Opdater',
      abort_btn_label: 'Afbryd'
    },
    user_editor: {
      limits: {
        title: 'Forbrugsgrænser',
        hint: 'Kun angivne væsker begrænses. Andre tilgængelige ingredienser er ubegrænsede.',
        ingredient: 'Ingrediens eller gruppe',
        amount: 'Mængde',
        period: 'Periode',
        daily: 'Dagligt',
        weekly: 'Ugentligt',
        monthly: 'Månedligt',
        add: 'Tilføj grænse',
        remove: 'Fjern grænse',
        load_error: 'Ingredienser kunne ikke indlæses.'
      },
      headline_edit: 'Rediger bruger',
      headline_profile: 'Min profil',
      headline_create: 'Opret bruger',
      form: {
        columns: {
          username: 'Brugernavn',
          password: 'Adgangskode',
          role: 'Rolle',
          locked: 'Låst',
          restriction_level: 'Begrænsningsniveau'
        },
        default_user: {
          checkbox_local: 'Autologin (lokal)',
          checkbox_remote: 'Autologin (fjernadgang)',
          idle_timeout_label: 'Tilbage til {username} efter inaktivitet',
          idle_timeout_off: 'Fra',
          idle_timeout_minutes: '{minutes} min',
          admin_warning: 'Alle, der kan åbne CocktailPi, får administratorrettigheder uden adgangskode, f.eks. til at ændre pumper, ingredienser og opskrifter eller til at lukke systemet ned.',
          super_admin_warning: 'Alle, der kan åbne CocktailPi, får fuld kontrol uden adgangskode, inklusive GPIO, hændelser (Python-scripts) og opdateringer.'
        },
        save_btn_label: 'Gem',
        abort_btn_label: 'Afbryd',
        edit_btn_label: 'Rediger',
        roles: {
          catalog: 'Katalog',
          user: 'Bruger',
          recipe_creator: 'Opskrifts-Opretter',
          pump_ingredient_editor: 'Pumpe-Ingrediens-Redaktør',
          admin: 'Admin',
          super_admin: 'Super-Admin'
        }
      },
      notifications: {
        user_created: 'Bruger oprettet succesfuldt',
        user_updated: 'Bruger opdateret succesfuldt',
        profile_updated: 'Profil opdateret'
      }
    },
    i2c_mgmt: {
      headline: 'I2C-konfiguration',
      form: {
        enable_label: 'Aktivér I2C',
        sda_pin_label: 'SDA Pin',
        scl_pin_label: 'SCL Pin',
        save_btn_label: 'Gem',
        abort_btn_label: 'Afbryd'
      },
      tutorial: 'Når I2C aktiveres, bruges to GPIO-pins på det lokale board til SDA- og SCL-pinnen på I2C-bussen. Nogle boards tilbyder mere end en I2C-bus. CocktailPi-softwaren understøtter kun en I2C-bus ad gangen. Den understøttede bus er enheden på <div class="q-badge flex inline items-center no-wrap q-badge--single-line q-badge--outline text-black" role="status">/sys/bus/i2c/devices/i2c-1</div> på det underliggende Linux-filsystem. På normale Raspberry PIs er pinsene, der bruges til SDA og SCL, normalt <b>2 for SDA</b> og <b>3 for SDA</b>. Hvis du ikke kan se de pins, du vil bruge her, skal du sørge for, at du ikke allerede har tildelt dem til noget andet.<br><br><b>Felterne for SDA- og SCL-pinnen påvirker ikke den valgte bus.</b>',
      configuration_warning: '<b><u>ADVARSEL!!!:</b></u> Aktivering og deaktivering af I2C-bussen vil udløse unix-kommandoer, der konfigurerer I2C-bussen. Sørg for, at SDA og SCL er valgt korrekt. Ellers kan det ske, at pins er i brug som normale pins og I2C-pins på samme tid. Dette vil få applikationen til at gå ned!'
    },
    pump_setup: {
      headline: 'Pumpeopsætningsassistent ({pumpName})',
      delete_btn_label: 'Slet pumpe',
      name: {
        handle: 'Håndtag',
        headline: 'Hvad skal din pumpe kaldes?',
        pump_identifier_label: 'Pumpeidentifikator'
      },
      hw_pins: {
        handle: 'Hardware pins',
        headline: 'Vælg de pins, der styrer pumpen'
      },
      calibration: {
        handle: 'Kalibrer',
        headline: 'Kalibrer din pumpe',
        tube_capacity_label: 'Slangekapacitet (i mL)',
        tube_capacity_desc: 'Slangekapaciteten angiver mængden af væske, der er nødvendig for at fylde slangen, som forbinder væskebeholderen med uddelerdelen i din cocktailmaskine. Denne oplysning bruges til præcist at fylde slangerne med væske, før der fremstilles en ny drink. Funktionen anvendes også til at tømme slangerne - det vil sige at pumpe væsken tilbage i beholderen - især hvis maskinen ikke har været i brug i længere tid.',
        power_consumption_label: 'Strømforbrug (in mW)',
        power_consumption_desc: 'Hvor meget strøm har denne pumpe brug for? CocktailPi kører kun så mange pumper samtidig, som strømforsyningsenheden kan levere på samme tid. Denne parameter har kun betydning, hvis funktionen \'Strømgrænse\' er aktiveret!',
        power_consumption_link_text: 'Opsæt strømgrænse',
        motor_tester: {
          headline: 'Motortester',
          disable_reason_parameter_missing: 'Krævet pumpe-konfigurationsparameter mangler!',
          stepper_desc: "Her kan du teste din motor og beregne antallet af steps, motoren skal tage for at pumpe en cL. Du kan køre testerne i to tilstande: 'Væske': Fortæl motoren, hvor meget væske den skal pumpe. 'Steps': Fortæl motoren, hvor mange steps den skal tage. Testeren bruges til at kontrollere og finjustere din konfiguration. Du kan også lade testeren beregne antallet af steps, som motoren skal tage for at pumpe en cL. Til dette skal du måle mængden af væske (i mL), som pumpen pumpede under din test. Du kan bruge en vægt til dette. Sørg også for, at dine slanger er fyldt med væske, da testeren ikke tager højde for tomme slanger eller luftbobler! Efterfølgende åbnes et vindue, hvor du kan indtaste dine målinger. Testeren vil derefter rette konfigurationen i henhold til dine målinger.",
          dc_desc: "Her kan du teste din motor og beregne den tid, det tager motoren at pumpe en cL. Du kan køre testeren i to tilstande: 'Væske': Fortæl motoren, hvor meget væske den skal pumpe. 'Tid': Fortæl motoren, hvor lang tid den skal køre. Testeren bruges til at kontrollere og finjustere din konfiguration. Du kan også lade testeren beregne mængden af tid, som motoren skal køre for at pumpe en cL. Til dette skal du måle mængden af væske (i mL), som pumpen pumpede under din test. Du kan bruge en vægt til dette. Sørg også for, at dine slanger er fyldt med væske, da testeren ikke tager højde for tomme slanger eller luftbobler! Efterfølgende åbnes et vindue, hvor du kan indtaste dine målinger. Testeren vil derefter rette konfigurationen i henhold til dine målinger!",
          valve_desc: 'Her kan du teste din ventil og vejecelle. Bemærk, at den pumpede væskemængde måles af vejecellen. Det betyder, at kun væske, der er hældt i glasset, tæller med i den udleverede mængde. I modsætning til stepper- eller DC-pumper tælles væske, der bliver i slangen, ikke med.'
        }
      },
      state: {
        handle: 'Tilstand',
        headline: 'Pumpetilstand',
        pumped_up_label: 'Primet',
        pumped_up_desc: "'Primet'-feltet indeholder oplysninger om fyldningstilstanden af slangene på en pumpe. Hvis slangene ikke er fyldt med væske, vil maskinen fylde dem, før der produceres en cocktail. Dette felt bruges også til at finde ud af, fra hvilke pumper væsken skal pumpes tilbage i beholderen, hvis maskinen ikke er blevet brugt i et stykke tid.",
        filling_level_label: 'Nuværende fyldningsniveau',
        filling_level_desc: 'Det nuværende fyldningsniveau for beholderen, der er forbundet med pumpen. Dette felt bruges til at kontrollere, om der stadig er nok væske tilbage til at producere en cocktail af en bestemt størrelse.',
        ingredient_label: 'Nuværende ingrediens',
        ingredient_desc: 'Valgfri: Ingrediensen, der i øjeblikket er forbundet med pumpen.'
      },
      caption_complete: 'Komplet',
      caption_optional: 'Valgfri',
      continue_step_btn_label: 'Fortsæt',
      go_back_step_btn_label: 'Tilbage',
      finish_setup_btn_label: 'Afslut',
      delete_dialog: {
        headline: 'Slet {name}?',
        yes_btn_label: 'Slet'
      },
      notifications: {
        pump_deleted: '{name} slettet!'
      }
    },
    collection: {
      modify_recipes: 'Rediger opskrifter',
      stop_modify_recipes: 'Stop redigering af opskrifter',
      delete: 'Slet samling',
      add_recipe: 'Tilføj opskrift',
      delete_dialog: {
        ok_btn_label: 'Slet',
        headline: "Slet samling '{name}'?"
      },
      form: {
        name: 'Navn',
        image: 'Billede',
        remove_img: 'Fjern eksisterende billede',
        desc: 'Beskrivelse',
        edit_btn_label: 'Rediger',
        save_btn_label: 'Gem',
        abort_btn_label: 'Afbryd'
      },
      notifications: {
        recipe_added: 'Opskrift tilføjet succesfuldt',
        recipe_removed: 'Opskrift fjernet succesfuldt',
        collection_updated: 'Samling opdateret succesfuldt'
      },
      breadcrumb: 'Samlinger'
    },
    transfer: {
      backup_btn_label: 'Backup',
      backup: {
        download: {
          headline: 'Hent backup',
          text: 'En komplet kopi af denne maskine: opskrifter, ingredienser, pumper, indstillinger og brugere (adgangskoder kun krypteret). Gem den for senere at vende tilbage til denne tilstand eller for at flytte CocktailPi til et nyt SD-kort.',
          btn_label: 'Hent'
        },
        restore: {
          headline: 'Gendan backup',
          text: 'Erstatter den nuværende database med backuppen, også alle brugere. Derefter genstarter CocktailPi, og du logger ind med en konto fra backuppen.',
          btn_label: 'Vælg backupfil',
          uploading: 'Uploader… {percent} %',
          last_restore_failed: 'Den seneste gendannelse ({date}) mislykkedes. De tidligere data blev bevaret.'
        },
        restored_notification: 'Backup gendannet. Log ind med en konto fra backuppen.',
        restore_dialog: {
          headline: 'Gendan backup?',
          created: 'Oprettet {date}',
          recipes: '{n} opskrift | {n} opskrifter',
          ingredients: '{n} ingrediens | {n} ingredienser',
          pumps: '{n} pumpe | {n} pumper',
          users: '{n} bruger | {n} brugere',
          warning: 'Erstatter alle data på denne maskine, også brugerne. Du logger ind igen bagefter.',
          abort_btn_label: 'Afbryd',
          restore_btn_label: 'Gendan'
        },
        restarting: {
          headline: 'Gendanner…',
          text: 'CocktailPi genstarter. Det tager omkring et minut.'
        }
      },
      headline: 'Overførsel',
      export_btn_label: 'Eksport',
      import_btn_label: 'Import',
      import: {
        stepper: {
          select_file: {
            label: 'Vælg fil',
            select_file_btn_label: 'Vælg importfil (.zip)',
            upload_btn_label: 'Upload'
          },
          import_selection: {
            label: 'Vælg import',
            recipes: {
              headline: 'Opskrifter',
              selection_all: 'Importér alle',
              selection_selected: 'Importér valgte',
              selection_none: 'Importér ingen'
            },
            collections: {
              headline: 'Samlinger',
              selection_all: 'Importér alle',
              selection_selected: 'Importér valgte',
              selection_none: 'Importér ingen'
            },
            glasses: {
              headline: 'Glas',
              selection_all: 'Importér alle',
              selection_none: 'Importér ingen'
            },
            categories: {
              headline: 'Kategorier',
              selection_all: 'Importér alle',
              selection_none: 'Importér ingen'
            },
            duplicates: {
              headline: 'Ved dubletter',
              overwrite: 'Overskriv',
              skip: 'Spring over',
              keep: 'Behold begge'
            },
            start_import_btn_label: 'Start import',
            error_upload_file_first: 'Upload først en importfil.'
          },
          complete: {
            label: 'Færdig',
            successful: 'Import gennemført'
          }
        }
      },
      export: {
        recipes: {
          export_all: 'Eksportér alle opskrifter',
          export_selection: 'Eksportér valgte opskrifter',
          export_none: 'Eksportér ingen opskrifter'
        },
        collections: {
          export_all: 'Eksportér alle samlinger',
          export_selection: 'Eksportér valgte samlinger',
          export_none: 'Eksportér ingen samlinger'
        },
        download_btn_label: 'Download eksport'
      }
    },
    dashboard: {
      quotes: {
        q1: 'Hvilken skøn dag til en cocktail!',
        q2: 'Lad aftenen beGINde...',
        q3: 'Keep calm og drik en cocktail!',
        q4: 'Der er altid tid til en cocktail!',
        q5: 'Det skåler jeg på!',
        q6: 'Tro mig, du kan danse!',
        q7: 'Civilisationen begynder med destillation.',
        q8: 'Enhver god historie starter med whisky.',
        q9: 'En god cocktail er et måltid i sig selv.',
        q10: 'Der er altid plads til en tår!',
        q11: 'Ryst den, til den sidder!',
        q12: 'Når livet giver dig citroner, så lav en cocktail.',
        q13: 'Rystet, ikke omrørt.',
        q14: 'Det er cocktailtid.',
        q15: 'I den syvende vin-himmel!',
        q16: 'Læn dig tilbage og nyd det.'
      }
    },
    gpio_expander_edit: {
      headline_add: 'Tilføj I2C GPIO-udvider',
      headline_edit: 'Rediger I2C GPIO-udvider',
      board_name_label: 'Boardnavn',
      board_type_label: 'Vælg boardtype',
      devices_headline: 'Tilgængelige I2C-enheder / adresse',
      recheck_btn_label: 'Tjek igen',
      probing: 'Undersøger adresser...',
      address: 'Adresse {dec} (0x{hex})',
      in_use_by: 'I brug af {name}',
      no_devices: 'Ingen enheder tilsluttet I2C-bussen!'
    }
  },
  component: {
    recipe_collections_btn: {
      save: 'Gem',
      saved: 'Gemt',
      new_collection: 'Ny samling'
    },
    show_img_dialog: {
      close_btn_label: 'Luk'
    },
    simple_recipe_card: {
      no_alc: 'Uden alk.',
      percent_alc: '{percent}% alk.',
      percent_range_alc: '{min} - {max}% alk.'
    },
    simple_recipes_filter_drawer: {
      headline: 'Filter',
      open_btn_label: 'Filter',
      name_field_label: 'Navn',
      contains_ingredients_field_label: 'Indeholder ingredienser',
      order_by_selector_label: 'Sortér efter',
      fabricable_box: {
        headline: 'Fremstillelig:',
        show_all: 'Vis alle',
        show_all_desc: 'Viser alle opskrifter',
        fabricable_owned: 'Fremstillelig med ejede ingredienser',
        fabricable_owned_desc: 'Viser kun opskrifter, der kan produceres med ejede ingredienser',
        fabricable_auto: 'Fuldautomatisk Fremstillelig',
        fabricable_auto_desc: 'Viser kun opskrifter, der kan produceres fuldautomatisk'
      },
      search_btn_label: 'Søg',
      reset_btn_label: 'Nulstil'
    },
    simple_collection_card: {
      name: '{name}',
      nr_cocktails: '{nr} cocktail(s)',
      desc: '{desc}',
      owner: 'af {owner}'
    },
    recipe_search_list: {
      loading: 'Indlæser...'
    },
    recipe_list: {
      no_recipes_found: 'Ingen opskrifter fundet!'
    },
    recipe_search_filter_card: {
      headline: 'Søgemuligheder',
      expert_search_label: 'Ekspertsøgning',
      cocktail_name_field_label: 'Søg',
      fabricable_box: {
        headline: 'Fremstillelig:',
        show_all: 'Vis alle',
        fabricable_owned: 'Fremstillelig med ejede ingredienser',
        fabricable_auto: 'Fuldautomatisk Fremstillelig'
      },
      contains_ingredient_field_label: 'Indeholder ingredienser',
      order_by_selector_label: 'Sortér efter',
      reset_btn_label: 'Nulstil filtre'
    },
    recipe_card: {
      owner_name: 'af {name}',
      ingredient_add_manually_tooltip: 'tilføj manuelt',
      ingredient_not_owned_tooltip: 'ejes ikke',
      no_alc: 'Uden alk.',
      percent_alc: '{percent}% alk.',
      percent_range_alc: '{min} - {max}% alk.'
    },
    ingredient_list: {
      headline: 'Produktionstrin',
      no_steps_added: 'Ingen produktionstrin tilføjet!',
      alc_content: '{nr}% alkoholindhold',
      alc_content_range: '{min} - {max}% alkoholindhold',
      manual_instruction: 'Manuel instruktion:',
      tag_boostable: 'Kan boostes',
      tag_unscaled: 'Uskaleret',
      edit_dialog: {
        edit_headline: 'Rediger Produktionstrin',
        add_headline: 'Tilføj Produktionstrin',
        save_btn_label: 'Gem',
        abort_btn_label: 'Afbryd'
      }
    },
    prod_step_editor: {
      tab_ingredient: 'Ingrediens',
      tab_instruction: 'Instruktion'
    },
    prod_step_editor_ingredient: {
      amount: 'Mængde',
      amount_in: 'Mængde (i {metric})',
      scale_label: 'Skalér med volumen',
      boostable_label: 'Kan boostes'
    },
    prod_step_editor_instruction: {
      instruction_label: 'Instruktion'
    },
    ingredient_selector: {
      default_label: 'Ingrediens',
      alc_content: '{nr}% alkoholindhold',
      alc_content_range: '{min} - {max}% alkoholindhold'
    },
    make_cocktail_dialog: {
      previous_cocktail_finishing_msg: 'Den forrige cocktail er ved at blive afsluttet. Prøv igen om et par sekunder.',
      headline: 'Bestil Cocktail',
      order_btn_label: 'Lav cocktail · {nr} ml',
      price_value: 'Pris: {price}',
      close_btn_label: 'Luk',
      ingredients_headline: 'Ingredienser',
      refill_btn_label: 'Fyld op',
      ingredient: {
        missing: '{nr} {unit} mangler',
        choose: 'Vælg {name}',
        change: 'Skift {name}',
        by_hand: 'Tilføj manuelt',
        by_hand_not_in_bar: 'Tilføj manuelt · ikke i baren'
      },
      group_option: {
        on_pump: 'Automatisk tilføjelig',
        in_bar: 'i baren',
        not_in_bar: 'ikke i baren'
      },
      blocked: {
        cocktail_running: 'Der laves en cocktail lige nu',
        pumps_running: 'Pumperne kører (rengøring eller priming)',
        choose_ingredient: 'Vælg den markerede ingrediens',
        not_enough_liquid: 'For lidt væske tilbage i en pumpe',
        no_glass: 'Stil et glas i udleveringsområdet'
      }
    },
    make_cocktail_amount_to_produce: {
      glass_selector_label: 'Glas',
      badge_auto_detected: 'Genkendt automatisk',
      badge_recipe_default: 'Opskriftens standard',
      badge_global_default: 'Global standard',
      amount_to_produce_label: 'Mængde der skal produceres'
    },
    pump_status: {
      headline: 'Status',
      configure_btn: 'Konfigurer',
      pumps: {
        headline: 'Pumper',
        pumps_installed: 'Installerede pumper:',
        ingredients_installed: 'Tilsluttede ingredienser:'
      },
      reverse_pumping: {
        headline: 'Omvendt pumpning',
        status: 'Status:',
        status_enabled: 'Aktiveret',
        status_disabled: 'Deaktiveret',
        overshoot: 'Overshoot:',
        timer: 'Timer:',
        timer_no_timer_label: 'Aldrig',
        overshoot_no_overshoot_label: 'Nej'
      },
      load_cell: {
        headline: 'Vejecelle',
        status: 'Status:',
        status_enabled: 'Aktiveret',
        status_disabled: 'Deaktiveret',
        calibrated: 'Kalibreret:',
        calibrated_yes: 'Ja',
        calibrated_no: 'Nej',
        check_glass_placed: 'Glasgenkendelse:',
        check_glass_placed_yes: 'Ja',
        check_glass_placed_no: 'Nej',
        match_glass: 'Glastype-match:',
        match_glass_yes: 'Ja',
        match_glass_no: 'Nej'
      },
      power_limit: {
        headline: 'Strømgrænse',
        status: 'Status:',
        status_enabled: 'Aktiveret',
        status_disabled: 'Deaktiveret',
        limit_label: 'Grænse:',
        limit_value: '{limit} mW'
      }
    },
    make_cocktail_customizer: {
      headline: 'Tilpas',
      boost_label: 'Styrke',
      boost_hint: 'Mere eller mindre spiritus, samme mængde i glasset',
      recipe_not_boostable: 'Denne opskrift kan ikke boostes!',
      extra_label: 'Ekstra',
      extra_hint: 'Tilføjes til sidst, oven i mængden',
      add_new_ingredient_btn_label: 'Tilføj ny ingrediens',
      add_new_ingredient_headline: 'Tilføj ingrediens'
    },
    make_cocktail_pump_editor: {
      headline: 'Pumper',
      summary: '{ready} af {total} klar',
      needed_for_cocktail: 'Bruges til denne cocktail',
      required_ingredient: 'Krævet ingrediens',
      ingredient: 'Nuværende Ingrediens',
      filling_level: 'Niveau',
      pumped_up: 'Primet',
      refill_btn_label: 'Fyld',
      state_ready: 'Klar',
      state_incomplete: 'Ukomplet'
    },
    pump_up_btn: {
      tooltip_up: 'Prime',
      tooltip_back: 'Tøm'
    },
    pump_turn_on_btn: {
      tooltip_on: 'Tænd',
      tooltip_off: 'Sluk'
    },
    deleteWarning: {
      delete_btn_label: 'Slet',
      abort_btn_label: 'Afbryd',
      success_notification: 'Slettet succesfuldt!',
      nothing_selected: 'Intet valgt!'
    },
    editDialog: {
      save_btn_label: 'Gem',
      abort_btn_label: 'Afbryd'
    },
    ingredientGroupForm: {
      name: 'Navn',
      parent_group: 'Hovedgruppe'
    },
    ingredient_group_mgmt: {
      create_btn_label: 'Opret gruppe',
      refresh_btn_label: 'Opdater',
      group_table: {
        search_field_label: 'Søg',
        columns: {
          group: 'Gruppe',
          alc_content: 'Alkoholindhold',
          parent_group: 'Hovedgruppe',
          actions: 'Handlinger'
        },
        edit_btn_tooltip: 'Rediger',
        delete_btn_tooltip: 'Slet',
        delete_dialog: {
          headline: 'Slet gruppe?',
          warning: 'Dette fjerner også den valgte gruppe fra alle tilknyttede opskrifter!'
        }
      },
      edit_headline: 'Rediger gruppe',
      create_headline: 'Opret gruppe',
      notifications: {
        group_created: 'Gruppe oprettet succesfuldt',
        group_updated: 'Gruppe opdateret succesfuldt'
      }
    },
    ingredient_restriction_level_mgmt: {
      create_btn_label: 'Opret niveau',
      refresh_btn_label: 'Opdater',
      level_table: {
        columns: {
          level: 'Niveau',
          name: 'Navn',
          users: 'Brugere',
          ingredients: 'Ingredienser',
          actions: 'Handlinger'
        },
        move_up_btn_tooltip: 'Flyt op',
        move_down_btn_tooltip: 'Flyt ned',
        edit_btn_tooltip: 'Rediger',
        delete_btn_tooltip: 'Slet',
        higher_is_more_restricted: 'Et højere niveau er mere begrænset. Brugere må bruge ingredienserne op til deres niveau.'
      },
      create_headline: 'Opret niveau',
      edit_headline: 'Rediger niveau',
      delete_headline: 'Slet {name}?',
      public: 'Offentlig',
      full_access: 'Fuld adgang',
      notifications: {
        level_created: 'Niveau oprettet succesfuldt',
        level_updated: 'Niveau opdateret succesfuldt',
        level_deleted: 'Niveau slettet succesfuldt'
      }
    },
    ingredient_mgmt: {
      create_btn_label: 'Opret ingrediens',
      refresh_btn_label: 'Opdater',
      ingredient_table: {
        search_field_label: 'Søg',
        columns: {
          ingredient: 'Ingrediens',
          type: 'Type',
          alc_content: 'Alkoholindhold',
          bottle_size: 'Flaskestørrelse',
          bottle_price: 'Flaskepris',
          unit: 'Enhed',
          pump_time_multiplier: 'Tidsmultiplikator for pumpe',
          parent_group: 'Hovedgruppe',
          has_image: 'Billede',
          actions: 'Handlinger'
        },
        has_img_col: {
          no_label: 'Nej',
          yes_btn_label: 'Ja / Vis'
        },
        edit_btn_tooltip: 'Rediger',
        delete_btn_tooltip: 'Slet'
      },
      edit_dialog: {
        headline_create: 'Opret ingrediens',
        headline_edit: 'Rediger ingrediens'
      },
      delete_dialog: {
        headline: 'Slet Ingrediens?',
        warning: 'Dette fjerner også den valgte ingrediens fra alle tilknyttede opskrifter!'
      },
      notifications: {
        ingredient_created: 'Ingrediens oprettet succesfuldt',
        ingredient_updated: 'Ingrediens opdateret succesfuldt'
      }
    },
    ingredient_form: {
      restriction_level: 'Begrænsningsniveau',
      name: 'Navn',
      alc_content: 'Alkoholindhold',
      tab_automated: 'Automatiseret',
      tab_manual: 'Manuel',
      parent_group: 'Hovedgruppe',
      image: 'Billede',
      remove_img: 'Fjern eksisterende billede',
      bottle_size: 'Flaskestørrelse',
      bottle_price: 'Flaskepris',
      pump_time_multiplier: 'Tidsmultiplikator for pumpe',
      unit: 'Enhed',
      units: {
        gram: 'gram (g)',
        milliliter: 'milliliter (mL)',
        piece: 'stk',
        teaspoon: 'teskefuld(er)',
        tablespoon: 'spiseskefuld(er)'
      }
    },
    gpio_expander_expansion_item: {
      caption_local: 'Board: Lokal, Anvendelse: {pinsUsed}/{pinsMax}',
      caption_i2c: 'Adresse: {addr}, Board: {board}, Anvendelse: {pinsUsed}/{pinsMax}',
      i2c_backend_restarted: 'I2C-backend genstartet'
    },
    pump_mgmt: {
      headline: 'Pumpestyring',
      add_btn_label: 'Tilføj',
      start_all_btn_label: 'Start alle',
      stop_all_btn_label: 'Stop alle',
      show_pump_details_btn_label: 'Vis detaljer',
      hide_pump_details_btn_label: 'Skjul detaljer',
      no_pumps_found: 'Ingen pumper fundet!',
      notifications: {
        all_stopped: 'Alle pumper stoppet!',
        all_started: 'Alle pumper startet!'
      }
    },
    pump_setup_type_selector: {
      headline: 'Hvilken type pumpe vil du tilføje?',
      dc_pump: 'DC Pumpe',
      valve: 'Ventil',
      stepper_pump: 'Stepper Pumpe'
    },
    pump_card: {
      dc_pump: 'DC Pumpe',
      stepper_pump: 'Stepper Pumpe',
      valve: 'Ventil',
      option_missing: '-- mangler --',
      load_cell_not_calibrated: '-- ikke kalibreret --',
      no_ingredient_placeholder: 'Ingen',
      fallack_name: 'Pumpe #{id}',
      attr: {
        ingredient: 'Ingrediens',
        filling_level: 'Fyldningsniveau',
        time_per_cl: 'Tid pr. cL',
        enable_pin: 'Enable pin',
        running_state: 'Kørende tilstand',
        tube_capacity: 'Slangekapacitet',
        steps_per_cl: 'Steps pr. cL',
        acceleration: 'Acceleration',
        max_steps_per_second: 'Maks. steps pr. sekund',
        step_pin: 'Step pin',
        load_cell: 'Vejecelle',
        power_limit: 'Strømforbrug',
        power_limit_text: '{limit} mW'
      },
      pumpStates: {
        ready: 'Klar',
        incomplete: 'Ukomplet',
        running: 'Kører...',
        suspended: 'Suspenderet'
      },
      pumpUpStates: {
        pumped_up: 'Primet',
        pumped_down: 'Ikke primet'
      },
      notifications: {
        pump_started: '{name} startet!',
        pump_stopped: '{name} stoppet!'
      }
    },
    reverse_pump_settings: {
      headline: 'Omvendt pumpning',
      form: {
        timer_options: {
          in_minutes: '{nr} Minutter',
          never: 'Aldrig'
        },
        enable_label: 'Aktivér omvendt pumpning',
        vd_pin_headline: 'Voltage director pin',
        vd_pin_label: 'Director-Pin',
        forward_state_high_label: 'Tilstand for fremad',
        overshoot_label: 'Overshoot',
        overshoot_hint: 'Hvor kraftigt skal antallet af mL overskydes ved pumpning tilbage?',
        auto_pump_back_timer_label: 'Inaktiv tid indtil automatisk pumpning tilbage',
        save_btn_label: 'Gem',
        forward_state: {
          high: 'High',
          low: 'Low'
        }
      },
      notifications: {
        updated: 'Indstillinger opdateret!'
      }
    },
    pump_tester: {
      unknown_job_running: 'Ukendt job kører!',
      default_disable_reason: 'Deaktiveret!',
      ref_metric: 'Metrik:',
      metrics: {
        liquid: 'Væske',
        liquid_pumped: 'Pumpet væske:',
        liquid_run_val_field: 'mL der skal pumpes',
        steps: 'Steps',
        steps_made: 'Steps taget:',
        steps_run_val_field: 'Step der skal køres',
        time: 'Tid',
        time_taken: 'Brugt tid:',
        time_run_val_field: 'ms der skal køres',
        unknown_run_metric: 'Ukendt enhed'
      },
      true_liquid_pumped_field: 'Faktisk mL pumpet',
      apply_per_cl_metric_value_btn_label: 'Anvend',
      run_btn_label: 'Kør',
      stop_btn_label: 'Stop',
      cancel_job_btn_label: 'Annuller job',
      should_value: '(målværdi)',
      steps_per_cl_label: 'steps/cl'
    },
    pump_setup_dc_hw_pins: {
      control_pin_label: 'Kontrol Pin',
      control_pin_desc: "En DC-motor kan tændes og slukkes ved at forbinde den til og frakoble den fra en strømkilde. Dette gøres normalt ved hjælp af et relæ. Relæet åbner og lukker den elektroniske kreds, hvori motoren er tilsluttet. 'BCM-Pin'-feltet indeholder BCM-nummeret på den pin, der styrer relæet.<br><br><b>Vigtigt:</b> For det lokale board, der tilhører Raspberry Pi, svarer pinnenumrene ikke nødvendigvis til GPIO-numre, men BCM-numre. BCM henviser til 'Broadcom SOC channel'-nummeret, som er nummereringen inde i chippen, der bruges på Raspberry Pi. Disse numre ændredes mellem boardversionerne. Dette link kan hjælpe:",
      power_state_desc: 'Afhængigt af vores opsætning kan motoren køre enten hvis GPIO-pinnen, der styrer pumpen, er sat til høj eller lav. Vælg venligst pin-tilstanden, hvor din pumpe ville køre i din konfiguration.',
      power_state_label: 'Strømtilstand',
      power_state_options: {
        high: 'Høj',
        low: 'Lav'
      }
    },
    pump_setup_dc_calibration: {
      time_per_cl_pin_label: 'Tid pr. cL i ms',
      time_per_cl_pin_desc: '"Tid pr. cL i ms" bestemmer, hvor mange millisekunder (ms) pumpen skal køre for at pumpe en centiliter (cL). Denne værdi bruges til at bestemme, hvor længe pumpen skal køre for at pumpe den ønskede mængde væske fra flasken.'
    },
    pump_setup_stepper_hw_pins: {
      step_pin_label: '(lokal) Step Pin',
      enable_pin_label: 'Enable Pin',
      pin_desc: 'En stepper-motor-driver har normalt tre vigtige pins, der bruges til at styre motoren.\n' +
        '<ul>' +
        '        <li>' +
        '          <b>Step-pin:</b> Modtager et pulssignal for hvert step, motoren skal tage.' +
        '        </li>' +
        '        <li>' +
        '          <b>Enable-pin:</b> Denne pin bestemmer, om motoren skal være spændingssat og dermed aktivt holde sin nuværende position eller ej.' +
        '        </li>' +
        '        <li>' +
        '          <b>Dir-pin:</b> Afgør, hvilken retning motoren tager. Retningen, som motoren kører til, bestemmes af en enkelt pin, der styrer retningen for alle motorer. Denne pin defineres globalt og er ikke en del af denne opsætning! Byg venligst din maskine på en måde, der forbinder denne pin med retninglogikken for alle dine motorer.' +
        '        </li>' +
        '        <li>' +
        '          Din stepper-driver har sandsynligvis også flere pins (step resolution/sleep/...). Konfigurer disse statisk i hardwaren!' +
        '        </li>' +
        '      </ul>' +
        '<b>Vigtigt:</b> For det lokale board, der tilhører Raspberry Pi, svarer pinnenumrene ikke nødvendigvis til GPIO-numre, men BCM-numre. BCM henviser til “Broadcom SOC channel”-nummeret, som er nummereringen inde i chippen, der bruges på Raspberry Pi. Disse numre ændredes mellem boardversionerne. Dette link kan hjælpe:'
    },
    pump_setup_stepper_calibration: {
      acceleration_label: 'Acceleration',
      acceleration_desc: 'Acceleration-feltet bestemmer, hvor hurtigt motoren skal accelerere eller decelerere. Hvis accelerationen er for høj, kan motoren springe steps over, når den accelererer, eller tage for mange steps, når den decelererer. Accelerationen er angivet i steps pr. sekund pr. sekund.',
      max_steps_per_second_label: 'Maks. steps pr. sekund',
      max_steps_per_second_desc: '<p>' +
        '        "Maks. steps pr. sekund"-feltet bestemmer, hvor hurtigt motoren skal spinde ved maks. En omdrejning er normalt opdelt i 200 trin. Dette kan variere afhængigt af motoren og stepper-driver-indstillingerne.' +
        '        Hvis værdien er for høj, kan motoren muligvis ikke følge med og kan springe steps over eller endda slet ikke køre. ' +
        '        Hvis værdien er for lav, kører motoren langsommere end nødvendigt.<br>' +
        '      </p>' +
        '      <p>' +
        '        Reglen er:' +
        '      </p>' +
        '      <ul>' +
        '        <li>højere = hurtigere motor</li>' +
        '        <li>lavere = langsommere motor</li>' +
        '      </ul>',
      steps_per_cl_label: 'Steps pr. cL',
      steps_per_cl_desc: 'Dette felt bestemmer, hvor mange steps motoren skal tage for at pumpe en cL.'
    },
    glass_form: {
      name: 'Navn',
      size: 'Størrelse',
      empty_weight: 'Tomvægt (i g)',
      default_checkbox: 'Standard',
      use_for_single_ingredients_checkbox: 'Brug til enkelte ingredienser',
      load_cell_measure_btn_label: 'Mål'
    },
    event_action_editor_form: {
      comment_label: 'Kommentar',
      execution_groups: {
        label: 'Udførelsesgrupper',
        write_to_create: 'Skriv for at oprette ny gruppe...',
        create_new: '<b>Opret ny:</b> {group}'
      },
      trigger_label: 'Udløser',
      action: {
        label: 'Handling',
        select_action: 'Vælg handling for at se muligheder...',
        options: {
          call_url: 'Ring URL',
          audio: 'Afspil lydfil',
          python: 'Udfør python script',
          nothing: 'Gør ingenting'
        },
        call_url: {
          request_method_label: 'Anmodningsmetode',
          url_label: 'URL'
        },
        audio: {
          file_label: 'Lydfil (maks. 20 MB)',
          volume: 'Lydstyrke {nr}%',
          output_device_label: 'Output-enhed',
          on_repeat_label: 'På gentagelse'
        },
        python: {
          desc: 'Kører en Python-fil. Python 3 bruges. Du kan også se konsoloutput af dit program i realtid.',
          install_lib_tip: 'Nye biblioteker kan installeres med <b>&#60;rodmappe&#62;/venv/bin/pip3 install &#60;bibliotek&#62;</b>, hvor "rodmappe" svarer til mappen, hvor cocktailpi jar-filen ligger. Bemærk venligst, at venv-mappen først oprettes, efter at Python-bibliotekerne er blevet scannet ved hjælp af knappen nedenfor, eller et Python-script er blevet kørt via hændelsessystemet.',
          fetching_libs: 'Henter biblioteker',
          lib_list_lib: 'Bibliotek',
          lib_list_version: 'Version',
          no_libs_found: 'Ingen biblioteker installeret',
          python_file_label: 'Python (maks. 20 MB)'
        },
        nothing: {
          desc: 'Denne handling gør intet. Men den vil afbryde andre igangværende handlinger, der ikke deler udførelsesgrupper med den.'
        }
      },
      installed_libs_label: 'Installerede Python-biblioteker',
      execution_groups_help: {
        headline: 'Udførelsesgrupper',
        intro: 'Handlinger i samme udførelsesgruppe kan udføres samtidigt. Der er 2 tilfælde:',
        no_group_title: 'En handling har ingen udførelsesgruppe:',
        no_group_text: 'Handlingen annullerer ikke kørende handlinger. Den bliver heller ikke annulleret af andre handlinger, der starter. Den annulleres kun, hvis den udføres en gang til.',
        shared_group_title: 'Handlingen deler en udførelsesgruppe med en anden handling:',
        shared_group_text: 'Handlingen annullerer alle andre kørende handlinger (undtagen dem uden udførelsesgruppe), som ikke deler en udførelsesgruppe med den. Den annulleres også, hvis den udføres en gang til. Handlinger med fælles udførelsesgrupper kan udføres samtidigt.'
      }
    },
    cocktail_progress_toast: {
      region_label: 'Cocktailens fremskridt',
      show_details_label: 'Vis detaljer',
      minimize_btn_label: 'Minimer',
      expand_btn_label: 'Vis fremskridt',
      close_btn_label: 'Luk',
      state: {
        running: 'Cocktailen bliver fremstillet',
        manual_ingredient_add: 'Tilføj manuelt',
        manual_action_required: 'Handling påkrævet',
        finished: 'Cocktailen er klar',
        cancelled: 'Fremstilling annulleret',
        error: 'Fremstilling mislykkedes'
      },
      cta_btn_label: 'Vis'
    },
    cocktail_progress_dialog: {
      headline: 'Nuværende fremstillet cocktail',
      close_btn_label: 'Luk',
      show_recipe_btn_label: 'Vis opskrift',
      cancel_btn_label: 'Annuller',
      continue_btn_label: 'Fortsæt',
      tare_btn_label: 'Tarér',
      automatic_label: 'Tilføjes automatisk',
      manual_label: 'Tilføj manuelt',
      instruction_label: 'Vejledning',
      scale_label: 'Vægt',
      error_hint: 'Kontrollér pumper og ingredienser, og prøv igen.',
      scale_over: '{over} g for meget',
      steps_done: '{n} trin fuldført | {n} trin fuldført',
      steps_more: '{n} trin mere | {n} trin mere',
      scale_target: 'af {target} g'
    },
    donation_disclaimer: {
      headline: 'Din støtte er nødvendig!',
      headline_caption: 'Rul ned for at lukke',
      donate_paypal_btn_label: 'Donér via PayPal',
      donate_github_btn_label: 'Donér via GitHub sponsorer',
      headline_2: 'Denne software er gratis, men donationer værdsættes!',
      introduction: 'Denne software er gratis, men det har stadig taget og tager meget tid at udvikle og vedligeholde den. Udvikleren af CocktailPi (mig) udvikler den i sin fritid.',
      main_text: '<p>Her er nogle flere grunde til, hvorfor du bør donere:</p>' +
        '            <ul>\n' +
        '              <li>\n' +
        '                Brugere af denne software bruger normalt store summer penge på hardware (en Raspberry Pi, pumper, et kabinet,\n' +
        '                ...).\n' +
        '                Alligevel ville denne hardware ikke fungere, hvis CocktailPi-softwaren ikke eksisterede.\n' +
        '              </li>\n' +
        '              <li>\n' +
        '                Du tror måske, at nogen andre vil donere, men desværre tror de det også. Før jeg tilføjede denne\n' +
        '                ansvarsfraskrivelse, modtog jeg omkring 50 € i donationer på to år\n' +
        '              </li>\n' +
        '              <li>\n' +
        '                Jeg får normalt ingen feedback for softwaren. Den indsamler ingen data. Jeg har ingen idé om, hvor mange\n' +
        '                mennesker derude, der bruger den.\n' +
        '                En donation og også "stjerner" på GitHub giver mig positiv feedback og motiverer mig til at fortsætte med at arbejde på\n' +
        '                CocktailPi.\n' +
        '              </li>\n' +
        '              <li>\n' +
        '                Udvikling af denne software forårsager omkostninger. Jeg som udvikler køber ofte hardware, blot for at teste\n' +
        '                om det ville fungere med enheden og give mening.\n' +
        '              </li>\n' +
        '            </ul>' +
        '            <p>\n' +
        '              Donation er helt frivillig. Mens softwaren forbliver gratis at bruge, viser dit bidrag\n' +
        '              din påskønnelse for det hårde arbejde og dedikation, der krævedes for at udvikle denne software.\n' +
        '              En donation motiverer mig også til at fortsætte med at forfine og udvide softwarens kapaciteter.\n' +
        '            </p>\n' +
        '            <p>\n' +
        '              Du kan donere ved hjælp af GitHub Sponsors eller Paypal. Du kan vælge et hvilket som helst beløb, som du mener, at softwaren\n' +
        '              er værd for dig.\n' +
        '              Du kan også foretage månedlige donationer, hvis du ønsker at støtte mig og mit arbejde over en periode.\n' +
        '            </p>',
      action_box: {
        donated: {
          headline: 'Tak for din donation!',
          caption: 'Din støtte holder CocktailPi i gang.',
          close_btn: 'Luk meddelelsen',
          revert_btn: 'Jeg vil gerne mindes igen'
        },
        not_donated: {
          headline: 'Mange tak!',
          donated_btn: 'Jeg har doneret',
          close_btn: 'Nej, påmind mig senere'
        },
        lying_is_no_nice: {
          headline: 'Det føles bedre at trykke på denne knap, hvis man har doneret.',
          confirm_btn: 'Bekræft',
          checkbox: 'Jeg vil ikke se denne meddelelse igen',
          go_back: 'Gå tilbage'
        }
      }
    },
    settings_appearance: {
      language: 'Sprog',
      recipe_page_size: 'Opskrifter pr. side',
      recipe_page_size_option: '{nr} opskrifter',
      save_btn_label: 'Gem',
      notifications: {
        settings_updated: 'Indstillinger opdateret!'
      },
      kioskKeyboard: {
        headline: 'Skærmtastatur (kiosk)',
        enable_label: 'Aktivér',
        layout_label: 'Tastaturlayout'
      },
      colors: {
        interface: {
          headline: 'Grænsefladefarver',
          header: 'Header',
          sidebar: 'Sidebar',
          background: 'Baggrund',
          btn_primary: 'Knap / Primær',
          btn_navigation_active: 'Knap / Navigation aktiv',
          card_header: 'Kort / Header',
          card_body: 'Kort / Body',
          card_item_group: 'Kort / Varegruppe'
        },
        simple_view: {
          headline: 'Simpel visningsfarver',
          header: 'Header + Footer',
          sidebar: 'Sidebar',
          background: 'Baggrund',
          btn_primary: 'Knap / Primær',
          btn_navigation: 'Knap / Navigation',
          btn_navigation_active: 'Knap / Navigation aktiv',
          cocktail_progress: 'Cocktail fremskridtsbanner',
          card: 'Kort'
        }
      },
      set_light_btn_label: 'Lyst',
      set_dark_btn_label: 'Mørkt',
      reset_btn_label: 'Nulstil'
    },
    collection_selection_table: {
      col: {
        name: 'Navn',
        description: 'Beskrivelse',
        size: 'Antal opskrifter'
      },
      page_select_all: 'Vælg alle på siden',
      page_deselect_all: 'Fravælg alle på siden',
      search_label: 'Søg i samlinger...',
      no_collections_found: 'Ingen samlinger fundet',
      available_collections: 'Tilgængelige samlinger'
    },
    recipe_selection_table: {
      col: {
        name: 'Navn',
        categories: 'Kategorier',
        ingredient_count: 'Ingredienser',
        alcohol_free: 'Alkoholfri',
        alcohol_free_yes: 'Ja',
        alcohol_free_no: 'Nej'
      },
      page_select_all: 'Vælg alle på siden',
      page_deselect_all: 'Fravælg alle på siden',
      search_label: 'Søg i opskrifter...',
      no_recipes_found: 'Ingen opskrifter fundet',
      available_recipes: 'Tilgængelige opskrifter',
      loading_recipes: 'Indlæser opskrifter...'
    },
    app_socket: {
      connection_lost: 'Forbindelsen er tabt! Genopretter om: {seconds}',
      reconnect_btn_label: 'Forbind nu'
    },
    color_selector_field: {
      pick_btn_label: 'Vælg'
    },
    cocktail_progress_bar: {
      done: 'Færdig!',
      cancelled: 'Annulleret!',
      error: 'Fejl!',
      manual_action: 'Manuel handling påkrævet! ({progress}%)'
    },
    gpio_selector: {
      board_label: 'Board',
      loading_boards: 'Indlæser boards...',
      select_board_first: 'Vælg først et board.',
      loading_pins: 'Indlæser pins...'
    },
    recipe_fabricable_icon: {
      fully_automatic: 'Fuldautomatisk',
      semi_automatic: 'Halvautomatisk',
      missing: 'Manglende ingredienser',
      fully_automatic_tooltip: 'Cocktailen kan laves automatisk!',
      semi_automatic_tooltip: 'Nogle ingredienser skal tilføjes i hånden!',
      missing_tooltip: 'Manglende ingredienser!'
    },
    settings_updater: {
      check_btn_label: 'Søg efter opdatering',
      update_available: 'Opdatering tilgængelig:',
      perform_btn_label: 'Installer opdatering',
      no_update: 'Ingen opdatering tilgængelig! Du bruger den nyeste version. :)',
      performing: 'Installerer opdatering!',
      do_not_power_down: 'Sluk ikke systemet!'
    },
    settings_wifi: {
      not_available: 'Wi-Fi-indstillinger er ikke tilgængelige på dette system. De kræver NetworkManager (Raspberry Pi OS Bookworm eller nyere).',
      status_headline: 'Status',
      wifi_label: 'Wi-Fi',
      lan_label: 'LAN',
      hotspot_label: 'Hotspot',
      wifi_connected: 'Forbundet til {ssid}',
      not_connected: 'Ikke forbundet',
      hotspot_active: 'Aktiv: {ssid}',
      hotspot_password: 'adgangskode: {password}',
      hotspot_off: 'Fra',
      hotspot_hint: 'Hvis CocktailPi ikke har nogen netværksforbindelse (hverken Wi-Fi eller LAN) i 2 minutter, åbner den sit eget Wi-Fi-hotspot, så du kan sætte Wi-Fi op fra en telefon. Så snart et gemt netværk er inden for rækkevidde igen, forbinder den sig til det igen. Et hotspot, der startes her, forbliver tændt, også efter en genstart og med netværksforbindelse, indtil du stopper det.',
      new_password_btn_label: 'Ny adgangskode',
      password_dialog: {
        headline: 'Giv hotspottet en ny adgangskode?',
        text: 'Enheder, der er forbundet til hotspottet, skal forbinde sig igen med den nye adgangskode.'
      },
      start_hotspot_btn_label: 'Start hotspot',
      stop_hotspot_btn_label: 'Stop hotspot',
      networks_headline: 'Netværk inden for rækkevidde',
      scan_btn_label: 'Søg',
      no_networks: 'Ingen netværk fundet',
      connected_badge: 'Forbundet',
      known_badge: 'Gemt',
      known_headline: 'Gemte netværk',
      no_known: 'Ingen gemte netværk',
      abort_btn_label: 'Annuller',
      connect_dialog: {
        headline: 'Forbind til {ssid}',
        password_label: 'Adgangskode',
        password_rule: '8 til 63 tegn',
        saved_password: 'Den gemte adgangskode bruges.',
        open_network: 'Dette netværk er ikke beskyttet af en adgangskode.',
        hotspot_warning: 'Det slår hotspottet fra: enheder på hotspottet mister forbindelsen til CocktailPi.',
        connect_btn_label: 'Forbind'
      },
      forget_dialog: {
        headline: 'Glem {ssid}?',
        text: 'CocktailPi sletter den gemte adgangskode og forbinder sig ikke længere til dette netværk.',
        forget_btn_label: 'Glem'
      },
      notifications: {
        forgotten: 'Netværk glemt',
        hotspot_started: 'Hotspot startet',
        hotspot_stopped: 'Hotspot stoppet',
        hotspot_password_reset: 'Hotspottet har en ny adgangskode'
      }
    },
    hotspot: {
      menu_item: 'Hotspot {ssid}',
      headline: 'CocktailPi-hotspot',
      text: 'CocktailPi har ingen netværksforbindelse og har åbnet sit eget Wi-Fi. Forbind din telefon til det for at sætte Wi-Fi op.',
      text_manual: 'CocktailPi har åbnet sit eget Wi-Fi. Forbind din telefon til det for at nå CocktailPi.',
      step_join: '1. Forbind til Wi-Fi',
      step_setup: '2. Åbn opsætningssiden',
      step_open: '2. Åbn CocktailPi',
      ssid_label: 'Netværk',
      password_label: 'Adgangskode',
      setup_hint: 'Log ind som admin, og vælg derefter dit Wi-Fi.',
      change_wifi_btn_label: 'Sæt Wi-Fi op',
      close_btn_label: 'Luk'
    },
    pump_setup_valve_calibration: {
      explanation: 'En ventil bruger den integrerede vejecelle til at måle den udleverede væskemængde. Når en vejecelle er sat op, kræves der ingen yderligere finjustering af udleveringsenheden. Du kan stadig teste nøjagtigheden af din opsætning her.',
      not_set_up: 'Vejecellen er <b>ikke</b> sat op og <b>ikke</b> kalibreret!',
      not_calibrated: 'Vejecellen er sat op, men <b>ikke</b> kalibreret!',
      ready: 'Vejecellen er sat op og kalibreret!',
      setup_btn_label: 'Opsæt vejecelle'
    }
  },
  constants: {
    recipe_order_options: {
      name_asc: 'Navn stigende',
      name_desc: 'Navn faldende',
      last_update_asc: 'Ældste opdatering først',
      last_update_desc: 'Nyeste opdatering først'
    },
    event_action_trigger_display_names: {
      cocktail_prod_started: 'Cocktailproduktion startet',
      cocktail_prod_manual_interaction_requested: 'Manuel interaktion under cocktailproduktion anmodet',
      cocktail_prod_manual_interaction_completed: 'Manuel interaktion under cocktailproduktion afsluttet',
      cocktail_prod_finished: 'Cocktailproduktion afsluttet',
      cocktail_prod_canceled: 'Cocktailproduktion aflyst',
      application_started: 'Applikation startet'
    }
  }
}
