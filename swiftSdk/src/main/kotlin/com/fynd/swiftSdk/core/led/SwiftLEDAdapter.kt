package com.fynd.swiftSdk.core.led

import com.fynd.swiftSdk.core.usb.SwiftUsbAdapter

abstract class SwiftLEDAdapter(
    open val onEvent: (LEDEvent) -> Unit,
) : SwiftUsbAdapter {
    // LED control methods
    abstract fun turnOnGreenLight()
    abstract fun turnOnRedLight()
    abstract fun turnOffLight()
}