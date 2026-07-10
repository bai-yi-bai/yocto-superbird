SUMMARY = "DHCP client config for host-mode USB network adapters"
DESCRIPTION = "systemd-networkd .network matching host-side usbnet interfaces \
(pico-usb-wifi CDC-NCM bridge, USB ethernet dongles). networkd handles the \
hotplug natively, so an adapter appearing after a runtime role switch to host \
gets a lease with no polling loop."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://80-usb-host.network"

S = "${UNPACKDIR}"

inherit allarch

do_install() {
    install -Dm 0644 ${UNPACKDIR}/80-usb-host.network \
        ${D}${sysconfdir}/systemd/network/80-usb-host.network
}
