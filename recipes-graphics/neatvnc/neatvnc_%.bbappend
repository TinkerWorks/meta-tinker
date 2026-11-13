# Weston's VNC backend refuses to start without neatvnc's auth support, which
# comes with TLS, even when panel-session turns TLS itself off.
PACKAGECONFIG:append = " tls"
