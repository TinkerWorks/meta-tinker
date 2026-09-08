inherit core-image extrausers features_check

require name.inc

require ../common/image.inc

EXTRA_USERS_PARAMS:append = "useradd -m panel;"

IMAGE_INSTALL:append = " chromium-x11 "

IMAGE_FEATURES:append = " x11-base hwcodecs"
REQUIRED_DISTRO_FEATURES = "x11"

IMAGE_INSTALL:append = " panel "

QB_MEM = '${@bb.utils.contains("DISTRO_FEATURES", "opengl", "-m 512", "-m 256", d)}'

# NetworkManager is pulled in by common/image.inc for the sensors image, whose
# raspberrypi0-wifi devices need it for wifi. The panels are wired PoE and
# systemd-networkd already configures eth0 via 80-wired.network, so running both
# just means two managers on one link (duplicate default route, split DNS
# ownership). Drop NM here only - the sensors image keeps it.
IMAGE_INSTALL:remove = " networkmanager "
