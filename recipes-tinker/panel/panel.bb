# Copyright (C) 2023 Alexandru-Sever Horin <alex.sever.h@tinker.works>
# Released under the MIT License (see COPYING.MIT for the terms)
SUMMARY = "Kiosk"

LICENSE = "CLOSED"

RDEPENDS:${PN} = " mini-x-session matchbox-keyboard xhost dbus mosquitto-clients xset "

inherit systemd

SRC_URI:append = " file://session file://panel.service file://panel-agent file://panel-agent.service"

FILES:${PN} += " ${sysconfdir}/mini_x/session"

SYSTEMD_SERVICE:${PN} = "panel.service panel-agent.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    install -d ${D}${sysconfdir}/mini_x
    install -m 755 ${WORKDIR}/sources-unpack/session ${D}${sysconfdir}/mini_x/session
    install -d ${D}${systemd_system_unitdir}
    install -m 644 ${WORKDIR}/sources-unpack/panel.service ${D}${systemd_system_unitdir}/panel.service
    install -m 644 ${WORKDIR}/sources-unpack/panel-agent.service ${D}${systemd_system_unitdir}/panel-agent.service
    install -d ${D}${bindir}
    install -m 755 ${WORKDIR}/sources-unpack/panel-agent ${D}${bindir}/panel-agent
}
