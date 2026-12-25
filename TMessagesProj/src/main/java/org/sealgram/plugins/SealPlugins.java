/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.plugins;

import org.telegram.messenger.SealGramI18n;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaClosure;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.compiler.LuaC;
import org.luaj.vm2.lib.Bit32Lib;
import org.luaj.vm2.lib.DebugLib;
import org.luaj.vm2.lib.OneArgFunction;
import org.luaj.vm2.lib.PackageLib;
import org.luaj.vm2.lib.StringLib;
import org.luaj.vm2.lib.TableLib;
import org.luaj.vm2.lib.TwoArgFunction;
import org.luaj.vm2.lib.VarArgFunction;
import org.luaj.vm2.lib.ZeroArgFunction;
import org.luaj.vm2.lib.jse.JseBaseLib;
import org.luaj.vm2.lib.jse.JseMathLib;
import org.sealgram.spy.SealGhost;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.SealGram;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SealPlugins implements NotificationCenter.NotificationCenterDelegate {

    public static final int MAX_SOURCE_BYTES = 256 * 1024;
    private static final long LOAD_TIMEOUT_MS = 2000;
    private static final long EVENT_TIMEOUT_MS = 2000;
    private static final long OUTGOING_TIMEOUT_MS = 300;
    private static final long SEND_INTERVAL_MS = 1000;
    private static final Pattern META = Pattern.compile("^--@(\\w+)\\s+(.+)$");

    public static final String GHOST_SOURCE =
            "--@id ghost\n"
            + "--@name Привид\n"
            + "--@version 1.1\n"
            + "--@author SealGram\n"
            + "--@description Не позначає прочитаним, не показує «друкує», онлайн і завантаження.\n"
            + "\n"
            + "function on_load()\n"
            + "  seal.ghost{ enabled = true }\n"
            + "end\n"
            + "\n"
            + "function on_unload()\n"
            + "  seal.ghost{ enabled = false }\n"
            + "end\n";

    public static final class Plugin {
        public final String id;
        public final boolean builtin;
        public final File file;
        public String name;
        public String version = "1.0";
        public String author = "";
        public String description = "";
        public volatile boolean enabled;
        public volatile String error;
        final ArrayDeque<String> logs = new ArrayDeque<>();
        final Set<String> permissions = new HashSet<>();
        volatile Guard guard;
        volatile LuaValue fnLoad;
        volatile LuaValue fnUnload;
        volatile LuaValue fnMessage;
        volatile LuaValue fnOutgoing;
        volatile ExecutorService exec;
        volatile long busySince;
        volatile long lastSend;

        Plugin(String id, File file, boolean builtin) {
            this.id = id;
            this.file = file;
            this.builtin = builtin;
            this.name = id;
        }

        String readSource() throws Exception {
            return builtin ? GHOST_SOURCE : readFile(file);
        }

        public List<String> logLines() {
            synchronized (logs) {
                return new ArrayList<>(logs);
            }
        }
    }

    private static final SealPlugins INSTANCE = new SealPlugins();
    private static final ScheduledExecutorService WATCHDOG = Executors.newSingleThreadScheduledExecutor(r -> {
        final Thread t = new Thread(r, "SealPluginWatchdog");
        t.setDaemon(true);
        return t;
    });

    private static volatile List<Plugin> plugins = Collections.emptyList();
    private static boolean started;
    private static volatile boolean suppressOutgoing;

    private static final class StopPlugin extends Error {
        StopPlugin() {
            super("plugin stopped");
        }
    }

    /**
     * LuaJ calls onInstruction() for every VM instruction as long as Globals.debuglib is set.
     * This is what makes infinite Lua loops ("while true do end") stoppable: the hook checks
     * the deadline and thread interrupt flag, and throws an Error that Lua pcall cannot catch.
     */
    private static final class Guard extends DebugLib {
        volatile long deadline;
        volatile boolean active;
        private int ticks;

        @Override
        public void onInstruction(int pc, Varargs v, int top) {
            if (!active) {
                return;
            }
            if ((++ticks & 1023) == 0) {
                if (Thread.currentThread().isInterrupted() || System.nanoTime() - deadline > 0) {
                    throw new StopPlugin();
                }
            }
        }

        @Override
        public void onCall(LuaClosure f, Varargs args, LuaValue[] stack) {
        }

        @Override
        public void onReturn() {
        }
    }

    private static void arm(Plugin p, long timeoutMs) {
        final Guard g = p.guard;
        if (g != null) {
            g.deadline = System.nanoTime() + timeoutMs * 1000000L;
            g.active = true;
        }
    }

    private static void disarm(Plugin p) {
        final Guard g = p.guard;
        if (g != null) {
            g.active = false;
        }
    }

    private static void validateSource(String src) {
        if (src == null) {
            throw new LuaError("empty source");
        }
        if (src.indexOf('\u001b') >= 0) {
            throw new LuaError("binary chunks are not allowed");
        }
    }

    private SealPlugins() {
    }

    public static List<Plugin> list() {
        return plugins;
    }

    public static synchronized void init() {
        if (started) {
            return;
        }
        started = true;
        Utilities.globalQueue.postRunnable(() -> {
            registerObservers();
            refresh();
            WATCHDOG.scheduleWithFixedDelay(SealPlugins::watchdog, 500, 500, TimeUnit.MILLISECONDS);
        });
    }

    private static void registerObservers() {
        AndroidUtilities.runOnUIThread(() -> {
            for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                if (UserConfig.getInstance(a).isClientActivated()) {
                    NotificationCenter.getInstance(a).addObserver(INSTANCE, NotificationCenter.didReceiveNewMessages);
                }
            }
        });
    }

    private static File dir() {
        final File d = new File(ApplicationLoader.applicationContext.getFilesDir(), "SealPlugins");
        d.mkdirs();
        return d;
    }

    public static synchronized void refresh() {
        for (Plugin p : plugins) {
            deactivate(p);
        }
        final ArrayList<Plugin> found = new ArrayList<>();
        final Plugin ghost = new Plugin("ghost", null, true);
        parseMeta(ghost, GHOST_SOURCE);
        found.add(ghost);
        final File[] files = dir().listFiles((d, n) -> n.endsWith(".lua"));
        if (files != null) {
            Arrays.sort(files);
            for (File f : files) {
                try {
                    final String src = readFile(f);
                    final String base = sanitizeId(f.getName().substring(0, f.getName().length() - 4));
                    final Plugin p = new Plugin(base, f, false);
                    parseMeta(p, src);
                    if (!exists(found, p.id)) {
                        found.add(p);
                    }
                } catch (Throwable t) {
                    Log.w("SealPlugin", "skip " + f.getName(), t);
                }
            }
        }
        plugins = found;
        for (Plugin p : found) {
            final boolean want = p.builtin
                    ? SealGhost.enabled(UserConfig.selectedAccount)
                    : SealGram.pref("plugin_on_" + p.id, false);
            if (want) {
                activate(p);
            }
        }
    }

    private static boolean exists(List<Plugin> list, String id) {
        for (Plugin p : list) {
            if (p.id.equals(id)) {
                return true;
            }
        }
        return false;
    }

    private static void parseMeta(Plugin p, String src) {
        if (src == null) {
            return;
        }
        for (String raw : src.split("\r?\n")) {
            final Matcher m = META.matcher(raw.trim());
            if (!m.matches()) {
                continue;
            }
            final String key = m.group(1);
            final String value = m.group(2).trim();
            if ("name".equals(key)) {
                p.name = value;
            } else if ("version".equals(key)) {
                p.version = value;
            } else if ("author".equals(key)) {
                p.author = value;
            } else if ("description".equals(key)) {
                p.description = value;
            } else if ("permission".equals(key)) {
                for (String perm : value.split("[,\\s]+")) {
                    final String q = perm.trim().toLowerCase(Locale.ROOT);
                    if (!q.isEmpty()) {
                        p.permissions.add(q);
                    }
                }
            }
        }
    }

    private static String metaId(String source) {
        for (String raw : source.split("\r?\n")) {
            final Matcher m = META.matcher(raw.trim());
            if (m.matches() && "id".equals(m.group(1))) {
                return sanitizeId(m.group(2).trim());
            }
        }
        return null;
    }

    static String sanitizeId(String s) {
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length() && sb.length() < 40; i++) {
            final char c = Character.toLowerCase(s.charAt(i));
            sb.append((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '-' ? c : '_');
        }
        boolean meaningful = false;
        for (int i = 0; i < sb.length(); i++) {
            if (sb.charAt(i) != '_' && sb.charAt(i) != '-') {
                meaningful = true;
                break;
            }
        }
        return meaningful ? sb.toString() : "plugin_" + (System.currentTimeMillis() / 1000L);
    }

    static String readFile(File f) throws Exception {
        if (f.length() > MAX_SOURCE_BYTES) {
            throw new IllegalStateException("file too large");
        }
        try (InputStream in = new FileInputStream(f)) {
            return readAll(in);
        }
    }

    public static String readAll(InputStream in) throws Exception {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) {
            out.write(buf, 0, n);
            if (out.size() > MAX_SOURCE_BYTES) {
                throw new IllegalStateException("file too large");
            }
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    public static String install(String suggestedName, String source) {
        if (source == null || source.trim().isEmpty()) {
            return SealGramI18n.t("PeEmpty");
        }
        if (source.getBytes(StandardCharsets.UTF_8).length > MAX_SOURCE_BYTES) {
            return SealGramI18n.t("PeBig");
        }
        try {
            validateSource(source);
            final Globals g = sandbox(null);
            g.load(source, "check");
        } catch (LuaError e) {
            return SealGramI18n.format("PeCode", brief(e));
        } catch (Throwable t) {
            return SealGramI18n.format("PeError", brief(t));
        }
        final Plugin tmp = new Plugin("tmp", null, false);
        parseMeta(tmp, source);
        String id = metaId(source);
        if (id == null) {
            id = sanitizeId(suggestedName != null ? suggestedName : tmp.name);
        }
        if ("ghost".equals(id)) {
            return SealGramI18n.t("PeReserved");
        }
        final File target = new File(dir(), id + ".lua");
        if (target.exists()) {
            return SealGramI18n.t("PeExists");
        }
        try (FileOutputStream out = new FileOutputStream(target)) {
            out.write(source.getBytes(StandardCharsets.UTF_8));
        } catch (Throwable t) {
            return SealGramI18n.t("PeSave");
        }
        refresh();
        return null;
    }

    public static synchronized void remove(Plugin p) {
        if (p.builtin) {
            return;
        }
        deactivate(p);
        if (p.file != null) {
            p.file.delete();
        }
        SealGram.setPref("plugin_on_" + p.id, false);
        ApplicationLoader.applicationContext.getSharedPreferences("sealplugin_" + p.id, Context.MODE_PRIVATE).edit().clear().apply();
        refresh();
    }

    public static synchronized void setEnabled(Plugin p, boolean on) {
        if (!p.builtin) {
            SealGram.setPref("plugin_on_" + p.id, on);
        }
        if (on) {
            activate(p);
        } else {
            deactivate(p);
        }
        if (p.builtin && SealGhost.enabled(UserConfig.selectedAccount) != on) {
            SealGhost.setEnabled(UserConfig.selectedAccount, on);
        }
    }

    public static synchronized void syncGhost() {
        final boolean on = SealGhost.enabled(UserConfig.selectedAccount);
        for (Plugin p : plugins) {
            if (p.builtin && p.enabled != on) {
                if (on) {
                    activate(p);
                } else {
                    deactivate(p);
                }
            }
        }
    }

    private static Globals sandbox(Plugin p) {
        final Globals g = new Globals();
        g.load(new JseBaseLib());
        g.load(new PackageLib());
        g.load(new Bit32Lib());
        g.load(new TableLib());
        g.load(new StringLib());
        g.load(new JseMathLib());
        LuaC.install(g);
        if (p != null) {
            final Guard guard = new Guard();
            g.load(guard);
            g.set("debug", LuaValue.NIL);
            p.guard = guard;
        }
        for (String name : new String[]{"dofile", "loadfile", "load", "loadstring", "require", "package", "collectgarbage"}) {
            g.set(name, LuaValue.NIL);
        }
        final LuaValue str = g.get("string");
        if (str.istable()) {
            str.set("dump", LuaValue.NIL);
        }
        if (p != null) {
            g.set("seal", buildApi(p));
            g.set("print", new VarArgFunction() {
                @Override
                public Varargs invoke(Varargs args) {
                    log(p, join(args));
                    return NONE;
                }
            });
        } else {
            g.set("seal", new LuaTable());
        }
        return g;
    }

    private static String join(Varargs args) {
        final StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= args.narg(); i++) {
            if (i > 1) {
                sb.append('\t');
            }
            sb.append(args.arg(i).tojstring());
        }
        return sb.toString();
    }

    private static void log(Plugin p, String msg) {
        Log.d("SealPlugin", "[" + p.id + "] " + msg);
        synchronized (p.logs) {
            p.logs.addLast(new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date()) + "  " + msg);
            while (p.logs.size() > 30) {
                p.logs.removeFirst();
            }
        }
    }

    static String brief(Throwable t) {
        String m = t.getMessage();
        if (m == null || m.isEmpty()) {
            m = t.getClass().getSimpleName();
        }
        m = m.replace('\n', ' ');
        return m.length() > 200 ? m.substring(0, 200) + "…" : m;
    }

    private static boolean activate(Plugin p) {
        deactivate(p);
        p.error = null;
        final ExecutorService ex = Executors.newSingleThreadExecutor(r -> {
            final Thread t = new Thread(r, "SealPlugin-" + p.id);
            t.setDaemon(true);
            return t;
        });
        try {
            final String src = p.readSource();
            validateSource(src);
            final Globals g = sandbox(p);
            p.exec = ex;
            p.busySince = SystemClock.uptimeMillis();
            final Future<?> f = ex.submit(() -> {
                arm(p, LOAD_TIMEOUT_MS);
                try {
                    g.load(src, p.id).call();
                } finally {
                    disarm(p);
                }
            });
            f.get(LOAD_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            p.busySince = 0;
            p.fnLoad = fn(g, "on_load");
            p.fnUnload = fn(g, "on_unload");
            p.fnMessage = fn(g, "on_message");
            p.fnOutgoing = fn(g, "on_outgoing");
            p.enabled = true;
            final LuaValue onLoad = p.fnLoad;
            if (onLoad != null) {
                post(p, onLoad::call);
            }
            return true;
        } catch (TimeoutException e) {
            fail(p, SealGramI18n.t("PeLoadHang"));
        } catch (Throwable t) {
            final Throwable cause = t.getCause() != null ? t.getCause() : t;
            fail(p, cause instanceof StopPlugin ? SealGramI18n.t("PeHang2") : brief(cause));
        }
        p.guard = null;
        return false;
    }

    private static LuaValue fn(Globals g, String name) {
        final LuaValue v = g.get(name);
        return v.isfunction() ? v : null;
    }

    private static void fail(Plugin p, String reason) {
        log(p, SealGramI18n.format("PeDisabled", reason));
        deactivate(p);
        p.error = reason;
        if (!p.builtin) {
            SealGram.setPref("plugin_on_" + p.id, false);
        }
    }

    private static void deactivate(Plugin p) {
        final ExecutorService ex = p.exec;
        final LuaValue unload = p.fnUnload;
        final boolean wasEnabled = p.enabled;
        p.enabled = false;
        if (ex != null && !ex.isShutdown()) {
            if (wasEnabled && unload != null) {
                try {
                    ex.submit(() -> {
                        arm(p, 800);
                        try {
                            unload.call();
                        } finally {
                            disarm(p);
                        }
                    }).get(1000, TimeUnit.MILLISECONDS);
                } catch (Throwable ignore) {
                }
            }
            ex.shutdownNow();
        }
        p.exec = null;
        p.fnLoad = null;
        p.fnUnload = null;
        p.fnMessage = null;
        p.fnOutgoing = null;
        p.guard = null;
        p.busySince = 0;
    }

    private static void post(Plugin p, Runnable r) {
        final ExecutorService ex = p.exec;
        if (ex == null || ex.isShutdown()) {
            return;
        }
        try {
            ex.execute(() -> {
                p.busySince = SystemClock.uptimeMillis();
                arm(p, EVENT_TIMEOUT_MS);
                boolean killed = false;
                try {
                    r.run();
                } catch (StopPlugin e) {
                    killed = true;
                    WATCHDOG.execute(() -> fail(p, SealGramI18n.t("PeHang2")));
                } catch (Throwable t) {
                    p.error = brief(t);
                    log(p, SealGramI18n.format("PeError", p.error));
                } finally {
                    disarm(p);
                    if (!killed) {
                        p.busySince = 0;
                    }
                }
            });
        } catch (Throwable ignore) {
        }
    }

    private static void watchdog() {
        final long now = SystemClock.uptimeMillis();
        for (Plugin p : plugins) {
            final long since = p.busySince;
            if (p.enabled && since != 0 && now - since > EVENT_TIMEOUT_MS) {
                fail(p, SealGramI18n.t("PeHang2"));
            }
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id != NotificationCenter.didReceiveNewMessages || args == null || args.length < 2) {
            return;
        }
        try {
            if (args.length > 2 && args[2] instanceof Boolean && (Boolean) args[2]) {
                return;
            }
            final ArrayList<MessageObject> arr = (ArrayList<MessageObject>) args[1];
            if (arr == null) {
                return;
            }
            for (Plugin p : plugins) {
                final LuaValue handler = p.fnMessage;
                if (!p.enabled || handler == null) {
                    continue;
                }
                final int n = Math.min(arr.size(), 30);
                for (int i = 0; i < n; i++) {
                    final LuaTable t = messageTable(arr.get(i));
                    post(p, () -> handler.call(t));
                }
            }
        } catch (Throwable ignore) {
        }
    }

    private static String idString(long id) {
        return Long.toString(id);
    }

    private static long parseId(LuaValue v) {
        if (v != null && v.type() == LuaValue.TSTRING) {
            try {
                return Long.parseLong(v.tojstring().trim());
            } catch (NumberFormatException e) {
                throw new LuaError("invalid 64-bit id: " + v.tojstring());
            }
        }
        final double d = v == null ? 0 : v.checkdouble();
        final long l = (long) d;
        if ((double) l != d) {
            throw new LuaError("id must be passed as a string (64-bit precision)");
        }
        return l;
    }

    private static LuaTable messageTable(MessageObject mo) {
        final LuaTable t = new LuaTable();
        t.set("id", mo.getId());
        // Telegram ids are 64-bit; Lua doubles lose precision above 2^53, so expose them as strings.
        t.set("dialog_id", idString(mo.getDialogId()));
        t.set("text", mo.messageOwner != null && mo.messageOwner.message != null ? mo.messageOwner.message : "");
        t.set("out", LuaValue.valueOf(mo.isOutOwner()));
        t.set("from_id", idString(mo.getFromChatId()));
        t.set("date", mo.messageOwner != null ? mo.messageOwner.date : 0);
        return t;
    }

    public static void filterOutgoing(SendMessagesHelper.SendMessageParams params) {
        if (suppressOutgoing || params == null || params.message == null || params.message.isEmpty()) {
            return;
        }
        for (Plugin p : plugins) {
            final LuaValue handler = p.fnOutgoing;
            if (!p.enabled || handler == null) {
                continue;
            }
            final String original = params.message;
            final String result = callOutgoing(p, handler, original, params.peer);
            if (result != null && !result.equals(original)) {
                params.message = result.length() > 4096 ? result.substring(0, 4096) : result;
                params.entities = null;
            }
        }
    }

    private static String callOutgoing(Plugin p, LuaValue handler, String text, long peer) {
        final ExecutorService ex = p.exec;
        if (ex == null || ex.isShutdown()) {
            return null;
        }
        final Future<String> f = ex.submit(() -> {
            p.busySince = SystemClock.uptimeMillis();
            arm(p, OUTGOING_TIMEOUT_MS);
            try {
                final Varargs r = handler.invoke(LuaValue.valueOf(text), LuaValue.valueOf(idString(peer)));
                final LuaValue v = r.arg1();
                return v.type() == LuaValue.TSTRING ? v.tojstring() : null;
            } finally {
                disarm(p);
                p.busySince = 0;
            }
        });
        try {
            return f.get(OUTGOING_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            f.cancel(true);
            fail(p, SealGramI18n.t("PeOutgoingSlow"));
        } catch (Throwable t) {
            final Throwable cause = t.getCause() != null ? t.getCause() : t;
            if (cause instanceof StopPlugin) {
                fail(p, SealGramI18n.t("PeOutgoingSlow"));
            } else {
                p.error = brief(cause);
                log(p, SealGramI18n.format("PeError", p.error));
            }
        }
        return null;
    }

    private static SharedPreferences store(Plugin p) {
        return ApplicationLoader.applicationContext.getSharedPreferences("sealplugin_" + p.id, Context.MODE_PRIVATE);
    }

    private static LuaTable buildApi(Plugin p) {
        final LuaTable t = new LuaTable();
        t.set("version", "1");
        t.set("log", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                log(p, join(args));
                return NONE;
            }
        });
        t.set("toast", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue v) {
                final String text = v.tojstring();
                AndroidUtilities.runOnUIThread(() -> Toast.makeText(ApplicationLoader.applicationContext, text, Toast.LENGTH_SHORT).show());
                return NIL;
            }
        });
        t.set("get", new TwoArgFunction() {
            @Override
            public LuaValue call(LuaValue key, LuaValue def) {
                final String raw = store(p).getString(key.checkjstring(), null);
                if (raw == null || raw.length() < 2) {
                    return def;
                }
                final String v = raw.substring(2);
                switch (raw.charAt(0)) {
                    case 'b':
                        return LuaValue.valueOf(Boolean.parseBoolean(v));
                    case 'n':
                        try {
                            return LuaValue.valueOf(Double.parseDouble(v));
                        } catch (NumberFormatException e) {
                            return def;
                        }
                    default:
                        return LuaValue.valueOf(v);
                }
            }
        });
        t.set("set", new TwoArgFunction() {
            @Override
            public LuaValue call(LuaValue key, LuaValue value) {
                final String k = key.checkjstring();
                if (k.length() > 64) {
                    throw new LuaError(SealGramI18n.t("PeKeyLong"));
                }
                final SharedPreferences.Editor e = store(p).edit();
                if (value.isnil()) {
                    e.remove(k);
                } else if (value.isboolean()) {
                    e.putString(k, "b:" + value.toboolean());
                } else if (value.type() == LuaValue.TNUMBER) {
                    e.putString(k, "n:" + value.todouble());
                } else if (value.type() == LuaValue.TSTRING) {
                    final String s = value.tojstring();
                    if (s.length() > 4096) {
                        throw new LuaError(SealGramI18n.t("PeValueLong"));
                    }
                    e.putString(k, "s:" + s);
                } else {
                    throw new LuaError(SealGramI18n.t("PeValueType"));
                }
                e.apply();
                return NIL;
            }
        });
        t.set("delete", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue key) {
                store(p).edit().remove(key.checkjstring()).apply();
                return NIL;
            }
        });
        t.set("ghost", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue o) {
                if (!o.istable()) {
                    throw new LuaError(SealGramI18n.t("PeGhostTable"));
                }
                applyGhost(o);
                return NIL;
            }
        });
        t.set("send", new TwoArgFunction() {
            @Override
            public LuaValue call(LuaValue dialog, LuaValue text) {
                if (!p.permissions.contains("send")) {
                    log(p, SealGramI18n.t("PeSendDenied"));
                    return FALSE;
                }
                final long id = parseId(dialog);
                String s = text.checkjstring();
                final long now = SystemClock.uptimeMillis();
                if (now - p.lastSend < SEND_INTERVAL_MS) {
                    log(p, SealGramI18n.t("PeSendSkipped"));
                    return FALSE;
                }
                p.lastSend = now;
                if (s.length() > 4096) {
                    s = s.substring(0, 4096);
                }
                final String body = s;
                AndroidUtilities.runOnUIThread(() -> {
                    suppressOutgoing = true;
                    try {
                        SendMessagesHelper.getInstance(UserConfig.selectedAccount).sendMessage(SendMessagesHelper.SendMessageParams.of(body, id));
                    } finally {
                        suppressOutgoing = false;
                    }
                });
                return TRUE;
            }
        });
        t.set("me", new ZeroArgFunction() {
            @Override
            public LuaValue call() {
                final LuaTable me = new LuaTable();
                final UserConfig cfg = UserConfig.getInstance(UserConfig.selectedAccount);
                me.set("id", idString(cfg.getClientUserId()));
                me.set("name", cfg.getCurrentUser() != null ? UserObject.getUserName(cfg.getCurrentUser()) : "");
                return me;
            }
        });
        t.set("time", new ZeroArgFunction() {
            @Override
            public LuaValue call() {
                return LuaValue.valueOf((double) (System.currentTimeMillis() / 1000L));
            }
        });
        t.set("date", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue ts) {
                final long ms = ts.isnil() ? System.currentTimeMillis() : (long) (ts.checkdouble() * 1000.0);
                return LuaValue.valueOf(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(ms)));
            }
        });
        return t;
    }

    private static void applyGhost(LuaValue o) {
        final int account = UserConfig.selectedAccount;
        final LuaValue enabled = o.get("enabled");
        if (!enabled.isnil() && enabled.toboolean() != SealGhost.enabled(account)) {
            SealGhost.setEnabled(account, enabled.toboolean());
        }
        applyOption(account, o, "read", SealGhost.OPT_READ_MESSAGES);
        applyOption(account, o, "typing", SealGhost.OPT_TYPING);
        applyOption(account, o, "online", SealGhost.OPT_ONLINE);
        applyOption(account, o, "stories", SealGhost.OPT_READ_STORIES);
        applyOption(account, o, "upload", SealGhost.OPT_UPLOAD);
    }

    private static void applyOption(int account, LuaValue o, String key, String option) {
        final LuaValue v = o.get(key);
        if (!v.isnil()) {
            SealGhost.setOption(account, option, !v.toboolean());
        }
    }
}
