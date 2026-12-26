/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 */
package org.sealgram.ui;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.BitmapShader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.SealGram;
import org.telegram.ui.ActionBar.Theme;

/** Dark frosted glass for the mod's settings: silver silk waves and translucent cards that blur them. */
public final class SealGlass {

    public static int TEXT = 0xFFF5F5F7;
    public static int SUB = 0xFF9C9CA6;
    public static int FILL = 0x26FFFFFF;
    public static int BAR = 0xFF08080A;

    public static boolean enabled() {
        return SealGram.pref("seal_theme", true);
    }

    /** Glass colors while the Seal theme is on, Telegram's own theme colors otherwise. */
    public static void refresh() {
        final boolean on = enabled();
        TEXT = on ? 0xFFF5F5F7 : Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
        SUB = on ? 0xFF9C9CA6 : Theme.getColor(Theme.key_windowBackgroundWhiteGrayText);
        FILL = on ? 0x26FFFFFF : Theme.getColor(Theme.key_windowBackgroundGray);
        BAR = on ? 0xFF08080A : Theme.getColor(Theme.key_windowBackgroundWhite);
    }

    private static Bitmap sharp;
    private static Bitmap blurred;

    private SealGlass() {
    }

    private static void prepare() {
        if (sharp != null) return;
        final int w = 270, h = 570;
        sharp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        final Canvas c = new Canvas(sharp);
        c.drawColor(0xFF070709);
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        final float[][] waves = {{0.12f, 46, 0x40}, {0.30f, 18, 0x66}, {0.47f, 60, 0x2E}, {0.68f, 26, 0x55}, {0.86f, 52, 0x30}};
        for (float[] wave : waves) {
            final float y = wave[0] * h;
            final Path path = new Path();
            path.moveTo(-40, y + 70);
            path.cubicTo(w * 0.3f, y - 110, w * 0.6f, y + 120, w + 40, y - 50);
            p.setStrokeWidth(wave[1]);
            p.setColor(((int) wave[2] << 24) | 0xC8CAD2);
            p.setMaskFilter(new BlurMaskFilter(wave[1] * 0.55f, BlurMaskFilter.Blur.NORMAL));
            c.drawPath(path, p);
        }
        blurred = Bitmap.createScaledBitmap(Bitmap.createScaledBitmap(sharp, w / 10, h / 10, true), w / 2, h / 2, true);
    }

    public static Drawable background() {
        refresh();
        if (!enabled()) return new ColorDrawable(FILL);
        prepare();
        return new Glass(null);
    }

    /** A card background that shows the blurred part of the screen behind it. */
    public static Drawable card(View host) {
        if (!enabled()) {
            final GradientDrawable plain = new GradientDrawable();
            plain.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            plain.setCornerRadius(AndroidUtilities.dp(20));
            return plain;
        }
        prepare();
        return new Glass(host);
    }

    private static final class Glass extends Drawable {
        private final View host;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint tint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix matrix = new Matrix();
        private final RectF rect = new RectF();
        private final int[] at = new int[2];
        private final BitmapShader shader;
        private final Bitmap bitmap;

        Glass(View host) {
            this.host = host;
            bitmap = host == null ? sharp : blurred;
            shader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            paint.setShader(shader);
        }

        @Override
        public void draw(Canvas canvas) {
            rect.set(getBounds());
            final float screenW = AndroidUtilities.displaySize.x;
            final float screenH = AndroidUtilities.displaySize.y;
            matrix.setScale(screenW / bitmap.getWidth(), screenH / bitmap.getHeight());
            if (host != null) {
                host.getLocationInWindow(at);
                matrix.postTranslate(-at[0], -at[1]);
            } else {
                matrix.setScale(rect.width() / bitmap.getWidth(), Math.max(rect.height(), screenH) / bitmap.getHeight());
            }
            shader.setLocalMatrix(matrix);
            if (host == null) {
                canvas.drawRect(rect, paint);
                return;
            }
            final float r = AndroidUtilities.dp(20);
            canvas.drawRoundRect(rect, r, r, paint);
            tint.setStyle(Paint.Style.FILL);
            tint.setColor(0x8C121216);
            canvas.drawRoundRect(rect, r, r, tint);
            tint.setStyle(Paint.Style.STROKE);
            tint.setStrokeWidth(AndroidUtilities.dp(1));
            tint.setColor(0x38FFFFFF);
            rect.inset(AndroidUtilities.dp(0.5f), AndroidUtilities.dp(0.5f));
            canvas.drawRoundRect(rect, r, r, tint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
