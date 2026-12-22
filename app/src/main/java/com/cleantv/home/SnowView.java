package com.cleantv.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.util.Random;

/** Snowfall + garland overlay for the home screen. */
public class SnowView extends View {
    private static final int SNOW_COUNT = 90;

    private final Paint snowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bulbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wirePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Random rnd = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final float[] snowX = new float[SNOW_COUNT];
    private final float[] snowY = new float[SNOW_COUNT];
    private final float[] snowR = new float[SNOW_COUNT];
    private final float[] snowV = new float[SNOW_COUNT];
    private final float[] snowPhase = new float[SNOW_COUNT];
    private final int[] bulbColors = {
            0xFFFF5A5F, 0xFFFFBE0B, 0xFF3FA75A, 0xFF3C6DF0, 0xFFB5179E, 0xFF4CC9F0
    };

    private boolean garlandOn = true;
    private boolean snowOn = true;
    private boolean running = false;
    private long lastNs = 0;
    private float w, h, density;
    private int activeCount = SNOW_COUNT;
    private float speedFactor = 1f;
    private float pulseFactor = 1f;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            long now = System.nanoTime();
            float dt = (now - lastNs) / 1e9f;
            if (dt > 0.1f) dt = 0.1f;
            if (dt <= 0) dt = 0.016f;
            lastNs = now;
            step(dt);
            invalidate();
            handler.postDelayed(this, 16);
        }
    };

    public SnowView(Context c) {
        super(c);
        snowPaint.setColor(0xE6FFFFFF);
        snowPaint.setStyle(Paint.Style.FILL);
        wirePaint.setColor(0x40FFFFFF);
        wirePaint.setStrokeWidth(dp(1.5f));
        wirePaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onSizeChanged(int nw, int nh, int ow, int oh) {
        w = nw;
        h = nh;
        density = getResources().getDisplayMetrics().density;
        initSnow();
    }

    private void initSnow() {
        for (int i = 0; i < SNOW_COUNT; i++) {
            snowX[i] = rnd.nextFloat() * w;
            snowY[i] = rnd.nextFloat() * h;
            snowR[i] = dp(1.5f) + rnd.nextFloat() * dp(2.5f);
            snowV[i] = dp(28) + rnd.nextFloat() * dp(60);
            snowPhase[i] = rnd.nextFloat() * (float) Math.PI * 2;
        }
    }

    public void setEnabledFlags(boolean garland, boolean snow) {
        garlandOn = garland;
        snowOn = snow;
        if (garland || snow) start();
        else stop();
        invalidate();
    }

    public void setDensity(int count) {
        activeCount = Math.max(10, Math.min(SNOW_COUNT, count));
        if (activeCount > SNOW_COUNT) activeCount = SNOW_COUNT;
    }

    public void setSpeedFactor(float f) {
        speedFactor = Math.max(0.2f, Math.min(3f, f));
    }

    public void setPulseFactor(float f) {
        pulseFactor = Math.max(0.2f, Math.min(3f, f));
    }

    public void start() {
        if (running) return;
        running = true;
        lastNs = System.nanoTime();
        handler.post(tick);
    }

    public void stop() {
        running = false;
        handler.removeCallbacks(tick);
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (garlandOn) drawGarland(c);
        if (snowOn) drawSnow(c);
    }

    private void drawGarland(Canvas c) {
        float sag = dp(26);
        float sagBase = sag;
        int bulbs = 26;
        float left = 0, right = w;
        float stepX = (right - left) / (bulbs - 1);

        for (int i = 0; i < bulbs - 1; i++) {
            float x1 = left + stepX * i;
            float y1 = sagAt(i, bulbs, sagBase);
            float x2 = left + stepX * (i + 1);
            float y2 = sagAt(i + 1, bulbs, sagBase);
            c.drawLine(x1, y1, x2, y2, wirePaint);
        }

        for (int i = 0; i < bulbs; i++) {
            float bx = left + stepX * i;
            float by = sagAt(i, bulbs, sagBase) + dp(8);
            int col = bulbColors[i % bulbColors.length];
            float pulse = 0.75f + 0.25f * (float) Math.sin(System.currentTimeMillis() / (400.0 / pulseFactor) + i * 1.7);
            int a = (int) (200 * pulse);
            glowPaint.setShader(new RadialGradient(bx, by, dp(9), (a << 24) | (col & 0x00FFFFFF), 0x00000000, Shader.TileMode.CLAMP));
            c.drawCircle(bx, by, dp(9), glowPaint);
            bulbPaint.setColor((0xE6 << 24) | (col & 0x00FFFFFF));
            c.drawCircle(bx, by, dp(2.6f), bulbPaint);
        }
    }

    private float sagAt(int i, int n, float sag) {
        float t = i / (float) (n - 1);
        return (float) Math.sin(Math.PI * t) * sag + dp(6);
    }

    private void drawSnow(Canvas c) {
        for (int i = 0; i < activeCount; i++) {
            float sway = (float) Math.sin(snowPhase[i] + snowY[i] * 0.01f) * dp(6);
            c.drawCircle(snowX[i] + sway, snowY[i], snowR[i], snowPaint);
        }
    }

    private void step(float dt) {
        for (int i = 0; i < activeCount; i++) {
            snowY[i] += snowV[i] * dt * speedFactor;
            if (snowY[i] > h + dp(4)) {
                snowY[i] = -dp(8);
                snowX[i] = rnd.nextFloat() * w;
            }
        }
    }

    private float dp(float v) {
        return v * density;
    }
}
