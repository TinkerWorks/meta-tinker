require chromium-node-version.inc

# meta-chromium's chromium-gn.inc adds "--ozone-platform-hint=wayland" to
# CHROMIUM_EXTRA_ARGS whenever use-v4l2 is in PACKAGECONFIG, without regard for
# which ozone platform was actually built in. In this x11-only build chromium
# then aborts at startup:
#   FATAL:ui/ozone/platform_selection.cc] Invalid ozone platform: wayland
# An explicit --ozone-platform wins over the hint, so pin it to x11 rather than
# dropping use-v4l2 and losing hardware video decode.
CHROMIUM_EXTRA_ARGS:append = " --ozone-platform=x11"
