/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.guard;

import android.content.Context;
import android.content.SharedPreferences;

public final class Shield {
    public static final String CONTACT = "contact";
    public static final String LOTTIE = "lottie";
    public static final String SCAM = "scam";
    public static final String SESSION = "session";
    public static final String FILE = "file";
    public static final String META = "meta";
    public static final String[] ALL = {CONTACT, LOTTIE, SCAM, SESSION, FILE, META};

    private static final String PREFS = "sealshield";

    private Shield() {
    }

    private static volatile Context cached;

    public static Context ctx() {
        Context c0 = cached;
        if (c0 != null) {
            return c0;
        }
        try {
            Class<?> c = Class.forName("org.telegram.messenger.ApplicationLoader");
            Object v = c.getField("applicationContext").get(null);
            if (v instanceof Context) {
                cached = (Context) v;
                return cached;
            }
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static SharedPreferences prefs() {
        Context c = ctx();
        return c == null ? null : c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean on(String key) {
        try {
            SharedPreferences p = prefs();
            return p == null || p.getBoolean("on_" + key, true);
        } catch (Throwable t) {
            return true;
        }
    }

    public static void set(String key, boolean value) {
        try {
            SharedPreferences p = prefs();
            if (p != null) {
                p.edit().putBoolean("on_" + key, value).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    public static void hit(String key) {
        try {
            SharedPreferences p = prefs();
            if (p != null) {
                synchronized (Shield.class) {
                    p.edit().putInt("n_" + key, p.getInt("n_" + key, 0) + 1).apply();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static int count(String key) {
        try {
            SharedPreferences p = prefs();
            return p == null ? 0 : p.getInt("n_" + key, 0);
        } catch (Throwable t) {
            return 0;
        }
    }

    public static void resetStats() {
        try {
            SharedPreferences p = prefs();
            if (p != null) {
                SharedPreferences.Editor e = p.edit();
                for (String k : ALL) {
                    e.remove("n_" + k);
                }
                e.remove("n_grammar");
                e.apply();
            }
        } catch (Throwable ignored) {
        }
    }
}
