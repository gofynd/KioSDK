package com.fynd.fng

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import com.fynd.fng.screens.MainScreen
import com.fynd.fng.ui.theme.FnGTheme
import com.fynd.fng.utils.BitmapUtils
import com.fynd.kiosdk.hardware.KioHardwareManager

@SuppressLint("JavascriptInterface")
open class MainActivity : ComponentActivity() {

    private lateinit var kioHardwareManager: KioHardwareManager
    private val viewModel: KioSdkViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize KioHardwareManager with event callbacks
        kioHardwareManager = KioHardwareManager(
            context = this,
            lifecycleOwner = this,
            onPrinterEvent = { event ->
                viewModel.handlePrinterEvent(event)
            },
            onScannerEvent = { event ->
                viewModel.handleScannerEvent(event)
            },
            onLedEvent = { event ->
                viewModel.handleLedEvent(event)
            }
        )

        // Initialize hardware with error handling
        // This allows the app to run on devices without kiosk hardware
        try {
            kioHardwareManager.init()
            viewModel.logMessage("Hardware initialization started")
        } catch (e: Exception) {
            viewModel.logError("Hardware initialization failed: ${e.message}")
            viewModel.logMessage("App running in demo mode - hardware features unavailable")
            // App will continue to run in demo mode
        }

        WindowCompat.setDecorFitsSystemWindows(window, true)

        setContent {
            FnGTheme {
                val uiState by viewModel.uiState.collectAsState()
                
                MainScreen(
                    uiState = uiState,
                    hardwareManager = kioHardwareManager,
                    onPrintTest = {
                        viewModel.setPrinting(true)
                        try {
                            val bitmap = BitmapUtils.createTestReceiptBitmap()
                            kioHardwareManager.print(bitmap)
                        } catch (e: Exception) {
                            viewModel.setPrinting(false)
                        }
                    },
                    onClearScanData = {
                        viewModel.clearScanData()
                    },
                    onClearLogs = {
                        viewModel.clearEventLogs()
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            kioHardwareManager.deInit()
        } catch (e: Exception) {
            // Silently handle deInit errors
        }
    }
}