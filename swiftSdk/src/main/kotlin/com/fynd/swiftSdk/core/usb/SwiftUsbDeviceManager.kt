package com.fynd.swiftSdk.core.usb

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import com.fynd.swiftSdk.core.utils.Logger
import com.fynd.swiftSdk.core.utils.getPrintingDetails
import com.fynd.swiftSdk.core.usb.connection.OnUsbDeviceAttached
import com.fynd.swiftSdk.core.usb.connection.OnUsbDeviceDetached
import com.fynd.swiftSdk.core.usb.connection.UsbDeviceConnectionService
import com.fynd.swiftSdk.core.usb.permission.UsbPermissionQueue
import kotlin.collections.forEach

class SwiftUsbDeviceManager(
    private val context: Context,
    private val onDeviceReadyToUse: (UsbDevice) -> Unit,
    private val onDeviceDetached: (UsbDevice?) -> Unit,
    private val onDevicePermissionDenied: (UsbDevice) -> Unit,
) {

    private val usbPermissionQueue = UsbPermissionQueue(context)

    // For USB attach detach
    private val usbDeviceConnectionService = UsbDeviceConnectionService(context)

    private val onUsbDeviceAttached: OnUsbDeviceAttached = { usbDevice ->
        Logger.d("""
            onUsbDeviceAttached called
            ${usbDevice.getPrintingDetails()}
        """.trimIndent())

        addDeviceToQueue(usbDevice)
        usbPermissionQueue.processQueue()
    }

    private val onUsbDeviceDetached: OnUsbDeviceDetached = { usbDevice ->
        Logger.d("""
            onUsbDeviceDetached called
            ${usbDevice?.getPrintingDetails()}
        """.trimIndent())

        onDeviceDetached(usbDevice)
    }

    fun init() {
        usbPermissionQueue.init()

        usbDeviceConnectionService.registerUsbConnectionReceiver(
            onUsbDeviceAttached = onUsbDeviceAttached,
            onUsbDeviceDetached = onUsbDeviceDetached
        )

        val usbDevices = getUsbDevices()
        Logger.d("${this.javaClass.simpleName}-init called")
        usbDevices.forEach {
            Logger.d(it.getPrintingDetails())
        }

        for (device in usbDevices) {
            addDeviceToQueue(device)
        }

        usbPermissionQueue.processQueue()
    }

    fun deInit() {
        usbDeviceConnectionService.unregisterUsbConnectionReceiver()
        usbPermissionQueue.deInit()
    }

    private fun addDeviceToQueue(device: UsbDevice) {
        usbPermissionQueue.addToQueue(
            device = device,
            onPermissionGranted = { device ->
                onDeviceReadyToUse(device)
            },
            onPermissionDenied = { device ->
                onDevicePermissionDenied(device)
            }
        )
    }

    private fun getUsbDevices(): List<UsbDevice> {
        val usbManager by lazy { context.getSystemService(Context.USB_SERVICE) as UsbManager }
        val deviceIterator = usbManager.deviceList?.values?.iterator()

        val devices = mutableListOf<UsbDevice>()
        while (deviceIterator?.hasNext() == true) {
            val device = deviceIterator.next()
            devices.add(device)
        }
        return devices
    }
}