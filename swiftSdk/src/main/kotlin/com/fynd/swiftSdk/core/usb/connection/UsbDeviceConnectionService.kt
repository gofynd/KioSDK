package com.fynd.swiftSdk.core.usb.connection

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.os.Parcelable

typealias OnUsbDeviceAttached = (UsbDevice) -> Unit
typealias OnUsbDeviceDetached = (UsbDevice?) -> Unit

class UsbDeviceConnectionService(
    private val context: Context,
) {
    private var onUsbDeviceAttached: OnUsbDeviceAttached? = null
    private var onUsbDeviceDetached: OnUsbDeviceDetached? = null

    private val usbConnectionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == UsbManager.ACTION_USB_DEVICE_ATTACHED) {
                val attachedDevice: UsbDevice =
                    intent.extras?.parcelable(UsbManager.EXTRA_DEVICE) ?: return
                onUsbDeviceAttached?.invoke(attachedDevice)
            } else if (intent.action == UsbManager.ACTION_USB_DEVICE_DETACHED) {
                val removedDevice: UsbDevice? =
                    intent.extras?.parcelable(UsbManager.EXTRA_DEVICE)
                onUsbDeviceDetached?.invoke(removedDevice)
            }
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag", "InlinedApi")
    fun registerUsbConnectionReceiver(
        onUsbDeviceAttached: OnUsbDeviceAttached,
        onUsbDeviceDetached: OnUsbDeviceDetached,
    ) {
        this.onUsbDeviceAttached = onUsbDeviceAttached
        this.onUsbDeviceDetached = onUsbDeviceDetached

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.registerReceiver(
                usbConnectionReceiver,
                getUsbReceiverIntentFilter(),
                Context.RECEIVER_EXPORTED
            )
        } else {
            context.registerReceiver(
                usbConnectionReceiver,
                getUsbReceiverIntentFilter()
            )
        }
    }

    fun unregisterUsbConnectionReceiver() {
        try {
            onUsbDeviceAttached = null
            onUsbDeviceDetached = null
            context.unregisterReceiver(usbConnectionReceiver)
        } catch (e: Exception) {
            // Receiver may not be registered
        }
    }

    private fun getUsbReceiverIntentFilter(): IntentFilter {
        return IntentFilter(UsbManager.ACTION_USB_DEVICE_ATTACHED).apply {
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
    }

    private inline fun <reified T : Parcelable> Bundle.parcelable(key: String): T? = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> getParcelable(key, T::class.java)
        else -> @Suppress("DEPRECATION") getParcelable(key) as? T
    }
} 