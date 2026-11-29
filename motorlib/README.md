# motorlib

Hardware drivers used by CocktailPi, built on [Pi4J](https://pi4j.com/):

- DC motors, stepper motors (incl. acceleration and multi-stepper control) and the Adafruit Motor HAT (PCA9685)
- I²C GPIO expanders (MCP23017, XL9535)
- HX711 load cell amplifier

The library was developed in its own repository ([alex9849/motorlib](https://github.com/alex9849/motorlib)) and was
moved into the CocktailPi repository including its history. It is built as a regular Maven module together with the
backend, no separate release is needed.
