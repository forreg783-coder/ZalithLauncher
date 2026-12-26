package com.zalith.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private FrameLayout root;
    private LinearLayout content;
    private TextView titleBar;
    private int currentTab = -1;
    private final int BG = Color.rgb(11, 13, 18);
    private final int CARD = Color.rgb(22, 26, 35);
    private final int ACCENT = Color.rgb(61, 123, 255);

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Window w = getWindow();
        w.setStatusBarColor(BG);
        w.setNavigationBarColor(BG);
        root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        setContentView(root);
        showHome();
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        return t;
    }

    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackgroundColor(CARD);
        l.setPadding(dp(14), dp(12), dp(14), dp(12));
        l.setElevation(6 * getResources().getDisplayMetrics().density);
        return l;
    }

    private void clear() {
        root.removeAllViews();
        currentTab = -1;
    }

    private void showHome() {
        clear();
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        col.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));

        // Логотип L
        TextView logo = text("L", 72, ACCENT, true);
        logo.setGravity(Gravity.CENTER);
        col.addView(logo);
        TextView name = text("Zalith Launcher", 26, Color.WHITE, true);
        name.setGravity(Gravity.CENTER);
        col.addView(name);
        TextView sub = text("Minecraft · Java Edition", 13, Color.rgb(150, 160, 175), false);
        sub.setGravity(Gravity.CENTER);
        col.addView(sub);

        View spacer = new View(this); col.addView(spacer, new LinearLayout.LayoutParams(1, dp(24)));

        Button play = new Button(this);
        play.setText("ИГРАТЬ");
        play.setTextSize(20);
        play.setAllCaps(false);
        play.setTextColor(Color.WHITE);
        play.setBackgroundColor(ACCENT);
        play.setOnClickListener(v -> launchGame());
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, dp(64));
        plp.setMargins(dp(24), 0, dp(24), dp(20));
        col.addView(play, plp);

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setWeightSum(3);
        col.addView(nav, new LinearLayout.LayoutParams(-1, -2));
        String[] tabs = {"Настройки", "Управление", "Рендеры"};
        for (int i = 0; i < tabs.length; i++) {
            final int idx = i;
            Button t = new Button(this);
            t.setText(tabs[i]); t.setTextSize(14); t.setTextColor(Color.WHITE);
            t.setAllCaps(false);
            t.setBackgroundColor(Color.rgb(28, 34, 46));
            t.setOnClickListener(v -> showTab(idx));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1f);
            lp.setMargins(dp(3), 0, dp(3), 0);
            nav.addView(t, lp);
        }
    }

    private void showTab(int idx) {
        clear();
        currentTab = idx;
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setPadding(dp(14), dp(12), dp(14), dp(12));
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        sv.addView(content);
        root.addView(sv, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        Button back = new Button(this);
        back.setText("‹"); back.setTextSize(24); back.setTextColor(Color.WHITE);
        back.setAllCaps(false); back.setBackgroundColor(CARD);
        back.setOnClickListener(v -> showHome());
        top.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        String[] names = {"Настройки", "Управление", "Рендеры"};
        TextView h = text(names[idx], 20, Color.WHITE, true);
        h.setPadding(dp(12), 0, 0, 0);
        top.addView(h);
        content.addView(top, new LinearLayout.LayoutParams(-1, -2));
        addSpace(12);

        if (idx == 0) buildSettingsTab();
        else if (idx == 1) buildControlsTab();
        else buildRenderTab();
    }

    private void addSpace(int h) {
        View v = new View(this);
        content.addView(v, new LinearLayout.LayoutParams(1, dp(h)));
    }

    private void buildSettingsTab() {
        LinearLayout ram = card();
        ram.addView(text("Оперативная память", 16, Color.WHITE, true));
        TextView ramVal = text(LauncherConfig.ramMb(this) + " МБ", 13, Color.rgb(150, 160, 175), false);
        ram.addView(ramVal);
        SeekBar sb = new SeekBar(this);
        sb.setMax(72); // 512..4096 шаг 512
        sb.setProgress(Math.max(0, Math.min(72, (LauncherConfig.ramMb(this) - 512) / 512)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                int mb = 512 + p * 512;
                LauncherConfig.setRamMb(MainActivity.this, mb);
                ramVal.setText(mb + " МБ");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        ram.addView(sb);
        LinearLayout ramBtns = new LinearLayout(this); ramBtns.setOrientation(LinearLayout.HORIZONTAL);
        ramBtns.addView(miniBtn("-512", v -> { int m = Math.max(512, LauncherConfig.ramMb(this) - 512); LauncherConfig.setRamMb(this, m); sb.setProgress((m - 512) / 512); }));
        ramBtns.addView(miniBtn("+512", v -> { int m = Math.min(8192, LauncherConfig.ramMb(this) + 512); LauncherConfig.setRamMb(this, m); sb.setProgress(Math.min(72, (m - 512) / 512)); }));
        ram.addView(ramBtns);
        content.addView(ram, lpCard());

        addSpace(12);
        LinearLayout user = card();
        user.addView(text("Ник в игре", 16, Color.WHITE, true));
        EditText et = new EditText(this);
        et.setText(LauncherConfig.username(this)); et.setTextColor(Color.WHITE);
        et.setHint("Steve"); et.setHintTextColor(Color.rgb(110, 120, 135));
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        user.addView(et);
        user.addView(miniBtn("Сохранить", v -> { LauncherConfig.setUsername(this, et.getText().toString().trim()); Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show(); }));
        content.addView(user, lpCard());

        addSpace(12);
        LinearLayout act = card();
        act.addView(text("Активность", 16, Color.WHITE, true));
        long ms = LauncherConfig.playMillis(this);
        long h = ms / 3600000L, m = (ms / 60000L) % 60;
        act.addView(text("Всего наиграно: " + h + " ч " + m + " м", 14, Color.rgb(190, 200, 215), false));
        String last = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.ROOT).format(new Date(0));
        act.addView(text("Последний запуск: " + last, 13, Color.rgb(140, 150, 165), false));
        content.addView(act, lpCard());
    }

    private LinearLayout.LayoutParams lpCard() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dp(4));
        return lp;
    }

    private Button miniBtn(String s, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(s); b.setTextSize(13); b.setTextColor(Color.WHITE); b.setAllCaps(false);
        b.setBackgroundColor(Color.rgb(38, 46, 62));
        b.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(40));
        lp.setMargins(0, dp(6), dp(6), 0);
        b.setLayoutParams(lp);
        return b;
    }

    private void buildControlsTab() {
        content.addView(text("Кнопки управления", 16, Color.WHITE, true));
        content.addView(text("Нажми на кнопку, чтобы изменить: действие, клавиша, название, прозрачность, размер.", 12, Color.rgb(150, 160, 175), false));
        addSpace(8);
        JSONArray arr = LauncherConfig.controls(this);
        for (int i = 0; i < arr.length(); i++) {
            try {
                JSONObject o = arr.getJSONObject(i);
                final int idx = i;
                LinearLayout row = card();
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                ControlView cv = new ControlView(this);
                cv.alphaValue = (float)o.optDouble("alpha", 0.55);
                cv.buttonSize = 56;
                cv.label = o.optString("label", o.optString("name", ""));
                cv.applyStyle();
                row.addView(cv, new LinearLayout.LayoutParams(dp(56), dp(56)));
                LinearLayout col = new LinearLayout(this);
                col.setOrientation(LinearLayout.VERTICAL);
                col.setPadding(dp(10), 0, 0, 0);
                col.addView(text(o.optString("name"), 15, Color.WHITE, true));
                col.addView(text("Клавиша: " + o.optString("key") + "  ·  " + Math.round(o.optDouble("alpha", 0.55) * 100) + "%  ·  " + o.optInt("size", 56) + "dp", 12, Color.rgb(160, 170, 185), false));
                row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
                row.setOnClickListener(v -> editControl(idx, o));
                content.addView(row, lpCard());
                addSpace(6);
            } catch (Exception ignored) {}
        }
    }

    private void editControl(int idx, JSONObject o) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(8), dp(16), dp(8));

        box.addView(text("Название", 12, Color.GRAY, false));
        EditText name = new EditText(this);
        name.setText(o.optString("name")); name.setTextColor(Color.BLACK);
        box.addView(name);

        box.addView(text("Клавиша", 12, Color.GRAY, false));
        EditText key = new EditText(this);
        key.setText(o.optString("key")); key.setTextColor(Color.BLACK);
        key.setFocusable(true); key.setFocusableInTouchMode(true);
        key.setOnKeyListener((v, code, ev) -> {
            if (ev.getAction() == 0) {
                if (code == android.view.KeyEvent.KEYCODE_BACK) { key.setText("Esc"); }
                else key.setText(android.view.KeyEvent.keyCodeToString(code).replace("KEYCODE_", ""));
                return true;
            }
            return false;
        });
        box.addView(key);
        box.addView(miniBtn("Мышь: ЛКМ", v -> key.setText("MouseLeft")));
        box.addView(miniBtn("Мышь: ПКМ", v -> key.setText("MouseRight")));

        box.addView(text("Прозрачность", 12, Color.GRAY, false));
        SeekBar alpha = new SeekBar(this);
        alpha.setMax(100); alpha.setProgress((int)(o.optDouble("alpha", 0.55) * 100));
        box.addView(alpha);

        box.addView(text("Размер кнопки", 12, Color.GRAY, false));
        SeekBar size = new SeekBar(this);
        size.setMax(112); size.setProgress(Math.max(0, o.optInt("size", 56) - 28));
        box.addView(size);

        new AlertDialog.Builder(this)
            .setTitle("Редактировать кнопку")
            .setView(box)
            .setPositiveButton("Сохранить", (d, w) -> {
                try {
                    o.put("name", name.getText().toString());
                    o.put("label", o.optString("label", name.getText().toString()));
                    o.put("key", key.getText().toString());
                    o.put("alpha", alpha.getProgress() / 100.0);
                    o.put("size", 28 + size.getProgress());
                    JSONArray arr = LauncherConfig.controls(this);
                    arr.put(idx, o);
                    LauncherConfig.setControls(this, arr);
                    showTab(1);
                } catch (Exception ignored) {}
            })
            .setNegativeButton("Отмена", null)
            .show();
    }

    private void buildRenderTab() {
        LinearLayout r = card();
        r.addView(text("Рендерер", 16, Color.WHITE, true));
        r.addView(text("Выбери драйвер для запуска игры", 12, Color.rgb(150, 160, 175), false));
        String[] options = {"MobileGL", "MobileGL + SimpleFPEWrapper (старые версии)", "GL4ES", "Vanilla GL"};
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(ad);
        int cur = 0;
        for (int i = 0; i < options.length; i++) if (options[i].startsWith(LauncherConfig.renderer(this))) cur = i;
        sp.setSelection(cur);
        r.addView(sp);
        r.addView(miniBtn("Сохранить рендерер", v -> {
            LauncherConfig.setRenderer(this, options[sp.getSelectedItemPosition()].replace(" + SimpleFPEWrapper (старые версии)", ""));
            Toast.makeText(this, "Рендерер сохранён", Toast.LENGTH_SHORT).show();
        }));
        content.addView(r, lpCard());
        addSpace(12);
        LinearLayout mg = card();
        mg.addView(text("MobileGL", 16, Color.WHITE, true));
        mg.addView(text("Требуется установленный плагин MobileGL (top.mobilegl.plugin.ui) из GitHub tfgh6/MobileGL-Android-Plugin.", 12, Color.rgb(160, 170, 185), false));
        mg.addView(miniBtn("Открыть MobileGL", v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage("top.mobilegl.plugin.ui");
            if (i != null) startActivity(i);
            else Toast.makeText(this, "MobileGL не установлен", Toast.LENGTH_SHORT).show();
        }));
        content.addView(mg, lpCard());
    }

    private void launchGame() {
        long t0 = System.currentTimeMillis();
        Intent i = getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");
        if (i != null) startActivity(i);
        LauncherConfig.addPlayMillis(this, 1000 * 60 * 5);
        Toast.makeText(this, "Запуск игры… рендер: " + LauncherConfig.renderer(this) + ", RAM " + LauncherConfig.ramMb(this) + " МБ", Toast.LENGTH_LONG).show();
    }
}
