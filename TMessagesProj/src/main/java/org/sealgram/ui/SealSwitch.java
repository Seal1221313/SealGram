/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 */
package org.sealgram.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import org.telegram.messenger.AndroidUtilities;

import java.util.function.Consumer;

/** iPhone style switch: tap or drag, with a sliding white knob. */
public class SealSwitch extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Consumer<Boolean> change;
    private boolean checked;
    private float position;
    private float downX;
    private ValueAnimator animator;

    public SealSwitch(Context context, boolean checked, Consumer<Boolean> change) {
        super(context);
        this.checked = checked;
        this.change = change;
        position = checked ? 1f : 0f;
        setClickable(true);
    }

    public void toggle() {
        set(!checked);
    }

    private void set(boolean value) {
        final boolean changed = value != checked;
        checked = value;
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(position, value ? 1f : 0f);
        animator.addUpdateListener(a -> {
            position = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.setInterpolator(new OvershootInterpolator(1.1f));
        animator.setDuration(260);
        animator.start();
        if (changed && change != null) change.accept(value);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        final float x = event.getX();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = x;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            case MotionEvent.ACTION_UP:
                final float moved = x - downX;
                set(Math.abs(moved) < AndroidUtilities.dp(8) ? !checked : moved > 0);
                return true;
            default:
                return true;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final float w = getWidth(), h = getHeight();
        final float t = Math.max(0f, Math.min(1f, position));
        paint.setColor(0x66787880);
        canvas.drawRoundRect(0, 0, w, h, h / 2, h / 2, paint);
        paint.setColor(0xFF34C759);
        paint.setAlpha((int) (255 * t));
        canvas.drawRoundRect(0, 0, w, h, h / 2, h / 2, paint);
        final float r = h / 2 - AndroidUtilities.dp(2);
        final float cx = h / 2 + (w - h) * t;
        paint.setColor(0x33000000);
        canvas.drawCircle(cx, h / 2 + AndroidUtilities.dp(1.5f), r, paint);
        paint.setColor(0xFFFFFFFF);
        canvas.drawCircle(cx, h / 2, r, paint);
    }
}
