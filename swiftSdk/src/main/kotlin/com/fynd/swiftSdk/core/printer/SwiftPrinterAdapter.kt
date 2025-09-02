package com.fynd.swiftSdk.core.printer

import android.graphics.Bitmap
import com.fynd.swiftSdk.core.usb.SwiftUsbAdapter

abstract class SwiftPrinterAdapter(
    open val onEvent: (PrinterEvent) -> Unit,
) : SwiftUsbAdapter {
    abstract fun print(bitmap: Bitmap)
}