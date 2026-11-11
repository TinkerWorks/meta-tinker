SUMMARY = "Audio HAT detection and per-board speaker EQ"
DESCRIPTION = "hat-detect loads the overlay for the fitted board (Google voice \
HAT / RaspiAudio MIC+, or RaspiAudio ULTRA). Defines the ALSA device hat: a \
passthrough to that card, or the calibration in /data/hat-eq.conf (LADSPA bass \
cut, virtual bass and notch from caps) once hat-calibrate measured the speakers \
with a sweep through the HAT's own mics (run on demand: tools/audio/hat-calibrate)."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://60-hat.conf \
           file://hat-detect \
           file://hat-detect.service \
           file://wm8960.state \
           file://91-hat-wm8960.rules \
           file://hat-calibrate"

S = "${WORKDIR}/sources"
UNPACKDIR = "${S}"

RDEPENDS:${PN} = "caps i2c-tools alsa-utils-alsactl alsa-utils-aplay python3-core python3-numpy python3-audio python3-json"

inherit allarch systemd

SYSTEMD_SERVICE:${PN} = "hat-detect.service"

do_install() {
    install -Dm 0644 ${UNPACKDIR}/60-hat.conf ${D}${sysconfdir}/alsa/conf.d/60-hat.conf
    install -Dm 0755 ${UNPACKDIR}/hat-detect ${D}${sbindir}/hat-detect
    install -Dm 0644 ${UNPACKDIR}/hat-detect.service ${D}${systemd_system_unitdir}/hat-detect.service
    install -Dm 0644 ${UNPACKDIR}/wm8960.state ${D}${datadir}/hat-eq/wm8960.state
    install -Dm 0644 ${UNPACKDIR}/91-hat-wm8960.rules ${D}${nonarch_base_libdir}/udev/rules.d/91-hat-wm8960.rules
    install -Dm 0755 ${UNPACKDIR}/hat-calibrate ${D}${sbindir}/hat-calibrate
}

FILES:${PN} = "${sysconfdir}/alsa/conf.d ${sbindir} ${datadir}/hat-eq ${nonarch_base_libdir}/udev/rules.d"
