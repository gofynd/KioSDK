package com.fynd.swiftSdk.core.utils

import android.hardware.usb.UsbDevice

fun UsbDevice.getPrintingDetails(): String {
    return """
        UsbDevice: Name: $productName, VendorId: $vendorId, ProductId: $productId
    """.trimIndent()
}

fun UsbDevice.compositeKey(): String {
    return "$vendorId-$productId"
}