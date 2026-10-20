SUMMARY = "Snapcast output to a Bluetooth speaker"
DESCRIPTION = "Plays the Snapcast stream on a paired Bluetooth speaker as its own \
player (snapclient-bt), BlueALSA as an A2DP source. bt-sink-link connects the \
speaker only while it plays, so phones can use it directly otherwise. Inert \
until /data/bt-sink.mac names the speaker."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

# Pairings persist on /data the same way bt-speaker keeps them.
FILESEXTRAPATHS:prepend := "${THISDIR}/../bt-speaker/files:"

SRC_URI = "file://bt-sink-link \
           file://bt-sink-link.service \
           file://snapclient-bt.service \
           file://bluealsa-a2dp-source.conf \
           file://bluetooth-pairings.conf \
           file://bt-speaker-tmpfiles.conf"

S = "${WORKDIR}/sources"
UNPACKDIR = "${S}"

RDEPENDS:${PN} = "bluez5 bluealsa snapclient python3-core python3-json"

inherit systemd allarch useradd

USERADD_PACKAGES = "${PN}"
USERADD_PARAM:${PN} = "--system --no-create-home --home-dir /nonexistent --shell /sbin/nologin --groups audio bt-sink"

SYSTEMD_SERVICE:${PN} = "bt-sink-link.service snapclient-bt.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    install -d ${D}${bindir} ${D}${systemd_system_unitdir}
    install -m 0755 ${UNPACKDIR}/bt-sink-link ${D}${bindir}/
    install -m 0644 ${UNPACKDIR}/bt-sink-link.service ${UNPACKDIR}/snapclient-bt.service \
        ${D}${systemd_system_unitdir}/
    install -d ${D}${systemd_system_unitdir}/bluealsa.service.d ${D}${systemd_system_unitdir}/bluetooth.service.d \
        ${D}${nonarch_libdir}/tmpfiles.d
    install -m 0644 ${UNPACKDIR}/bluealsa-a2dp-source.conf ${D}${systemd_system_unitdir}/bluealsa.service.d/
    install -m 0644 ${UNPACKDIR}/bluetooth-pairings.conf ${D}${systemd_system_unitdir}/bluetooth.service.d/
    install -m 0644 ${UNPACKDIR}/bt-speaker-tmpfiles.conf ${D}${nonarch_libdir}/tmpfiles.d/bt-sink.conf
}

FILES:${PN} += "${systemd_system_unitdir}/bluealsa.service.d ${systemd_system_unitdir}/bluetooth.service.d \
                ${nonarch_libdir}/tmpfiles.d"
