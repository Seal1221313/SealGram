/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.chat;

import org.telegram.messenger.SealGramI18n;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ChatActivity;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Exports the whole chat history as text only: no media, no files, no links to files.
 * The archive holds exactly two fixed-name entries, chat.txt and chat.jsonl.
 */
public final class SealChatExport {

    private static final int PAGE = 100;

    private SealChatExport() {
    }

    private static final class Job {
        final int account;
        final long dialogId;
        final String title;
        final File dir;
        final Activity activity;
        AlertDialog progress;
        volatile boolean cancelled;
        int offsetId;
        int chunks;
        int count;
        final HashMap<Long, String> names = new HashMap<>();
        final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);

        Job(int account, long dialogId, String title, File dir, Activity activity) {
            this.account = account;
            this.dialogId = dialogId;
            this.title = title;
            this.dir = dir;
            this.activity = activity;
        }
    }

    public static void start(ChatActivity f) {
        final Activity activity = f.getParentActivity();
        if (activity == null) {
            return;
        }
        final AlertDialog.Builder ab = new AlertDialog.Builder(activity);
        ab.setTitle(SealGramI18n.t("ExTitle"));
        ab.setMessage(SealGramI18n.t("ExMsg"));
        ab.setPositiveButton(SealGramI18n.t("ExDo"), (d, w) -> run(f, activity));
        ab.setNegativeButton(SealGramI18n.t("CommonCancel"), null);
        f.showDialog(ab.create());
    }

    private static void run(ChatActivity f, Activity activity) {
        String title = "chat";
        if (f.getCurrentUser() != null) {
            title = UserObject.getUserName(f.getCurrentUser());
        } else if (f.getCurrentChat() != null && f.getCurrentChat().title != null) {
            title = f.getCurrentChat().title;
        }
        final File dir = new File(ApplicationLoader.applicationContext.getCacheDir(), "sealexport_" + System.currentTimeMillis());
        if (!dir.mkdirs()) {
            return;
        }
        final Job job = new Job(f.getCurrentAccount(), f.getDialogId(), title, dir, activity);
        final AlertDialog.Builder pb = new AlertDialog.Builder(activity);
        pb.setTitle(SealGramI18n.t("ExTitle"));
        pb.setMessage(SealGramI18n.format("ExLoading", 0));
        pb.setNegativeButton(SealGramI18n.t("CommonCancel"), (d, w) -> {
            job.cancelled = true;
            deleteDir(job.dir);
        });
        job.progress = pb.create();
        f.showDialog(job.progress);
        fetch(job);
    }

    private static void fetch(Job job) {
        if (job.cancelled) {
            return;
        }
        final TLRPC.TL_messages_getHistory req = new TLRPC.TL_messages_getHistory();
        req.peer = MessagesController.getInstance(job.account).getInputPeer(job.dialogId);
        req.offset_id = job.offsetId;
        req.limit = PAGE;
        ConnectionsManager.getInstance(job.account).sendRequest(req, (response, error) -> {
            if (job.cancelled) {
                return;
            }
            if (error != null) {
                if (error.code == 420 && error.text != null && error.text.startsWith("FLOOD_WAIT_")) {
                    int sec = 5;
                    try {
                        sec = Integer.parseInt(error.text.substring("FLOOD_WAIT_".length()));
                    } catch (Throwable ignore) {
                    }
                    final int wait = sec;
                    setProgress(job, SealGramI18n.format("ExWait", wait));
                    AndroidUtilities.runOnUIThread(() -> fetch(job), (wait + 1) * 1000L);
                    return;
                }
                fail(job, error.text);
                return;
            }
            if (!(response instanceof TLRPC.messages_Messages)) {
                fail(job, "bad response");
                return;
            }
            final TLRPC.messages_Messages res = (TLRPC.messages_Messages) response;
            for (int i = 0; i < res.users.size(); i++) {
                final TLRPC.User u = res.users.get(i);
                job.names.put(u.id, UserObject.getUserName(u));
            }
            for (int i = 0; i < res.chats.size(); i++) {
                final TLRPC.Chat c = res.chats.get(i);
                job.names.put(-c.id, c.title == null ? "" : c.title);
            }
            if (res.messages.isEmpty()) {
                finish(job);
                return;
            }
            int minId = Integer.MAX_VALUE;
            for (int i = 0; i < res.messages.size(); i++) {
                minId = Math.min(minId, res.messages.get(i).id);
            }
            if (job.offsetId != 0 && minId >= job.offsetId) {
                finish(job);
                return;
            }
            final StringBuilder txt = new StringBuilder();
            final StringBuilder json = new StringBuilder();
            for (int i = res.messages.size() - 1; i >= 0; i--) {
                final TLRPC.Message m = res.messages.get(i);
                if (m instanceof TLRPC.TL_messageEmpty) {
                    continue;
                }
                format(job, m, txt, json);
                job.count++;
            }
            try {
                write(new File(job.dir, String.format(Locale.US, "t_%06d.txt", job.chunks)), txt);
                write(new File(job.dir, String.format(Locale.US, "j_%06d.jsonl", job.chunks)), json);
            } catch (Throwable t) {
                fail(job, "write error");
                return;
            }
            job.chunks++;
            job.offsetId = minId;
            setProgress(job, SealGramI18n.format("ExLoading", job.count));
            fetch(job);
        });
    }

    private static void write(File file, CharSequence data) throws Exception {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(data.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void setProgress(Job job, String text) {
        AndroidUtilities.runOnUIThread(() -> {
            if (job.progress != null && !job.cancelled) {
                job.progress.setMessage(text);
            }
        });
    }

    private static void fail(Job job, String reason) {
        deleteDir(job.dir);
        AndroidUtilities.runOnUIThread(() -> {
            if (job.progress != null) {
                job.progress.dismiss();
            }
            final AlertDialog.Builder ab = new AlertDialog.Builder(job.activity);
            ab.setTitle(SealGramI18n.t("ExFailed"));
            ab.setMessage(reason == null ? SealGramI18n.t("ExError") : reason);
            ab.setPositiveButton("OK", null);
            ab.show();
        });
    }

    private static String clean(String s) {
        if (s == null) {
            return "";
        }
        final StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            final char c = s.charAt(i);
            if (c == '\n' || c == '\t') {
                sb.append(c);
            } else if (Character.isISOControl(c) || (c >= '\u202A' && c <= '\u202E') || (c >= '\u2066' && c <= '\u2069')) {
                continue;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String safeName(String s, int max) {
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length() && sb.length() < max; i++) {
            final char c = s.charAt(i);
            sb.append(Character.isLetterOrDigit(c) || c == '-' || c == '_' || c == '.' || c == ' ' ? c : '_');
        }
        return sb.toString().trim();
    }

    private static String nameOf(Job job, TLRPC.Peer peer) {
        if (peer == null) {
            return null;
        }
        final long id = MessageObject.getPeerId(peer);
        final String known = job.names.get(id);
        if (known != null) {
            return known;
        }
        final MessagesController mc = MessagesController.getInstance(job.account);
        if (id > 0) {
            final TLRPC.User u = mc.getUser(id);
            return u != null ? UserObject.getUserName(u) : null;
        }
        final TLRPC.Chat c = mc.getChat(-id);
        return c != null ? c.title : null;
    }

    private static String sender(Job job, TLRPC.Message m) {
        String name = nameOf(job, m.from_id);
        if (name == null && m.out) {
            final TLRPC.User self = UserConfig.getInstance(job.account).getCurrentUser();
            name = self != null ? UserObject.getUserName(self) : null;
        }
        if (name == null) {
            name = nameOf(job, m.peer_id);
        }
        return clean(name == null || name.isEmpty() ? "?" : name);
    }

    private static String media(TLRPC.MessageMedia media) {
        if (media == null || media instanceof TLRPC.TL_messageMediaEmpty || media instanceof TLRPC.TL_messageMediaWebPage) {
            return "";
        }
        if (media instanceof TLRPC.TL_messageMediaPhoto) {
            return SealGramI18n.t("ExPhoto");
        }
        if (media instanceof TLRPC.TL_messageMediaDocument) {
            final TLRPC.Document doc = media.document;
            if (doc != null) {
                String fileName = null;
                for (int i = 0; i < doc.attributes.size(); i++) {
                    final TLRPC.DocumentAttribute a = doc.attributes.get(i);
                    if (a instanceof TLRPC.TL_documentAttributeAudio) {
                        return ((TLRPC.TL_documentAttributeAudio) a).voice ? SealGramI18n.t("ExVoice") : SealGramI18n.t("ExAudio");
                    } else if (a instanceof TLRPC.TL_documentAttributeSticker) {
                        return SealGramI18n.t("ExSticker");
                    } else if (a instanceof TLRPC.TL_documentAttributeVideo) {
                        return ((TLRPC.TL_documentAttributeVideo) a).round_message ? SealGramI18n.t("ExRound") : SealGramI18n.t("ExVideo");
                    } else if (a instanceof TLRPC.TL_documentAttributeAnimated) {
                        return "[GIF]";
                    } else if (a instanceof TLRPC.TL_documentAttributeFilename) {
                        fileName = ((TLRPC.TL_documentAttributeFilename) a).file_name;
                    }
                }
                if (fileName != null && !fileName.isEmpty()) {
                    return SealGramI18n.format("ExFileNamed", safeName(fileName, 80));
                }
            }
            return SealGramI18n.t("ExFile");
        }
        if (media instanceof TLRPC.TL_messageMediaPoll) {
            return SealGramI18n.t("ExPoll");
        }
        if (media instanceof TLRPC.TL_messageMediaGeo) {
            return SealGramI18n.t("ExGeo");
        }
        if (media instanceof TLRPC.TL_messageMediaContact) {
            return SealGramI18n.t("ExContact");
        }
        return SealGramI18n.t("ExMedia");
    }

    private static void format(Job job, TLRPC.Message m, StringBuilder txt, StringBuilder json) {
        final String who = sender(job, m);
        final String when = job.dateFormat.format(new Date(m.date * 1000L));
        final boolean service = m instanceof TLRPC.TL_messageService;
        final String text = service ? SealGramI18n.t("ExService") : clean(m.message);
        final String media = service ? "" : media(m.media);
        int replyTo = 0;
        if (m.reply_to != null && m.reply_to.reply_to_msg_id != 0) {
            replyTo = m.reply_to.reply_to_msg_id;
        }
        String fwd = null;
        if (m.fwd_from != null) {
            fwd = m.fwd_from.from_name != null ? m.fwd_from.from_name : nameOf(job, m.fwd_from.from_id);
            fwd = clean(fwd == null ? "?" : fwd);
        }
        txt.append('[').append(when).append("] ").append(who).append(" #").append(m.id);
        if (replyTo != 0) {
            txt.append(SealGramI18n.format("ExReplyTo", replyTo));
        }
        if (fwd != null) {
            txt.append(SealGramI18n.format("ExFwd", fwd));
        }
        if (m.edit_date != 0) {
            txt.append(SealGramI18n.t("ExEdited"));
        }
        txt.append('\n');
        if (!text.isEmpty()) {
            txt.append(text).append('\n');
        }
        if (!media.isEmpty()) {
            txt.append(media).append('\n');
        }
        txt.append('\n');
        try {
            final JSONObject o = new JSONObject();
            o.put("id", m.id);
            o.put("date", m.date);
            o.put("from", who);
            o.put("text", text);
            o.put("media", media);
            o.put("reply_to", replyTo);
            o.put("forwarded_from", fwd == null ? "" : fwd);
            o.put("edited", m.edit_date != 0);
            json.append(o.toString()).append('\n');
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }

    private static void finish(Job job) {
        Utilities.globalQueue.postRunnable(() -> {
            if (job.cancelled) {
                return;
            }
            String savedAs = null;
            Uri savedUri = null;
            try {
                final Context ctx = ApplicationLoader.applicationContext;
                final String stamp = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date());
                final String fileName = "SealGram_" + safeName(job.title, 40) + "_" + stamp + ".zip";
                OutputStream raw;
                if (Build.VERSION.SDK_INT >= 29) {
                    final ContentResolver resolver = ctx.getContentResolver();
                    final ContentValues cv = new ContentValues();
                    cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                    cv.put(MediaStore.MediaColumns.MIME_TYPE, "application/zip");
                    cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/SealGram");
                    savedUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                    if (savedUri == null) {
                        throw new IllegalStateException("MediaStore insert failed");
                    }
                    raw = resolver.openOutputStream(savedUri);
                    savedAs = SealGramI18n.t("ExDownloads") + fileName;
                } else {
                    final File out = new File(ctx.getExternalFilesDir(null), "exports");
                    out.mkdirs();
                    final File zip = new File(out, fileName);
                    raw = new FileOutputStream(zip);
                    savedAs = zip.getAbsolutePath();
                }
                try (ZipOutputStream zip = new ZipOutputStream(raw)) {
                    final String header = SealGramI18n.format("ExHeader", clean(job.title), job.dateFormat.format(new Date()), job.count);
                    zip.putNextEntry(new ZipEntry("chat.txt"));
                    zip.write(header.getBytes(StandardCharsets.UTF_8));
                    copyChunks(job, zip, "t_%06d.txt");
                    zip.closeEntry();
                    zip.putNextEntry(new ZipEntry("chat.jsonl"));
                    copyChunks(job, zip, "j_%06d.jsonl");
                    zip.closeEntry();
                }
            } catch (Throwable t) {
                FileLog.e(t);
                fail(job, SealGramI18n.t("ExZipFail"));
                return;
            }
            deleteDir(job.dir);
            final String where = savedAs;
            final Uri uri = savedUri;
            AndroidUtilities.runOnUIThread(() -> {
                if (job.progress != null) {
                    job.progress.dismiss();
                }
                final AlertDialog.Builder ab = new AlertDialog.Builder(job.activity);
                ab.setTitle(SealGramI18n.t("ExDone"));
                ab.setMessage(SealGramI18n.format("ExCount", job.count, where));
                if (uri != null) {
                    ab.setPositiveButton(SealGramI18n.t("ExShare"), (d, w) -> {
                        final Intent i = new Intent(Intent.ACTION_SEND);
                        i.setType("application/zip");
                        i.putExtra(Intent.EXTRA_STREAM, uri);
                        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        job.activity.startActivity(Intent.createChooser(i, SealGramI18n.t("ExShare")));
                    });
                    ab.setNegativeButton(SealGramI18n.t("ExClose"), null);
                } else {
                    ab.setPositiveButton("OK", null);
                }
                ab.show();
            });
        });
    }

    private static void copyChunks(Job job, OutputStream out, String pattern) throws Exception {
        final byte[] buf = new byte[32 * 1024];
        for (int i = job.chunks - 1; i >= 0; i--) {
            final File f = new File(job.dir, String.format(Locale.US, pattern, i));
            try (FileInputStream in = new FileInputStream(f)) {
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
            }
        }
    }

    private static void deleteDir(File dir) {
        final File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                f.delete();
            }
        }
        dir.delete();
    }
}
