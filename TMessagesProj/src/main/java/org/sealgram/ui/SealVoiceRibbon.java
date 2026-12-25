/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.SealGramI18n;
import org.telegram.messenger.SealVoice;

/** Small floating strip with all voice presets: tap one and the strip closes. Used while recording and in calls. */
public final class SealVoiceRibbon {

    private static PopupWindow current;

    private SealVoiceRibbon() {
    }

    public static void show(Context context, View anchor) {
        try {
            dismiss();
            final int active = SealVoice.preset();
            final int height = AndroidUtilities.dp(86);
            final int screenWidth = AndroidUtilities.displaySize.x;
            final int width = Math.min(screenWidth - AndroidUtilities.dp(16), AndroidUtilities.dp(68) * SealVoice.KEYS.length + AndroidUtilities.dp(16));

            final LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(6), AndroidUtilities.dp(6), AndroidUtilities.dp(6));
            final HorizontalScrollView scroll = new HorizontalScrollView(context);
            scroll.setHorizontalScrollBarEnabled(false);
            scroll.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

            final GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xF2202327);
            bg.setCornerRadius(AndroidUtilities.dp(22));
            final FrameLayout box = new FrameLayout(context);
            box.setBackground(bg);
            box.setElevation(AndroidUtilities.dp(8));
            box.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            final PopupWindow window = new PopupWindow(box, width, height, false);
            window.setOutsideTouchable(true);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setTouchInterceptor((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_OUTSIDE) {
                    window.dismiss();
                }
                return false;
            });
            window.setOnDismissListener(() -> {
                if (current == window) {
                    current = null;
                }
            });

            for (int i = 0; i < SealVoice.KEYS.length; i++) {
                final int id = i;
                row.addView(chip(context, i, i == active, v -> {
                    SealVoice.setPreset(id);
                    v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                    window.dismiss();
                }));
            }

            final int[] loc = new int[2];
            anchor.getLocationOnScreen(loc);
            int x = loc[0] + anchor.getWidth() / 2 - width / 2;
            x = Math.max(AndroidUtilities.dp(8), Math.min(x, screenWidth - width - AndroidUtilities.dp(8)));
            int y = loc[1] - height - AndroidUtilities.dp(10);
            if (y < AndroidUtilities.dp(24)) {
                y = loc[1] + anchor.getHeight() + AndroidUtilities.dp(10);
            }
            current = window;
            window.showAtLocation(anchor.getRootView(), Gravity.NO_GRAVITY, x, y);
            final int selectedX = active * AndroidUtilities.dp(68);
            scroll.post(() -> scroll.scrollTo(Math.max(0, selectedX - width / 2 + AndroidUtilities.dp(34)), 0));
            AndroidUtilities.runOnUIThread(() -> {
                if (current == window) {
                    window.dismiss();
                }
            }, 8000);
        } catch (Throwable ignore) {
        }
    }

    public static void dismiss() {
        try {
            if (current != null) {
                current.dismiss();
            }
        } catch (Throwable ignore) {
        }
        current = null;
    }

    private static View chip(Context context, int index, boolean selected, View.OnClickListener click) {
        final LinearLayout chip = new LinearLayout(context);
        chip.setOrientation(LinearLayout.VERTICAL);
        chip.setGravity(Gravity.CENTER_HORIZONTAL);
        chip.setLayoutParams(new LinearLayout.LayoutParams(AndroidUtilities.dp(68), ViewGroup.LayoutParams.MATCH_PARENT));
        chip.setOnClickListener(click);

        final GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(selected ? 0xFF3390EC : 0x33FFFFFF);
        final ImageView icon = new ImageView(context);
        icon.setImageResource(SealVoice.ICONS[index]);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setColorFilter(selected ? Color.WHITE : 0xFFE8F1FA);
        final int iconPad = AndroidUtilities.dp(11);
        icon.setPadding(iconPad, iconPad, iconPad, iconPad);
        icon.setBackground(circle);
        chip.addView(icon, new LinearLayout.LayoutParams(AndroidUtilities.dp(46), AndroidUtilities.dp(46)));

        final TextView label = new TextView(context);
        label.setText(SealGramI18n.t(SealVoice.KEYS[index]));
        label.setTextColor(selected ? 0xFF8CC8FF : Color.WHITE);
        label.setTextSize(11);
        label.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setGravity(Gravity.CENTER);
        final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(AndroidUtilities.dp(64), ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = AndroidUtilities.dp(4);
        chip.addView(label, lp);
        return chip;
    }
}
