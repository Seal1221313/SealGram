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
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.SealGram;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;

/**
 * Anti-dox: a stranger (not a contact, never written to by you) sends threats or
 * claims to have your personal data. The client silently reports the message as
 * "personal details", blocks the sender and deletes the chat. The offending text is
 * kept in the RemovalSealGram archive as evidence. Nothing is ever sent back.
 */
public final class SealShield {

    public static final String PREF = "anti_dox";
    private static final int KIND_THREAT = 1;
    private static final int KIND_DOX = 2;
    private static final String COMMENT_THREAT = "The message contains a threat of violence against me.";
    private static final String COMMENT_DOX = "The message claims to have my personal data and threatens to disclose it.";

    private static String comment(int kind) {
        return kind == KIND_DOX ? COMMENT_DOX : COMMENT_THREAT;
    }

    /** Report comment: the reason plus sender id, send time and the message text, so reviewers see everything. */
    private static String details(int kind, long senderId, TLRPC.Message message) {
        String time = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new java.util.Date(message.date * 1000L));
        String head = (kind == KIND_DOX ? COMMENT_DOX : COMMENT_THREAT) + " Sender ID: " + senderId + ". Sent: " + time + " (device time). Text: \"";
        String text = message.message == null ? "" : message.message.replace('\n', ' ').trim();
        int room = Math.max(0, 500 - head.length() - 1);
        if (text.length() > room) {
            text = text.substring(0, Math.max(0, room - 1)) + "…";
        }
        return head + text + "\"";
    }

    // one report per person, ever
    private static boolean alreadyReported(long senderId) {
        String raw = SealGram.stringPref("shield_reported", "");
        return ("," + raw + ",").contains("," + senderId + ",");
    }

    private static void markReported(long senderId) {
        String raw = SealGram.stringPref("shield_reported", "");
        if (raw == null) {
            raw = "";
        }
        String[] parts = raw.isEmpty() ? new String[0] : raw.split(",");
        StringBuilder out = new StringBuilder();
        int from = Math.max(0, parts.length - 499);
        for (int a = from; a < parts.length; a++) {
            out.append(parts[a]).append(',');
        }
        out.append(senderId);
        SealGram.setStringPref("shield_reported", out.toString());
    }

    private static final String[] THREATS = {
            "убью", "убьем", "убьют", "убить тебя", "вбю", "вбемо", "вбють", "вбити тебе",
            "зарежу", "зарижу", "порежу тебя", "пристрелю", "пристрелим", "застрелю",
            "подожгу", "спалю тебя", "спалим тебя", "найду и убью", "найду и убьем", "найду тебя и",
            "найдемо тебе", "найду и накажу", "ты труп", "ти труп", "ты покойник", "ти покойник",
            "тебе кирдык", "тебе конец", "приеду к тебе", "приеду за тобой", "приеду убить",
            "приду за тобой", "приду к тебе домой", "прииду до тебе", "приидемо до тебе",
            "сватну", "сватнем", "сватнуть тебя", "swatting", "swat you", "kill you", "will kill you",
            "gonna kill you", "i will find you", "ill find you", "find you and"
    };

    private static final String[] DOX = {
            "знаю где ты живешь", "знаю где ты живу", "знаю де ти живеш", "знаю твой адрес",
            "знаю твою адресу", "знаю твои данные", "знаю твои даные", "знаю твои дани",
            "слил твои данные", "слили твои данные", "слив твои дани", "злив твои дани",
            "слил твой номер", "выложу твои данные", "выложу твой адрес", "выложу твои фото",
            "викладу твои дани", "скину твои данные", "скину твои дани", "твои данные у меня",
            "твои дани у меня", "твои данные в паблик", "твои данные слиты", "твои дани злиты",
            "деанонимизирую", "деанонимизиру", "деанон тебя", "деанон тебе", "доксну", "докснули",
            "докснем", "dox you", "doxx you", "doxxed you", "i have your address", "i have your data",
            "i have your number", "i have your photos", "твой ip у меня", "твой ip слит",
            "твоя геолокация у меня", "пробил тебя", "пробили тебя", "пробью тебя", "пробью по базам",
            "пробив тебе", "пробил по базам"
    };

    private static final HashSet<Long> HANDLED = new HashSet<>();

    private SealShield() {
    }

    public static boolean enabled() {
        return SealGram.pref(PREF, true);
    }

    private static String normalize(String text) {
        String t = text.toLowerCase(Locale.ROOT)
                .replace('ё', 'е').replace('ї', 'и').replace('і', 'и').replace('є', 'е').replace('ґ', 'г');
        t = t.replace("'", "").replace("’", "").replace("ʼ", "").replace("`", "");
        return t.replaceAll("\\s+", " ");
    }

    private static int classify(String raw) {
        if (raw == null || raw.length() < 5) {
            return 0;
        }
        String text = normalize(raw);
        for (String phrase : DOX) {
            if (text.contains(phrase)) {
                return KIND_DOX;
            }
        }
        for (String phrase : THREATS) {
            if (text.contains(phrase)) {
                return KIND_THREAT;
            }
        }
        return 0;
    }

    /** Called for every batch of new messages shown in a dialog. Never throws. */
    public static void onIncoming(int account, long dialogId, ArrayList<MessageObject> messages, int mode) {
        try {
            if (mode != 0 || dialogId <= 0 || messages == null || messages.isEmpty() || !enabled()) {
                return;
            }
            for (int a = 0; a < messages.size(); a++) {
                check(account, dialogId, messages.get(a));
            }
        } catch (Throwable ignore) {
        }
    }

    private static void check(final int account, final long dialogId, final MessageObject object) {
        if (object == null || object.messageOwner == null || object.isOut()) {
            return;
        }
        final TLRPC.Message message = object.messageOwner;
        if (message.action != null || message.id <= 0) {
            return;
        }
        long now = System.currentTimeMillis() / 1000L;
        if (Math.abs(now - message.date) > 120) {
            return;
        }
        final int kind = classify(message.message);
        if (kind == 0) {
            return;
        }
        MessagesController controller = MessagesController.getInstance(account);
        TLRPC.User user = controller.getUser(dialogId);
        if (user == null || user.bot || user.support || user.self || user.contact || user.mutual_contact
                || user.verified || UserObject.isService(dialogId) || UserObject.isReplyUser(user)
                || dialogId == UserConfig.getInstance(account).getClientUserId()
                || ContactsController.getInstance(account).contactsDict.get(dialogId) != null) {
            return;
        }
        synchronized (HANDLED) {
            if (HANDLED.contains(dialogId)) {
                return;
            }
            HANDLED.add(dialogId);
        }
        final MessagesStorage storage = MessagesStorage.getInstance(account);
        storage.getStorageQueue().postRunnable(() -> {
            if (storage.sealHasOutgoing(dialogId)) {
                synchronized (HANDLED) {
                    HANDLED.remove(dialogId);
                }
                return;
            }
            AndroidUtilities.runOnUIThread(() -> act(account, dialogId, message, kind));
        });
    }

    private static void act(int account, long dialogId, TLRPC.Message message, int kind) {
        try {
            SealRemovalStore.recordEvidence(account, dialogId, message, kind == KIND_DOX ? "Anti-dox" : "Anti-threat");
            if (!alreadyReported(dialogId)) {
                markReported(dialogId);
                report(account, dialogId, message.id, kind, details(kind, dialogId, message), null, 0);
            }
            MessagesController controller = MessagesController.getInstance(account);
            controller.blockPeer(dialogId);
            AndroidUtilities.runOnUIThread(() -> {
                try {
                    MessagesController.getInstance(account).deleteDialog(dialogId, 0, false);
                } catch (Throwable ignore) {
                }
                synchronized (HANDLED) {
                    HANDLED.remove(dialogId);
                }
            }, 2500);
        } catch (Throwable ignore) {
        }
    }

    private static final String[] DOX_WORDS = {"personal", "private", "особист", "личн", "персон", "приват", "даних", "данных"};
    private static final String[] THREAT_WORDS = {"violence", "violent", "threat", "насил", "угроз", "погроз", "terror", "терор", "harm"};

    private static boolean has(String text, String[] words) {
        for (String w : words) {
            if (text.contains(w)) {
                return true;
            }
        }
        return false;
    }

    private static byte[] pick(ArrayList<TLRPC.TL_messageReportOption> options, int kind) {
        String[][] order = kind == KIND_DOX
                ? new String[][]{DOX_WORDS}
                : new String[][]{THREAT_WORDS};
        for (String[] words : order) {
            for (TLRPC.TL_messageReportOption option : options) {
                if (option.text != null && has(option.text.toLowerCase(Locale.ROOT), words)) {
                    return option.option;
                }
            }
        }
        return null;
    }

    private static void report(final int account, final long dialogId, final int messageId, final int kind, final String comment, byte[] option, final int depth) {
        TLRPC.TL_messages_report req = new TLRPC.TL_messages_report();
        req.peer = MessagesController.getInstance(account).getInputPeer(dialogId);
        req.id.add(messageId);
        req.option = option == null ? new byte[0] : option;
        req.message = depth > 0 ? comment : "";
        ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> {
            if (response == null || depth >= 4) {
                return;
            }
            if (response instanceof TLRPC.TL_reportResultChooseOption) {
                byte[] chosen = pick(((TLRPC.TL_reportResultChooseOption) response).options, kind);
                if (chosen != null) {
                    report(account, dialogId, messageId, kind, comment, chosen, depth + 1);
                }
            } else if (response instanceof TLRPC.TL_reportResultAddComment) {
                TLRPC.TL_messages_report last = new TLRPC.TL_messages_report();
                last.peer = MessagesController.getInstance(account).getInputPeer(dialogId);
                last.id.add(messageId);
                last.option = ((TLRPC.TL_reportResultAddComment) response).option;
                last.message = comment;
                ConnectionsManager.getInstance(account).sendRequest(last, (r, e) -> {
                });
            }
        });
    }
}
