# bcachefs + GNU patch compatibility.
#
# When do_patch touches a read-only (444) source file, GNU patch chmods the
# file writable, applies the hunk, then restores the original mode AND the
# extended attributes. Restoring the bcachefs_effective.compression xattr on
# a 444 file fails as non-root (setxattr needs write permission or
# CAP_FOWNER), which aborts the whole patch:
#
#   File ... is read-only; trying to patch anyway
#   patch: setting attribute bcachefs_effective.compression ...: Permission denied
#   Patch ... does not apply (enforce with -f)
#
# On other filesystems the xattr copy is a no-op and the same recipe works,
# so this only bites where the build tree lives on bcachefs (the tinkerworks
# ARC runner). Fix: make the source owner-writable before do_patch so patch
# never takes the read-only restore path.
python bcachefs_compat_pre_patch() {
    import subprocess
    s = d.getVar('S')
    if s:
        subprocess.run(['chmod', '-R', 'u+w', s], check=False)
}
do_patch[prefuncs] += "bcachefs_compat_pre_patch"
