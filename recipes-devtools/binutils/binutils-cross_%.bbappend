# Building under the nix buildFHSEnv puts host x86_64 libraries (libgcc_s.so.1,
# etc.) into bare /usr/lib. Cross relinks at do_install search -L/usr/lib, and an
# ARM-only cross-ld can't parse an x86_64 ELF -> "file format not recognized"
# (fatal) instead of the graceful "skipping incompatible" it does for the
# linker-script libc.so/libm.so. Teaching the cross-ld the host BFD backend lets
# it recognise those libs as wrong-arch and skip them, so the correct target
# libs from the recipe sysroot are used. Not needed on a normal multiarch host
# (crops container), where bare /usr/lib holds no incompatible ELFs.
EXTRA_OECONF:append = " --enable-targets=x86_64-linux-gnu"
