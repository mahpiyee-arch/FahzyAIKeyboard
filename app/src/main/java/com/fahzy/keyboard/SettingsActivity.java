package com.fahzy.keyboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.Intent;

public class SettingsActivity extends Activity {

    LinearLayout content;
    int white = Color.WHITE;
    int muted = Color.rgb(170,170,185);
    int panel = Color.rgb(30,30,40);
    int accent;

    int dp(int n) {
        return (int)(n * getResources().getDisplayMetrics().density);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        accent = KeyboardPrefs.accent(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(14,14,19));

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18),dp(22),dp(18),dp(35));
        scroll.addView(content);

        TextView title = new TextView(this);
        title.setText("Keyboard Settings");
        title.setTextColor(white);
        title.setTextSize(26);
        title.setTypeface(null,Typeface.BOLD);
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Customize your Fahzy AI Keyboard");
        subtitle.setTextColor(muted);
        subtitle.setTextSize(13);
        subtitle.setPadding(0,dp(5),0,dp(20));
        content.addView(subtitle);

        section("APPEARANCE");
        item("Keyboard Theme", KeyboardPrefs.theme(this),
            () -> chooseTheme());

        item("Keyboard Height",
            KeyboardPrefs.number(this,"height",52) + " dp",
            () -> chooseNumber("height","Keyboard Height",42,75,52));

        item("Key Corner Radius",
            KeyboardPrefs.number(this,"radius",9) + " dp",
            () -> chooseNumber("radius","Key Corner Radius",2,22,9));

        section("KEYBOARD LAYOUT");

        toggle("Number Row","Always show numbers above letters",
            "number_row",false);

        toggle("AI Toolbar","Show AI and clipboard shortcuts",
            "toolbar",true);

        toggle("Emoji Shortcut","Show emoji shortcut",
            "emoji",true);

        toggle("Clipboard Shortcut",
            "Show clipboard toolbar button",
            "clipboard",true);

        section("TYPING EXPERIENCE");

        toggle("Auto Capitalization",
            "Automatically capitalize the first letter",
            "auto_caps",true);

        toggle("Sound on Keypress",
            "Play a sound when pressing keys",
            "sound",false);

        toggle("Vibration on Keypress",
            "Vibrate when pressing keys",
            "vibration",true);

        section("AI FEATURES");

        item("ChatGPT Shortcut","Open ChatGPT from keyboard",
            () -> info("ChatGPT Shortcut",
                "Use the FAHZY AI button on the keyboard to open ChatGPT."));

        item("AI Configuration","API integration",
            () -> info("AI Configuration",
                "AI connection settings will be expanded separately."));

        section("LANGUAGE & PRIVACY");

        item("Language","System default",
            () -> info("Language",
                "The keyboard currently follows the Android system language."));

        item("Privacy","Keyboard privacy information",
            () -> info("Privacy",
                "Fahzy AI Keyboard uses Android's InputMethodService. Text entered through the keyboard is handled by Android and the app."));

        section("ABOUT");

        item("Fahzy AI Keyboard","Version 1.0",
            () -> info("Fahzy AI Keyboard",
                "Your personal Android keyboard."));

        Button reset = new Button(this);
        reset.setText("RESET ALL SETTINGS");
        reset.setTextColor(white);
        reset.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(150,55,65)));
        reset.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Reset settings?")
            .setMessage("All keyboard preferences will return to defaults.")
            .setNegativeButton("CANCEL",null)
            .setPositiveButton("RESET",(a,c) -> {
                getSharedPreferences("keyboard_settings",0)
                    .edit().clear().apply();
                recreate();
            }).show());

        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
            -1,dp(52));
        rp.topMargin = dp(20);
        content.addView(reset,rp);

        setContentView(scroll);
    }

    void section(String name) {
        TextView t = new TextView(this);
        t.setText(name);
        t.setTextColor(accent);
        t.setTextSize(12);
        t.setTypeface(null,Typeface.BOLD);
        t.setPadding(dp(3),dp(17),0,dp(9));
        content.addView(t);
    }

    void item(String name,String detail,Runnable action) {
        LinearLayout box = new LinearLayout(this);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(15),dp(12),dp(12),dp(12));
        box.setBackground(shape(panel,14));
        box.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText(name);
        title.setTextColor(white);
        title.setTextSize(15);

        TextView desc = new TextView(this);
        desc.setText(detail);
        desc.setTextColor(muted);
        desc.setTextSize(12);
        desc.setPadding(0,dp(4),0,0);

        texts.addView(title);
        texts.addView(desc);

        TextView arrow = new TextView(this);
        arrow.setText("›");
        arrow.setTextSize(27);
        arrow.setTextColor(accent);

        box.addView(texts,new LinearLayout.LayoutParams(0,-2,1));
        box.addView(arrow);

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.bottomMargin = dp(7);
        content.addView(box,p);
        box.setOnClickListener(v -> action.run());
    }

    void toggle(String name,String desc,String key,boolean def) {
        LinearLayout box = new LinearLayout(this);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(15),dp(9),dp(10),dp(9));
        box.setBackground(shape(panel,14));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText(name);
        title.setTextColor(white);
        title.setTextSize(15);

        TextView detail = new TextView(this);
        detail.setText(desc);
        detail.setTextColor(muted);
        detail.setTextSize(11);

        texts.addView(title);
        texts.addView(detail);

        Switch sw = new Switch(this);
        sw.setChecked(KeyboardPrefs.enabled(this,key,def));
        sw.setOnCheckedChangeListener((button,checked) ->
            KeyboardPrefs.set(this,key,checked));

        box.addView(texts,new LinearLayout.LayoutParams(0,-2,1));
        box.addView(sw);

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.bottomMargin = dp(7);
        content.addView(box,p);
    }

    void chooseTheme() {
        String[] themes = {
            "Dark","Light","Purple","Blue","Green","OLED"
        };

        new AlertDialog.Builder(this)
            .setTitle("Choose Keyboard Theme")
            .setSingleChoiceItems(themes,
                java.util.Arrays.asList(themes)
                    .indexOf(KeyboardPrefs.theme(this)),
                (dialog,which) -> {
                    KeyboardPrefs.setTheme(this,themes[which]);
                    dialog.dismiss();
                    recreate();
                })
            .setNegativeButton("CANCEL",null)
            .show();
    }

    void chooseNumber(String key,String title,int min,int max,int def) {
        int current = KeyboardPrefs.number(this,key,def);

        LinearLayout box = new LinearLayout(this);
        box.setPadding(dp(20),dp(15),dp(20),dp(5));
        box.setOrientation(LinearLayout.VERTICAL);

        TextView value = new TextView(this);
        value.setText(current + " dp");
        value.setTextColor(white);
        value.setTextSize(20);
        value.setGravity(Gravity.CENTER);

        SeekBar seek = new SeekBar(this);
        seek.setMax(max-min);
        seek.setProgress(current-min);

        seek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s,int p,boolean user) {
                    value.setText((p+min)+" dp");
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            });

        box.addView(value);
        box.addView(seek);

        new AlertDialog.Builder(this)
            .setTitle(title)
            .setView(box)
            .setNegativeButton("CANCEL",null)
            .setPositiveButton("SAVE",(d,w) -> {
                KeyboardPrefs.setNumber(this,key,
                    seek.getProgress()+min);
                recreate();
            }).show();
    }

    void info(String title,String message) {
        new AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK",null)
            .show();
    }
}
