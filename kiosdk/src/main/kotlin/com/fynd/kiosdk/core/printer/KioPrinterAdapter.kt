package com.fynd.kiosdk.core.printer

import android.graphics.Bitmap
import com.fynd.kiosdk.core.usb.KioUsbAdapter

abstract class KioPrinterAdapter(
    open val onEvent: (PrinterEvent) -> Unit,
) : KioUsbAdapter {
    abstract fun print(bitmap: Bitmap)
}