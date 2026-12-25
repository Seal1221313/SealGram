/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.spy;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.text.style.ReplacementSpan;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.R;

public class SealTrashSpan extends ReplacementSpan {

    public static final int ICON = 13;
    public static final int GAP = 4;

    private Drawable drawable;

    public static int width() {
        return AndroidUtilities.dp(ICON + GAP);
    }

    @Override
    public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
        return width();
    }

    @Override
    public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
        if (drawable == null) {
            drawable = ApplicationLoader.applicationContext.getResources().getDrawable(R.drawable.msg_delete).mutate();
        }
        int size = AndroidUtilities.dp(ICON);
        float cy = (top + bottom) / 2f;
        drawable.setColorFilter(new PorterDuffColorFilter(paint.getColor(), PorterDuff.Mode.SRC_IN));
        drawable.setAlpha(paint.getAlpha());
        drawable.setBounds((int) x, (int) (cy - size / 2f), (int) x + size, (int) (cy + size / 2f));
        drawable.draw(canvas);
    }
}
