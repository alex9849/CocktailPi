# Users & roles

Every person who uses CocktailPi logs in as a user, and every user has exactly one **role**. The roles
build on each other: each role can do everything the roles below it can, plus a little more. That
way you can let guests order drinks without letting them change your pumps.

Users are managed under **Administration → Users** (admins only).

![User management](/img/screenshots/management_user.png)

## The roles

| Role | Typical use | Can additionally… |
|---|---|---|
| **Catalog** | A menu to browse, e.g. on a screen in the room | Browse recipes, categories and collections, use the simple view. **Can't order.** |
| **User** | Guests and family | Order cocktails and single ingredients, cancel their own order, create collections and edit their own, see the bar (read only) and the order history |
| **Recipe-Creator** | People who write recipes | Create recipes, edit and delete **their own** recipes |
| **Pump-Ingredient-Editor** | The person who refills the machine | Change which ingredients are in the [bar](./bar), use the [shopping advisor](./bar#shopping-advisor) and the order statistics, and in the order dialog: set the ingredient and filling level of a pump, pump up, pump back, turn pumps on and off |
| **Admin** | Whoever runs the machine | Everything in **Administration** except GPIO and Events: ingredients, categories, glasses, users, pumps (name and calibration), reverse pumping and load cell settings, system settings, WiFi, event mode, import/export; edit and delete every recipe and collection; cancel every order |
| **Super-Admin** | The person who built the machine | Hardware and system: add and delete pumps and set their pins, GPIO boards and I²C, power limit, [events & actions](./events-and-actions), [backups](./backup-and-updates) and [updates](./backup-and-updates#updates) |

Some details worth knowing:

- **Recipes and collections are visible to everyone.** "My recipes" only filters the list; there are no
  private recipes.
- The **order history** shows the orders of all users. The statistics need the Pump-Ingredient-Editor role.
- A Pump-Ingredient-Editor can't open the **Pumps** page (that needs Admin). Refilling and pumping up are
  done in the **Pumps** section of the order dialog or from the shopping advisor.
- Admins can't create, edit or delete users with a higher role than their own, and nobody can change
  their own role or lock themselves out. Only a Super-Admin can hand out the Super-Admin role.
- A **locked** user can't log in. Unlock them in the user editor or, if you are locked out yourself, on the
  [command line](./cli).

## Restriction levels

Roles decide what a user may do, **restriction levels** decide which ingredients they may use, e.g. no alcohol
for the kids. Levels are managed under **Administration → Ingredients** and assigned in the user and
ingredient editors.

- Levels work like clearances. The first level, **Public**, is fixed: ingredients on it are available to
  everyone, users on it may only use those. New users and ingredients start there.
- An ingredient on a higher level is only available to the users of that level or a higher one: the
  further down a level is in the list, the more restricted it is.
- The last level, **Full access**, is fixed as well: its users and admins may use everything, also the
  ingredients of levels created later. Ingredients on it are only available to them.
- Recipes with an unavailable ingredient are hidden from the user and don't count in collections. A recipe
  with an [ingredient group](./ingredients-and-recipes) is shown if one of the group's ingredients is
  available, and only those are offered and picked automatically.
- Unavailable ingredients don't show up in the ingredient lists of the user, e.g. when adding an ingredient
  to an order.
- Deleting a level puts its users and ingredients back to **Public**.
- Imports of recipes and ingredients don't carry levels. Restoring a [backup](./backup-and-updates) does.

## The first user

On the first start CocktailPi creates the user **`Admin`** with the password **`123456`** and the role
Super-Admin. Change the password right away (user menu → **My profile**), or create your own Super-Admin
and delete the default one.

Forgot the password? Reset it on the [command line](./cli).

## Autologin (default users)

On a machine in the living room nobody wants to type a password. In the user editor an admin can mark a
user for **Autologin (local)** and/or **Autologin (remote)**. Only admins can change this, also for their
own account:

- **Local** means the browser on the Pi itself, i.e. the touchscreen.
- **Remote** means every other device, e.g. phones in your WiFi.

Whoever opens CocktailPi without logging in is then automatically that user. Pick a harmless role for it,
typically **User**. The editor warns you if you choose an Admin or Super-Admin, because then everyone in
front of the machine gets these rights without a password.

People can still log in with their own account. **Back to {user} after inactivity** sets how long (Off, 2,
5, 10, 15 or 30 minutes, default 5) such a session may stay idle before the client switches back to the
autologin user. This is one value for the whole machine. More on this in [Kiosk & touchscreen](./kiosk).

::: tip Behind a reverse proxy?
If a reverse proxy runs on the Pi, every request looks local. Read
[the reverse proxy section](./kiosk#reverse-proxy) before you enable a local autologin.
:::

## Login with password only

**Administration → Users → Login with password only** hides the username field on the login page:
users log in with their password alone. This is handy on a touchscreen. Make sure every user has a
different password: if a password matches several users, CocktailPi logs in the one with the highest role.

## Consumption limits

An administrator can add optional consumption limits in the create/edit user form. Each row selects a
liquid ingredient or ingredient group, a quantity, and a daily, weekly or monthly period. Ingredients
without a limit remain unlimited, subject to the user's existing role and ingredient restriction level.
Limits apply to administrators too if configured. When ingredient and group limits overlap, both must
have enough remaining allowance. Nested groups include their liquid descendants.

The machine stores whole millilitres. A US fluid ounce input is converted and rounded down to the
nearest whole millilitre. Daily periods begin at local midnight, weekly periods on Monday, monthly
periods on the first day of the month. The machine's time zone is used; unused allowances do not carry over.

Before production, the server checks the final ingredient amounts (including glass size, substitutions
and extras) and rejects orders that exceed a limit. Completed and cancelled orders count their recorded
dispensed quantities, attributed to the ordering account and order start time. An interrupted order without
a terminal history record conservatively counts its reserved amount until its period expires. Manually
added liquid is measured by the recipe's confirmed manual quantities, not actual ingestion.

Existing history is included in current-period totals. Group limits use current liquid group membership.
Removing a limit removes that restriction; deleting an ingredient or a user removes its associated
limit records. Stage 1 does not add a pending order queue or a remaining-allowance dashboard.
