# VNC backend: panel-session mirrors the panel's screen to a VNC output on
# 127.0.0.1:5900, reached through ssh -L (see panel-session).
PACKAGECONFIG:append = " vnc"

# Weston's own weston-remote-access asks for the user's password, and the
# panel user has none; ours lets the local-only VNC port in (see the file).
FILESEXTRAPATHS:prepend := "${THISDIR}/files:"
SRC_URI:append = " file://weston-remote-access \
                   file://0001-backend-vnc-drive-the-existing-touchscreen.patch"
do_install:append() {
    install -m 644 ${UNPACKDIR}/weston-remote-access ${D}${sysconfdir}/pam.d/weston-remote-access
}
