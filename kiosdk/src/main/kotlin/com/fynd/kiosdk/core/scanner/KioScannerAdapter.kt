package com.fynd.kiosdk.core.scanner

import com.fynd.kiosdk.core.usb.KioUsbAdapter

abstract class KioScannerAdapter(
    open val onEvent: (ScannerEvent) -> Unit,
) : KioUsbAdapter {
    fun startScanning() {}
    fun stopScanning() {}
}