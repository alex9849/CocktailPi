# Introduction

CocktailPi is not only a piece of software. It's a cocktail mixing machine that is controlled by a
Raspberry Pi. The Pi drives multiple pumps, each of which has an ingredient assigned. CocktailPi
provides a web UI that can be used from the machine's touchscreen, from a desktop browser or from a phone.

Admins can create users and assign them roles with different permissions. Users can create their own
cocktails, and if the machine has all the needed ingredients, they can order them. Recipes can be
categorised, put into collections and shared with other users.

Recipes are made of production steps. Ingredients in the same production step are dispensed at the
same time. The order of the steps can be changed via drag & drop.

## Features

**Making cocktails**

- Hundreds of recipes with images included, plus your own recipes, categories and collections
- Production steps: ingredients in the same step are dispensed at the same time, written instructions and
  prompts to add ingredients by hand in between
- Ingredient groups: a recipe asks for "Gin", any gin you have will do
- Per-order customisation: glass and amount, stronger or weaker, extra ingredients
- Automatic detection of which recipes can be made fully automatically or with the ingredients you own
- [The bar](./bar): ingredients you own but that aren't on a pump, and a shopping advisor that tells you what
  to buy or connect next
- [Order history and statistics](./making-cocktails#order-history-and-statistics)

**Hardware**

- Time-controlled DC pumps, stepper pumps and valves with a load cell
- Many pumps through I²C GPIO expanders (MCP23017, XL9535 relay boards)
- [Reverse pumping](./pumps-in-use#reverse-pumping): empty the tubes back into the bottles, automatically
  after a period of inactivity
- [Power limit](./pumps-in-use#power-limit): never run more pumps at once than your power supply can handle
- Load cell: glass detection and recognising the glass by its weight
- Manual pump control, e.g. as a cleaning program

**Using it**

- Complete configuration from within the UI – no config files to edit
- Touchscreen UI ("simple view") with a built-in on-screen keyboard, plus a responsive UI for desktop and
  mobile
- [Users with six roles](./users-and-roles), from a read-only catalog to the super admin, and autologin for
  the touchscreen
- [Event mode](./event-mode): one collection becomes the menu for your party
- [WiFi setup from the UI](./network) and a setup hotspot when the machine has no network
- Multiple UI languages (English, German, Danish, Spanish, French – contributions welcome)
- [Events & actions](./events-and-actions): run Python scripts, play sounds or call URLs on events
- [Backup and restore, recipe import/export](./backup-and-updates) and a built-in updater

## Try it

- **Online demo:** [demo.cocktailpi.org](https://demo.cocktailpi.org/) – user `Admin`, password `123456`
- **Screenshots:** see [Screenshots](./screenshots)

## Community & support

Questions, setups to share or just want to talk about cocktail machines?
Join the [Discord server](https://discord.gg/kGy7Up4b6S).

If you like the project, please give it a ⭐ on [GitHub](https://github.com/alex9849/CocktailPi).
CocktailPi doesn't send any data anywhere, so stars are the only way to see that people use it.
