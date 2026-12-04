# Making cocktails

## Ordering

Open a recipe and press **Make cocktail** (in the simple view: tap the recipe). The **Order Cocktail**
dialog shows what will happen before anything runs:

- **Ingredients** – each with an icon: added automatically by a pump, or **Add by hand**. Groups show the
  concrete ingredient CocktailPi picked (e.g. *Vodka → Absolut Vodka*); tap it to choose another one.
- **Glass** – the recipe's default glass, otherwise the glass marked as default under
  **Administration → Glasses**. Switch to **ml** to enter any **Amount to produce** instead.
- **Adjust** – per-order changes, see below.
- **Pumps** – only for Pump-Ingredient-Editors and above: which pumps this cocktail uses, their filling
  level, **Fill** (set to a full bottle), **Pump up**, **Pump back** and **Turn on/off**. Handy when a bottle
  has just been replaced.

![Order dialog on the touchscreen](/img/screenshots/order_dialog.png)

If the cocktail can't be made right now, the button says why: *A cocktail is being made right now*,
*Pumps are running (cleaning or pumping up)*, *Choose the marked ingredient*, *Not enough liquid left in a
pump* or *Place a glass in the dispensing area* (only with a [load cell](./pumps-in-use#load-cell-and-valves)).
The machine makes one cocktail at a time.

### Glasses and scaling

Recipe amounts are relative. CocktailPi scales all ingredients that have **Scale with volume** so that the
cocktail exactly fills the ordered amount. Ingredients without it (a dash of bitters, two pieces of lime)
keep their amount. With a load cell, CocktailPi can also recognise the glass by its weight
(**Auto detected**).

### Stronger, weaker, extra

Open **Adjust** in the order dialog:

- **Strength** – more or less spirits, *same amount in the glass*. The slider changes the ingredients that
  are marked **Boostable** in the recipe, and CocktailPi rescales the rest so the glass is still full. If a
  recipe has no boostable ingredients, the slider is disabled (*Recipe not boostable!*).
- **Extra** – an additional splash of something, *added at the end, on top of the amount*. The recipe's own
  pump ingredients are listed, more can be added with **Add new ingredient**.

![Adjusting an order](/img/screenshots/order_customizer.png)

### Single ingredients

**Cocktails → Ingredients** (simple view: **Ingredients**) lists everything that is on a pump. Order it like
a recipe, e.g. a glass of orange juice, or a shot to check a pump.

## Order queue

Guests can choose and configure their cocktail on their phone and make it later at the machine:

1. On the phone, open a recipe, set it up in the order dialog and press **Add to queue**. Enter a name
   (with a password the username is prefilled, otherwise the name used last on this phone) and confirm. The
   order gets a short number, e.g. *#12*.
2. At the machine, press **Queue** (full UI: in the header, simple view: in the footer; only shown while
   orders are waiting). Your own orders are marked. Tap your order: the order dialog opens with your
   settings, press **Make cocktail**. Once production starts, the order leaves the queue.

Every user can queue, also the **Catalog** role that can't order itself, so a
[remote autologin user](./users-and-roles#autologin-default-users) with that role lets guests queue without
a password. Making a queued order needs the usual right to order. Orders can be removed by the user who queued
them (not by catalog users, guests share them) and by admins. The queue is kept until the machine restarts;
during the [event mode](./event-mode) only orders of recipes on the menu are shown.

## What happens during production

1. **Pumping up.** Pumps whose tubes are empty (not *Pumped Up*) are filled first, so the first cocktail
   after a cleaning isn't short. See [Pumps in daily use](./pumps-in-use#pumping-up-and-back).
2. **The production steps run one after another.** Within a step:
   - ingredients that have to be added by hand come first: the machine pauses and waits for you,
   - then all pumps of the step run **at the same time**. If a [power limit](./pumps-in-use#power-limit)
     is set, CocktailPi splits the step into several rounds,
   - valves run last, one after another, while the load cell weighs the glass.
3. When everything is done, the cocktail is marked as ready.

### Manual additions and instructions

When an ingredient isn't on a pump, or a step is a written **Instruction** ("Add ice", "Stir"),
production pauses. The touchscreen shows what to do; press **Continue** when you're done.

![Prompt to add an ingredient by hand](/img/screenshots/order_production_manual_interaction.png)

### The progress view

- In the **simple view** the progress replaces the recipe list, with a progress banner at the top and
  **Cancel order**.
- In the **full UI** the browser that placed the order opens a detailed view of all steps. Other screens
  show a small progress card in the corner, which opens the same view. The card can be minimised and
  expands by itself when the machine needs you.

![Cocktail in production](/img/screenshots/order_production.png)

**Cancelling** is possible for the person who ordered and for admins. CocktailPi stops all pumps and adds the
liquid that wasn't dispensed back to the pumps' filling levels.

## "Makeable" (fabricable)

A recipe is *fabricable* when CocktailPi can make it with what it has. The recipe lists can be filtered by
it, see [The bar](./bar#why-it-matters):

- **fully automatic** – every ingredient is on a pump,
- **with owned ingredients** – every ingredient is on a pump or in the bar,
- otherwise ingredients are missing.

When you actually order, CocktailPi also checks that the pumps have enough liquid left (their filling level),
that every group can be resolved and, with a load cell, that a glass is in place.

## Order history and statistics

**Me → Order history** lists past orders: who ordered what, the glass, the amount and adjustments, and
whether it finished, was cancelled or failed. **Repeat** opens the order dialog with the same settings.
Every user sees the orders of all users.

The **Statistics** tab (Pump-Ingredient-Editor and above) shows which ingredients were dispensed and the
most ordered recipes over the last 7, 30 or 365 days or a custom range. Useful for knowing what to buy for
the next party.

![Order history](/img/screenshots/order_history.png)
