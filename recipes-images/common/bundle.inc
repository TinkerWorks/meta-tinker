
RAUC_BUNDLE_SLOTS = "bootfs rootfs "

RAUC_SLOT_rootfs[type] ?= "image"
RAUC_SLOT_rootfs[fstype] ?= "root.ext4"
RAUC_SLOT_rootfs[file] ?= "${RAUC_SLOT_rootfs}-${MACHINE}.root.ext4"
RAUC_SLOT_rootfs[hooks] = "post-install"
RAUC_SLOT_rootfs[adaptive] = "block-hash-index"

RAUC_SLOT_bootfs[type] ?= "image"
RAUC_SLOT_bootfs[fstype] ?= "boot.vfat"
RAUC_SLOT_bootfs[file] ?= "${RAUC_SLOT_rootfs}-${MACHINE}.boot.vfat"
RAUC_SLOT_bootfs[hooks] = "post-install"
RAUC_SLOT_bootfs[adaptive] = "block-hash-index"

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"
FILESEXTRAPATHS:prepend := "${THISDIR}/../common/:"
SRC_URI += " file://hook.sh"
RAUC_BUNDLE_HOOKS[file] = "hook.sh"

RAUC_BUNDLE_FORMAT = 'verity'

# `rauc status` prints each slot's bundle version, so make it the meta-tinker
# commit rather than the recipe's static "1.0" - that is the question a board
# has to answer after an OTA. A tree with uncommitted changes is marked dirty.
RAUC_BUNDLE_VERSION = "${@oe.buildcfg.get_metadata_git_revision(d.getVar('THISDIR'))[:12]}${@'-dirty' if oe.buildcfg.is_layer_modified(d.getVar('THISDIR')) else ''}"
