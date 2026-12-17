SUMMARY = "tinkersensors: the hub's ESPHome program (radar, climate, HAT button and LED)"
DESCRIPTION = "Compiles the C++ that ESPHome generates for the hub config \
(tinkersensors/build, export-src.sh) with the image's toolchain."
HOMEPAGE = "https://esphome.io"
# ESPHome's C++ runtime is GPL-3.0; noise-c is MIT
LICENSE = "GPL-3.0-only & MIT"
LIC_FILES_CHKSUM = "file://noise-c/LICENSE;md5=${NOISE_C_LICENSE_MD5}"

# generated/ of tinkersensors/build: bump SRCREV_build after export-src.sh there
SRC_URI = "git://shallowthought.tinker.haus/git/tinkersensors/build;protocol=ssh;user=ash;branch=main;subpath=generated;destsuffix=generated;name=build \
           git://github.com/esphome/noise-c.git;protocol=https;nobranch=1;destsuffix=generated/noise-c;name=noise \
           file://Makefile \
           file://tinkersensors.service"
SRCREV_build = "be8fba748ec592d2d409772af62d88e8f3458ce5"
SRCREV_FORMAT = "build_noise"
SRCREV_noise = "62c2fdca7a874ea898761147bb062ca1cde9f36d"
NOISE_C_LICENSE_MD5 = "36eed19d96bc4c24256ca884a8af5ad9"

S = "${UNPACKDIR}/generated"

DEPENDS = "libsodium libgpiod"

# The API encryption key (base64, as in secrets.yaml) comes from local.conf,
# never from git: TINKERSENSORS_API_KEY = "..."
TINKERSENSORS_API_KEY ??= ""
def tinkersensors_psk(d):
    import base64
    key = d.getVar('TINKERSENSORS_API_KEY')
    return ','.join(str(b) for b in base64.b64decode(key)) if key else ''

do_compile() {
    psk="${@tinkersensors_psk(d)}"
    [ -n "$psk" ] || bbfatal "Set TINKERSENSORS_API_KEY in local.conf (the api_encryption_key from secrets.yaml)"
    oe_runmake -f ${UNPACKDIR}/Makefile NOISE_PSK="$psk"
}

inherit systemd

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${S}/tinkersensors ${D}${bindir}

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/tinkersensors.service ${D}${systemd_system_unitdir}/
}

SYSTEMD_AUTO_ENABLE = "enable"
SYSTEMD_SERVICE:${PN} = "tinkersensors.service"
