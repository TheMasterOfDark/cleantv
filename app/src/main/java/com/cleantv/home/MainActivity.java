package com.cleantv.home;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int[] THEME_TINT = {
            0x00000000,
            0x2200C2A8,
            0x2A7C4DFF,
            0x26FF4F8B,
            0x24FF9F45,
            0x227CDFE8,
            0x22008C46,
            0x10000000
    };

    private static final int[] THEME_BG = {
            R.drawable.wallpaper,
            R.drawable.theme_bg_1,
            R.drawable.theme_bg_2,
            R.drawable.theme_bg_3,
            R.drawable.theme_bg_4,
            R.drawable.theme_bg_5,
            R.drawable.theme_bg_6,
            R.drawable.theme_bg_7
    };

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView clock, dateText, greeting, weather;
    private View dim, btnSettings;
    private SnowView snow;
    private LinearLayout dock;
    private HorizontalScrollView dockScroll;
    private ScrollView dockGridScroll;
    private GridLayout dockGrid;
    private PackageManager pm;
    private List<ResolveInfo> apps;
    private static MainActivity instance;

    private final Runnable clockTick = new Runnable() {
        @Override
        public void run() {
            updateClock();
            handler.postDelayed(this, 10_000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        pm = getPackageManager();

        clock = findViewById(R.id.clock);
        dateText = findViewById(R.id.dateText);
        greeting = findViewById(R.id.greeting);
        weather = findViewById(R.id.weather);
        btnSettings = findViewById(R.id.btnSettings);
        dim = findViewById(R.id.dim);
        dock = findViewById(R.id.dock);
        dockScroll = findViewById(R.id.dockScroll);
        dockGridScroll = findViewById(R.id.dockGridScroll);
        dockGrid = findViewById(R.id.dockGrid);

        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSettings();
            }
        });

        snow = new SnowView(this);
        ((FrameLayout) findViewById(R.id.root)).addView(snow,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
        snow.setEnabledFlags(
                Prefs.xmas(this) && Prefs.garland(this),
                Prefs.xmas(this) && Prefs.snow(this));
        snow.setDensity(Prefs.snowDensity(this));
        snow.setSpeedFactor(Prefs.snowSpeed(this) / 100f);
        snow.setPulseFactor(Prefs.garlandPulse(this) / 100f);
        snow.start();

        loadApps();
        buildDock();
        updateClock();
        refreshWeather();
        handler.postDelayed(clockTick, 10_000L);
    }

    @Override
    protected void onResume() {
        super.onResume();
        instance = this;
        applyTheme();
        updateClock();
        snow.setDensity(Prefs.snowDensity(this));
        snow.setSpeedFactor(Prefs.snowSpeed(this) / 100f);
        snow.setPulseFactor(Prefs.garlandPulse(this) / 100f);
        snow.start();
        loadApps();
        buildDock();
        refreshWeather();
    }

    private void applyTheme() {
        ImageView wp = findViewById(R.id.wallpaper);
        int t = Math.max(0, Math.min(THEME_BG.length - 1, Prefs.theme(this)));
        wp.setImageResource(THEME_BG[t]);
        int tint = THEME_TINT[t];
        if (tint != 0) {
            dim.setBackgroundColor(tint);
        } else {
            dim.setBackgroundColor(0x00000000);
        }
        int alpha = Math.max(0, Math.min(60, Prefs.dimLevel(this)));
        dim.getBackground().mutate().setAlpha(Math.round(alpha * 255f / 100f * 3f));
    }

    public static void livePreviewTheme(final int themeIndex) {
        final MainActivity act = instance;
        if (act == null) return;
        act.handler.post(new Runnable() {
            @Override
            public void run() {
                act.previewThemeInternal(themeIndex);
            }
        });
    }

    private void previewThemeInternal(int t) {
        ImageView wp = findViewById(R.id.wallpaper);
        t = Math.max(0, Math.min(THEME_BG.length - 1, t));
        wp.setImageResource(THEME_BG[t]);
        int tint = THEME_TINT[t];
        if (tint != 0) {
            dim.setBackgroundColor(tint);
        } else {
            dim.setBackgroundColor(0x00000000);
        }
        int alpha = Math.max(0, Math.min(60, Prefs.dimLevel(this)));
        dim.getBackground().mutate().setAlpha(Math.round(alpha * 255f / 100f * 3f));
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (instance == this) instance = null;
        snow.stop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(clockTick);
        snow.stop();
    }

    private void updateClock() {
        Date now = new Date();
        String pat = Prefs.clock24(this) ? "HH:mm" : "hh:mm a";
        clock.setText(new SimpleDateFormat(pat, Locale.getDefault()).format(now));
        String d = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now);
        dateText.setText(d.substring(0, 1).toUpperCase(Locale.getDefault()) + d.substring(1));
        int hh = Integer.parseInt(new SimpleDateFormat("HH", Locale.getDefault()).format(now));
        String g;
        if (hh < 5) g = "Доброй ночи";
        else if (hh < 12) g = "Доброе утро";
        else if (hh < 18) g = "Добрый день";
        else g = "Добрый вечер";
        greeting.setText(g);
    }

    private void refreshWeather() {
        if (Prefs.city(this).isEmpty()) {
            weather.setText("");
            return;
        }
        weather.setText("…");
        WeatherFetcher.fetch(this, new WeatherFetcher.Callback() {
            @Override
            public void onResult(String text) {
                if (!text.isEmpty()) {
                    weather.setText(text);
                } else if (Prefs.city(MainActivity.this).isEmpty()) {
                    weather.setText("");
                } else {
                    weather.setText("нет данных");
                }
            }
        });
    }

    private void loadApps() {
        Intent qi = new Intent(Intent.ACTION_MAIN);
        qi.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> raw = pm.queryIntentActivities(qi, 0);
        apps = new ArrayList<>();
        String self = getPackageName();
        Set<String> hidden = readHiddenApps();
        boolean adFilter = Prefs.adFilterOn(this);
        if (raw != null) {
            for (ResolveInfo ri : raw) {
                if (ri.activityInfo == null || self.equals(ri.activityInfo.packageName)) continue;
                String label = String.valueOf(ri.loadLabel(pm));
                if (hidden.contains(ri.activityInfo.packageName)) continue;
                if (adFilter && AppFilter.isAdLike(ri.activityInfo.packageName, label)) continue;
                apps.add(ri);
            }
        }
        Collections.sort(apps, new Comparator<ResolveInfo>() {
            @Override
            public int compare(ResolveInfo a, ResolveInfo b) {
                String ka = String.valueOf(a.loadLabel(pm));
                String kb = String.valueOf(b.loadLabel(pm));
                return ka.compareToIgnoreCase(kb);
            }
        });
    }

    private Set<String> readHiddenApps() {
        Set<String> out = new HashSet<>();
        for (String s : Prefs.hiddenApps(this).split(",")) {
            if (!s.trim().isEmpty()) out.add(s.trim());
        }
        return out;
    }

    private void buildDock() {
        boolean grid = Prefs.dockRows(this) > 1;
        dockScroll.setVisibility(grid ? View.GONE : View.VISIBLE);
        dockGridScroll.setVisibility(grid ? View.VISIBLE : View.GONE);
        LinearLayout target;
        if (grid) {
            dockGrid.removeAllViews();
            target = null;
            int cols = 6;
            dockGrid.setColumnCount(cols);
            for (int i = 0; i < apps.size(); i++) {
                GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                        GridLayout.spec(GridLayout.UNDEFINED, 1),
                        GridLayout.spec(GridLayout.UNDEFINED, 1));
                int pad = dp2px(6);
                lp.setMargins(pad, pad, pad, pad);
                View v = makeDockItem(apps.get(i), i);
                dockGrid.addView(v, lp);
            }
        } else {
            dock.removeAllViews();
            target = dock;
            for (int i = 0; i < apps.size(); i++) {
                dock.addView(makeDockItem(apps.get(i), i));
            }
        }
        View first = grid
                ? (dockGrid.getChildCount() > 0 ? dockGrid.getChildAt(0) : null)
                : (dock.getChildCount() > 0 ? dock.getChildAt(0) : null);
        if (first != null) first.requestFocus();
    }

    private View makeDockItem(final ResolveInfo ri, final int index) {
        View v = getLayoutInflater().inflate(R.layout.item_dock_app, dock, false);
        ImageView icon = v.findViewById(R.id.appIcon);
        TextView label = v.findViewById(R.id.appLabel);
        icon.setImageDrawable(ri.loadIcon(pm));
        label.setText(ri.loadLabel(pm));
        v.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                view.setBackgroundResource(hasFocus ? R.drawable.glass_card_focus : R.drawable.glass_card);
                view.setTranslationZ(hasFocus ? 12f : 0f);
                view.animate().scaleX(hasFocus ? 1.1f : 1f)
                        .scaleY(hasFocus ? 1.1f : 1f)
                        .alpha(hasFocus ? 1f : 0.82f)
                        .setDuration(140)
                        .start();
            }
        });
        v.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                launchIndex(index);
            }
        });
        return v;
    }

    private int dp2px(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_MENU:
            case KeyEvent.KEYCODE_SETTINGS:
                openSettings();
                return true;
            default:
                return super.onKeyDown(keyCode, event);
        }
    }

    private void launchIndex(int i) {
        if (i < 0 || i >= apps.size()) return;
        ResolveInfo ri = apps.get(i);
        Intent it = new Intent(Intent.ACTION_MAIN);
        it.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        it.setClassName(ri.activityInfo.packageName, ri.activityInfo.name);
        it.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        try {
            startActivity(it);
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось открыть", Toast.LENGTH_SHORT).show();
        }
    }

    private void openSettings() {
        startActivity(new Intent(this, SettingsActivity.class));
    }
}
