package com.example.alarmyplus;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.hardware.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.Random;

public class AlarmActivity extends Activity implements android.hardware.SensorEventListener {
    LinearLayout root;android.hardware.SensorManager sm;android.hardware.Sensor accelerometer;Handler handler=new Handler();
    boolean mathDone=false,phraseDone=false,steadyDone=false,shakeDone=false,stable=false;long stableSince=0,lastShakeAt=0;float lastMagnitude=0;int shakes=0,requiredShakes=10;int answer;int holdSeconds=5;TextView holdStatus,shakeStatus;
    Runnable tick=new Runnable(){public void run(){if(holdStatus==null||steadyDone)return;if(stable){long elapsed=(System.currentTimeMillis()-stableSince)/1000;holdStatus.setText("מצוין! "+Math.min(holdSeconds,elapsed)+" / "+holdSeconds+" שניות");if(elapsed>=holdSeconds){steadyDone=true;holdStatus.setText("המשימה הושלמה ✓");checkDone();}}else holdStatus.setText("יש להחזיק את המכשיר ישר…");if(!steadyDone)handler.postDelayed(this,200);}};
    TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.rgb(25,35,55));t.setPadding(0,8,0,8);return t;}
    LinearLayout card(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(20,16,20,16);l.setBackgroundColor(Color.WHITE);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,14);l.setLayoutParams(p);return l;}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED|android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);getWindow().setStatusBarColor(Color.rgb(245,247,251));getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);build();}
    void build(){
        android.content.SharedPreferences p=getSharedPreferences(MainActivity.PREF,0);holdSeconds=p.getInt("seconds",5);requiredShakes=p.getInt("shakeCount",10);
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(22,28,22,24);root.setBackgroundColor(Color.rgb(245,247,251));
        TextView title=label("בוקר טוב! הגיע הזמן לקום ☀",27);title.setTypeface(null,1);root.addView(title);root.addView(label("השלימו את כל המשימות כדי לכבות את הצלצול.",15));
        ScrollView sc=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(1);
        if(p.getBoolean("math",true)){LinearLayout c=card();c.addView(label("①  אתגר חשבון",19));Random r=new Random();int x=3+r.nextInt(8),y=2+r.nextInt(9);answer=x+y;c.addView(label(x+" + "+y+" = ?",24));EditText input=new EditText(this);input.setInputType(2);input.setSingleLine(true);input.setHint("התשובה");c.addView(input);Button b=new Button(this);b.setText("בדיקת תשובה");c.addView(b);TextView status=label("",14);c.addView(status);b.setOnClickListener(v->{if(input.getText().toString().equals(""+answer)){mathDone=true;status.setText("הושלם ✓");b.setEnabled(false);checkDone();}else status.setText("נסו שוב.");});list.addView(c);}else mathDone=true;
        if(p.getBoolean("phrase",true)){LinearLayout c=card();c.addView(label("②  כתבו את המשפט",19));c.addView(label("אני ער לגמרי",21));EditText input=new EditText(this);input.setSingleLine(true);input.setHint("הקלידו כאן…");c.addView(input);Button b=new Button(this);b.setText("אישור");c.addView(b);TextView status=label("",14);c.addView(status);b.setOnClickListener(v->{if(input.getText().toString().trim().equals("אני ער לגמרי")){phraseDone=true;status.setText("הושלם ✓");b.setEnabled(false);checkDone();}else status.setText("יש להקליד בדיוק: אני ער לגמרי");});list.addView(c);}else phraseDone=true;
        if(p.getBoolean("steady",false)){LinearLayout c=card();c.addView(label("החזיקו את המכשיר ישר",19));c.addView(label("הניחו את המכשיר במצב יציב והחזיקו כך למשך "+holdSeconds+" שניות.",14));holdStatus=label("ממתין לחיישן…",15);c.addView(holdStatus);list.addView(c);sm=(android.hardware.SensorManager)getSystemService(SENSOR_SERVICE);accelerometer=sm.getDefaultSensor(android.hardware.Sensor.TYPE_ACCELEROMETER);}else steadyDone=true;
        if(p.getBoolean("shake",false)){LinearLayout c=card();c.addView(label("ניעור המכשיר",19));shakeStatus=label("ניעורים: 0 / "+requiredShakes,16);c.addView(shakeStatus);list.addView(c);sm=(android.hardware.SensorManager)getSystemService(SENSOR_SERVICE);accelerometer=sm.getDefaultSensor(android.hardware.Sensor.TYPE_ACCELEROMETER);}else shakeDone=true;
        list.addView(label("הצלצול ייפסק רק אחרי שכל המשימות יושלמו.",13));sc.addView(list);root.addView(sc);setContentView(root);
        if(sm!=null&&accelerometer!=null){sm.registerListener(this,accelerometer,android.hardware.SensorManager.SENSOR_DELAY_UI);if(holdStatus!=null)handler.post(tick);}checkDone();
    }
    @Override public void onSensorChanged(android.hardware.SensorEvent e){float x=e.values[0],y=e.values[1],z=e.values[2];boolean now=Math.abs(y)>7.0f&&Math.abs(x)<3.0f&&Math.abs(z)<5.0f;if(now&&!stable){stable=true;stableSince=System.currentTimeMillis();}else if(!now){stable=false;stableSince=System.currentTimeMillis();}
        if(shakeStatus!=null){float magnitude=(float)Math.sqrt(x*x+y*y+z*z);long nowMs=System.currentTimeMillis();if(lastMagnitude>0&&Math.abs(magnitude-lastMagnitude)>3.8f&&nowMs-lastShakeAt>450){lastShakeAt=nowMs;shakes++;shakeStatus.setText("ניעורים: "+Math.min(shakes,requiredShakes)+" / "+requiredShakes);if(shakes>=requiredShakes){shakeDone=true;shakeStatus.setText("המשימה הושלמה ✓");checkDone();}}lastMagnitude=magnitude;}}
    @Override public void onAccuracyChanged(android.hardware.Sensor s,int a){}
    void checkDone(){if(mathDone&&phraseDone&&steadyDone&&shakeDone){stopService(new Intent(this,AlarmService.class));if(sm!=null)sm.unregisterListener(this);new AlertDialog.Builder(this).setTitle("כל הכבוד!").setMessage("כל המשימות הושלמו. שיהיה יום מוצלח!").setCancelable(false).setPositiveButton("סיום",(d,w)->finish()).show();}}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(sm!=null)sm.unregisterListener(this);super.onDestroy();}
}
