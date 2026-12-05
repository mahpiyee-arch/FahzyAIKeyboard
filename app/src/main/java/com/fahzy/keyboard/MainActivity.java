package com.fahzy.keyboard;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.Context;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.graphics.Color;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(30,50,30,30);
        layout.setBackgroundColor(Color.rgb(10,10,14));

        TextView title = new TextView(this);
        title.setText("FAHZY AI KEYBOARD");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);

        TextView info = new TextView(this);
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(15);
        info.setText(
            "\nYour personal AI keyboard.\n\n" +
            "Dark edition\n" +
            "ChatGPT shortcut\n" +
            "Android native keyboard"
        );

        Button enable = new Button(this);
        enable.setText("ENABLE KEYBOARD");
        enable.setOnClickListener(v ->
            startActivity(new Intent(
                "android.settings.INPUT_METHOD_SETTINGS"
            ))
        );

        Button select = new Button(this);
        select.setText("SELECT KEYBOARD");
        select.setOnClickListener(v ->
            ((InputMethodManager)getSystemService(
                Context.INPUT_METHOD_SERVICE
            )).showInputMethodPicker()
        );

        layout.addView(title);
        layout.addView(info);
        layout.addView(enable);
        layout.addView(select);

        setContentView(layout);
    }
}
