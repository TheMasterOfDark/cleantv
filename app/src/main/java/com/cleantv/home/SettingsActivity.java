package com.cleantv.home;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class SettingsActivity extends Activity {
    static final String[] THEME_NAMES = {
            "Тёмная ночь", "Изумруд", "Аметист", "Сапфир-роза", "Янтарь", "Лёд", "Лес", "Новый год"
    };
    static final int[] THEME_BG = {
            R.drawable.wallpaper,
            R.drawable.theme_bg_1,
            R.drawable.theme_bg_2,
            R.drawable.theme_bg_3,
            R.drawable.theme_bg_4,
            R.drawable.theme_bg_5,
            R.drawable.theme_bg_6,
            R.drawable.theme_bg_7
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        findViewById(R.id.btnClose).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.btnClose).setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                v.animate().scaleX(hasFocus ? 1.08f : 1f).scaleY(hasFocus ? 1.08f : 1f).setDuration(120).start();
            }
        });

        LinearLayout themes = findViewById(R.id.themeList);
        LinearLayout xmas = findViewById(R.id.xmasRows);
        LinearLayout dockRows = findViewById(R.id.dockRows);
        LinearLayout appsRows = findViewById(R.id.appsRows);

        int[] previews = THEME_BG;

        for (int i = 0; i < THEME_NAMES.length; i++) {
            View card = getLayoutInflater().inflate(R.layout.item_theme_card, themes, false);
            ImageView img = card.findViewById(R.id.themeImage);
            TextView name = card.findViewById(R.id.themeName);
            img.setImageResource(previews[i]);
            name.setText(THEME_NAMES[i]);
            final int idx = i;
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Prefs.setTheme(SettingsActivity.this, idx);
                    refreshSelection(themes);
                }
            });
            card.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    v.animate().scaleX(hasFocus ? 1.07f : 1f).scaleY(hasFocus ? 1.07f : 1f).setDuration(120).start();
                    if (hasFocus) {
                        MainActivity.livePreviewTheme(idx);
                    }
                }
            });
            themes.addView(card);
        }
        refreshSelection(themes);

        addToggle(xmas, "Новогодний режим", "Мастер-выключатель (гирлянда + снег)", new ToggleGetter() {
            public boolean get() { return Prefs.xmas(SettingsActivity.this); }
        }, new ToggleSetter() {
            public void set(boolean v) {
                Prefs.setXmas(SettingsActivity.this, v);
            }
        });
        addToggle(xmas, "Гирлянда сверху", "Цветные огоньки вдоль верхней кромки", new ToggleGetter() {
            public boolean get() { return Prefs.garland(SettingsActivity.this); }
        }, new ToggleSetter() {
            public void set(boolean v) { Prefs.setGarland(SettingsActivity.this, v); }
        });
        addToggle(xmas, "Снег на главном экране", "Падающие хлопья снега", new ToggleGetter() {
            public boolean get() { return Prefs.snow(SettingsActivity.this); }
        }, new ToggleSetter() {
            public void set(boolean v) { Prefs.setSnow(SettingsActivity.this, v); }
        });

        addSlider(xmas, "Плотность снега", Prefs.snowDensity(this), new SliderApplier() {
            public void apply(int v) { Prefs.setSnowDensity(SettingsActivity.this, v); }
        });
        addSlider(xmas, "Скорость снега", Prefs.snowSpeed(this), new SliderApplier() {
            public void apply(int v) { Prefs.setSnowSpeed(SettingsActivity.this, v); }
        });
        addSlider(xmas, "Пульсация гирлянды", Prefs.garlandPulse(this), new SliderApplier() {
            public void apply(int v) { Prefs.setGarlandPulse(SettingsActivity.this, v); }
        });
        addSlider(dockRows, "Затемнение фона", Prefs.dimLevel(this), new SliderApplier() {
            public void apply(int v) { Prefs.setDimLevel(SettingsActivity.this, v); }
        });

        addToggle(dockRows, "24-часовой формат", null, new ToggleGetter() {
            public boolean get() { return Prefs.clock24(SettingsActivity.this); }
        }, new ToggleSetter() {
            public void set(boolean v) { Prefs.setClock24(SettingsActivity.this, v); }
        });

        addToggle(dockRows, "Док: сетка вместо строки", "Вертикальная сетка приложений", new ToggleGetter() {
            public boolean get() { return Prefs.dockRows(SettingsActivity.this) > 1; }
        }, new ToggleSetter() {
            public void set(boolean v) { Prefs.setDockRows(SettingsActivity.this, v ? 2 : 1); }
        });

        addCityRow(appsRows);

        addToggle(appsRows, "Скрывать рекламные приложения", "Фильтр баннеров-«приложений» и вирусного мусора", new ToggleGetter() {
            public boolean get() { return Prefs.adFilterOn(SettingsActivity.this); }
        }, new ToggleSetter() {
            public void set(boolean v) { Prefs.setAdFilterOn(SettingsActivity.this, v); }
        });

        addAppsManageRow(appsRows);

        View dream = getLayoutInflater().inflate(R.layout.item_setting_row, appsRows, false);
        TextView dt = dream.findViewById(R.id.rowTitle);
        TextView ds = dream.findViewById(R.id.rowSub);
        TextView dv = dream.findViewById(R.id.rowValue);
        dt.setText("Предпросмотр заставки");
        ds.setText("Заставка CleanTV: часы, дата, погода");
        dv.setText("▶");
        dream.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, DreamPreviewActivity.class));
            }
        });
        dream.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                v.setBackgroundResource(hasFocus ? R.drawable.glass_card_focus : R.drawable.glass_card);
                v.animate().scaleX(hasFocus ? 1.03f : 1f).scaleY(hasFocus ? 1.03f : 1f).setDuration(120).start();
            }
        });
        appsRows.addView(dream);
    }

    private void addCityRow(LinearLayout parent) {
        View row = getLayoutInflater().inflate(R.layout.item_setting_row, parent, false);
        row.setBackgroundResource(R.drawable.glass_card);
        row.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                v.setBackgroundResource(hasFocus ? R.drawable.glass_card_focus : R.drawable.glass_card);
                v.animate().scaleX(hasFocus ? 1.03f : 1f).scaleY(hasFocus ? 1.03f : 1f).setDuration(120).start();
            }
        });
        TextView t = row.findViewById(R.id.rowTitle);
        TextView s = row.findViewById(R.id.rowSub);
        TextView v = row.findViewById(R.id.rowValue);
        t.setText("Город погоды");
        s.setText("Погода для любого города (Open-Meteo)");
        v.setText(currentCityLabel());
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                promptCity(v);
            }
        });
        parent.addView(row);
    }

    private String currentCityLabel() {
        String city = Prefs.city(this);
        return city.isEmpty() ? "не задан" : city;
    }

    private void promptCity(final TextView valueView) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        box.setPadding(pad, pad, pad, 0);
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint("Например: Казань");
        input.setText(Prefs.city(this));
        input.requestFocus();
        box.addView(input);
        android.app.AlertDialog d = huaweiDialog("Город погоды", box);
        d.setButton(android.app.AlertDialog.BUTTON_POSITIVE, "Найти", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                String q = input.getText().toString().trim();
                if (q.isEmpty()) return;
                Toast.makeText(SettingsActivity.this, "Ищу «" + q + "»…", Toast.LENGTH_SHORT).show();
                WeatherFetcher.geocode(SettingsActivity.this, q, new WeatherFetcher.GeocodeCallback() {
                    @Override
                    public void onResult(String label, float lat, float lon) {
                        if (label == null || Float.isNaN(lat)) {
                            Toast.makeText(SettingsActivity.this, "Не удалось найти город", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Prefs.setCity(SettingsActivity.this, label);
                        Prefs.setCityLat(SettingsActivity.this, lat);
                        Prefs.setCityLon(SettingsActivity.this, lon);
                        Prefs.resetWeatherCache(SettingsActivity.this);
                        valueView.setText(label);
                        Toast.makeText(SettingsActivity.this, "Город: " + label, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        d.setButton(android.app.AlertDialog.BUTTON_NEGATIVE, "Отмена", (android.content.DialogInterface.OnClickListener) null);
    }

    private void addAppsManageRow(LinearLayout parent) {
        View row = getLayoutInflater().inflate(R.layout.item_setting_row, parent, false);
        row.setBackgroundResource(R.drawable.glass_card);
        row.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                v.setBackgroundResource(hasFocus ? R.drawable.glass_card_focus : R.drawable.glass_card);
                v.animate().scaleX(hasFocus ? 1.03f : 1f).scaleY(hasFocus ? 1.03f : 1f).setDuration(120).start();
            }
        });
        TextView t = row.findViewById(R.id.rowTitle);
        TextView s = row.findViewById(R.id.rowSub);
        TextView v = row.findViewById(R.id.rowValue);
        t.setText("Скрытые приложения");
        s.setText("Управление видимыми приложениями на главном экране");
        v.setText("→");
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showAppsManager();
            }
        });
        parent.addView(row);
    }

    private void showAppsManager() {
        PackageManager pm = getPackageManager();
        Intent qi = new Intent(Intent.ACTION_MAIN);
        qi.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> raw = pm.queryIntentActivities(qi, 0);
        List<ResolveInfo> list = new ArrayList<>();
        String self = getPackageName();
        if (raw != null) {
            for (ResolveInfo ri : raw) {
                if (ri.activityInfo == null || self.equals(ri.activityInfo.packageName)) continue;
                list.add(ri);
            }
        }
        final Collator coll = Collator.getInstance(new Locale("ru"));
        Collections.sort(list, new Comparator<ResolveInfo>() {
            @Override
            public int compare(ResolveInfo a, ResolveInfo b) {
                return coll.compare(String.valueOf(a.loadLabel(pm)), String.valueOf(b.loadLabel(pm)));
            }
        });
        final Set<String> hidden = new HashSet<>();
        for (String s : Prefs.hiddenApps(this).split(",")) {
            if (!s.trim().isEmpty()) hidden.add(s.trim());
        }
        final TextView counterView = new TextView(this);
        final Set<String> hiddenRef = hidden;
        Runnable[] updateCounter = new Runnable[1];
        updateCounter[0] = new Runnable() {
            @Override
            public void run() {
                counterView.setText("Скрыто: " + hiddenRef.size());
            }
        };
        updateCounter[0].run();

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(6);
        box.setPadding(pad, pad, pad, 0);
        android.widget.ScrollView sc = new android.widget.ScrollView(this);
        sc.addView(box);
        int rows = 0;
        for (final ResolveInfo ri : list) {
            final String pkg = ri.activityInfo.packageName;
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            line.setGravity(android.view.Gravity.CENTER_VERTICAL);
            int lp = dp(10);
            line.setPadding(lp, lp, lp, lp);
            TextView name = new TextView(this);
            name.setText(String.valueOf(ri.loadLabel(pm)));
            name.setTextColor(0xFFF2FFFF);
            name.setTextSize(15);
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            line.addView(name, nameLp);
            final android.widget.CheckBox cb = new android.widget.CheckBox(this);
            cb.setChecked(hidden.contains(pkg));
            cb.setText("скрыть");
            cb.setTextColor(0xFF9ADBDF);
            cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) hiddenRef.add(pkg);
                    else hiddenRef.remove(pkg);
                    updateCounter[0].run();
                }
            });
            line.addView(cb, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            box.addView(line, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            rows++;
        }
        if (rows == 0) {
            TextView empty = new TextView(this);
            empty.setText("Список приложений пуст");
            empty.setTextColor(0x8CFFFFFF);
            box.addView(empty);
        }
        counterView.setTextColor(0xFF9ADBDF);
        counterView.setTextSize(13);
        counterView.setPadding(dp(10), dp(2), dp(10), dp(6));

        android.app.AlertDialog d = huaweiDialog("Приложения главного экрана", sc);
        d.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            @Override
            public void onShow(android.content.DialogInterface dialog) {
                android.app.AlertDialog a = (android.app.AlertDialog) dialog;
                a.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setTextColor(0xFF7CDFE8);
                a.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).setTextColor(0x8CFFFFFF);
            }
        });
        StringBuilder sb = new StringBuilder();
        for (String h : hidden) sb.append(h).append(",");
        Prefs.setHiddenApps(this, sb.toString());
        d.setButton(android.app.AlertDialog.BUTTON_POSITIVE, "Сохранить", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                Toast.makeText(SettingsActivity.this,
                        hiddenRef.isEmpty() ? "Все приложения показаны" : "Скрыто: " + hiddenRef.size(),
                        Toast.LENGTH_SHORT).show();
            }
        });
        d.setButton(android.app.AlertDialog.BUTTON_NEGATIVE, "Отмена", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                // no changes
            }
        });
    }

    private android.app.AlertDialog huaweiDialog(String title, View content) {
        android.app.AlertDialog d = new android.app.AlertDialog.Builder(
                this, android.R.style.Theme_Material_Dialog)
                .setTitle(title)
                .setView(content)
                .create();
        d.show();
        if (content.getParent() instanceof android.widget.ScrollView) {
            ((android.widget.ScrollView) content.getParent()).setTag(d);
        }
        return d;
    }

    private interface ToggleGetter {
        boolean get();
    }

    private interface ToggleSetter {
        void set(boolean v);
    }

    private interface SliderApplier {
        void apply(int v);
    }

    private void addSlider(LinearLayout parent, String title, int initValue,
                           final SliderApplier applier) {
        View row = getLayoutInflater().inflate(R.layout.item_slider_row, parent, false);
        row.setBackgroundResource(R.drawable.glass_card);
        row.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                v.setBackgroundResource(hasFocus ? R.drawable.glass_card_focus : R.drawable.glass_card);
                v.animate().scaleX(hasFocus ? 1.02f : 1f).scaleY(hasFocus ? 1.02f : 1f).setDuration(120).start();
            }
        });
        TextView t = row.findViewById(R.id.rowTitle);
        android.widget.SeekBar seek = row.findViewById(R.id.rowSeek);
        TextView val = row.findViewById(R.id.rowValue);
        t.setText(title);
        seek.setProgress(initValue);
        val.setText(initValue + "%");
        seek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(android.widget.SeekBar sb, int progress, boolean fromUser) {
                if (!fromUser) return;
                val.setText(progress + "%");
                applier.apply(progress);
            }

            @Override
            public void onStartTrackingTouch(android.widget.SeekBar sb) {
            }

            @Override
            public void onStopTrackingTouch(android.widget.SeekBar sb) {
            }
        });
        parent.addView(row);
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void refreshSelection(LinearLayout themes) {
        int sel = Prefs.theme(this);
        for (int i = 0; i < themes.getChildCount(); i++) {
            View card = themes.getChildAt(i);
            boolean active = (i == sel);
            card.setBackgroundResource(active ? R.drawable.glass_card_focus : R.drawable.glass_card);
            card.setAlpha(active ? 1f : 0.75f);
        }
    }

    private void addToggle(LinearLayout parent, String title, String sub,
                           final ToggleGetter getter, final ToggleSetter setter) {
        View row = getLayoutInflater().inflate(R.layout.item_setting_row, parent, false);
        row.setBackgroundResource(R.drawable.glass_card);
        row.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                v.setBackgroundResource(hasFocus ? R.drawable.glass_card_focus : R.drawable.glass_card);
                v.animate().scaleX(hasFocus ? 1.03f : 1f).scaleY(hasFocus ? 1.03f : 1f).setDuration(120).start();
            }
        });
        TextView t = row.findViewById(R.id.rowTitle);
        TextView s = row.findViewById(R.id.rowSub);
        TextView val = row.findViewById(R.id.rowValue);
        t.setText(title);
        if (sub == null) {
            s.setVisibility(View.GONE);
        } else {
            s.setText(sub);
        }
        updateToggleValue(val, getter.get());
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean nv = !getter.get();
                setter.set(nv);
                updateToggleValue(val, nv);
            }
        });
        parent.addView(row);
    }

    private void updateToggleValue(TextView tv, boolean v) {
        tv.setText(v ? R.string.on : R.string.off);
        tv.setTextColor(v ? 0xFF7CDFE8 : 0x8CFFFFFF);
    }
}
