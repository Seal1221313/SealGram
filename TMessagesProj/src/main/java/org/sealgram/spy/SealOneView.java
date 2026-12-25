/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.spy;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.MessageObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.LaunchActivity;

import java.io.File;
import java.util.HashSet;

/**
 * One-view media helpers. Media that is already in the local cache is shown as
 * regular media (no blur, no fire icon). If it is not cached yet, a background
 * download is started; the chat is refreshed as soon as the file is ready.
 * Failed downloads never leave the bubble in a loading state: the preview
 * simply stays blurred and the viewer can still download the file on demand.
 */
public final class SealOneView {

    private static final HashSet<String> PENDING = new HashSet<>();
    private static final HashSet<String> CACHED = new HashSet<>();
    private static final HashSet<String> COPYING = new HashSet<>();

    private SealOneView() {
    }

    private static String key(MessageObject messageObject) {
        return messageObject.currentAccount + ":" + messageObject.getDialogId() + ":" + messageObject.getId();
    }

    public static boolean isOneView(MessageObject messageObject) {
        return messageObject != null
                && messageObject.messageOwner != null
                && MessageObject.isSecretMedia(messageObject.messageOwner);
    }

    public static boolean isCached(MessageObject messageObject) {
        try {
            if (messageObject == null || messageObject.messageOwner == null) {
                return false;
            }
            final String key = key(messageObject);
            synchronized (CACHED) {
                if (CACHED.contains(key)) {
                    return true;
                }
            }
            final int account = messageObject.currentAccount;
            TLRPC.Document document = messageObject.getDocument();
            if (document != null) {
                if (FileLoader.getInstance(account).isLoadingFile(FileLoader.getAttachFileName(document))) {
                    return false;
                }
            } else {
                TLRPC.PhotoSize size = getBestPhotoSize(getPhoto(messageObject));
                if (size != null && size.location != null) {
                    if (FileLoader.getInstance(account).isLoadingFile(FileLoader.getAttachFileName(size.location, null))) {
                        return false;
                    }
                }
            }
            if (findPlainFile(messageObject) == null) {
                return false;
            }
            synchronized (CACHED) {
                CACHED.add(key);
            }
            ensureCacheCopy(messageObject);
            return true;
        } catch (Throwable ignore) {
            return false;
        }
    }

    /**
     * For TTL media {@link FileLoader#getPathToMessage} forces the cache
     * directory, but the actual download may be stored in the images/videos
     * directory (cache type 0). Check every path the loader can use, otherwise
     * incoming view-once media never becomes "cached".
     */
    private static File findPlainFile(MessageObject messageObject) {
        try {
            final int account = messageObject.currentAccount;
            FileLoader loader = FileLoader.getInstance(account);
            TLRPC.Document document = messageObject.getDocument();
            if (document != null) {
                File file = loader.getPathToAttach(document, false);
                if (valid(file)) {
                    return file;
                }
                file = loader.getPathToAttach(document, true);
                if (valid(file)) {
                    return file;
                }
                if (!android.text.TextUtils.isEmpty(messageObject.messageOwner.attachPath)) {
                    file = new File(messageObject.messageOwner.attachPath);
                    if (valid(file)) {
                        return file;
                    }
                }
            } else {
                TLRPC.PhotoSize size = getBestPhotoSize(getPhoto(messageObject));
                if (size != null && size.location != null) {
                    File file = loader.getPathToAttach(size, false);
                    if (valid(file)) {
                        return file;
                    }
                    file = loader.getPathToAttach(size, true);
                    if (valid(file)) {
                        return file;
                    }
                }
            }
            File file = loader.getPathToMessage(messageObject.messageOwner);
            if (valid(file)) {
                return file;
            }
        } catch (Throwable ignore) {
        }
        return null;
    }

    private static boolean valid(File file) {
        return file != null && file.getAbsolutePath().length() > 0 && file.exists() && file.length() > 0;
    }

    /**
     * PhotoViewer and "save to gallery" look for the file at
     * {@link FileLoader#getPathToMessage}. For TTL media that is the cache
     * directory; our background download may have landed in the images/videos
     * directory. Copy it there once so viewing, sharing and saving work.
     */
    private static void ensureCacheCopy(final MessageObject messageObject) {
        try {
            final File source = findPlainFile(messageObject);
            if (source == null) {
                return;
            }
            final FileLoader loader = FileLoader.getInstance(messageObject.currentAccount);
            final File target = loader.getPathToMessage(messageObject.messageOwner);
            if (target == null) {
                return;
            }
            final String sourcePath = source.getAbsolutePath();
            final String targetPath = target.getAbsolutePath();
            if (sourcePath.length() == 0 || targetPath.length() == 0 || sourcePath.equals(targetPath)) {
                return;
            }
            if (target.exists() && target.length() == source.length()) {
                return;
            }
            final String key = key(messageObject);
            synchronized (COPYING) {
                if (!COPYING.add(key)) {
                    return;
                }
            }
            org.telegram.messenger.Utilities.globalQueue.postRunnable(() -> {
                try {
                    File parent = target.getParentFile();
                    if (parent != null && !parent.exists()) {
                        parent.mkdirs();
                    }
                    java.io.FileInputStream in = new java.io.FileInputStream(source);
                    java.io.FileOutputStream out = new java.io.FileOutputStream(target);
                    byte[] buffer = new byte[64 * 1024];
                    int read;
                    while ((read = in.read(buffer)) > 0) {
                        out.write(buffer, 0, read);
                    }
                    in.close();
                    out.close();
                    AndroidUtilities.runOnUIThread(() -> {
                        synchronized (COPYING) {
                            COPYING.remove(key);
                        }
                        refreshChat(messageObject);
                    });
                } catch (Throwable ignore) {
                    synchronized (COPYING) {
                        COPYING.remove(key);
                    }
                }
            });
        } catch (Throwable ignore) {
        }
    }

    public static void prefetch(final MessageObject messageObject) {
        if (!SealFeatures.oneViewUnlimited() || !isOneView(messageObject)) {
            return;
        }
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
            return;
        }
        if (isCached(messageObject)) {
            return;
        }
        final String key = key(messageObject);
        synchronized (PENDING) {
            if (PENDING.contains(key)) {
                return;
            }
            PENDING.add(key);
        }
        if (!download(messageObject)) {
            synchronized (PENDING) {
                PENDING.remove(key);
            }
            return;
        }
        poll(messageObject, key, System.currentTimeMillis());
    }

    private static boolean download(MessageObject messageObject) {
        try {
            final int account = messageObject.currentAccount;
            TLRPC.MessageMedia media = messageObject.messageOwner.media;
            if (media == null) {
                return false;
            }
            if (media instanceof TLRPC.TL_messageMediaPhoto) {
                TLRPC.Photo photo = getPhoto(messageObject);
                TLRPC.PhotoSize size = getBestPhotoSize(photo);
                if (size == null) {
                    return false;
                }
                ImageLocation location = ImageLocation.getForPhoto(size, photo);
                if (location == null) {
                    return false;
                }
                final int cacheType = messageObject.shouldEncryptPhotoOrVideo() ? 2 : 0;
                FileLoader.getInstance(account).loadFile(location, messageObject, null, FileLoader.PRIORITY_NORMAL, cacheType);
                return true;
            } else if (media instanceof TLRPC.TL_messageMediaDocument && media.document != null) {
                final int cacheType = messageObject.shouldEncryptPhotoOrVideo() ? 2 : 0;
                FileLoader.getInstance(account).loadFile(media.document, messageObject, FileLoader.PRIORITY_NORMAL, cacheType);
                return true;
            }
        } catch (Throwable ignore) {
        }
        return false;
    }

    private static void poll(final MessageObject messageObject, final String key, final long started) {
        AndroidUtilities.runOnUIThread(() -> {
            if (isCached(messageObject)) {
                synchronized (PENDING) {
                    PENDING.remove(key);
                }
                refreshChat(messageObject);
            } else if (System.currentTimeMillis() - started > 60_000) {
                synchronized (PENDING) {
                    PENDING.remove(key);
                }
            } else {
                poll(messageObject, key, started);
            }
        }, 700);
    }

    private static void refreshChat(MessageObject messageObject) {
        try {
            LaunchActivity launchActivity = LaunchActivity.instance;
            if (launchActivity == null) {
                return;
            }
            if (refreshChatInLayout(launchActivity.actionBarLayout, messageObject)) {
                return;
            }
            refreshChatInLayout(launchActivity.rightActionBarLayout, messageObject);
        } catch (Throwable ignore) {
        }
    }

    private static boolean refreshChatInLayout(org.telegram.ui.ActionBar.ActionBarLayout layout, MessageObject messageObject) {
        if (layout == null) {
            return false;
        }
        for (BaseFragment fragment : layout.getFragmentStack()) {
            if (fragment instanceof ChatActivity) {
                ChatActivity chatActivity = (ChatActivity) fragment;
                if (chatActivity.getDialogId() == messageObject.getDialogId()) {
                    chatActivity.updateVisibleRows();
                    return true;
                }
            }
        }
        return false;
    }

    private static TLRPC.Photo getPhoto(MessageObject messageObject) {
        if (messageObject == null || messageObject.messageOwner == null || messageObject.messageOwner.media == null) {
            return null;
        }
        if (messageObject.messageOwner.media.photo instanceof TLRPC.Photo) {
            return messageObject.messageOwner.media.photo;
        }
        return null;
    }

    private static TLRPC.PhotoSize getBestPhotoSize(TLRPC.Photo photo) {
        if (photo == null || photo.sizes == null) {
            return null;
        }
        for (int a = photo.sizes.size() - 1; a >= 0; a--) {
            TLRPC.PhotoSize size = photo.sizes.get(a);
            if (size != null
                    && !(size instanceof TLRPC.TL_photoStrippedSize)
                    && !(size instanceof TLRPC.TL_photoPathSize)
                    && size.location != null) {
                return size;
            }
        }
        return null;
    }
}
