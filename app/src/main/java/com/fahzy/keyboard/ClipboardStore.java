package com.fahzy.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import java.util.ArrayList;

public class ClipboardStore {

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("fahzy_clipboard",0);
    }

    public static ArrayList<String> get(Context c) {
        ArrayList<String> result = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(
                prefs(c).getString("history","[]")
            );
            for(int i=0;i<arr.length();i++) {
                result.add(arr.getString(i));
            }
        } catch(Exception ignored) {}
        return result;
    }

    public static void add(Context c,String value) {
        if(value == null || value.trim().isEmpty()) return;

        ArrayList<String> list = get(c);
        list.remove(value);
        list.add(0,value);

        JSONArray arr = new JSONArray();
        for(int i=0;i<Math.min(list.size(),30);i++) {
            arr.put(list.get(i));
        }

        prefs(c).edit().putString("history",arr.toString()).apply();
    }

    public static void clear(Context c) {
        prefs(c).edit().remove("history").apply();
    }
}
