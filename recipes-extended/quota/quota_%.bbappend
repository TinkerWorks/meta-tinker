# quota uses rpcgen, which OE pulls from HOSTTOOLS (the host). nixpkgs' rpcgen
# (rpcsvc-proto) invokes the C preprocessor differently than the version
# validated hosts ship and fails driving the cross cpp ("C preprocessor failed").
# Depend on OE's own rpcsvc-proto-native: it builds the expected rpcgen into
# STAGING_BINDIR_NATIVE, which is PATH-prepended ahead of HOSTTOOLS, so the
# known-good native rpcgen wins. Not needed on a validated host.
DEPENDS += "rpcsvc-proto-native"
