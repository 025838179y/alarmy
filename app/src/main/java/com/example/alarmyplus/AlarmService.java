package com.example.alarmyplus;

import android.app.*;
import android.content.*;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.*;

public class AlarmService extends Service {
    private final MediaPlayer[] players = new MediaPlayer[8];
    private final int[] sounds = {R.raw.alarm_0,R.raw.alarm_1,R.raw.alarm_2,R.raw.alarm_3,R.raw.alarm_4,R.raw.alarm_5,R.raw.alarm_6,R.raw.alarm_7};
    private AudioManager audio;
    private Handler volumeHandler;
    private int alarmMaxVolume;
    private final Runnable keepAlarmAudible = new Runnable() {
        @Override public void run() {
            if (audio == null) return;
            try {
                if (audio.getStreamVolume(AudioManager.STREAM_ALARM) < alarmMaxVolume)
                    audio.setStreamVolume(AudioManager.STREAM_ALARM, alarmMaxVolume, 0);
            } catch (SecurityException ignored) {}
            volumeHandler.postDelayed(this, 700);
        }
    };
    @Override public void onCreate() {
        super.onCreate();
        NotificationChannel channel = new NotificationChannel("alarm_ring","Alarm",NotificationManager.IMPORTANCE_HIGH);
        channel.setBypassDnd(true);
        ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(channel);
        audio=(AudioManager)getSystemService(AUDIO_SERVICE);
        volumeHandler=new Handler(Looper.getMainLooper());
    }
    @Override public int onStartCommand(Intent intent,int flags,int startId) {
        Intent screen=new Intent(this,AlarmActivity.class);
        PendingIntent full=PendingIntent.getActivity(this,202,screen,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(this,"alarm_ring")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("הגיע הזמן לקום!")
            .setContentText("השלימו את המשימות כדי לכבות את השעון").setCategory(Notification.CATEGORY_ALARM)
            .setFullScreenIntent(full,true).setContentIntent(full).setOngoing(true).build();
        startForeground(7,n);
        if(audio!=null){
            alarmMaxVolume=audio.getStreamMaxVolume(AudioManager.STREAM_ALARM);
            try{audio.setStreamVolume(AudioManager.STREAM_ALARM,alarmMaxVolume,0);}catch(SecurityException ignored){}
            volumeHandler.removeCallbacks(keepAlarmAudible);volumeHandler.post(keepAlarmAudible);
        }
        SharedPreferences prefs=getSharedPreferences(MainActivity.PREF,0);
        for(int i=0;i<sounds.length;i++){
            if(!prefs.getBoolean("tone"+i,i==0))continue;
            try{
                MediaPlayer mp=MediaPlayer.create(this,sounds[i]);
                if(mp!=null){
                    mp.setAudioStreamType(AudioManager.STREAM_ALARM);mp.setLooping(true);mp.setVolume(1f,1f);
                    mp.setOnCompletionListener(done->{try{done.seekTo(0);done.start();}catch(RuntimeException ignored){}});
                    mp.start();players[i]=mp;
                }
            }catch(RuntimeException ignored){}
        }
        return START_STICKY;
    }
    @Override public void onDestroy(){
        if(volumeHandler!=null)volumeHandler.removeCallbacksAndMessages(null);
        for(MediaPlayer mp:players)if(mp!=null){try{if(mp.isPlaying())mp.stop();}catch(RuntimeException ignored){}mp.release();}
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent){return null;}
}