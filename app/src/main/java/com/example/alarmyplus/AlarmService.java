package com.example.alarmyplus;

import android.app.*;
import android.content.*;
import android.media.*;
import android.os.*;

public class AlarmService extends Service {
    Handler h=new Handler();ToneGenerator[] players=new ToneGenerator[8];int[] tones={ToneGenerator.TONE_PROP_BEEP2,ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,ToneGenerator.TONE_PROP_ACK,ToneGenerator.TONE_PROP_PROMPT,ToneGenerator.TONE_PROP_NACK,ToneGenerator.TONE_DTMF_5,ToneGenerator.TONE_DTMF_9,ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK};
    Runnable loop=new Runnable(){public void run(){for(int i=0;i<6;i++)if(players[i]!=null)players[i].startTone(tones[i],520);h.postDelayed(this,850);}};
    @Override public void onCreate(){super.onCreate();android.app.NotificationChannel ch=new NotificationChannel("alarm_ring","Alarm",NotificationManager.IMPORTANCE_HIGH);ch.setBypassDnd(true);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);}
    @Override public int onStartCommand(Intent i,int flags,int id){
        Intent a=new Intent(this,AlarmActivity.class);PendingIntent full=PendingIntent.getActivity(this,202,a,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(this,"alarm_ring").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("הגיע הזמן לקום!").setContentText("השלימו את המשימות כדי לכבות את השעון").setCategory(Notification.CATEGORY_ALARM).setFullScreenIntent(full,true).setContentIntent(full).setOngoing(true).build();
        startForeground(7,n);
        android.content.SharedPreferences p=getSharedPreferences(MainActivity.PREF,0);for(int k=0;k<8;k++)if(p.getBoolean("tone"+k,k==0))try{players[k]=new ToneGenerator(android.media.AudioManager.STREAM_ALARM,100);}catch(Exception ignored){}
        h.post(loop);return START_STICKY;
    }
    @Override public void onDestroy(){h.removeCallbacks(loop);for(ToneGenerator t:players)if(t!=null)t.release();super.onDestroy();}
    @Override public android.os.IBinder onBind(Intent i){return null;}
}

