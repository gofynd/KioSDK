package com.fynd.kiosdk.core.utils

import android.util.Log

object Logger {
    private var isDebugEnabled = true

    fun setDebugMode(mode: Boolean) {
        isDebugEnabled = mode
    }

    fun d(message: String, tag: String = "DEBUG_KIO") {
        if (isDebugEnabled) {
            Log.d(tag, message)
        }
    }

    fun e(message: String, e: Throwable? = null, tag: String = "DEBUG_KIO") {
        if (isDebugEnabled) {
            Log.e(tag, message, e)
        }
    }
}