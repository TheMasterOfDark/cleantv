package com.cleantv.home;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DreamPreviewActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SnowView snow;
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            update();
            handler.postDelayed(this, 10_000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dream_layout);

        snow = new SnowView(this);
        ((FrameLayout) findViewById(R.id.dreamRoot)).addView(snow,
                new FrameLayout.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT));
        snow.setEnabledFlags(false, Prefs.xmas(this) && Prefs.snow(this));
        snow.setDensity(Prefs.snowDensity(this));
        snow.setSpeedFactor(Prefs.snowSpeed(this) / 100f);
        snow.start();

        WeatherFetcher.fetch(this, new WeatherFetcher.Callback() {
            @Override
            public void onResult(String text) {
                TextView w = findViewById(R.id.dreamWeather);
                if (w != null && !text.isEmpty()) w.setText(text);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        update();
        handler.postDelayed(tick, 10_000L);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(tick);
        if (snow != null) snow.stop();
    }

    private void update() {
        TextView clock = findViewById(R.id.dreamClock);
        TextView date = findViewById(R.id.dreamDate);
        if (clock == null) return;
        Date now = new Date();
        clock.setText(new SimpleDateFormat(
                Prefs.clock24(this) ? "HH:mm" : "hh:mm a",
                Locale.getDefault()).format(now));
        String d = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now);
        date.setText(d.substring(0, 1).toUpperCase(Locale.getDefault()) + d.substring(1));
    }
}
