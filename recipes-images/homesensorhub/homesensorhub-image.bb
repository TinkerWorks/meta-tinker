inherit core-image

require name.inc

require ../common/image.inc

IMAGE_INSTALL:append = " tinkersensors "

IMAGE_INSTALL:append = " alsa-utils "
IMAGE_INSTALL:append = " git "
IMAGE_INSTALL:append = " gdb "
IMAGE_INSTALL:append = " alsa-utils "
IMAGE_INSTALL:append = " python3-pip "
IMAGE_INSTALL:append = " ffmpeg "

IMAGE_INSTALL:append = " screen "
IMAGE_INSTALL:append = " tmux "

IMAGE_INSTALL:append = " pulseaudio pulseaudio-server pulseaudio-misc pulseaudio-module-alsa-card pulseaudio-module-alsa-source pulseaudio-module-alsa-sink pulseaudio-module-cli "

# Camera streaming. camera-stream.service is conditioned on /dev/video0, so on
# the sensors without a camera fitted this is installed but never runs.
# camera-rtsp replaces camera-stream: gst-rtsp-server shares one pipeline
# across clients, where rpicam-vid --listen serves one and stalls the next.
# Both are conditioned on /dev/video0, so they are inert without a camera.
IMAGE_INSTALL:append = " camera-rtsp "
