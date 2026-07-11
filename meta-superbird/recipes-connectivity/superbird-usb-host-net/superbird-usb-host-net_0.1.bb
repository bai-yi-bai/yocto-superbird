SUMMARY = "DHCP client config for host-mode USB network adapters"
DESCRIPTION = "systemd-networkd .network matching host-side usbnet interfaces \
(pico-usb-wifi CDC-NCM bridge, USB ethernet dongles). networkd handles the \
hotplug natively, so an adapter appearing after a runtime role switch to host \
gets a lease with no polling loop."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://80-usb-host.network \
           file://wpa-superbird.conf"

S = "${UNPACKDIR}"

inherit allarch

do_install() {
    install -Dm 0644 ${UNPACKDIR}/80-usb-host.network \
        ${D}${sysconfdir}/systemd/network/80-usb-host.network

    # wpa_supplicant@wlan0: creds on /var (rootfs is ro squashfs), no-op until
    # provisioned. Pulled in by the wlan0 DEVICE unit (not multi-user.target):
    # the adapter only appears after a runtime role switch to host, so a
    # boot-time start raced the hotplug and died before wlan0 existed.
    install -Dm 0644 ${UNPACKDIR}/wpa-superbird.conf \
        ${D}${systemd_system_unitdir}/wpa_supplicant@wlan0.service.d/superbird.conf
    install -d ${D}${systemd_system_unitdir}/sys-subsystem-net-devices-wlan0.device.wants
    ln -sf ../wpa_supplicant@.service \
        ${D}${systemd_system_unitdir}/sys-subsystem-net-devices-wlan0.device.wants/wpa_supplicant@wlan0.service
}

FILES:${PN} += "${systemd_system_unitdir}"
