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
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public final class SessionGuard {
    private static final long SERVICE_ID = 777000L;
    private static final Pattern P_LOGIN = Pattern.compile(
            "new login|new device|новый вход|новий вхід|новый сеанс|нов[аы][йя] устройств|nuevo inicio de sesi|nuevo acceso|neue anmeldung|neuer login|neues ger"
                    + "|nouvelle connexion|nouvel appareil|novo login|novo acesso|nuovo accesso|nuovo dispositivo|yeni giri|yeni cihaz|nowe logowanie|nowe urz"
                    + "|жаңа кіру|жаңа құрылғы|تسجيل دخول جديد|جهاز جديد|login baru|perangkat baru",
            Pattern.UNICODE_CASE | Pattern.CASE_INSENSITIVE);
    private static final Pattern P_CODE = Pattern.compile("(?<![\\d])\\d{5,6}(?![\\d])");

    private static Integer idNew;
    private static final Set<Integer> seen = new HashSet<Integer>();

    private SessionGuard() {
    }

    public static boolean looksLikeLogin(String text) {
        if (text == null || text.length() < 10) {
            return false;
        }
        if (P_CODE.matcher(text).find()) {
            return false;
        }
        return P_LOGIN.matcher(text.toLowerCase(Locale.ROOT)).find();
    }

    public static void onPost(int id, int account, Object[] args) {
        try {
            if (idNew == null) {
                Class<?> nc = Class.forName("org.telegram.messenger.NotificationCenter");
                idNew = nc.getField("didReceiveNewMessages").getInt(null);
            }
            if (id != idNew || args == null || args.length < 2 || !(args[0] instanceof Long)
                    || ((Long) args[0]) != SERVICE_ID || !(args[1] instanceof List)) {
                return;
            }
            if (!Shield.on(Shield.SESSION)) {
                return;
            }
            for (Object m : (List<?>) args[1]) {
                if (m == null) {
                    continue;
                }
                Object text = m.getClass().getField("messageText").get(m);
                String s = text == null ? "" : text.toString();
                Object mid = m.getClass().getMethod("getId").invoke(m);
                int msgId = mid instanceof Integer ? (Integer) mid : s.hashCode();
                if (!looksLikeLogin(s)) {
                    continue;
                }
                synchronized (seen) {
                    if (!seen.add(msgId)) {
                        continue;
                    }
                }
                show(s);
                return;
            }
        } catch (Throwable ignored) {
        }
    }

    private static void show(final String text) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    Class<?> la = Class.forName("org.telegram.ui.LaunchActivity");
                    Field f = la.getField("instance");
                    final Activity act = (Activity) f.get(null);
                    if (act == null || act.isFinishing()) {
                        return;
                    }
                    String excerpt = text.length() > 320 ? text.substring(0, 320) + "…" : text;
                    AlertDialog.Builder b = new AlertDialog.Builder(act, android.R.style.Theme_DeviceDefault_Dialog_Alert);
                    b.setTitle("\uD83D\uDD10 " + GuardLang.t(GuardLang.SG_TITLE));
                    b.setMessage(excerpt + "\n\n" + GuardLang.t(GuardLang.SG_WARN));
                    b.setPositiveButton(GuardLang.t(GuardLang.SG_OPEN), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            openSessions();
                        }
                    });
                    b.setNegativeButton(GuardLang.t(GuardLang.SG_OK), null);
                    b.show();
                    Shield.hit(Shield.SESSION);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void openSessions() {
        try {
            Class<?> la = Class.forName("org.telegram.ui.LaunchActivity");
            Object last = la.getMethod("getSafeLastFragment").invoke(null);
            Class<?> sa = Class.forName("org.telegram.ui.SessionsActivity");
            Object frag = sa.getConstructor(int.class).newInstance(0);
            Class<?> bf = Class.forName("org.telegram.ui.ActionBar.BaseFragment");
            Method m = bf.getMethod("presentFragment", bf);
            if (last != null) {
                m.invoke(last, frag);
            }
        } catch (Throwable ignored) {
        }
    }
}
