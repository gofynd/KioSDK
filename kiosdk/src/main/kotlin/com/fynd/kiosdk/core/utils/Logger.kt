package com.fynd.kiosdk.core.utils

import android.util.Log

object Logger {
    fun d(message: String, tag: String = "DEBUG_KIO") {
        Log.d(tag, message)
    }

    fun e(message: String, e: Throwable? = null, tag: String = "DEBUG_KIO") {
        Log.e(tag, message, e)
    }
}