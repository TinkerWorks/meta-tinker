/* Query the VideoCore firmware over the /dev/vcio mailbox.
 *
 * vcgencmd lives in the userland recipe, which is the whole legacy GL stack -
 * far too much to build just to read a voltage. The mailbox property interface
 * is a couple of ioctls, so ask it directly.
 */
#include <fcntl.h>
#include <stdint.h>
#include <stdio.h>
#include <sys/ioctl.h>
#include <unistd.h>

#define IOCTL_MBOX_PROPERTY _IOWR(100, 0, char *)

static int mbox_call(int fd, uint32_t *buf)
{
    return ioctl(fd, IOCTL_MBOX_PROPERTY, buf);
}

/* tag 0x00030003 = get voltage, 0x00030006 = min, 0x00030005 = max */
static uint32_t get_voltage(int fd, uint32_t tag, uint32_t id, uint32_t *out)
{
    uint32_t p[32] = {0};
    int i = 0;
    p[i++] = 0;            /* size, filled below */
    p[i++] = 0x00000000;   /* request */
    p[i++] = tag;
    p[i++] = 8;            /* value buffer size */
    p[i++] = 4;            /* request length */
    p[i++] = id;           /* voltage id: 1=core, 2=sdram_c, 3=sdram_p, 4=sdram_i */
    p[i++] = 0;            /* value returned here */
    p[i++] = 0x00000000;   /* end tag */
    p[0] = i * sizeof(uint32_t);
    if (mbox_call(fd, p) < 0) return 1;
    *out = p[6];
    return 0;
}

static uint32_t get_u32(int fd, uint32_t tag, uint32_t arg, uint32_t *out)
{
    uint32_t p[32] = {0};
    int i = 0;
    p[i++] = 0;
    p[i++] = 0x00000000;
    p[i++] = tag;
    p[i++] = 8;
    p[i++] = 4;
    p[i++] = arg;
    p[i++] = 0;
    p[i++] = 0x00000000;
    p[0] = i * sizeof(uint32_t);
    if (mbox_call(fd, p) < 0) return 1;
    *out = p[6];
    return 0;
}

int main(void)
{
    int fd = open("/dev/vcio", 0);
    if (fd < 0) { perror("open /dev/vcio"); return 1; }

    uint32_t v = 0;
    if (!get_voltage(fd, 0x00030003, 1, &v))
        printf("core_volt=%u uV (%.4f V)\n", v, (int32_t)v / 1000000.0);
    if (!get_voltage(fd, 0x00030003, 2, &v))
        printf("sdram_c_volt=%u uV (%.4f V)\n", v, (int32_t)v / 1000000.0);

    /* clock rates: 0x00030002 = get clock rate; 3 = ARM, 4 = core */
    if (!get_u32(fd, 0x00030002, 3, &v)) printf("arm_clock=%u Hz\n", v);
    if (!get_u32(fd, 0x00030002, 4, &v)) printf("core_clock=%u Hz\n", v);
    /* 0x00030046 = get throttled */
    if (!get_u32(fd, 0x00030046, 0, &v)) printf("throttled=0x%08x\n", v);
    /* 0x00030006 = max voltage for id 1 (core) */
    if (!get_voltage(fd, 0x00030005, 1, &v))
        printf("core_volt_max=%u uV (%.4f V)\n", v, (int32_t)v / 1000000.0);

    close(fd);
    return 0;
}
