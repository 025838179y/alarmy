package com.example.alarmyplus

import kotlin.math.abs

/**
 * Lightweight, color-independent scene-change estimator for a user-calibrated bed region.
 *
 * This is deliberately NOT a person detector. It compares normalized grayscale samples
 * from a bed polygon against an empty-bed reference and reports scene change confidence.
 * Pets, moved bedding, shadows and camera movement can all cause changes.
 */
class BedSceneEstimator(
    private val width: Int,
    private val height: Int,
    private val bedMask: BooleanArray,
    private val reference: ByteArray,
    private val minChangedFraction: Float = 0.12f
) {
    init {
        require(width > 0 && height > 0)
        require(bedMask.size == width * height)
        require(reference.size == width * height)
        require(bedMask.any { it }) { "Bed region must contain at least one sample" }
    }

    data class Estimate(
        val changedFraction: Float,
        val meanDifference: Float,
        val sceneChanged: Boolean,
        val confidence: Float
    )

    fun estimate(current: ByteArray): Estimate {
        require(current.size == width * height)
        var selected = 0
        var changed = 0
        var differenceSum = 0L
        for (i in bedMask.indices) {
            if (!bedMask[i]) continue
            selected++
            val delta = abs((current[i].toInt() and 0xff) - (reference[i].toInt() and 0xff))
            differenceSum += delta
            if (delta >= PIXEL_CHANGE_THRESHOLD) changed++
        }
        if (selected == 0) return Estimate(0f, 0f, false, 0f)

        val fraction = changed.toFloat() / selected
        val mean = differenceSum.toFloat() / selected / 255f
        val confidence = (fraction / 0.45f).coerceIn(0f, 1f)
        return Estimate(
            changedFraction = fraction,
            meanDifference = mean,
            sceneChanged = fraction >= minChangedFraction,
            confidence = confidence
        )
    }

    companion object {
        private const val PIXEL_CHANGE_THRESHOLD = 24
    }
}

/** Downsamples the Y plane from CameraX into a compact grayscale byte array. */
object LumaFrameSampler {
    fun sample(
        source: java.nio.ByteBuffer,
        rowStride: Int,
        pixelStride: Int,
        sourceWidth: Int,
        sourceHeight: Int,
        outWidth: Int = 64,
        outHeight: Int = 48
    ): ByteArray {
        val output = ByteArray(outWidth * outHeight)
        val base = source.position()
        for (oy in 0 until outHeight) {
            val sy = (oy * sourceHeight / outHeight).coerceAtMost(sourceHeight - 1)
            for (ox in 0 until outWidth) {
                val sx = (ox * sourceWidth / outWidth).coerceAtMost(sourceWidth - 1)
                val index = base + sy * rowStride + sx * pixelStride
                output[oy * outWidth + ox] =
                    if (index < source.limit()) source.get(index) else 0
            }
        }
        return output
    }
}
