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
                    // Diagnostic only: read one luminance sample, then immediately release the frame.
                    val plane = image.planes.firstOrNull()
                    if (plane != null) {
                        val buffer = plane.buffer
                        if (buffer.hasRemaining()) {
                            lastLuma = buffer.get(buffer.position()).toInt() and 0xFF
                        }
                    }
                    image.close()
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

        @Volatile var lastLuma: Int = -1
            private set
    }
}
