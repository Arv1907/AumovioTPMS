package com.example.tpms4w;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String CHANNEL="tpms_alerts";
    private float low=28f, high=38f, target=33f;
    private float fl=33f, rr=33f, flTemp=29f, rrTemp=31f;
    private LinearLayout main, flCard, rrCard, assistant;
    private TextView flValue, rrValue, flStatus, rrStatus, flT, rrT, guidance, headline;
    private boolean lastFlAlert=false, lastRrAlert=false;
    private int blue=Color.rgb(25, 98, 230), ink=Color.rgb(19,32,58), muted=Color.rgb(102,116,137);

    @Override public void onCreate(Bundle b){super.onCreate(b);createChannel();requestNotificationPermission();loadSettings();buildUI();update();}
    private int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
    private void space(LinearLayout l,int h){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private void buildUI(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(Color.rgb(244,247,252));
        main=column();pad(main,20,30,20,30);scroll.addView(main);setContentView(scroll);
        TextView eyebrow=text("AUMOVIO INSPIRED  •  DEMO",11,blue,true);main.addView(eyebrow);space(main,8);
        main.addView(text("Tire Intelligence",29,ink,true));main.addView(text("4W TPMS  |  Front Left + Rear Right",14,muted,false));space(main,12);
        LinearLayout tabs=new LinearLayout(this);main.addView(tabs);Button dashboardTab=new Button(this);dashboardTab.setText("Dashboard");tabs.addView(dashboardTab,new LinearLayout.LayoutParams(0,dp(50),1));Button settingsTab=new Button(this);settingsTab.setText("Settings ⚙");tabs.addView(settingsTab,new LinearLayout.LayoutParams(0,dp(50),1));dashboardTab.setOnClickListener(v->{buildUI();update();});settingsTab.setOnClickListener(v->showSettings());space(main,20);
        headline=text("●  All monitored tires normal",15,Color.rgb(11,112,80),true);pad(headline,16,15,16,15);headline.setBackground(bg(Color.rgb(224,248,239),14));main.addView(headline);space(main,20);
        TextView carTitle=text("LIVE VEHICLE VIEW",12,muted,true);main.addView(carTitle);space(main,10);
        LinearLayout carPanel=column();pad(carPanel,18,18,18,18);carPanel.setBackground(bg(Color.WHITE,20));main.addView(carPanel);
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);carPanel.addView(row);
        flCard=tireCard("FL  •  FRONT LEFT",true);row.addView(flCard,new LinearLayout.LayoutParams(0,dp(175),1));
        LinearLayout car=column();car.setGravity(Gravity.CENTER);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(74),dp(175));cp.setMargins(dp(8),0,dp(8),0);row.addView(car,cp);
        TextView hood=text("▲",24,blue,true);hood.setGravity(Gravity.CENTER);car.addView(hood);
        TextView body=text("▰\n\n▰",34,ink,true);body.setGravity(Gravity.CENTER);body.setBackground(bg(Color.rgb(226,235,249),24));car.addView(body,new LinearLayout.LayoutParams(dp(66),dp(116)));
        TextView rear=text("REAR",9,muted,true);rear.setGravity(Gravity.CENTER);car.addView(rear);
        rrCard=tireCard("RR  •  REAR RIGHT",false);row.addView(rrCard,new LinearLayout.LayoutParams(0,dp(175),1));
        space(main,22);main.addView(text("Tire Filling Assistant",22,ink,true));space(main,6);main.addView(text(String.format(Locale.US,"Configured filling target: %.1f PSI",target),13,muted,false));space(main,12);
        assistant=column();pad(assistant,18,18,18,18);assistant.setBackground(bg(Color.WHITE,18));main.addView(assistant);
        guidance=text("",16,ink,true);assistant.addView(guidance);space(assistant,8);
        assistant.addView(text("Fill or release air until the target is reached. Check vehicle placard for actual specification.",12,muted,false));
        space(main,22);main.addView(text("DEMO SENSOR CONTROLS",12,muted,true));space(main,8);
        main.addView(text("Move sliders to simulate incoming pressure readings and test alerts.",12,muted,false));space(main,10);
        addSlider("FL pressure",true);addSlider("RR pressure",false);
        space(main,12);Button reset=new Button(this);reset.setText("RESET DEMO TO NORMAL");reset.setOnClickListener(v->{fl=33;rr=33;flTemp=29;rrTemp=31;lastFlAlert=false;lastRrAlert=false;buildUI();update();});main.addView(reset);
        space(main,15);main.addView(text("Prototype: values are simulated. No BLE sensor connection is implemented.",12,muted,false));
    }
    private LinearLayout tireCard(String label,boolean front){
        LinearLayout c=column();pad(c,10,13,10,10);c.setBackground(bg(Color.rgb(245,249,255),14));
        TextView title=text(label,10,muted,true);c.addView(title);space(c,12);
        TextView value=text("33.0",28,ink,true);c.addView(value);c.addView(text("PSI",11,muted,true));space(c,8);
        TextView temp=text("29°C",15,ink,false);c.addView(temp);space(c,8);
        TextView status=text("NORMAL",11,Color.rgb(10,120,80),true);c.addView(status);
        if(front){flValue=value;flT=temp;flStatus=status;}else{rrValue=value;rrT=temp;rrStatus=status;}
        return c;
    }
    private void addSlider(String label,boolean front){
        LinearLayout box=column();pad(box,12,8,12,8);box.setBackground(bg(Color.WHITE,14));
        TextView heading=text(label,14,ink,true);box.addView(heading);
        SeekBar bar=new SeekBar(this);bar.setMax(300);bar.setProgress(Math.round(((front?fl:rr)-15)*10));box.addView(bar);
        TextView val=text(String.format(Locale.US,"%.1f PSI",front?fl:rr),13,blue,true);box.addView(val);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}public void onProgressChanged(SeekBar b,int p,boolean user){if(!user)return;float pressure=15+p/10f;if(front)fl=pressure;else rr=pressure;val.setText(String.format(Locale.US,"%.1f PSI",pressure));update();}});
        main.addView(box);space(main,8);
    }
    private String state(float p){return p<low?"LOW PRESSURE":p>high?"HIGH PRESSURE":"NORMAL";}
    private void update(){
        flValue.setText(String.format(Locale.US,"%.1f",fl));rrValue.setText(String.format(Locale.US,"%.1f",rr));
        flT.setText(String.format(Locale.US,"%.0f°C",flTemp));rrT.setText(String.format(Locale.US,"%.0f°C",rrTemp));
        String fs=state(fl),rs=state(rr);flStatus.setText(fs);rrStatus.setText(rs);
        boolean fa=!fs.equals("NORMAL"),ra=!rs.equals("NORMAL");
        flStatus.setTextColor(fa?Color.rgb(199,58,38):Color.rgb(10,120,80));rrStatus.setTextColor(ra?Color.rgb(199,58,38):Color.rgb(10,120,80));
        flCard.setBackground(bg(fa?Color.rgb(255,235,230):Color.rgb(245,249,255),14));rrCard.setBackground(bg(ra?Color.rgb(255,235,230):Color.rgb(245,249,255),14));
        if(fa||ra){headline.setText("⚠  Tire pressure alert: "+(fa?"FL "+fs:" ")+(ra?"  RR "+rs:""));headline.setTextColor(Color.rgb(170,53,34));headline.setBackground(bg(Color.rgb(255,235,230),14));}
        else{headline.setText("●  All monitored tires normal");headline.setTextColor(Color.rgb(11,112,80));headline.setBackground(bg(Color.rgb(224,248,239),14));}
        guidance.setText("FL: "+fillText(fl)+"\nRR: "+fillText(rr));
        if(fa&&!lastFlAlert)notifyAlert(101,"FL",fs,fl);if(ra&&!lastRrAlert)notifyAlert(102,"RR",rs,rr);
        lastFlAlert=fa;lastRrAlert=ra;
    }
    private String fillText(float p){float diff=Math.abs(target-p);if(diff<0.5f)return "Target reached ✓";return (p<target?"Add ":"Release ")+String.format(Locale.US,"%.1f PSI",diff);}

    private void loadSettings(){android.content.SharedPreferences prefs=getSharedPreferences("tpms_settings",MODE_PRIVATE);low=prefs.getFloat("low",28f);high=prefs.getFloat("high",38f);target=prefs.getFloat("target",33f);}
    private EditText numericField(String title,float value,LinearLayout parent){
        TextView label=text(title,14,ink,true);parent.addView(label);
        EditText input=new EditText(this);input.setSingleLine(true);input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);input.setText(String.format(Locale.US,"%.1f",value));parent.addView(input);space(parent,12);return input;
    }
    private void showSettings(){
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(Color.rgb(244,247,252));LinearLayout page=column();pad(page,20,30,20,30);scroll.addView(page);setContentView(scroll);
        page.addView(text("TPMS Settings",28,ink,true));space(page,8);page.addView(text("Configure alert thresholds and tire filling guidance (PSI)",14,muted,false));space(page,18);
        Button back=new Button(this);back.setText("← Dashboard");back.setOnClickListener(v->{buildUI();update();});page.addView(back);space(page,16);
        LinearLayout card=column();pad(card,18,18,18,18);card.setBackground(bg(Color.WHITE,18));page.addView(card);
        EditText lowInput=numericField("Low pressure warning below (PSI)",low,card);
        EditText highInput=numericField("High pressure warning above (PSI)",high,card);
        EditText targetInput=numericField("Tire filling target (PSI)",target,card);
        TextView error=text("",13,Color.rgb(180,45,35),false);card.addView(error);space(card,8);
        Button save=new Button(this);save.setText("SAVE SETTINGS");card.addView(save);
        save.setOnClickListener(v->{try{
            float l=Float.parseFloat(lowInput.getText().toString().trim()),h=Float.parseFloat(highInput.getText().toString().trim()),t=Float.parseFloat(targetInput.getText().toString().trim());
            if(!Float.isFinite(l)||!Float.isFinite(h)||!Float.isFinite(t)||l<1||h>100||l>=h||t<=l||t>=h){error.setText("Enter 1–100 PSI values with low < filling target < high.");return;}
            low=l;high=h;target=t;getSharedPreferences("tpms_settings",MODE_PRIVATE).edit().putFloat("low",low).putFloat("high",high).putFloat("target",target).apply();
            lastFlAlert=false;lastRrAlert=false;buildUI();update();Toast.makeText(this,"Settings saved",Toast.LENGTH_SHORT).show();
        }catch(NumberFormatException ex){error.setText("Please enter valid numeric values.");}});
        space(page,16);page.addView(text("Settings are saved on this device and used for both FL and RR. Always follow the vehicle manufacturer's cold tire pressure recommendations.",13,muted,false));
    }
    private void createChannel(){if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel(CHANNEL,"Tire pressure alerts",NotificationManager.IMPORTANCE_HIGH);c.setDescription("Low and high tire pressure notifications");getSystemService(NotificationManager.class).createNotificationChannel(c);}}
    private void requestNotificationPermission(){if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},10);}
    private void notifyAlert(int id,String tire,String status,float pressure){
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return;
        Intent intent=new Intent(this,MainActivity.class);PendingIntent pi=PendingIntent.getActivity(this,id,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_alert).setContentTitle("TPMS: "+tire+" "+status).setContentText(String.format(Locale.US,"%s pressure %.1f PSI. Check tire safely.",tire,pressure)).setAutoCancel(true).setContentIntent(pi).build();
        getSystemService(NotificationManager.class).notify(id,n);
    }
}
