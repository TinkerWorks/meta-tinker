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
        "( libcamerasrc ! video/x-raw,width=1296,height=972,framerate=8/1"
        " ! v4l2h264enc extra-controls=\"controls,video_bitrate=3000000\""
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
