# Copyright (C) 2023 Alexandru-Sever Horin <alex.sever.h@tinker.works>
# Released under the MIT License (see COPYING.MIT for the terms)
SUMMARY = "Wall panel kiosk: Chromium in Weston's kiosk shell, plus the Home Assistant agent"

LICENSE = "CLOSED"

RDEPENDS:${PN} = " weston chromium-ozone-wayland dbus mosquitto-clients "

inherit systemd

SRC_URI:append = " file://panel.service file://panel-session file://panel-browser file://weston.ini \
                   file://panel-agent file://panel-agent.service"

SYSTEMD_SERVICE:${PN} = "panel.service panel-agent.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    install -d ${D}${bindir} ${D}${systemd_system_unitdir} ${D}${sysconfdir}/panel
    install -m 755 ${WORKDIR}/sources-unpack/panel-session ${D}${bindir}/panel-session
    install -m 755 ${WORKDIR}/sources-unpack/panel-browser ${D}${bindir}/panel-browser
    install -m 755 ${WORKDIR}/sources-unpack/panel-agent ${D}${bindir}/panel-agent
    install -m 644 ${WORKDIR}/sources-unpack/weston.ini ${D}${sysconfdir}/panel/weston.ini
    install -m 644 ${WORKDIR}/sources-unpack/panel.service ${D}${systemd_system_unitdir}/panel.service
    install -m 644 ${WORKDIR}/sources-unpack/panel-agent.service ${D}${systemd_system_unitdir}/panel-agent.service
}
