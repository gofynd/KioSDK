package com.fynd.swiftSdk.hardware.scanner.fynd

import android.content.Context
import android.hardware.usb.UsbDevice
import android.os.Handler
import android.os.Message
import android.util.Log
import com.fynd.swiftSdk.core.scanner.SwiftScannerAdapter
import com.fynd.swiftSdk.core.scanner.ScannerEvent
import com.tool.Scan
import com.tool.Scan.TsDataCallBack
import com.tool.Scan.TsStateCallBack

class FyndScannerAdapter(
    private val context: Context,
    override val onEvent: (ScannerEvent) -> Unit,
) : SwiftScannerAdapter(onEvent) {

    private lateinit var scanHandler: ScanHandler
    private lateinit var scan: Scan

    private val tsDataCallback: TsDataCallBack = TsDataCallBack { iNode, pParam, pbuf, uiBufLen ->
        val decode = ByteArray(uiBufLen) //数据域
        System.arraycopy(pbuf, 0, decode, 0, uiBufLen)
        val scannerData = String(decode)

        onEvent(ScannerEvent.ScanData(scannerData.trim()))
        ScanMsg(Scan.HANDLER_SCAN_DEC, iNode, 0, scannerData)
        0
    }

    private val tsStateCallback: TsStateCallBack = TsStateCallBack { iNode, pParam, ucState ->
        if (ucState.toInt() == 1) {
            // Device connected successfully
            Log.d("DEBUG_SCANNER", "Device Connected")
            scan.ts_scan_decode_start(iNode)
            scan.ts_scan_set_trigger_mode(iNode, 0x10.toByte(), 0.toByte())
            onEvent(ScannerEvent.DeviceConnected)
        } else {
            // Device disconnected
            Log.d("DEBUG_SCANNER", "Device Disconnected")
            onEvent(ScannerEvent.DeviceDisconnected)
        }
        0
    }


    override fun canUseDevice(device: UsbDevice): Boolean {
        // Scanner Name = TOT2D PRODUCT DEFHID+KBW
        return device.vendorId == 44953 && device.productId == 32772
    }

    override fun connect(device: UsbDevice) {
        try {
            scanHandler = ScanHandler()
            scan = Scan(context, scanHandler)
            scan.ts_scan_state_fun_register(null, tsStateCallback)
            scan.ts_scan_get_data_fun_register(null, tsDataCallback)
            scan.ts_scan_init()
        } catch (e: Exception) {
            Log.e("DEBUG_SCANNER", "Failed to connect scanner: ${e.message}")
            onEvent(ScannerEvent.Error(
                reason = "Failed to connect to scanner",
                exception = e
            ))
        }
    }

    override fun disconnect() {

    }

    private fun ScanMsg(mode: Int, type: Int, status: Int, value: Any) {
        val msg = Message()
        msg.what = mode
        msg.arg1 = type
        msg.arg2 = status
        msg.obj = value
        scanHandler.sendMessage(msg)
    }
}

class ScanHandler : Handler() {
    override fun handleMessage(msg: Message) {
        val deviceId = msg.arg1
        when (msg.what) {
            Scan.HANDLER_SCAN_STATUS -> {
                Log.d("DEBUG_SCANNER", "HANDLER_SCAN_STATUS")
            }
            Scan.HANDLER_SCAN_DEC -> {
                Log.d("DEBUG_SCANNER", "HANDLER_SCAN_DEC: ${msg.obj as String}")
            }
            Scan.HANDLER_SCAN_TEXT -> {
                Log.d("DEBUG_SCANNER", "HANDLER_SCAN_TEXT: ${msg.obj as String}")
            }
            Scan.HANDLER_SCAN_CLEAR -> {
                Log.d("DEBUG_SCANNER", "HANDLER_SCAN_CLEAR")
            }
            Scan.HANDLER_SCAN_VERSION_TEXT -> {
                Log.d("DEBUG_SCANNER", "HANDLER_SCAN_VERSION_TEXT: ${msg.obj as String}")
            }
        }
    }
}