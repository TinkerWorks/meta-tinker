# Phones play into the sensor's speaker. Sink only, and AAC as well as SBC:
# iPhones offer nothing else, and AAC is the better of the two.
PACKAGECONFIG:append = " aac"
SYSTEMD_BLUEALSA_ARGS = "-S -p a2dp-sink"
# Same card snapclient plays to. Neither mixes: whichever starts first holds the
# card until its stream stops, and the other waits.
SYSTEMD_BLUEALSA_APLAY_ARGS = "-S --pcm=sysdefault:CARD=sndrpigooglevoi"
SYSTEMD_AUTO_ENABLE:${PN}-aplay = "enable"
