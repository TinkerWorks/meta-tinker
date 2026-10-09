SUMMARY = "Snapcast client: synchronous multiroom audio player"
DESCRIPTION = "Plays a Snapcast server's stream on the local sound card, in sync \
with every other client. Client only: the server runs elsewhere."
HOMEPAGE = "https://github.com/badaix/snapcast"
LICENSE = "GPL-3.0-only"
LIC_FILES_CHKSUM = "file://LICENSE;md5=7702f203b58979ebbc31bfaeb44f219c"

SRC_URI = "git://github.com/badaix/snapcast.git;protocol=https;nobranch=1;tag=v${PV}"
SRCREV = "f12373479243e93a97237592d6a3703539ec41d5"

S = "${WORKDIR}/git"

DEPENDS = "boost alsa-lib flac libvorbis libogg libopus expat"

inherit cmake pkgconfig

# No server, no mDNS discovery (the server address is given explicitly), no
# TLS, and plain ALSA output.
EXTRA_OECMAKE = " \
    -DBUILD_SERVER=OFF \
    -DBUILD_CLIENT=ON \
    -DBUILD_TESTS=OFF \
    -DBUILD_WITH_AVAHI=OFF \
    -DBUILD_WITH_SSL=OFF \
    -DBUILD_WITH_PULSE=OFF \
    -DBUILD_SHARED_LIBS=OFF \
"

SRC_URI += "file://snapclient.service"

inherit systemd
SYSTEMD_SERVICE:${PN} = "snapclient.service"

do_install:append() {
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/snapclient.service ${D}${systemd_system_unitdir}/
}
