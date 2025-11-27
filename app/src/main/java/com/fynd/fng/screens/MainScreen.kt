package com.fynd.fng.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.fynd.fng.KioSdkUiState
import com.fynd.fng.R
import com.fynd.fng.screens.Screen.*
import com.fynd.kiosdk.hardware.KioHardwareManager

enum class Screen(val title: String) {
    DASHBOARD("Dashboard"),
    PRINTER("Printer"),
    SCANNER("Scanner"),
    LED("LED Control"),
    LOGS("Event Logs"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    uiState: KioSdkUiState,
    hardwareManager: KioHardwareManager,
    onPrintTest: () -> Unit,
    onClearScanData: () -> Unit,
    onClearLogs: () -> Unit,
) {
    var selectedScreen by remember { mutableStateOf(Screen.DASHBOARD) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kio SDK Sample App") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            )
        },
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            when (screen) {
                                DASHBOARD -> Icon(painterResource(R.drawable.ic_dashboard), "")
                                PRINTER -> Icon(painterResource(R.drawable.ic_printer), "")
                                SCANNER -> Icon(painterResource(R.drawable.ic_scanner), "")
                                LED -> Icon(painterResource(R.drawable.ic_led), "")
                                LOGS -> Icon(painterResource(R.drawable.ic_logs), "")
                            }
                        },
                        label = { Text(screen.title) },
                        selected = selectedScreen == screen,
                        onClick = { selectedScreen = screen }
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedScreen) {
                Screen.DASHBOARD -> DashboardScreen(uiState = uiState)
                Screen.PRINTER -> PrinterScreen(
                    isPrinterConnected = uiState.deviceStatus.isPrinterConnected,
                    isPrinting = uiState.isPrinting,
                    onPrintTest = onPrintTest
                )
                Screen.SCANNER -> ScannerScreen(
                    isScannerConnected = uiState.deviceStatus.isScannerConnected,
                    lastScanData = uiState.lastScanData,
                    onClearScanData = onClearScanData
                )
                Screen.LED -> LedScreen(
                    isLedConnected = uiState.deviceStatus.isLedConnected,
                    hardwareManager = hardwareManager
                )
                Screen.LOGS -> EventLogsScreen(
                    eventLogs = uiState.eventLogs,
                    onClearLogs = onClearLogs
                )
            }
        }
    }
}

