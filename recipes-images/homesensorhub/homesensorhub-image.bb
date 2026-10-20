inherit core-image

require name.inc

require ../common/image.inc

IMAGE_INSTALL:append = " tinkersensors "

# Multiroom audio from the snapserver on shallowthought.
IMAGE_INSTALL:append = " snapclient "
# The ALSA device "hat" snapclient and bt-aplay play to (see hat-eq.bb).
IMAGE_INSTALL:append = " hat-eq "

IMAGE_INSTALL:append = " alsa-utils "
IMAGE_INSTALL:append = " git "
IMAGE_INSTALL:append = " gdb "
IMAGE_INSTALL:append = " alsa-utils "
IMAGE_INSTALL:append = " python3-pip "
IMAGE_INSTALL:append = " ffmpeg "

IMAGE_INSTALL:append = " screen "
IMAGE_INSTALL:append = " tmux "

# Camera streaming. camera-stream.service is conditioned on /dev/video0, so on
# the sensors without a camera fitted this is installed but never runs.
# camera-rtsp replaces camera-stream: gst-rtsp-server shares one pipeline
# across clients, where rpicam-vid --listen serves one and stalls the next.
# Both are conditioned on /dev/video0, so they are inert without a camera.
IMAGE_INSTALL:append = " camera-rtsp "

# Reads core voltage, clocks and the throttle word straight from the VideoCore
# firmware. Needed because sensors-hallway resets silently under camera load
# while every in-kernel indicator stays clear, so the firmware's own view is the
# only one left. vcgencmd would do the same job but only comes with the whole
# userland GL stack, which collides with Mesa under vc4-kms-v3d.
IMAGE_INSTALL:append = " rpi-vcio "

# Full-resolution stills, which the RTSP stream cannot carry: RTP/JPEG caps at
# 2040x2040 and the sensor is larger, and libcamerasrc holds the camera at one
# resolution anyway. Serves 2560x1920 over HTTP on :8080, stopping camera-rtsp
# for the few seconds a capture takes.
IMAGE_INSTALL:append = " camera-still "

# Phones pair with the sensor and play through its speaker; bt-pair opens the
# pairing window. See bt-speaker.bb.
IMAGE_INSTALL:append = " bt-speaker "

# Kernel log over UDP to shallowthought, a 30s vitals heartbeat riding it, and
# a persistent journal on /home. The sensors reset and used to leave nothing
# behind; this is what turns the next reset into evidence.
IMAGE_INSTALL:append = " sensor-telemetry "
