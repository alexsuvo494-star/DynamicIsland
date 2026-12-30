package com.example.dynamicisland;

import android.app.Service;
import android.content.*;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;

public class IslandService extends Service {
    public static int width=190, height=48, top=12;
    WindowManager wm;
    View island;
    TextView battery;
    BroadcastReceiver receiver;

    @Override public void onCreate() {
        super.onCreate();
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        LinearLayout box=new LinearLayout(this);
        box.setGravity(Gravity.CENTER);
        box.setPadding(18,4,18,4);
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(Color.BLACK); bg.setCornerRadius(1000);
        box.setBackground(bg);
        battery=new TextView(this);
        battery.setTextColor(Color.WHITE); battery.setTextSize(13);
        battery.setText("Battery --%");
        box.addView(battery);
        island=box;

        int type=Build.VERSION.SDK_INT>=26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
            WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams lp=new WindowManager.LayoutParams(width,height,type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        lp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;
        lp.y=top;
        try { wm.addView(island,lp); } catch(Exception e) { stopSelf(); return; }

        receiver=new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) {
                int level=i.getIntExtra("level",-1);
                int scale=i.getIntExtra("scale",100);
                if(level>=0) battery.setText("⚡ "+Math.round(level*100f/scale)+"%");
            }
        };
        registerReceiver(receiver,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }
    @Override public int onStartCommand(Intent i,int f,int id) {
        if(island!=null) {
            try {
                WindowManager.LayoutParams lp=(WindowManager.LayoutParams)island.getLayoutParams();
                lp.width=width; lp.height=height; lp.y=top; wm.updateViewLayout(island,lp);
            } catch(Exception ignored) {}
        }
        return START_STICKY;
    }
    @Override public void onDestroy() {
        if(receiver!=null) try { unregisterReceiver(receiver); } catch(Exception ignored) {}
        if(island!=null) try { wm.removeView(island); } catch(Exception ignored) {}
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i) { return null; }
}
