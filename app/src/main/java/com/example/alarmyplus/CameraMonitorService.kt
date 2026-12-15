package com.example.alarmyplus

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.lifecycle.LifecycleService
import java.util.concurrent.Executors

/**
 * Visible, user-started camera monitor.
 * The MVP samples image brightness only. Bed/person classification is not implemented.
 * Frames are processed in memory and are not recorded or uploaded.
 */
class CameraMonitorService : LifecycleService() {
    private val analyzerExecutor = Executors.newSingleThreadExecutor()
    private var cameraProvider: ProcessCameraProvider? = null
    private var lastSampleAtMs: Long = 0L

    override fun onBind(intent: Intent): IBinder? = super.onBind(intent)

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        if (intent?.action == ACTION_STOP) {
            stopCamera()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        if (intent?.action == ACTION_START) {
            createNotificationChannel()
            val notification = buildNotification()
            if (Build.VERSION.SDK_INT >= 29) {
                ServiceCompat.startForeground(
                    this, NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            startCamera()
        }
        return START_NOT_STICKY
    }

    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider
                val analysis = ImageAnalysis.Builder()
                    .setTargetResolution(Size(640, 480))
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(analyzerExecutor) { image ->
                    try {
                        // Limit analysis to one frame every 1.5 seconds; always release CameraX frame.
                        val now = android.os.SystemClock.elapsedRealtime()
                        if (now - lastSampleAtMs >= SAMPLE_INTERVAL_MS) {
                            lastSampleAtMs = now
                            val plane = image.planes.firstOrNull()
                            if (plane != null) {
                                val sample = sampleLuma(
                                    plane.buffer, plane.rowStride, plane.pixelStride,
                                    image.width, image.height
                                )
                                latestLumaFrame = sample
                                val mean = if (sample.isNotEmpty()) sample.sumOf { it.toInt() and 0xff } / sample.size else -1
                                latestMeanLuma = mean
                                lastLuma = sample.firstOrNull()?.toInt()?.and(0xff) ?: -1
                                val baseline = BedCalibrationStore.referenceFrame(this@CameraMonitorService)
                                val comparison = compareFrames(baseline, sample)
                                changedFraction = comparison
                                sceneChanged = comparison != null && comparison >= CHANGE_FRACTION_THRESHOLD
                            }
                        }
                    } finally {
                        image.close()
                    }
                }

                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, analysis)
            } catch (_: Exception) {
                stopCamera()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }, androidx.core.content.ContextCompat.getMainExecutor(this))
    }

    private fun sampleLuma(
        source: java.nio.ByteBuffer,
        rowStride: Int,
        pixelStride: Int,
        width: Int,
        height: Int
    ): ByteArray {
        val outputWidth = 32
        val outputHeight = 24
        val output = ByteArray(outputWidth * outputHeight)
        val buffer = source.duplicate()
        for (y in 0 until outputHeight) {
            for (x in 0 until outputWidth) {
                val sourceX = x * width / outputWidth
                val sourceY = y * height / outputHeight
                val index = sourceY * rowStride + sourceX * pixelStride
                output[y * outputWidth + x] = if (index in 0 until buffer.limit()) buffer.get(index) else 0
            }
        }
        return output
    }

    private fun compareFrames(reference: ByteArray?, current: ByteArray): Float? {
        if (reference == null || reference.size != current.size || current.isEmpty()) return null
        var changed = 0
        for (i in current.indices) {
            val a = reference[i].toInt() and 0xff
            val b = current[i].toInt() and 0xff
            if (kotlin.math.abs(a - b) >= PIXEL_DELTA_THRESHOLD) changed++
        }
        return changed.toFloat() / current.size
    }

    private fun stopCamera() {
        cameraProvider?.unbindAll()
        cameraProvider = null
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "BedLock camera monitor", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    private fun buildNotification(): Notification {
        val stopIntent = Intent(this, CameraMonitorService::class.java).setAction(ACTION_STOP)
        val stopPending = android.app.PendingIntent.getService(
            this, 12, stopIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("BedLock AI — ניטור מצלמה פעיל")
            .setContentText("המצלמה פועלת. אפשר לעצור מכאן בכל עת.")
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "עצור ניטור", stopPending)
            .build()
    }

    override fun onDestroy() {
        stopCamera()
        analyzerExecutor.shutdown()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.example.alarmyplus.action.START_CAMERA"
        const val ACTION_STOP = "com.example.alarmyplus.action.STOP_CAMERA"
        private const val CHANNEL_ID = "bedlock_camera"
        private const val NOTIFICATION_ID = 5101
        private const val SAMPLE_INTERVAL_MS = 1_500L
        private const val PIXEL_DELTA_THRESHOLD = 24
        private const val CHANGE_FRACTION_THRESHOLD = 0.12f

        @Volatile var changedFraction: Float? = null
            private set

        @Volatile var latestLumaFrame: ByteArray? = null
            private set
        @Volatile var lastLuma: Int = -1
            private set
        @Volatile var latestMeanLuma: Int = -1
            private set
        @Volatile var sceneChanged: Boolean = false
            private set
    }
}
