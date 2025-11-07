# Fynd Swift SDK

An Android SDK for integrating and managing hardware peripherals (printers, scanners, and LED devices) for Fynd Swift kiosk systems. This SDK provides a unified interface for communication with USB and serial-connected hardware devices commonly used in retail and self-checkout applications.

## Overview

The Fynd Swift SDK simplifies hardware integration by providing:
- **Printer Management**: Support for thermal receipt printers via USB
- **Scanner Integration**: Barcode/QR code scanning via serial port
- **LED Control**: RGB LED indicator control via serial communication
- **USB Device Management**: Automatic device detection, permission handling, and connection management
- **Event-Driven Architecture**: Callback-based event handling for device states and operations

## Features

- ✅ Unified hardware management through `SwiftHardwareManager`
- ✅ USB device automatic detection and permission handling
- ✅ Support for Fynd thermal printers (CSN Printer SDK)
- ✅ RT Scanner integration for barcode scanning
- ✅ RGB LED control for visual feedback
- ✅ Extensible adapter pattern for adding custom hardware
- ✅ Lifecycle-aware initialization and cleanup
- ✅ Comprehensive error handling and event callbacks

## Requirements

- **Minimum SDK**: Android 24 (Android 7.0)
- **Compile SDK**: Android 35
- **Kotlin**: 1.9.0+
- **Java**: 11

## Installation

### 1. Add the SDK to Your Project

#### Option A: As a Module (Recommended for Development)

Clone the repository and include the SDK module in your project:

```kotlin
// settings.gradle.kts
include(":swiftSdk")
```

Add the dependency in your app's `build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":swiftSdk"))
}
```

#### Option B: As a Library (AAR)

Build the SDK as an AAR file and include it in your project:

```bash
./gradlew :swiftSdk:assembleRelease
```

The AAR will be generated in `swiftSdk/build/outputs/aar/`. Add it to your `libs` folder and include:

```kotlin
dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.aar"))))
}
```

### 2. Configure Repositories

Ensure your `settings.gradle.kts` includes the required repositories:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://zebratech.jfrog.io/artifactory/EMDK-Android/") }
        maven { url = uri("https://jitpack.io") }
    }
}
```

### 3. Add Required Permissions

Add the following permissions to your `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.USB_PERMISSION" />
<uses-permission android:name="android.permission.INTERNET" />

<uses-feature android:name="android.hardware.usb.host" />
```

## Quick Start

### Basic Setup

```kotlin
import com.fynd.swiftSdk.hardware.SwiftHardwareManager
import com.fynd.swiftSdk.core.printer.PrinterEvent
import com.fynd.swiftSdk.core.scanner.ScannerEvent
import com.fynd.swiftSdk.core.led.LEDEvent
import com.fynd.swiftSdk.core.led.DeviceLight

class MainActivity : ComponentActivity() {
    private lateinit var swiftHardwareManager: SwiftHardwareManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize the hardware manager
        swiftHardwareManager = SwiftHardwareManager(
            context = this,
            lifecycleOwner = this,
            onPrinterEvent = { event -> handlePrinterEvent(event) },
            onScannerEvent = { event -> handleScannerEvent(event) },
            onLedEvent = { event -> handleLedEvent(event) }
        )

        // Initialize hardware connections
        swiftHardwareManager.init()
    }

    private fun handlePrinterEvent(event: PrinterEvent) {
        when (event) {
            PrinterEvent.DeviceConnected -> {
                // Printer connected successfully
            }
            PrinterEvent.DeviceDisconnected -> {
                // Printer disconnected
            }
            is PrinterEvent.Error -> {
                // Handle printer error
                Log.e("Printer", "Error: ${event.reason}", event.exception)
            }
            else -> {}
        }
    }

    private fun handleScannerEvent(event: ScannerEvent) {
        when (event) {
            is ScannerEvent.ScanData -> {
                // Handle scanned data
                val barcode = event.data
                Log.d("Scanner", "Scanned: $barcode")
            }
            ScannerEvent.DeviceConnected -> {
                // Scanner connected
            }
            is ScannerEvent.Error -> {
                // Handle scanner error
                Log.e("Scanner", "Error: ${event.reason}")
            }
            else -> {}
        }
    }

    private fun handleLedEvent(event: LEDEvent) {
        when (event) {
            LEDEvent.DeviceConnected -> {
                // LED device connected
            }
            is LEDEvent.Error -> {
                // Handle LED error
                Log.e("LED", "Error: ${event.reason}")
            }
            else -> {}
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        swiftHardwareManager.deInit()
    }
}
```

## Usage Examples

### Printing a Receipt

```kotlin
import android.graphics.Bitmap

// Create or load your receipt bitmap
val receiptBitmap: Bitmap = createReceiptBitmap()

// Print the receipt
swiftHardwareManager.print(receiptBitmap)
```

### Controlling LED Indicators

```kotlin
// Turn on green light (success indicator)
swiftHardwareManager.toggleLight(DeviceLight.Green)

// Turn on red light (error indicator)
swiftHardwareManager.toggleLight(DeviceLight.Red)

// Turn off the light
swiftHardwareManager.toggleLight(DeviceLight.Off)
```

### Handling Scanner Data

Scanner data is automatically received through the `onScannerEvent` callback when a barcode is scanned. The RT Scanner operates continuously once initialized.

## Architecture

### Core Components

#### SwiftHardwareManager
The main entry point for hardware management. Handles:
- Device initialization and lifecycle
- USB device detection and permissions
- Event routing to callbacks
- Adapter management

#### Adapters
Hardware-specific implementations:
- **SwiftPrinterAdapter**: Abstract base for printer implementations
- **SwiftScannerAdapter**: Abstract base for scanner implementations
- **SwiftLEDAdapter**: Abstract base for LED implementations
- **SwiftUsbAdapter**: Interface for USB device adapters

#### Hardware Implementations
- **FyndPrinterAdapter**: CSN thermal printer implementation
- **RTScannerSerialAdapter**: RT scanner serial port implementation
- **FyndLedSerialAdapter**: LED control via serial port

#### Events
Type-safe sealed interfaces for device events:
- **PrinterEvent**: DeviceConnected, DeviceDisconnected, DeviceDetached, Error
- **ScannerEvent**: DeviceConnected, DeviceDisconnected, DeviceDetached, Error, ScanData
- **LEDEvent**: DeviceConnected, DeviceDisconnected, DeviceDetached, Error

### USB Management

The SDK includes sophisticated USB device management:
- **SwiftUsbDeviceManager**: Handles USB device lifecycle
- **UsbDevicePermissionService**: Manages permission requests
- **UsbDeviceConnectionService**: Handles device connections
- **UsbPermissionQueue**: Queues and processes permission requests

## Supported Hardware

### Printers
- **CSN Thermal Printers**
  - Vendor ID: 4070 (0xFE6)
  - Product ID: 33054 (0x811E)
  - Features: Thermal printing, beep, half-cut, cash drawer kick

### Scanners
- **RT Scanner (Serial)**
  - Port: `/dev/ttyS9`
  - Type: Serial barcode scanner
  - Supports ISO-8859-1 encoding

### LED Devices
- **Fynd LED Controller (Serial)**
  - Port: `/dev/ttyS4`
  - Baud Rate: 115200
  - Features: RGB color control

## Extending the SDK

### Adding a Custom Adapter

To add support for a new hardware device:

1. **Create an Adapter Class**

```kotlin
class CustomPrinterAdapter(
    private val context: Context,
    override val onEvent: (PrinterEvent) -> Unit
) : SwiftPrinterAdapter(onEvent) {
    
    override fun canUseDevice(device: UsbDevice): Boolean {
        // Return true if this adapter can handle the device
        return device.vendorId == YOUR_VENDOR_ID && 
               device.productId == YOUR_PRODUCT_ID
    }
    
    override fun connect(device: UsbDevice) {
        // Implement connection logic
    }
    
    override fun disconnect() {
        // Implement disconnection logic
    }
    
    override fun print(bitmap: Bitmap) {
        // Implement printing logic
    }
}
```

2. **Register the Adapter**

```kotlin
val customAdapter = CustomPrinterAdapter(context, onPrinterEvent)
swiftHardwareManager.addAdapter(customAdapter)
```

## Dependencies

The SDK uses the following libraries:

```kotlin
// USB Serial Communication
implementation("com.github.mik3y:usb-serial-for-android:3.9.0")

// Thermal Printing
implementation("com.github.nero002:ESCPOS-ThermalPrinter:3.4.0")

// Android Lifecycle
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")

// Included AAR Libraries
- barcode_scanner_library_v2.6.22.0-release.aar
- CSNPrinterSDK.jar
- fynd-kiosk-hardware-jws.aar
- PosLibUsb-debug_1.0.11.aar
- rtscanner-release.aar
- scan_pro.jar
- ScannerSDK-debug_2.2.2.aar
```

## Sample App

A sample application is included in the `app` module demonstrating:
- Basic SDK initialization
- Event handling
- UI integration with Jetpack Compose
- Hardware lifecycle management

To run the sample:

```bash
./gradlew :app:installDebug
```

## Building

### Debug Build

```bash
./gradlew assembleDebug
```

### Release Build

```bash
./gradlew assembleRelease
```

### Run Tests

```bash
./gradlew test
```

## Troubleshooting

### Printer Not Connecting
- Verify USB permissions are granted
- Check device vendor/product IDs match supported hardware
- Ensure no other app is using the printer

### Scanner Not Receiving Data
- Verify serial port path (`/dev/ttyS9`) is correct
- Check scanner is properly connected
- Ensure barcode service is running

### LED Not Responding
- Verify serial port path (`/dev/ttyS4`) is correct
- Check baud rate (115200) is supported
- Ensure proper serial permissions

### USB Permission Issues
- USB permissions are requested automatically
- Check AndroidManifest.xml includes USB permissions
- Verify USB host feature is declared

## Logging

The SDK uses a custom `Logger` utility for debugging. Enable logs by:

```kotlin
// In your Application class or MainActivity
Logger.setDebugMode(true)
```

## Version History

- **1.0.0** - Initial release
  - Printer support (CSN thermal printers)
  - Scanner support (RT serial scanners)
  - LED control (RGB serial LEDs)
  - USB device management
  - Event-driven architecture

## License

This project is proprietary software developed for Fynd. All rights reserved.

## Support

For issues, questions, or feature requests, please contact the Fynd development team.

## Contributing

This is a private SDK maintained by Fynd. For internal contributors:
1. Create a feature branch from `main`
2. Implement your changes with proper documentation
3. Add tests for new functionality
4. Submit a pull request for review
5. Ensure CI/CD checks pass

## Project Structure

```
fynd-swift-sdk/
├── app/                          # Sample application
│   └── src/main/
│       ├── java/com/fynd/fng/
│       │   └── MainActivity.kt   # Sample implementation
│       └── res/                  # App resources
├── swiftSdk/                     # Main SDK module
│   ├── libs/                     # Third-party AAR/JAR files
│   └── src/main/kotlin/com/fynd/swiftSdk/
│       ├── core/                 # Core SDK components
│       │   ├── led/             # LED abstractions
│       │   ├── printer/         # Printer abstractions
│       │   ├── scanner/         # Scanner abstractions
│       │   ├── usb/             # USB management
│       │   └── utils/           # Utility classes
│       └── hardware/            # Hardware implementations
│           ├── led/
│           │   └── fynd/        # Fynd LED adapter
│           ├── printer/
│           │   └── fynd/        # Fynd printer adapter
│           ├── scanner/
│           │   └── rt/          # RT scanner adapter
│           └── SwiftHardwareManager.kt
├── gradle/                       # Gradle configuration
├── build.gradle.kts             # Root build script
├── settings.gradle.kts          # Project settings
└── README.md                    # This file
```

## API Documentation

For detailed API documentation, run:

```bash
./gradlew dokkaHtml
```

Documentation will be generated in `swiftSdk/build/dokka/html/`.

---

**Built with ❤️ by the Fynd Team**
