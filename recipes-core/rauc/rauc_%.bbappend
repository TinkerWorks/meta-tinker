# meta-rauc-raspberrypi's rauc_%.bbappend is what installs
# rauc-grow-data-partition.service, so the override has to live on *this*
# recipe. Putting it on rauc-conf (as it was) fetched the file and never
# installed it, and upstream's version - which resizes partition 6, our
# rootfs.1 slot - shipped instead.
FILESEXTRAPATHS:prepend := "${THISDIR}/files:"
