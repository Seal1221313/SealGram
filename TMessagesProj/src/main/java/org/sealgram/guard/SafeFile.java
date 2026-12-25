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
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class SafeFile {
    public static final int OK = 0;
    public static final int SPOOF = 1;
    public static final int MISMATCH = 2;
    public static final int DOUBLE = 3;
    public static final int DANGER = 4;

    private static final Set<String> BENIGN = new HashSet<String>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "mp4", "mov", "mkv", "avi", "webm", "3gp", "m4v",
            "mp3", "m4a", "ogg", "oga", "opus", "wav", "flac", "aac", "pdf", "txt", "rtf", "csv", "doc", "docx",
            "xls", "xlsx", "ppt", "pptx", "odt", "ods"));
    private static final Set<String> WIN_DANGER = new HashSet<String>(Arrays.asList(
            "exe", "scr", "bat", "cmd", "vbs", "vbe", "js", "jse", "hta", "lnk", "msi", "ps1", "com", "pif", "wsf", "cpl"));
    private static final Pattern P_DOUBLE = Pattern.compile(
            ".*\\.(jpg|jpeg|png|gif|webp|pdf|doc|docx|xls|xlsx|txt|mp4|mp3|zip|rar|mov|avi)\\s*\\.(apk|exe|scr|bat|cmd|vbs|js|jar|msi|hta|lnk|ps1|com|pif|dex|sh)$",
            Pattern.CASE_INSENSITIVE);

    private static final Set<String> allowed = new HashSet<String>();

    private SafeFile() {
    }

    private static String ext(String name) {
        if (name == null) {
            return "";
        }
        int i = name.lastIndexOf('.');
        return i < 0 ? "" : name.substring(i + 1).trim().toLowerCase(Locale.ROOT);
    }

    private static boolean spoofed(String name) {
        if (name == null) {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '\u202E' || c == '\u202D' || c == '\u202A' || c == '\u202B' || c == '\u2066' || c == '\u2067'
                    || c == '\u2068' || c == '\u2069' || c == '\u200F') {
                return true;
            }
        }
        return false;
    }

    static String realType(File f) {
        byte[] h = new byte[16];
        int n;
        try {
            FileInputStream in = new FileInputStream(f);
            try {
                n = in.read(h);
            } finally {
                in.close();
            }
        } catch (IOException e) {
            return "";
        }
        if (n < 4) {
            return "";
        }
        if (h[0] == 0x4D && h[1] == 0x5A) {
            return "EXE";
        }
        if (h[0] == 0x7F && h[1] == 'E' && h[2] == 'L' && h[3] == 'F') {
            return "ELF";
        }
        if (h[0] == 'd' && h[1] == 'e' && h[2] == 'x' && h[3] == '\n') {
            return "DEX";
        }
        if (h[0] == '#' && h[1] == '!') {
            return "SCRIPT";
        }
        if (h[0] == 'P' && h[1] == 'K' && (h[2] == 3 || h[2] == 5)) {
            return isApk(f) ? "APK" : "ZIP";
        }
        return "";
    }

    private static boolean isApk(File f) {
        ZipFile z = null;
        try {
            z = new ZipFile(f);
            ZipEntry e = z.getEntry("AndroidManifest.xml");
            return e != null;
        } catch (Throwable t) {
            return false;
        } finally {
            if (z != null) {
                try {
                    z.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    public static int analyze(File f, String name, String[] out) {
        String n = (name == null || name.isEmpty()) ? f.getName() : name;
        String e = ext(n);
        out[0] = n;
        out[1] = "";
        if (spoofed(n)) {
            return SPOOF;
        }
        String real = realType(f);
        boolean program = real.equals("APK") || real.equals("EXE") || real.equals("ELF") || real.equals("DEX")
                || real.equals("SCRIPT");
        boolean declaredProgram = e.equals("apk") || e.equals("exe") || e.equals("dex") || e.equals("so")
                || e.equals("sh") || e.equals("bin") || e.equals("xapk") || e.equals("apks") || e.equals("jar");
        if (program && !declaredProgram && (BENIGN.contains(e) || e.isEmpty())) {
            out[1] = real;
            return MISMATCH;
        }
        if (P_DOUBLE.matcher(n).matches()) {
            return DOUBLE;
        }
        if (WIN_DANGER.contains(e)) {
            return DANGER;
        }
        return OK;
    }

    public static boolean allow(File f, String name, String mime, Activity act, Object provider, boolean flag) {
        try {
            if (f == null || act == null || !Shield.on(Shield.FILE) || !f.isFile()) {
                return true;
            }
            String key = f.getAbsolutePath() + "|" + f.length() + "|" + f.lastModified();
            synchronized (allowed) {
                if (allowed.contains(key)) {
                    return true;
                }
            }
            String[] out = new String[2];
            int kind = analyze(f, name, out);
            if (kind == OK) {
                return true;
            }
            Shield.hit(Shield.FILE);
            show(kind, out[0], out[1], key, f, name, mime, act, provider, flag);
            return false;
        } catch (Throwable t) {
            return true;
        }
    }

    private static void show(final int kind, final String name, final String real, final String key, final File f,
                             final String rawName, final String mime, final Activity act, final Object provider,
                             final boolean flag) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (act.isFinishing()) {
                        return;
                    }
                    String msg;
                    if (kind == SPOOF) {
                        msg = GuardLang.t(GuardLang.SF_SPOOF);
                    } else if (kind == MISMATCH) {
                        msg = GuardLang.fmt(GuardLang.SF_MISMATCH, name, real);
                    } else if (kind == DOUBLE) {
                        msg = GuardLang.fmt(GuardLang.SF_DOUBLE, name, "");
                    } else {
                        msg = GuardLang.fmt(GuardLang.SF_DANGER, name, "");
                    }
                    AlertDialog.Builder b = new AlertDialog.Builder(act, android.R.style.Theme_DeviceDefault_Dialog_Alert);
                    b.setTitle("\u26A0\uFE0F " + GuardLang.t(GuardLang.SF_TITLE));
                    b.setMessage(msg);
                    b.setPositiveButton(GuardLang.t(GuardLang.SF_CANCEL), null);
                    b.setNegativeButton(GuardLang.t(GuardLang.SF_OPEN), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            synchronized (allowed) {
                                allowed.add(key);
                            }
                            reopen(f, rawName, mime, act, provider, flag);
                        }
                    });
                    b.show();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void reopen(File f, String name, String mime, Activity act, Object provider, boolean flag) {
        try {
            Class<?> au = Class.forName("org.telegram.messenger.AndroidUtilities");
            for (Method m : au.getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (m.getName().equals("openForView") && p.length == 6 && p[0] == File.class) {
                    m.invoke(null, f, name, mime, act, provider, Boolean.valueOf(flag));
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
