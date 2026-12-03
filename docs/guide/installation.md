# Installation

CocktailPi is tested on the Raspberry Pi [3](https://amzn.to/3PAkPlz), [4](https://amzn.to/465fkko)
and [5](https://amzn.to/42u11VM) with **Raspberry Pi OS Lite (64-bit)**.
If you want to use a local touchscreen, a Raspberry Pi 4 or 5 is recommended for performance.

::: warning
CocktailPi requires a Raspberry Pi. Other boards like NanoPi or BananaPi are not supported.
:::

## 1. Install the operating system

1. Download the official [Raspberry Pi Imager](https://www.raspberrypi.com/software/).
2. Select `Choose OS` → `Raspberry Pi OS (other)` → `Raspberry Pi OS Lite (64-bit)`.
3. Open the settings (gear icon) and
   - set a hostname,
   - enable SSH,
   - create a user named **`pi`** – the installer expects this user name.
4. Write the image to the SD card, put it into the Pi, connect it to your network and boot it.

## 2. Run the installer

Connect to the Pi via SSH (e.g. `ssh pi@<hostname>` or [PuTTY](https://www.putty.org/) on Windows) and become root:

```bash
sudo -i
```

Then download and start the installer directly from GitHub:

```bash
wget https://raw.githubusercontent.com/alex9849/CocktailPi/refs/heads/master/script/installer/installer.sh -O cocktailpi-installer.sh && chmod +x cocktailpi-installer.sh && ./cocktailpi-installer.sh
```

The installer asks for

1. your language (German / English) and
2. what to install:
   - **CocktailPi** – only the server and web UI
   - **CocktailPi + Touchscreen UI** – additionally sets up a kiosk browser that starts the touchscreen UI on boot

It updates the system, installs Java and all other dependencies, downloads the
[latest release](https://github.com/alex9849/CocktailPi/releases/latest) into `/root/cocktailpi` and
registers CocktailPi as the systemd service `cocktailpi`, which starts automatically on boot.

Useful commands (as root):

```bash
systemctl status cocktailpi     # is it running?
systemctl restart cocktailpi    # restart CocktailPi
tail -f /var/log/cocktailpi.log # follow the log
```

::: tip
Depending on your Pi it can take a moment after boot until the web UI is reachable.
:::

## 3. Open the UI

After the installation the web UI is available on **port 80** of your Pi, e.g. `http://<hostname>/`.
If you chose the touchscreen UI, it starts automatically.

Default login:

| User | Password |
|---|---|
| `admin` | `123456` |

::: tip
Change the default password right after the first login. Forgot it? See [Command line (CLI)](./cli).
:::

Continue with [First steps](./first-steps).

## Updating

Use the [built-in updater](./backup-and-updates#updates) under **Administration → System → General**, or
re-run the installer as root and choose the same option again – it stops the running instance and
replaces it with the latest release. Your data is kept.

## Backup and restore

**Administration → Transfer → Backup** (super admins only) saves and restores a complete copy of the
machine's data, see [Backup, import/export & updates](./backup-and-updates#backup-and-restore).

## Resize the touchscreen UI

If the touchscreen UI is too small or too large, SSH into the Pi again, become root (`sudo -i`) and
run the installer command from above. Choose your language and then
**Configuration: Change size of Touchscreen UI**.

The installer asks for a scaling factor like the zoom of a browser: `1` is the normal size, `1.25` makes
everything 25 % larger, `0.8` 20 % smaller. Any value from `0.25` to `5` works, with a dot or a comma. The
touchscreen UI restarts with the new size after a few seconds. You can run it again as often as you like
until the size fits your screen.

::: tip
Useful values: `1.25` to `1.5` for small screens with a high resolution, `0.8` to `0.9` for large screens
where the cards should get smaller.
:::

## Try it without hardware (Docker)

For testing on a normal computer there is a Docker image that runs CocktailPi in demo mode
(no GPIO access, pumps are simulated):

```bash
docker run -p 8080:8080 alex9849/cocktailpi
```

Then open `http://localhost:8080` in your browser.
