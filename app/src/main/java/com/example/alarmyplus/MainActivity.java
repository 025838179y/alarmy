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
    CheckBox math, phrase, steady, shake;
    CheckBox[] tones;
    SeekBar seconds, shakeCount;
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
        math=check("פתרון תרגיל חשבון");phrase=check("הקלדת המשפט: אני ער לגמרי");steady=check("החזקת המכשיר ישר");shake=check("ניעור המכשיר");tasks.addView(math);tasks.addView(phrase);tasks.addView(steady);tasks.addView(shake);content.addView(tasks);
        LinearLayout hold=card();hold.addView(text("משך ההחזקה",18,ink));durationLabel=text("10 שניות",14,Color.GRAY);hold.addView(durationLabel);seconds=new SeekBar(this);seconds.setMax(59);seconds.setProgress(9);seconds.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int v,boolean u){durationLabel.setText((Math.max(0,v)+1)+" שניות");}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});hold.addView(seconds);content.addView(hold);\n        LinearLayout shakeCard=card();shakeCard.addView(text("כמה פעמים לנער?",18,ink));TextView shakeLabel=text("10 ניעורים",14,Color.GRAY);shakeCard.addView(shakeLabel);shakeCount=new SeekBar(this);shakeCount.setMax(29);shakeCount.setProgress(9);shakeCount.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int v,boolean u){shakeLabel.setText((v+1)+" ניעורים");}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});shakeCard.addView(shakeCount);content.addView(shakeCard);
        LinearLayout sound=card();sound.addView(text("בחרו צלילים",19,ink));sound.addView(text("אפשר להפעיל כמה צלילים יחד. כולם צלילים אלקטרוניים ללא קולות אנושיים.",13,Color.GRAY));
        String[] names={"צפצוף חד","אזעקה כפולה","פעימות מהירות","טון עולה","טון יורד","צפצוף מתחלף","צפצוף קצבי","צליל התראה חזק"};
        tones=new CheckBox[names.length];for(int i=0;i<names.length;i++){tones[i]=check("♫  "+names[i]);sound.addView(tones[i]);}content.addView(sound);
        Button save=new Button(this);save.setText("שמור והפעל שעון מעורר");save.setTextColor(Color.WHITE);save.setTextSize(16);save.setAllCaps(false);save.setBackground(round(accent,18));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,58);bp.setMargins(0,2,0,18);content.addView(save,bp);
        save.setOnClickListener(v->schedule());
        TextView foot=text("הטיפ שלנו: התחילו עם שתי משימות וצליל אחד, והוסיפו בהדרגה.",13,Color.GRAY);content.addView(foot);
        scroll.addView(content);root.addView(scroll);setContentView(root);
        load();
    }
    void load(){android.content.SharedPreferences p=getSharedPreferences(PREF,0);math.setChecked(p.getBoolean("math",false));phrase.setChecked(p.getBoolean("phrase",true));steady.setChecked(p.getBoolean("steady",true));shake.setChecked(p.getBoolean("shake",false));shakeCount.setProgress(p.getInt("shakeCount",10)-1);seconds.setProgress(p.getInt("seconds",10)-1);durationLabel.setText((seconds.getProgress()+1)+" שניות");String[] keys={"tone0","tone1","tone2","tone3","tone4","tone5","tone6","tone7"};for(int i=0;i<8;i++)tones[i].setChecked(p.getBoolean(keys[i],i==0));}
    void schedule(){
        if(!math.isChecked() && !phrase.isChecked() && !steady.isChecked() && !shake.isChecked()){
            new AlertDialog.Builder(this).setTitle("צריך לבחור משימה").setMessage("בחר לפחות משימת כיבוי אחת כדי שהשעון לא יכבה מיד.").setPositiveButton("הבנתי",null).show();
            return;
        }
        android.content.SharedPreferences.Editor e=getSharedPreferences(PREF,0).edit();e.putBoolean("math",math.isChecked()).putBoolean("phrase",phrase.isChecked()).putBoolean("steady",steady.isChecked()).putBoolean("shake",shake.isChecked()).putInt("shakeCount",shakeCount.getProgress()+1).putInt("seconds",Math.max(1,seconds.getProgress()+1));
        String[] keys={"tone0","tone1","tone2","tone3","tone4","tone5","tone6","tone7"};boolean any=false;for(int i=0;i<8;i++){e.putBoolean(keys[i],tones[i].isChecked());any|=tones[i].isChecked();}if(!any){tones[0].setChecked(true);e.putBoolean("tone0",true);}e.apply();
        Calendar c=Calendar.getInstance();c.set(Calendar.HOUR_OF_DAY,time.getHour());c.set(Calendar.MINUTE,time.getMinute());c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);if(c.getTimeInMillis()<=System.currentTimeMillis())c.add(Calendar.DAY_OF_YEAR,1);getSharedPreferences(PREF,0).edit().putLong("alarmAt",c.getTimeInMillis()).apply();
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
