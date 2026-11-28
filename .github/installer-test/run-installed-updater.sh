#!/bin/bash
# Runs inside the test container: starts the updater that ships with the INSTALLED jar the way CocktailPi does it
# (as a process inside the cocktailpi service's cgroup, so stopping the service affects it like in reality),
# pointed to the fake release API. Usage: run-installed-updater.sh <installed version>
set -u
cd /root/cocktailpi

python3 - <<'PY'
import zipfile
src = zipfile.ZipFile('cocktailpi.jar').read('BOOT-INF/classes/updater/updater.py').decode()
src = src.replace('https://api.github.com/repos/alex9849/CocktailPi/releases', 'http://127.0.0.1:8099/releases')
# older updaters always reboot at the end -> leave a marker instead, the test reboots the container afterwards
src = src.replace('os.system("sudo reboot")', 'open("/tmp/updater-wants-reboot", "w").close()')
open('updater.py', 'w').write(src)
PY

PID=$(pgrep -f 'java.*cocktailpi.jar' | head -1)
CGROUP_PROCS="/sys/fs/cgroup$(cut -d: -f3 "/proc/$PID/cgroup")/cgroup.procs"
rm -f /tmp/updater-wants-reboot /root/updater-run.log
setsid bash -c "echo \$\$ > '$CGROUP_PROCS'; exec python3 updater.py -c '$1' -f cocktailpi.jar > /root/updater-run.log 2>&1" &
UPDATER=$!

for _ in $(seq 1 400); do
  if ! kill -0 "$UPDATER" 2>/dev/null; then break; fi
  sleep 1
done
cat /root/updater-run.log
