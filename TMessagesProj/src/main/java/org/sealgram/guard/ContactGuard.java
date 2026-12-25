/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.guard;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import java.lang.reflect.Field;

public final class ContactGuard {
    private static final int SECONDS = 3;

    private ContactGuard() {
    }

    private static Object get(Object o, String name) {
        try {
            Field f = o.getClass().getField(name);
            return f.get(o);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean flag(Object o, String name) {
        return o != null && Boolean.TRUE.equals(get(o, name));
    }

    private static String str(Object o, String name) {
        Object v = o == null ? null : get(o, name);
        return v instanceof String ? (String) v : "";
    }

    private static String warn(Object user) {
        StringBuilder b = new StringBuilder();
        b.append("\n\n\u26A0\uFE0F ").append(GuardLang.t(GuardLang.WARN_SHARE));
        if (flag(user, "scam")) {
            b.append("\n\n\u26D4 ").append(GuardLang.t(GuardLang.FLAG_SCAM));
        } else if (flag(user, "fake")) {
            b.append("\n\n\u26D4 ").append(GuardLang.t(GuardLang.FLAG_FAKE));
        }
        if (str(user, "username").isEmpty()) {
            b.append("\n\n").append(GuardLang.t(GuardLang.NO_USERNAME));
        }
        return b.toString();
    }

    public static String bot(Object user, String base, String phone) {
        try {
            if (!Shield.on(Shield.CONTACT)) {
                return base;
            }
            Shield.hit(Shield.CONTACT);
            String name = str(user, "first_name");
            String username = str(user, "username");
            StringBuilder b = new StringBuilder();
            b.append(GuardLang.t(GuardLang.BOT)).append(": ").append(name.isEmpty() ? GuardLang.t(GuardLang.NO_NAME) : name);
            if (!username.isEmpty()) {
                b.append(" (@").append(username).append(")");
            }
            if (phone != null && !phone.isEmpty()) {
                b.append("\n").append(GuardLang.t(GuardLang.YOUR_NUMBER)).append(": +").append(phone);
            }
            b.append("\n\n").append(base);
            b.append(warn(user));
            return b.toString();
        } catch (Throwable t) {
            return base;
        }
    }

    public static String webapp(Object user) {
        try {
            if (!Shield.on(Shield.CONTACT)) {
                return "";
            }
            Shield.hit(Shield.CONTACT);
            return warn(user);
        } catch (Throwable t) {
            return "";
        }
    }

    public static void lock(final Object dialog, Object user) {
        try {
            if (dialog == null || !flag(user, "bot") || !Shield.on(Shield.CONTACT)) {
                return;
            }
            attempt(dialog, 0);
        } catch (Throwable ignored) {
        }
    }

    private static void attempt(final Object dialog, final int n) {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    Object v = dialog.getClass().getMethod("getButton", int.class).invoke(dialog, -1);
                    if (v instanceof View) {
                        View view = (View) v;
                        TextView tv = v instanceof TextView ? (TextView) v : null;
                        view.setEnabled(false);
                        view.setAlpha(0.4f);
                        tick(view, tv, tv == null ? null : tv.getText(), SECONDS);
                    } else if (n < 10) {
                        attempt(dialog, n + 1);
                    }
                } catch (Throwable ignored) {
                }
            }
        }, n == 0 ? 0L : 50L);
    }

    private static void tick(final View view, final TextView tv, final CharSequence orig, final int left) {
        if (left <= 0) {
            view.setEnabled(true);
            view.setAlpha(1f);
            if (tv != null) {
                tv.setText(orig);
            }
            return;
        }
        if (tv != null) {
            tv.setText(orig + " (" + left + ")");
        }
        view.postDelayed(new Runnable() {
            @Override
            public void run() {
                tick(view, tv, orig, left - 1);
            }
        }, 1000L);
    }
}
