# First steps

## Add your pumps

1. Go to **Administration → Pumps** and click **Add pump**.
2. Choose the pump type (DC pump, stepper pump or valve) and fill in the form.

::: warning BCM pin ≠ physical pin
The "BCM pin" is **not** the physical pin number on the header. BCM is the Broadcom SOC channel
number that identifies the GPIO. See the
[pin overview by Pi4J](https://pi4j.com/getting-started/understanding-the-pins/#overview) for a mapping.
:::

DC pumps are calibrated by measuring how long they need for a reference amount of liquid. CocktailPi
then scales that time for every ingredient. The pump setup wizard guides you through this
(more in [Pumps in daily use](./pumps-in-use#calibration)).

If your power supply can't run all pumps at once, set a [power limit](./pumps-in-use#power-limit).

## Add ingredients and assign them to pumps

Create the ingredients you own under **Administration → Ingredients** and assign them to your pumps.
Ingredients that you own but that are not connected to a pump can still be used: put them into the
[bar](./bar) and CocktailPi will prompt you to add them by hand during production.
See [Ingredients & recipes](./ingredients-and-recipes) for ingredient types and groups.

## Order your first cocktail

Open the recipe list. CocktailPi automatically shows which recipes can be made with the
ingredients you have – select one, adjust it if you like, and press order. 🍹
[Making cocktails](./making-cocktails) explains what happens next.

## Secure and set up the machine

- Change the default password and create accounts for the people who use the machine. Pick their
  roles in [Users & roles](./users-and-roles).
- With a touchscreen: set up an autologin user and the on-screen keyboard, see
  [Kiosk & touchscreen](./kiosk).
- Moving the machine to another place? It can join a new WiFi without a keyboard:
  [Network & hotspot](./network).
- Download a [backup](./backup-and-updates) once everything is set up.

## Need help?

Ask on [Discord](https://discord.gg/kGy7Up4b6S) or open an
[issue on GitHub](https://github.com/alex9849/CocktailPi/issues).
