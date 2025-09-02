package com.fynd.swiftSdk.hardware

import android.content.Context
import android.graphics.Bitmap
import android.hardware.usb.UsbDevice
import androidx.lifecycle.LifecycleOwner
import com.fynd.swiftSdk.core.led.SwiftLEDAdapter
import com.fynd.swiftSdk.core.utils.Logger
import com.fynd.swiftSdk.core.printer.SwiftPrinterAdapter
import com.fynd.swiftSdk.core.usb.SwiftUsbAdapter
import com.fynd.swiftSdk.core.usb.SwiftUsbDeviceManager
import com.fynd.swiftSdk.core.utils.compositeKey
import com.fynd.swiftSdk.core.utils.getPrintingDetails
import com.fynd.swiftSdk.hardware.printer.fynd.FyndPrinterAdapter
import com.fynd.swiftSdk.hardware.scanner.fynd.FyndScannerAdapter
import com.fynd.swiftSdk.core.led.DeviceLight
import com.fynd.swiftSdk.core.led.LEDEvent
import com.fynd.swiftSdk.core.printer.PrinterEvent
import com.fynd.swiftSdk.core.scanner.ScannerEvent
import com.fynd.swiftSdk.hardware.led.fynd.FyndLedAdapter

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
        ),
        FyndScannerAdapter(
            context = context,
            onEvent = onScannerEvent
        ),
        FyndLedAdapter(
            context = context,
            onEvent = onLedEvent
        )
    )

    private val swiftDeviceManager = SwiftUsbDeviceManager(
        context = context,
        onDeviceReadyToUse = { device -> onDeviceReadyToUse(device) },
        onDeviceDetached = { device ->
            device?.let {
                connectedDeviceStore.remove(device.compositeKey())
            }
        },
        onDevicePermissionDenied = {}
    )

    private val connectedDeviceStore = mutableMapOf<String, SwiftUsbAdapter>()

    fun init() {
        swiftDeviceManager.init()
    }

    fun deInit() {
        for (adapter in connectedDeviceStore.values) {
            adapter.disconnect()
        }

        connectedDeviceStore.clear()
        swiftDeviceManager.deInit()
    }

    fun addAdapter(adapter: SwiftUsbAdapter) {
        adapters.add(adapter)
    }

    fun print(bitmap: Bitmap) {
        val connectedPrinterAdapter = connectedDeviceStore.values.find { it is SwiftPrinterAdapter }
        if (connectedPrinterAdapter == null) {
            Logger.e("Cannot print as adapter is not connected.")
            return
        }

        (connectedPrinterAdapter as SwiftPrinterAdapter).apply {
            try {
                print(bitmap)
            } catch (e: Exception) {
                Logger.e("Error while printing", e)
                onPrinterEvent(PrinterEvent.Error(
                    reason = "Unexpected error during print operation",
                    exception = e
                ))
            }
        }
    }

    fun toggleLight(light: DeviceLight) {
        val connectedLEDAdapter = connectedDeviceStore.values.find { it is SwiftLEDAdapter }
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
        connectedDeviceStore.put(device.compositeKey(), adapter)
    }

    private fun getUsbAdapterUsingDevice(device: UsbDevice): SwiftUsbAdapter? {
        return adapters.find { it.canUseDevice(device) }
    }
}
