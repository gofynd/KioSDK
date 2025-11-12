package com.fynd.fng

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import com.fynd.fng.ui.theme.FnGTheme
import com.fynd.kiosdk.core.led.LEDEvent
import com.fynd.kiosdk.core.printer.PrinterEvent
import com.fynd.kiosdk.core.scanner.ScannerEvent
import com.fynd.kiosdk.hardware.KioHardwareManager

@SuppressLint("JavascriptInterface")
open class MainActivity : ComponentActivity() {

    private lateinit var kioHardwareManager: KioHardwareManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        kioHardwareManager = KioHardwareManager(
            context = this,
            lifecycleOwner = this,
            onPrinterEvent = { event ->
                when (event) {
                    PrinterEvent.DeviceConnected -> {}
                    PrinterEvent.DeviceDetached -> {}
                    PrinterEvent.DeviceDisconnected -> {}
                    is PrinterEvent.Error -> {}
                }
            },
            onScannerEvent = { event ->
                when (event) {
                    ScannerEvent.DeviceConnected -> {}
                    ScannerEvent.DeviceDetached -> {}
                    ScannerEvent.DeviceDisconnected -> {}
                    is ScannerEvent.Error -> {}
                    is ScannerEvent.ScanData -> {}
                }
            },
            onLedEvent = { event ->
                when (event) {
                    LEDEvent.DeviceConnected -> {}
                    LEDEvent.DeviceDetached -> {}
                    LEDEvent.DeviceDisconnected -> {}
                    is LEDEvent.Error -> {}
                }
            }
        )

        kioHardwareManager.init()

        WindowCompat.setDecorFitsSystemWindows(window, true)

        /**
         *
         * This is the only method which is asking multiple permission LED,Printer and Scanner
         *
         */

        setContent {
            FnGTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Kio SDK Sample App",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Black,
                    )
                }
            }
        }

        // kioHardwareManager.print()
    }

    override fun onDestroy() {
        super.onDestroy()
        kioHardwareManager.deInit()
    }
}