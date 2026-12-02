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

- Complete configuration from within the UI – no config files to edit
- Add and edit recipes, categories and collections in the UI
- Dedicated touchscreen UI ("simple view") for local usage
- Optimised for touchscreen, desktop and mobile
- Virtual stirring
- Multiple UI languages (German, English, Danish, Spanish, French – contributions welcome)
- Up to 153 pumps using I²C GPIO expanders (no software limit)
- Support for time-controlled DC pumps, stepper pumps and load-cell-measured valves
- Written production steps and prompts to add ingredients by hand that are owned but not connected to a pump
- Ingredient substitution
- Per-order recipe customisations (e.g. stronger / weaker)
- Automatic detection of which recipes can currently be made
- Manual pump control, e.g. as a cleaning program
- Multiple users with different roles
- Event system to run Python scripts or play sounds on events

## Try it

- **Online demo:** [demo.cocktailpi.org](https://demo.cocktailpi.org/) – user `Admin`, password `123456`
- **Screenshots:** see [Screenshots](./screenshots)

## Community & support

Questions, setups to share or just want to talk about cocktail machines?
Join the [Discord server](https://discord.gg/kGy7Up4b6S).

If you like the project, please give it a ⭐ on [GitHub](https://github.com/alex9849/CocktailPi).
CocktailPi doesn't send any data anywhere, so stars are the only way to see that people use it.
