package com.fahzy.keyboard;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;
import android.content.SharedPreferences;

public class ThemeEditorActivity extends Activity {

    LinearLayout root, preview;
    int bg = Color.rgb(15,15,20);
    int key = Color.rgb(42,42,52);
    int accent = Color.rgb(135,100,255);
    int text = Color.WHITE;

    int dp(int n) {
        return (int)(n*getResources().getDisplayMetrics().density);
    }

    GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(10));
        return d;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        SharedPreferences p = getSharedPreferences(
            "keyboard_settings",0);

        bg = p.getInt("custom_bg",bg);
        key = p.getInt("custom_key",key);
        accent = p.getInt("custom_accent",accent);
        text = p.getInt("custom_text",text);

        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(25),dp(20),dp(30));
        root.setBackgroundColor(Color.rgb(14,14,19));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("Theme Editor");
        title.setTextSize(26);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null,1);
        root.addView(title);

        preview = new LinearLayout(this);
        preview.setOrientation(LinearLayout.VERTICAL);
        preview.setPadding(dp(8),dp(12),dp(8),dp(12));
        preview.setBackground(shape(bg));

        addPreviewRow("q w e r t y u i o p");
        addPreviewRow("a s d f g h j k l");
        addPreviewRow("⇧ z x c v b n m ⌫");
        addPreviewRow("?123       SPACE       ↵");

        root.addView(preview,params(-1,190));

        colorPicker("Background Color",0);
        colorPicker("Key Color",1);
        colorPicker("Accent Color",2);
        colorPicker("Text Color",3);

        Button save = new Button(this);
        save.setText("SAVE CUSTOM THEME");
        save.setOnClickListener(v -> {
            getSharedPreferences("keyboard_settings",0)
                .edit()
                .putString("theme","Custom")
                .putInt("custom_bg",bg)
                .putInt("custom_key",key)
                .putInt("custom_accent",accent)
                .putInt("custom_text",text)
                .apply();

            Toast.makeText(this,"Theme saved!",
                Toast.LENGTH_SHORT).show();
            finish();
        });

        root.addView(save,params(-1,55));
        setContentView(scroll);
    }

    LinearLayout.LayoutParams params(int w,int h) {
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(w,dp(h));
        p.setMargins(0,dp(10),0,dp(10));
        return p;
    }

    void addPreviewRow(String words) {
        TextView t = new TextView(this);
        t.setText(words);
        t.setTextColor(text);
        t.setTextSize(16);
        t.setGravity(Gravity.CENTER);
        t.setBackground(shape(key));
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,dp(37));
        p.setMargins(0,dp(3),0,dp(3));
        preview.addView(t,p);
    }

    void colorPicker(String name,int type) {
        Button b = new Button(this);
        b.setText(name);
        b.setOnClickListener(v -> {
            final String[] colors = {
                "#0F0F14","#252535","#452070",
                "#174B75","#175A42","#000000",
                "#FFFFFF","#FF4081","#00BCD4",
                "#9C27B0","#673AB7","#607D8B"
            };

            new android.app.AlertDialog.Builder(this)
                .setTitle(name)
                .setItems(colors,(dialog,index) -> {
                    int c = Color.parseColor(colors[index]);

                    if(type==0) bg=c;
                    if(type==1) key=c;
                    if(type==2) accent=c;
                    if(type==3) text=c;

                    refreshPreview();
                }).show();
        });
        root.addView(b,params(-1,50));
    }

    void refreshPreview() {
        preview.removeAllViews();
        preview.setBackground(shape(bg));

        addPreviewRow("q w e r t y u i o p");
        addPreviewRow("a s d f g h j k l");
        addPreviewRow("⇧ z x c v b n m ⌫");
        addPreviewRow("?123       SPACE       ↵");
    }
}
