SUMMARY = "RTSP server for the CSI camera"
DESCRIPTION = "Serves the Raspberry Pi CSI camera as RTSP using gst-rtsp-server \
with a shared media factory, so several clients (Home Assistant, go2rtc, a \
viewer) share one pipeline instead of contending for a single-client socket."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://camera-rtsp.c \
           file://camera-rtsp.service \
           file://90-camera-rtsp.rules"

DEPENDS = "gstreamer1.0 gstreamer1.0-plugins-base gstreamer1.0-rtsp-server"

# The plugins-good and plugins-bad meta packages rather than hand-picked
# subpackages. Picking individually looked tidy and cost 16MB less, but it also
# shipped an image whose every DESCRIBE failed with 503: gst-rtsp-server needs
# rtpbin and udpsrc/udpsink internally, neither of which appears in the pipeline
# string, so neither was obvious. The rootfs slot is 1.5G and barely a third
# used - the space is not worth the breakage.
RDEPENDS:${PN} = "libcamera-gst \
                  gstreamer1.0-plugins-base \
                  gstreamer1.0-plugins-good \
                  gstreamer1.0-plugins-bad"

inherit systemd pkgconfig

SYSTEMD_SERVICE:${PN} = "camera-rtsp.service"
SYSTEMD_AUTO_ENABLE = "enable"

S = "${WORKDIR}/sources"
UNPACKDIR = "${S}"

do_compile() {
    ${CC} ${CFLAGS} ${LDFLAGS} ${UNPACKDIR}/camera-rtsp.c -o camera-rtsp \
        $(pkg-config --cflags --libs gstreamer-1.0 gstreamer-rtsp-server-1.0)
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 camera-rtsp ${D}${bindir}/camera-rtsp
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/camera-rtsp.service \
        ${D}${systemd_system_unitdir}/camera-rtsp.service
    install -d ${D}${nonarch_base_libdir}/udev/rules.d
    install -m 0644 ${UNPACKDIR}/90-camera-rtsp.rules ${D}${nonarch_base_libdir}/udev/rules.d/
}

FILES:${PN} += "${nonarch_base_libdir}/udev/rules.d/90-camera-rtsp.rules"
