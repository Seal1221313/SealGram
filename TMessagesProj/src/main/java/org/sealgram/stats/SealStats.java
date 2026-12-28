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
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.SealGram;
import org.telegram.messenger.Utilities;

import java.net.HttpURLConnection;
import java.net.URL;

/** Anonymous counter: sends only the app version and two flags. No ID is sent. */
public final class SealStats {

    public static final String PREF = "anon_stats";

    private static final String PREFS = "sealgram_stats";
    private static final String BASE = "https://11221212121111.sealmr11.workers.dev/ping";
    private static final long DAY_MS = 24L * 60 * 60 * 1000;
    private static final long RETRY_MS = 60L * 1000;

    private static boolean launched;
    private static boolean running;
    private static long lastTry;

    private SealStats() {
    }

    public static boolean enabled() {
        return SealGram.pref(PREF, true);
    }

    public static synchronized void pingIfDue() {
        try {
            final long now = System.currentTimeMillis();
            if (!enabled() || running || now - lastTry < RETRY_MS) {
                return;
            }
            if (launched && prefs().getLong("cf_day", -1) == now / DAY_MS) {
                return;
            }
            running = true;
            lastTry = now;
            Utilities.globalQueue.postRunnable(SealStats::send);
        } catch (Throwable ignore) {
        }
    }

    public static void onDisabled() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static void send() {
        HttpURLConnection c = null;
        boolean ok = false;
        try {
            final SharedPreferences p = prefs();
            final long day = System.currentTimeMillis() / DAY_MS;
            final boolean install = !p.getBoolean("cf_counted", false);
            final boolean daily = p.getLong("cf_day", -1) != day;
            final String version = BuildVars.BUILD_VERSION_STRING.split("[^0-9.]", 2)[0];
            c = (HttpURLConnection) new URL(BASE + "?v=" + version + "&n=" + (install ? 1 : 0) + "&d=" + (daily ? 1 : 0)).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            c.setUseCaches(false);
            c.setInstanceFollowRedirects(false);
            ok = c.getResponseCode() == 204;
            if (ok) {
                p.edit().putBoolean("cf_counted", true).putLong("cf_day", day).apply();
            }
        } catch (Throwable t) {
            FileLog.d("SealStats: " + t.getClass().getSimpleName());
        } finally {
            if (c != null) {
                c.disconnect();
            }
            synchronized (SealStats.class) {
                launched |= ok;
                running = false;
            }
        }
    }
}
