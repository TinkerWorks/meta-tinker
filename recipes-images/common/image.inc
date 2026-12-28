inherit extrausers

# Root has no password and logs in with SSH keys only. The keys live in
# /home/root/.ssh on the home partition, so updates keep them. The drop-in is
# read before sshd_config, so it wins over the debug image features.
ROOTFS_POSTPROCESS_COMMAND:append = " tinker_ssh_keys_only"
tinker_ssh_keys_only () {
    mkdir -p ${IMAGE_ROOTFS}${sysconfdir}/ssh/sshd_config.d
    printf 'PasswordAuthentication no\nPermitEmptyPasswords no\nPermitRootLogin prohibit-password\nKbdInteractiveAuthentication no\n' \
        > ${IMAGE_ROOTFS}${sysconfdir}/ssh/sshd_config.d/10-keys-only.conf
}

IMAGE_INSTALL:append = " rauc "
IMAGE_INSTALL:append = " rauc-grow-data-part "

IMAGE_INSTALL:append = " networkmanager "

# second network path; inert until /data/standby-wifi/psk exists
IMAGE_INSTALL:append = " standby-wifi "

IMAGE_INSTALL:append = " python3 "

IMAGE_INSTALL:append = " memtester "

IMAGE_INSTALL:append = " rsync "
IMAGE_INSTALL:append = " htop atop vnstat "
IMAGE_INSTALL:append = " iperf3 "
IMAGE_INSTALL:append = " util-linux util-linux-lsblk "
IMAGE_INSTALL:append = " i2c-tools "

IMAGE_FEATURES:append = " ssh-server-openssh "

IMAGE_FEATURES:remove = " splash "
IMAGE_FEATURES:remove = " psplash "

IMAGE_FEATURES:append = "read-only-rootfs"

RPI_EXTRA_CONFIG = ' \n \
    # Raspberry Pi Watchdog \n \
    dtparam=watchdog=on \n \
    '

WKS_FILE = "sdimage-dual-homesensorhub.wks.in"

IMAGE_FSTYPES:append = " boot root "

rauc_fix_system_conf() {
    cat ${IMAGE_ROOTFS}${nonarch_libdir}/rauc/system.conf
    sed -i -e 's/compatible=.*/compatible=${RAUC_BUNDLE_COMPATIBLE}/' ${IMAGE_ROOTFS}${nonarch_libdir}/rauc/system.conf
    cat ${IMAGE_ROOTFS}${nonarch_libdir}/rauc/system.conf
}
IMAGE_PREPROCESS_COMMAND:append = " rauc_fix_system_conf "

IMAGE_INSTALL:append = "${@ 'rpi-eeprom' if 'raspberrypi4' in d.getVar('MACHINE') else ''}"
