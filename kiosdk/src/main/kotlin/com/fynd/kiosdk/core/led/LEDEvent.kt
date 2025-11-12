package com.fynd.kiosdk.core.led

sealed interface LEDEvent {
    object DeviceConnected : LEDEvent
    object DeviceDisconnected : LEDEvent
    object DeviceDetached : LEDEvent
    data class Error(
        val reason: String,
        val exception: Throwable? = null,
    ) : LEDEvent
}