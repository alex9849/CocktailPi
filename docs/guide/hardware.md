# Building instructions

To use CocktailPi you need to build your own machine. CocktailPi controls a relay board (or stepper
drivers / valves) that switches the pumps, which pump the different liquids into the glass.
You can build the machine however you like – the only requirement is a **Raspberry Pi**.

Not every component below is required; pick what fits your setup. Pay special attention to the
power supply: pumps and power supply must match, and you may need voltage converters.

::: info
The blueprints and parts are suggestions only and are provided without warranty.
:::

## Blueprints

The Fritzing source files (`.fzz`) are in the repository under
[`docs/public/img`](https://github.com/alex9849/CocktailPi/tree/master/docs/public/img).

### Basic setup

A minimal setup. Pumps cannot run in reverse.

![Basic setup](/img/blueprint.png)

### Basic setup with reverse pumping

Two additional relays reverse the voltage of the pumps. This allows the software to run pumps
backwards, e.g. to pump leftover liquid from the hoses back into the bottles.

![Setup with voltage director](/img/blueprint-vd.png)

### Complex setup

An example of what can be connected: I²C GPIO expanders (up to 8), a voltage director, and a mix of
DC and stepper pumps.

![Complex setup](/img/blueprint-max.jpg)

## Hardware list

Most parts are available on both AliExpress and Amazon.

### Basic hardware

| Qty | Part | Notes |
|---|---|---|
| 1 | Raspberry Pi 3 / 4 / 5 | Pi 4 or 5 recommended with a touchscreen |
| 1 | Relay board | one channel per DC pump |
| 8 | Dosing pumps (peristaltic) | |
| 8 | Diodes | flyback / reverse-current protection for each pump |
| 1 | Power supply | must match your pumps (e.g. adjustable 0–24 V, or a higher voltage plus a buck converter – note that a typical buck converter only supplies ~3 A) |
| – | Silicone hose | food safe |
| – | Cables | with sufficient cross section for the current |

### Optional

- **Faster pumps:** 12 V / 24 V dosing pumps
- **Stepper pumps:** stepper motor pump (12 V works, 24 V recommended), one stepper driver per motor, optional driver expansion board
- **Power:** 5 V step-down converter for the Pi, 12 V / 24 V power supplies, 12 V stabiliser for battery operation
- **Touchscreen:** e.g. a 7" HDMI touchscreen
- **More pumps:** 16-pin I²C GPIO expander, or an I²C relay board (1/2/4/8/16 channels)
- **16-channel relay board:** needs 5 V to trigger while the Pi's GPIOs use 3.3 V – use a level shifter
- **Reverse pumping:** 2-channel relay board used as voltage director
- **Case:** e.g. a LAN feed-through for the enclosure

The full list with shop links is on [cocktailpi.org/building-instructions](https://cocktailpi.org/building-instructions/).

Next: [choose your pumps](./pumps) or go straight to the [installation](./installation).
