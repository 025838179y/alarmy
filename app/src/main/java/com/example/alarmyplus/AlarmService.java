package com.example.alarmyplus;

import android.app.*;
import android.content.*;
import android.media.MediaPlayer;
import android.os.*;

public class AlarmService extends Service {
    private final MediaPlayer[] players = new MediaPlayer[8];
    private final int[] sounds = {
        R.raw.alarm_0, R.raw.alarm_1, R.raw.alarm_2, R.raw.alarm_3,
        R.raw.alarm_4, R.raw.alarm_5, R.raw.alarm_6, R.raw.alarm_7
    };

    @Override public void onCreate() {
        super.onCreate();
        NotificationChannel channel = new NotificationChannel(
                "alarm_ring", "Alarm", NotificationManager.IMPORTANCE_HIGH);
        channel.setBypassDnd(true);
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE))
                .createNotificationChannel(channel);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        Intent alarmScreen = new Intent(this, AlarmActivity.class);
        PendingIntent fullScreen = PendingIntent.getActivity(this, 202, alarmScreen,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(this, "alarm_ring")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("הגיע הזמן לקום!")
                .setContentText("השלימו את המשימות כדי לכבות את השעון")
                .setCategory(Notification.CATEGORY_ALARM)
                .setFullScreenIntent(fullScreen, true)
                .setContentIntent(fullScreen)
                .setOngoing(true)
                .build();
        startForeground(7, notification);

        SharedPreferences prefs = getSharedPreferences(MainActivity.PREF, 0);
        for (int index = 0; index < sounds.length; index++) {
            if (!prefs.getBoolean("tone" + index, index == 0)) continue;
            try {
                MediaPlayer player = MediaPlayer.create(this, sounds[index]);
                if (player != null) {
                    player.setLooping(true);
                    player.setVolume(1.0f, 1.0f);
                    player.start();
                    players[index] = player;
                }
            } catch (RuntimeException ignored) {
                // One unavailable decoder must not prevent the other selected tones.
            }
        }
        return START_STICKY;
    }

    @Override public void onDestroy() {
        for (MediaPlayer player : players) {
            if (player != null) {
                try { if (player.isPlaying()) player.stop(); } catch (RuntimeException ignored) {}
                player.release();
            }
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}