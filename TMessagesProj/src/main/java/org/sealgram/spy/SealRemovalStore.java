/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.spy;

import org.telegram.messenger.SealGramI18n;
import android.text.TextUtils;

import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.tgnet.TLRPC;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Archive of messages deleted by the other side.
 *
 * <p>Text is stored in a JSONL file per account. Real media (photos, video
 * frames, documents, voice messages) is copied byte-for-byte into the
 * {@code media} sub-folder before Telegram wipes its own cache, so what is
 * stored is the genuine file with a genuine extension — never a renamed
 * placeholder. Photos opened from the archive are decoded from these files.</p>
 */
public final class SealRemovalStore {

    public static final String FOLDER = "RemovalSealGram";
    private static final int MAX_TEXT = 2000;
    private static final long MAX_BYTES = 4L * 1024 * 1024;
    private static final Object LOCK = new Object();
    private static final ThreadLocal<Boolean> REMOTE = new ThreadLocal<>();

    /** A single archived file may not be larger than this. */
    private static final long MAX_MEDIA_FILE = 32L * 1024 * 1024;
    /** Whole media folder budget. Older files are pruned when it is exceeded. */
    private static final long MAX_MEDIA_TOTAL = 512L * 1024 * 1024;
    private static final long PRUNE_TO = 320L * 1024 * 1024;

    private SealRemovalStore() {
    }

    public static final class Entry {
        public long dialogId;
        public long fromId;
        public int messageId;
        public int date;
        public long removedAt;
        public String kind;
        public String text;
        public File mediaFile;
        public File thumbFile;
        public boolean video;
        public boolean image;
        public String fileName;
        public long mediaSize;
    }

    /** Result of copying one message's media into the archive. */
    public static final class MediaInfo {
        public String path;
        public String thumb;
        public boolean video;
        public boolean image;
        public String name;
        public long size;
    }

    public static void beginRemote() {
        REMOTE.set(Boolean.TRUE);
    }

    public static void endRemote() {
        REMOTE.remove();
    }

    public static boolean isRemote() {
        return Boolean.TRUE.equals(REMOTE.get());
    }

    public static File dir() {
        File dir = new File(ApplicationLoader.getFilesDirFixed(), FOLDER);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static File mediaDir() {
        File dir = new File(dir(), "media");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    private static File file(int account) {
        return new File(dir(), "removal_" + account + ".jsonl");
    }

    public static String kindLabel(TLRPC.Message message) {
        return kindOf(message);
    }

    private static String kindOf(TLRPC.Message message) {
        TLRPC.MessageMedia media = message.media;
        if (media == null || media instanceof TLRPC.TL_messageMediaEmpty) {
            return null;
        }
        if (media instanceof TLRPC.TL_messageMediaPhoto) {
            return "Фото";
        }
        if (media instanceof TLRPC.TL_messageMediaDocument && media.document != null) {
            for (int a = 0; a < media.document.attributes.size(); a++) {
                TLRPC.DocumentAttribute attribute = media.document.attributes.get(a);
                if (attribute instanceof TLRPC.TL_documentAttributeSticker) {
                    return "Стікер";
                } else if (attribute instanceof TLRPC.TL_documentAttributeVideo) {
                    return ((TLRPC.TL_documentAttributeVideo) attribute).round_message ? "Відеоповідомлення" : "Відео";
                } else if (attribute instanceof TLRPC.TL_documentAttributeAudio) {
                    return ((TLRPC.TL_documentAttributeAudio) attribute).voice ? "Голосове" : "Аудіо";
                }
            }
            return "Файл";
        }
        if (media instanceof TLRPC.TL_messageMediaGeo || media instanceof TLRPC.TL_messageMediaVenue || media instanceof TLRPC.TL_messageMediaGeoLive) {
            return "Геолокація";
        }
        if (media instanceof TLRPC.TL_messageMediaContact) {
            return "Контакт";
        }
        if (media instanceof TLRPC.TL_messageMediaPoll) {
            return "Опитування";
        }
        return "Медіа";
    }

    private static String clean(String text) {
        if (text == null) {
            return "";
        }
        if (text.length() > MAX_TEXT) {
            text = text.substring(0, MAX_TEXT);
        }
        StringBuilder out = new StringBuilder(text.length());
        for (int a = 0; a < text.length(); a++) {
            char c = text.charAt(a);
            if (c == '\n' || c >= 0x20 && c != 0x7f) {
                out.append(c);
            }
        }
        return out.toString();
    }

    public static void record(int account, long dialogId, TLRPC.Message message) {
        record(account, dialogId, message, null);
    }

    public static void record(int account, long dialogId, TLRPC.Message message, MediaInfo media) {
        if (message == null || message.action != null || !SealFeatures.keepDeleted()) {
            return;
        }
        write(account, dialogId, message, null, media);
    }

    /** Evidence of an abusive message; stored regardless of the "keep deleted" toggle. */
    public static void recordEvidence(int account, long dialogId, TLRPC.Message message, String tag) {
        if (message == null) {
            return;
        }
        write(account, dialogId, message, tag, null);
    }

    private static void write(int account, long dialogId, TLRPC.Message message, String tag, MediaInfo media) {
        String text = clean(message.message);
        String kind = tag != null ? tag : kindOf(message);
        if (text.isEmpty() && kind == null) {
            return;
        }
        try {
            JSONObject o = new JSONObject();
            o.put("d", dialogId);
            o.put("i", message.id);
            o.put("f", message.from_id != null ? org.telegram.messenger.MessageObject.getPeerId(message.from_id) : dialogId);
            o.put("t", message.date);
            o.put("x", System.currentTimeMillis() / 1000L);
            if (kind != null) {
                o.put("k", kind);
            }
            o.put("m", text);
            if (media != null && media.path != null) {
                o.put("p", media.path);
                if (media.thumb != null && !media.thumb.equals(media.path)) {
                    o.put("q", media.thumb);
                }
                if (media.video) {
                    o.put("v", 1);
                }
                if (media.image) {
                    o.put("im", 1);
                }
                if (media.name != null) {
                    o.put("n", media.name);
                }
                if (media.size > 0) {
                    o.put("s", media.size);
                }
            }
            byte[] line = (o.toString() + "\n").getBytes(StandardCharsets.UTF_8);
            synchronized (LOCK) {
                File f = file(account);
                try (FileOutputStream out = new FileOutputStream(f, true)) {
                    out.write(line);
                }
                if (f.length() > MAX_BYTES) {
                    trim(f);
                }
            }
        } catch (Throwable ignore) {
        }
    }

    private static void trim(File f) {
        ArrayList<String> lines = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String l;
            while ((l = r.readLine()) != null) {
                lines.add(l);
            }
        } catch (Throwable ignore) {
            return;
        }
        int from = lines.size() / 2;
        try (FileOutputStream out = new FileOutputStream(f, false)) {
            for (int a = from; a < lines.size(); a++) {
                out.write((lines.get(a) + "\n").getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignore) {
        }
    }

    /** Newest first. */
    public static ArrayList<Entry> read(int account, int limit) {
        ArrayList<Entry> list = new ArrayList<>();
        synchronized (LOCK) {
            File f = file(account);
            if (!f.exists()) {
                return list;
            }
            ArrayList<String> lines = new ArrayList<>();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
                String l;
                while ((l = r.readLine()) != null) {
                    lines.add(l);
                }
            } catch (Throwable ignore) {
            }
            for (int a = lines.size() - 1; a >= 0 && list.size() < limit; a--) {
                try {
                    JSONObject o = new JSONObject(lines.get(a));
                    Entry e = new Entry();
                    e.dialogId = o.optLong("d");
                    e.fromId = o.optLong("f");
                    e.messageId = o.optInt("i");
                    e.date = o.optInt("t");
                    e.removedAt = o.optLong("x");
                    e.kind = o.has("k") ? o.optString("k") : null;
                    e.text = o.optString("m");
                    e.video = o.optInt("v") == 1;
                    e.image = o.optInt("im") == 1;
                    e.fileName = o.has("n") ? o.optString("n") : null;
                    e.mediaSize = o.optLong("s");
                    e.mediaFile = resolve(o.optString("p", null));
                    e.thumbFile = resolve(o.optString("q", null));
                    if (e.thumbFile == null) {
                        e.thumbFile = e.mediaFile;
                    }
                    list.add(e);
                } catch (Throwable ignore) {
                }
            }
        }
        return list;
    }

    private static File resolve(String name) {
        if (TextUtils.isEmpty(name)) {
            return null;
        }
        File f = new File(mediaDir(), name);
        return f.isFile() && f.length() > 0 ? f : null;
    }


    // ---- real media archive ----

    private static final ConcurrentHashMap<String, File> MEDIA_BY_ATTACH = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, File> MEDIA_PHOTO = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, File> MEDIA_DOC = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, File> MEDIA_DOC_THUMB = new ConcurrentHashMap<>();
    private static volatile boolean mediaIndexed;
    private static long mediaTotal;

    /**
     * Copies the media of {@code message} into our own folder while Telegram's
     * cache still exists. Returns null when there is nothing to copy or the
     * media toggle is off.
     */
    public static MediaInfo archiveMedia(int account, TLRPC.Message message) {
        if (message == null || !SealFeatures.keepDeleted() || !SealFeatures.keepMedia()) {
            return null;
        }
        try {
            // Self-destructing media is encrypted in cache; bytes there would not be
            // a valid photo, so it keeps the old placeholder behaviour.
            if (message.media != null && message.media.ttl_seconds != 0) {
                return null;
            }
            TLRPC.Photo photo = MessageObject.getPhoto(message);
            if (photo != null && photo.sizes != null) {
                return archivePhoto(account, photo);
            }
            TLRPC.Document document = MessageObject.getDocument(message);
            if (document != null) {
                return archiveDocument(account, document);
            }
        } catch (Throwable ignore) {
        }
        return null;
    }

    private static MediaInfo archivePhoto(int account, TLRPC.Photo photo) {
        ensureMediaIndex();
        File best = null;
        int bestSide = -1;
        File thumb = null;
        int thumbSide = Integer.MAX_VALUE;
        for (int a = 0; a < photo.sizes.size(); a++) {
            TLRPC.PhotoSize size = photo.sizes.get(a);
            if (!copyablePhotoSize(size)) {
                continue;
            }
            String attach = FileLoader.getAttachFileName(size);
            if (TextUtils.isEmpty(attach)) {
                continue;
            }
            File src = sourcePhotoSize(account, size);
            if (src == null) {
                continue;
            }
            reserveSpace(src.length());
            String name = "a" + account + "_p" + photo.id + "_" + attach;
            File dst = reuseOrCopy(src, name);
            if (dst == null) {
                continue;
            }
            MEDIA_BY_ATTACH.put(attach, dst);
            if (photo.id != 0) {
                File known = MEDIA_PHOTO.get(photo.id);
                if (known == null || dst.length() > known.length()) {
                    MEDIA_PHOTO.put(photo.id, dst);
                }
            }
            int side = Math.max(size.w, size.h);
            if (side > bestSide) {
                bestSide = side;
                best = dst;
            }
            if (side < thumbSide) {
                thumbSide = side;
                thumb = dst;
            }
        }
        if (best == null) {
            return null;
        }
        MediaInfo info = new MediaInfo();
        info.path = best.getName();
        info.thumb = (thumb != null ? thumb : best).getName();
        info.size = best.length();
        info.image = true;
        return info;
    }

    private static MediaInfo archiveDocument(int account, TLRPC.Document document) {
        ensureMediaIndex();
        boolean image = isImageDocument(document);
        boolean video = MessageObject.isVideoDocument(document)
                || MessageObject.isRoundVideoDocument(document)
                || MessageObject.isGifDocument(document);
        boolean voice = MessageObject.isVoiceDocument(document);
        File main = null;
        String mainAttach = FileLoader.getAttachFileName(document);
        if (!TextUtils.isEmpty(mainAttach)) {
            File src = sourceDocument(account, document);
            if (src != null) {
                reserveSpace(src.length());
                String name = "a" + account + "_d" + document.id + "_" + mainAttach;
                main = reuseOrCopy(src, name);
                if (main != null) {
                    MEDIA_BY_ATTACH.put(mainAttach, main);
                    if (document.id != 0) {
                        MEDIA_DOC.put(document.id, main);
                    }
                }
            }
        }
        File thumb = null;
        int thumbSide = Integer.MAX_VALUE;
        if (document.thumbs != null) {
            for (int a = 0; a < document.thumbs.size(); a++) {
                TLRPC.PhotoSize size = document.thumbs.get(a);
                if (!copyablePhotoSize(size)) {
                    continue;
                }
                String attach = FileLoader.getAttachFileName(size);
                if (TextUtils.isEmpty(attach)) {
                    continue;
                }
                File src = sourcePhotoSize(account, size);
                if (src == null) {
                    continue;
                }
                reserveSpace(src.length());
                String name = "a" + account + "_t" + document.id + "_" + attach;
                File dst = reuseOrCopy(src, name);
                if (dst == null) {
                    continue;
                }
                MEDIA_BY_ATTACH.put(attach, dst);
                if (document.id != 0) {
                    File known = MEDIA_DOC_THUMB.get(document.id);
                    if (known == null || dst.length() > known.length()) {
                        MEDIA_DOC_THUMB.put(document.id, dst);
                    }
                }
                int side = Math.max(size.w, size.h);
                if (side < thumbSide) {
                    thumbSide = side;
                    thumb = dst;
                }
            }
        }
        File best = main != null ? main : thumb;
        if (best == null) {
            return null;
        }
        MediaInfo info = new MediaInfo();
        info.path = best.getName();
        info.thumb = (main != null && thumb == null ? main : (thumb != null ? thumb : main)).getName();
        info.size = best.length();
        info.image = image || main == null;
        info.video = video && main != null;
        info.name = documentFileName(document);
        if (voice) {
            info.image = false;
        }
        return info;
    }

    private static boolean copyablePhotoSize(TLRPC.PhotoSize size) {
        return size != null
                && !(size instanceof TLRPC.TL_photoStrippedSize)
                && !(size instanceof TLRPC.TL_photoPathSize)
                && !(size instanceof TLRPC.TL_photoSizeEmpty)
                && size.size > 0;
    }

    private static File sourcePhotoSize(int account, TLRPC.PhotoSize size) {
        try {
            File src = FileLoader.getInstance(account).getPathToAttach(size, false);
            if (src == null || !src.isFile() || src.length() == 0) {
                src = FileLoader.getInstance(account).getPathToAttach(size, true);
            }
            if (src == null || !src.isFile() || src.length() == 0 || src.length() > MAX_MEDIA_FILE) {
                return null;
            }
            return src;
        } catch (Throwable ignore) {
            return null;
        }
    }

    private static File sourceDocument(int account, TLRPC.Document document) {
        try {
            File src = FileLoader.getInstance(account).getPathToAttach(document, false);
            if (src == null || !src.isFile() || src.length() == 0) {
                src = FileLoader.getInstance(account).getPathToAttach(document, true);
            }
            if (src == null || !src.isFile() || src.length() == 0 || src.length() > MAX_MEDIA_FILE) {
                return null;
            }
            return src;
        } catch (Throwable ignore) {
            return null;
        }
    }

    private static boolean isImageDocument(TLRPC.Document document) {
        String mime = document.mime_type == null ? "" : document.mime_type;
        return mime.startsWith("image/") || MessageObject.isStickerDocument(document);
    }

    private static String documentFileName(TLRPC.Document document) {
        try {
            String name = FileLoader.getDocumentFileName(document);
            if (!TextUtils.isEmpty(name)) {
                return name;
            }
        } catch (Throwable ignore) {
        }
        return null;
    }

    private static File reuseOrCopy(File src, String name) {
        File dst = new File(mediaDir(), name);
        if (dst.isFile() && dst.length() == src.length() && dst.length() > 0) {
            return dst;
        }
        copy(src, dst);
        return dst.isFile() && dst.length() > 0 ? dst : null;
    }

    private static void copy(File src, File dst) {
        File tmp = new File(dst.getAbsolutePath() + ".tmp");
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(tmp, false)) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
        } catch (Throwable ignore) {
            tmp.delete();
            return;
        }
        if (dst.exists()) {
            dst.delete();
        }
        if (!tmp.renameTo(dst)) {
            tmp.delete();
            return;
        }
        try {
            dst.setLastModified(System.currentTimeMillis());
        } catch (Throwable ignore) {
        }
        mediaTotal += dst.length();
    }

    private static void reserveSpace(long incoming) {
        if (incoming <= 0 || incoming > MAX_MEDIA_FILE) {
            return;
        }
        if (mediaTotal + incoming <= MAX_MEDIA_TOTAL) {
            return;
        }
        File[] files = mediaDir().listFiles();
        if (files == null) {
            return;
        }
        Arrays.sort(files, (a, b) -> Long.compare(a.lastModified(), b.lastModified()));
        long total = mediaTotal;
        for (File f : files) {
            if (total + incoming <= PRUNE_TO) {
                break;
            }
            long len = f.length();
            if (f.delete()) {
                total -= len;
            }
        }
        mediaTotal = Math.max(0, total);
        reindexMedia();
    }

    private static void reindexMedia() {
        MEDIA_BY_ATTACH.clear();
        MEDIA_PHOTO.clear();
        MEDIA_DOC.clear();
        MEDIA_DOC_THUMB.clear();
        mediaIndexed = false;
        ensureMediaIndex();
    }

    private static void ensureMediaIndex() {
        if (mediaIndexed) {
            return;
        }
        synchronized (LOCK) {
            if (mediaIndexed) {
                return;
            }
            MEDIA_BY_ATTACH.clear();
            MEDIA_PHOTO.clear();
            MEDIA_DOC.clear();
            MEDIA_DOC_THUMB.clear();
            long total = 0;
            File[] files = mediaDir().listFiles();
            if (files != null) {
                for (File f : files) {
                    if (!f.isFile() || f.length() <= 0) {
                        continue;
                    }
                    total += f.length();
                    indexMediaFile(f);
                }
            }
            mediaTotal = total;
            mediaIndexed = true;
        }
    }

    /** File names look like {@code a<account>_p<photoId>_<attach>} or {@code a<account>_d<docId>_<attach>}. */
    private static void indexMediaFile(File f) {
        String name = f.getName();
        if (name == null || name.length() < 6 || name.charAt(0) != 'a') {
            return;
        }
        int first = name.indexOf('_');
        if (first <= 1 || first + 3 >= name.length()) {
            return;
        }
        char kind = name.charAt(first + 1);
        int second = name.indexOf('_', first + 2);
        if (second < 0 || second + 1 >= name.length()) {
            return;
        }
        long id;
        try {
            id = Long.parseLong(name.substring(first + 2, second));
        } catch (Throwable ignore) {
            return;
        }
        String attach = name.substring(second + 1);
        if (TextUtils.isEmpty(attach)) {
            return;
        }
        if (kind == 'p') {
            MEDIA_BY_ATTACH.put(attach, f);
            if (id != 0) {
                File known = MEDIA_PHOTO.get(id);
                if (known == null || f.length() > known.length()) {
                    MEDIA_PHOTO.put(id, f);
                }
            }
        } else if (kind == 'd') {
            MEDIA_BY_ATTACH.put(attach, f);
            if (id != 0) {
                MEDIA_DOC.put(id, f);
            }
        } else if (kind == 't') {
            MEDIA_BY_ATTACH.put(attach, f);
            if (id != 0) {
                File known = MEDIA_DOC_THUMB.get(id);
                if (known == null || f.length() > known.length()) {
                    MEDIA_DOC_THUMB.put(id, f);
                }
            }
        } else {
            MEDIA_BY_ATTACH.put(attach, f);
        }
    }

    private static boolean alive(File f) {
        return f != null && f.isFile() && f.length() > 0;
    }

    /** True when at least one byte of this message's media is in our archive. */
    public static boolean hasArchivedMedia(int account, TLRPC.Message message) {
        try {
            ensureMediaIndex();
            TLRPC.Photo photo = MessageObject.getPhoto(message);
            if (photo != null) {
                if (photo.id != 0 && alive(MEDIA_PHOTO.get(photo.id))) {
                    return true;
                }
                if (photo.sizes != null) {
                    for (int a = 0; a < photo.sizes.size(); a++) {
                        TLRPC.PhotoSize size = photo.sizes.get(a);
                        if (copyablePhotoSize(size) && alive(MEDIA_BY_ATTACH.get(FileLoader.getAttachFileName(size)))) {
                            return true;
                        }
                    }
                }
                return false;
            }
            TLRPC.Document document = MessageObject.getDocument(message);
            // Only image documents render reliably from a local file in the chat.
            // Videos/audio/files are still archived and can be opened from the
            // deleted-messages screen, but their bubble keeps the text placeholder:
            // the built-in player would otherwise try to stream a file the server
            // has already erased.
            if (document != null && isImageDocument(document)) {
                if (document.id != 0 && alive(MEDIA_DOC.get(document.id))) {
                    return true;
                }
                if (alive(MEDIA_BY_ATTACH.get(FileLoader.getAttachFileName(document)))) {
                    return true;
                }
                if (document.thumbs != null) {
                    for (int a = 0; a < document.thumbs.size(); a++) {
                        TLRPC.PhotoSize size = document.thumbs.get(a);
                        if (copyablePhotoSize(size) && alive(MEDIA_BY_ATTACH.get(FileLoader.getAttachFileName(size)))) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignore) {
        }
        return false;
    }

    /** Local file for a photo size (used by ImageLocation so photos decode from the archive). */
    public static String archivedPathForPhoto(TLRPC.PhotoSize size, TLRPC.Photo photo) {
        try {
            ensureMediaIndex();
            File found = null;
            String attach = FileLoader.getAttachFileName(size);
            if (!TextUtils.isEmpty(attach)) {
                found = MEDIA_BY_ATTACH.get(attach);
            }
            if (!alive(found) && photo != null && photo.id != 0) {
                found = MEDIA_PHOTO.get(photo.id);
            }
            return alive(found) ? found.getAbsolutePath() : null;
        } catch (Throwable ignore) {
            return null;
        }
    }

    /** Local file for a document thumbnail (video frame, sticker, image sent as a file). */
    public static String archivedPathForDocumentThumb(TLRPC.PhotoSize size, TLRPC.Document document) {
        try {
            ensureMediaIndex();
            File found = null;
            String attach = FileLoader.getAttachFileName(size);
            if (!TextUtils.isEmpty(attach)) {
                found = MEDIA_BY_ATTACH.get(attach);
            }
            if (!alive(found) && document != null && document.id != 0) {
                found = MEDIA_DOC_THUMB.get(document.id);
                if (!alive(found) && isImageDocument(document)) {
                    found = MEDIA_DOC.get(document.id);
                }
            }
            return alive(found) ? found.getAbsolutePath() : null;
        } catch (Throwable ignore) {
            return null;
        }
    }

    /**
     * Local image file for a photo sent as a document ("send without compression").
     * Videos and audio are intentionally excluded: handing their bytes to the image
     * decoder would only produce a broken picture.
     */
    public static String archivedImagePathForDocument(TLRPC.Document document) {
        if (document == null || !isImageDocument(document)) {
            return null;
        }
        return archivedPathForDocument(document);
    }

    /** Local file for the document itself (image file, video, voice). */
    public static String archivedPathForDocument(TLRPC.Document document) {
        try {
            ensureMediaIndex();
            File found = null;
            String attach = FileLoader.getAttachFileName(document);
            if (!TextUtils.isEmpty(attach)) {
                found = MEDIA_BY_ATTACH.get(attach);
            }
            if (!alive(found) && document != null && document.id != 0) {
                found = MEDIA_DOC.get(document.id);
            }
            return alive(found) ? found.getAbsolutePath() : null;
        } catch (Throwable ignore) {
            return null;
        }
    }

    public static int mediaCount() {
        File[] files = mediaDir().listFiles();
        if (files == null) {
            return 0;
        }
        int n = 0;
        for (File f : files) {
            if (f.isFile() && f.length() > 0) {
                n++;
            }
        }
        return n;
    }


    // ---- messages kept in the chat (shown faded with a trash mark) ----

    private static final HashMap<Integer, HashSet<String>> RETAINED = new HashMap<>();
    private static final int MAX_RETAINED = 20000;

    private static File retainedFile(int account) {
        return new File(dir(), "retained_" + account + ".txt");
    }

    private static HashSet<String> retainedSet(int account) {
        HashSet<String> set = RETAINED.get(account);
        if (set == null) {
            set = new HashSet<>();
            File f = retainedFile(account);
            if (f.exists()) {
                try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
                    String l;
                    while ((l = r.readLine()) != null) {
                        if (!l.isEmpty()) {
                            set.add(l);
                        }
                    }
                } catch (Throwable ignore) {
                }
            }
            RETAINED.put(account, set);
        }
        return set;
    }

    /** dialogKey: 0 for ordinary chats (message ids are global there), -channelId for channels. */
    public static boolean isRetained(int account, long dialogKey, int messageId) {
        synchronized (LOCK) {
            HashSet<String> set = retainedSet(account);
            return !set.isEmpty() && set.contains(dialogKey + ":" + messageId);
        }
    }

    /**
     * The peer deleted these messages: keep them in the chat (shown faded), archive their text
     * and wipe every local file belonging to them.
     */
    public static void retain(int account, long dialogKey, ArrayList<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        synchronized (LOCK) {
            HashSet<String> set = retainedSet(account);
            if (set.size() > MAX_RETAINED) {
                set.clear();
                retainedFile(account).delete();
            }
            try (FileOutputStream out = new FileOutputStream(retainedFile(account), true)) {
                for (int a = 0; a < ids.size(); a++) {
                    String key = dialogKey + ":" + ids.get(a);
                    if (set.add(key)) {
                        out.write((key + "\n").getBytes(StandardCharsets.UTF_8));
                    }
                }
            } catch (Throwable ignore) {
            }
        }
        final ArrayList<Integer> copy = new ArrayList<>(ids);
        MessagesStorage storage = MessagesStorage.getInstance(account);
        storage.getStorageQueue().postRunnable(() -> storage.sealSnapshotAndPurge(dialogKey, copy));
    }

    /** Really deletes every retained message (and its keys) for all accounts. */
    private static void purgeRetained() {
        for (int account = 0; account < UserConfig_MAX; account++) {
            HashSet<String> set;
            synchronized (LOCK) {
                set = new HashSet<>(retainedSet(account));
                RETAINED.remove(account);
            }
            if (set.isEmpty()) {
                continue;
            }
            HashMap<Long, ArrayList<Integer>> byDialog = new HashMap<>();
            for (String key : set) {
                int c = key.indexOf(':');
                if (c <= 0) {
                    continue;
                }
                try {
                    long d = Long.parseLong(key.substring(0, c));
                    int id = Integer.parseInt(key.substring(c + 1));
                    ArrayList<Integer> list = byDialog.get(d);
                    if (list == null) {
                        byDialog.put(d, list = new ArrayList<>());
                    }
                    list.add(id);
                } catch (Throwable ignore) {
                }
            }
            final int acc = account;
            MessagesStorage storage = MessagesStorage.getInstance(acc);
            for (java.util.Map.Entry<Long, ArrayList<Integer>> e : byDialog.entrySet()) {
                final long key = e.getKey();
                final ArrayList<Integer> ids = e.getValue();
                final long channelId = key < 0 ? -key : 0;
                storage.getStorageQueue().postRunnable(() -> {
                    ArrayList<Long> dialogIds = storage.markMessagesAsDeleted(key, ids, false, true, 0, 0);
                    storage.updateDialogsWithDeletedMessages(key, channelId, ids, dialogIds);
                    AndroidUtilities.runOnUIThread(() -> NotificationCenter.getInstance(acc).postNotificationName(NotificationCenter.messagesDeleted, ids, channelId, false));
                });
            }
        }
    }

    private static final int UserConfig_MAX = org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT;

    public static long sizeBytes() {
        long total = 0;
        File[] files = dir().listFiles();
        if (files != null) {
            for (File f : files) {
                total += sizeOf(f);
            }
        }
        return total;
    }

    private static long sizeOf(File f) {
        if (f == null) {
            return 0;
        }
        if (f.isFile()) {
            return f.length();
        }
        long total = 0;
        File[] children = f.listFiles();
        if (children != null) {
            for (File child : children) {
                total += sizeOf(child);
            }
        }
        return total;
    }

    public static int count(int account) {
        int n = 0;
        synchronized (LOCK) {
            File f = file(account);
            if (!f.exists()) {
                return 0;
            }
            try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
                while (r.readLine() != null) {
                    n++;
                }
            } catch (Throwable ignore) {
            }
        }
        return n;
    }

    public static void clearAll() {
        purgeRetained();
        synchronized (LOCK) {
            MEDIA_BY_ATTACH.clear();
            MEDIA_PHOTO.clear();
            MEDIA_DOC.clear();
            MEDIA_DOC_THUMB.clear();
            mediaIndexed = false;
            mediaTotal = 0;
            deleteRecursive(mediaDir());
            File[] files = dir().listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.isFile()) {
                        f.delete();
                    }
                }
            }
        }
    }

    private static void deleteRecursive(File f) {
        if (f == null) {
            return;
        }
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursive(child);
                }
            }
        }
        f.delete();
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " " + SealGramI18n.t("UnitB");
        }
        if (bytes < 1024 * 1024) {
            return String.format(java.util.Locale.US, "%.1f ", bytes / 1024.0) + SealGramI18n.t("UnitKB");
        }
        return String.format(java.util.Locale.US, "%.1f ", bytes / 1024.0 / 1024.0) + SealGramI18n.t("UnitMb");
    }
}
