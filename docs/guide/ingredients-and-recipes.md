# Ingredients & recipes

CocktailPi ships with a few hundred recipes and the ingredients they need. You can change all of them
and add your own.

## Ingredient types

Ingredients are managed under **Administration → Ingredients**. There are three kinds:

| Type | What it is | Example |
|---|---|---|
| **Automated** | A liquid that a pump *can* dispense. Always measured in ml. | Vodka, orange juice, simple syrup |
| **Manual** | Something that is always added by hand. Has its own unit. | Mint leaves, lime wedges, egg white |
| **Group** | A generic ingredient that stands for several concrete ones | "Gin", "White Rum", "Orange Liqueur" |

"Automated" only says that the ingredient *could* go on a pump. Whether it actually is on one is decided
on the [Pumps page](./pumps-in-use). An automated ingredient that is not on a pump is added by hand, just
like a manual one.

Fields worth knowing:

- **Alcohol content** in %. CocktailPi computes the alcohol content of every recipe from it.
- **Bottle size** and **Bottle price** (optional): used for the filling level of a pump and to show
  what a cocktail costs.
- **Pump time multiplier** (automated only): for thick liquids like syrups. A DC pump runs that much longer
  for this ingredient. Stepper pumps and valves ignore it.
- **Unit** (manual only): milliliter (ml), gram (g), piece(s), teaspoon(s) or tablespoon(s).

![Ingredient management](/img/screenshots/management_ingredients.png)

## Groups and hierarchies

Recipes rarely care which brand of gin you use. That's what **groups** are for: a recipe asks for "Dry
Gin", and every ingredient in that group can fulfil it. Groups can contain other groups, so you can build a
tree like *Whisky → Bourbon → your bottle*. Put a concrete ingredient into a group with its
**Parent group** field.

When you order a recipe that contains a group, CocktailPi picks a concrete ingredient for it:

1. If ingredients of the group are on a pump, it takes the one with the most liquid left.
2. Otherwise it takes one that is in your [bar](./bar).
3. If neither exists, the group is marked and you choose it yourself.

You can always override the choice in the order dialog (**Change …**). The dialog marks each option as
**Automatically addable**, **in bar** or **not in bar**.

The alcohol content of a group is shown as a range (e.g. *14 – 15% Alc.*), because its ingredients differ.

## Recipes

A recipe has a name, an image, a description, categories, a **Default glass** and its **Production-Steps**.

- **Production steps** run one after another. All ingredients in the same step are dispensed at the same
  time, so put things that may be mixed in any order into one step and keep steps that must happen first
  (e.g. ice, muddled limes) separate. A step can also be an **Instruction**: a text that is shown during
  production and waits until someone presses *Continue*. Details: [Making cocktails](./making-cocktails).
- **Amount (in ml)** is relative. CocktailPi scales the recipe to the glass you order. Turn off **Scale with
  volume** for ingredients that should keep their amount (e.g. a dash of bitters). Ingredients with another
  unit than ml are never scaled.
- **Boostable** marks the ingredients that the *Strength* slider in the order dialog changes, usually the
  spirits.

Recipes are created with the **Recipe-Creator** role and can only be changed by their owner or an admin
(see [Users & roles](./users-and-roles)).

![Recipe details](/img/screenshots/recipe_details.png)

## Categories and collections

- **Categories** (e.g. *Classics*, *Alcohol Free*) are managed by admins under **Administration →
  Categories**. Each one appears in the sidebar under *Cocktails*.
- **Collections** are lists of recipes that recipe creators can create: "Summer party", "Favourites", …
  They have their own image and description and are shown as large tiles in the simple view. A collection
  is also what the [event mode](./event-mode) uses as its menu.

## Exchanging recipes

Recipes, their ingredients and collections can be exported to a ZIP file and imported on another machine,
see [Backup, import/export & updates](./backup-and-updates#import-and-export).
