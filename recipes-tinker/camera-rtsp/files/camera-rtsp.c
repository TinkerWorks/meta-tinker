/* Minimal RTSP server for the CSI camera.
 *
 * gst-rtsp-server ships with examples disabled, so this is the few lines of
 * it we actually need. The point of using it at all is
 * gst_rtsp_media_factory_set_shared(): rpicam-vid --listen serves exactly one
 * client and stalls the second, which is why Home Assistant could not complete
 * its setup flow. A shared factory runs the pipeline once and fans it out, so
 * the camera is opened once no matter how many viewers attach.
 */
#include <stdlib.h>
#include <string.h>

#include <gst/gst.h>
#include <gst/rtsp-server/rtsp-server.h>

/* getenv with a fallback, so every setting has a documented default. */
static const gchar *getenv_default(const gchar *name, const gchar *fallback)
{
    const gchar *v = g_getenv(name);
    return (v && *v) ? v : fallback;
}

int main(int argc, char *argv[])
{
    /* Per-device settings live in /data/camera-rtsp.conf, which is the RAUC
     * data partition - it survives an OTA and a rollback, so a device with a
     * different lens or a slower link keeps its own resolution without needing
     * its own image. The unit pulls that file in as an EnvironmentFile; missing
     * file just means these defaults. */
    const gchar *width   = getenv_default("CAMERA_WIDTH", "1920");
    const gchar *height  = getenv_default("CAMERA_HEIGHT", "1440");
    const gchar *fps     = getenv_default("CAMERA_FRAMERATE", "10");
    const gchar *bitrate = getenv_default("CAMERA_BITRATE", "5000000");
    const gchar *level   = getenv_default("CAMERA_H264_LEVEL", "5.1");
    const gchar *service = getenv_default("CAMERA_PORT", "8554");
    const gchar *mount   = getenv_default("CAMERA_MOUNT", "/cam");

    /* libcamera pads each line to a 64-byte stride while the encoder reads
     * width bytes, so a width that is not a multiple of 64 shears the picture
     * progressively down the frame. Refuse rather than serve diagonal garbage:
     * it is a silent failure otherwise, and an easy one to mistake for a broken
     * camera. */
    long w = strtol(width, NULL, 10);
    if (w <= 0 || w % 64) {
        g_printerr("CAMERA_WIDTH=%s must be a positive multiple of 64 "
                   "(libcamera pads to a 64-byte stride; anything else shears)\n",
                   width);
        return 1;
    }

    /* h264_i_frame_period counts frames, so tying it to the frame rate gives a
     * keyframe every second whatever the rate - which is what Frigate needs for
     * its recording segments.
     *
     * YUY2 + dmabuf-import is the zero-copy path. The encoder can import a
     * libcamera dmabuf only when the frame is a single plane; I420/NV12 are
     * multi-plane and fail with "Got 3 dmabuf", which forces a frame copy on
     * the CPU side for each frame (~41 MB/s at 1920x1440@10). Measured on
     * sensors-hallway with one client: 73% CPU with the I420 copy, 24% with
     * this. capture-io-mode=mmap keeps the encoded side on plain mmap so only
     * the raw input is imported. */
    gchar *pipeline = g_strdup_printf(
        "( libcamerasrc"
        " ! video/x-raw,format=YUY2,width=%s,height=%s,framerate=%s/1"
        ",interlace-mode=progressive"
        " ! v4l2h264enc output-io-mode=dmabuf-import capture-io-mode=mmap"
        " extra-controls=controls,video_bitrate=%s"
        ",h264_i_frame_period=%s"
        " ! video/x-h264,level=(string)%s"
        " ! h264parse config-interval=1 ! rtph264pay name=pay0 pt=96 )",
        width, height, fps, bitrate, fps, level);

    if (argc > 1) pipeline = (gchar *) argv[1];
    if (argc > 2) service  = argv[2];
    if (argc > 3) mount    = argv[3];

    gst_init(&argc, &argv);

    GMainLoop *loop = g_main_loop_new(NULL, FALSE);
    GstRTSPServer *server = gst_rtsp_server_new();
    g_object_set(server, "service", service, NULL);

    GstRTSPMountPoints *mounts = gst_rtsp_server_get_mount_points(server);
    GstRTSPMediaFactory *factory = gst_rtsp_media_factory_new();
    gst_rtsp_media_factory_set_launch(factory, pipeline);
    /* one pipeline for all clients - the whole reason this exists */
    gst_rtsp_media_factory_set_shared(factory, TRUE);
    gst_rtsp_mount_points_add_factory(mounts, mount, factory);
    g_object_unref(mounts);

    if (gst_rtsp_server_attach(server, NULL) == 0) {
        g_printerr("failed to attach RTSP server to port %s\n", service);
        return 1;
    }

    g_print("serving rtsp://0.0.0.0:%s%s  (%sx%s @ %sfps, %s bps)\n",
            service, mount, width, height, fps, bitrate);
    g_main_loop_run(loop);
    return 0;
}
