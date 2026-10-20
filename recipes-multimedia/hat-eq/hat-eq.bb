SUMMARY = "Per-board speaker EQ for the voice HAT"
DESCRIPTION = "Defines the ALSA device hat: a passthrough to the voice HAT, \
or the calibration in /data/hat-eq.conf (LADSPA bass cut, virtual bass and \
notch from caps) when tools/audio/hat-calibrate wrote one."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://60-hat.conf"

S = "${WORKDIR}/sources"
UNPACKDIR = "${S}"

RDEPENDS:${PN} = "caps"

inherit allarch

do_install() {
    install -Dm 0644 ${UNPACKDIR}/60-hat.conf ${D}${sysconfdir}/alsa/conf.d/60-hat.conf
}

FILES:${PN} = "${sysconfdir}/alsa/conf.d"
