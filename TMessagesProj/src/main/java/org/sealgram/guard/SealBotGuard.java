/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.guard;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.SealGram;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * Anti-spam: a bot, scam/fake-flagged or deleted account that writes first (you never wrote to it) is blocked with Telegram's
 * own block function on the very first message and its chat is removed. Works per account.
 */
public final class SealBotGuard {

    public static final String PREF = "anti_bot_spam";

    private static final HashSet<Long> HANDLED = new HashSet<>();

    private SealBotGuard() {
    }

    public static boolean enabled() {
        return SealGram.pref(PREF, false);
    }

    private static boolean flagged(TLRPC.User user, int account) {
        return user != null && (user.scam || user.fake) && !user.self && !user.support && !user.verified
                && !user.contact && !user.mutual_contact
                && ContactsController.getInstance(account).contactsDict.get(user.id) == null;
    }

    public static void filterNotifications(int account, ArrayList<MessageObject> messages) {
        try {
            if (messages == null || messages.isEmpty() || !enabled()) {
                return;
            }
            MessagesController controller = MessagesController.getInstance(account);
            for (int a = messages.size() - 1; a >= 0; a--) {
                MessageObject object = messages.get(a);
                if (object == null || object.isOutOwner()) {
                    continue;
                }
                long did = object.getDialogId();
                if (did <= 0) {
                    continue;
                }
                if (flagged(controller.getUser(did), account) || controller.blockePeers.indexOfKey(did) >= 0) {
                    messages.remove(a);
                }
            }
        } catch (Throwable ignore) {
        }
    }

    private static boolean roundRunning;
    private static boolean periodicScheduled;
    private static long lastRound;
    private static long nextActAt;

    private static void schedule(final int account, final long did) {
        long delay;
        synchronized (HANDLED) {
            final long now = System.currentTimeMillis();
            nextActAt = Math.max(now, nextActAt);
            delay = nextActAt - now;
            nextActAt += 250;
        }
        AndroidUtilities.runOnUIThread(() -> act(account, did), delay);
    }

    public static void requestRound() {
        synchronized (HANDLED) {
            final long now = System.currentTimeMillis();
            if (roundRunning || now - lastRound < 15000) {
                return;
            }
            roundRunning = true;
            lastRound = now;
        }
        AndroidUtilities.runOnUIThread(() -> step(0));
    }

    private static void step(int account) {
        try {
            if (!enabled()) {
                finishRound(false);
                return;
            }
            while (account < UserConfig.MAX_ACCOUNT_COUNT && !UserConfig.getInstance(account).isClientActivated()) {
                account++;
            }
            if (account >= UserConfig.MAX_ACCOUNT_COUNT) {
                finishRound(true);
                return;
            }
            final int current = account;
            sweepOne(current);
            AndroidUtilities.runOnUIThread(() -> step(current + 1), 150);
        } catch (Throwable ignore) {
            finishRound(false);
        }
    }

    private static void finishRound(boolean again) {
        synchronized (HANDLED) {
            roundRunning = false;
            if (!again || periodicScheduled) {
                return;
            }
            periodicScheduled = true;
        }
        AndroidUtilities.runOnUIThread(() -> {
            synchronized (HANDLED) {
                periodicScheduled = false;
            }
            if (enabled()) {
                requestRound();
            }
        }, 60000);
    }

    private static void sweepOne(int account) {
        MessagesController controller = MessagesController.getInstance(account);
        ArrayList<TLRPC.Dialog> dialogs = new ArrayList<>(controller.getAllDialogs());
        for (int a = 0; a < dialogs.size(); a++) {
            TLRPC.Dialog dialog = dialogs.get(a);
            if (dialog == null || dialog.id <= 0 || dialog.unread_count <= 0) {
                continue;
            }
            if (flagged(controller.getUser(dialog.id), account)) {
                final long did = dialog.id;
                synchronized (HANDLED) {
                    if (!HANDLED.add(did)) {
                        continue;
                    }
                }
                schedule(account, did);
            }
        }
    }

    public static void onIncoming(int account, long dialogId, ArrayList<MessageObject> messages, int mode) {
        try {
            if (!enabled()) {
                return;
            }
            requestRound();
            if (mode != 0 || dialogId <= 0 || messages == null || messages.isEmpty()) {
                return;
            }
            for (int a = 0; a < messages.size(); a++) {
                check(account, dialogId, messages.get(a));
            }
        } catch (Throwable ignore) {
        }
    }

    private static void check(final int account, final long dialogId, MessageObject object) {
        if (object == null || object.messageOwner == null || object.isOut()) {
            return;
        }
        TLRPC.Message message = object.messageOwner;
        if (message.id <= 0 || Math.abs(System.currentTimeMillis() / 1000L - message.date) > 120) {
            return;
        }
        MessagesController controller = MessagesController.getInstance(account);
        TLRPC.User user = controller.getUser(dialogId);
        if (user == null || !(user.bot || user.scam || user.fake || user.deleted) || user.support || user.self || user.contact || user.mutual_contact
                || user.verified || UserObject.isService(dialogId) || UserObject.isReplyUser(user)
                || dialogId == UserConfig.getInstance(account).getClientUserId()
                || ContactsController.getInstance(account).contactsDict.get(dialogId) != null) {
            return;
        }
        synchronized (HANDLED) {
            if (!HANDLED.add(dialogId)) {
                return;
            }
        }
        if (user.scam || user.fake) {
            schedule(account, dialogId);
            return;
        }
        final MessagesStorage storage = MessagesStorage.getInstance(account);
        storage.getStorageQueue().postRunnable(() -> {
            if (storage.sealHasOutgoing(dialogId)) {
                synchronized (HANDLED) {
                    HANDLED.remove(dialogId);
                }
                return;
            }
            schedule(account, dialogId);
        });
    }

    private static void act(int account, long dialogId) {
        try {
            MessagesController controller = MessagesController.getInstance(account);
            TLRPC.User target = controller.getUser(dialogId);
            if (target == null || !target.deleted) {
                controller.blockPeer(dialogId);
            }
            AndroidUtilities.runOnUIThread(() -> {
                try {
                    MessagesController.getInstance(account).deleteDialog(dialogId, 0, false);
                } catch (Throwable ignore) {
                }
                synchronized (HANDLED) {
                    HANDLED.remove(dialogId);
                }
            }, 300);
        } catch (Throwable ignore) {
        }
    }
}
