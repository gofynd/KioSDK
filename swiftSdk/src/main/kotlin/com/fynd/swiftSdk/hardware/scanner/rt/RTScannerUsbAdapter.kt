package com.fynd.swiftSdk.hardware.scanner.rt

import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbDevice
import com.rtscanner.sdk.Scanner
import com.rtscanner.sdk.ScannerHelper
import com.rtscanner.sdk.listener.BarcodeEventListener
import com.rtscanner.sdk.listener.BarcodeReceiver
import com.fynd.swiftSdk.core.scanner.ScannerEvent
import com.fynd.swiftSdk.core.scanner.SwiftScannerAdapter
import com.fynd.swiftSdk.core.utils.Logger
import com.rtscanner.sdk.service.BarcodeService
import java.nio.charset.Charset

class RTScannerUsbAdapter(
    private val context: Context,
    override val onEvent: (ScannerEvent) -> Unit
) : SwiftScannerAdapter(onEvent = onEvent) {

    private var scanner: Scanner? = null

    private val barcodeEventListener = BarcodeEventListener {
        val scannedData = String(it, Charset.forName("ISO-8859-1")).trim()
        Logger.d("RTScannerAdapter - barcodeEventListener: $scannedData")
        onEvent(ScannerEvent.ScanData(scannedData))
    }

    private var barcodeReceiver: BarcodeReceiver? = null

    override fun canUseDevice(device: UsbDevice): Boolean {
        if (device.vendorId == 11734 && device.productId == 9930) {
            scanner = ScannerHelper.INSTANCE.listAllDevice(context).firstOrNull()
            Logger.d("RTScannerAdapter - canUseDevice: ${scanner != null}")
            return true
        } else {
            return false
        }
    }

    override fun connect(device: UsbDevice) {
        barcodeReceiver = BarcodeReceiver(barcodeEventListener, context)
        context.startService(Intent(context, BarcodeService::class.java))

        scanner?.open()
        onEvent(ScannerEvent.DeviceConnected)
        Logger.d("RTScannerAdapter - connect: success")
    }

    override fun disconnect() {
        scanner?.close()
        barcodeReceiver?.let { context.unregisterReceiver(it) }
        onEvent(ScannerEvent.DeviceDisconnected)
        Logger.d("RTScannerAdapter - disconnected")
        scanner = null
    }

}
