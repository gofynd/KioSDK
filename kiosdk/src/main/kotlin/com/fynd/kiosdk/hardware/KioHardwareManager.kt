package com.fynd.kiosdk.hardware

import android.content.Context
import android.graphics.Bitmap
import android.hardware.usb.UsbDevice
import androidx.lifecycle.LifecycleOwner
import com.fynd.kiosdk.core.led.DeviceLight
import com.fynd.kiosdk.core.led.LEDEvent
import com.fynd.kiosdk.core.led.KioLEDAdapter
import com.fynd.kiosdk.core.printer.PrinterEvent
import com.fynd.kiosdk.core.printer.KioPrinterAdapter
import com.fynd.kiosdk.core.scanner.ScannerEvent
import com.fynd.kiosdk.core.usb.KioUsbAdapter
import com.fynd.kiosdk.core.usb.KioUsbDeviceManager
import com.fynd.kiosdk.core.utils.Logger
import com.fynd.kiosdk.core.utils.compositeKey
import com.fynd.kiosdk.core.utils.getPrintingDetails
import com.fynd.kiosdk.hardware.led.fynd.FyndLedSerialAdapter
import com.fynd.kiosdk.hardware.printer.fynd.FyndPrinterAdapter
import com.fynd.kiosdk.hardware.scanner.rt.RTScannerSerialAdapter

class KioHardwareManager(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner? = null,
    private val onPrinterEvent: (PrinterEvent) -> Unit,
    private val onScannerEvent: (ScannerEvent) -> Unit,
    private val onLedEvent: (LEDEvent) -> Unit,
) {

    private val adapters: MutableList<KioUsbAdapter> = mutableListOf(
        FyndPrinterAdapter(
            context = context,
            onEvent = onPrinterEvent
        )/*,
        FyndScannerAdapter(
            context = context,
            onEvent = onScannerEvent
        ),*/
    )

    private val kioUsbDeviceManager = KioUsbDeviceManager(
        context = context,
        onDeviceReadyToUse = { device -> onDeviceReadyToUse(device) },
        onDeviceDetached = { device ->
            device?.let {
                connectedUsbDeviceStore.remove(device.compositeKey())
            }
        },
        onDevicePermissionDenied = {}
    )

    private val connectedUsbDeviceStore = mutableMapOf<String, KioUsbAdapter>()

    private val rtScannerSerialAdapter = RTScannerSerialAdapter(
        context = context,
        onEvent = onScannerEvent,
    )

    private val fyndLedSerialAdapter = FyndLedSerialAdapter(
        context = context,
        onEvent = onLedEvent,
    )

    fun init() {
        kioUsbDeviceManager.init()
        rtScannerSerialAdapter.connect()
        fyndLedSerialAdapter.connect()
    }

    fun deInit() {
        for (adapter in connectedUsbDeviceStore.values) {
            adapter.disconnect()
        }

        connectedUsbDeviceStore.clear()
        kioUsbDeviceManager.deInit()
    }

    fun addAdapter(adapter: KioUsbAdapter) {
        adapters.add(adapter)
    }

    fun print(bitmap: Bitmap) {
        val connectedPrinterAdapter = connectedUsbDeviceStore.values.find { it is KioPrinterAdapter }
        if (connectedPrinterAdapter == null) {
            Logger.e("Cannot print as adapter is not connected.")
            onPrinterEvent(PrinterEvent.Error("Printer is not connected!"))
            return
        }

        (connectedPrinterAdapter as KioPrinterAdapter).apply {
            try {
                print(bitmap)
            } catch (e: Exception) {
                Logger.e("Error while printing", e)
                onPrinterEvent(
                    PrinterEvent.Error(
                        reason = "Unexpected error during print operation",
                        exception = e
                    )
                )
            }
        }
    }

    fun toggleLight(light: DeviceLight) {
        if (fyndLedSerialAdapter.isConnected) {
            when (light) {
                DeviceLight.Green -> fyndLedSerialAdapter.turnOnGreenLight()
                DeviceLight.Red -> fyndLedSerialAdapter.turnOnRedLight()
                DeviceLight.Off -> fyndLedSerialAdapter.turnOffLight()
            }
            return
        }

        val connectedLEDAdapter = connectedUsbDeviceStore.values.find { it is KioLEDAdapter }
        if (connectedLEDAdapter == null) {
            Logger.e("Cannot toggle LED as adapter is not connected.")
            return
        }

        (connectedLEDAdapter as KioLEDAdapter).apply {
            when (light) {
                DeviceLight.Green -> turnOnGreenLight()
                DeviceLight.Red -> turnOnRedLight()
                DeviceLight.Off -> turnOffLight()
            }
        }
    }

    private fun onDeviceReadyToUse(device: UsbDevice) {
        val adapter: KioUsbAdapter? = getUsbAdapterUsingDevice(device)
        if (adapter == null) {
            val deviceInfo = device.getPrintingDetails()
            Logger.e("""
                Cannot find any adapter for following device:
                $deviceInfo
            """.trimIndent())
            return
        }

        Logger.d("""
            Connecting to ${adapter.javaClass.simpleName} for device
            ${device.getPrintingDetails()}
        """.trimIndent())
        adapter.connect(device)
        connectedUsbDeviceStore.put(device.compositeKey(), adapter)
    }

    private fun getUsbAdapterUsingDevice(device: UsbDevice): KioUsbAdapter? {
        return adapters.find { it.canUseDevice(device) }
    }
}
