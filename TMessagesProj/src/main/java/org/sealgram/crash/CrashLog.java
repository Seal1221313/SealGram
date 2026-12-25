/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.crash;

import org.telegram.messenger.SealGramI18n;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.Application;
import android.app.ApplicationExitInfo;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Process;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.NativeLoader;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipFile;

/**
 * Writes a startup heartbeat and every Java crash to a plain text file in the
 * public Downloads folder (Download/SealGram_crash_log.txt), so a user without
 * root or adb can simply open Downloads and send the file. A copy is also kept
 * in the app's own folder as a fallback.
 */
public final class CrashLog {

    public static final String VISIBLE_NAME = "SealGram_crash_log.txt";

    private static final String INTERNAL = "sealgram_crash.txt";
    private static final String PREFS = "sealgram_crashlog";
    private static final String KEY_LAST_EXIT = "last_exit_ts";
    private static final String KEY_SEEN_CRASH = "seen_crash_ts";
    private static final String MARK = "=== JAVA CRASH ";
    private static final int MAX_INTERNAL = 64_000;
    private static final int MAX_ENTRIES = 5;
    private static final int MAX_SHARE = 40_000;
    private static final int MAX_STACK = 8_000;
    private static final int LOGCAT_LINES = 60;
    private static final int LOGCAT_CHARS = 12_000;

    private static volatile boolean shown;
    private static Application app;

    private CrashLog() {
    }

    public static void install(Application application) {
        try {
            app = application;
            final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                @Override
                public void uncaughtException(Thread t, Throwable e) {
                    try {
                        writeCrash(t, e);
                        copyToAppFolder();
                        writeVisible(downloadsReport());
                    } catch (Throwable ignored) {
                    }
                    if (prev != null) {
                        prev.uncaughtException(t, e);
                    }
                }
            });
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity a) {
                    if (!shown) {
                        shown = true;
                        try {
                            showIfNeeded(a);
                        } catch (Throwable ignored) {
                        }
                    }
                }

                @Override
                public void onActivityCreated(Activity a, Bundle b) {
                }

                @Override
                public void onActivityStarted(Activity a) {
                }

                @Override
                public void onActivityPaused(Activity a) {
                }

                @Override
                public void onActivityStopped(Activity a) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity a, Bundle b) {
                }

                @Override
                public void onActivityDestroyed(Activity a) {
                }
            });
            // Heartbeat written synchronously: even if the process is killed a
            // moment later (native crash, wrong-ABI build, OOM) Download already
            // holds the reason.
            try {
                writeVisible(downloadsReport());
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    private static String now(long ts) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(ts));
    }

    private static String header() {
        StringBuilder sb = new StringBuilder();
        sb.append("SealGram log: ").append(now(System.currentTimeMillis())).append('\n');
        try {
            PackageInfo pi = app.getPackageManager().getPackageInfo(app.getPackageName(), 0);
            sb.append("App: ").append(app.getPackageName()).append(' ').append(pi.versionName)
                    .append(" (").append(pi.versionCode).append(")\n");
        } catch (Throwable ignored) {
        }
        sb.append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append(", Android ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        Runtime r = Runtime.getRuntime();
        sb.append("Heap: used ").append((r.totalMemory() - r.freeMemory()) >> 20).append(" MB of max ").append(r.maxMemory() >> 20).append(" MB\n");
        sb.append(architecture());
        return sb.toString();
    }

    /**
     * Explains, in plain words, whether this APK can even run on this phone.
     * A 64-bit-only APK installed on a 32-bit userspace starts and dies before
     * the first frame; this block makes that obvious from the log alone.
     */
    private static String architecture() {
        StringBuilder sb = new StringBuilder();
        String abi = "?";
        try {
            abi = NativeLoader.getAbiFolder();
        } catch (Throwable ignored) {
        }
        try {
            sb.append("CPU ABI: ").append(Build.CPU_ABI);
            if (Build.CPU_ABI2 != null && Build.CPU_ABI2.length() > 0) {
                sb.append(" / ").append(Build.CPU_ABI2);
            }
            sb.append('\n');
            if (Build.VERSION.SDK_INT >= 21 && Build.SUPPORTED_ABIS != null) {
                sb.append("Supported ABIs: ").append(join(Build.SUPPORTED_ABIS)).append('\n');
            }
            sb.append("64-bit process: ").append(Process.is64Bit()).append('\n');
        } catch (Throwable ignored) {
        }
        sb.append("ABI folder used by loader: ").append(abi).append('\n');
        boolean lib = false;
        boolean widget = false;
        try (ZipFile zip = new ZipFile(app.getApplicationInfo().sourceDir)) {
            lib = zip.getEntry("lib/" + abi + "/libtmessages.49.so") != null;
            widget = zip.getEntry("lib/" + abi + "/libtwidget.so") != null;
        } catch (Throwable ignored) {
        }
        sb.append("libtmessages.49.so for this ABI: ").append(lib ? "present" : "MISSING").append('\n');
        sb.append("libtwidget.so for this ABI: ").append(widget ? "present" : "MISSING").append('\n');
        if (!lib) {
            sb.append("VERDICT: this APK has no native code for ")
                    .append(abi).append(" - it cannot start on this phone (wrong architecture build)\n");
        }
        try {
            ActivityManager am = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null) {
                sb.append("Low-RAM device: ").append(am.isLowRamDevice())
                        .append(", memoryClass: ").append(am.getMemoryClass()).append(" MB\n");
            }
        } catch (Throwable ignored) {
        }
        return sb.toString();
    }

    private static String join(String[] values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(values[i]);
        }
        return sb.toString();
    }

    private static String logcatTail() {
        java.lang.Process p = null;
        try {
            p = Runtime.getRuntime().exec(new String[]{"logcat", "-d", "-t", String.valueOf(LOGCAT_LINES), "-v", "time"});
            BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
                if (sb.length() > LOGCAT_CHARS) {
                    break;
                }
            }
            return sb.toString();
        } catch (Throwable e) {
            return "";
        } finally {
            if (p != null) {
                p.destroy();
            }
        }
    }

    private static File internalFile() {
        return new File(app.getFilesDir(), INTERNAL);
    }

    private static String readAll(File f) {
        try (FileInputStream in = new FileInputStream(f)) {
            byte[] b = new byte[(int) Math.min(f.length(), MAX_INTERNAL * 2L)];
            int n = 0;
            while (n < b.length) {
                int r = in.read(b, n, b.length - n);
                if (r < 0) {
                    break;
                }
                n += r;
            }
            return new String(b, 0, n, "UTF-8");
        } catch (Throwable e) {
            return "";
        }
    }

    private static String keepNewest(String all) {
        int count = 0;
        int idx = 0;
        while (true) {
            int next = all.indexOf(MARK, idx + 1);
            count++;
            if (next < 0) {
                break;
            }
            if (count >= MAX_ENTRIES) {
                all = all.substring(0, next);
                break;
            }
            idx = next;
        }
        return all.length() > MAX_INTERNAL ? all.substring(0, MAX_INTERNAL) : all;
    }

    private static String firstEntry(String all) {
        int next = all.indexOf(MARK, 1);
        return next < 0 ? all : all.substring(0, next);
    }

    private static void writeCrash(Thread t, Throwable e) throws Exception {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        String stack = sw.toString();
        if (stack.length() > MAX_STACK) {
            stack = stack.substring(0, MAX_STACK) + "\n...";
        }
        String body = MARK + now(System.currentTimeMillis()) + " ===\nThread: " + t.getName() + "\n\n" + stack
                + "\n--- logcat (tail) ---\n" + logcatTail() + "\n\n";
        File f = internalFile();
        String old = f.exists() ? readAll(f) : "";
        String all = keepNewest(body + old);
        try (FileOutputStream out = new FileOutputStream(f, false)) {
            out.write(all.getBytes("UTF-8"));
            out.getFD().sync();
        }
    }

    private static void copyToAppFolder() {
        try {
            File ext = app.getExternalFilesDir(null);
            if (ext == null) {
                return;
            }
            String text = header() + "\n" + readAll(internalFile());
            try (FileOutputStream out = new FileOutputStream(new File(ext, VISIBLE_NAME), false)) {
                out.write(text.getBytes("UTF-8"));
            }
        } catch (Throwable ignored) {
        }
    }

    private static String downloadsReport() {
        String report = "";
        try {
            report = collectReport(false);
        } catch (Throwable ignored) {
        }
        return header() + "\n" + report;
    }

    /**
     * Opens Download/SealGram_crash_log.txt through MediaStore (no storage
     * permission needed on Android 10+) and overwrites it. Falls back to the
     * app folder on older systems, where public Downloads needs a permission
     * this app does not request.
     */
    private static void writeVisible(String text) {
        if (app == null) {
            return;
        }
        byte[] data;
        try {
            data = text.getBytes("UTF-8");
        } catch (Throwable e) {
            return;
        }
        try (OutputStream out = openDownloads(VISIBLE_NAME)) {
            out.write(data);
            out.flush();
            return;
        } catch (Throwable ignored) {
        }
        try {
            File ext = app.getExternalFilesDir(null);
            if (ext != null) {
                try (FileOutputStream out = new FileOutputStream(new File(ext, VISIBLE_NAME), false)) {
                    out.write(data);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static OutputStream openDownloads(String name) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = app.getContentResolver();
            Uri collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
            Uri existing = null;
            try (Cursor c = cr.query(collection, new String[]{MediaStore.Downloads._ID},
                    MediaStore.Downloads.DISPLAY_NAME + "=?", new String[]{name}, null)) {
                if (c != null && c.moveToFirst()) {
                    existing = ContentUris.withAppendedId(collection, c.getLong(0));
                }
            } catch (Throwable ignored) {
            }
            if (existing != null) {
                try {
                    return cr.openOutputStream(existing, "wt");
                } catch (Throwable ignored) {
                    try {
                        cr.delete(existing, null, null);
                    } catch (Throwable ignored2) {
                    }
                }
            }
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, name);
            values.put(MediaStore.Downloads.MIME_TYPE, "text/plain");
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = cr.insert(collection, values);
            if (uri == null) {
                throw new Exception("MediaStore insert failed");
            }
            OutputStream out = cr.openOutputStream(uri, "wt");
            if (out == null) {
                throw new Exception("MediaStore open failed");
            }
            return out;
        }
        File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (dir != null && (dir.isDirectory() || dir.mkdirs())) {
            return new FileOutputStream(new File(dir, name), false);
        }
        throw new Exception("no public Downloads");
    }

    private static boolean isCrash(int r) {
        return r == ApplicationExitInfo.REASON_CRASH || r == ApplicationExitInfo.REASON_CRASH_NATIVE;
    }

    private static String describe(ApplicationExitInfo i) {
        return now(i.getTimestamp()) + "  reason=" + i.getReason() + "  status=" + i.getStatus()
                + "  process=" + i.getProcessName() + "  pss=" + (i.getPss() >> 10) + "MB  desc=" + i.getDescription() + "\n";
    }

    private static String collectReport(boolean commit) {
        if (app == null) {
            return "";
        }
        File f = internalFile();
        SharedPreferences sp = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        StringBuilder report = new StringBuilder();

        long crashTs = f.exists() ? f.lastModified() : 0;
        long seenCrash = sp.getLong(KEY_SEEN_CRASH, 0);
        if (crashTs > seenCrash) {
            String s = readAll(f);
            if (s.length() > 0) {
                report.append(firstEntry(s)).append('\n');
            }
        }

        long newest = sp.getLong(KEY_LAST_EXIT, 0);
        long maxTs = newest;
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                ActivityManager am = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
                List<ApplicationExitInfo> list = am.getHistoricalProcessExitReasons(app.getPackageName(), 0, 8);
                StringBuilder ex = new StringBuilder();
                if (list != null) {
                    for (ApplicationExitInfo i : list) {
                        if (i == null) {
                            continue;
                        }
                        long ts = i.getTimestamp();
                        if (ts <= newest) {
                            continue;
                        }
                        maxTs = Math.max(maxTs, ts);
                        if (isCrash(i.getReason())) {
                            ex.append(describe(i));
                        }
                    }
                }
                if (ex.length() > 0) {
                    report.append("=== SYSTEM EXIT ===\n").append(ex).append('\n');
                }
            } catch (Throwable ignored) {
            }
        }
        if (commit) {
            sp.edit()
                    .putLong(KEY_LAST_EXIT, maxTs)
                    .putLong(KEY_SEEN_CRASH, Math.max(crashTs, seenCrash))
                    .apply();
        }
        return report.toString();
    }

    private static void showIfNeeded(final Activity a) {
        String report = collectReport(true);
        if (report.length() == 0 || app == null || !org.telegram.messenger.SealGram.pref("crash_dialog", true)) {
            return;
        }
        String full = header() + "\n" + report;
        final String text = full.length() > MAX_SHARE ? full.substring(0, MAX_SHARE) : full;

        TextView tv = new TextView(a);
        tv.setText(text.length() > 2500 ? text.substring(0, 2500) + "\n..." : text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTextColor(0xFFCCCCCC);
        tv.setTextIsSelectable(true);
        int pad = (int) (16 * a.getResources().getDisplayMetrics().density);
        tv.setPadding(pad, pad, pad, pad);
        ScrollView sv = new ScrollView(a);
        sv.addView(tv);

        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(SealGramI18n.t("CrashTitle"))
                .setView(sv)
                .setPositiveButton(SealGramI18n.t("CrashCopy"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
                        cm.setPrimaryClip(ClipData.newPlainText("SealGram crash", text));
                    }
                })
                .setNeutralButton(SealGramI18n.t("CrashShare"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        Intent i = new Intent(Intent.ACTION_SEND);
                        i.setType("text/plain");
                        i.putExtra(Intent.EXTRA_TEXT, text);
                        a.startActivity(Intent.createChooser(i, "SealGram crash"));
                    }
                })
                .setNegativeButton(SealGramI18n.t("CrashClose"), null)
                .show();
    }
}
