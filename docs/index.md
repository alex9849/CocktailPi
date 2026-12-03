---
layout: home

hero:
  name: CocktailPi
  text: Your Raspberry Pi cocktail machine
  tagline: Open source software that controls your pumps, manages your recipes and mixes your drinks – from a touchscreen, a browser or your phone.
  image:
    src: /img/machine.png
    alt: A CocktailPi machine with touchscreen and pumps
  actions:
    - theme: brand
      text: Install now
      link: /guide/installation
    - theme: alt
      text: Build the hardware
      link: /guide/hardware
    - theme: alt
      text: Try the demo
      link: https://demo.cocktailpi.org/

features:
  - icon: 🍹
    title: Recipes & collections
    details: Create and edit recipes in the UI, organise them into categories and collections and see at a glance which drinks can be made right now.
    link: /guide/introduction
  - icon: 📱
    title: Made for every screen
    details: A dedicated touchscreen "simple view" for the machine itself, plus a full admin UI for desktop and mobile.
    link: /guide/screenshots
  - icon: ⚙️
    title: DC pumps, steppers & valves
    details: Mix time-controlled DC pumps, precise stepper pumps and load-cell controlled valves – up to 153 pumps via I²C GPIO expanders.
    link: /guide/pumps
  - icon: 🛒
    title: Your bar & shopping advisor
    details: Tell CocktailPi what else you own. It asks you to add those ingredients by hand and suggests what to buy or connect next.
    link: /guide/bar
  - icon: 👥
    title: Users, roles & event mode
    details: Give guests, recipe writers and admins the right permissions, log in the touchscreen automatically and turn a collection into the menu of your party.
    link: /guide/users-and-roles
  - icon: ⚡
    title: Event system
    details: Trigger Python scripts, play sounds or call URLs when something happens, e.g. when a cocktail is finished.
    link: /guide/events-and-actions
---

## Impressions

Click on a picture to see it in full size. More on the [screenshots page](/guide/screenshots).

<Gallery group="highlights" />

## Install in one command

Flash **Raspberry Pi OS Lite (64-bit)** with a user named `pi`, connect via SSH and run:

```bash
sudo -i
wget https://raw.githubusercontent.com/alex9849/CocktailPi/refs/heads/master/script/installer/installer.sh -O cocktailpi-installer.sh && chmod +x cocktailpi-installer.sh && ./cocktailpi-installer.sh
```

Then open `http://<your-pi>/` and log in with `admin` / `123456`.
See the [installation guide](/guide/installation) for all details.

## Join the community

Questions, want to share your setup or just talk about cocktail machines?
Join the [Discord server](https://discord.gg/kGy7Up4b6S). If you like the project, please give it a
⭐ on [GitHub](https://github.com/alex9849/CocktailPi) – CocktailPi doesn't send any data anywhere,
so stars are the only way to see that people use it.
