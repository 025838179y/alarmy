package com.example.alarmyplus

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

class BedLockActivity : ComponentActivity() {
    private var cameraGranted by mutableStateOf(false)
    private var monitorStarted by mutableStateOf(false)
    private var calibrationMessage by mutableStateOf("יש להפעיל ניטור ואז לכייל כשהמיטה ריקה.")

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            cameraGranted = result[Manifest.permission.CAMERA] == true ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cameraGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFFFF4545),
                background = Color(0xFF090B10),
                surface = Color(0xFF151922),
                onSurface = Color(0xFFF3F4F6)
            )) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF090B10)) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text("BEDLOCK AI", color = Color(0xFFFF5555), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                        Text("קום. בדוק. התחל את היום.", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                        Text("שעון מעורר עם ניטור מיטה בהסכמה ובשקיפות מלאה.", color = Color(0xFFADB5C3), fontSize = 15.sp)
                        Surface(color = Color(0xFF171C26), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("מצב מצלמה", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(
                                    if (monitorStarted) "הניטור פועל. המצלמה פעילה והודעה קבועה מוצגת." else "המצלמה כבויה עד שתפעיל אותה במפורש.",
                                    color = Color(0xFFADB5C3)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (cameraGranted) "הרשאת מצלמה אושרה" else "נדרשת הרשאת מצלמה", color = if (cameraGranted) Color(0xFF7BE0A2) else Color(0xFFFFB36B))
                                }
                            }
                        }
                        Button(
                            onClick = {
                                if (!cameraGranted) {
                                    val permissions = mutableListOf(Manifest.permission.CAMERA)
                                    if (Build.VERSION.SDK_INT >= 33) permissions += Manifest.permission.POST_NOTIFICATIONS
                                    permissionLauncher.launch(permissions.toTypedArray())
                                } else {
                                    val intent = Intent(this@BedLockActivity, CameraMonitorService::class.java)
                                        .setAction(CameraMonitorService.ACTION_START)
                                    ContextCompat.startForegroundService(this@BedLockActivity, intent)
                                    monitorStarted = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53E4D))
                        ) {
                            Text(if (cameraGranted) "הפעל ניטור מצלמה" else "אישור והפעלת מצלמה", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val frame = CameraMonitorService.latestLumaFrame
                                if (frame != null && frame.size == 32 * 24) {
                                    BedCalibrationStore.saveReferenceFrame(this@BedLockActivity, frame)
                                    calibrationMessage = "הכיול נשמר מקומית. נשמר מדגם תמונה קטן בלבד, לא צילום."
                                } else {
                                    calibrationMessage = "עדיין אין דגימת מצלמה. הפעל ניטור והמתן רגע."
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF303846))
                        ) { Text("כייל מיטה ריקה עכשיו") }
                        Text(calibrationMessage, color = Color(0xFFADB5C3), fontSize = 13.sp)
                        Text(
                            if (CameraMonitorService.changedFraction == null) "יש לכייל מיטה ריקה כדי להתחיל להשוות תמונות."
                            else if (CameraMonitorService.sceneChanged) "זוהה שינוי באזור המצולם — זה אינו זיהוי אדם."
                            else "התמונה דומה למדגם הכיול.",
                            color = Color(0xFFFFC46B), fontSize = 13.sp
                        )
                        Button(
                            onClick = {
                                stopService(Intent(this@BedLockActivity, CameraMonitorService::class.java))
                                monitorStarted = false
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF303846))
                        ) { Text("עצור ניטור") }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "המצלמה פועלת רק לאחר הפעלה מפורשת. בשלד הראשוני לא נשמרים תמונות או סרטונים. תמיד ניתן לעצור את הניטור.",
                            color = Color(0xFF8993A3), fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
