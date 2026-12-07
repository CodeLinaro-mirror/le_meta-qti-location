# Common defines applicable for all location BB files
inherit locationcommon

# qcommon bbclass
# Common bitbake recipe information for QTI meta layers.
# Below are common values, statements and functions.
#
FILESPATH        =+ "${WORKSPACE}:"
PACKAGE_ARCH    ?= "${MACHINE_ARCH}"

EXTRA_OECONF = "--with-locpla-includes=${STAGING_INCDIR}/loc-pla \
                --with-core-includes=${WORKSPACE}/system/core/include \
                --with-glib"

# packageconfig for location automotive
## legacy LE Auto targets
PACKAGECONFIG ??= "${@oe.utils.conditional('DISTRO', 'auto', 'loc-automotive', '', d)}"
## PDK based LE Auto targets
PACKAGECONFIG:sa410m = "loc-automotive "
PACKAGECONFIG:sa515m = "loc-automotive loc-bootkpi "
PACKAGECONFIG:sa525m = "loc-automotive "
PACKAGECONFIG:sa510m = "loc-automotive "
PACKAGECONFIG:sa535m = "loc-automotive loc-sa535m "

# packageconfig for targets where WPA supplicant is used
PACKAGECONFIG:sdmsteppe = "loc-iot "

# packageconfig for RDK-B targets where service must start after rbus
PACKAGECONFIG:echo = "loc-rdkb "

##Entries for VMs

# No-op fallback definitions for PACKAGECONFIG options (Yocto 6.0 requires all set options to be defined)
PACKAGECONFIG[loc-automotive] = ""
PACKAGECONFIG[loc-sa535m] = ""
PACKAGECONFIG[loc-bootkpi] = ""
PACKAGECONFIG[loc-iot] = ""
PACKAGECONFIG[loc-rdkb] = ""
PACKAGECONFIG[loc-vm] = ""
PACKAGECONFIG:append = "${@bb.utils.contains('MACHINE_FEATURES', 'qti-vm-guest', 'loc-vm', '', d)}"

# enabling logcat for target which supports logd in both internal and external builds.
# link with liblog, this library will take care of directing to logcat if logd is enabled, else
# will redirect to default logging system.
CFLAGS:append = "${@loc_target_in_list('mdm9650', '', '', ' -DUSE_ANDROID_LOGGING ', d)}"
CPPFLAGS:append = "${@loc_target_in_list('mdm9650', '', '', ' -DUSE_ANDROID_LOGGING ', d)}"
LDFLAGS:append = "${@loc_target_in_list('mdm9650', '', '', ' -llog ', d)}"

# APQ targets having no modem
CFLAGS:append = "${@cflags_modem_disabled_target(d)} "
CPPFLAGS:append = "${@cflags_modem_disabled_target(d)} "

#Ubuntu Core SIs
CFLAGS:append = "${@loc_target_in_list('qcs6490', '', ' -DUBUNTU_BASE ', '  ', d)}"
CPPFLAGS:append = "${@loc_target_in_list('qcs6490', '', ' -DUBUNTU_BASE ', '  ', d)}"

# NHz enabled targets
CFLAGS:append:qcs6490 = " -DFEATURE_NHZ_ENABLED "
CPPFLAGS:append:qcs6490 = " -DFEATURE_NHZ_ENABLED "
