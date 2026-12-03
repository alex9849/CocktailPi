#!/bin/bash

langsel=$1


# 1 = CocktailPi
# 2 = CocktailPi + Touchscreen without keyboard
# 3 = CocktailPi + Touchscreen + Keyboard
modsel=$2

# Release assets of the latest release. Can be overridden (used by the installer tests in CI).
DOWNLOAD_URL="${COCKTAILPI_DOWNLOAD_URL:-https://github.com/alex9849/CocktailPi/releases/latest/download}"


# Verifies a downloaded release asset ($1 = asset name, $2 = file) against the release's SHA256SUMS.
# Releases before the checksums were introduced have no SHA256SUMS - then the check is skipped.
function verify_download {
    if [ ! -s /tmp/cocktailpi-SHA256SUMS ]; then
        wget -q "$DOWNLOAD_URL/SHA256SUMS" -O /tmp/cocktailpi-SHA256SUMS || rm -f /tmp/cocktailpi-SHA256SUMS
    fi
    if [ ! -s /tmp/cocktailpi-SHA256SUMS ]; then
        echo "No checksums available for this release, skipping verification of $1"
        return 0
    fi
    expected=$(awk -v name="$1" '$2 == name || $2 == "*" name {print $1}' /tmp/cocktailpi-SHA256SUMS)
    actual=$(sha256sum "$2" | awk '{print $1}')
    if [ -z "$expected" ] || [ "$expected" != "$actual" ]; then
        color r x "Checksum verification of $1 failed! Please try again."
        rm -f "$2"
        exit 1
    fi
}

function color {
    if [ "$1" = "c" ]; then
        txt_color=6
    fi
    if [ "$1" = "g" ]; then
        txt_color=2
    fi
    if [ "$1" = "r" ]; then
        txt_color=1
    fi
    if [ "$1" = "y" ]; then
        txt_color=3
    fi
    if [ "$2" = "n" ]; then
        echo -n "$(tput setaf $txt_color)$3"
    else
        echo "$(tput setaf $txt_color)$3"
    fi
    tput sgr0
}

function select_lang {
    clear
    echo "CocktailPi Installer"
    echo ""
    echo "(1) German"
    echo "(2) English"
    echo "(3) Exit"
    echo ""

    if [ "$langsel" = "" ]; then
        echo "Bitte waehlen Sie ihre Sprache."
        echo -n "Please select your language: "
    else
        color r x "Bitte geben Sie entweder 1,2 oder 3 ein!"
        color r n "Please enter only 1,2 or 3: "
    fi

    read -n 1 langsel
	langselsize=${#langsel}
	if [ "$langselsize" = "0" ]; then
	    langsel=99
        clear
        select_lang
	fi

    for i in $langsel; do
    case "$i" in
        '1')
            clear
        ;;
        '2')
            clear
        ;;
        '3')
            clear
            exit 0
        ;;
        *)
            langsel=99
            clear
            select_lang
        ;;
    esac
    done
}


function select_mode {
    clear
    if [ "$langsel" = "1" ]; then
        echo "Installations Auswahl"
        echo ""
        echo "Wählen sie 1, 2 oder 3 um die entsprechende Installation durchzuführen."
        echo ""
        echo "(1) CocktailPi"
        echo "(2) CocktailPi + Touchscreen UI"
        echo "(3) Konfiguration: Größe der Touchscreen UI ändern"
        echo ""
        echo "(0) Exit"
    else
        echo "Installation selection"
        echo ""
        echo "Choose 1 or 2 or 3 to carry out the corresponding installation."
        echo ""
        echo "(1) CocktailPi"
        echo "(2) CocktailPi + Touchscreen UI"
        echo "(3) Configuration: Change size of Touchscreen UI"
        echo ""
        echo "(0) Exit"
    fi
    echo ""

    if [ "$langsel" = "1" ]; then
        if [ "$modsel" = "" ]; then
            echo -n "Bitte geben Sie ihre Auswahl an: "
        else
            color r n "Bitte geben Sie entweder 1,2,3 oder 0 ein: "
        fi
    else
        if [ "$modsel" = "" ]; then
            echo -n "Please enter your selection: "
        else
            color r n "Please enter either 1,2,3 or 0: "
        fi
    fi

    read -n 1 modsel
	  modselsize=${#modsel}
	  if [ "$modselsize" = "0" ]; then
	      modsel=99
        clear
        select_mode
	fi

    for i in $modsel; do
    case "$i" in
        '1')
            clear
        ;;
        '2')
            clear
        ;;
        '3')
            clear
        ;;
        '0')
            clear
            exit 0
        ;;
        *)
            modsel=99
            clear
            select_mode
        ;;
    esac
    done
}

function select_confirm {
    clear
    echo -e "$1"
    echo ""
    if [ "$langsel" = "1" ]; then
        echo "(1) Bestätigen - Weiter"
    else
        echo "(1) Confirm - Continue"
    fi
    echo ""

    if [ "$langsel" = "1" ]; then
        if [ "$confirmsel" = "" ]; then
            echo -n "Bitte geben Sie ihre Auswahl an: "
        else
            color r n "Bitte bestätigen Sie mit 1: "
        fi
    else
        if [ "$confirmsel" = "" ]; then
            echo -n "Please enter your selection: "
        else
            color r n "Please confirm with 1: "
        fi
    fi

    read -n 1 confirmsel
	  confirmselsize=${#confirmsel}
  	if [ "$confirmselsize" = "0" ]; then
	      confirmsel=99
        clear
        select_confirm "$1"
	  fi

    for i in $confirmsel; do
    case "$i" in
        '1')
            clear
        ;;
        *)
            confirmsel=99
            clear
            select_confirm "$1"
        ;;
    esac
    done
}

function select_confirm_exit {
    clear
    echo -e "$1"
    echo ""
    if [ "$langsel" = "1" ]; then
        echo "(1) Bestätigen - Weiter"
		echo "(2) Beenden"
    else
        echo "(1) Confirm - Continue"
		echo "(2) Exit"
    fi
    echo ""

    if [ "$langsel" = "1" ]; then
        if [ "$confirmsel" = "" ]; then
            echo -n "Bitte geben Sie ihre Auswahl an: "
        else
            color r n "Bitte geben Sie entweder 1 oder 2 ein: "
        fi
    else
        if [ "$confirmsel" = "" ]; then
            echo -n "Please enter your selection: "
        else
            color r n "Please enter either 1 or 2: "
        fi
    fi

    read -n 1 confirmsel
	confirmselsize=${#confirmsel}
	if [ "$confirmselsize" = "0" ]; then
	    confirmsel=99
        clear
        select_confirm_exit "$1"
	fi

    for i in $confirmsel; do
    case "$i" in
        '1')
            clear
        ;;
		'2')
            clear
            exit 0
        ;;
        *)
            confirmsel=99
            clear
            select_confirm_exit "$1"
        ;;
    esac
    done
}


if [ ! -n "$langsel" ]; then
    select_lang
fi

if [ "$(id -u)" != "0" ]; then
    clear
    if [ "$langsel" = "1" ]; then
        color r x "Sie benötigen root Rechte. Wechseln sie zum root-Benutzer mit \"sudo -i\""
    else
        color r x "You need root privileges. Switch to the roor-User using \"sudo -i\""
    fi
    exit 1
fi


if [ ! -n "$modsel" ]; then
    select_mode
fi

if [ "$modsel" = "3" ]; then
  if ! [ -d "/home/pi/.config/chromium-profile/" ]; then
    if [ "$langsel" = "1" ]; then
        color r x "Touchscreen UI ist nicht installiert. Bitte installieren Sie diese zuerst und starten Sie dann das Skript neu!"
    else
        color r x "Touchscreen UI is not installed. Please install it first and restart the script afterwards!"
    fi
    exit 1
  fi

  while true; do
    if [ "$langsel" = "1" ]; then
        read -p "Geben Sie den Skalierungsfaktor der Oberfläche an (z.B. 0.8, 1, 1.25, 1.5): " zoomsel
    else
        read -p "Enter the scaling factor of the UI (e.g. 0.8, 1, 1.25, 1.5): " zoomsel
    fi
    zoomsel="${zoomsel//,/.}"
    # a factor between 0.25 and 5, like the zoom of the browser
    if [[ "$zoomsel" =~ ^[0-9]+([.][0-9]+)?$ ]] && awk "BEGIN { exit ($zoomsel >= 0.25 && $zoomsel <= 5 ? 0 : 1) }"; then
      break
    else
      if [ "$langsel" = "1" ]; then
          color r x "Ungültige Eingabe. Bitte geben Sie eine Zahl zwischen 0.25 und 5 an (1 = normale Größe)."
      else
          color r x "Invalid input. Please enter a number between 0.25 and 5 (1 = normal size)."
      fi
    fi
  done
  # the browser stores the zoom as a level: factor = 1.2 ^ level
  zoomlevel=$(awk "BEGIN { printf \"%.4f\", log($zoomsel) / log(1.2) }")
  FILE="/home/pi/.config/chromium-profile/Default/Preferences"

  # stop the kiosk and wait until it is gone: the browser writes its preferences when it exits, and a new
  # compositor can't take over the screen while the old one still runs
  pkill -x chromium
  pkill -x wayfire
  for i in $(seq 1 40); do
    pgrep -x chromium > /dev/null || pgrep -x wayfire > /dev/null || break
    sleep 0.5
  done

  sudo -u pi mkdir -p "$(dirname "$FILE")"
  if [ ! -s "$FILE" ]; then
    echo '{}' | sudo -u pi tee "$FILE" > /dev/null
  fi
  TMP_FILE=$(sudo -u pi mktemp)
  if sudo -u pi jq --argjson z "$zoomlevel" '.partition.default_zoom_level.x = $z' "$FILE" | sudo -u pi tee "$TMP_FILE" > /dev/null \
      && [ -s "$TMP_FILE" ]; then
    sudo -u pi cp "$TMP_FILE" "$FILE"
  fi
  rm -f "$TMP_FILE"

  PI_ID=$(id -u pi)
  sudo -u pi XDG_RUNTIME_DIR=/run/user/$PI_ID \
    nohup wayfire -c /home/pi/.config/wayfire.ini > /dev/null 2>&1 < /dev/null & disown

  exit 0
fi

is_ssh=0
pid=$$
while [ "$pid" -ne 1 ]; do
    cmd=$(ps -o comm= -p "$pid" 2>/dev/null)

    if [[ "$cmd" == "sshd" ]]; then
        is_ssh=1
        break
    fi

    pid=$(ps -o ppid= -p "$pid" 2>/dev/null | tr -d ' ')
done

users=($(cat /etc/passwd | grep "/bin/bash" | sed 's/:.*//'))
pi_user_found=0
for user in "${users[@]}"; do
    if [ "$user" = "pi" ]; then
      pi_user_found=1
      break
    fi
done

if [ "$pi_user_found" == "0" ]; then
  clear
  	if [ "$langsel" = "1" ]; then
        echo "Der \"pi\"-Benutzer konnte nicht gefunden werden!"
        echo "Bitte flashen Sie Ihr Betriebssystem erneut und setzen Sie den Standardbenutzer auf \"pi\", bevor Sie den Flashvorgang starten!"
  	else
        echo "The \"pi\"-user could not be found!"
        echo "Please re-flash your operating system and set the default user to \"pi\" before starting the flashing process!"
  	fi
  exit 1
fi

wget -q --spider http://google.com
if [ $? -ne 0 ]; then
    clear
    if [ "$langsel" = "1" ]; then
        echo "Keine Internetverbindung! Bitte verbinde den Raspberry Pi mit dem Internet und starte das Skript erneut!"
    else
        echo "No internet connection! Please connect the Raspberry Pi to the internet and restart the script!"
    fi
    exit 1
fi

if [ "$langsel" = "1" ]; then
    echo "Update system..."
else
    echo "Updating system..."
fi
sleep 2
apt-get update && sudo apt-get -y upgrade

clear
if systemctl is-active --quiet cocktailpi; then
    if [ "$langsel" = "1" ]; then
        echo "Stoppe laufende CocktailPi Instanz..."
    else
        echo "Stopping running CocktailPi instance..."
    fi
    systemctl stop cocktailpi
fi

clear
if [ "$langsel" = "1" ]; then
        echo "Installiere benötigte Software..."
    else
        echo "Installing dependencies..."
    fi
sleep 2
apt install --no-install-recommends -y default-jdk i2c-tools python3-full python3-dev python3-pip wget libjna-java alsa-utils nano curl

clear
if [ "$langsel" = "1" ]; then
    echo "Installiere CocktailPi nach /root/cocktailpi"
else
    echo "Installing CocktailPi into /root/cocktailpi"
fi

mkdir -p /root/cocktailpi
rm -f /tmp/cocktailpi-SHA256SUMS
if ! wget -q --show-progress "$DOWNLOAD_URL/server.jar" -O /root/cocktailpi/cocktailpi.jar.download; then
    color r x "Download of CocktailPi failed! Please check your internet connection and try again."
    exit 1
fi
verify_download server.jar /root/cocktailpi/cocktailpi.jar.download
mv /root/cocktailpi/cocktailpi.jar.download /root/cocktailpi/cocktailpi.jar
chmod +x /root/cocktailpi/cocktailpi.jar

# Older versions were started via a SysV init script (/etc/init.d/cocktailpi -> jar).
# systemd's SysV compatibility is deprecated, so remove it in favour of a native systemd unit.
if [ -e /etc/init.d/cocktailpi ] || [ -L /etc/init.d/cocktailpi ]; then
    command -v update-rc.d > /dev/null && update-rc.d -f cocktailpi remove > /dev/null 2>&1
    rm -f /etc/init.d/cocktailpi
fi

clear
if [ "$langsel" = "1" ]; then
    echo "Füge CocktailPi zu Autostart hinzu..."
else
    echo "Adding CocktailPi to the autostart..."
fi
# KillMode=process: the in-app updater is a child process of CocktailPi and stops this service
# itself. Only the Java process must be stopped, otherwise the updater would get killed as well.
cat > /etc/systemd/system/cocktailpi.service << 'EOF'
[Unit]
Description=CocktailPi
Wants=network-online.target
After=network-online.target remote-fs.target sound.target

[Service]
Type=simple
User=root
WorkingDirectory=/root/cocktailpi
ExecStart=/usr/bin/java -jar /root/cocktailpi/cocktailpi.jar
SuccessExitStatus=143
KillMode=process
Restart=on-failure
RestartSec=10
StandardOutput=append:/var/log/cocktailpi.log
StandardError=inherit

[Install]
WantedBy=multi-user.target
EOF
systemctl daemon-reload
systemctl enable cocktailpi > /dev/null 2>&1

if [ "$langsel" = "1" ]; then
    echo "Starte CocktailPi Service..."
else
    echo "Starting CocktailPi service..."
fi
systemctl start cocktailpi


if [ "$modsel" = "1" ]; then
    clear
	if [ "$langsel" = "1" ]; then
	    echo "CocktailPi ist installiert! Das Webinterface sollte unter der IP-Adresse Ihres Raspberry Pi über Ihr Heimnetzwerk erreichbar sein!"
        echo "Bitte beachten Sie, dass es je nach verwendetem Raspberry Pi einige Zeit dauern kann, bis die Software vollständig im Hintergrund gestartet ist und die Website erreichbar ist."
    else
	    echo "CocktailPi has been installed! The webinterface should be reachable under the IP-Address of your Raspberry Pi through your home."
        echo "Please note that depending on which Raspberry Pi you use it can take some time till the software completely booted in the background and the website becomes reachable."
    fi
    exit 0
fi

clear
if [ "$langsel" = "1" ]; then
    echo "Installiere touchscreen software..."
else
    echo "Installing touchscreen dependencies..."
fi

if [ -d /home/pi/wait-for-app-html ]; then
    rm -r /home/pi/wait-for-app-html
fi

sudo -u pi wget -q --show-progress "$DOWNLOAD_URL/wait-for-app.tar" -O /home/pi/wait-for-app.tar
verify_download wait-for-app.tar /home/pi/wait-for-app.tar

sudo -u pi tar -xf /home/pi/wait-for-app.tar -C /home/pi/
sudo -u pi rm /home/pi/wait-for-app.tar

if [ "$langsel" = "1" ]; then
    echo "Bitte warten..."
else
    echo "Please wait..."
fi
raspi-config nonint do_boot_behaviour B2

apt install --no-install-recommends -y chromium rpi-chromium-mods
apt install --no-install-recommends -y wayfire seatd xdg-user-dirs jq

if ! cat /home/pi/.bashrc | grep -q "wayfire -c ~/.config/wayfire.ini"; then
    echo "if [ \"\$(tty)\" = \"/dev/tty1\" ]; then" >> /home/pi/.bashrc
    echo "    wayfire -c ~/.config/wayfire.ini" >> /home/pi/.bashrc
    echo "fi" >> /home/pi/.bashrc
fi

sudo -u pi mkdir -p /home/pi/.config

if [ -f /home/pi/.config/wayfire.ini ]; then
    rm -r /home/pi/.config/wayfire.ini
fi
sudo -u pi touch /home/pi/.config/wayfire.ini

echo "[core]" >> /home/pi/.config/wayfire.ini
echo "plugins = \\" >> /home/pi/.config/wayfire.ini
echo "        autostart" >> /home/pi/.config/wayfire.ini
echo "" >> /home/pi/.config/wayfire.ini
echo "[autostart]" >> /home/pi/.config/wayfire.ini
echo "chromium = chromium /home/pi/wait-for-app-html/index.html --kiosk --noerrdialogs --enable-extensions --disable-component-update --check-for-update-interval=31536000 --disable-infobars --no-first-run --ozone-platform=wayland --enable-features=OverlayScrollbar --disable-features=OverscrollHistoryNavigation --start-maximized --user-data-dir=/home/pi/.config/chromium-profile" >> /home/pi/.config/wayfire.ini
echo "screensaver = false" >> /home/pi/.config/wayfire.ini
echo "dpms = false" >> /home/pi/.config/wayfire.ini


clear
systemctl start cocktailpi
if [ "$modsel" = "2" ]; then
  PI_ID=$(id -u pi)
  sudo -u pi XDG_RUNTIME_DIR=/run/user/$PI_ID \
    nohup wayfire -c /home/pi/.config/wayfire.ini > /dev/null 2>&1 < /dev/null & disown
fi

if [ "$langsel" = "1" ]; then
    echo "CocktailPi wurde installiert und startet jetzt im Hintergrund."
    echo "Es kann einige Zeit dauer, bis sich die Software für den ersten start initialisiert hat."
  	echo ""
  	echo "Wenn dir das Projekt gefällt, kannst du es gerne auf GitHub \"starren\" ;)"
else
    echo "CocktailPi has been installed and is currently starting in the background."
    echo "It can take a while, till the software initialized itself for the first start."
	  echo ""
	  echo "If you like the project, please consider to \"star\" it on GitHub ;)"
fi
