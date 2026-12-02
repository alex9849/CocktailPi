<p align="center">
  <img src="./docs/public/logo.png" alt="CocktailPi logo" width="96">
</p>

<h1 align="center">CocktailPi</h1>

<p align="center">
  <b>Open source software for your Raspberry Pi cocktail machine.</b><br>
  Manage recipes, control your pumps and mix drinks from a touchscreen, a browser or your phone.
</p>

<p align="center">
  <a href="https://github.com/alex9849/CocktailPi/releases/latest"><img src="https://img.shields.io/github/v/release/alex9849/CocktailPi" alt="Latest release"></a>
  <a href="https://github.com/alex9849/CocktailPi/stargazers"><img src="https://img.shields.io/github/stars/alex9849/CocktailPi?style=flat" alt="GitHub stars"></a>
  <a href="https://discord.gg/kGy7Up4b6S"><img src="https://img.shields.io/badge/chat-Discord-5865F2?logo=discord&logoColor=white" alt="Discord"></a>
</p>

<p align="center">
  <a href="https://cocktailpi.org/"><b>📖 Documentation</b></a> ·
  <a href="https://demo.cocktailpi.org/"><b>🍹 Live demo</b></a> ·
  <a href="https://discord.gg/kGy7Up4b6S"><b>💬 Discord</b></a>
</p>

<p align="center">
  <a href="./docs/public/img/screenshots/full/sv_recipes.png"><img src="./docs/public/img/screenshots/sv_recipes.png" alt="CocktailPi touchscreen UI" width="800"></a>
</p>

---

CocktailPi is not only a piece of software – it's a cocktail mixing machine controlled by a Raspberry Pi.
The Pi drives multiple pumps, each with an ingredient assigned. Users pick a recipe in the web UI,
and if all ingredients are available, CocktailPi mixes it.

Admins can create users with different roles and permissions. Users can create their own recipes,
organise them into categories and collections and share them with others. Recipes consist of
production steps – ingredients in the same step are dispensed at the same time, and steps can be
reordered via drag & drop.

## ✨ Features

- Add and edit recipes, categories and collections directly in the UI
- Dedicated **touchscreen UI** for the machine, plus a full admin UI for desktop and mobile
- **Virtual stirring** for evenly mixed drinks
- **DC pumps, stepper pumps and load-cell controlled valves** – mixable in one machine
- Up to **153 pumps** using I²C GPIO expanders (no software limit)
- Automatically detects which recipes can be made with the current ingredients
- Prompts to add ingredients by hand that you own but that aren't connected to a pump
- Written production steps, ingredient substitution and per-order adjustments
- Manual pump control (e.g. for cleaning)
- Multiple users and roles
- **Event system** – run Python scripts or play sounds on events
- Multiple UI languages (German, English, Danish, Spanish, French)
- _…and much more_

## 📸 Impressions

_Click on a screenshot to open it in full resolution._

### Touchscreen UI

| Ordering | Customising an order |
|:---:|:---:|
| <a href="./docs/public/img/screenshots/full/order_dialog.png"><img src="./docs/public/img/screenshots/order_dialog.png" width="400"></a> | <a href="./docs/public/img/screenshots/full/order_customizer.png"><img src="./docs/public/img/screenshots/order_customizer.png" width="400"></a> |
| **Production in progress** | **Collections** |
| <a href="./docs/public/img/screenshots/full/order_production.png"><img src="./docs/public/img/screenshots/order_production.png" width="400"></a> | <a href="./docs/public/img/screenshots/full/sv_collections.png"><img src="./docs/public/img/screenshots/sv_collections.png" width="400"></a> |

### Administration UI

| Recipes | Recipe details |
|:---:|:---:|
| <a href="./docs/public/img/screenshots/full/recipes_desktop.png"><img src="./docs/public/img/screenshots/recipes_desktop.png" width="400"></a> | <a href="./docs/public/img/screenshots/full/recipe_details.png"><img src="./docs/public/img/screenshots/recipe_details.png" width="400"></a> |
| **Pump management** | **Ingredients** |
| <a href="./docs/public/img/screenshots/full/management_pump.png"><img src="./docs/public/img/screenshots/management_pump.png" width="400"></a> | <a href="./docs/public/img/screenshots/full/management_ingredients.png"><img src="./docs/public/img/screenshots/management_ingredients.png" width="400"></a> |

<details>
<summary><b>More screenshots</b></summary>
<br>

| | |
|:---:|:---:|
| <a href="./docs/public/img/screenshots/full/order_production_manual_interaction.png"><img src="./docs/public/img/screenshots/order_production_manual_interaction.png" width="400"></a><br>Prompt to add an ingredient by hand | <a href="./docs/public/img/screenshots/full/sv_pumpable_ingredients.png"><img src="./docs/public/img/screenshots/sv_pumpable_ingredients.png" width="400"></a><br>Ingredients (touchscreen) |
| <a href="./docs/public/img/screenshots/full/management_pump_setup.png"><img src="./docs/public/img/screenshots/management_pump_setup.png" width="400"></a><br>Pump setup | <a href="./docs/public/img/screenshots/full/management_gpio.png"><img src="./docs/public/img/screenshots/management_gpio.png" width="400"></a><br>GPIO / expanders |
| <a href="./docs/public/img/screenshots/full/management_glass.png"><img src="./docs/public/img/screenshots/management_glass.png" width="400"></a><br>Glasses | <a href="./docs/public/img/screenshots/full/management_system.png"><img src="./docs/public/img/screenshots/management_system.png" width="400"></a><br>System settings |
| <a href="./docs/public/img/screenshots/full/management_user.png"><img src="./docs/public/img/screenshots/management_user.png" width="400"></a><br>User management | <a href="./docs/public/img/screenshots/full/desktop_login.jpg"><img src="./docs/public/img/screenshots/desktop_login.png" width="400"></a><br>Login |

</details>

**Try it yourself:** [demo.cocktailpi.org](https://demo.cocktailpi.org/) – user `Admin`, password `123456`

## 🚀 Installation

**Requirements:** Raspberry Pi 3, 4 or 5 with **Raspberry Pi OS Lite (64-bit)** and a user named **`pi`**
(set it in the [Raspberry Pi Imager](https://www.raspberrypi.com/software/) settings together with SSH).

SSH into your Pi and run:

```bash
sudo -i
```

```bash
wget https://raw.githubusercontent.com/alex9849/CocktailPi/refs/heads/master/script/installer/installer.sh -O cocktailpi-installer.sh && chmod +x cocktailpi-installer.sh && ./cocktailpi-installer.sh
```

The installer asks for your language and whether to also set up the **touchscreen UI**. It installs all
dependencies and the [latest release](https://github.com/alex9849/CocktailPi/releases/latest), and starts
CocktailPi as a service.

Afterwards open `http://<your-pi>/` and log in with **`admin`** / **`123456`**.

To **update**, simply run the installer again.

<details>
<summary><b>Forgot your password?</b></summary>
<br>

Reset it on the Pi (as root, in the CocktailPi directory; the server may keep running):

```bash
cd /root/cocktailpi
java -jar cocktailpi.jar user list                       # all users, their role and whether they are locked
java -jar cocktailpi.jar user reset-password <username>  # asks for the new password
java -jar cocktailpi.jar user unlock <username>
```

For scripts, `reset-password` also takes `--password <new password>`.

</details>

➡️ Step-by-step guide, touchscreen resizing and pump setup: **[Installation docs](https://cocktailpi.org/guide/installation)**

<details>
<summary><b>Just want to play around? Run the demo with Docker</b></summary>
<br>

```bash
docker run -p 8080:8080 alex9849/cocktailpi
```

Open [http://localhost:8080](http://localhost:8080). The Docker image runs in demo mode without GPIO access.

</details>

## 🔧 Build the hardware

<img src="./docs/public/img/machine.png" alt="A CocktailPi machine" width="260" align="right">

CocktailPi switches pumps via a relay board (or stepper drivers / valves) connected to the Raspberry Pi's
GPIOs. You can build your machine however you like – the only requirement is a Raspberry Pi.

<br clear="right">

| Basic setup | With reverse pumping | Complex setup |
|:---:|:---:|:---:|
| <a href="./docs/public/img/blueprint.png"><img src="./docs/public/img/blueprint.png" width="260"></a> | <a href="./docs/public/img/blueprint-vd.png"><img src="./docs/public/img/blueprint-vd.png" width="260"></a> | <a href="./docs/public/img/blueprint-max.jpg"><img src="./docs/public/img/blueprint-max-preview.jpg" width="260"></a> |

Blueprints, parts list and a comparison of pump types: **[Hardware docs](https://cocktailpi.org/guide/hardware)**

## ⭐ Support the project

Developing CocktailPi took a lot of time, and there are still many features I want to build.
The software doesn't send any data to me or third parties, so I don't get any feedback about who is
using it. **If you like the project, please give it a star on GitHub** – that's how I know people use it.

You can also support the development via [PayPal](https://www.paypal.com/donate/?hosted_button_id=FQUPSE8DCXFMC).

## 💬 Community & support

Questions, want to share your setup or just talk about cocktail machines?
Join the **[Discord server](https://discord.gg/kGy7Up4b6S)** or open an [issue](https://github.com/alex9849/CocktailPi/issues).

## 📄 License

CocktailPi is licensed under the [Apache License 2.0](LICENSE).
