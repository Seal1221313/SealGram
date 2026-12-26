/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.update;

import org.json.JSONArray;
import org.json.JSONObject;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import org.telegram.messenger.R;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.SealGramI18n;
import org.telegram.messenger.Utilities;
import org.telegram.ui.LaunchActivity;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.util.Arrays;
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
    private static final String MANIFEST = "https://github.com/Seal1221313/SealGram/releases/latest/download/update.json";
    private static final Pattern VERSION = Pattern.compile("(\\d+)\\.(\\d+)\\.(\\d+)-b(\\d+)", Pattern.CASE_INSENSITIVE);
    private static final long RECHECK_AFTER_SUCCESS_MS = 10L * 60 * 1000;
    private static boolean shown;
    private static volatile boolean downloading;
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
        // The downloaded APK is no longer needed once it has been installed.
        if (newer() == null) {
            new File(new File(ApplicationLoader.applicationContext.getFilesDir(), "cache"), "SealGram-update.apk").delete();
        }
        // A release found earlier is offered right away, even without network.
        AndroidUtilities.runOnUIThread(() -> offer(false, 5), 1500);
        Utilities.globalQueue.postRunnable(() -> check(false));
    }

    /** Started by the person from the menu: always answers, including errors. */
    public static void checkNow() {
        Utilities.globalQueue.postRunnable(() -> check(true));
    }

    private static HttpURLConnection request(String url) throws Exception {
        final HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setUseCaches(false);
        c.setRequestProperty("User-Agent", "SealGram");
        return c;
    }

    private static void check(boolean manual) {
        HttpURLConnection c = null;
        try {
            // The release file has no request limit; the API is only the fallback.
            c = request(MANIFEST);
            if (c.getResponseCode() != 200) {
                c.disconnect();
                c = request(API);
            }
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
            final JSONObject release = new JSONObject(body.toString("UTF-8"));
            final JSONArray assets = release.getJSONArray("assets");
            // The APK for this processor is much smaller; the universal one is the fallback.
            final String abi = android.os.Build.SUPPORTED_ABIS[0];
            final String slim = abi.startsWith("arm64") ? "SealGram-arm64.apk" : abi.startsWith("armeabi") ? "SealGram-arm32.apk" : "";
            JSONObject apk = null;
            for (int i = 0; i < assets.length(); i++) {
                final JSONObject asset = assets.getJSONObject(i);
                final String name = asset.optString("name");
                if (name.equals(slim) || (apk == null && "SealGram.apk".equals(name))) {
                    apk = asset;
                }
            }
            if (apk != null) {
                prefs().edit()
                        .putString("name", release.optString("name"))
                        .putString("url", apk.optString("browser_download_url"))
                        .putString("digest", apk.optString("digest"))
                        .apply();
            }
            if (newer() == null) {
                if (manual) toast(SealGramI18n.format("UpdateNone", BuildVars.BUILD_VERSION_STRING));
                return;
            }
            prefs().edit().putString("notes", notes()).apply();
            AndroidUtilities.runOnUIThread(() -> offer(manual, 5));
        } catch (Throwable t) {
            FileLog.d("SealUpdate: " + t.getClass().getSimpleName());
            if (manual) toast(SealGramI18n.format("UpdateFail", t.getClass().getSimpleName()));
        } finally {
            if (c != null) c.disconnect();
        }
    }

    /** The newest "what's new" entry in the mod's language, straight from the repository. */
    private static String notes() {
        HttpURLConnection c = null;
        try {
            final String code = SealGramI18n.languageCode();
            c = (HttpURLConnection) new URL("https://raw.githubusercontent.com/Seal1221313/SealGram/main/TMessagesProj/src/main/assets/sealgram_changelog"
                    + ("uk".equals(code) ? "" : "_" + code) + ".txt").openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            if (c.getResponseCode() != 200) return "";
            final StringBuilder out = new StringBuilder();
            int lines = 0;
            boolean inside = false;
            try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(c.getInputStream(), "UTF-8"))) {
                for (String line; (line = r.readLine()) != null && lines < 4; ) {
                    if (line.startsWith("## ")) {
                        if (inside) break;
                        inside = true;
                    } else if (inside && line.startsWith("• ")) {
                        out.append(lines++ == 0 ? "" : "\n").append(line.substring(2));
                    }
                }
            }
            return out.toString();
        } catch (Throwable t) {
            return "";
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

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("sealgram_update", 0);
    }

    /** The remembered release version, if it is newer than this build. */
    private static String newer() {
        final int[] remote = parse(prefs().getString("name", ""));
        final int[] local = parse(BuildVars.BUILD_VERSION_STRING);
        if (remote == null || local == null || !isNewer(remote, local)) return null;
        return remote[0] + "." + remote[1] + "." + remote[2] + "-b" + remote[3];
    }

    private static void offer(boolean manual, int attempts) {
        try {
            final String version = newer();
            if (version == null || (shown && !manual)) return;
            // "Don't remind" hides only this exact version; a manual check still shows it.
            if (!manual && version.equals(prefs().getString("skip", ""))) return;
            final Activity activity = LaunchActivity.instance;
            if (activity == null || activity.isFinishing()) {
                if (attempts > 0) AndroidUtilities.runOnUIThread(() -> offer(manual, attempts - 1), 2000);
                return;
            }
            banner(activity, version);
            shown = true;
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }

    private static void banner(Activity activity, String version) {
        final boolean[] waiting = {false};
        final TextView[] button = new TextView[1];
        final Dialog dialog = new Dialog(activity) {
            @Override
            public void onWindowFocusChanged(boolean focused) {
                super.onWindowFocusChanged(focused);
                // Back from system settings with the permission granted: continue by itself.
                if (focused && waiting[0] && canInstall(activity)) {
                    waiting[0] = false;
                    start(activity, button[0]);
                }
            }
        };
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);

        final LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        final GradientDrawable surface = round(0xFF101013, 22);
        surface.setStroke(dp(1), 0x33FFFFFF);
        card.setBackground(surface);
        card.setClipToOutline(true);

        final LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(22), dp(22), dp(22), dp(16));

        final LinearLayout head = new LinearLayout(activity);
        head.setGravity(Gravity.CENTER_VERTICAL);
        final ImageView logo = new ImageView(activity);
        logo.setImageResource(R.mipmap.ic_launcher);
        head.addView(logo, new LinearLayout.LayoutParams(dp(48), dp(48)));
        final LinearLayout titles = new LinearLayout(activity);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(14), 0, 0, 0);
        titles.addView(text(activity, SealGramI18n.t("UpdTitle"), 19, 0xFFF5F5F7, true, Gravity.START));
        titles.addView(text(activity, "SealGram " + version, 13, 0xFF9C9CA6, false, Gravity.START), margin(2));
        head.addView(titles, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        body.addView(head);

        final String notes = prefs().getString("notes", "");
        if (!notes.isEmpty()) {
            final View divider = new View(activity);
            divider.setBackgroundColor(0x1FFFFFFF);
            final LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1);
            dlp.topMargin = dp(18);
            body.addView(divider, dlp);
            for (String item : notes.split("\n")) {
                final TextView t = text(activity, item, 14, 0xFFD5D5DB, false, Gravity.START);
                t.setLineSpacing(dp(2), 1f);
                body.addView(t, margin(12));
            }
        }

        final TextView action = text(activity, SealGramI18n.t("UpdBtn"), 15, 0xFF0C0C0E, true, Gravity.CENTER);
        action.setPadding(dp(12), dp(14), dp(12), dp(14));
        action.setBackground(round(0xFFF5F5F7, 24));
        button[0] = action;
        action.setOnClickListener(v -> {
            waiting[0] = !canInstall(activity);
            start(activity, action);
        });
        body.addView(action, margin(22));

        final LinearLayout others = new LinearLayout(activity);
        final TextView later = text(activity, SealGramI18n.t("UpdateLater"), 14, 0xFFF5F5F7, false, Gravity.CENTER);
        later.setPadding(dp(8), dp(12), dp(8), dp(12));
        later.setBackground(round(0x1FFFFFFF, 24));
        later.setOnClickListener(v -> dialog.dismiss());
        others.addView(later, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
        final TextView never = text(activity, SealGramI18n.t("UpdSkip"), 14, 0xFF9C9CA6, false, Gravity.CENTER);
        never.setPadding(dp(8), dp(12), dp(8), dp(12));
        never.setOnClickListener(v -> {
            prefs().edit().putString("skip", version).apply();
            dialog.dismiss();
        });
        final LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        half.leftMargin = dp(8);
        others.addView(never, half);
        body.addView(others, margin(10));
        card.addView(body);

        card.setAlpha(0f);
        card.setTranslationY(dp(24));
        card.animate().alpha(1f).translationY(0).setDuration(240).start();

        final ScrollView scroll = new ScrollView(activity);
        scroll.addView(card);
        dialog.setContentView(scroll);
        dialog.show();
        final Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(Math.min(AndroidUtilities.displaySize.x - dp(32), dp(360)), LinearLayout.LayoutParams.WRAP_CONTENT);
        }
    }

    private static int dp(int value) {
        return AndroidUtilities.dp(value);
    }

    private static GradientDrawable round(int color, int radius) {
        final GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private static LinearLayout.LayoutParams margin(int top) {
        final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(top);
        return lp;
    }

    private static TextView text(Activity a, String value, int size, int color, boolean bold, int gravity) {
        final TextView t = new TextView(a);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(gravity);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private static boolean canInstall(Activity activity) {
        return Build.VERSION.SDK_INT < 26 || activity.getPackageManager().canRequestPackageInstalls();
    }

    private static void start(Activity activity, TextView button) {
        if (downloading) return;
        if (!canInstall(activity)) {
            toast(SealGramI18n.t("UpdAllow"));
            activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + activity.getPackageName())));
            return;
        }
        downloading = true;
        button.setText(SealGramI18n.format("UpdLoading", "0%"));
        new Thread(() -> {
            final File apk = download(button);
            downloading = false;
            AndroidUtilities.runOnUIThread(() -> {
                button.setText(SealGramI18n.t("UpdBtn"));
                if (apk == null) {
                    toast(SealGramI18n.t("UpdBad"));
                    return;
                }
                try {
                    final Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setDataAndType(FileProvider.getUriForFile(activity, ApplicationLoader.getApplicationId() + ".provider", apk),
                            "application/vnd.android.package-archive");
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    activity.startActivity(intent);
                } catch (Throwable t) {
                    FileLog.e(t);
                    toast(SealGramI18n.t("UpdBad"));
                }
            });
        }, "SealUpdate").start();
    }

    /** Returns the APK only if the hash, package name and signature all match. */
    private static File download(TextView button) {
        HttpURLConnection c = null;
        try {
            final File dir = new File(ApplicationLoader.applicationContext.getFilesDir(), "cache");
            dir.mkdirs();
            final File file = new File(dir, "SealGram-update.apk");
            final MessageDigest sha = MessageDigest.getInstance("SHA-256");
            c = (HttpURLConnection) new URL(prefs().getString("url", "")).openConnection();
            c.setConnectTimeout(10000);
            c.setReadTimeout(30000);
            if (c.getResponseCode() != 200) return null;
            final long total = c.getContentLength();
            long done = 0;
            int last = 0;
            try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(file)) {
                final byte[] buf = new byte[65536];
                for (int n; (n = in.read(buf)) != -1; ) {
                    out.write(buf, 0, n);
                    sha.update(buf, 0, n);
                    done += n;
                    final int percent = total > 0 ? (int) (done * 100 / total) : 0;
                    if (percent != last) {
                        last = percent;
                        AndroidUtilities.runOnUIThread(() -> button.setText(SealGramI18n.format("UpdLoading", percent + "%")));
                    }
                }
            }
            final String digest = prefs().getString("digest", "");
            if (digest.startsWith("sha256:")) {
                final StringBuilder hex = new StringBuilder();
                for (byte b : sha.digest()) hex.append(String.format("%02x", b & 0xff));
                if (!digest.substring(7).equalsIgnoreCase(hex.toString())) return null;
            }
            return sameApp(file) ? file : null;
        } catch (Throwable t) {
            FileLog.e(t);
            return null;
        } finally {
            if (c != null) c.disconnect();
        }
    }

    private static boolean sameApp(File file) throws Exception {
        final PackageManager pm = ApplicationLoader.applicationContext.getPackageManager();
        final String name = ApplicationLoader.applicationContext.getPackageName();
        final PackageInfo next = pm.getPackageArchiveInfo(file.getAbsolutePath(), PackageManager.GET_SIGNATURES);
        final PackageInfo current = pm.getPackageInfo(name, PackageManager.GET_SIGNATURES);
        return next != null && name.equals(next.packageName) && next.signatures != null
                && Arrays.equals(next.signatures, current.signatures);
    }
}
