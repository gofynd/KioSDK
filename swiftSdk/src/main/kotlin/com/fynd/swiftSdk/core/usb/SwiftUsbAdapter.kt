package com.fynd.swiftSdk.core.usb

import android.hardware.usb.UsbDevice

interface SwiftUsbAdapter {
    fun canUseDevice(device: UsbDevice): Boolean
    fun connect(device: UsbDevice)
    fun disconnect()
}