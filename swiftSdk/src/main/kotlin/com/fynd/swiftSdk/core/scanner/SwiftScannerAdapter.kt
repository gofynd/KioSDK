package com.fynd.swiftSdk.core.scanner

import com.fynd.swiftSdk.core.usb.SwiftUsbAdapter

abstract class SwiftScannerAdapter(
    open val onEvent: (ScannerEvent) -> Unit,
) : SwiftUsbAdapter {
    fun startScanning() {}
    fun stopScanning() {}
}