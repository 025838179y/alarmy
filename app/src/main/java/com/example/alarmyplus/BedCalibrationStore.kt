package com.example.alarmyplus

import android.content.Context

/** Stores only a numeric luminance baseline; no image is persisted. */
object BedCalibrationStore {
    private const val PREFS = "bedlock_calibration"
    private const val KEY_BASELINE = "mean_luma"

    fun saveBaseline(context: Context, value: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putInt(KEY_BASELINE, value.coerceIn(0, 255)).apply()
    }

    fun baseline(context: Context): Int? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return if (prefs.contains(KEY_BASELINE)) prefs.getInt(KEY_BASELINE, -1).takeIf { it in 0..255 } else null
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_BASELINE).apply()
    }
}
