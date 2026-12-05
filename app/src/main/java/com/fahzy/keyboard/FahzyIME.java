package com.fahzy.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.view.inputmethod.InputConnection;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;

public class FahzyIME extends InputMethodService {

    LinearLayout root;
    boolean shift = false;

    int bg = Color.rgb(10,10,14);
    int key = Color.rgb(35,35,44);
    int purple = Color.rgb(125,85,255);

    int dp(int n) {
        return (int)(n * getResources().getDisplayMetrics().density);
    }

    @Override
    public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(4,8,4,8);
        root.setBackgroundColor(bg);

        LinearLayout toolbar = new LinearLayout(this);

        button(toolbar,"✦ FAHZY AI",purple,2, this::openChatGPT);
        button(toolbar,"COPY",key,1,this::copyText);

        root.addView(toolbar,row());

        addRow("qwertyuiop");
        addRow("asdfghjkl");

        LinearLayout r = new LinearLayout(this);

        button(r,"⇧",purple,13,() -> {
            shift = !shift;
            updateShift();
        });

        for(char c : "zxcvbnm".toCharArray()) {
            String s = String.valueOf(c);
            button(r,shift ? s.toUpperCase() : s,key,10,
                () -> type(s));
        }

        button(r,"⌫",purple,13,() -> {
            InputConnection ic = getCurrentInputConnection();
            if(ic != null) ic.deleteSurroundingText(1,0);
        });

        root.addView(r,row());

        LinearLayout bottom = new LinearLayout(this);

        button(bottom,"?123",key,14,() -> type("?"));
        button(bottom,",",key,8,() -> type(","));
        button(bottom,"SPACE",key,45,() -> type(" "));
        button(bottom,".",key,8,() -> type("."));
        button(bottom,"↵",purple,15,() -> type("\n"));

        root.addView(bottom,row());

        return root;
    }

    LinearLayout.LayoutParams row() {
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,dp(48));
        p.setMargins(0,dp(3),0,dp(3));
        return p;
    }

    void button(LinearLayout parent,String text,
                int color,int weight,Runnable action) {

        TextView b = new TextView(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setGravity(Gravity.CENTER);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(9));
        b.setBackground(shape);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0,-1,weight);
        p.setMargins(dp(2),dp(2),dp(2),dp(2));

        parent.addView(b,p);
        b.setOnClickListener(v -> action.run());
    }

    void addRow(String letters) {
        LinearLayout r = new LinearLayout(this);

        for(char c : letters.toCharArray()) {
            String s = String.valueOf(c);
            button(r,shift ? s.toUpperCase() : s,key,10,
                () -> type(s));
        }

        root.addView(r,row());
    }

    void updateShift() {
        setInputView(onCreateInputView());
    }

    void type(String value) {
        InputConnection ic = getCurrentInputConnection();

        if(ic != null) {
            ic.commitText(
                shift ? value.toUpperCase() : value,1
            );
        }

        if(shift && value.length() == 1) {
            shift = false;
            updateShift();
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
                ClipData.newPlainText("Fahzy AI",text)
            );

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
