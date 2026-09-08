# Copyright (C) 2023 Alexandru-Sever Horin <alex.sever.h@tinker.works>
# Released under the MIT License (see COPYING.MIT for the terms)
SUMMARY = "Kiosk"

LICENSE = "CLOSED"

RDEPENDS:${PN} = " mini-x-session matchbox-keyboard xhost dbus "

inherit systemd

SRC_URI:append = " file://session file://panel.service"

FILES:${PN} += " ${sysconfdir}/mini_x/session"

SYSTEMD_SERVICE:${PN} = "panel.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    install -d ${D}${sysconfdir}/mini_x
    install -m 755 ${WORKDIR}/sources-unpack/session ${D}${sysconfdir}/mini_x/session
    install -d ${D}${systemd_system_unitdir}
    install -m 644 ${WORKDIR}/sources-unpack/panel.service ${D}${systemd_system_unitdir}/panel.service
}
