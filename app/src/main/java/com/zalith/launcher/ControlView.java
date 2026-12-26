package com.zalith.launcher;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.TextView;

public final class ControlView extends TextView {
    public float alphaValue = 0.55f;
    public int buttonSize = 56;
    public String key = "W";
    public String label = "WASD";

    public ControlView(Context c) { this(c, null); }
    public ControlView(Context c, AttributeSet a) {
        super(c, a);
        setGravity(Gravity.CENTER);
        setTextColor(Color.WHITE);
        setTextSize(12);
        setPadding(8, 8, 8, 8);
        setClickable(true);
        applyStyle();
    }

    public void applyStyle() {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(buttonSize * 0.30f);
        g.setColor(Color.argb((int)(alphaValue * 255), 28, 32, 42));
        g.setStroke(2, Color.argb((int)(Math.min(1f, alphaValue + 0.2f) * 255), 120, 150, 220));
        setBackground(g);
        setText(label);
        int px = Math.round(buttonSize * getResources().getDisplayMetrics().density);
        setWidth(px); setHeight(px);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            setPressed(true);
            return true;
        }
        if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) {
            setPressed(false);
            return true;
        }
        return super.onTouchEvent(e);
    }
}
