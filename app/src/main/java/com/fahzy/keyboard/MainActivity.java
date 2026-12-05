package com.fahzy.keyboard;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.Context;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;

public class MainActivity extends Activity {

    int dp(int n) {
        return (int)(n*getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(24),dp(45),dp(24),dp(25));
        layout.setBackgroundColor(Color.rgb(14,14,19));

        TextView title = new TextView(this);
        title.setText("FAHZY AI KEYBOARD");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setTypeface(null,Typeface.BOLD);

        TextView info = new TextView(this);
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(14);
        info.setText(
            "\nYour personal AI keyboard.\n\n" +
            "• Native Android keyboard\n" +
            "• Multiple keyboard themes\n" +
            "• Custom keyboard settings\n" +
            "• ChatGPT shortcut\n"
        );

        Button enable = new Button(this);
        enable.setText("ENABLE KEYBOARD");
        enable.setOnClickListener(v ->
            startActivity(new Intent(
                "android.settings.INPUT_METHOD_SETTINGS")));

        Button select = new Button(this);
        select.setText("SELECT KEYBOARD");
        select.setOnClickListener(v ->
            ((InputMethodManager)getSystemService(
                Context.INPUT_METHOD_SERVICE
            )).showInputMethodPicker());

        Button settings = new Button(this);
        settings.setText("⚙ KEYBOARD SETTINGS");
        settings.setOnClickListener(v ->
            startActivity(new Intent(this,SettingsActivity.class)));

        Button test = new Button(this);
        test.setText("TEST KEYBOARD");
        test.setOnClickListener(v -> {
            EditText input = new EditText(this);
            input.setHint("Try Fahzy AI Keyboard...");
            new android.app.AlertDialog.Builder(this)
                .setTitle("Keyboard Test")
                .setView(input)
                .setPositiveButton("CLOSE",null)
                .show();
        });

        layout.addView(title);
        layout.addView(info);
        layout.addView(enable);
        layout.addView(select);
        layout.addView(settings);
        layout.addView(test);

        setContentView(layout);
    }
}
