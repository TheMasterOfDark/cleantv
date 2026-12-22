package com.cleantv.home;

import android.content.Context;
import android.content.SharedPreferences;

public final class Prefs {
    public static SharedPreferences get(Context c) {
        return c.getSharedPreferences("cleantv_home", Context.MODE_PRIVATE);
    }

    public static int theme(Context c) {
        return get(c).getInt("theme", 0);
    }

    public static void setTheme(Context c, int t) {
        get(c).edit().putInt("theme", t).apply();
    }

    public static boolean xmas(Context c) {
        return get(c).getBoolean("xmas", true);
    }

    public static void setXmas(Context c, boolean v) {
        get(c).edit().putBoolean("xmas", v).apply();
    }

    public static boolean garland(Context c) {
        return get(c).getBoolean("garland", true);
    }

    public static void setGarland(Context c, boolean v) {
        get(c).edit().putBoolean("garland", v).apply();
    }

    public static boolean snow(Context c) {
        return get(c).getBoolean("snow", true);
    }

    public static void setSnow(Context c, boolean v) {
        get(c).edit().putBoolean("snow", v).apply();
    }

    public static boolean clock24(Context c) {
        return get(c).getBoolean("clock24", true);
    }

    public static void setClock24(Context c, boolean v) {
        get(c).edit().putBoolean("clock24", v).apply();
    }

    public static int dockRows(Context c) {
        return get(c).getInt("dock_rows", 1);
    }

    public static void setDockRows(Context c, int v) {
        get(c).edit().putInt("dock_rows", v).apply();
    }

    public static int snowDensity(Context c) {
        return get(c).getInt("snow_density", 90);
    }

    public static void setSnowDensity(Context c, int v) {
        get(c).edit().putInt("snow_density", v).apply();
    }

    public static int snowSpeed(Context c) {
        return get(c).getInt("snow_speed", 100);
    }

    public static void setSnowSpeed(Context c, int v) {
        get(c).edit().putInt("snow_speed", v).apply();
    }

    public static int garlandPulse(Context c) {
        return get(c).getInt("garland_pulse", 100);
    }

    public static void setGarlandPulse(Context c, int v) {
        get(c).edit().putInt("garland_pulse", v).apply();
    }

    public static int dimLevel(Context c) {
        return get(c).getInt("dim_level", 14);
    }

    public static void setDimLevel(Context c, int v) {
        get(c).edit().putInt("dim_level", v).apply();
    }

    public static boolean adFilterOn(Context c) {
        return get(c).getBoolean("ad_filter", true);
    }

    public static void setAdFilterOn(Context c, boolean v) {
        get(c).edit().putBoolean("ad_filter", v).apply();
    }

    public static String city(Context c) {
        return get(c).getString("city", "");
    }

    public static void setCity(Context c, String v) {
        get(c).edit().putString("city", v).apply();
    }

    public static float cityLat(Context c) {
        return get(c).getFloat("city_lat", Float.NaN);
    }

    public static void setCityLat(Context c, float v) {
        get(c).edit().putFloat("city_lat", v).apply();
    }

    public static float cityLon(Context c) {
        return get(c).getFloat("city_lon", Float.NaN);
    }

    public static void setCityLon(Context c, float v) {
        get(c).edit().putFloat("city_lon", v).apply();
    }

    public static String hiddenApps(Context c) {
        return get(c).getString("hidden_apps", "");
    }

    public static void setHiddenApps(Context c, String v) {
        get(c).edit().putString("hidden_apps", v).apply();
    }

    /** Drops cached weather so a new city shows fresh data immediately. */
    public static void resetWeatherCache(Context c) {
        get(c).edit().remove("wx_text").remove("wx_at").apply();
    }
}
