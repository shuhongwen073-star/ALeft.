package com.aleft.app

import android.content.ContentValues
import android.content.Context
import android.provider.MediaStore
import android.util.Log

/**
 * 崩溃日志记录：捕获未捕获异常，写入 /sdcard/Download/DSH-Go/aleft-crash.log，
 * 便于无 ADB 环境下定位闪退原因。
 */
object CrashLogger {

    fun install(context: Context) {
        val default = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                write(context, Log.getStackTraceString(throwable))
            } catch (_: Exception) {
            }
            default?.uncaughtException(thread, throwable)
        }
    }

    private fun write(context: Context, text: String) {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, "aleft-crash.log")
            put(MediaStore.Downloads.MIME_TYPE, "text/plain")
            put(MediaStore.Downloads.RELATIVE_PATH, "Download/DSH-Go")
        }
        val uri = context.contentResolver
            .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return
        context.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }
    }
}
