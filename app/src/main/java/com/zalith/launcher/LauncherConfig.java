package com.zalith.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

public final class LauncherConfig {
    public static final String PREFS = "zalith_launcher";

    public static int ramMb(Context c) { return sp(c).getInt("ram", 2048); }
    public static void setRamMb(Context c, int v) { sp(c).edit().putInt("ram", v).apply(); }

    public static long playMillis(Context c) { return sp(c).getLong("play", 0L); }
    public static void addPlayMillis(Context c, long ms) { sp(c).edit().putLong("play", playMillis(c) + ms).apply(); }

    public static String renderer(Context c) { return sp(c).getString("renderer", "MobileGL"); }
    public static void setRenderer(Context c, String v) { sp(c).edit().putString("renderer", v).apply(); }

    public static String username(Context c) { return sp(c).getString("user", "Steve"); }
    public static void setUsername(Context c, String v) { sp(c).edit().putString("user", v).apply(); }

    // controls: [ {name, key, keyLabel, alpha, size}, ... ]
    public static JSONArray controls(Context c) {
        String raw = sp(c).getString("controls", null);
        if (raw != null) {
            try { return new JSONArray(raw); } catch (Exception ignored) {}
        }
        JSONArray arr = new JSONArray();
        String[][] defs = {
            {"WASD", "W"}, {"Прыжок", "Space"}, {"Присесть", "LeftShift"},
            {"Атака", "MouseLeft"}, {"Использовать", "MouseRight"},
            {"Инвентарь", "E"}, {"Список", "Tab"}
        };
        for (String[] d : defs) {
            try {
                JSONObject o = new JSONObject();
                o.put("name", d[0]); o.put("key", d[1]); o.put("label", d[0]);
                o.put("alpha", 0.55); o.put("size", 56);
                arr.put(o);
            } catch (Exception ignored) {}
        }
        return arr;
    }
    public static void setControls(Context c, JSONArray arr) { sp(c).edit().putString("controls", arr.toString()).apply(); }

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
    private LauncherConfig() {}
}
