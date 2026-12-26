/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.guard;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.sealgram.ui.SealSwitch;

public final class ShieldDialog {
    private static final int BG = 0xFF0B0B0E;
    private static final int CARD = 0x14FFFFFF;
    private static final int ACCENT = 0xFFF5F5F7;
    private static final int BTN = 0x1FFFFFFF;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int SUB = 0xFF9C9CA6;

    private static final int[] TOGGLE_LABEL = {GuardLang.T_CONTACT, GuardLang.T_LOTTIE, GuardLang.T_SCAM,
            GuardLang.T_SESSION, GuardLang.T_FILE, GuardLang.T_META};
    private static final int[] STAT_LABEL = {GuardLang.ST_CONTACT, GuardLang.ST_LOTTIE, GuardLang.ST_SCAM,
            GuardLang.ST_SESSION, GuardLang.ST_FILE, GuardLang.ST_META};

    private ShieldDialog() {
    }

    private static int dp(Context c, int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    private static GradientDrawable round(Context c, int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    private static TextView label(Context c, String s, int sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return t;
    }

    private static LinearLayout card(Activity a, String title) {
        LinearLayout c = new LinearLayout(a);
        c.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable glass = round(a, CARD, 20);
        glass.setStroke(dp(a, 1), 0x33FFFFFF);
        c.setBackground(glass);
        c.setPadding(dp(a, 16), dp(a, 14), dp(a, 16), dp(a, 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(a, 12));
        c.setLayoutParams(lp);
        TextView t = label(a, title, 17, WHITE, true);
        t.setPadding(0, 0, 0, dp(a, 6));
        c.addView(t);
        return c;
    }

    private static View toggle(Activity a, String text, boolean checked, final CompoundButton.OnCheckedChangeListener l) {
        LinearLayout row = new LinearLayout(a);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(a, 9), 0, dp(a, 9));
        TextView t = label(a, text, 15, WHITE, false);
        t.setPadding(0, 0, dp(a, 12), 0);
        row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final SealSwitch s = new SealSwitch(a, checked, on -> l.onCheckedChanged(null, on));
        row.addView(s, new LinearLayout.LayoutParams(dp(a, 51), dp(a, 31)));
        row.setOnClickListener(v -> s.toggle());
        return row;
    }

    private static TextView button(Activity a, String text, View.OnClickListener l) {
        TextView b = label(a, text, 14, WHITE, true);
        b.setMinHeight(dp(a, 44));
        b.setGravity(Gravity.CENTER);
        b.setBackground(round(a, BTN, 22));
        b.setPadding(dp(a, 14), dp(a, 10), dp(a, 14), dp(a, 10));
        b.setClickable(true);
        b.setOnClickListener(l);
        return b;
    }

    private static void refresh(TextView[] rows) {
        for (int i = 0; i < rows.length; i++) {
            rows[i].setText(GuardLang.t(STAT_LABEL[i]) + ": " + Shield.count(Shield.ALL[i]));
        }
    }

    public static void show(final Activity a) {
        if (a == null || a.isFinishing()) {
            return;
        }
        final Dialog dlg = new Dialog(a, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        LinearLayout shell = new LinearLayout(a);
        shell.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable base = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF26262C, BG, BG, 0xFF1C1C22});
        base.setCornerRadius(dp(a, 24));
        shell.setBackground(base);

        LinearLayout head = new LinearLayout(a);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(a, 20), dp(a, 16), dp(a, 12), dp(a, 8));
        LinearLayout titles = new LinearLayout(a);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(label(a, GuardLang.t(GuardLang.HUB_TITLE), 20, WHITE, true));
        head.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = label(a, "\u2715", 20, SUB, false);
        close.setPadding(dp(a, 14), dp(a, 6), dp(a, 14), dp(a, 6));
        close.setClickable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dlg.dismiss();
            }
        });
        head.addView(close);
        shell.addView(head);

        LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(a, 14), dp(a, 6), dp(a, 14), dp(a, 28));

        LinearLayout prot = card(a, GuardLang.t(GuardLang.HUB_PROT));
        for (int i = 0; i < Shield.ALL.length; i++) {
            final String key = Shield.ALL[i];
            prot.addView(toggle(a, GuardLang.t(TOGGLE_LABEL[i]), Shield.on(key),
                    new CompoundButton.OnCheckedChangeListener() {
                        @Override
                        public void onCheckedChanged(CompoundButton b, boolean on) {
                            Shield.set(key, on);
                        }
                    }));
        }
        body.addView(prot);

        LinearLayout stats = card(a, GuardLang.t(GuardLang.ST_HDR));
        final TextView[] rows = new TextView[Shield.ALL.length];
        for (int i = 0; i < rows.length; i++) {
            rows[i] = label(a, "", 14, ACCENT, false);
            rows[i].setPadding(0, dp(a, 3), 0, dp(a, 3));
            stats.addView(rows[i]);
        }
        refresh(rows);
        LinearLayout btns = new LinearLayout(a);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setPadding(0, dp(a, 10), 0, 0);
        TextView reset = button(a, GuardLang.t(GuardLang.HUB_RESET), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Shield.resetStats();
                refresh(rows);
            }
        });
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        l1.setMargins(0, 0, dp(a, 8), 0);
        btns.addView(reset, l1);
        TextView done = button(a, GuardLang.t(GuardLang.HUB_CLOSE), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dlg.dismiss();
            }
        });
        btns.addView(done, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        stats.addView(btns);
        body.addView(stats);

        LinearLayout gram = card(a, GuardLang.t(GuardLang.G_TITLE));
        gram.addView(toggle(a, GuardLang.t(GuardLang.G_TOGGLE), Shield.on("grammar"),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton b, boolean on) {
                        Shield.set("grammar", on);
                    }
                }));
        gram.addView(toggle(a, GuardLang.t(GuardLang.G_SPELL), Shield.on("spell"),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton b, boolean on) {
                        Shield.set("spell", on);
                    }
                }));
        TextView gstat = label(a, GuardLang.t(GuardLang.G_STAT) + ": " + Shield.count("grammar"), 14, ACCENT, false);
        gstat.setPadding(0, dp(a, 4), 0, dp(a, 2));
        gram.addView(gstat);
        TextView ghint = label(a, GuardLang.t(GuardLang.G_HINT), 13, SUB, false);
        ghint.setPadding(0, dp(a, 2), 0, dp(a, 2));
        gram.addView(ghint);
        body.addView(gram);

        LinearLayout crypt = card(a, "SealCrypt");
        TextView help = label(a, GuardLang.t(GuardLang.C_HELP), 13, SUB, false);
        help.setPadding(0, dp(a, 2), 0, dp(a, 2));
        crypt.addView(help);
        body.addView(crypt);

        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(body);
        shell.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        dlg.setContentView(shell);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(0));
            DisplayMetrics dm = a.getResources().getDisplayMetrics();
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, (int) (dm.heightPixels * 0.85f));
            w.setGravity(Gravity.BOTTOM);
        }
        dlg.show();
    }
}
