"""CocktailPi in-app updater.

Started by the running CocktailPi (as a child process, as root, in the directory of the jar):
    python3 updater.py -c <installed version> -f <jar file name> [--port <http port>]

Flow:
 1. Read all releases (GitHub API, all pages) and find the update path from the installed version.
 2. Download the new server.jar and the update_linux_delta.sh scripts of all releases on the way and verify them
    against the SHA256SUMS of their release - while CocktailPi keeps running. Any error here changes nothing.
 3. Stop CocktailPi, back up the database and the current jar.
 4. Run the delta scripts (in release order), replace the jar, start CocktailPi.
 5. Wait until the new version answers. Otherwise roll back jar and database and start the old version again.
 6. Reboot only if the touchscreen kiosk is installed (to reload the UI), otherwise a service restart is enough.

Options --releases-url and --health-timeout are passed by CocktailPi (configurable there, used by the installer tests).
"""
import argparse
import hashlib
import json
import os
import shutil
import stat
import subprocess
import sys
import time
import urllib.request
import zipfile
from datetime import datetime

RELEASES_URL = "https://api.github.com/repos/alex9849/CocktailPi/releases"
HEALTH_TIMEOUT_SECONDS = 300
SERVICE = "cocktailpi"
KIOSK_CONFIG = "/home/pi/.config/wayfire.ini"

STAGING_DIR = "update-staging"
DATABASE_FILE_NAME = "cocktailpi-data.db"
DELTA_SCRIPT_NAME = "update_linux_delta.sh"
CHECKSUMS_NAME = "SHA256SUMS"


class UpdateError(Exception):
    pass


def log(message):
    print(f"{datetime.now().isoformat(timespec='seconds')} {message}", flush=True)


def http_get(url, timeout=60):
    request = urllib.request.Request(url, headers={"User-Agent": "CocktailPi-Updater"})
    return urllib.request.urlopen(request, timeout=timeout)


def download_file(url, filename):
    with http_get(url, timeout=120) as response, open(filename, "wb") as out_file:
        shutil.copyfileobj(response, out_file)


def sha256(filename):
    digest = hashlib.sha256()
    with open(filename, "rb") as f:
        for block in iter(lambda: f.read(1024 * 1024), b""):
            digest.update(block)
    return digest.hexdigest()


def fetch_releases():
    """All releases, newest first. The API pages its results, so all pages are read."""
    releases = []
    for page in range(1, 101):
        with http_get(f"{RELEASES_URL}?per_page=100&page={page}") as response:
            content = json.loads(response.read().decode())
        if not content:
            break
        releases.extend(content)
        if len(content) < 100:
            break
    return releases


def asset_url(release, name):
    for asset in release.get("assets", []):
        if asset["name"] == name:
            return asset["browser_download_url"]
    return None


def find_update_path(releases, current_version):
    """Returns (target release, releases from the installed version (exclusive) up to the target (inclusive))."""
    relevant = []
    current_found = False
    for release in reversed(releases):  # oldest first
        if not current_found:
            current_found = release["tag_name"] == current_version
            continue
        if release.get("prerelease") or release.get("draft"):
            continue
        relevant.append(release)
    if not current_found:
        raise UpdateError(f"Current version {current_version} not found in the releases!")
    targets = [r for r in relevant if asset_url(r, "server.jar")]
    if not targets:
        raise UpdateError("No update available!")
    target = targets[-1]
    return target, relevant[:relevant.index(target) + 1]


def download_verified(release, asset_name, filename):
    """Downloads a release asset and verifies it against the release's SHA256SUMS (if the release has one)."""
    download_file(asset_url(release, asset_name), filename)
    checksums_url = asset_url(release, CHECKSUMS_NAME)
    if checksums_url is None:
        log(f"WARNING: release {release['tag_name']} has no {CHECKSUMS_NAME}, {asset_name} can't be verified")
        return
    with http_get(checksums_url) as response:
        checksums = {}
        for line in response.read().decode().splitlines():
            parts = line.split()
            if len(parts) == 2:
                checksums[parts[1].lstrip("*")] = parts[0].lower()
    expected = checksums.get(asset_name)
    if expected is None:
        raise UpdateError(f"{asset_name} of release {release['tag_name']} is missing in {CHECKSUMS_NAME}")
    actual = sha256(filename)
    if actual != expected:
        raise UpdateError(f"Checksum mismatch for {asset_name} of release {release['tag_name']}")
    log(f"Verified {asset_name} of release {release['tag_name']}")


def systemctl(*args):
    result = subprocess.run(["systemctl", *args])
    if result.returncode != 0:
        log(f"WARNING: systemctl {' '.join(args)} returned {result.returncode}")
    return result.returncode == 0


def wait_for_version(port, expected_version):
    deadline = time.time() + HEALTH_TIMEOUT_SECONDS
    url = f"http://127.0.0.1:{port}/api/system/version"
    while time.time() < deadline:
        try:
            with http_get(url, timeout=5) as response:
                version = json.loads(response.read().decode()).get("version")
                if version == expected_version:
                    return True
        except Exception:
            pass
        time.sleep(3)
    return False


def database_files():
    return [x for x in os.listdir() if x.startswith(DATABASE_FILE_NAME)]


def backup_database(backup_dir):
    if os.path.exists(backup_dir):
        shutil.rmtree(backup_dir)
    os.makedirs(backup_dir)
    for file in database_files():
        shutil.copy2(file, backup_dir)


def restore_database(backup_dir):
    for file in database_files():
        os.remove(file)
    for file in os.listdir(backup_dir):
        shutil.copy2(os.path.join(backup_dir, file), file)


def make_executable(filename):
    os.chmod(filename, os.stat(filename).st_mode | stat.S_IXUSR | stat.S_IXGRP | stat.S_IXOTH)


def main():
    global RELEASES_URL, HEALTH_TIMEOUT_SECONDS
    parser = argparse.ArgumentParser(description="CocktailPi updater")
    parser.add_argument("-c", "--current_version", required=True, help="The installed version to update from.")
    parser.add_argument("-f", "--file_name", required=True, help="The file name of the installed jar.")
    parser.add_argument("-p", "--port", type=int, default=80, help="HTTP port of CocktailPi (health check).")
    parser.add_argument("--releases-url", default=RELEASES_URL, help="GitHub API URL of the releases.")
    parser.add_argument("--health-timeout", type=int, default=HEALTH_TIMEOUT_SECONDS,
                        help="Seconds to wait for the new version to answer before rolling back.")
    args = parser.parse_args()
    RELEASES_URL = args.releases_url.rstrip("/")
    HEALTH_TIMEOUT_SECONDS = args.health_timeout
    jar = args.file_name
    if not os.path.exists(jar):
        log(f"{jar} doesn't exist!")
        return 1

    # 1 + 2: find and download the update while CocktailPi keeps running
    try:
        target, path = find_update_path(fetch_releases(), args.current_version)
        log(f"Updating from {args.current_version} to {target['tag_name']}")
        if os.path.exists(STAGING_DIR):
            shutil.rmtree(STAGING_DIR)
        os.makedirs(STAGING_DIR)
        new_jar = os.path.join(STAGING_DIR, "server.jar")
        download_verified(target, "server.jar", new_jar)
        if not zipfile.is_zipfile(new_jar):
            raise UpdateError("Downloaded server.jar is no valid jar")
        delta_scripts = []
        for i, release in enumerate(path):
            if asset_url(release, DELTA_SCRIPT_NAME):
                script = os.path.join(STAGING_DIR, f"{i:03d}-{release['tag_name']}-{DELTA_SCRIPT_NAME}")
                download_verified(release, DELTA_SCRIPT_NAME, script)
                make_executable(script)
                delta_scripts.append(script)
    except Exception as e:
        log(f"Update aborted, nothing has been changed: {e}")
        return 1

    # 3 + 4: install
    backup_dir = os.path.join("db-backup", args.current_version)
    previous_jar = jar + ".previous"
    service_stopped = False
    try:
        log("Stopping CocktailPi")
        systemctl("stop", SERVICE)
        service_stopped = True
        backup_database(backup_dir)
        shutil.copy2(jar, previous_jar)

        for script in delta_scripts:
            log(f"Running {script}")
            result = subprocess.run([os.path.abspath(script)])
            if result.returncode != 0:
                raise UpdateError(f"{script} failed with exit code {result.returncode}")

        os.replace(new_jar, jar)
        make_executable(jar)
        systemctl("daemon-reload")
        log("Starting the new version")
        systemctl("start", SERVICE)
        service_stopped = False

        # 5: health check, rollback on failure
        if not wait_for_version(args.port, target["tag_name"]):
            raise UpdateError(f"{target['tag_name']} didn't start within {HEALTH_TIMEOUT_SECONDS} seconds")
    except Exception as e:
        log(f"Update failed: {e} - rolling back to {args.current_version}")
        systemctl("stop", SERVICE)
        if os.path.exists(previous_jar):
            shutil.copy2(previous_jar, jar)
            make_executable(jar)
        if os.path.exists(backup_dir):
            restore_database(backup_dir)
        systemctl("daemon-reload")
        systemctl("start", SERVICE)
        if wait_for_version(args.port, args.current_version):
            log(f"Rollback finished, {args.current_version} is running again")
        else:
            log("Rollback finished, but CocktailPi didn't answer yet")
        return 1
    finally:
        if service_stopped:
            systemctl("start", SERVICE)
        shutil.rmtree(STAGING_DIR, ignore_errors=True)

    log(f"Update to {target['tag_name']} finished")
    # 6: the touchscreen kiosk shows the old UI until it is restarted
    if os.path.exists(KIOSK_CONFIG):
        log("Rebooting to restart the touchscreen UI")
        subprocess.run(["reboot"])
    return 0


if __name__ == "__main__":
    sys.exit(main())
