inherit core-image extrausers features_check

require name.inc

require ../common/image.inc

EXTRA_USERS_PARAMS:append = "useradd -m panel;"

# Wayland kiosk: Weston's kiosk shell runs Chromium (both pulled in by the
# panel recipe). No X server, window manager or touch calibration.
IMAGE_FEATURES:append = " hwcodecs"
REQUIRED_DISTRO_FEATURES = "wayland opengl"
SYSTEMD_DEFAULT_TARGET = "graphical.target"
# weston recommends weston-init, whose weston.service would start a second
# compositor on the panel; panel.service runs Weston itself.
BAD_RECOMMENDATIONS += "weston-init"

IMAGE_INSTALL:append = " panel "

# Snapcast to a Bluetooth speaker, inert until one is paired (see bt-sink).
# bluealsa recommends bluealsa-aplay, the phone-to-speaker player the hubs use;
# a panel only sends.
IMAGE_INSTALL:append = " bt-sink "
BAD_RECOMMENDATIONS += "bluealsa-aplay"
# bt-sink pulls in snapclient, whose own unit plays to the voice HAT. Panels
# have no HAT, but the distro-wide overlay still gives them its card, so that
# unit would run and show up as a phantom player. Leave it disabled here.
disable_hat_snapclient() {
    rm -f ${IMAGE_ROOTFS}${sysconfdir}/systemd/system/multi-user.target.wants/snapclient.service
}
ROOTFS_POSTPROCESS_COMMAND:append = " disable_hat_snapclient;"

QB_MEM = '${@bb.utils.contains("DISTRO_FEATURES", "opengl", "-m 512", "-m 256", d)}'

# NetworkManager is pulled in by common/image.inc for the sensors image, whose
# raspberrypi0-wifi devices need it for wifi. The panels are wired PoE and
# systemd-networkd already configures eth0 via 80-wired.network, so running both
# just means two managers on one link (duplicate default route, split DNS
# ownership). Drop NM here only - the sensors image keeps it.
IMAGE_INSTALL:remove = " networkmanager "
