#!/bin/bash
#
# Executed by the in-app updater (updater.py) as root, after CocktailPi has been stopped and
# before the new server.jar is put in place. It is attached to every release, so it has to be
# idempotent: the updater runs the delta script of every release between the installed and the
# new version.
#
# Migrates installations that are still started via the SysV init script
# (/etc/init.d/cocktailpi -> jar) to a native systemd unit. systemd's SysV compatibility is
# deprecated and will be removed in future Raspberry Pi OS versions.

UNIT_FILE=/etc/systemd/system/cocktailpi.service

if [ -f "$UNIT_FILE" ]; then
    echo "CocktailPi already uses a native systemd unit."
    exit 0
fi

# Find the jar: /etc/init.d/cocktailpi links to it. Fall back to the updater's working directory.
if [ -L /etc/init.d/cocktailpi ]; then
    JAR="$(readlink -f /etc/init.d/cocktailpi)"
else
    JAR="$(pwd)/cocktailpi.jar"
fi
JAR_DIR="$(dirname "$JAR")"

if [ ! -f "$JAR" ]; then
    echo "Could not find the CocktailPi jar ($JAR). Skipping systemd migration." >&2
    exit 0
fi

echo "Migrating CocktailPi ($JAR) to a native systemd unit..."

# KillMode=process: the in-app updater is a child process of CocktailPi and stops this service
# itself. Only the Java process must be stopped, otherwise the updater would get killed as well.
cat > "$UNIT_FILE" << EOF
[Unit]
Description=CocktailPi
Wants=network-online.target
After=network-online.target remote-fs.target sound.target

[Service]
Type=simple
User=root
WorkingDirectory=$JAR_DIR
ExecStart=/usr/bin/java -jar $JAR
SuccessExitStatus=143
KillMode=process
Restart=on-failure
RestartSec=10
StandardOutput=append:/var/log/cocktailpi.log
StandardError=inherit

[Install]
WantedBy=multi-user.target
EOF

if [ -e /etc/init.d/cocktailpi ] || [ -L /etc/init.d/cocktailpi ]; then
    command -v update-rc.d > /dev/null && update-rc.d -f cocktailpi remove > /dev/null 2>&1
    rm -f /etc/init.d/cocktailpi
fi

systemctl daemon-reload
systemctl enable cocktailpi > /dev/null 2>&1
echo "CocktailPi now runs as systemd service (systemctl status cocktailpi)."
