/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.spy;

import org.telegram.messenger.SealGram;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.tgnet.tl.TL_stories;

/**
 * Ghost mode ported from AyuGram's logic.
 * <p>
 * Instead of patching dozens of call sites, ghost mode filters the outgoing
 * MTProto requests in {@link org.telegram.tgnet.ConnectionsManager}: typing,
 * online status, read receipts, story reads and story views. Every account has
 * its own settings. When ghost mode is off all packets are sent normally.
 */
public final class SealGhost {

    public static final String OPT_ONLINE = "online";
    public static final String OPT_READ_MESSAGES = "read_messages";
    public static final String OPT_READ_STORIES = "read_stories";
    public static final String OPT_TYPING = "typing";
    public static final String OPT_UPLOAD = "upload";

    private static final String PREFIX = "ghost_";
    private static final ThreadLocal<Boolean> BYPASS = new ThreadLocal<>();

    private SealGhost() {
    }

    private static String key(int account, String name) {
        return PREFIX + name + "_" + account;
    }

    public static boolean enabled(int account) {
        return SealGram.pref(key(account, "enabled"), false);
    }

    public static void setEnabled(int account, boolean value) {
        SealGram.setPref(key(account, "enabled"), value);
        // Master switch: apply the defaults to every network option.
        setOption(account, OPT_ONLINE, !value);
        setOption(account, OPT_READ_MESSAGES, !value);
        setOption(account, OPT_READ_STORIES, !value);
        setOption(account, OPT_TYPING, !value);
        setOption(account, OPT_UPLOAD, !value);
    }

    /**
     * When ghost mode is off every option defaults to "send", when it is on
     * every network option defaults to "don't send". Explicitly changed options
     * keep their value until the user changes them back.
     */
    private static boolean option(int account, String name) {
        return SealGram.pref(key(account, name), !enabled(account));
    }

    public static void setOption(int account, String name, boolean value) {
        SealGram.setPref(key(account, name), value);
        if (OPT_ONLINE.equals(name) && !value) {
            pushOffline(account);
        }
    }

    private static void pushOffline(int account) {
        try {
            final TL_account.updateStatus req = new TL_account.updateStatus();
            req.offline = true;
            BYPASS.set(Boolean.TRUE);
            try {
                ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> {
                });
            } finally {
                BYPASS.remove();
            }
        } catch (Throwable ignore) {
        }
    }

    public static String selfStatus(int account) {
        if (enabled(account) && !sendOnline(account)) {
            return org.telegram.messenger.SealGramI18n.t("GhostStatus");
        }
        return org.telegram.messenger.LocaleController.getString(org.telegram.messenger.R.string.Online);
    }

    public static boolean sendOnline(int account) {
        return option(account, OPT_ONLINE);
    }

    public static boolean sendReadMessages(int account) {
        return option(account, OPT_READ_MESSAGES);
    }

    public static boolean sendReadStories(int account) {
        return option(account, OPT_READ_STORIES);
    }

    public static boolean sendTyping(int account) {
        return option(account, OPT_TYPING);
    }

    public static boolean sendUpload(int account) {
        return option(account, OPT_UPLOAD);
    }

    /** 0 - never, 1 - only in ghost mode, 2 - always */
    public static int soundMode(int account) {
        return SealGram.intPref(key(account, "sound"), 0);
    }

    public static void setSoundMode(int account, int mode) {
        SealGram.setIntPref(key(account, "sound"), mode);
    }

    public static void cycleSoundMode(int account) {
        setSoundMode(account, (soundMode(account) + 1) % 3);
    }

    public static boolean shouldSendWithoutSound(int account) {
        int mode = soundMode(account);
        return mode == 2 || (mode == 1 && enabled(account));
    }

    /**
     * Called from ConnectionsManager before a request is sent. Returns true
     * when the request must be dropped.
     */
    public static boolean intercept(int account, TLObject object) {
        if (object == null || BYPASS.get() != null) {
            return false;
        }
        try {
            if (object instanceof TLRPC.TL_messages_setTyping) {
                TLRPC.SendMessageAction action = ((TLRPC.TL_messages_setTyping) object).action;
                boolean upload = isUploadAction(action);
                if (upload ? !sendUpload(account) : !sendTyping(account)) {
                    return true;
                }
            } else if (object instanceof TLRPC.TL_messages_setEncryptedTyping) {
                return !sendTyping(account);
            } else if (object instanceof TL_account.updateStatus) {
                if (!sendOnline(account)) {
                    return true;
                }
            } else if (object instanceof TLRPC.TL_messages_getMessagesViews) {
                if (!sendReadMessages(account)) {
                    ((TLRPC.TL_messages_getMessagesViews) object).increment = false;
                }
            } else if (object instanceof TLRPC.TL_messages_readHistory
                    || object instanceof TLRPC.TL_messages_readEncryptedHistory
                    || object instanceof TLRPC.TL_messages_readDiscussion
                    || object instanceof TLRPC.TL_messages_readMessageContents
                    || object instanceof TLRPC.TL_messages_readSavedHistory
                    || object instanceof TLRPC.TL_channels_readHistory
                    || object instanceof TLRPC.TL_channels_readMessageContents
                    || object instanceof TLRPC.TL_messages_markDialogUnread) {
                return !sendReadMessages(account);
            } else if (object instanceof TL_stories.TL_stories_readStories
                    || object instanceof TL_stories.TL_stories_incrementStoryViews) {
                return !sendReadStories(account);
            }
        } catch (Throwable ignore) {
        }
        return false;
    }

    private static boolean isUploadAction(TLRPC.SendMessageAction action) {
        return action instanceof TLRPC.TL_sendMessageUploadPhotoAction
                || action instanceof TLRPC.TL_sendMessageUploadVideoAction
                || action instanceof TLRPC.TL_sendMessageUploadAudioAction
                || action instanceof TLRPC.TL_sendMessageUploadDocumentAction
                || action instanceof TLRPC.TL_sendMessageUploadRoundAction;
    }
}
