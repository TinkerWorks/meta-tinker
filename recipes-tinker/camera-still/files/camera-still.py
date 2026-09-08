#!/usr/bin/env python3
"""Full-resolution JPEG snapshots over HTTP.

The RTSP stream cannot carry these. RTP/JPEG (RFC 2435) tops out at 2040x2040
and the ov5647's full resolution is 2592x1944, so a 5MP still is impossible over
RTSP at any bitrate. It also cannot share the camera with the stream:
libcamerasrc configures the sensor at exactly one resolution and holds it
exclusively, so a 2592x1944 still and a 1920x1080 stream cannot coexist.

So this stops camera-rtsp, captures, and restarts it. That interrupts live
viewers for the duration, which is why it is a deliberate on-demand endpoint and
not something to poll: there is no v4l2jpegenc element for the hardware JPEG
encoder on /dev/video31, so encoding 5MP falls to software jpegenc on an armv6.
Expect seconds, not milliseconds.

GET /snapshot.jpg        2560x1920, the largest width the stride allows
GET /snapshot.jpg?w=1920&h=1080   a specific size
GET /health              liveness, no camera access
"""
import os
import subprocess
import sys
import tempfile
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlparse

PORT = int(os.environ.get("CAMERA_STILL_PORT", "8080"))
# The sensor is 2592x1944, but libcamera pads each line to a 64-byte stride
# while the encoder reads width bytes, so any width that is not a multiple of 64
# shears the picture. 2592/64 = 40.5, so full sensor width is unusable - it
# comes back as diagonal garbage. 2560 divides exactly, stays 4:3, and costs
# 1.2% of the frame.
FULL_W, FULL_H = 2560, 1920
STREAM_UNIT = "camera-rtsp.service"
CAPTURE_TIMEOUT = 180
# Frames to run through before keeping one, so AE/AWB has settled.
AE_SETTLE_FRAMES = 4


def stream_active():
    return subprocess.run(
        ["systemctl", "is-active", "--quiet", STREAM_UNIT]
    ).returncode == 0


def capture(width, height, path):
    """Capture at the requested size, JPEG-encoded to path.

    libcamerasrc is not a plain basesrc and has no num-buffers property, so the
    pipeline is ended with identity eos-after instead. Several frames are taken
    rather than one because the first frames arrive before auto-exposure and
    white balance settle - the earliest are visibly dark - so the last one is
    kept and the rest discarded.
    """
    # interlace-mode is not optional: the encoders advertise
    # interlace-mode=progressive on their sink pad and libcamerasrc never sets
    # the field, so without it accept-caps fails silently and no frame ever
    # arrives. Same trap as the H.264 path in camera-rtsp.
    caps = (
        f"video/x-raw,format=I420,width={width},height={height}"
        ",interlace-mode=progressive"
    )
    with tempfile.TemporaryDirectory() as tmpdir:
        cmd = [
            "gst-launch-1.0", "-q",
            "libcamerasrc",
            "!", caps,
            "!", "identity", f"eos-after={AE_SETTLE_FRAMES}",
            "!", "jpegenc", "quality=92",
            "!", "multifilesink", f"location={tmpdir}/s%03d.jpg",
        ]
        proc = subprocess.run(cmd, capture_output=True, timeout=CAPTURE_TIMEOUT)
        frames = sorted(os.listdir(tmpdir))
        if not frames:
            return proc, False
        os.replace(os.path.join(tmpdir, frames[-1]), path)
        return proc, True


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def log_message(self, fmt, *args):
        sys.stderr.write("camera-still: " + fmt % args + "\n")

    def _send(self, code, body, ctype="text/plain"):
        self.send_response(code)
        self.send_header("Content-Type", ctype)
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        parsed = urlparse(self.path)
        if parsed.path == "/health":
            self._send(200, b"ok\n")
            return
        if parsed.path not in ("/snapshot.jpg", "/snapshot"):
            self._send(404, b"try /snapshot.jpg\n")
            return

        q = parse_qs(parsed.query)
        try:
            width = int(q.get("w", [FULL_W])[0])
            height = int(q.get("h", [FULL_H])[0])
        except ValueError:
            self._send(400, b"w and h must be integers\n")
            return
        # libcamera pads each line to a 64-byte stride while the encoder reads
        # width bytes, which shears the picture on any width that is not a
        # multiple of 64 - 2592 and 1296 both fail this way. Refuse rather than
        # hand back a sheared frame.
        if width % 64:
            self._send(400, f"width {width} must be a multiple of 64\n".encode())
            return

        was_active = stream_active()
        if was_active:
            subprocess.run(["systemctl", "stop", STREAM_UNIT])
        try:
            with tempfile.NamedTemporaryFile(suffix=".jpg", delete=False) as tmp:
                path = tmp.name
            proc, got = capture(width, height, path)
            if not got or not os.path.getsize(path):
                err = proc.stderr.decode(errors="replace")[-400:]
                self._send(500, f"capture failed:\n{err}\n".encode())
                return
            with open(path, "rb") as fh:
                self._send(200, fh.read(), "image/jpeg")
        except subprocess.TimeoutExpired:
            self._send(504, b"capture timed out\n")
        finally:
            try:
                os.unlink(path)
            except OSError:
                pass
            if was_active:
                subprocess.run(["systemctl", "start", STREAM_UNIT])


if __name__ == "__main__":
    ThreadingHTTPServer(("0.0.0.0", PORT), Handler).serve_forever()
