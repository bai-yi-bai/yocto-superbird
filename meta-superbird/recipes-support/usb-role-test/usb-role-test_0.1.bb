SUMMARY = "Instrumented manual USB role switching (device <-> host)"
DESCRIPTION = "Flips the G12A glue's usb_role_switch at runtime with synced, \
persistent evidence under /var/lib/usb-role-test - the validation harness for \
dual-role USB on a board with no ID/CC wiring. Also turns on persistent \
journald storage (/var rides the data partition) so kernel logs from a \
switch that wedges the controller survive the power-cycle."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://usb-role-test \
           file://usb-boot-role.service"

S = "${UNPACKDIR}"

inherit allarch systemd

SYSTEMD_SERVICE:${PN} = "usb-boot-role.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    install -Dm 0755 ${UNPACKDIR}/usb-role-test ${D}${bindir}/usb-role-test
    install -Dm 0644 ${UNPACKDIR}/usb-boot-role.service \
        ${D}${systemd_system_unitdir}/usb-boot-role.service

    # /var/log/journal existing is what flips journald Storage=auto to
    # persistent; tmpfiles creates it after the data partition mounts on /var.
    install -d ${D}${nonarch_libdir}/tmpfiles.d
    echo "d /var/log/journal 2755 root systemd-journal -" \
        > ${D}${nonarch_libdir}/tmpfiles.d/usb-role-test.conf
}

RDEPENDS:${PN} = "bash usbutils"

FILES:${PN} += "${nonarch_libdir}/tmpfiles.d"
