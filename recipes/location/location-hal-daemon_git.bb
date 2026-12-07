inherit autotools update-rc.d pkgconfig systemd
require include/common-location-defines.inc
LICENSE = "BSD-3-Clause & BSD-3-Clause-Clear"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/\
BSD-3-Clause;md5=550794465ba0ec5312d6919e203a55f9"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/\
BSD-3-Clause-Clear;md5=7a434440b651f4a472ca93716d01033a"

DESCRIPTION = "location hal daemon service"
PR = "r1"

FILESPATH =+ "${WORKSPACE}:"
SRC_URI = "file://qcom-opensource/location/location_hal_daemon/"
S = "${UNPACKDIR}/qcom-opensource/location/location_hal_daemon"

DEPENDS = "loc-pla-hdr loc-hal qcom-gps-utils location-api-iface location-api location-api-msg-proto"
RDEPENDS:${PN} = "loc-hal"

PACKAGECONFIG[loc-automotive] = "--with-auto_feature"

# location-hal-daemon_git.bbappend has additional configs
EXTRA_OECONF += "${@bb.utils.contains('DISTRO_FEATURES', 'systemd', '--with-systemd', '', d)}"

INITSCRIPT_NAME = "location_hal_initializer"
INITSCRIPT_PARAMS = "start 98 2 3 4 5 . stop 2 0 1 6 ."

SRC_URI +="file://location_hal_daemon.service"
SRC_URI +="file://location_hal_daemon-tmpfilesd.conf"
SRC_URI +="file://location_hal_daemon_auto.conf"
SRC_URI +="file://location_hal_daemon_iot.conf"
SRC_URI +="file://location_hal_daemon_rdkb.conf"

FILES:${PN} += "${libdir}/*"
FILES:${PN} += "/usr/include/*"
SOLIBS = ".so*"
FILES_SOLIBSDEV = ""
INSANE_SKIP:${PN} = "dev-deps"

do_install:append () {
    if ${@bb.utils.contains('DISTRO_FEATURES', 'systemd', 'true', 'false', d)}; then
        ## Install systemd-tmpfiles config file
        install -d ${D}${sysconfdir}/tmpfiles.d/
        install -m 0644 ${UNPACKDIR}/location_hal_daemon-tmpfilesd.conf ${D}${sysconfdir}/tmpfiles.d/${BPN}.conf

        ## Install systemd service unit file
        install -d ${D}${sysconfdir}/systemd/system/
        install -m 0644 ${UNPACKDIR}/location_hal_daemon.service -D ${D}${sysconfdir}/systemd/system/location_hal_daemon.service

        if ${@bb.utils.contains('PACKAGECONFIG', 'loc-automotive', 'true', 'false', d)}; then
          ## Install auto specific drop-in file
          install -d ${D}${sysconfdir}/systemd/system/location_hal_daemon.service.d
          install -m 0644 ${UNPACKDIR}/location_hal_daemon_auto.conf \
                  ${D}${sysconfdir}/systemd/system/location_hal_daemon.service.d/location_hal_daemon_auto.conf
        fi

        if ${@bb.utils.contains('PACKAGECONFIG', 'loc-iot', 'true', 'false', d)}; then
          ## Install conf file for targets where wpa supplicant is used
          install -d ${D}${sysconfdir}/systemd/system/location_hal_daemon.service.d
          install -m 0644 ${UNPACKDIR}/location_hal_daemon_iot.conf \
                  ${D}${sysconfdir}/systemd/system/location_hal_daemon.service.d/location_hal_daemon_iot.conf
        fi

        if ${@bb.utils.contains('PACKAGECONFIG', 'loc-rdkb', 'true', 'false', d)}; then
          ## Install conf file for RDK-B targets to start after rbus.service
          install -d ${D}${sysconfdir}/systemd/system/location_hal_daemon.service.d
          install -m 0644 ${UNPACKDIR}/location_hal_daemon_rdkb.conf \
                  ${D}${sysconfdir}/systemd/system/location_hal_daemon.service.d/location_hal_daemon_rdkb.conf
        fi

        if ${@bb.utils.contains('PACKAGECONFIG', 'loc-bootkpi', 'true', 'false', d)}; then
            #Install service files to socket.targets only if dependent boot optmization changes are present.
            # Enable the service for sockets.target
            install -d ${D}${sysconfdir}/systemd/system/sockets.target.wants/
            ln -sf /etc/systemd/system/location_hal_daemon.service \
                    ${D}/etc/systemd/system/sockets.target.wants/location_hal_daemon.service
        else
            # Enable the service for multi-user.target
            install -d ${D}${sysconfdir}/systemd/system/multi-user.target.wants/
            ln -sf /etc/systemd/system/location_hal_daemon.service \
                    ${D}/etc/systemd/system/multi-user.target.wants/location_hal_daemon.service
        fi

        # Modify SupplementaryGroups only if PACKAGECONFIG includes loc-sa535m
        if ${@bb.utils.contains('PACKAGECONFIG', 'loc-sa535m', 'true', 'false', d)}; then
            sed -i 's/SupplementaryGroups=diag radio logd/SupplementaryGroups=radio logd/' \
                ${D}${sysconfdir}/systemd/system/location_hal_daemon.service
        fi
    else
        install -m 0755 ${S}/location_hal_initializer -D ${D}${sysconfdir}/init.d/location_hal_initializer
    fi
}

