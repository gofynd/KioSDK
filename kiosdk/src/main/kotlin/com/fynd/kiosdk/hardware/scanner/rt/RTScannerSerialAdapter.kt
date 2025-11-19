package com.fynd.kiosdk.hardware.scanner.rt

import android.content.Context
import android.content.Intent
import com.rtscanner.sdk.listener.BarcodeEventListener
import com.rtscanner.sdk.listener.BarcodeReceiver
import com.fynd.kiosdk.core.scanner.ScannerEvent
import com.fynd.kiosdk.core.utils.Logger
import com.rtscanner.sdk.serial.SerialScannerFinder
import com.rtscanner.sdk.service.BarcodeService
import java.nio.charset.Charset

class RTScannerSerialAdapter(
    private val context: Context,
    private val onEvent: (ScannerEvent) -> Unit
) {
    companion object {
        private const val SERIAL_PORT_NUMBER = "/dev/ttyS9"
    }

    private val barcodeEventListener = BarcodeEventListener {
        val scannedData = String(it, Charset.forName("ISO-8859-1")).trim()
        Logger.d("RTSerialScannerAdapter - barcodeEventListener: $scannedData")
        onEvent(ScannerEvent.ScanData(scannedData))
    }

    private var barcodeReceiver: BarcodeReceiver? = null

    fun connect() {
        val serialScannerFinder = SerialScannerFinder(context)
        val serialScanners = serialScannerFinder.list()
        val rtScanner = serialScanners.find { scanner -> scanner.name == SERIAL_PORT_NUMBER && scanner.type == "serial" }

        if (rtScanner == null) {
            Logger.e("RTScanner not found on path: $SERIAL_PORT_NUMBER")
        } else {
            try {
                barcodeReceiver = BarcodeReceiver(barcodeEventListener, context)
                context.startService(Intent(context, BarcodeService::class.java))
                rtScanner.open()
                onEvent(ScannerEvent.DeviceConnected)
            } catch (e: Exception) {
                Logger.e("Error connection RTScanner with Serial Port", e)
            }
        }
    }

}
