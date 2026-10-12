# The sensors are Bluetooth speakers (bt-speaker). Announce as a loudspeaker -
# iOS hides devices whose class says nothing - and let bt-pair's discoverable
# and pairable windows close on their own after two minutes. JustWorksRepairing
# lets a phone that forgot the speaker pair again without clearing it here.
do_install:append() {
    sed -i \
        -e 's/^#Class = .*/Class = 0x200414/' \
        -e 's/^#DiscoverableTimeout = .*/DiscoverableTimeout = 120/' \
        -e 's/^#PairableTimeout = .*/PairableTimeout = 120/' \
        -e 's/^#JustWorksRepairing = .*/JustWorksRepairing = always/' \
        ${D}${sysconfdir}/bluetooth/main.conf
    grep -q '^Class = 0x200414' ${D}${sysconfdir}/bluetooth/main.conf
}

# meta-raspberrypi adds pi-bluetooth for hciattach. The kernel's hci_uart_bcm
# drives the radio here, so its hciuart.service only fails at every boot.
RDEPENDS:${PN}:remove:rpi = "pi-bluetooth"
