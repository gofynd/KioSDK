package com.fynd.swiftSdk.core.usb.permission

import android.content.Context
import android.hardware.usb.UsbDevice
import com.fynd.swiftSdk.core.utils.Logger
import java.util.LinkedList
import java.util.Queue

class UsbPermissionQueue(context: Context) {
    private val usbDevicePermissionService = UsbDevicePermissionService(context)

    private val devicePermissionQueue: Queue<Triple<UsbDevice, OnUsbPermissionGranted, OnUsbPermissionDenied>> = LinkedList()
    private var currentItemFromPermissionQueue: Triple<UsbDevice, OnUsbPermissionGranted, OnUsbPermissionDenied>? = null

    private val onUsbPermissionGranted: OnUsbPermissionGranted = { device ->
        Logger.d("""
            UsbPermissionQueue-onUsbPermissionGranted called
            UsbDevice: Name: ${device.productName}, VendorId: ${device.vendorId}, ProductId: ${device.productId}
        """.trimIndent())

        currentItemFromPermissionQueue?.second?.invoke(device)
        currentItemFromPermissionQueue = null
        processQueue()
    }

    private val onUsbPermissionDenied: OnUsbPermissionDenied = { device ->
        Logger.d("""
            UsbPermissionQueue-onUsbPermissionDenied called
            UsbDevice: Name: ${device.productName}, VendorId: ${device.vendorId}, ProductId: ${device.productId}
        """.trimIndent())

        currentItemFromPermissionQueue?.third?.invoke(device)
        currentItemFromPermissionQueue = null
        processQueue()
    }

    fun init() {
        usbDevicePermissionService.unregisterReceiverForUsbPermission()
        usbDevicePermissionService.registerReceiverForUsbPermission(
            onUsbPermissionGranted = onUsbPermissionGranted,
            onUsbPermissionDenied = onUsbPermissionDenied
        )
    }

    fun deInit() {
        usbDevicePermissionService.unregisterReceiverForUsbPermission()
        currentItemFromPermissionQueue = null
        devicePermissionQueue.clear()
    }

    fun addToQueue(
        device: UsbDevice,
        onPermissionGranted: OnUsbPermissionGranted,
        onPermissionDenied: OnUsbPermissionDenied,
    ) {
        devicePermissionQueue.add(Triple(
            first = device,
            second = onPermissionGranted,
            third = onPermissionDenied
        ))
    }

    fun processQueue() {
        if (devicePermissionQueue.isEmpty()) {
            Logger.d("Permission queue is empty")
            return
        }

        if (currentItemFromPermissionQueue != null) {
            return
        }

        val firstItem = devicePermissionQueue.poll() ?: return
        currentItemFromPermissionQueue = firstItem
        requestPermissionAndConnect(firstItem.first)
    }

    private fun requestPermissionAndConnect(device: UsbDevice) {
        Logger.d("""
            Requesting permission for
            UsbDevice: Name: ${device.productName}, VendorId: ${device.vendorId}, ProductId: ${device.productId}
        """.trimIndent())

        usbDevicePermissionService.requestPermissionToUseDevice(device)
    }
}