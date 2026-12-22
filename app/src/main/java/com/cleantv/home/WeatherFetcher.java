package com.cleantv.home;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Weather via the free Open-Meteo API. The city is a user setting
 * (geocoding included) — nothing about location is hardcoded.
 */
public final class WeatherFetcher {
    public interface Callback {
        void onResult(String text);
    }

    public interface GeocodeCallback {
        void onResult(String label, float lat, float lon);
    }

    private static final String FORECAST_URL =
            "https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s"
                    + "&current=temperature_2m,weather_code&timezone=auto";
    private static final String GEO_URL =
            "https://geocoding-api.open-meteo.com/v1/search?count=1&language=ru&name=";
    private static final long TTL_MS = 30L * 60L * 1000L;

    public static void fetch(final Context c, final Callback cb) {
        final Handler h = new Handler(Looper.getMainLooper());
        final String label = Prefs.city(c);
        final float lat = Prefs.cityLat(c);
        final float lon = Prefs.cityLon(c);
        if (label.isEmpty() || Float.isNaN(lat) || Float.isNaN(lon)) {
            h.post(new Runnable() {
                @Override
                public void run() {
                    cb.onResult("");
                }
            });
            return;
        }
        long savedAt = Prefs.get(c).getLong("wx_at", 0);
        String saved = Prefs.get(c).getString("wx_text", null);
        if (saved != null && System.currentTimeMillis() - savedAt < TTL_MS) {
            h.post(new Runnable() {
                @Override
                public void run() {
                    cb.onResult(saved);
                }
            });
            return;
        }
        final String url = String.format(Locale.US, FORECAST_URL,
                String.valueOf(lat), String.valueOf(lon));
        new Thread(new Runnable() {
            @Override
            public void run() {
                String result = "";
                try {
                    HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                    conn.setConnectTimeout(6000);
                    conn.setReadTimeout(6000);
                    if (conn.getResponseCode() == 200) {
                        BufferedReader br = new BufferedReader(
                                new InputStreamReader(conn.getInputStream(), "UTF-8"));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                        br.close();
                        String json = sb.toString();
                        Matcher mt = Pattern.compile("\"temperature_2m\":(-?[0-9.]+)").matcher(json);
                        Matcher mc = Pattern.compile("\"weather_code\":([0-9]+)").matcher(json);
                        String t = mt.find() ? mt.group(1) : null;
                        String wc = mc.find() ? mc.group(1) : null;
                        if (t != null) {
                            int code = wc != null ? Integer.parseInt(wc) : 0;
                            result = emoji(code) + " " + Math.round(Float.parseFloat(t)) + "° " + label;
                        }
                    }
                } catch (Exception ignored) {
                }
                final String r = result;
                if (!r.isEmpty()) {
                    Prefs.get(c).edit().putString("wx_text", r)
                            .putLong("wx_at", System.currentTimeMillis()).apply();
                }
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        cb.onResult(r);
                    }
                });
            }
        }).start();
    }

    /** Resolves a city name to coordinates via Open-Meteo geocoding. */
    public static void geocode(final Context c, final String query, final GeocodeCallback cb) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String label = null;
                float lat = Float.NaN;
                float lon = Float.NaN;
                try {
                    HttpURLConnection conn = (HttpURLConnection) new URL(
                            GEO_URL + URLEncoder.encode(query, "UTF-8")).openConnection();
                    conn.setConnectTimeout(8000);
                    conn.setReadTimeout(8000);
                    if (conn.getResponseCode() == 200) {
                        BufferedReader br = new BufferedReader(
                                new InputStreamReader(conn.getInputStream(), "UTF-8"));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                        br.close();
                        String json = sb.toString();
                        Matcher mn = Pattern.compile("\"name\":\"([^\"]+)\"").matcher(json);
                        Matcher mla = Pattern.compile("\"latitude\":(-?[0-9.]+)").matcher(json);
                        Matcher mlo = Pattern.compile("\"longitude\":(-?[0-9.]+)").matcher(json);
                        if (mn.find() && mla.find() && mlo.find()) {
                            label = mn.group(1);
                            lat = Float.parseFloat(mla.group(1));
                            lon = Float.parseFloat(mlo.group(1));
                        }
                    }
                } catch (Exception ignored) {
                }
                final String fLabel = label;
                final float fLat = lat;
                final float fLon = lon;
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        cb.onResult(fLabel, fLat, fLon);
                    }
                });
            }
        }).start();
    }

    private static String emoji(int code) {
        if (code == 0) return "☀";
        if (code <= 2) return "⛅";
        if (code == 3) return "☁";
        if (code <= 48) return "🌫";
        if (code <= 57) return "🌧";
        if (code <= 67) return "🌨";
        if (code <= 77) return "🌨";
        if (code <= 82) return "🌧";
        if (code <= 86) return "🌨";
        return "⛈";
    }
}
