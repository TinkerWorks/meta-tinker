SUMMARY = "Full-resolution JPEG snapshots over HTTP"
DESCRIPTION = "\
The RTSP stream cannot carry a 5MP still: RTP/JPEG (RFC 2435) tops out at \
2040x2040 and the ov5647's full resolution is 2592x1944. Nor can a still share \
the camera with the stream - libcamerasrc configures the sensor at one \
resolution and holds it exclusively - so this stops camera-rtsp for the \
duration of a capture and restarts it after. \
\
That makes it an on-demand endpoint rather than something to poll, and it is \
slow: GStreamer exposes no element for the hardware JPEG encoder on \
/dev/video31, so 5MP is encoded by software jpegenc on an armv6."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://camera-still.py \
           file://camera-still.service \
           file://90-camera-still.rules"

S = "${WORKDIR}/sources"
UNPACKDIR = "${S}"

RDEPENDS:${PN} = "python3-core \
                  libcamera-gst \
                  gstreamer1.0-plugins-good \
                  systemd"

inherit systemd

SYSTEMD_SERVICE:${PN} = "camera-still.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${UNPACKDIR}/camera-still.py ${D}${bindir}/camera-still
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/camera-still.service ${D}${systemd_system_unitdir}/
    install -d ${D}${nonarch_base_libdir}/udev/rules.d
    install -m 0644 ${UNPACKDIR}/90-camera-still.rules ${D}${nonarch_base_libdir}/udev/rules.d/
}

FILES:${PN} += "${nonarch_base_libdir}/udev/rules.d/90-camera-still.rules"
