/* Minimal RTSP server for the CSI camera.
 *
 * gst-rtsp-server ships with examples disabled, so this is the few lines of
 * it we actually need. The point of using it at all is
 * gst_rtsp_media_factory_set_shared(): rpicam-vid --listen serves exactly one
 * client and stalls the second, which is why Home Assistant could not complete
 * its setup flow. A shared factory runs the pipeline once and fans it out, so
 * the camera is opened once no matter how many viewers attach.
 */
#include <gst/gst.h>
#include <gst/rtsp-server/rtsp-server.h>

int main(int argc, char *argv[])
{
    const gchar *pipeline =
        /* No quotes around the caps structures: gst_parse_launch takes them
         * bare. Quoting them the way a shell command line does makes the parse
         * fail, the factory produce no media, and every DESCRIBE answer 503.
         *
         * interlace-mode is not optional. v4l2h264enc advertises
         * interlace-mode=progressive on its sink pad; libcamerasrc never sets
         * the field, so without it here the offer is not a subset of what the
         * encoder accepts and accept-caps fails - silently. No error, no
         * not-negotiated, the encoder simply never receives a frame, nothing
         * reaches pay0, and DESCRIBE dies on the 20s preroll timeout inside
         * gst_rtsp_media_get_status(). That timeout is hardcoded, so the 503 it
         * produces looks like a slow camera and is nothing of the sort.
         *
         * The resolution is not free either. libcamera pads each line out to a
         * 64-byte stride while v4l2h264enc reads width bytes, so any width that
         * is not a multiple of 64 shears the picture progressively down the
         * frame. 1296 and 2592 both fail this way; 1920 divides exactly. Height
         * does not matter - 1080 is not a multiple of 16 and measures clean.
         *
         * 10fps is the sensor's real ceiling at 1080p on this board, not a
         * choice: asking for 30 negotiates 30 and still delivers 10.0 (280
         * frames in 27.99s, measured). Requesting the honest rate matters
         * because h264_i_frame_period counts frames - at a claimed 30 the GOP
         * would be a keyframe every 3 real seconds, and Frigate needs one per
         * second for its recording segments and detection.
         *
         * 1080p only became usable at all once over_voltage=4 stopped the SoC
         * resetting when the ISP and encoder spin up - see poky-tinker.conf. */
        "( libcamerasrc"
        " ! video/x-raw,format=I420,width=1920,height=1080,framerate=10/1"
        ",interlace-mode=progressive"
        " ! v4l2h264enc extra-controls=controls,video_bitrate=4000000,h264_i_frame_period=10"
        " ! video/x-h264,level=(string)4"
        " ! h264parse config-interval=1 ! rtph264pay name=pay0 pt=96 )";
    const gchar *service = "8554";
    const gchar *mount = "/cam";

    if (argc > 1) pipeline = argv[1];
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

    g_print("serving rtsp://0.0.0.0:%s%s\n", service, mount);
    g_main_loop_run(loop);
    return 0;
}
