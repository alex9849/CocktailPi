# Building instructions

To use CocktailPi you need to build your own machine. CocktailPi controls a relay board (or stepper
drivers / valves) that switches the pumps, which pump the different liquids into the glass.
You can build the machine however you like – the only requirement is a **Raspberry Pi**
(NanoPi, BananaPi etc. are not supported).

Not every component below is required; pick what fits your setup. Pay special attention to the
power supply: pumps and power supply must match, and you may need voltage converters.

Once your hardware is ready, continue with the [installation](./installation).

::: info
The blueprints and parts are suggestions only and are provided without warranty.
:::

## Blueprints

Click on a blueprint to see it in full resolution. The Fritzing source files (`.fzz`) can be
downloaded here: [basic](../img/blueprint.fzz){download target="_self"},
[reverse pumping](../img/blueprint-vd.fzz){download target="_self"},
[complex](../img/blueprint-max.fzz){download target="_self"}.

### Basic setup

A minimal setup. Pumps cannot run in reverse.

![Basic setup](/img/blueprint.png)

### Basic setup with reverse pumping

Two additional relays reverse the voltage of the pumps. This allows the software to run pumps
backwards, e.g. to pump leftover liquid from the hoses back into the bottles.

![Setup with voltage director for reverse pumping](/img/blueprint-vd.png)

### Complex setup

An example of what can be connected: I²C GPIO expanders (up to 8), a voltage director, and a mix of
DC and stepper pumps.

![Complex setup with GPIO expander, voltage director, stepper and DC pumps](/img/blueprint-max-preview.jpg){data-zoom-src="/img/blueprint-max.jpg"}

## Which pumps to use?

CocktailPi supports DC pumps, stepper pumps and valves – see [Choosing pumps](./pumps) for a comparison.

## Hardware list

The components are suggestions and not all of them are required. Most parts are available on both
AliExpress and Amazon.

### Basic hardware

| Qty | Part | Where to buy | Notes |
|---|---|---|---|
| 1 | Raspberry Pi | [Amazon](https://www.amazon.de/gp/product/B07TD42S27) | Pi 4 or 5 recommended with a touchscreen |
| 1 | Relay board | [Amazon](https://www.amazon.de/gp/product/B07MJF9Z4K) | one channel per DC pump |
| 8 | Dosing pumps | [Amazon](https://www.amazon.de/gp/product/B07YWGSH3C), [AliExpress](https://de.aliexpress.com/item/33001591978.html) | |
| 8 | Diodes | | reverse current protection, one per pump |
| 1 | Power supply | adjustable 0–24 V: [Amazon](https://www.amazon.de/dp/B0CFQNCK3S) | must suit your pumps and their power consumption |
| | | or higher voltage + buck converter: [Amazon](https://www.amazon.de/AZDelivery-Automatischer-Ampere-Meter-LCD-Anzeige-Spannungswandler-kompatibel/dp/B08T1SXF6M) | this converter only supplies 3 A – you may need more than one |
| | Silicone hose | [Amazon](https://www.amazon.de/gp/product/B073CMM7YK) | |
| | Cables | | choose a cable cross section suitable for the current |

### Faster pumps

| Part | Where to buy |
|---|---|
| 12 V / 24 V dosing pump | [Amazon](https://www.amazon.de/Fafeicy-Peristaltikpumpe-Hochwertige-Dosierpumpe-Aquarienlabor/dp/B08FT4BY5K), [AliExpress](https://de.aliexpress.com/item/32817707131.html) |

### Stepper pumps

| Part | Where to buy | Notes |
|---|---|---|
| Stepper motor pump | [Amazon](https://www.amazon.de/Peristaltikpumpe-Korrosionsbest%C3%A4ndige-vakuumperistaltische-selbstansaugende-Schrittmotor/dp/B08C7W5D23), [AliExpress](https://de.aliexpress.com/item/4000895256060.html) | works with 12 V, 24 V recommended |
| Stepper motor driver | [Amazon](https://www.amazon.de/dp/B07YWV6W4W), [AliExpress](https://de.aliexpress.com/item/1005006476647469.html) | one per stepper motor |
| Stepper driver board (optional) | [Amazon](https://www.amazon.de/3D-Drucker-DRV8825-Schrittmotor-Treiber-Expansion/dp/B07NSVN9BR), [AliExpress](https://de.aliexpress.com/item/1005002915948304.html) | one per driver |

### Power supplies

| Part | Where to buy | Notes |
|---|---|---|
| 5 V step-down converter | [Amazon](https://www.amazon.de/gp/product/B09B833LJ4) | to power the Raspberry Pi |
| 12 V power supply | [Amazon](https://www.amazon.de/gp/product/B01E6RMASC) | for 12 V pumps |
| 12 V power stabiliser | [Amazon](https://www.amazon.de/gp/product/B094QPF7SR) | for battery operation |
| 24 V power supply | [Amazon](https://www.amazon.de/SHNITPWR-Netzteil-Schaltnetzwandler-Lichtleiste-Security/dp/B08BJ5X81C) | |
| 0–24 V adjustable power supply | [Amazon](https://www.amazon.de/dp/B0CFQNCK3S) | |
| Voltage converter / buck converter | [Amazon](https://www.amazon.de/AZDelivery-Automatischer-Ampere-Meter-LCD-Anzeige-Spannungswandler-kompatibel/dp/B08T1SXF6M) | |

### Other

| Part | Where to buy | Notes |
|---|---|---|
| 7" touchscreen | [Amazon](https://www.amazon.de/Waveshare-7inch-Resolution-LCD-HDMI/dp/B01CU7VX5Q) | |
| 16-pin I²C GPIO expander | [Amazon](https://www.amazon.de/dp/B07QL8PNZ8) | for more pumps |
| I²C relay board (1/2/4/8/16 channels) | [AliExpress](https://de.aliexpress.com/item/1005006142513530.html) | |
| 16-channel relay board | [Amazon](https://www.amazon.de/AZDelivery-16-Relais-Optokoppler-Low-Level-Trigger-Arduino/dp/B07N2Z1DWG) | needs 5 V to trigger, the Pi's GPIOs use 3.3 V – use a [level shifter](https://www.amazon.de/gp/product/B07V1FY9W5) |
| 2-channel relay board | [Amazon](https://www.amazon.de/gp/product/B01EQAJP2I) | voltage director for reverse pumping |
| Rectifier diode | [Amazon](https://www.amazon.de/st%C3%BCcke-Dioden-10A10-Hochspannung-Gleichrichterdiode/dp/B07T716L8F) | when combining power supply and power stabiliser |
| LAN cable feed-through | [Amazon](https://www.amazon.de/AAOTOKK-Cat-6-Ethernet-Kabel-Ethernet-Netzwerkanschluss-Panel-Halterung-Verl%C3%A4ngerungskabel/dp/B07VCKMRNX) | for the case |
