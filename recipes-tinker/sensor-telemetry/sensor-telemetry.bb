SUMMARY = "Kernel log over the network, a vitals heartbeat, and a persistent journal"
DESCRIPTION = "\
The sensors reset and leave nothing behind: the journal is volatile and a \
hard reset never reaches the SD card. This ships three things so the next \
reset is evidence rather than a mystery. netconsole streams every printk over \
UDP to shallowthought the instant it is emitted. A timer writes a vitals line \
(uptime, temperature, load, core voltage, throttle word, hostname) into the \
kernel log every 30s, which rides that stream and becomes the liveness signal \
and the metrics on the receiving end. And the journal is made persistent on \
/home, where /var/log is tmpfs."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://netconsole-up \
           file://netconsole.service \
           file://kmsg-heartbeat \
           file://kmsg-heartbeat.service \
           file://kmsg-heartbeat.timer \
           file://net-watchdog \
           file://net-watchdog.service \
           file://net-watchdog.timer \
           file://machine-id-persist \
           file://machine-id-persist.service \
           file://journald-persistent.conf \
           file://journal-on-home.conf \
           file://journal-on-home.service \
           file://rtl8151-modeswitch.conf \
           file://41-rtl8151-modeswitch.rules"

S = "${WORKDIR}/sources"
UNPACKDIR = "${S}"

# usb-modeswitch(-data) brings an RTL8152 that
# re-enumerates as its 0bda:8151 "driver CD" back to network mode.
RDEPENDS:${PN} = "rpi-vcio kmod usb-modeswitch usb-modeswitch-data"

inherit systemd

SYSTEMD_SERVICE:${PN} = "netconsole.service kmsg-heartbeat.timer net-watchdog.timer machine-id-persist.service journal-on-home.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    install -d ${D}${sbindir}
    install -m 0755 ${UNPACKDIR}/netconsole-up ${D}${sbindir}/
    install -m 0755 ${UNPACKDIR}/kmsg-heartbeat ${D}${sbindir}/
    install -m 0755 ${UNPACKDIR}/net-watchdog ${D}${sbindir}/
    install -m 0755 ${UNPACKDIR}/machine-id-persist ${D}${sbindir}/
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/netconsole.service ${D}${systemd_system_unitdir}/
    install -m 0644 ${UNPACKDIR}/kmsg-heartbeat.service ${D}${systemd_system_unitdir}/
    install -m 0644 ${UNPACKDIR}/kmsg-heartbeat.timer ${D}${systemd_system_unitdir}/
    install -m 0644 ${UNPACKDIR}/net-watchdog.service ${D}${systemd_system_unitdir}/
    install -m 0644 ${UNPACKDIR}/net-watchdog.timer ${D}${systemd_system_unitdir}/
    install -m 0644 ${UNPACKDIR}/machine-id-persist.service ${D}${systemd_system_unitdir}/
    install -m 0644 ${UNPACKDIR}/journal-on-home.service ${D}${systemd_system_unitdir}/
    install -d ${D}${systemd_unitdir}/journald.conf.d
    install -m 0644 ${UNPACKDIR}/journald-persistent.conf ${D}${systemd_unitdir}/journald.conf.d/
    install -d ${D}${nonarch_libdir}/tmpfiles.d
    install -m 0644 ${UNPACKDIR}/journal-on-home.conf ${D}${nonarch_libdir}/tmpfiles.d/
    install -d ${D}${datadir}/usb_modeswitch ${D}${nonarch_base_libdir}/udev/rules.d
    install -m 0644 ${UNPACKDIR}/rtl8151-modeswitch.conf ${D}${datadir}/usb_modeswitch/0bda:8151
    install -m 0644 ${UNPACKDIR}/41-rtl8151-modeswitch.rules ${D}${nonarch_base_libdir}/udev/rules.d/
}

# The timer-fired services have no [Install] section, so they are packaged here
# rather than listed in SYSTEMD_SERVICE, which would try to enable them.
FILES:${PN} += "${systemd_system_unitdir}/kmsg-heartbeat.service \
                ${systemd_system_unitdir}/net-watchdog.service \
                ${systemd_unitdir}/journald.conf.d/journald-persistent.conf \
                ${nonarch_libdir}/tmpfiles.d/journal-on-home.conf \
                ${datadir}/usb_modeswitch/0bda:8151 \
                ${nonarch_base_libdir}/udev/rules.d/41-rtl8151-modeswitch.rules"
