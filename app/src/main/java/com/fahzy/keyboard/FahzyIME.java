package com.fahzy.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.view.inputmethod.InputConnection;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import android.os.*;
import android.media.AudioManager;

public class FahzyIME extends InputMethodService {

    LinearLayout root;
    boolean shift = false;

    int bg,key,purple,height,radius;
    int dp(float n) {
        return (int)(n*getResources().getDisplayMetrics().density);
    }

    void loadSettings() {
        bg = KeyboardPrefs.background(this);
        key = KeyboardPrefs.keyColor(this);
        purple = KeyboardPrefs.accent(this);
        height = KeyboardPrefs.number(this,"height",52);
        radius = KeyboardPrefs.number(this,"radius",9);
    }

    @Override
    public View onCreateInputView() {
        loadSettings();

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(4),dp(6),dp(4),dp(6));
        root.setBackgroundColor(bg);

        if (KeyboardPrefs.enabled(this,"toolbar",true)) {
            LinearLayout toolbar = new LinearLayout(this);
            button(toolbar,"✦ FAHZY AI",purple,2,this::openChatGPT);
            button(toolbar,"COPY",key,1,this::copyText);

            if (KeyboardPrefs.enabled(this,"emoji",true)) {
                button(toolbar,"☺",key,1,() -> type("😊"));
            }

            root.addView(toolbar,row(42));
        }

        if (KeyboardPrefs.enabled(this,"number_row",false)) {
            addRow("1234567890");
        }

        addRow("qwertyuiop");
        addRow("asdfghjkl");

        LinearLayout third = new LinearLayout(this);

        button(third,"⇧",purple,13,() -> {
            shift = !shift;
            refresh();
        });

        for(char c : "zxcvbnm".toCharArray()) {
            String s = String.valueOf(c);
            button(third,shift?s.toUpperCase():s,key,10,
                () -> type(s));
        }

        button(third,"⌫",purple,13,() -> {
            InputConnection ic = getCurrentInputConnection();
            if(ic != null) ic.deleteSurroundingText(1,0);
        });

        root.addView(third,row(height));

        LinearLayout bottom = new LinearLayout(this);
        button(bottom,"?123",key,14,() -> type("?"));
        button(bottom,",",key,8,() -> type(","));
        button(bottom,"SPACE",key,45,() -> type(" "));
        button(bottom,".",key,8,() -> type("."));
        button(bottom,"↵",purple,15,() -> type("\n"));

        root.addView(bottom,row(height));

        return root;
    }

    LinearLayout.LayoutParams row(int h) {
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,dp(h));
        p.setMargins(0,dp(2),0,dp(2));
        return p;
    }

    void button(LinearLayout parent,String text,
                int color,int weight,Runnable action) {

        TextView b = new TextView(this);
        b.setText(text);
        b.setTextColor(
            KeyboardPrefs.theme(this).equals("Light")
                ? Color.rgb(25,25,35) : Color.WHITE);
        b.setTextSize(14);
        b.setGravity(Gravity.CENTER);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        b.setBackground(shape);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0,-1,weight);
        p.setMargins(dp(2),dp(2),dp(2),dp(2));

        parent.addView(b,p);

        b.setOnClickListener(v -> {
            if (KeyboardPrefs.enabled(this,"sound",false)) {
                v.playSoundEffect(
                    android.view.SoundEffectConstants.CLICK);
            }

            if (KeyboardPrefs.enabled(this,"vibration",true)) {
                try {
                    Vibrator vibrator = (Vibrator)
                        getSystemService(VIBRATOR_SERVICE);

                    if (vibrator != null && vibrator.hasVibrator()) {
                        if (Build.VERSION.SDK_INT >= 26) {
                            vibrator.vibrate(
                                VibrationEffect.createOneShot(
                                    20,VibrationEffect.DEFAULT_AMPLITUDE));
                        } else {
                            vibrator.vibrate(20);
                        }
                    }
                } catch(Exception ignored) {}
            }

            action.run();
        });
    }

    void addRow(String letters) {
        LinearLayout r = new LinearLayout(this);

        for(char c : letters.toCharArray()) {
            String s = String.valueOf(c);
            button(r,shift?s.toUpperCase():s,key,10,
                () -> type(s));
        }

        root.addView(r,row(height));
    }

    void refresh() {
        setInputView(onCreateInputView());
    }

    void type(String value) {
        InputConnection ic = getCurrentInputConnection();

        if(ic != null) {
            boolean caps = shift ||
                (KeyboardPrefs.enabled(this,"auto_caps",true)
                && value.length()==1
                && ic.getTextBeforeCursor(1,0).length()==0);

            ic.commitText(
                caps ? value.toUpperCase() : value,1);
        }

        if(shift && value.length()==1) {
            shift = false;
            refresh();
        }
    }

    void copyText() {
        InputConnection ic = getCurrentInputConnection();
        if(ic == null) return;

        CharSequence text = ic.getTextBeforeCursor(500,0);
        if(text != null) {
            android.content.ClipboardManager cm =
                (android.content.ClipboardManager)
                getSystemService(CLIPBOARD_SERVICE);

            cm.setPrimaryClip(
                ClipData.newPlainText("Fahzy AI",text));

            Toast.makeText(this,"Copied!",
                Toast.LENGTH_SHORT).show();
        }
    }

    void openChatGPT() {
        copyText();

        Intent i = getPackageManager()
            .getLaunchIntentForPackage("com.openai.chatgpt");

        if(i == null) {
            i = new Intent(Intent.ACTION_VIEW,
                android.net.Uri.parse("https://chatgpt.com"));
        }

        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
    }
}
