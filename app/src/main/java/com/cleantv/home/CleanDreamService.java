package com.cleantv.home;

import android.os.Handler;
import android.os.Looper;
import android.service.dreams.DreamService;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

public class CleanDreamService extends DreamService {
    private final Handler main = new Handler(Looper.getMainLooper());
    private Timer timer;
    private SnowView snow;

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setContentView(R.layout.dream_layout);
        setInteractive(false);
        setFullscreen(true);

        snow = new SnowView(this);
        ((android.widget.FrameLayout) findViewById(R.id.dreamRoot)).addView(snow,
                new android.widget.FrameLayout.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT));
        snow.setEnabledFlags(false, Prefs.xmas(this) && Prefs.snow(this));
        snow.setDensity(Prefs.snowDensity(this));
        snow.setSpeedFactor(Prefs.snowSpeed(this) / 100f);
        snow.start();

        update();
        WeatherFetcher.fetch(this, new WeatherFetcher.Callback() {
            @Override
            public void onResult(String text) {
                TextView w = findViewById(R.id.dreamWeather);
                if (w != null && !text.isEmpty()) w.setText(text);
            }
        });
        timer = new Timer("dream-clock");
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        update();
                    }
                });
            }
        }, 10_000L, 10_000L);
    }

    @Override
    public void onDetachedFromWindow() {
        if (timer != null) timer.cancel();
        if (snow != null) snow.stop();
        super.onDetachedFromWindow();
    }

    private void update() {
        TextView clock = findViewById(R.id.dreamClock);
        TextView date = findViewById(R.id.dreamDate);
        if (clock == null) return;
        Date now = new Date();
        clock.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(now));
        String d = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now);
        date.setText(d.substring(0, 1).toUpperCase(Locale.getDefault()) + d.substring(1));
    }
}
