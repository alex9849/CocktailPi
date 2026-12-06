# The bar

A cocktail machine only has a handful of pumps, but your shelf has many more bottles, plus limes, mint
and ice. The **bar** is where you tell CocktailPi what you have *besides* the pumps.

## On a pump vs. in the bar

| | On a pump | In the bar |
|---|---|---|
| Where it's set | Pump management / order dialog | **Me → Bar** |
| What it means | The machine dispenses it | You own it and add it by hand when asked |
| Typical ingredients | Spirits, juices, syrups | Lime wedges, mint, soda, rarely used liqueurs |

An ingredient counts as *owned* if it is on a pump **or** in the bar. Both automated and manual
ingredients can be put into the bar.

![The bar](/img/screenshots/bar.png)

## Why it matters

With the bar, CocktailPi knows which recipes you can really make. The recipe lists can be filtered with
**Fabricable:**

- **Show all** – every recipe.
- **Fabricable with owned ingredients** – everything you can make with the pumps *and* the bar.
- **Fabricable fully automatic** – only recipes whose ingredients all come from pumps.

The recipe cards show the same at a glance: in the simple view a **green** header means *fully automatic*,
**yellow** means *semi-automatic* (some ingredients have to be added by hand) and **grey** means missing
ingredients. In the full UI an icon on the card shows the same; hover over it for the explanation
(*The cocktail can be made automatically!*, *Some ingredients have to be added by hand!* or
*Missing ingredients!*).

An admin can set which filter is active by default: **Administration → Settings → General → Default filter**.

During production, CocktailPi stops at every ingredient that isn't on a pump and asks you to add it by hand
(see [Making cocktails](./making-cocktails#manual-additions-and-instructions)). The order dialog shows such
ingredients as **Add by hand**, and as **not in the bar** if you don't own them. They don't block the
order: you can still go and fetch the bottle.

## Who can change it

The bar belongs to the machine, not to a user: everyone sees the same bar. Every **User** can look at it,
adding and removing ingredients needs the **Pump-Ingredient-Editor** role (see
[Users & roles](./users-and-roles)).

## Shopping advisor

**Me → Shopping advisor** (Pump-Ingredient-Editor) uses the pumps and the bar to plan what to buy next.
It only makes suggestions; nothing changes until you press a button.

- **What should I buy?** – picks the ingredients that unlock the most new recipes, together with what you
  already own. Choose how many (**Ingredients to buy**) and which recipes count (all, some collections or
  categories). It also lists the recipes that are **Missing just one ingredient**. **Add to my bar** puts a
  suggestion into the bar, **Exclude** hides it.
- **What should I connect?** – suggests ingredients for your free pumps, so that as many recipes as possible
  can be made fully automatically. **Only ingredients in my bar** limits it to bottles you already have;
  **Connect to pump** assigns a suggestion right away.
- **What do my recipes need?** – for selected recipes: which ingredients are on a pump, in the bar or
  missing, and how many pumps you need to make them all fully automatically.

![Shopping advisor](/img/screenshots/shopping_advisor.png)
