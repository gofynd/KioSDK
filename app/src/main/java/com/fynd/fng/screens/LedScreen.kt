package com.fynd.fng.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fynd.fng.R
import com.fynd.kiosdk.core.led.DeviceLight
import com.fynd.kiosdk.hardware.KioHardwareManager

@Composable
fun LedScreen(
    isLedConnected: Boolean,
    hardwareManager: KioHardwareManager
) {
    var currentLight by remember { mutableStateOf<DeviceLight>(DeviceLight.Off) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            text = "LED Control",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        // Status Card
        StatusCard(
            isConnected = isLedConnected,
            deviceName = "LED"
        )

        // Current State Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = when (currentLight) {
                    DeviceLight.Green -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                    DeviceLight.Red -> Color(0xFFFF5252).copy(alpha = 0.2f)
                    DeviceLight.Off -> MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painterResource(R.drawable.ic_led),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = when (currentLight) {
                            DeviceLight.Green -> Color(0xFF4CAF50)
                            DeviceLight.Red -> Color(0xFFFF5252)
                            DeviceLight.Off -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Current State",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = when (currentLight) {
                            DeviceLight.Green -> "Green Light"
                            DeviceLight.Red -> "Red Light"
                            DeviceLight.Off -> "Off"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Control Buttons
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Light Controls",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                // Green Light Button
                Button(
                    onClick = {
                        currentLight = DeviceLight.Green
                        hardwareManager.setLightColor(DeviceLight.Green)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    ),
                    enabled = isLedConnected
                ) {
                    Icon(painterResource(R.drawable.ic_led), contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Turn On Green Light")
                }

                // Red Light Button
                Button(
                    onClick = {
                        currentLight = DeviceLight.Red
                        hardwareManager.setLightColor(DeviceLight.Red)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF5252)
                    ),
                    enabled = isLedConnected
                ) {
                    Icon(painterResource(R.drawable.ic_led), contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Turn On Red Light")
                }

                // Turn Off Button
                OutlinedButton(
                    onClick = {
                        currentLight = DeviceLight.Off
                        hardwareManager.setLightColor(DeviceLight.Off)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = isLedConnected
                ) {
                    Icon(Icons.Default.Clear, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Turn Off Light")
                }
            }
        }

        // Code Example
        CodeExampleCard(
            title = "Usage Example",
            code = """
// Toggle LED lights
hardwareManager.toggleLight(DeviceLight.Green)
hardwareManager.toggleLight(DeviceLight.Red)
hardwareManager.toggleLight(DeviceLight.Off)

// Handle LED events
onLedEvent = { event ->
    when (event) {
        is LEDEvent.DeviceConnected -> {
            // LED connected
        }
        is LEDEvent.Error -> {
            // Handle error
        }
    }
}
            """.trimIndent()
        )
    }
}

