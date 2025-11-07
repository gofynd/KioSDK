package com.fynd.swiftSdk.hardware

import android.content.Context
import android.graphics.Bitmap
import android.hardware.usb.UsbDevice
import androidx.lifecycle.LifecycleOwner
import com.fynd.swiftSdk.core.led.DeviceLight
import com.fynd.swiftSdk.core.led.LEDEvent
import com.fynd.swiftSdk.core.led.SwiftLEDAdapter
import com.fynd.swiftSdk.core.printer.PrinterEvent
import com.fynd.swiftSdk.core.printer.SwiftPrinterAdapter
import com.fynd.swiftSdk.core.scanner.ScannerEvent
import com.fynd.swiftSdk.core.usb.SwiftUsbAdapter
import com.fynd.swiftSdk.core.usb.SwiftUsbDeviceManager
import com.fynd.swiftSdk.core.utils.Logger
import com.fynd.swiftSdk.core.utils.compositeKey
import com.fynd.swiftSdk.core.utils.getPrintingDetails
import com.fynd.swiftSdk.hardware.led.fynd.FyndLedSerialAdapter
import com.fynd.swiftSdk.hardware.printer.fynd.FyndPrinterAdapter
import com.fynd.swiftSdk.hardware.scanner.rt.RTScannerSerialAdapter

class SwiftHardwareManager(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner? = null,
    private val onPrinterEvent: (PrinterEvent) -> Unit,
    private val onScannerEvent: (ScannerEvent) -> Unit,
    private val onLedEvent: (LEDEvent) -> Unit,
) {

    private val adapters: MutableList<SwiftUsbAdapter> = mutableListOf(
        FyndPrinterAdapter(
            context = context,
            onEvent = onPrinterEvent
        )/*,
        FyndScannerAdapter(
            context = context,
            onEvent = onScannerEvent
        ),*/
    )

    private val swiftUsbDeviceManager = SwiftUsbDeviceManager(
        context = context,
        onDeviceReadyToUse = { device -> onDeviceReadyToUse(device) },
        onDeviceDetached = { device ->
            device?.let {
                connectedUsbDeviceStore.remove(device.compositeKey())
            }
        },
        onDevicePermissionDenied = {}
    )

    private val connectedUsbDeviceStore = mutableMapOf<String, SwiftUsbAdapter>()

    private val rtScannerSerialAdapter = RTScannerSerialAdapter(
        context = context,
        onEvent = onScannerEvent,
    )

    private val fyndLedSerialAdapter = FyndLedSerialAdapter(
        context = context,
        onEvent = onLedEvent,
    )

    fun init() {
        swiftUsbDeviceManager.init()
        rtScannerSerialAdapter.connect()
        fyndLedSerialAdapter.connect()
    }

    fun deInit() {
        for (adapter in connectedUsbDeviceStore.values) {
            adapter.disconnect()
        }

        connectedUsbDeviceStore.clear()
        swiftUsbDeviceManager.deInit()
    }

    fun addAdapter(adapter: SwiftUsbAdapter) {
        adapters.add(adapter)
    }

    fun print(bitmap: Bitmap) {
        val connectedPrinterAdapter = connectedUsbDeviceStore.values.find { it is SwiftPrinterAdapter }
        if (connectedPrinterAdapter == null) {
            Logger.e("Cannot print as adapter is not connected.")
            onPrinterEvent(PrinterEvent.Error("Printer is not connected!"))
            return
        }

        (connectedPrinterAdapter as SwiftPrinterAdapter).apply {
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

        val connectedLEDAdapter = connectedUsbDeviceStore.values.find { it is SwiftLEDAdapter }
        if (connectedLEDAdapter == null) {
            Logger.e("Cannot toggle LED as adapter is not connected.")
            return
        }

        (connectedLEDAdapter as SwiftLEDAdapter).apply {
            when (light) {
                DeviceLight.Green -> turnOnGreenLight()
                DeviceLight.Red -> turnOnRedLight()
                DeviceLight.Off -> turnOffLight()
            }
        }
    }

    private fun onDeviceReadyToUse(device: UsbDevice) {
        val adapter: SwiftUsbAdapter? = getUsbAdapterUsingDevice(device)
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

    private fun getUsbAdapterUsingDevice(device: UsbDevice): SwiftUsbAdapter? {
        return adapters.find { it.canUseDevice(device) }
    }
}
