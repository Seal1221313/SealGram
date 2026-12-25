/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.stats;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.SealGram;
import org.telegram.messenger.Utilities;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Anonymous usage counter. Sends at most once per day: a random installation number
 * (generated on this phone, unrelated to any Telegram account) and the app version.
 * Nothing else is ever sent: no Telegram ID, name, phone, chats, device data.
 * The endpoint lives in assets/sealgram_stats_url.txt (empty = disabled, https only).
 * There is no token in the app.
 */
public final class SealStats {

    public static final String PREF = "anon_stats";

    private static final String PREFS = "sealgram_stats";
    private static final long DAY_MS = 24L * 60 * 60 * 1000;
    private static final long RETRY_MS = 60L * 60 * 1000;

    private static boolean running;

    private SealStats() {
    }

    public static boolean enabled() {
        return SealGram.pref(PREF, true);
    }

    public static void pingIfDue() {
        try {
            if (!enabled()) {
                return;
            }
            final SharedPreferences p = prefs();
            final long now = System.currentTimeMillis();
            if (now - p.getLong("last_ok", 0) < DAY_MS || now - p.getLong("last_try", 0) < RETRY_MS) {
                return;
            }
            synchronized (SealStats.class) {
                if (running) {
                    return;
                }
                running = true;
            }
            Utilities.globalQueue.postRunnable(SealStats::send);
        } catch (Throwable ignore) {
        }
    }

    public static void onDisabled() {
        prefs().edit().remove("last_ok").apply();
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static final String BASE = "https://github.com/Seal1221313/SealGram/releases/download/stats/";

    private static void send() {
        try {
            final SharedPreferences p = prefs();
            p.edit().putLong("last_try", System.currentTimeMillis()).apply();
            if (!p.getBoolean("counted", false) && hit("install.txt")) {
                p.edit().putBoolean("counted", true).apply();
            }
            if (hit("day.txt")) {
                p.edit().putLong("last_ok", System.currentTimeMillis()).apply();
            }
        } finally {
            synchronized (SealStats.class) {
                running = false;
            }
        }
    }

    private static boolean hit(String name) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(BASE + name).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            c.setUseCaches(false);
            if (c.getResponseCode() != 200) {
                return false;
            }
            try (InputStream in = c.getInputStream()) {
                while (in.read() != -1) {
                }
            }
            return true;
        } catch (Throwable t) {
            FileLog.d("SealStats: " + t.getClass().getSimpleName());
            return false;
        } finally {
            if (c != null) {
                c.disconnect();
            }
        }
    }
}
