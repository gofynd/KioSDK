package com.fynd.swiftSdk.core.printer

sealed interface PrinterEvent {
    object DeviceConnected : PrinterEvent
    object DeviceDisconnected : PrinterEvent
    object DeviceDetached : PrinterEvent
    data class Error(
        val reason: String,
        val exception: Throwable? = null,
    ) : PrinterEvent
}