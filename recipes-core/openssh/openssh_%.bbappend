FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += "file://ssh-hostkeys-on-data.conf"

do_install:append() {
    install -d ${D}${nonarch_libdir}/tmpfiles.d
    install -m 0644 ${UNPACKDIR}/ssh-hostkeys-on-data.conf \
        ${D}${nonarch_libdir}/tmpfiles.d/ssh-hostkeys-on-data.conf
}

FILES:${PN} += "${nonarch_libdir}/tmpfiles.d/ssh-hostkeys-on-data.conf"
