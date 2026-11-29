package com.example.amlich;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class EventStore {
    private static final String PREFS = "amlich_events";
    private static final String KEY = "list";

    public static class Ev {
        public long id;
        public String title = "";
        public int day = 1;
        public int month = 1;
        public int year = 0;          // chỉ dùng khi yearly = false
        public boolean yearly = true;
        public int before = 0;        // -1: không nhắc, 0: đúng ngày, n: trước n ngày
        public int hour = 7;
        public int minute = 0;
    }

    public static List<Ev> load(Context c) {
        List<Ev> out = new ArrayList<>();
        try {
            String s = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]");
            JSONArray a = new JSONArray(s);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Ev e = new Ev();
                e.id = o.getLong("id");
                e.title = o.optString("title", "");
                e.day = o.optInt("day", 1);
                e.month = o.optInt("month", 1);
                e.year = o.optInt("year", 0);
                e.yearly = o.optBoolean("yearly", true);
                e.before = o.optInt("before", 0);
                e.hour = o.optInt("hour", 7);
                e.minute = o.optInt("minute", 0);
                out.add(e);
            }
        } catch (JSONException ignored) {
        }
        return out;
    }

    public static void save(Context c, List<Ev> list) {
        JSONArray a = new JSONArray();
        try {
            for (Ev e : list) {
                JSONObject o = new JSONObject();
                o.put("id", e.id);
                o.put("title", e.title);
                o.put("day", e.day);
                o.put("month", e.month);
                o.put("year", e.year);
                o.put("yearly", e.yearly);
                o.put("before", e.before);
                o.put("hour", e.hour);
                o.put("minute", e.minute);
                a.put(o);
            }
        } catch (JSONException ignored) {
        }
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, a.toString()).apply();
    }
}
