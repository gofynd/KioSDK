package com.fynd.swiftSdk.hardware.led.fynd

import android.content.Context
import com.android.jws.JwsSerialPort
import com.fynd.swiftSdk.core.led.LEDEvent
import com.jws.thirdlibrary.CxManager
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

class FyndLedSerialAdapter(
    private val context: Context,
    private val onEvent: (LEDEvent) -> Unit
) {
    companion object {
        private const val SERIAL_PORT_NUMBER = "/dev/ttyS4"
        private const val BAUD_RATE = 115200
    }

    private val cxManager: CxManager by lazy { CxManager.create(context) }
    private var serialPort: JwsSerialPort? = null

    private var outputStream: OutputStream? = null
    private var inputStream: InputStream? = null

    var isConnected: Boolean = false
        private set

    fun connect() {
        try {
            if (serialPort != null) {
                serialPort?.close()
                serialPort = null
            }

            serialPort = cxManager.jwsOpenSerialPort(SERIAL_PORT_NUMBER, BAUD_RATE)

            if (serialPort == null) {
                onEvent(LEDEvent.Error(reason = "Error opening serial port for LED"))
                return
            }

            outputStream = serialPort?.outputStream
            inputStream = serialPort?.inputStream

            isConnected = true
            turnOffLight()
        } catch (e: Exception) {
            e.printStackTrace()
            onEvent(LEDEvent.Error(reason = "Error connecting LED on serial port", exception = e))
            isConnected = false
        }
    }

    private fun writeSerialPort(command: String): Boolean {
        var result = true
        val mBuffer: ByteArray = command.toByteArray()
        try {
            if (outputStream != null) {
                outputStream?.write(mBuffer)
            } else {
                result = false
            }
        } catch (e: IOException) {
            e.printStackTrace()
            result = false
        }
        return result
    }

    private fun readSerialPort(): String? {
        var str: String? = null
        var size: Int?
        try {
            if (inputStream == null) return null
            val buffer = ByteArray(1024)
            size = inputStream?.read(buffer)
            if (size != null && size > 0) {
                str = String(buffer, 0, size)
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
            return null
        }
        return str
    }

    fun setLightColor(red: Int, green: Int, blue: Int) {
        val r = red.coerceIn(0, 255)
        val g = green.coerceIn(0, 255)
        val b = blue.coerceIn(0, 255)

        val command = "{C004${r.toString().padStart(3, '0')}${g.toString().padStart(3, '0')}${b.toString().padStart(3, '0')}000184}"
        writeSerialPort(command)
    }

    fun turnOnGreenLight() {
        writeSerialPort("{C004000255000000184}")
    }

    fun turnOnRedLight() {
        writeSerialPort("{C004255000000000184}")
    }

    fun turnOffLight() {
        writeSerialPort("{C004000000000000071}")
    }

}
