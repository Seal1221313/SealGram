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
import android.widget.Toast;

import org.telegram.messenger.ChatObject;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ChatActivity;

public final class SealAdminTools {

    private static final int HOUR = 3600;

    private SealAdminTools() {
    }

    public static boolean available(ChatActivity f, MessageObject msg) {
        final TLRPC.Chat chat = f.getCurrentChat();
        if (chat == null || msg == null || !ChatObject.isChannel(chat) || !chat.megagroup) {
            return false;
        }
        if (!ChatObject.canUserDoAdminAction(chat, ChatObject.ACTION_BLOCK_USERS)) {
            return false;
        }
        final long uid = msg.getFromChatId();
        return uid > 0 && uid != f.getUserConfig().getClientUserId();
    }

    public static void show(ChatActivity f, MessageObject msg) {
        final Activity activity = f.getParentActivity();
        final TLRPC.Chat chat = f.getCurrentChat();
        if (activity == null || chat == null || msg == null) {
            return;
        }
        final TLRPC.User user = f.getMessagesController().getUser(msg.getFromChatId());
        if (user == null) {
            return;
        }
        final CharSequence[] labels = {
                SealGramI18n.t("AdmMute1h"),
                SealGramI18n.t("AdmMute1d"),
                SealGramI18n.t("AdmMute7d"),
                SealGramI18n.t("AdmMuteForever"),
                SealGramI18n.t("AdmBan"),
                SealGramI18n.t("AdmDeleteAll"),
                SealGramI18n.t("AdmBanDelete")
        };
        final int[] icons = {
                R.drawable.msg_mute, R.drawable.msg_mute, R.drawable.msg_mute, R.drawable.msg_mute,
                R.drawable.msg_block, R.drawable.msg_delete, R.drawable.msg_block2
        };
        final BottomSheet.Builder b = new BottomSheet.Builder(activity);
        b.setTitle(UserObject.getUserName(user));
        b.setItems(labels, icons, (dialog, which) -> {
            switch (which) {
                case 0:
                    restrict(f, chat, user, false, HOUR);
                    break;
                case 1:
                    restrict(f, chat, user, false, 24 * HOUR);
                    break;
                case 2:
                    restrict(f, chat, user, false, 7 * 24 * HOUR);
                    break;
                case 3:
                    restrict(f, chat, user, false, 0);
                    break;
                case 4:
                    confirm(f, SealGramI18n.format("AdmBanQ", UserObject.getUserName(user)), () -> restrict(f, chat, user, true, 0));
                    break;
                case 5:
                    confirm(f, SealGramI18n.format("AdmDeleteAllQ", UserObject.getUserName(user)), () -> deleteAll(f, chat, user));
                    break;
                default:
                    confirm(f, SealGramI18n.format("AdmBanDeleteQ", UserObject.getUserName(user)), () -> {
                        restrict(f, chat, user, true, 0);
                        deleteAll(f, chat, user);
                    });
                    break;
            }
        });
        f.showDialog(b.create());
    }

    private static void confirm(ChatActivity f, String message, Runnable action) {
        final Activity activity = f.getParentActivity();
        if (activity == null) {
            return;
        }
        final AlertDialog.Builder ab = new AlertDialog.Builder(activity);
        ab.setTitle(SealGramI18n.t("AdmConfirm"));
        ab.setMessage(message);
        ab.setPositiveButton(SealGramI18n.t("AdmYes"), (d, w) -> action.run());
        ab.setNegativeButton(SealGramI18n.t("CommonCancel"), null);
        f.showDialog(ab.create());
    }

    private static void restrict(ChatActivity f, TLRPC.Chat chat, TLRPC.User user, boolean ban, int seconds) {
        final TLRPC.TL_chatBannedRights rights = new TLRPC.TL_chatBannedRights();
        rights.view_messages = ban;
        rights.send_messages = true;
        rights.send_media = true;
        rights.send_stickers = true;
        rights.send_gifs = true;
        rights.send_games = true;
        rights.send_inline = true;
        rights.embed_links = true;
        rights.send_polls = true;
        rights.send_photos = true;
        rights.send_videos = true;
        rights.send_roundvideos = true;
        rights.send_audios = true;
        rights.send_voices = true;
        rights.send_docs = true;
        rights.send_plain = true;
        rights.until_date = seconds == 0 ? 0 : (int) (System.currentTimeMillis() / 1000L) + seconds;
        final Activity activity = f.getParentActivity();
        f.getMessagesController().setParticipantBannedRole(chat.id, user, null, rights, true, f, () -> {
            if (activity != null) {
                Toast.makeText(activity, SealGramI18n.t("AdmDone"), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static void deleteAll(ChatActivity f, TLRPC.Chat chat, TLRPC.User user) {
        f.getMessagesController().deleteUserChannelHistory(chat, user, null, 0);
    }
}
