package com.fynd.swiftSdk.core.utils

import android.util.Log

object Logger {
    fun d(message: String, tag: String = "DEBUG_SWIFT") {
        Log.d(tag, message)
    }

    fun e(message: String, e: Throwable? = null, tag: String = "DEBUG_SWIFT") {
        Log.e(tag, message, e)
    }
}