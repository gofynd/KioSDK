package com.fynd.swiftSdk.hardware.printer.fynd

import android.content.Context
import android.graphics.Bitmap
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import com.csnprintersdk.csnio.CSNPOS
import com.csnprintersdk.csnio.CSNUSBPrinting
import com.csnprintersdk.csnio.csnbase.CSNIOCallBack
import com.fynd.swiftSdk.core.printer.PrinterEvent
import com.fynd.swiftSdk.core.printer.SwiftPrinterAdapter
import com.fynd.swiftSdk.core.utils.Logger

class FyndPrinterAdapter(
    private val context: Context,
    override val onEvent: (PrinterEvent) -> Unit,
) : SwiftPrinterAdapter(onEvent) {
    private val usbManager by lazy { context.getSystemService(Context.USB_SERVICE) as UsbManager }

    private val pos = CSNPOS()
    private val usb = CSNUSBPrinting()

    private var isConnected = false

    private val csnIoCallback: CSNIOCallBack = object : CSNIOCallBack {
        override fun OnOpen() {
            isConnected = true
            showLogcatMessage("CSN printer open")
            onEvent(PrinterEvent.DeviceConnected)
        }

        override fun OnOpenFailed() {
            isConnected = false
            showLogcatMessage("CSN printer open failed")
            onEvent(PrinterEvent.Error(
                reason = "Failed to connect to printer",
            ))
        }

        override fun OnClose() {
            isConnected = false
            showLogcatMessage("CSN printer close")
            onEvent(PrinterEvent.DeviceDisconnected)
        }
    }

    override fun connect(device: UsbDevice) {
        pos.Set(usb)
        pos.POS_SetBasic(0, 2, 0, 1, 1)
        usb.SetCallBack(csnIoCallback)

        usb.Open(usbManager, device, context)
    }

    override fun canUseDevice(device: UsbDevice): Boolean {
        return device.vendorId == 4070 && device.productId == 33054
    }

    override fun print(bitmap: Bitmap) {
        if (!isConnected) {
            onEvent(PrinterEvent.Error(
                reason = "Printer not connected",
            ))
            return
        }

        try {
            showLogcatMessage("Started printing receipt")

            val reversedBitmap = reverseBitmapVertically(bitmap)

            //pos.POS_FeedLine()
            pos.POS_PrintPicture(reversedBitmap, reversedBitmap.width, 0, 0)
            //pos.POS_FeedLine()

            pos.POS_Beep(1, 5)
            pos.POS_HalfCutPaper()
            pos.POS_KickDrawer(0, 100)

            showLogcatMessage("Printing completed")
        } catch (e: Exception) {
            showLogcatMessage("Printing failed: ${e.message}")
            onEvent(PrinterEvent.Error(
                reason = "Printing operation failed",
                exception = e,
            ))
        }
    }

    override fun disconnect() {
        usb.Close()
    }

    private fun reverseBitmapVertically(original: Bitmap): Bitmap {
        val matrix = android.graphics.Matrix().apply {
            // Set the pivot point to the center of the bitmap
            val centerX = original.width / 2f
            val centerY = original.height / 2f

            // Rotate 180 degrees around the center point
            setRotate(180f, centerX, centerY)
        }
        return Bitmap.createBitmap(original, 0, 0, original.width, original.height, matrix, true)
    }

    private fun showLogcatMessage(message: String) {
        Logger.d("DEBUG_PRINTER", message)
    }
}