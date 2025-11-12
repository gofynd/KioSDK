package com.fynd.kiosdk.core.usb

import android.hardware.usb.UsbDevice

interface KioUsbAdapter {
    fun canUseDevice(device: UsbDevice): Boolean
    fun connect(device: UsbDevice)
    fun disconnect()
}