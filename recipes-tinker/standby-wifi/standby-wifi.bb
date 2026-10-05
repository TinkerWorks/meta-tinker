SUMMARY = "Standby Wi-Fi next to the wired link, password kept on /data"
DESCRIPTION = "\
Generates a Wi-Fi profile at boot from /data/standby-wifi/psk (and optional \
/data/standby-wifi/ssid, default tinker.NeT) into /run, for NetworkManager or \
systemd-networkd + wpa_supplicant, whichever the image runs. Wired stays the \
default route (Wi-Fi metric 600) and the lease registers as <hostname>-wifi. \
Nothing happens on a device without the psk file."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://standby-wifi-setup \
           file://standby-wifi.service \
           file://standby-wifi-supplicant.service \
           file://brcmfmac.conf"

S = "${WORKDIR}/sources"
UNPACKDIR = "${S}"

inherit systemd

SYSTEMD_SERVICE:${PN} = "standby-wifi.service standby-wifi-supplicant.service"
SYSTEMD_AUTO_ENABLE = "enable"

RDEPENDS:${PN} = "wpa-supplicant"

do_install() {
    install -d ${D}${sbindir}
    install -m 0755 ${UNPACKDIR}/standby-wifi-setup ${D}${sbindir}/
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/standby-wifi.service ${D}${systemd_system_unitdir}/
    install -m 0644 ${UNPACKDIR}/standby-wifi-supplicant.service ${D}${systemd_system_unitdir}/
    install -d ${D}${sysconfdir}/modprobe.d
    install -m 0644 ${UNPACKDIR}/brcmfmac.conf ${D}${sysconfdir}/modprobe.d/
}
