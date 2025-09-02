package com.fynd.swiftSdk.core.usb.permission

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build

typealias OnUsbPermissionGranted = (UsbDevice) -> Unit
typealias OnUsbPermissionDenied = (UsbDevice) -> Unit

class UsbDevicePermissionService(
    private val context: Context,
) {
    private val actionUsbPermission = "${context.applicationInfo.packageName}.USB_PERMISSION"
    private val usbManager by lazy { context.getSystemService(Context.USB_SERVICE) as UsbManager }

    private var isReceiverRegistered = false

    private var onUsbPermissionGranted: (OnUsbPermissionGranted)? = null
    private var onUsbPermissionDenied: (OnUsbPermissionDenied)? = null

    private val usbPermissionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == actionUsbPermission) {
                // Extract the USB device from the intent
                val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(UsbManager.EXTRA_DEVICE) as? UsbDevice
                }
                
                device?.let {
                    if (usbManager.hasPermission(it)) {
                        onUsbPermissionGranted?.invoke(it)
                    } else {
                        onUsbPermissionDenied?.invoke(it)
                    }
                }
            }
        }
    }

    @SuppressLint("InlinedApi")
    fun registerReceiverForUsbPermission(
        onUsbPermissionGranted: OnUsbPermissionGranted,
        onUsbPermissionDenied: OnUsbPermissionDenied,
    ) {
        this.onUsbPermissionGranted = onUsbPermissionGranted
        this.onUsbPermissionDenied = onUsbPermissionDenied

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.registerReceiver(usbPermissionReceiver, IntentFilter(actionUsbPermission), Context.RECEIVER_EXPORTED)
            } else {
                context.registerReceiver(usbPermissionReceiver, IntentFilter(actionUsbPermission))
            }
            isReceiverRegistered = true
        } catch (e: Exception) {
            isReceiverRegistered = false
        }
    }

    fun unregisterReceiverForUsbPermission() {
        try {
            onUsbPermissionGranted = null
            onUsbPermissionDenied = null
            context.unregisterReceiver(usbPermissionReceiver)
            isReceiverRegistered = false
        } catch (e: Exception) {
            isReceiverRegistered = false
        }
    }



    @SuppressLint("MutableImplicitPendingIntent")
    fun requestPermissionToUseDevice(device: UsbDevice) {
        if (!isReceiverRegistered) {
            return
        }

        val intent = Intent(actionUsbPermission)
        // Use unique request code based on device identifiers to avoid conflicts
        val requestCode = device.vendorId * 1000 + device.productId
        
        val pendingIntent = try {
            if (Build.VERSION.SDK_INT >= 34) {
                PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
                )
            } else {
                PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_MUTABLE)
            }
        } catch (e: Exception) {
            return
        }

        if (!usbManager.hasPermission(device)) {
            try {
                usbManager.requestPermission(device, pendingIntent)
            } catch (e: Exception) {
                // Handle error silently
            }
        } else {
            onUsbPermissionGranted?.invoke(device)
        }
    }
} 