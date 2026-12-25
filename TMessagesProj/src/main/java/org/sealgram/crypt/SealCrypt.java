/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.crypt;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.PersistableBundle;
import android.os.Handler;
import android.os.Looper;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import org.sealgram.guard.GuardLang;
import org.sealgram.guard.Shield;
import org.telegram.messenger.UserConfig;

public final class SealCrypt {
    public static final String PREFIX = "SC1:";
    public static final String PREFIX2 = "SC2:";
    public static final String MARK = "\uD83D\uDD10 ";
    public static final int MAX_PLAIN = 2900;

    private static final java.nio.charset.Charset UTF8 = StandardCharsets.UTF_8;
    private static final int ITER = 200000;
    private static final String ALPHA = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RND = new SecureRandom();
    private static final Pattern CMD = Pattern.compile("^\\.crypt(?:\\s+(.*))?$", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final String KS_STORE = "AndroidKeyStore";
    private static final String KS_ALIAS = "sealgram_sealcrypt_keys_v1";
    private static final int B64_FLAGS = Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING;
    private static final Object KS_LOCK = new Object();

    private static final Map<String, byte[]> cache = new HashMap<String, byte[]>();
    private static final Set<String> pending = new HashSet<String>();
    private static final Map<String, String> plainCache = new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > 256;
        }
    };

    private SealCrypt() {
    }

    // ---------- crypto core ----------

    static byte[] pbkdf2(String password, byte[] salt, int iter) throws Exception {
        try {
            SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return f.generateSecret(new PBEKeySpec(password.toCharArray(), salt, iter, 256)).getEncoded();
        } catch (Throwable ignored) {
            return pbkdf2Fallback(password.getBytes(UTF8), salt, iter);
        }
    }

    private static byte[] pbkdf2Fallback(byte[] pw, byte[] salt, int iter) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(pw, "HmacSHA256"));
        mac.update(salt);
        mac.update(new byte[]{0, 0, 0, 1});
        byte[] u = mac.doFinal();
        byte[] t = u.clone();
        for (int i = 1; i < iter; i++) {
            u = mac.doFinal(u);
            for (int j = 0; j < t.length; j++) {
                t[j] ^= u[j];
            }
        }
        return t;
    }

    static String b64e(byte[] d) {
        return Base64.encodeToString(d, B64_FLAGS);
    }

    static byte[] b64d(String s) {
        try {
            return Base64.decode(s, B64_FLAGS);
        } catch (Throwable ignored) {
            try {
                return Base64.decode(s, Base64.URL_SAFE | Base64.NO_WRAP);
            } catch (Throwable ignored2) {
                return null;
            }
        }
    }

    // ---------- chat-bound KDF / AAD ----------

    private static int accountOf(Object o) {
        if (o != null) {
            try {
                Field f = o.getClass().getField("currentAccount");
                return f.getInt(o);
            } catch (Throwable ignored) {
            }
        }
        try {
            return UserConfig.selectedAccount;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static String scopeFor(int account, long dialog) {
        try {
            long me = UserConfig.getInstance(account).getClientUserId();
            if (dialog > 0 && me > 0 && me != dialog) {
                long lo = Math.min(me, dialog);
                long hi = Math.max(me, dialog);
                return "p:" + lo + ":" + hi;
            }
        } catch (Throwable ignored) {
        }
        if (dialog < 0) {
            return "c:" + dialog;
        }
        return "d:" + dialog;
    }

    private static byte[] chatSalt(int account, long dialog) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        return md.digest(("SealCrypt-v2|" + scopeFor(account, dialog)).getBytes(UTF8));
    }

    private static String aadFor(int account, long dialog) {
        return "SealCrypt-v2|" + scopeFor(account, dialog);
    }

    public static byte[] kdfForChat(String password, int account, long dialog) throws Exception {
        return pbkdf2(password, chatSalt(account, dialog), ITER);
    }

    public static String encrypt(byte[] key, String plain, String aad) throws Exception {
        byte[] iv = new byte[12];
        RND.nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        if (aad != null) {
            c.updateAAD(aad.getBytes(UTF8));
        }
        byte[] ct = c.doFinal(plain.getBytes(UTF8));
        byte[] out = new byte[1 + 12 + ct.length];
        out[0] = 2;
        System.arraycopy(iv, 0, out, 1, 12);
        System.arraycopy(ct, 0, out, 13, ct.length);
        return PREFIX2 + b64e(out);
    }

    public static String decrypt(byte[] key, String wire, String aad) {
        try {
            if (wire == null) {
                return null;
            }
            if (wire.startsWith(PREFIX2)) {
                byte[] d = b64d(wire.substring(PREFIX2.length()).trim());
                if (d == null || d.length < 1 + 12 + 16 || d[0] != 2) {
                    return null;
                }
                byte[] iv = new byte[12];
                System.arraycopy(d, 1, iv, 0, 12);
                Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
                c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
                if (aad != null) {
                    c.updateAAD(aad.getBytes(UTF8));
                }
                return new String(c.doFinal(d, 13, d.length - 13), UTF8);
            }
            if (wire.startsWith(PREFIX)) {
                // Legacy SC1 messages: fixed salt key, no AAD. Still decryptable for old chats.
                byte[] d = b64d(wire.substring(PREFIX.length()).trim());
                if (d == null || d.length < 1 + 12 + 16 || d[0] != 1) {
                    return null;
                }
                byte[] iv = new byte[12];
                System.arraycopy(d, 1, iv, 0, 12);
                Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
                c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
                return new String(c.doFinal(d, 13, d.length - 13), UTF8);
            }
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    public static String generateKey() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            if (i > 0 && i % 5 == 0) {
                sb.append('-');
            }
            sb.append(ALPHA.charAt(RND.nextInt(ALPHA.length())));
        }
        return sb.toString();
    }

    // ---------- key storage (sealed with Android Keystore) ----------

    private static SharedPreferences prefs() {
        Context c = Shield.ctx();
        return c == null ? null : c.getSharedPreferences("sealcrypt", Context.MODE_PRIVATE);
    }

    private static String prefKey(int account, long dialog) {
        return "k_" + account + "_" + dialog;
    }

    private static String legacyPrefKey(long dialog) {
        return "k_" + dialog;
    }

    private static SecretKey keystoreKey() throws Exception {
        synchronized (KS_LOCK) {
            KeyStore ks = KeyStore.getInstance(KS_STORE);
            ks.load(null);
            if (ks.containsAlias(KS_ALIAS)) {
                KeyStore.Entry e = ks.getEntry(KS_ALIAS, null);
                if (e instanceof KeyStore.SecretKeyEntry) {
                    return ((KeyStore.SecretKeyEntry) e).getSecretKey();
                }
            }
            KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KS_STORE);
            KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(KS_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build();
            kg.init(spec);
            return kg.generateKey();
        }
    }

    private static String sealStored(byte[] key) {
        try {
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, keystoreKey());
            byte[] iv = c.getIV();
            byte[] ct = c.doFinal(key);
            byte[] out = new byte[1 + iv.length + ct.length];
            out[0] = 1;
            System.arraycopy(iv, 0, out, 1, iv.length);
            System.arraycopy(ct, 0, out, 1 + iv.length, ct.length);
            return "ks1:" + b64e(out);
        } catch (Throwable ignored) {
            return b64e(key);
        }
    }

    private static byte[] openStored(String s) throws Exception {
        if (s.startsWith("ks1:")) {
            byte[] d = b64d(s.substring(4));
            if (d == null || d.length < 1 + 12 + 16 || d[0] != 1) {
                return null;
            }
            byte[] iv = new byte[12];
            System.arraycopy(d, 1, iv, 0, 12);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, keystoreKey(), new GCMParameterSpec(128, iv));
            return c.doFinal(d, 13, d.length - 13);
        }
        return b64d(s);
    }

    static byte[] keyFor(int account, long dialog) {
        String ck = account + ":" + dialog;
        synchronized (cache) {
            byte[] k = cache.get(ck);
            if (k != null) {
                return k;
            }
        }
        try {
            SharedPreferences p = prefs();
            if (p == null) {
                return null;
            }
            String s = p.getString(prefKey(account, dialog), null);
            boolean legacy = false;
            if (s == null) {
                s = p.getString(legacyPrefKey(dialog), null);
                legacy = s != null;
            }
            if (s == null) {
                return null;
            }
            byte[] k = openStored(s);
            if (k == null || k.length != 32) {
                return null;
            }
            if (legacy) {
                p.edit().putString(prefKey(account, dialog), sealStored(k)).remove(legacyPrefKey(dialog)).apply();
            }
            synchronized (cache) {
                cache.put(ck, k);
            }
            return k;
        } catch (Throwable ignored) {
        }
        return null;
    }

    static void storeKey(int account, long dialog, byte[] key) {
        String ck = account + ":" + dialog;
        synchronized (cache) {
            cache.put(ck, key);
        }
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putString(prefKey(account, dialog), sealStored(key)).remove(legacyPrefKey(dialog)).apply();
        }
    }

    static void removeKey(int account, long dialog) {
        String ck = account + ":" + dialog;
        synchronized (cache) {
            cache.remove(ck);
        }
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().remove(prefKey(account, dialog)).remove(legacyPrefKey(dialog)).apply();
        }
    }

    // ---------- reflection helpers ----------

    private static Object get(Object o, String f) {
        try {
            return o.getClass().getField(f).get(o);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean set(Object o, String f, Object v) {
        try {
            Field fl = o.getClass().getField(f);
            fl.set(o, v);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static long dialogOf(Object mo) throws Exception {
        return (Long) mo.getClass().getMethod("getDialogId").invoke(mo);
    }

    private static void toast(final String s) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    Context c = Shield.ctx();
                    if (c != null) {
                        Toast.makeText(c, s, Toast.LENGTH_LONG).show();
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ---------- hooks ----------

    public static void onLayout(Object mo) {
        try {
            Object t = get(mo, "messageText");
            if (t == null) {
                return;
            }
            String s = t.toString();
            if (!s.startsWith(PREFIX) && !s.startsWith(PREFIX2)) {
                return;
            }
            String cached;
            synchronized (plainCache) {
                cached = plainCache.get(s);
            }
            if (cached != null) {
                set(mo, "messageText", cached);
                return;
            }
            int account = accountOf(mo);
            long dialog = dialogOf(mo);
            byte[] key = keyFor(account, dialog);
            if (key == null) {
                return;
            }
            String plain = decrypt(key, s, aadFor(account, dialog));
            if (plain == null) {
                set(mo, "messageText", GuardLang.t(GuardLang.C_BAD));
            } else {
                String shown = MARK + plain;
                synchronized (plainCache) {
                    plainCache.put(s, shown);
                }
                set(mo, "messageText", shown);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isCommand(String text) {
        return text != null && CMD.matcher(text.trim()).matches();
    }

    /** returns true when the message must NOT be sent */
    public static boolean outgoing(Object params) {
        long dialog = 0;
        boolean hasKey = false;
        int account = accountOf(params);
        try {
            Object peer = get(params, "peer");
            Object m = get(params, "message");
            if (!(peer instanceof Long) || !(m instanceof String)) {
                return false;
            }
            dialog = (Long) peer;
            String text = (String) m;
            if (text.isEmpty()) {
                return false;
            }
            String pk = account + ":" + dialog;
            synchronized (pending) {
                if (pending.contains(pk)) {
                    toast(GuardLang.t(GuardLang.C_WAIT));
                    return true;
                }
            }
            byte[] key = keyFor(account, dialog);
            if (key == null) {
                return false;
            }
            hasKey = true;
            if (text.getBytes(UTF8).length > MAX_PLAIN) {
                toast(GuardLang.t(GuardLang.C_TOO_LONG));
                return true;
            }
            String wire = encrypt(key, text, aadFor(account, dialog));
            set(params, "message", wire);
            set(params, "entities", null);
            set(params, "searchLinks", Boolean.FALSE);
            return false;
        } catch (Throwable t) {
            if (hasKey) {
                toast(GuardLang.t(GuardLang.C_ERR));
                return true;
            }
            return false;
        }
    }

    public static String onEdit(Object mo, String text) {
        String cur = null;
        boolean hasKey = false;
        try {
            if (mo == null || text == null || text.isEmpty()) {
                return text;
            }
            Object owner = get(mo, "messageOwner");
            Object cm = owner == null ? null : get(owner, "message");
            cur = cm instanceof String ? (String) cm : null;
            Object type = get(mo, "type");
            if (!(type instanceof Integer) || ((Integer) type) != 0) {
                return text;
            }
            int account = accountOf(mo);
            long dialog = dialogOf(mo);
            byte[] key = keyFor(account, dialog);
            if (key == null || text.startsWith(PREFIX) || text.startsWith(PREFIX2)) {
                return text;
            }
            hasKey = true;
            String plain = text.startsWith(MARK) ? text.substring(MARK.length()) : text;
            if (plain.getBytes(UTF8).length > MAX_PLAIN) {
                toast(GuardLang.t(GuardLang.C_TOO_LONG));
                return cur != null ? cur : text;
            }
            return encrypt(key, plain, aadFor(account, dialog));
        } catch (Throwable t) {
            if (hasKey && cur != null) {
                toast(GuardLang.t(GuardLang.C_ERR));
                return cur;
            }
            return text;
        }
    }

    // ---------- .crypt command ----------

    public static void command(String text, final long dialog) {
        Matcher m = CMD.matcher(text.trim());
        if (!m.matches()) {
            return;
        }
        final int account = accountOf(null);
        final String arg = m.group(1) == null ? "" : m.group(1).trim();
        String low = arg.toLowerCase(Locale.ROOT);
        if (arg.isEmpty() || low.equals("status")) {
            toast(GuardLang.t(keyFor(account, dialog) != null ? GuardLang.C_STATUS_ON : GuardLang.C_STATUS_OFF));
            return;
        }
        if (low.equals("help") || low.equals("?")) {
            toast(GuardLang.t(GuardLang.C_HELP));
            return;
        }
        if (low.equals("off") || low.equals("stop") || low.equals("disable")) {
            removeKey(account, dialog);
            toast(GuardLang.t(GuardLang.C_OFF));
            return;
        }
        if (low.equals("gen") || low.equals("new")) {
            String k = generateKey();
            derive(account, dialog, k, false);
            showKey(k);
            return;
        }
        if (arg.length() < 8) {
            toast(GuardLang.t(GuardLang.C_WEAK));
            return;
        }
        derive(account, dialog, arg, true);
    }

    private static void derive(final int account, final long dialog, final String password, final boolean announce) {
        final String pk = account + ":" + dialog;
        synchronized (pending) {
            pending.add(pk);
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    byte[] k = kdfForChat(password, account, dialog);
                    storeKey(account, dialog, k);
                    if (announce) {
                        toast(GuardLang.t(GuardLang.C_ON));
                    }
                } catch (Throwable t) {
                    toast(GuardLang.t(GuardLang.C_ERR));
                } finally {
                    synchronized (pending) {
                        pending.remove(pk);
                    }
                }
            }
        }).start();
    }

    private static void showKey(final String key) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    Class<?> la = Class.forName("org.telegram.ui.LaunchActivity");
                    final Activity act = (Activity) la.getField("instance").get(null);
                    if (act == null || act.isFinishing()) {
                        return;
                    }
                    AlertDialog.Builder b = new AlertDialog.Builder(act, android.R.style.Theme_DeviceDefault_Dialog_Alert);
                    b.setTitle("\uD83D\uDD10 " + GuardLang.t(GuardLang.C_GEN_TITLE));
                    b.setMessage(GuardLang.fmt(GuardLang.C_GEN_BODY, key, ""));
                    b.setPositiveButton(GuardLang.t(GuardLang.C_COPY), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            try {
                                ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                                ClipData clip = ClipData.newPlainText("SealCrypt", key);
                                PersistableBundle extras = new PersistableBundle();
                                extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
                                clip.getDescription().setExtras(extras);
                                cm.setPrimaryClip(clip);
                                toast(GuardLang.t(GuardLang.C_COPIED));
                            } catch (Throwable ignored) {
                            }
                        }
                    });
                    b.setCancelable(false);
                    b.show();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static ArrayList<Object> noEntities() {
        return new ArrayList<Object>();
    }
}
