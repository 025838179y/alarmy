package com.example.alarmyplus;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    static final String PREF="alarm_settings";
    int bg=Color.rgb(245,247,251), ink=Color.rgb(26,36,58), accent=Color.rgb(76,92,220);
    CheckBox math, phrase, steady;
    CheckBox[] tones;
    SeekBar seconds;
    TimePicker time;
    TextView durationLabel;
    @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR); build(); if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},44);}
    TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    LinearLayout card(){LinearLayout l=column();l.setPadding(20,18,20,18);l.setBackground(round(Color.WHITE,22));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,16);l.setLayoutParams(p);return l;}
    android.graphics.drawable.GradientDrawable round(int c,int r){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(c);d.setCornerRadius(r);return d;}
    CheckBox check(String s){CheckBox c=new CheckBox(this);c.setText(s);c.setTextColor(ink);c.setTextSize(16);c.setPadding(2,9,2,9);return c;}
    void build(){
        LinearLayout root=column();root.setPadding(20,22,20,24);root.setBackgroundColor(bg);
        TextView brand=text("ALARMY  PLUS",13,accent);brand.setLetterSpacing(.12f);root.addView(brand);
        TextView title=text("בוקר שלא מפספסים",28,ink);title.setTypeface(null,1);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.setMargins(0,8,0,5);root.addView(title,tp);
        root.addView(text("בוחרים אתגר, בוחרים צלילים — וקמים באמת.",15,Color.DKGRAY));
        ScrollView scroll=new ScrollView(this);LinearLayout content=column();content.setPadding(0,20,0,8);
        LinearLayout alarm=card();alarm.addView(text("⏰  השעון הבא",19,ink));time=new TimePicker(this);time.setIs24HourView(true);alarm.addView(time);content.addView(alarm);
        LinearLayout tasks=card();tasks.addView(text("איך מכבים את השעון?",19,ink));
        tasks.addView(text("אפשר לשלב כמה משימות. כולן חייבות להסתיים.",13,Color.GRAY));
        math=check("פתרון תרגיל חשבון");phrase=check("הקלדת המשפט: אני ער לגמרי");steady=check("החזקת המכשיר ישר");tasks.addView(math);tasks.addView(phrase);tasks.addView(steady);content.addView(tasks);
        LinearLayout hold=card();hold.addView(text("משך ההחזקה",18,ink));durationLabel=text("5 שניות",14,Color.GRAY);hold.addView(durationLabel);seconds=new SeekBar(this);seconds.setMax(25);seconds.setProgress(5);seconds.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int v,boolean u){durationLabel.setText(Math.max(1,v)+" שניות");}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});hold.addView(seconds);content.addView(hold);
        LinearLayout sound=card();sound.addView(text("בחרו צלילים",19,ink));sound.addView(text("אפשר להפעיל כמה צלילים יחד. כולם צלילים אלקטרוניים ללא קולות אנושיים.",13,Color.GRAY));
        String[] names={"צפצוף חד","אזעקה כפולה","פעימות מהירות","טון עולה","טון יורד","צפצוף מתחלף"};
        tones=new CheckBox[names.length];for(int i=0;i<names.length;i++){tones[i]=check("♫  "+names[i]);sound.addView(tones[i]);}content.addView(sound);
        Button save=new Button(this);save.setText("שמור והפעל שעון מעורר");save.setTextColor(Color.WHITE);save.setTextSize(16);save.setAllCaps(false);save.setBackground(round(accent,18));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,58);bp.setMargins(0,2,0,18);content.addView(save,bp);
        save.setOnClickListener(v->schedule());
        TextView foot=text("הטיפ שלנו: התחילו עם שתי משימות וצליל אחד, והוסיפו בהדרגה.",13,Color.GRAY);content.addView(foot);
        scroll.addView(content);root.addView(scroll);setContentView(root);
        load();
    }
    void load(){android.content.SharedPreferences p=getSharedPreferences(PREF,0);math.setChecked(p.getBoolean("math",true));phrase.setChecked(p.getBoolean("phrase",true));steady.setChecked(p.getBoolean("steady",false));seconds.setProgress(p.getInt("seconds",5)-1);String[] keys={"tone0","tone1","tone2","tone3","tone4","tone5"};for(int i=0;i<6;i++)tones[i].setChecked(p.getBoolean(keys[i],i==0));}
    void schedule(){
        if(!math.isChecked() && !phrase.isChecked() && !steady.isChecked()){
            new AlertDialog.Builder(this).setTitle("צריך לבחור משימה").setMessage("בחר לפחות משימת כיבוי אחת כדי שהשעון לא יכבה מיד.").setPositiveButton("הבנתי",null).show();
            return;
        }
        android.content.SharedPreferences.Editor e=getSharedPreferences(PREF,0).edit();e.putBoolean("math",math.isChecked()).putBoolean("phrase",phrase.isChecked()).putBoolean("steady",steady.isChecked()).putInt("seconds",Math.max(1,seconds.getProgress()+1));
        String[] keys={"tone0","tone1","tone2","tone3","tone4","tone5"};boolean any=false;for(int i=0;i<6;i++){e.putBoolean(keys[i],tones[i].isChecked());any|=tones[i].isChecked();}if(!any){tones[0].setChecked(true);e.putBoolean("tone0",true);}e.apply();
        Calendar c=Calendar.getInstance();c.set(Calendar.HOUR_OF_DAY,time.getHour());c.set(Calendar.MINUTE,time.getMinute());c.set(Calendar.SECOND,0);if(c.getTimeInMillis()<=System.currentTimeMillis())c.add(Calendar.DAY_OF_YEAR,1);
        Intent i=new Intent(this,AlarmReceiver.class);PendingIntent pi=PendingIntent.getBroadcast(this,101,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
        if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()){
            new AlertDialog.Builder(this).setTitle("נדרשת הרשאה לשעון מדויק")
                .setMessage("כדי שהשעון יצלצל בזמן גם כשהמכשיר במצב שינה, יש לאפשר התראות שעון מדויקות.")
                .setNegativeButton("לא עכשיו",null)
                .setPositiveButton("פתיחת הגדרות",(d,w)->{
                    try{startActivity(new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));}
                    catch(Exception ex){new AlertDialog.Builder(this).setMessage("אפשר להפעיל את ההרשאה בהגדרות האפליקציה.").setPositiveButton("אישור",null).show();}
                }).show();
            return;
        }
        try{if(Build.VERSION.SDK_INT>=31) am.setAlarmClock(new AlarmManager.AlarmClockInfo(c.getTimeInMillis(),pi),pi); else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),pi);}
        catch(SecurityException ex){new AlertDialog.Builder(this).setTitle("לא ניתן לשמור את השעון").setMessage("בדוק שהרשאת שעון מדויק מופעלת בהגדרות המכשיר.").setPositiveButton("אישור",null).show();return;}
        new AlertDialog.Builder(this).setTitle("השעון נשמר ✓").setMessage(String.format(Locale.getDefault(),"ההתראה נקבעה ל־%02d:%02d",c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE))).setPositiveButton("מעולה",null).show();
    }
}

class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent i){Intent s=new Intent(c,AlarmService.class);if(Build.VERSION.SDK_INT>=26)c.startForegroundService(s);else c.startService(s);}
}

class AlarmService extends Service {
    Handler h=new Handler();ToneGenerator[] players=new ToneGenerator[6];int[] tones={ToneGenerator.TONE_PROP_BEEP2,ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,ToneGenerator.TONE_SUP_RINGTONE,ToneGenerator.TONE_DTMF_5,ToneGenerator.TONE_DTMF_9,ToneGenerator.TONE_PROP_ACK};
    Runnable loop=new Runnable(){public void run(){for(int i=0;i<6;i++)if(players[i]!=null)players[i].startTone(tones[i],520);h.postDelayed(this,850);}};
    @Override public void onCreate(){super.onCreate();android.app.NotificationChannel ch=new NotificationChannel("alarm_ring","Alarm",NotificationManager.IMPORTANCE_HIGH);ch.setBypassDnd(true);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);}
    @Override public int onStartCommand(Intent i,int flags,int id){
        Intent a=new Intent(this,AlarmActivity.class);PendingIntent full=PendingIntent.getActivity(this,202,a,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(this,"alarm_ring").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("הגיע הזמן לקום!").setContentText("השלימו את המשימות כדי לכבות את השעון").setCategory(Notification.CATEGORY_ALARM).setFullScreenIntent(full,true).setContentIntent(full).setOngoing(true).build();
        startForeground(7,n);
        android.content.SharedPreferences p=getSharedPreferences(MainActivity.PREF,0);for(int i=0;i<6;i++)if(p.getBoolean("tone"+i,i==0))try{players[i]=new ToneGenerator(android.media.AudioManager.STREAM_ALARM,100);}catch(Exception ignored){}
        h.post(loop);return START_STICKY;
    }
    @Override public void onDestroy(){h.removeCallbacks(loop);for(ToneGenerator t:players)if(t!=null)t.release();super.onDestroy();}
    @Override public android.os.IBinder onBind(Intent i){return null;}
}

class AlarmActivity extends Activity implements android.hardware.SensorEventListener {
    LinearLayout root;android.hardware.SensorManager sm;android.hardware.Sensor accelerometer;Handler handler=new Handler();
    boolean mathDone=false,phraseDone=false,steadyDone=false,stable=false;long stableSince=0;int answer;int holdSeconds=5;TextView holdStatus;
    Runnable tick=new Runnable(){public void run(){if(stable){long elapsed=(System.currentTimeMillis()-stableSince)/1000;holdStatus.setText("מצוין! "+Math.min(holdSeconds,elapsed)+" / "+holdSeconds+" שניות");if(elapsed>=holdSeconds){steadyDone=true;holdStatus.setText("המשימה הושלמה ✓");checkDone();}}else holdStatus.setText("יש להחזיק את המכשיר ישר…");if(!steadyDone)handler.postDelayed(this,200);}};
    TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.rgb(25,35,55));t.setPadding(0,8,0,8);return t;}
    LinearLayout card(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(20,16,20,16);l.setBackgroundColor(Color.WHITE);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,14);l.setLayoutParams(p);return l;}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags( android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED|android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);getWindow().setStatusBarColor(Color.rgb(245,247,251));getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);build();}
    void build(){
        android.content.SharedPreferences p=getSharedPreferences(MainActivity.PREF,0);holdSeconds=p.getInt("seconds",5);
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(22,28,22,24);root.setBackgroundColor(Color.rgb(245,247,251));
        TextView title=label("בוקר טוב! הגיע הזמן לקום ☀",27);title.setTypeface(null,1);root.addView(title);root.addView(label("השלימו את כל המשימות כדי לכבות את הצלצול.",15));
        ScrollView sc=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(1);
        if(p.getBoolean("math",true)){LinearLayout c=card();c.addView(label("①  אתגר חשבון",19));Random r=new Random();int x=3+r.nextInt(8),y=2+r.nextInt(9);answer=x+y;c.addView(label(x+" + "+y+" = ?",24));EditText input=new EditText(this);input.setInputType(2);input.setSingleLine(true);input.setHint("התשובה");c.addView(input);Button b=new Button(this);b.setText("בדיקת תשובה");c.addView(b);TextView status=label("",14);c.addView(status);b.setOnClickListener(v->{if(input.getText().toString().equals(""+answer)){mathDone=true;status.setText("הושלם ✓");b.setEnabled(false);checkDone();}else status.setText("נסו שוב.");});list.addView(c);}else mathDone=true;
        if(p.getBoolean("phrase",true)){LinearLayout c=card();c.addView(label("②  כתבו את המשפט",19));c.addView(label("אני ער לגמרי",21));EditText input=new EditText(this);input.setSingleLine(true);input.setHint("הקלידו כאן…");c.addView(input);Button b=new Button(this);b.setText("אישור");c.addView(b);TextView status=label("",14);c.addView(status);b.setOnClickListener(v->{if(input.getText().toString().trim().equals("אני ער לגמרי")){phraseDone=true;status.setText("הושלם ✓");b.setEnabled(false);checkDone();}else status.setText("יש להקליד בדיוק: אני ער לגמרי");});list.addView(c);}else phraseDone=true;
        if(p.getBoolean("steady",false)){LinearLayout c=card();c.addView(label("③  החזיקו את המכשיר ישר",19));c.addView(label("הניחו את המכשיר במצב יציב והחזיקו כך למשך "+holdSeconds+" שניות.",14));holdStatus=label("ממתין לחיישן…",15);c.addView(holdStatus);list.addView(c);sm=(android.hardware.SensorManager)getSystemService(SENSOR_SERVICE);accelerometer=sm.getDefaultSensor(android.hardware.Sensor.TYPE_ACCELEROMETER);}else steadyDone=true;
        list.addView(label("הצלצול ייפסק רק אחרי שכל המשימות יושלמו.",13));sc.addView(list);root.addView(sc);setContentView(root);
        if(sm!=null&&accelerometer!=null){sm.registerListener(this,accelerometer,android.hardware.SensorManager.SENSOR_DELAY_UI);handler.post(tick);}checkDone();
    }
    @Override public void onSensorChanged(android.hardware.SensorEvent e){float x=e.values[0],y=e.values[1],z=e.values[2];boolean now=Math.abs(x)<1.7f&&Math.abs(y)<1.7f&&z>7.0f;if(now&&!stable){stable=true;stableSince=System.currentTimeMillis();}else if(!now){stable=false;stableSince=System.currentTimeMillis();}}
    @Override public void onAccuracyChanged(android.hardware.Sensor s,int a){}
    void checkDone(){if(mathDone&&phraseDone&&steadyDone){stopService(new Intent(this,AlarmService.class));if(sm!=null)sm.unregisterListener(this);new AlertDialog.Builder(this).setTitle("כל הכבוד!").setMessage("כל המשימות הושלמו. שיהיה יום מוצלח!").setCancelable(false).setPositiveButton("סיום",(d,w)->finish()).show();}}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(sm!=null)sm.unregisterListener(this);super.onDestroy();}
}