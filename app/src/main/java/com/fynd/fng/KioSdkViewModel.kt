package com.fynd.fng

import androidx.lifecycle.ViewModel
import com.fynd.kiosdk.core.led.LEDEvent
import com.fynd.kiosdk.core.printer.PrinterEvent
import com.fynd.kiosdk.core.scanner.ScannerEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DeviceStatus(
    val isPrinterConnected: Boolean = false,
    val isScannerConnected: Boolean = false,
    val isLedConnected: Boolean = false,
)

data class EventLog(
    val timestamp: String,
    val type: String,
    val message: String,
)

data class KioSdkUiState(
    val deviceStatus: DeviceStatus = DeviceStatus(),
    val lastScanData: String? = null,
    val eventLogs: List<EventLog> = emptyList(),
    val isPrinting: Boolean = false,
)

class KioSdkViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(KioSdkUiState())
    val uiState: StateFlow<KioSdkUiState> = _uiState.asStateFlow()

    private val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    fun handlePrinterEvent(event: PrinterEvent) {
        val log = when (event) {
            PrinterEvent.DeviceConnected -> {
                _uiState.update { it.copy(deviceStatus = it.deviceStatus.copy(isPrinterConnected = true)) }
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "Printer",
                    message = "✓ Printer connected"
                )
            }
            PrinterEvent.DeviceDisconnected -> {
                _uiState.update { 
                    it.copy(
                        deviceStatus = it.deviceStatus.copy(isPrinterConnected = false),
                        isPrinting = false
                    )
                }
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "Printer",
                    message = "✗ Printer disconnected"
                )
            }
            PrinterEvent.DeviceDetached -> {
                _uiState.update { 
                    it.copy(
                        deviceStatus = it.deviceStatus.copy(isPrinterConnected = false),
                        isPrinting = false
                    )
                }
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "Printer",
                    message = "⚠ Printer detached"
                )
            }
            is PrinterEvent.Error -> {
                _uiState.update { it.copy(isPrinting = false) }
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "Printer",
                    message = "⚠ Error: ${event.reason}"
                )
            }
        }
        addEventLog(log)
    }

    fun handleScannerEvent(event: ScannerEvent) {
        val log = when (event) {
            ScannerEvent.DeviceConnected -> {
                _uiState.update { it.copy(deviceStatus = it.deviceStatus.copy(isScannerConnected = true)) }
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "Scanner",
                    message = "✓ Scanner connected"
                )
            }
            ScannerEvent.DeviceDisconnected -> {
                _uiState.update { it.copy(deviceStatus = it.deviceStatus.copy(isScannerConnected = false)) }
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "Scanner",
                    message = "✗ Scanner disconnected"
                )
            }
            ScannerEvent.DeviceDetached -> {
                _uiState.update { it.copy(deviceStatus = it.deviceStatus.copy(isScannerConnected = false)) }
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "Scanner",
                    message = "⚠ Scanner detached"
                )
            }
            is ScannerEvent.Error -> {
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "Scanner",
                    message = "⚠ Error: ${event.reason}"
                )
            }
            is ScannerEvent.ScanData -> {
                _uiState.update { it.copy(lastScanData = event.data) }
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "Scanner",
                    message = "📊 Scanned: ${event.data}"
                )
            }
        }
        addEventLog(log)
    }

    fun handleLedEvent(event: LEDEvent) {
        val log = when (event) {
            LEDEvent.DeviceConnected -> {
                _uiState.update { it.copy(deviceStatus = it.deviceStatus.copy(isLedConnected = true)) }
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "LED",
                    message = "✓ LED connected"
                )
            }
            LEDEvent.DeviceDisconnected -> {
                _uiState.update { it.copy(deviceStatus = it.deviceStatus.copy(isLedConnected = false)) }
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "LED",
                    message = "✗ LED disconnected"
                )
            }
            LEDEvent.DeviceDetached -> {
                _uiState.update { it.copy(deviceStatus = it.deviceStatus.copy(isLedConnected = false)) }
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "LED",
                    message = "⚠ LED detached"
                )
            }
            is LEDEvent.Error -> {
                EventLog(
                    timestamp = dateFormat.format(Date()),
                    type = "LED",
                    message = "⚠ Error: ${event.reason}"
                )
            }
        }
        addEventLog(log)
    }

    fun setPrinting(isPrinting: Boolean) {
        _uiState.update { it.copy(isPrinting = isPrinting) }
    }

    fun clearScanData() {
        _uiState.update { it.copy(lastScanData = null) }
    }

    fun clearEventLogs() {
        _uiState.update { it.copy(eventLogs = emptyList()) }
    }

    private fun addEventLog(log: EventLog) {
        _uiState.update { 
            it.copy(eventLogs = (listOf(log) + it.eventLogs).take(100)) // Keep last 100 logs
        }
    }

    fun logMessage(message: String) {
        val log = EventLog(
            timestamp = dateFormat.format(Date()),
            type = "System",
            message = "ℹ️ $message"
        )
        addEventLog(log)
    }

    fun logError(message: String) {
        val log = EventLog(
            timestamp = dateFormat.format(Date()),
            type = "System",
            message = "❌ $message"
        )
        addEventLog(log)
    }
}

