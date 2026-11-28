# A Raspberry Pi OS Lite-like system with systemd for the installer tests (see test.sh).
# Pi OS is Debian + the Raspberry Pi archive; GPIO and the display are not available.
ARG DEBIAN=trixie
FROM debian:${DEBIAN}
ARG DEBIAN

ENV DEBIAN_FRONTEND=noninteractive
# Packages that Raspberry Pi OS Lite ships with
RUN apt-get update \
    && apt-get install -y --no-install-recommends systemd systemd-sysv init-system-helpers sudo wget curl \
       ca-certificates procps python3 locales \
    && rm -rf /var/lib/apt/lists/*

# Raspberry Pi archive (raspi-config, rpi-chromium-mods, ...). Signature checks are skipped: test system only.
RUN echo "deb [trusted=yes] http://archive.raspberrypi.com/debian ${DEBIAN} main" > /etc/apt/sources.list.d/raspi.list \
    && apt-get update \
    && apt-get install -y --no-install-recommends raspi-config \
    && rm -rf /var/lib/apt/lists/*

# The installer expects the default user "pi"
RUN useradd -m -s /bin/bash pi && echo "pi ALL=(ALL) NOPASSWD:ALL" > /etc/sudoers.d/010_pi

STOPSIGNAL SIGRTMIN+3
CMD ["/sbin/init"]
