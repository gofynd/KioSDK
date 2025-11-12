package com.fynd.kiosdk.core.led

import com.fynd.kiosdk.core.usb.KioUsbAdapter

abstract class KioLEDAdapter(
    open val onEvent: (LEDEvent) -> Unit,
) : KioUsbAdapter {
    // LED control methods
    abstract fun turnOnGreenLight()
    abstract fun turnOnRedLight()
    abstract fun turnOffLight()
}