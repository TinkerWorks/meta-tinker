# chromium pins an exact NodeJS version and asserts on it at build time, but
# walnascar's nodejs-native is 22.14.0 while chromium 136 pins v22.15.0. The
# check is equality, not a minimum, and a node patch release does not change the
# JS build scripts chromium runs, so align the expectation with the node OE
# actually provides rather than carrying a second nodejs recipe.
# meta-chromium symlinks OE's node into place in do_add_nodejs_symlink, so this
# has to run after that and before the check in do_compile.
do_align_node_version() {
    nv=$(${STAGING_BINDIR_NATIVE}/node --version)
    sed -i "s/^NODE_VERSION=\".*\"/NODE_VERSION=\"$nv\"/" \
        ${S}/third_party/node/update_node_binaries
    echo "chromium node version expectation set to $nv"
}
addtask align_node_version after do_add_nodejs_symlink before do_compile

# meta-chromium's chromium-gn.inc adds "--ozone-platform-hint=wayland" to
# CHROMIUM_EXTRA_ARGS whenever use-v4l2 is in PACKAGECONFIG, without regard for
# which ozone platform was actually built in. In this x11-only build chromium
# then aborts at startup:
#   FATAL:ui/ozone/platform_selection.cc] Invalid ozone platform: wayland
# An explicit --ozone-platform wins over the hint, so pin it to x11 rather than
# dropping use-v4l2 and losing hardware video decode.
CHROMIUM_EXTRA_ARGS:append = " --ozone-platform=x11"
