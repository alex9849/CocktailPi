# Event mode

At a party you don't want guests to scroll through 300 recipes, most of which need ingredients you don't
have. The **event mode** turns one [collection](./ingredients-and-recipes#categories-and-collections) into
the menu of the evening.

## Setting it up

1. Create a collection with the drinks you want to serve, e.g. "Summer party". Check that they can be made
   (the [shopping advisor](./bar#shopping-advisor) helps with the selection).
2. Go to **Administration → System → Recipes → Event mode**, turn on **Enable**, choose the collection
   under **Menu (collection)** and press **Save**.

![Event mode settings](/img/screenshots/event_mode.png)

To end the event, turn **Enable** off again and save.

## What changes

Everyone **below Admin** – users, guests, the autologin user of the touchscreen – only sees the menu:

- recipe lists, search and the simple view only contain the recipes of the collection, and only these can
  be opened and ordered,
- the categories in the sidebar are reduced to those used on the menu,
- collections, single ingredients, *My recipes* and the shopping advisor are hidden; their pages lead back
  to the recipe list,
- the order history only shows orders of menu recipes,
- new recipes, created by anyone, are added to the menu collection automatically.

Open screens switch to the menu right away, nobody has to reload.

![The simple view during an event](/img/screenshots/sv_event_mode.png)

**Admins and Super-Admins are not affected:** they keep seeing everything, so you can still fix a pump or a
recipe during the party. A chip in their header (*Event mode: Summer party*) reminds them that the event
mode is active; clicking it opens the settings.

If the collection or its owner is deleted, the event mode is turned off.

::: tip
Combine the event mode with an [autologin user](./users-and-roles#autologin-default-users) for the
touchscreen and the **User** role for guests' phones: they get a clean menu and can order, but can't change
anything.
:::

Not to be confused with **Administration → Events**, which runs [actions on events](./events-and-actions).
