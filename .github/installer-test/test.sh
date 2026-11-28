#!/usr/bin/env bash
#
# Installer + updater tests in a Raspberry Pi OS-like container with systemd (Debian + Raspberry Pi archive).
#
# Usage: test.sh <debian release> <scenario>...
#   scenarios:
#     fresh-1     fresh install "CocktailPi" with the installer of this branch, reboot
#     fresh-2     fresh install "CocktailPi + Touchscreen UI", reboot
#     migration   install the latest public release with its own installer, update to this branch's build with the
#                 updater of the installed release (incl. SysV -> systemd migration via update_linux_delta.sh), reboot
#     update      install this branch's build and update it through the app (backend -> updater):
#                 checksum mismatch (no change), failing new version (rollback), successful update (paged release list)
#
# Needs in $ARTIFACTS: server-9.9.8.jar, server-9.9.9.jar (this branch, built with these versions), wait-for-app.tar
# Runs locally too (Docker on an arm64 machine, e.g. OrbStack on a Mac).
set -euo pipefail

DEBIAN="$1"; shift
HERE="$(cd "$(dirname "$0")" && pwd)"
REPO="$(cd "$HERE/../.." && pwd)"
ARTIFACTS="${ARTIFACTS:-$REPO/installer-test-artifacts}"
IMAGE="cocktailpi-installer-test:$DEBIAN"
WORK="$(mktemp -d)"
FAKE="$WORK/fake"
CONTAINERS=()

log() { echo -e "\n\033[1;34m==> $*\033[0m"; }
fail() { echo -e "\033[1;31mFAILED: $*\033[0m"; exit 1; }
cleanup() {
  for c in "${CONTAINERS[@]}"; do docker rm -f "$c" > /dev/null 2>&1 || true; done
  rm -rf "$WORK"
}
trap cleanup EXIT

cx() { local c="$1"; shift; docker exec "$c" bash -c "$*"; }

start_container() {
  local name="cocktailpi-test-$DEBIAN-$1"
  docker rm -f "$name" > /dev/null 2>&1 || true
  docker run -d --name "$name" --privileged --cgroupns=host -v /sys/fs/cgroup:/sys/fs/cgroup:rw \
    --tmpfs /run --tmpfs /run/lock "$IMAGE" > /dev/null
  CONTAINERS+=("$name")
  wait_for_systemd "$name"
  docker exec "$name" mkdir -p /srv/fake
  docker cp "$HERE/fake_release_server.py" "$name:/srv/fake_release_server.py"
  docker exec -d "$name" python3 /srv/fake_release_server.py /srv/fake
  CONTAINER="$name"
}

wait_for_systemd() {
  for _ in $(seq 1 60); do
    state=$(docker exec "$1" systemctl is-system-running 2>/dev/null || true)
    [[ "$state" == "running" || "$state" == "degraded" ]] && return 0
    sleep 1
  done
  fail "systemd didn't start in $1"
}

reboot_container() {
  log "Reboot"
  docker restart "$1" > /dev/null
  wait_for_systemd "$1"
  docker exec -d "$1" python3 /srv/fake_release_server.py /srv/fake
}

# --- fake release server content (copied into the container) ---------------------------------------------------

reset_fake() { rm -rf "$FAKE"; mkdir -p "$FAKE/latest" "$FAKE/assets"; }

# release_assets <tag> <jar> [corrupt]: server.jar, update_linux_delta.sh, wait-for-app.tar and SHA256SUMS
release_assets() {
  local dir="$FAKE/assets/$1"
  mkdir -p "$dir"
  cp "$2" "$dir/server.jar"
  cp "$REPO/script/update/update_linux_delta.sh" "$ARTIFACTS/wait-for-app.tar" "$dir/"
  (cd "$dir" && sha256sum server.jar wait-for-app.tar update_linux_delta.sh > SHA256SUMS)
  if [[ "${3:-}" == "corrupt" ]]; then
    sed -i.bak "s/^[0-9a-f]*  server.jar$/$(printf '0%.0s' $(seq 1 64))  server.jar/" "$dir/SHA256SUMS" && rm "$dir/SHA256SUMS.bak"
  fi
}

# latest_download <tag>: what the installer downloads (".../releases/latest/download/<name>")
latest_download() { cp "$FAKE/assets/$1/"* "$FAKE/latest/"; }

# write_releases <filler count> <tag>...: GitHub API release list, newest first. The fillers (releases without
# assets) are inserted after the newest release, so that older releases are on later pages of the API.
write_releases() {
  python3 - "$FAKE" "$@" <<'PY'
import json, os, sys
root, fillers, tags = sys.argv[1], int(sys.argv[2]), sys.argv[3:]
def release(tag):
    d = os.path.join(root, "assets", tag)
    names = sorted(os.listdir(d)) if os.path.isdir(d) else []
    return {"tag_name": tag, "draft": False, "prerelease": False,
            "assets": [{"name": n, "browser_download_url": f"http://127.0.0.1:8099/assets/{tag}/{n}"} for n in names]}
filler = [{"tag_name": f"0.0.{i}-filler", "draft": False, "prerelease": False, "assets": []} for i in range(fillers)]
json.dump([release(tags[0])] + filler + [release(t) for t in tags[1:]], open(os.path.join(root, "releases.json"), "w"))
PY
}

push_fake() { cx "$1" "rm -rf /srv/fake/*"; docker cp "$FAKE/." "$1:/srv/fake/"; }

# --- CocktailPi helpers ---------------------------------------------------------------------------------------

api() { cx "$1" "curl -sS -m 10 $2"; }

wait_version() { # <container> <version> [timeout]
  local version=""
  for _ in $(seq 1 "${3:-180}"); do
    version=$(cx "$1" "curl -s -m 3 localhost/api/system/version" 2>/dev/null | python3 -c "import json,sys; print(json.load(sys.stdin)['version'])" 2>/dev/null || true)
    [[ "$version" == "$2" ]] && { echo "version $version is running"; return 0; }
    sleep 1
  done
  cx "$1" "systemctl status cocktailpi --no-pager | head -20; tail -40 /var/log/cocktailpi.log" || true
  fail "expected version $2, got '${version}'"
}

token() {
  cx "$1" "curl -s -X POST localhost/api/auth/login -H 'Content-Type: application/json' -d '{\"username\":\"admin\",\"password\":\"123456\"}'" \
    | python3 -c "import json,sys; print(json.load(sys.stdin)['accessToken'])"
}

create_glass() { # <container> <name>: test data that has to survive updates
  local t; t=$(token "$1")
  cx "$1" "curl -sf -X POST localhost/api/glass/ -H 'Authorization: Bearer $t' -H 'Content-Type: application/json' -d '{\"name\":\"$2\",\"size\":250,\"default\":false,\"useForSingleIngredients\":false}'" > /dev/null
}

expect_glass() {
  local t; t=$(token "$1")
  cx "$1" "curl -sf localhost/api/glass/ -H 'Authorization: Bearer $t'" | grep -q "\"$2\"" || fail "glass $2 is missing"
  echo "data is preserved"
}

expect_native_service() {
  cx "$1" "systemctl is-enabled cocktailpi" | grep -qx enabled || fail "cocktailpi service is not enabled"
  cx "$1" "systemctl show cocktailpi -p FragmentPath --value" | grep -qx /etc/systemd/system/cocktailpi.service \
    || fail "cocktailpi doesn't run as native systemd unit"
  cx "$1" "test ! -e /etc/init.d/cocktailpi" || fail "/etc/init.d/cocktailpi still exists"
  cx "$1" "systemctl show cocktailpi -p KillMode --value" | grep -qx process || fail "KillMode must be 'process'"
  echo "native systemd unit, enabled"
}

run_installer() { # <container> <installer file> <mode> [download url]
  docker cp "$2" "$1:/root/installer.sh"
  cx "$1" "chmod +x /root/installer.sh && cd /root && COCKTAILPI_DOWNLOAD_URL='${4:-}' TERM=dumb ./installer.sh 2 $3" \
    > "$WORK/installer-$1.log" 2>&1 || { tail -40 "$WORK/installer-$1.log"; fail "installer failed"; }
  if grep -qiE "^E: |Unable to locate package|has no installation candidate" "$WORK/installer-$1.log"; then
    grep -iE "^E: |Unable to locate package|has no installation candidate" "$WORK/installer-$1.log"
    fail "apt errors during installation"
  fi
}

# --- scenarios ------------------------------------------------------------------------------------------------

scenario_fresh() { # <mode>
  log "[$DEBIAN] Fresh install, mode $1"
  start_container "fresh-$1"
  local c="$CONTAINER"
  reset_fake; release_assets 9.9.8 "$ARTIFACTS/server-9.9.8.jar"; latest_download 9.9.8; push_fake "$c"
  run_installer "$c" "$REPO/script/installer/installer.sh" "$1" "http://127.0.0.1:8099/latest/download"
  wait_version "$c" 9.9.8
  expect_native_service "$c"
  if [[ "$1" == "2" ]]; then
    for p in chromium rpi-chromium-mods wayfire seatd; do
      cx "$c" "dpkg-query -W -f='\${Status}' $p" | grep -q "install ok installed" || fail "package $p is missing"
    done
    cx "$c" "test -f /home/pi/wait-for-app-html/index.html && grep -q chromium /home/pi/.config/wayfire.ini" \
      || fail "touchscreen UI isn't configured"
    cx "$c" "grep -q 'autologin pi' /etc/systemd/system/getty@tty1.service.d/autologin.conf" || fail "no console autologin"
    echo "touchscreen kiosk is configured"
  fi
  reboot_container "$c"
  wait_version "$c" 9.9.8
  log "[$DEBIAN] Fresh install, mode $1: OK"
}

scenario_migration() {
  local tag
  tag=$(curl -sf https://api.github.com/repos/alex9849/CocktailPi/releases/latest | python3 -c "import json,sys; print(json.load(sys.stdin)['tag_name'])")
  log "[$DEBIAN] Update of a $tag installation (installed with the installer of $tag) with its own updater"
  curl -sf "https://raw.githubusercontent.com/alex9849/CocktailPi/$tag/script/installer/installer.sh" -o "$WORK/installer-$tag.sh"
  start_container migration
  local c="$CONTAINER"
  run_installer "$c" "$WORK/installer-$tag.sh" 1
  wait_version "$c" "$tag"
  create_glass "$c" "Migration glass"

  reset_fake; release_assets 9.9.9 "$ARTIFACTS/server-9.9.9.jar"; write_releases 0 9.9.9 "$tag"; push_fake "$c"
  # The installed release's updater, started like the app does it, pointed to the fake release API
  docker cp "$HERE/run-installed-updater.sh" "$c:/root/run-installed-updater.sh"
  cx "$c" "bash /root/run-installed-updater.sh '$tag'"
  reboot_container "$c"
  wait_version "$c" 9.9.9
  expect_native_service "$c"
  expect_glass "$c" "Migration glass"
  log "[$DEBIAN] Update of a $tag installation: OK"
}

perform_update() { # <container>: the "update" button in the app
  local t; t=$(token "$1")
  cx "$1" "rm -f /root/cocktailpi/updater.log"
  cx "$1" "curl -sf -X POST localhost/api/system/performupdate -H 'Authorization: Bearer $t'" > /dev/null || {
    cx "$1" "curl -s localhost/api/system/checkupdate -H 'Authorization: Bearer $t'"; fail "update request failed"; }
}

wait_updater_log() { # <container> <text>
  for _ in $(seq 1 400); do
    cx "$1" "grep -q '$2' /root/cocktailpi/updater.log 2>/dev/null" && { cx "$1" "cat /root/cocktailpi/updater.log"; return 0; }
    sleep 1
  done
  cx "$1" "cat /root/cocktailpi/updater.log" || true
  fail "updater.log doesn't contain '$2'"
}

scenario_update() {
  log "[$DEBIAN] Updates through the app"
  start_container update
  local c="$CONTAINER"
  reset_fake; release_assets 9.9.8 "$ARTIFACTS/server-9.9.8.jar"; latest_download 9.9.8; push_fake "$c"
  run_installer "$c" "$REPO/script/installer/installer.sh" 1 "http://127.0.0.1:8099/latest/download"
  cx "$c" "printf 'alex9849.app.releasesUrl=http://127.0.0.1:8099/releases\nalex9849.app.updaterHealthTimeout=60\n' > /root/cocktailpi/application.properties && systemctl restart cocktailpi"
  wait_version "$c" 9.9.8
  create_glass "$c" "Update glass"

  log "Checksum mismatch: nothing must change"
  local started; started=$(cx "$c" "systemctl show cocktailpi -p ExecMainStartTimestamp --value")
  reset_fake; release_assets 9.9.9 "$ARTIFACTS/server-9.9.9.jar" corrupt; write_releases 120 9.9.9 9.9.8; push_fake "$c"
  perform_update "$c"
  wait_updater_log "$c" "Update aborted"
  wait_version "$c" 9.9.8 5
  [[ "$(cx "$c" "systemctl show cocktailpi -p ExecMainStartTimestamp --value")" == "$started" ]] || fail "CocktailPi was restarted"

  log "New version doesn't start: roll back"
  # the release 9.9.9 contains the 9.9.8 jar -> the health check never sees version 9.9.9
  reset_fake; release_assets 9.9.9 "$ARTIFACTS/server-9.9.8.jar"; write_releases 120 9.9.9 9.9.8; push_fake "$c"
  perform_update "$c"
  wait_updater_log "$c" "Rollback finished"
  wait_version "$c" 9.9.8
  expect_glass "$c" "Update glass"

  log "Successful update (installed version on the 2nd page of the release list)"
  reset_fake; release_assets 9.9.9 "$ARTIFACTS/server-9.9.9.jar"; write_releases 120 9.9.9 9.9.8; push_fake "$c"
  perform_update "$c"
  wait_updater_log "$c" "Update to 9.9.9 finished"
  wait_version "$c" 9.9.9
  expect_glass "$c" "Update glass"
  cx "$c" "test -f /root/cocktailpi/cocktailpi.jar.previous" || fail "previous jar wasn't kept"
  reboot_container "$c"
  wait_version "$c" 9.9.9
  log "[$DEBIAN] Updates through the app: OK"
}

# --- main -----------------------------------------------------------------------------------------------------

for f in server-9.9.8.jar server-9.9.9.jar wait-for-app.tar; do
  [[ -f "$ARTIFACTS/$f" ]] || fail "$ARTIFACTS/$f is missing"
done
log "Building test image ($DEBIAN)"
docker build -q --build-arg DEBIAN="$DEBIAN" -t "$IMAGE" "$HERE" > /dev/null

for scenario in "$@"; do
  case "$scenario" in
    fresh-1) scenario_fresh 1 ;;
    fresh-2) scenario_fresh 2 ;;
    migration) scenario_migration ;;
    update) scenario_update ;;
    *) fail "unknown scenario $scenario" ;;
  esac
done
log "All scenarios passed"
