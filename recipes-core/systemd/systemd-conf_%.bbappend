
do_install:append() {
    # 10s was too tight once these boards started doing media work: a 1080p
    # capture, or a full-resolution still, starves userspace for longer than
    # that on a single core and the hardware watchdog hard-resets the board.
    # 60s still catches a genuinely hung system without turning a busy one
    # into a reboot loop.
    echo "[Manager]"              >> ${D}${systemd_unitdir}/system.conf.d/watchdog.conf
    echo "RuntimeWatchdogSec=60"  >> ${D}${systemd_unitdir}/system.conf.d/watchdog.conf
    echo "RebootWatchdogSec=3min" >> ${D}${systemd_unitdir}/system.conf.d/watchdog.conf

    # /etc/hostname is a symlink into /data (per-device name, one shared image),
    # but PID1 reads /etc/hostname before any local filesystem is mounted, so it
    # is always dangling at that point and the hostname stays "localhost". It
    # used to get applied later, by accident, because NetworkManager retro-set
    # the static hostname once /data was up; with networkd alone nothing did.
    #
    # Apply it explicitly before networking. network-pre.target is the documented
    # hook for this: systemd-networkd.service is ordered After=network-pre.target,
    # and it runs with DefaultDependencies=no before basic.target, so an ordinary
    # service would be too late.
    #
    # Ordering After=data.mount pulls /data up ahead of networkd via this chain.
    # Everything is deliberately non-fatal - Wants= not Requires=, "-" prefixed
    # ExecStart - because a bad /data must never keep networkd from starting, or
    # a wall-mounted panel drops off the network with no way back in.
    install -d ${D}${systemd_system_unitdir}
    cat > ${D}${systemd_system_unitdir}/set-device-hostname.service <<'EOF'
[Unit]
Description=Apply per-device hostname from /data
DefaultDependencies=no
Wants=data.mount network-pre.target
After=data.mount
Before=network-pre.target

[Service]
Type=oneshot
RemainAfterExit=yes
ExecStart=-/bin/sh -c '[ -s /data/hostname ] && hostname "$$(cat /data/hostname)"'

[Install]
WantedBy=sysinit.target
EOF
    install -d ${D}${systemd_system_unitdir}/sysinit.target.wants
    ln -sf ../set-device-hostname.service \
        ${D}${systemd_system_unitdir}/sysinit.target.wants/set-device-hostname.service

    # SendHostname is the default, but be explicit since it is the point here.
    # UseHostname=no stops networkd taking the hostname *from* the lease, which
    # is the wrong direction and logs "Could not set hostname: Access denied".
    install -d ${D}${systemd_unitdir}/network/80-wired.network.d
    cat > ${D}${systemd_unitdir}/network/80-wired.network.d/10-hostname.conf <<'EOF'
[DHCPv4]
SendHostname=yes
UseHostname=no
EOF
}

do_install:append() {
    # /var/lib and /var/tmp are only writable once volatile-binds has mounted
    # /var/volatile and bind-mounted /var/volatile/lib over /var/lib. Those are
    # services (var-volatile-lib.service), so the units' own After=var-lib.mount
    # orders against nothing at boot. On panel-entrance (Pi 3B+) timesyncd used
    # up its five restarts in 0.6s, 0.1s before /var/lib became writable, and
    # gave up for good: no NTP, and with no RTC the clock stayed at the image
    # build date (May 2025) until someone restarted it. resolved had the same
    # race on /var/volatile/tmp and only survived by luck.
    install -d ${D}${systemd_system_unitdir}/systemd-timesyncd.service.d
    printf '[Unit]\nWants=var-volatile-lib.service\nAfter=var-volatile-lib.service\n' \
        > ${D}${systemd_system_unitdir}/systemd-timesyncd.service.d/10-var-lib.conf
    install -d ${D}${systemd_system_unitdir}/systemd-resolved.service.d
    printf '[Unit]\nRequiresMountsFor=/var/volatile\n' \
        > ${D}${systemd_system_unitdir}/systemd-resolved.service.d/10-var-volatile.conf
}

# systemd-conf sets FILES:${PN} explicitly and it does not cover system units.
FILES:${PN} += " ${systemd_system_unitdir}/set-device-hostname.service \
                 ${systemd_system_unitdir}/sysinit.target.wants/ \
                 ${systemd_system_unitdir}/systemd-timesyncd.service.d/ \
                 ${systemd_system_unitdir}/systemd-resolved.service.d/"
