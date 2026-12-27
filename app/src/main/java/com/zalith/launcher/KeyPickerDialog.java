package com.zalith.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Экранная клавиатура для выбора любой клавиши + отдельные ЛКМ / ПКМ / СКМ. */
public final class KeyPickerDialog {
    public interface OnKey {
        void picked(String key, String shown);
    }

    private static final String[][] ROWS = {
        {"Esc", "F1", "F2", "F3", "F4", "F5", "F6", "F7", "F8", "F9", "F10", "F11", "F12"},
        {"`", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "Backspace"},
        {"Tab", "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "[", "]", "\\"},
        {"Caps", "A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'", "Enter"},
        {"Shift", "Z", "X", "C", "V", "B", "N", "M", ",", ".", "/", "ShiftR"},
        {"Ctrl", "Alt", "Space", "AltGr", "CtrlR", "Insert", "Delete", "Home", "End", "PgUp", "PgDn"},
        {"Up", "Left", "Down", "Right", "Num0", "Num1", "Num2", "Num3", "Num4", "Num5"},
        {"Num6", "Num7", "Num8", "Num9", "Num*", "Num+", "Num-", "Num/", "Num.", "NumEnter"}
    };

    private KeyPickerDialog() {}

    public static void show(Activity act, String current, OnKey cb) {
        final AlertDialog[] holder = new AlertDialog[1];
        LinearLayout root = new LinearLayout(act);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(16, 19, 26));
        float d = act.getResources().getDisplayMetrics().density;
        int pad = Math.round(8 * d);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(act);
        title.setText("Выберите клавишу (сейчас: " + current + ")");
        title.setTextColor(Color.rgb(240, 243, 250));
        title.setTextSize(13);
        title.setPadding(pad, pad, pad, pad);
        root.addView(title);

        Runnable close = () -> { if (holder[0] != null) holder[0].dismiss(); };
        LinearLayout mouseRow = new LinearLayout(act);
        mouseRow.setOrientation(LinearLayout.HORIZONTAL);
        String[][] mouse = {{"ЛКМ", "MouseLeft"}, {"ПКМ", "MouseRight"}, {"СКМ", "MouseMiddle"}};
        for (String[] m : mouse) {
            Button b = new Button(act);
            b.setText(m[0]); b.setTextColor(Color.WHITE); b.setTextSize(13);
            b.setAllCaps(false); b.setBackground(btnBg(Color.rgb(52, 86, 160), d));
            b.setPadding(0, 0, 0, 0);
            b.setOnClickListener(v -> { cb.picked(m[1], m[0]); close.run(); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Math.round(44 * d), 1f);
            lp.setMargins(pad / 2, pad / 2, pad / 2, pad / 2);
            mouseRow.addView(b, lp);
        }
        root.addView(mouseRow);

        for (String[] row : ROWS) {
            HorizontalScrollView hsv = new HorizontalScrollView(act);
            hsv.setHorizontalScrollBarEnabled(false);
            LinearLayout rl = new LinearLayout(act);
            rl.setOrientation(LinearLayout.HORIZONTAL);
            for (String k : row) {
                Button b = new Button(act);
                b.setText(k);
                b.setTextSize(12);
                b.setTextColor(Color.rgb(235, 240, 250));
                b.setAllCaps(false);
                b.setPadding(0, 0, 0, 0);
                b.setMinWidth(0);
                b.setMinimumWidth(0);
                b.setBackground(btnBg(Color.rgb(34, 40, 54), d));
                int w = Math.max(Math.round(38 * d), Math.round((k.length() * 9 + 18) * d));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, Math.round(40 * d));
                lp.setMargins(Math.round(2 * d), Math.round(2 * d), Math.round(2 * d), Math.round(2 * d));
                rl.addView(b, lp);
                b.setOnClickListener(v -> { cb.picked(k, k); close.run(); });
            }
            hsv.addView(rl);
            root.addView(hsv);
        }

        AlertDialog dlg = new AlertDialog.Builder(act)
            .setTitle("Клавиатура")
            .setView(root)
            .setNegativeButton("Отмена", null)
            .create();
        holder[0] = dlg;
        dlg.show();
    }

    private static GradientDrawable btnBg(int color, float d) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(10f * d);
        return g;
    }
}
