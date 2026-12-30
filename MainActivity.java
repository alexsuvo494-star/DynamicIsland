package com.example.dynamicisland;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28,40,28,24);
        root.setBackgroundColor(0xFFF4F4F4);

        TextView title = new TextView(this);
        title.setText("Dynamic Island Battery");
        title.setTextSize(24); title.setTextColor(0xFF111111);
        root.addView(title);

        TextView info = new TextView(this);
        info.setText("Minimal iPhone-style black island showing only your phone battery. Adjust its size below.");
        info.setTextSize(15); info.setPadding(0,16,0,20);
        root.addView(info);

        addSlider(root, "Island width", 120, 280, 190);
        addSlider(root, "Island height", 30, 90, 48);
        addSlider(root, "Top position", 0, 100, 12);

        Button overlay = new Button(this);
        overlay.setText("Allow overlay & show Island");
        overlay.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } else startService(new Intent(this, IslandService.class));
        });
        root.addView(overlay);

        Button hide = new Button(this);
        hide.setText("Hide Island");
        hide.setOnClickListener(v -> stopService(new Intent(this, IslandService.class)));
        root.addView(hide);

        TextView note = new TextView(this);
        note.setText("\nNote: Android/Realme system restrictions may prevent overlays on the lock screen. This app does not control other apps.");
        note.setTextSize(12);
        root.addView(note);

        setContentView(root);
    }

    void addSlider(LinearLayout root, String label, int min, int max, int value) {
        TextView t = new TextView(this); t.setText(label); t.setTextSize(14);
        root.addView(t);
        SeekBar s = new SeekBar(this); s.setMax(max-min); s.setProgress(value-min);
        root.addView(s);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean user) {
                IslandService.width = label.equals("Island width") ? p+min : IslandService.width;
                IslandService.height = label.equals("Island height") ? p+min : IslandService.height;
                IslandService.top = label.equals("Top position") ? p+min : IslandService.top;
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
    }
}
