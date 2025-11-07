package com.fynd.swiftSdk.core.led

sealed class DeviceLight {
    data object Red : DeviceLight()
    data object Green : DeviceLight()
    data object Off : DeviceLight()

    companion object {
        fun valueOf(status: String): DeviceLight {
            return when (status) {
                "red" -> Red
                "on", "green" -> Green
                else -> Off
            }
        }
    }

}