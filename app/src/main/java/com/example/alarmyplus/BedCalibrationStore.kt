package com.example.alarmyplus

import android.content.Context
import android.graphics.PointF
import android.util.Base64

/**
 * Stores a low-resolution grayscale reference and a normalized bed polygon locally.
 * The original camera frame is never persisted.
 */
class BedCalibrationStore(context: Context) {
    private val prefs = context.getSharedPreferences("bedlock_calibration", Context.MODE_PRIVATE)

    data class Calibration(
        val width: Int,
        val height: Int,
        val polygon: List<PointF>,
        val referenceLuma: ByteArray
    )

    fun save(calibration: Calibration) {
        val polygon = calibration.polygon.joinToString(";") { "${it.x},${it.y}" }
        prefs.edit()
            .putInt("width", calibration.width)
            .putInt("height", calibration.height)
            .putString("polygon", polygon)
            .putString("reference", Base64.encodeToString(calibration.referenceLuma, Base64.NO_WRAP))
            .apply()
    }

    fun load(): Calibration? {
        val width = prefs.getInt("width", 0)
        val height = prefs.getInt("height", 0)
        val polygonText = prefs.getString("polygon", null) ?: return null
        val referenceText = prefs.getString("reference", null) ?: return null
        if (width <= 0 || height <= 0) return null
        return try {
            val polygon = polygonText.split(";").map {
                val pair = it.split(",")
                PointF(pair[0].toFloat(), pair[1].toFloat())
            }
            val reference = Base64.decode(referenceText, Base64.NO_WRAP)
            if (reference.size != width * height || polygon.size < 3) null
            else Calibration(width, height, polygon, reference)
        } catch (_: Exception) {
            null
        }
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        /** Ray-casting point-in-polygon test in normalized coordinates [0,1]. */
        fun createMask(width: Int, height: Int, polygon: List<PointF>): BooleanArray {
            require(polygon.size >= 3)
            return BooleanArray(width * height) { index ->
                val x = (index % width + 0.5f) / width
                val y = (index / width + 0.5f) / height
                var inside = false
                var j = polygon.lastIndex
                for (i in polygon.indices) {
                    val a = polygon[i]
                    val b = polygon[j]
                    val crosses = (a.y > y) != (b.y > y) &&
                        x < (b.x - a.x) * (y - a.y) / ((b.y - a.y).takeIf { it != 0f } ?: 0.000001f) + a.x
                    if (crosses) inside = !inside
                    j = i
                }
                inside
            }
        }
    }
}
