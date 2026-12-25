/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.guard;

import android.util.Log;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ScamWatch {
    private static final String TAG = "ScamWatch";
    private static final long THROTTLE_MS = 30000L;
    private static final long SHOW_MS = 12000L;
    private static final long SERVICE_ID = 777000L;

    public static final int CODE = 1;
    public static final int SUPPORT = 2;
    public static final int THREAT = 4;
    public static final int LINK = 8;

    private static final int F = Pattern.UNICODE_CASE | Pattern.CASE_INSENSITIVE;

    private static final Pattern P_CODE_REQUEST = Pattern.compile(
            "(пришл|присл|скин|отправ|вышл|сообщ|назов|скаж|продикт|введ|введ|перешл|переда|дай|надиктуй|надішл|відправ|назвіть|напиш|кинь)\\p{L}*\\s+(\\S+\\s+){0,3}?"
                    + "(код\\p{L}*\\s+(из|от|с|в|подтвержд|підтвержд|входа|авториз|верифик|который|что)|кода?\\s*(из|от)?\\s*(смс|sms|telegram|телеграм)|\\d-?\\s?знач\\p{L}+\\s+код|смс|sms)", F);
    private static final Pattern P_CODE_PLAIN = Pattern.compile(
            "код\\s+(подтвержден|подтверждени|підтвердж|входа|авторизац|верификац)", F);
    private static final Pattern P_CODE_EN = Pattern.compile(
            "((send|give|share|tell|forward|enter|provide|need)\\s+(me\\s+|us\\s+|your\\s+|the\\s+)*(\\p{L}+\\s+){0,2}(verification|login|confirmation|security|sms|telegram)\\s+code)"
                    + "|((verification|login|confirmation)\\s+code)", F);

    private static final Pattern P_SUPPORT = Pattern.compile(
            "((служб[аыеу]|отдел\\p{L}*|команд\\p{L}*|техническ\\p{L}+)\\s+)?(поддержк|підтримк|безопасност|безпек)\\p{L}*\\s+(telegram|телеграм|телеґрам|тг)"
                    + "|(telegram|телеграм|телеґрам)\\s+(support|security|team|admin|moderat|поддержк|підтримк|безопасност|безпек|администрац|адміністрац|модератор)"
                    + "|техподдержк|техпідтримк", F);

    private static final Pattern P_THREAT = Pattern.compile(
            "(ваш|твой|твій|ваш)\\p{L}*\\s+(аккаунт|акаунт|account)\\p{L}*\\s+(\\S+\\s+){0,3}(заблокир|заблок|удал|видал|взлом|ограничен|обмежен|banned|blocked|deleted|suspended|restricted)"
                    + "|(your|ur)\\s+account\\s+(\\S+\\s+){0,3}(banned|blocked|deleted|suspended|restricted|compromised)"
                    + "|(подтверд|підтверд|verify|confirm)\\p{L}*\\s+(\\S+\\s+){0,3}(аккаунт|акаунт|номер|личност|особ|account|number|identity|phone)", F);

    private static final Pattern P_CODE_X = Pattern.compile(
            "c[oó]digo\\s+de\\s+(verificaci[oó]n|confirmaci[oó]n|acceso|inicio|verifica[cç][aã]o|confirma[cç][aã]o|login)"
                    + "|(env[ií]a|manda|mande|dame|dime|comparte|pasa|passa|envie)\\p{L}*\\s+(\\S+\\s+){0,3}?(el\\s+|o\\s+)?c[oó]digo\\s+(recibido|que|del|do|de\\s+sms)"
                    + "|(best[aä]tigungs|verifizierungs|anmelde|sicherheits|login)-?\\s?code"
                    + "|code\\s+de\\s+(v[eé]rification|confirmation|connexion)"
                    + "|(envoie|envoyez|donne|donnez|transmets|transmettez)\\p{L}*\\s+(\\S+\\s+){0,3}?code\\s+(re[cç]u|sms)"
                    + "|codice\\s+di\\s+(verifica|conferma|accesso)"
                    + "|(invia|inviami|mandami|dammi|dimmi)\\p{L}*\\s+(\\S+\\s+){0,3}?codice\\s+(ricevuto|sms)"
                    + "|(do[gğ]rulama|onay|giri[sş])\\s+kodu"
                    + "|kodu\\s+(g[oö]nder|at\\b|s[oö]yle|payla[sş])"
                    + "|kod\\s+(weryfikacyjn|potwierdzaj|logowania|z\\s+sms)"
                    + "|(wy[sś]lij|podaj|prze[sś]lij)\\p{L}*\\s+(\\S+\\s+){0,2}?kod\\s+(z\\s+sms|weryfik|potwierdz)", F);
    private static final Pattern P_SUPPORT_X = Pattern.compile(
            "soporte\\s+(de\\s+)?telegram|suporte\\s+(do\\s+)?telegram|supporto\\s+(di\\s+)?telegram|wsparcie\\s+(techniczne\\s+)?telegram"
                    + "|(assistance|service\\s+client|support)\\s+(de\\s+)?telegram|telegram[-\\s]?(kundendienst|hilfe|assistance|suporte|assistenza|destek|g[uü]venlik|soporte)"
                    + "|equipo\\s+de\\s+seguridad\\s+de\\s+telegram", F);
    private static final Pattern P_THREAT_X = Pattern.compile(
            "(tu|su)\\s+cuenta\\s+(\\S+\\s+){0,3}(bloquead|eliminad|suspendid|limitad|hackead)"
                    + "|(verifica|confirma)\\p{L}*\\s+(\\S+\\s+){0,3}(tu\\s+)?(cuenta|n[uú]mero|identidad)"
                    + "|(ihr|dein)\\p{L}*\\s+(konto|account)\\s+(\\S+\\s+){0,3}(gesperrt|gel[oö]scht|deaktiviert|eingeschr[aä]nkt|gehackt)"
                    + "|(best[aä]tige|verifizier)\\p{L}*\\s+(\\S+\\s+){0,3}(konto|account|nummer|identit[aä]t)"
                    + "|(votre|ton)\\s+compte\\s+(\\S+\\s+){0,3}(bloqu|supprim|suspendu|restreint|pirat)"
                    + "|(v[eé]rifie|confirm)\\p{L}*\\s+(\\S+\\s+){0,3}(compte|num[eé]ro|identit[eé])"
                    + "|(sua|seu)\\s+conta\\s+(\\S+\\s+){0,3}(bloquead|exclu[ií]d|suspens|restrit|hackead)"
                    + "|(verifique|confirme)\\p{L}*\\s+(\\S+\\s+){0,3}(conta|n[uú]mero|identidade)"
                    + "|(il\\s+tuo|tuo|suo)\\s+account\\s+(\\S+\\s+){0,3}(bloccat|eliminat|sospes|limitat)"
                    + "|(verifica|conferma)\\p{L}*\\s+(\\S+\\s+){0,3}(account|numero|identit[aà])"
                    + "|hesab[ıi]n[ıi]z\\s+(\\S+\\s+){0,3}(engellen|silin|ask[ıi]ya|k[ıi]s[ıi]tlan)"
                    + "|(do[gğ]rula|onayla)\\p{L}*\\s+(\\S+\\s+){0,3}(hesab|numara|kimlik)"
                    + "|(twoje|tw[oó]j)\\s+konto\\s+(\\S+\\s+){0,3}(zablokowan|usuni[eę]t|zawieszon|ograniczon)"
                    + "|(zweryfikuj|potwierd[zź])\\p{L}*\\s+(\\S+\\s+){0,3}(konto|numer|to[zż]samo[sś])", F);

    private static final Pattern P_URL = Pattern.compile("https?://([^\\s/:?#]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern P_IMPERSONATE = Pattern.compile("telegram|телеграм|телеґрам", F);

    private static final Map<Long, Long> last = new HashMap<Long, Long>();

    private static Integer idNewMessages;
    private static Field fDialogId;
    private static Field fHideRunnable;

    private ScamWatch() {
    }

    public static int classify(String text) {
        if (text == null || text.length() < 6 || text.length() > 4000) {
            return 0;
        }
        String t = text.toLowerCase(Locale.ROOT).replace('ё', 'е');
        int r = 0;
        if (P_CODE_REQUEST.matcher(t).find() || P_CODE_PLAIN.matcher(t).find() || P_CODE_EN.matcher(t).find()
                || P_CODE_X.matcher(t).find()) {
            r |= CODE;
        }
        if (P_SUPPORT.matcher(t).find() || P_SUPPORT_X.matcher(t).find()) {
            r |= SUPPORT;
        }
        if (P_THREAT.matcher(t).find() || P_THREAT_X.matcher(t).find()) {
            r |= THREAT;
        }
        Matcher m = P_URL.matcher(t);
        while (m.find()) {
            if (fakeHost(m.group(1))) {
                r |= LINK;
                break;
            }
        }
        return r;
    }

    private static boolean fakeHost(String host) {
        if (host == null) {
            return false;
        }
        boolean official = host.equals("t.me") || host.equals("telegram.org") || host.endsWith(".telegram.org")
                || host.equals("telegram.me") || host.equals("telegra.ph") || host.equals("telesco.pe")
                || host.equals("tg.dev");
        if (official) {
            return false;
        }
        return host.contains("telegram") || host.contains("telegramm") || host.contains("tgram")
                || host.startsWith("tg-") || host.contains("-tg.") || host.contains("tele-gram");
    }

    public static boolean impersonates(String name) {
        return name != null && P_IMPERSONATE.matcher(name).find();
    }

    public static String describe(int flags, boolean impersonation) {
        StringBuilder b = new StringBuilder();
        if ((flags & CODE) != 0) {
            b.append(GuardLang.t(GuardLang.SC_CODE)).append(' ');
        }
        if ((flags & SUPPORT) != 0 || impersonation) {
            b.append(GuardLang.t(GuardLang.SC_SUPPORT)).append(' ');
        }
        if ((flags & THREAT) != 0) {
            b.append(GuardLang.t(GuardLang.SC_THREAT)).append(' ');
        }
        if ((flags & LINK) != 0) {
            b.append(GuardLang.t(GuardLang.SC_LINK)).append(' ');
        }
        b.append(GuardLang.t(GuardLang.SC_TAIL));
        return b.toString();
    }

    private static Object call(Object o, String name, Class<?>[] types, Object... args) throws Exception {
        Method m = o.getClass().getMethod(name, types);
        return m.invoke(o, args);
    }

    private static Object field(Object o, String name) {
        try {
            return o.getClass().getField(name).get(o);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean flag(Object o, String name) {
        return Boolean.TRUE.equals(field(o, name));
    }

    private static String str(Object o, String name) {
        Object v = field(o, name);
        return v instanceof String ? (String) v : "";
    }

    private static Field findField(Class<?> c, String name) {
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    public static void onNotify(Object chat, int id, int account, Object[] args) {
        try {
            if (!Shield.on(Shield.SCAM)) {
                return;
            }
            if (idNewMessages == null) {
                Class<?> nc = Class.forName("org.telegram.messenger.NotificationCenter");
                idNewMessages = nc.getField("didReceiveNewMessages").getInt(null);
            }
            if (id != idNewMessages || args == null || args.length < 2 || !(args[0] instanceof Long)
                    || !(args[1] instanceof List)) {
                return;
            }
            long dialogId = (Long) args[0];
            if (dialogId <= 0 || dialogId == SERVICE_ID) {
                return;
            }
            if (fDialogId == null) {
                fDialogId = findField(chat.getClass(), "dialog_id");
            }
            if (fDialogId == null || fDialogId.getLong(chat) != dialogId) {
                return;
            }
            Long prev = last.get(dialogId);
            long now = System.currentTimeMillis();
            if (prev != null && now - prev < THROTTLE_MS) {
                return;
            }
            for (Object m : (List<?>) args[1]) {
                if (m == null || Boolean.TRUE.equals(call(m, "isOut", new Class<?>[0]))) {
                    continue;
                }
                long sender = (Long) call(m, "getSenderId", new Class<?>[0]);
                if (sender <= 0 || sender == SERVICE_ID) {
                    continue;
                }
                Object mc = Class.forName("org.telegram.messenger.MessagesController")
                        .getMethod("getInstance", int.class).invoke(null, account);
                Object user = call(mc, "getUser", new Class<?>[]{Long.class}, Long.valueOf(sender));
                if (user == null || flag(user, "self") || flag(user, "contact") || flag(user, "mutual_contact")
                        || flag(user, "verified")) {
                    continue;
                }
                Object text = field(m, "messageText");
                Object cap = field(m, "caption");
                String s = (text == null ? "" : text.toString()) + "\n" + (cap == null ? "" : cap.toString());
                int flags = classify(s);
                String name = (str(user, "first_name") + " " + str(user, "last_name")).trim();
                boolean imp = impersonates(name) || impersonates(str(user, "username"));
                if (flags == 0 && !imp) {
                    continue;
                }
                last.put(dialogId, now);
                show(chat, describe(flags, imp));
                Shield.hit(Shield.SCAM);
                Log.w(TAG, "flagged message flags=" + flags + " imp=" + imp);
                return;
            }
        } catch (Throwable t) {
            // never break chat handling
        }
    }

    private static void show(Object chat, String text) throws Exception {
        chat.getClass().getMethod("showAlert", String.class, String.class).invoke(chat, GuardLang.t(GuardLang.SC_TITLE), text);
        if (fHideRunnable == null) {
            fHideRunnable = findField(chat.getClass(), "hideAlertViewRunnable");
        }
        if (fHideRunnable != null) {
            Object r = fHideRunnable.get(chat);
            if (r instanceof Runnable) {
                Class<?> au = Class.forName("org.telegram.messenger.AndroidUtilities");
                au.getMethod("cancelRunOnUIThread", Runnable.class).invoke(null, r);
                au.getMethod("runOnUIThread", Runnable.class, long.class).invoke(null, r, SHOW_MS);
            }
        }
    }
}
