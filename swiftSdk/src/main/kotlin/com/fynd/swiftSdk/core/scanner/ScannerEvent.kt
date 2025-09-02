package com.fynd.swiftSdk.core.scanner

sealed interface ScannerEvent {
    object DeviceConnected : ScannerEvent
    object DeviceDisconnected : ScannerEvent
    object DeviceDetached : ScannerEvent
    data class Error(
        val reason: String,
        val exception: Throwable? = null,
    ) : ScannerEvent
    data class ScanData(val data: String) : ScannerEvent
}