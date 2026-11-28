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
then scales that time for every ingredient. The pump setup wizard guides you through this.

## Add ingredients and assign them to pumps

Create the ingredients you own under **Administration → Ingredients** and assign them to your pumps.
Ingredients that you own but that are not connected to a pump can still be used: CocktailPi
will prompt you to add them by hand during production.

## Order your first cocktail

Open the recipe list. CocktailPi automatically shows which recipes can be made with the
ingredients you have – select one, adjust it if you like, and press order. 🍹

## Need help?

Ask on [Discord](https://discord.gg/kGy7Up4b6S) or open an
[issue on GitHub](https://github.com/alex9849/CocktailPi/issues).
