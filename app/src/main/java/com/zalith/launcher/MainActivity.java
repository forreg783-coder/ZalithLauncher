package com.zalith.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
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
    private static final int BG = Color.rgb(10, 12, 17);
    private static final int CARD = Color.rgb(20, 24, 33);
    private static final int CARD2 = Color.rgb(28, 34, 47);
    private static final int ACCENT = Color.rgb(61, 123, 255);
    private static final int ACCENT2 = Color.rgb(122, 92, 255);
    private static final int TEXT = Color.rgb(240, 243, 250);
    private static final int MUTED = Color.rgb(148, 160, 178);
    private static final int GREEN = Color.rgb(63, 200, 130);
    private static final int REQ_IMPORT = 4101;

    private FrameLayout root;
    private LinearLayout content;
    private String pendingCategory = ImportManager.OTHER;
    private int currentTab = -1;
    private float touchStartY, touchStartX;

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

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private GradientDrawable rounded(int color, float radiusDp, int strokeColor) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) g.setStroke(dp(1), strokeColor);
        return g;
    }

    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(rounded(CARD, 18, Color.rgb(36, 44, 60)));
        l.setPadding(dp(16), dp(14), dp(16), dp(14));
        return l;
    }

    private Button pillButton(String label, int bg, int textColor, int heightDp) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(15);
        b.setTextColor(textColor);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(rounded(bg, 14, 0));
        b.setPadding(dp(14), 0, dp(14), 0);
        b.setMinHeight(dp(heightDp));
        b.setStateListAnimator(null);
        return b;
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
        col.setPadding(dp(22), dp(22), dp(22), dp(22));
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));

        // лого "L" из HUD
        FrameLayout logoWrap = new FrameLayout(this);
        logoWrap.setBackground(rounded(Color.rgb(26, 32, 46), 26, Color.rgb(61, 90, 150)));
        TextView logo = text("L", 46, ACCENT, true);
        logo.setGravity(Gravity.CENTER);
        logoWrap.addView(logo, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(dp(84), dp(84));
        col.addView(logoWrap, llp);

        TextView name = text("Zalith Launcher", 27, TEXT, true);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, dp(12), 0, 0);
        col.addView(name);
        TextView sub = text("Minecraft · Java Edition", 13, MUTED, false);
        sub.setGravity(Gravity.CENTER);
        col.addView(sub);

        View sp = new View(this); col.addView(sp, new LinearLayout.LayoutParams(1, dp(22)));

        Button play = pillButton("ИГРАТЬ", ACCENT, Color.WHITE, 68);
        play.setTextSize(21);
        play.setOnClickListener(v -> launchGame());
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, dp(68));
        col.addView(play, plp);

        // быстрые действия
        LinearLayout quick = new LinearLayout(this);
        quick.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(-1, -2);
        qlp.setMargins(0, dp(12), 0, 0);
        col.addView(quick, qlp);

        Button imp = pillButton("Импорт", CARD2, TEXT, 50);
        imp.setOnClickListener(v -> showCategoryPicker());
        quick.addView(imp, new LinearLayout.LayoutParams(0, dp(50), 1f));

        // вкладки
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        String[] tabs = {"Настройки", "Управление", "Рендеры", "Импорт"};
        boolean[] active = {false, false, false, false};
        for (int i = 0; i < tabs.length; i++) {
            final int idx = i;
            Button t = pillButton(tabs[i], CARD2, TEXT, 54);
            t.setTextSize(13);
            t.setOnClickListener(v -> showTab(idx));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(54), 1f);
            lp.setMargins(dp(3), dp(12), dp(3), 0);
            nav.addView(t, lp);
        }
        col.addView(nav, new LinearLayout.LayoutParams(-1, -2));
    }

    private void showImportPicker() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(i, REQ_IMPORT);
    }

    private void showCategoryPicker() {
        String[] items = new String[ImportManager.CATEGORY_NAMES.length];
        for (int i = 0; i < items.length; i++) items[i] = ImportManager.CATEGORY_NAMES[i];
        new AlertDialog.Builder(this)
            .setTitle("Куда импортировать?")
            .setItems(items, (d, which) -> {
                pendingCategory = ImportManager.CATEGORIES[which];
                showImportPicker();
            })
            .show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 4102 && data != null) {
            if (data.getComponent() != null) {
                Intent i = new Intent(Intent.ACTION_MAIN);
                i.addCategory(Intent.CATEGORY_LAUNCHER);
                i.setComponent(data.getComponent());
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                LauncherConfig.addPlayMillis(this, 1000 * 60 * 5);
            }
            return;
        }
        if (req != REQ_IMPORT || res != RESULT_OK || data == null) return;
        List<Uri> uris = new ArrayList<>();
        if (data.getClipData() != null) {
            for (int i = 0; i < data.getClipData().getItemCount(); i++) uris.add(data.getClipData().getItemAt(i).getUri());
        } else if (data.getData() != null) {
            uris.add(data.getData());
        }
        int ok = 0;
        StringBuilder log = new StringBuilder();
        for (Uri u : uris) {
            String name = ImportManager.displayName(this, u);
            String cat = pendingCategory != null && !pendingCategory.isEmpty() ? pendingCategory : ImportManager.guessCategory(name);
            pendingCategory = null;
            var f = ImportManager.importFile(this, u, cat);
            if (f != null) {
                ok++;
                log.append(name).append(" → ").append(cat).append("\n");
            }
        }
        Toast.makeText(this, "Импортировано: " + ok + " файл(ов)", Toast.LENGTH_SHORT).show();
        if (ok > 0) showTab(3);
    }

    private void showTab(int idx) {
        clear();
        currentTab = idx;
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setPadding(dp(14), dp(12), dp(14), dp(20));
        sv.setFillViewport(true);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, 0, 0, dp(60));
        sv.addView(content);
        root.addView(sv, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        Button back = pillButton("‹", CARD2, TEXT, 44);
        back.setTextSize(24);
        back.setPadding(0, 0, 0, 0);
        back.setOnClickListener(v -> showHome());
        top.addView(back, new LinearLayout.LayoutParams(dp(44), dp(44)));
        String[] names = {"Настройки", "Управление", "Рендеры", "Импорт"};
        TextView h = text(names[idx], 21, TEXT, true);
        h.setPadding(dp(12), 0, 0, 0);
        top.addView(h);
        content.addView(top, new LinearLayout.LayoutParams(-1, -2));
        addSpace(14);

        switch (idx) {
            case 0: buildSettingsTab(); break;
            case 1: buildControlsTab(); break;
            case 2: buildRenderTab(); break;
            default: buildImportTab(); break;
        }
    }

    private void addSpace(int h) {
        View v = new View(this);
        content.addView(v, new LinearLayout.LayoutParams(1, dp(h)));
    }

    private LinearLayout.LayoutParams lpCard() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dp(10));
        return lp;
    }

    private Button miniBtn(String s, View.OnClickListener l) {
        Button b = pillButton(s, Color.rgb(40, 49, 67), TEXT, 42);
        b.setTextSize(13);
        return b;
    }

    private void buildSettingsTab() {
        LinearLayout ram = card();
        ram.addView(text("Оперативная память", 17, TEXT, true));
        TextView ramVal = text(LauncherConfig.ramMb(this) + " МБ", 13, MUTED, false);
        ram.addView(ramVal);
        SeekBar sb = new SeekBar(this);
        sb.setMax(72);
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
        LinearLayout rb = new LinearLayout(this); rb.setOrientation(LinearLayout.HORIZONTAL);
        Button minus = miniBtn("-512", v -> { int m = Math.max(512, LauncherConfig.ramMb(this) - 512); LauncherConfig.setRamMb(this, m); sb.setProgress((m - 512) / 512); });
        Button plus = miniBtn("+512", v -> { int m = Math.min(8192, LauncherConfig.ramMb(this) + 512); LauncherConfig.setRamMb(this, m); sb.setProgress(Math.min(72, (m - 512) / 512)); });
        rb.addView(minus, new LinearLayout.LayoutParams(0, dp(42), 1f));
        rb.addView(plus, new LinearLayout.LayoutParams(0, dp(42), 1f));
        ram.addView(rb);

        LinearLayout manual = new LinearLayout(this); manual.setOrientation(LinearLayout.HORIZONTAL); manual.setGravity(Gravity.CENTER_VERTICAL);
        EditText ramInput = new EditText(this);
        ramInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        ramInput.setHint("Введи ОЗУ, МБ");
        ramInput.setText(String.valueOf(LauncherConfig.ramMb(this)));
        ramInput.setTextColor(TEXT); ramInput.setHintTextColor(Color.rgb(105, 115, 130));
        ramInput.setBackground(rounded(CARD2, 10, Color.rgb(46, 56, 76)));
        ramInput.setPadding(dp(10), dp(6), dp(10), dp(6));
        manual.addView(ramInput, new LinearLayout.LayoutParams(0, dp(46), 1f));
        Button ramApply = miniBtn("OK", v -> {
            try {
                int mb = Integer.parseInt(ramInput.getText().toString().trim());
                mb = Math.max(256, Math.min(16384, mb));
                LauncherConfig.setRamMb(this, mb);
                ramVal.setText(mb + " МБ");
                sb.setProgress(Math.max(0, Math.min(72, (mb - 512) / 512)));
                Toast.makeText(this, "ОЗУ: " + mb + " МБ", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Введи число", Toast.LENGTH_SHORT).show();
            }
        });
        manual.addView(ramApply, new LinearLayout.LayoutParams(dp(60), dp(46)));
        ram.addView(manual);
        content.addView(ram, lpCard());

        LinearLayout user = card();
        user.addView(text("Ник в игре", 17, TEXT, true));
        EditText et = new EditText(this);
        et.setText(LauncherConfig.username(this));
        et.setTextColor(TEXT); et.setHint("Steve"); et.setHintTextColor(Color.rgb(105, 115, 130));
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        et.setBackground(rounded(CARD2, 10, Color.rgb(46, 56, 76)));
        et.setPadding(dp(10), dp(6), dp(10), dp(6));
        user.addView(et);
        user.addView(miniBtn("Сохранить", v -> { LauncherConfig.setUsername(this, et.getText().toString().trim()); Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show(); }),
            new LinearLayout.LayoutParams(-1, dp(42)));
        content.addView(user, lpCard());

        LinearLayout act = card();
        act.addView(text("Активность", 17, TEXT, true));
        long ms = LauncherConfig.playMillis(this);
        long h = ms / 3600000L, m = (ms / 60000L) % 60;
        act.addView(text("Всего наиграно: " + h + " ч " + m + " м", 14, GREEN, false));
        act.addView(text("Последний запуск: " + new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.ROOT).format(new Date(0)), 13, MUTED, false));
        content.addView(act, lpCard());
    }

    private void buildControlsTab() {
        content.addView(text("Кнопки управления", 17, TEXT, true));
        content.addView(text("Нажми на карточку — отредактируешь название, клавишу (клавиатура/мышь), прозрачность и размер.", 12, MUTED, false));
        addSpace(10);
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
                col.setPadding(dp(12), 0, 0, 0);
                col.addView(text(o.optString("name"), 16, TEXT, true));
                col.addView(text(o.optString("key") + "  ·  " + Math.round(o.optDouble("alpha", 0.55) * 100) + "%  ·  " + o.optInt("size", 56) + " скругл.", 12, MUTED, false));
                row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
                row.setOnClickListener(v -> editControl(idx, o));
                content.addView(row, lpCard());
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
        Button keyBtn = miniBtn("Клавиша: " + o.optString("key"), null);
        keyBtn.setTextSize(14);
        String[] chosen = {o.optString("key", "W")};
        keyBtn.setText("Клавиша: " + chosen[0]);
        keyBtn.setOnClickListener(v -> KeyPickerDialog.show(this, chosen[0], (key, shown) -> {
            chosen[0] = key;
            keyBtn.setText("Клавиша: " + shown);
        }));
        box.addView(keyBtn, new LinearLayout.LayoutParams(-1, dp(46)));

        box.addView(text("Мышь", 12, Color.GRAY, false));
        LinearLayout mouse = new LinearLayout(this); mouse.setOrientation(LinearLayout.HORIZONTAL);
        String[][] mm = {{"ЛКМ", "MouseLeft"}, {"ПКМ", "MouseRight"}, {"СКМ", "MouseMiddle"}};
        for (String[] m : mm) {
            mouse.addView(miniBtn(m[0], v -> { chosen[0] = m[1]; keyBtn.setText("Клавиша: " + m[0]); }), new LinearLayout.LayoutParams(0, dp(40), 1f));
        }
        box.addView(mouse);

        box.addView(text("Прозрачность", 12, Color.GRAY, false));
        SeekBar alpha = new SeekBar(this);
        alpha.setMax(100); alpha.setProgress((int)(o.optDouble("alpha", 0.55) * 100));
        box.addView(alpha);

        box.addView(text("Размер и скругление", 12, Color.GRAY, false));
        SeekBar size = new SeekBar(this);
        size.setMax(112); size.setProgress(Math.max(0, o.optInt("size", 56) - 28));
        box.addView(size);

        new AlertDialog.Builder(this)
            .setTitle("Кнопка")
            .setView(box)
            .setPositiveButton("Сохранить", (d, w) -> {
                try {
                    o.put("name", name.getText().toString());
                    o.put("label", o.optString("label", name.getText().toString()));
                    o.put("key", chosen[0]);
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
        r.addView(text("Рендерер", 17, TEXT, true));
        r.addView(text("Выбери драйвер для запуска игры", 12, MUTED, false));
        String[] options = {"MobileGL", "MobileGL + SimpleFPEWrapper", "GL4ES", "Vanilla GL"};
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(ad);
        for (int i = 0; i < options.length; i++) if (options[i].startsWith(LauncherConfig.renderer(this))) sp.setSelection(i);
        r.addView(sp);
        r.addView(miniBtn("Сохранить", v -> {
            LauncherConfig.setRenderer(this, options[sp.getSelectedItemPosition()].replace(" + SimpleFPEWrapper", ""));
            Toast.makeText(this, "Рендерер сохранён", Toast.LENGTH_SHORT).show();
        }), new LinearLayout.LayoutParams(-1, dp(42)));
        content.addView(r, lpCard());

        LinearLayout mg = card();
        mg.addView(text("MobileGL", 17, TEXT, true));
        mg.addView(text("Нужен установленный плагин MobileGL (top.mobilegl.plugin.ui) — github.com/tfgh6/MobileGL-Android-Plugin", 12, MUTED, false));
        mg.addView(miniBtn("Открыть MobileGL", v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage("top.mobilegl.plugin.ui");
            if (i == null) i = getPackageManager().getLaunchIntentForPackage("top.mobilegl.plugin");
            if (i != null) { startActivity(i); return; }
            try {
                Intent market = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=top.mobilegl.plugin.ui"));
                startActivity(market);
            } catch (Exception e) {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/tfgh6/MobileGL-Android-Plugin/releases"))); }
                catch (Exception e2) { Toast.makeText(this, "MobileGL не установлен", Toast.LENGTH_SHORT).show(); }
            }
        }), new LinearLayout.LayoutParams(-1, dp(42)));
        content.addView(mg, lpCard());
    }

    private void buildImportTab() {
        content.addView(text("Импорт файлов", 17, TEXT, true));
        content.addView(text("Нажми на категорию — откроется выбор файлов. Моды, шейдеры и ресурс-паки раскладываются автоматически.", 12, MUTED, false));
        addSpace(10);

        for (int i = 0; i < ImportManager.CATEGORIES.length; i++) {
            final String cat = ImportManager.CATEGORIES[i];
            final String cname = ImportManager.CATEGORY_NAMES[i];
            LinearLayout c = card();
            LinearLayout head = new LinearLayout(this);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            TextView title = text(cname + "  ·  " + cat, 16, TEXT, true);
            head.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
            int count = ImportManager.list(this, cat).size();
            head.addView(text(count + " шт.", 12, MUTED, false));
            c.addView(head);
            c.addView(miniBtn("Импортировать файлы", v -> {
                pendingCategory = cat;
                showImportPicker();
            }), new LinearLayout.LayoutParams(-1, dp(42)));
            List<String> files = ImportManager.list(this, cat);
            if (!files.isEmpty()) {
                for (int k = 0; k < Math.min(6, files.size()); k++) {
                    c.addView(text("• " + files.get(k), 12, GREEN, false));
                }
                if (files.size() > 6) c.addView(text("… и ещё " + (files.size() - 6), 12, MUTED, false));
            } else {
                c.addView(text("Пусто", 12, MUTED, false));
            }
            content.addView(c, lpCard());
        }
    }

    private void launchGame() {
        // 1) Pojav-совместимые и мобильные Minecraft
        String[] pkgs = {
            "net.kdt.pojavlaunch", "com.mio.launcher", "com.fcl.plugin.mobilegl",
            "com.fcl.plugin", "com.tungsten.fcl", "com.mojang.minecraftpe",
            "net.zhuoweizhang.mcpelauncher", "com.mojang.minecraft"
        };
        for (String p : pkgs) {
            Intent i = getPackageManager().getLaunchIntentForPackage(p);
            if (i != null) {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                LauncherConfig.addPlayMillis(this, 1000 * 60 * 5);
                Toast.makeText(this, "Запуск " + p + " · " + LauncherConfig.renderer(this) + " · " + LauncherConfig.ramMb(this) + " МБ", Toast.LENGTH_LONG).show();
                return;
            }
        }
        // 2) если ничего не найдено — показать диалог выбора приложения
        Toast.makeText(this, "Minecraft-лаунчер не найден — выбери приложение вручную", Toast.LENGTH_LONG).show();
        Intent pick = new Intent(Intent.ACTION_MAIN);
        pick.addCategory(Intent.CATEGORY_LAUNCHER);
        startActivityForResult(Intent.createChooser(pick, "Запустить игру через…"), 4102);
    }
}
