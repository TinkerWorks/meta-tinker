SUMMARY = "RTSP server for the CSI camera"
DESCRIPTION = "Serves the Raspberry Pi CSI camera as RTSP using gst-rtsp-server \
with a shared media factory, so several clients (Home Assistant, go2rtc, a \
viewer) share one pipeline instead of contending for a single-client socket."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://camera-rtsp.c \
           file://camera-rtsp.service"

DEPENDS = "gstreamer1.0 gstreamer1.0-plugins-base gstreamer1.0-rtsp-server"

# Only the elements this pipeline uses. The gstreamer1.0-plugins-good and
# -bad meta packages pull in all ~167 subpackages - vulkan, decklink, DVB,
# festival - which have no business on a sensor node.
#   libcamerasrc    -> libcamera-gst
#   v4l2h264enc     -> plugins-good-video4linux2
#   rtph264pay      -> plugins-good-rtp
#   h264parse       -> plugins-bad-videoparsersbad
#   format matching -> plugins-base-videoconvertscale
RDEPENDS:${PN} = "libcamera-gst \
                  gstreamer1.0-plugins-good-video4linux2 \
                  gstreamer1.0-plugins-good-rtp \
                  gstreamer1.0-plugins-bad-videoparsersbad \
                  gstreamer1.0-plugins-base-videoconvertscale"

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
}
