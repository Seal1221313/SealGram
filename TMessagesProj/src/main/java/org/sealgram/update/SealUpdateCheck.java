/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.update;

import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.SealGramI18n;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.LaunchActivity;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Asks GitHub Releases whether a newer build exists and offers to open the
 * release page. Nothing is downloaded or installed automatically.
 */
public final class SealUpdateCheck {

    private static final String API = "https://api.github.com/repos/Seal1221313/SealGram/releases/latest";
    private static final String PAGE = "https://github.com/Seal1221313/SealGram/releases/latest";
    private static final Pattern VERSION = Pattern.compile("(\\d+)\\.(\\d+)\\.(\\d+)-b(\\d+)", Pattern.CASE_INSENSITIVE);
    private static final long RECHECK_AFTER_SUCCESS_MS = 10L * 60 * 1000;
    private static final long RETRY_AFTER_FAILURE_MS = 60L * 1000;
    private static long lastAttemptAt;
    private static long lastSuccessAt;

    private SealUpdateCheck() {
    }

    public static void checkOnLaunch(int account) {
        final long now = System.currentTimeMillis();
        if (lastSuccessAt != 0 && now - lastSuccessAt < RECHECK_AFTER_SUCCESS_MS) return;
        if (lastAttemptAt != 0 && now - lastAttemptAt < RETRY_AFTER_FAILURE_MS) return;
        lastAttemptAt = now;
        Utilities.globalQueue.postRunnable(() -> check(false));
    }

    /** Started by the person from the menu: always answers, including errors. */
    public static void checkNow() {
        Utilities.globalQueue.postRunnable(() -> check(true));
    }

    private static void check(boolean manual) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(API).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            c.setRequestProperty("Accept", "application/vnd.github+json");
            c.setRequestProperty("User-Agent", "SealGram");
            final int code = c.getResponseCode();
            if (code != 200) {
                if (manual) toast(SealGramI18n.format("UpdateFail", "HTTP " + code));
                return;
            }
            final ByteArrayOutputStream body = new ByteArrayOutputStream();
            try (InputStream in = c.getInputStream()) {
                final byte[] buf = new byte[4096];
                for (int n; (n = in.read(buf)) != -1 && body.size() < 512 * 1024; ) {
                    body.write(buf, 0, n);
                }
            }
            lastSuccessAt = System.currentTimeMillis();
            final int[] remote = parse(new JSONObject(body.toString("UTF-8")).optString("name"));
            final int[] local = parse(BuildVars.BUILD_VERSION_STRING);
            if (remote == null || local == null) {
                if (manual) toast(SealGramI18n.format("UpdateFail", BuildVars.BUILD_VERSION_STRING));
                return;
            }
            if (!isNewer(remote, local)) {
                if (manual) toast(SealGramI18n.format("UpdateNone", BuildVars.BUILD_VERSION_STRING));
                return;
            }
            final String version = remote[0] + "." + remote[1] + "." + remote[2] + "-b" + remote[3];
            if (!manual && version.equals(ApplicationLoader.applicationContext.getSharedPreferences("sealgram_update", 0).getString("shown_version", null))) return;
            AndroidUtilities.runOnUIThread(() -> showDialog(version, 5), manual ? 0 : 2000);
        } catch (Throwable t) {
            FileLog.d("SealUpdate: " + t.getClass().getSimpleName());
            if (manual) toast(SealGramI18n.format("UpdateFail", t.getClass().getSimpleName()));
        } finally {
            if (c != null) c.disconnect();
        }
    }

    private static int[] parse(String text) {
        final Matcher m = VERSION.matcher(text == null ? "" : text);
        if (!m.find()) return null;
        return new int[]{Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)), Integer.parseInt(m.group(4))};
    }

    private static boolean isNewer(int[] remote, int[] local) {
        for (int i = 0; i < 4; i++) {
            if (remote[i] != local[i]) return remote[i] > local[i];
        }
        return false;
    }

    private static void toast(String text) {
        AndroidUtilities.runOnUIThread(() -> android.widget.Toast.makeText(ApplicationLoader.applicationContext, text, android.widget.Toast.LENGTH_LONG).show());
    }

    /** Waits for a screen to be ready; the version is remembered only once the dialog was really shown. */
    private static void showDialog(String version, int attempts) {
        try {
            final BaseFragment fragment = LaunchActivity.instance != null ? LaunchActivity.getSafeLastFragment() : null;
            if (fragment == null || fragment.getParentActivity() == null) {
                if (attempts > 0) AndroidUtilities.runOnUIThread(() -> showDialog(version, attempts - 1), 3000);
                return;
            }
            final AlertDialog.Builder builder = new AlertDialog.Builder(fragment.getParentActivity());
            builder.setTitle("SealGram");
            builder.setMessage(SealGramI18n.format("UpdateAvailable", version));
            builder.setPositiveButton(SealGramI18n.t("UpdateOpenPost"), (dialog, which) ->
                    org.telegram.messenger.browser.Browser.openUrl(fragment.getParentActivity(), PAGE));
            builder.setNegativeButton(SealGramI18n.t("UpdateLater"), null);
            if (fragment.showDialog(builder.create()) != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("sealgram_update", 0).edit().putString("shown_version", version).apply();
            } else if (attempts > 0) {
                AndroidUtilities.runOnUIThread(() -> showDialog(version, attempts - 1), 3000);
            }
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }
}
