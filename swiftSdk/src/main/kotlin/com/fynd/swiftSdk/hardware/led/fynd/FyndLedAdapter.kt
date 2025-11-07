package com.fynd.swiftSdk.hardware.led.fynd

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbManager
import com.fynd.swiftSdk.core.led.LEDEvent
import com.fynd.swiftSdk.core.led.SwiftLEDAdapter
import com.fynd.swiftSdk.core.utils.Logger
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.driver.UsbSerialProber

class FyndLedAdapter(
    private val context: Context,
    override val onEvent: (LEDEvent) -> Unit,
) : SwiftLEDAdapter(onEvent) {

    private val usbManager: UsbManager by lazy {
        context.getSystemService(Context.USB_SERVICE) as UsbManager
    }

    private var usbDeviceConnection: UsbDeviceConnection? = null

    override fun turnOnGreenLight() {
        showLight(0, 180, 0)
    }

    override fun turnOnRedLight() {
        showLight(180, 0, 0)
    }

    override fun turnOffLight() {
        showLight(0, 0, 0)
    }

    override fun canUseDevice(device: UsbDevice): Boolean {
        return true
    }

    override fun connect(device: UsbDevice) {
    }

    override fun disconnect() {
    }

    private fun showLight(red: Int, green: Int, blue: Int) {
        // Probe for available USB devices
        val availableDrivers = UsbSerialProber.getDefaultProber().findAllDrivers(usbManager)

        // If there are no available drivers
        if (availableDrivers.isEmpty()) {
            showLogcatMessage("No USB serial drivers found!")
            return
        }

        // Choose a driver
        val driver = availableDrivers[0]
        val usbDevice = driver.device

        // Open a connection to the driver and get the first serial port
        usbDeviceConnection = usbManager.openDevice(usbDevice)
        if (usbDeviceConnection == null) {
            showLogcatMessage("Failed to open device!")
            return
        }

        // Use the first available port
        val serialPort = driver.ports.first()
        try {
            // Open the serial port
            serialPort.open(usbDeviceConnection)
            // Set the communication parameters (e.g., baud rate, data bits, etc.)
            serialPort.setParameters(9600, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE)

            // Send data (e.g., RGB command)
            val rgbCommand = "${red},${green},${blue}\n"
            showLogcatMessage("Sending: $rgbCommand")
            serialPort.write(rgbCommand.toByteArray(), 1000)

            // Read response (if necessary)
            val buffer = ByteArray(64)
            val bytesRead = serialPort.read(buffer, 1000)
            val response = String(buffer, 0, bytesRead)
            showLogcatMessage("Response: $response")

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            serialPort.close()
            showLogcatMessage("Port closed.")
        }
    }

    private fun showLogcatMessage(message: String) {
        Logger.d(message)
    }
}