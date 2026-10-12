SUMMARY = "Bluetooth speaker mode for the sensors"
DESCRIPTION = "Phones pair with a sensor and play through its speaker: BlueALSA \
receives A2DP (SBC, AAC) and plays it on the voice HAT, bt-agent accepts the \
pairing without a PIN, and bt-pair opens a two-minute pairing window."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://bt-agent.service \
           file://bt-speaker.service \
           file://bt-speaker-setup \
           file://bt-pair \
           file://bluetooth-pairings.conf \
           file://bt-speaker-tmpfiles.conf \
           file://bt-aplay \
           file://bt-output \
           file://bt-house-stream \
           file://bluealsa-aplay-mode.conf \
           file://30-snapcast-house.conf"

S = "${WORKDIR}/sources"
UNPACKDIR = "${S}"

RDEPENDS:${PN} = "bluez5 bluez-tools bluealsa bluealsa-aplay python3-core python3-json"

inherit systemd allarch

SYSTEMD_SERVICE:${PN} = "bt-agent.service bt-speaker.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    install -d ${D}${bindir} ${D}${systemd_system_unitdir}
    install -m 0755 ${UNPACKDIR}/bt-speaker-setup ${UNPACKDIR}/bt-pair ${UNPACKDIR}/bt-aplay \
        ${UNPACKDIR}/bt-output ${UNPACKDIR}/bt-house-stream ${D}${bindir}/
    install -m 0644 ${UNPACKDIR}/bt-agent.service ${UNPACKDIR}/bt-speaker.service \
        ${D}${systemd_system_unitdir}/
    install -d ${D}${systemd_system_unitdir}/bluetooth.service.d ${D}${nonarch_libdir}/tmpfiles.d
    install -m 0644 ${UNPACKDIR}/bluetooth-pairings.conf ${D}${systemd_system_unitdir}/bluetooth.service.d/
    install -m 0644 ${UNPACKDIR}/bt-speaker-tmpfiles.conf ${D}${nonarch_libdir}/tmpfiles.d/bt-speaker.conf
    install -d ${D}${systemd_system_unitdir}/bluealsa-aplay.service.d ${D}${sysconfdir}/alsa/conf.d
    install -m 0644 ${UNPACKDIR}/bluealsa-aplay-mode.conf ${D}${systemd_system_unitdir}/bluealsa-aplay.service.d/
    install -m 0644 ${UNPACKDIR}/30-snapcast-house.conf ${D}${sysconfdir}/alsa/conf.d/
}

FILES:${PN} += "${systemd_system_unitdir}/bluetooth.service.d ${systemd_system_unitdir}/bluealsa-aplay.service.d \
                ${nonarch_libdir}/tmpfiles.d ${sysconfdir}/alsa/conf.d"
