SUMMARY = "Query the VideoCore firmware for voltage, clocks and throttle state"
DESCRIPTION = "\
The obvious way to read core voltage on a Pi is vcgencmd, but that only ships \
in the userland recipe - the whole legacy Broadcom GL stack, which installs its \
own libEGL/libGLESv2 that collide with Mesa. Both TinkerDistro machines run \
vc4-kms-v3d, so pulling userland in to gain one diagnostic binary risks the \
kiosk image's graphics. \
\
The firmware's mailbox property interface is a couple of ioctls on /dev/vcio, \
so this asks it directly and reports the subset that matters when a board is \
resetting under load: core and SDRAM voltage, ARM and core clock, and the \
throttled word. It exists because sensors-hallway resets silently under camera \
load and every in-kernel indicator - the rpi_volt hwmon alarm included - stayed \
clear, so the firmware's own view was the only one left to check. It is also \
how over_voltage was verified as actually applied: 1.35V stock against 1.45V \
with over_voltage=4."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://rpi-vcio.c"

S = "${WORKDIR}/sources"
UNPACKDIR = "${S}"

COMPATIBLE_MACHINE = "^rpi$"

do_compile() {
    ${CC} ${CFLAGS} ${LDFLAGS} ${UNPACKDIR}/rpi-vcio.c -o rpi-vcio
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 rpi-vcio ${D}${bindir}/rpi-vcio
}
