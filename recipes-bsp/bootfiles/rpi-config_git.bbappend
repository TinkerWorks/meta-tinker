# RAUC's rpi_autoboot backend boots a freshly installed slot with the tryboot
# flag. In that trial boot the firmware reads tryboot.txt, not config.txt, so
# without one the trial boot runs with no dtoverlay at all: no KMS, DSI panel,
# touch, voice HAT or disable-bt. Ship the same settings under both names.
do_deploy:append() {
    cp ${DEPLOYDIR}/${BOOTFILES_DIR_NAME}/config.txt ${DEPLOYDIR}/${BOOTFILES_DIR_NAME}/tryboot.txt
}
