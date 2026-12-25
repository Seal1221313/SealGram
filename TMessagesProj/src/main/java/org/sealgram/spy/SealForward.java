/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.spy;

import org.telegram.messenger.AccountInstance;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Forwarding bypass for protected chats ("no forwards").
 * <p>
 * The server rejects a real forward, so the content is re-sent as a new message:
 * the original file is downloaded to the local cache (if it is not there yet)
 * and uploaded again as a brand-new media. This is the same idea AyuGram uses
 * and it avoids the "can't forward" / invalid file-reference errors.
 */
public final class SealForward {

    private SealForward() {
    }

    public static boolean needed(int account, ArrayList<MessageObject> messages) {
        if (!SealFeatures.allowForward() || messages == null || messages.isEmpty()) {
            return false;
        }
        MessagesController mc = MessagesController.getInstance(account);
        for (MessageObject mo : messages) {
            if (mo == null || mo.messageOwner == null) {
                continue;
            }
            if (mo.messageOwner.noforwards) {
                return true;
            }
            if (MessageObject.isSecretMedia(mo.messageOwner)) {
                // one-view media cannot be forwarded as-is: re-send it as regular media
                return true;
            }
            if (mc.isPeerNoForwards(MessageObject.getDialogId(mo.messageOwner))) {
                return true;
            }
        }
        return false;
    }

    public static int copy(int account, ArrayList<MessageObject> messages, long peer, boolean notify, int scheduleDate, MessageObject replyToTopMsg) {
        if (messages == null || messages.isEmpty()) {
            return 0;
        }
        CopyQueue queue = new CopyQueue(account, new ArrayList<>(messages), peer, notify, scheduleDate, replyToTopMsg);
        queue.process();
        return messages.size();
    }

    private static final class CopyQueue {
        private static final long DOWNLOAD_TIMEOUT = 90_000L;

        private final int account;
        private final ArrayList<MessageObject> messages;
        private final long peer;
        private final boolean notify;
        private final int scheduleDate;
        private final MessageObject replyToTopMsg;
        private int index;

        CopyQueue(int account, ArrayList<MessageObject> messages, long peer, boolean notify, int scheduleDate, MessageObject replyToTopMsg) {
            this.account = account;
            this.messages = messages;
            this.peer = peer;
            this.notify = notify;
            this.scheduleDate = scheduleDate;
            this.replyToTopMsg = replyToTopMsg;
        }

        void process() {
            if (index >= messages.size()) {
                return;
            }
            final MessageObject mo = messages.get(index);
            index++;
            if (mo == null || mo.messageOwner == null) {
                process();
                return;
            }
            final File file = getFile(mo);
            if (file != null && file.exists() && file.length() > 0 && isReady(mo, file)) {
                sendMedia(mo, file.getAbsolutePath());
                processNext();
                return;
            }
            if (file != null) {
                download(mo);
                waitForFile(mo, file, System.currentTimeMillis());
            } else {
                sendTextFallback(mo);
                processNext();
            }
        }

        private void processNext() {
            AndroidUtilities.runOnUIThread(this::process, 120);
        }

        private boolean isReady(MessageObject mo, File file) {
            try {
                TLRPC.Document document = mo.getDocument();
                if (document != null) {
                    return !FileLoader.getInstance(account).isLoadingFile(FileLoader.getAttachFileName(document));
                }
                TLRPC.Photo photo = getPhoto(mo);
                TLRPC.PhotoSize size = getBestPhotoSize(photo);
                if (size != null && size.location != null) {
                    return !FileLoader.getInstance(account).isLoadingFile(FileLoader.getAttachFileName(size.location, null));
                }
            } catch (Throwable ignore) {
            }
            return true;
        }

        private void waitForFile(final MessageObject mo, final File file, final long started) {
            AndroidUtilities.runOnUIThread(() -> {
                if (file.exists() && file.length() > 0 && isReady(mo, file)) {
                    sendMedia(mo, file.getAbsolutePath());
                    processNext();
                } else if (System.currentTimeMillis() - started > DOWNLOAD_TIMEOUT) {
                    sendTextFallback(mo);
                    processNext();
                } else {
                    waitForFile(mo, file, started);
                }
            }, 500);
        }

        private void sendMedia(MessageObject mo, String path) {
            try {
                String caption = mo.caption != null ? mo.caption.toString() : null;
                TLRPC.MessageMedia media = mo.messageOwner.media;
                if (media instanceof TLRPC.TL_messageMediaPhoto) {
                    SendMessagesHelper.prepareSendingPhoto(
                            AccountInstance.getInstance(account),
                            path,
                            null,
                            peer,
                            null,
                            replyToTopMsg,
                            null,
                            caption,
                            mo.messageOwner.entities,
                            null,
                            null,
                            0,
                            null,
                            notify,
                            scheduleDate,
                            0,
                            null
                    );
                } else if (media instanceof TLRPC.TL_messageMediaDocument
                        && media.document instanceof TLRPC.TL_document) {
                    // Port of AyuGram's mapDocument: build a fresh local document
                    // with the original attributes and upload it from the cached
                    // file. This keeps video/voice/round/GIF types intact instead
                    // of degrading them to plain files.
                    TLRPC.TL_document src = (TLRPC.TL_document) media.document;
                    TLRPC.TL_document doc = new TLRPC.TL_document();
                    doc.flags = src.flags;
                    doc.id = 0;
                    doc.access_hash = 0;
                    doc.file_reference = new byte[0];
                    doc.dc_id = Integer.MIN_VALUE;
                    doc.user_id = src.user_id;
                    doc.version = src.version;
                    doc.mime_type = src.mime_type;
                    doc.file_name = src.file_name;
                    doc.file_name_fixed = src.file_name_fixed;
                    doc.date = ConnectionsManager.getInstance(account).getCurrentTime();
                    doc.size = new File(path).length();
                    doc.thumbs = src.thumbs;
                    doc.video_thumbs = src.video_thumbs;
                    doc.localThumbPath = src.localThumbPath;
                    doc.attributes = src.attributes;
                    doc.localPath = path;
                    if (mo.isGif()) {
                        doc.mime_type = "image/gif";
                    }
                    HashMap<String, String> params = new HashMap<>();
                    params.put("seal_copy", "1");
                    SendMessagesHelper.SendMessageParams p = SendMessagesHelper.SendMessageParams.of(
                            doc,
                            null,
                            path,
                            peer,
                            null,
                            replyToTopMsg,
                            caption,
                            mo.messageOwner.entities,
                            null,
                            params,
                            notify,
                            scheduleDate,
                            0,
                            0,
                            mo,
                            null,
                            false
                    );
                    SendMessagesHelper.getInstance(account).sendMessage(p);
                } else {
                    sendTextFallback(mo);
                }
            } catch (Throwable ignore) {
            }
        }

        private void sendTextFallback(MessageObject mo) {
            try {
                CharSequence text = mo.messageText;
                if (text == null || text.length() == 0) {
                    text = mo.caption;
                }
                if (text == null || text.length() == 0) {
                    return;
                }
                SendMessagesHelper.SendMessageParams p = new SendMessagesHelper.SendMessageParams();
                p.peer = peer;
                p.notify = notify;
                p.scheduleDate = scheduleDate;
                p.replyToTopMsg = replyToTopMsg;
                p.message = text.toString();
                p.entities = mo.messageOwner.entities;
                p.params = new HashMap<>();
                p.params.put("seal_copy", "1");
                SendMessagesHelper.getInstance(account).sendMessage(p);
            } catch (Throwable ignore) {
            }
        }

        private void download(MessageObject mo) {
            try {
                TLRPC.MessageMedia media = mo.messageOwner.media;
                if (media instanceof TLRPC.TL_messageMediaPhoto) {
                    TLRPC.Photo photo = getPhoto(mo);
                    TLRPC.PhotoSize size = getBestPhotoSize(photo);
                    if (photo != null && size != null) {
                        FileLoader.getInstance(account).loadFile(
                                ImageLocation.getForPhoto(size, photo),
                                mo,
                                null,
                                FileLoader.PRIORITY_NORMAL,
                                0
                        );
                    }
                } else if (media instanceof TLRPC.TL_messageMediaDocument && media.document != null) {
                    FileLoader.getInstance(account).loadFile(
                            media.document,
                            mo,
                            FileLoader.PRIORITY_NORMAL,
                            0
                    );
                }
            } catch (Throwable ignore) {
            }
        }
    }

    private static File getFile(MessageObject mo) {
        try {
            final int account = mo.currentAccount;
            TLRPC.Document document = mo.getDocument();
            if (document != null) {
                return FileLoader.getInstance(account).getPathToAttach(document, false);
            }
            TLRPC.Photo photo = getPhoto(mo);
            TLRPC.PhotoSize size = getBestPhotoSize(photo);
            if (size != null) {
                return FileLoader.getInstance(account).getPathToAttach(size, false);
            }
        } catch (Throwable ignore) {
        }
        return null;
    }

    private static TLRPC.Photo getPhoto(MessageObject mo) {
        if (mo == null || mo.messageOwner == null || mo.messageOwner.media == null) {
            return null;
        }
        if (mo.messageOwner.media.photo instanceof TLRPC.Photo) {
            return mo.messageOwner.media.photo;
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
