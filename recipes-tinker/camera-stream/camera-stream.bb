SUMMARY = "CSI camera H.264 TCP stream"
DESCRIPTION = "Streams the Raspberry Pi CSI camera as H.264 over TCP for \
consumption by Home Assistant. Uses the libcamera stack; the legacy \
bcm2835-v4l2 firmware camera path needs start_x=1, which conflicts with the \
vc4-kms-v3d overlay these devices boot with, and is deprecated upstream."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://camera-stream.service \
           file://bcm2835-unicam.conf"

RDEPENDS:${PN} = "libcamera-apps"

inherit systemd

SYSTEMD_SERVICE:${PN} = "camera-stream.service"
SYSTEMD_AUTO_ENABLE = "enable"

S = "${WORKDIR}/sources"
UNPACKDIR = "${S}"

do_install() {
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/camera-stream.service \
        ${D}${systemd_system_unitdir}/camera-stream.service
    install -d ${D}${sysconfdir}/modprobe.d
    install -m 0644 ${UNPACKDIR}/bcm2835-unicam.conf \
        ${D}${sysconfdir}/modprobe.d/bcm2835-unicam.conf
}
