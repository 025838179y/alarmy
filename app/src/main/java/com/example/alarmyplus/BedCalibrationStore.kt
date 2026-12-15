package com.example.alarmyplus

import android.content.Context
import android.util.Base64

/** Local-only calibration reference. Stores a tiny 32x24 luma sample, never a photo. */
object BedCalibrationStore {
    private const val PREFS = "bedlock_calibration"
    private const val KEY_FRAME = "reference_luma"

    fun saveReferenceFrame(context: Context, frame: ByteArray) {
        if (frame.size != 32 * 24) return
        val encoded = Base64.encodeToString(frame, Base64.NO_WRAP)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_FRAME, encoded).apply()
    }

    fun referenceFrame(context: Context): ByteArray? {
        val encoded = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_FRAME, null) ?: return null
        return runCatching { Base64.decode(encoded, Base64.NO_WRAP) }
            .getOrNull()?.takeIf { it.size == 32 * 24 }
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_FRAME).apply()
    }
}
