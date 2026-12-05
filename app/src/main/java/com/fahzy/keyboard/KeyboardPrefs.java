package com.fahzy.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public class KeyboardPrefs {
    private static SharedPreferences get(Context c) {
        return c.getSharedPreferences("keyboard_settings", Context.MODE_PRIVATE);
    }

    public static String theme(Context c) {
        return get(c).getString("theme", "Dark");
    }

    public static int background(Context c) {
        switch (theme(c)) {
            case "Light": return Color.rgb(245,245,250);
            case "Purple": return Color.rgb(35,20,55);
            case "Blue": return Color.rgb(12,28,48);
            case "Green": return Color.rgb(15,38,30);
            case "OLED": return Color.BLACK;
            default: return Color.rgb(15,15,20);
        }
    }

    public static int keyColor(Context c) {
        switch (theme(c)) {
            case "Light": return Color.rgb(220,222,230);
            case "Purple": return Color.rgb(80,55,115);
            case "Blue": return Color.rgb(35,60,90);
            case "Green": return Color.rgb(35,70,55);
            case "OLED": return Color.rgb(28,28,28);
            default: return Color.rgb(42,42,52);
        }
    }

    public static int accent(Context c) {
        switch (theme(c)) {
            case "Light": return Color.rgb(90,75,220);
            case "Purple": return Color.rgb(175,115,255);
            case "Blue": return Color.rgb(70,155,255);
            case "Green": return Color.rgb(70,200,140);
            case "OLED": return Color.rgb(150,110,255);
            default: return Color.rgb(135,100,255);
        }
    }

    public static boolean enabled(Context c, String key, boolean def) {
        return get(c).getBoolean(key, def);
    }

    public static void set(Context c, String key, boolean value) {
        get(c).edit().putBoolean(key, value).apply();
    }

    public static int number(Context c, String key, int def) {
        return get(c).getInt(key, def);
    }

    public static void setNumber(Context c, String key, int value) {
        get(c).edit().putInt(key, value).apply();
    }

    public static void setTheme(Context c, String value) {
        get(c).edit().putString("theme", value).apply();
    }
}
