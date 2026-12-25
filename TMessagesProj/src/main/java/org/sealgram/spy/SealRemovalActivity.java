/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.spy;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.SealGram;
import org.telegram.messenger.SealGramI18n;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.SealGramHubActivity;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/** Viewer for the archive of deleted messages: text, real photos, videos and files. */
public class SealRemovalActivity extends BaseFragment {

    private static final int LIMIT = 200;

    @Override
    public View createView(Context context) {
        SealGramHubActivity.setupBar(actionBar, SealGramI18n.t("DeletedTitle"), this::finishFragment);

        final int account = currentAccount;
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, AndroidUtilities.dp(12), 0, AndroidUtilities.dp(28));

        SealGramHubActivity.header(context, root, SealGramI18n.t("KeepStorage"));

        LinearLayout main = SealGramHubActivity.card(context, root);
        SealGramHubActivity.toggle(context, main, R.drawable.msg_delete, SealGramI18n.t("KeepDeleted"),
                SealGramI18n.t("KeepDeletedDesc"),
                SealFeatures.keepDeleted(), v -> SealGram.setPref("keep_deleted", v));
        SealGramHubActivity.toggle(context, main, R.drawable.msg_photos, SealGramI18n.t("KeepMedia"),
                SealGramI18n.t("KeepMediaDesc"),
                SealFeatures.keepMedia(), SealFeatures::setKeepMedia);
        final int count = SealRemovalStore.count(account);
        final int media = SealRemovalStore.mediaCount();
        SealGramHubActivity.link(context, main, R.drawable.msg_info, SealGramI18n.t("KeepDatabase"),
                count + " · " + SealGramI18n.format("KeepMediaCount", media) + " · "
                        + SealRemovalStore.formatSize(SealRemovalStore.sizeBytes()), null);
        SealGramHubActivity.link(context, main, R.drawable.msg_delete, SealGramI18n.t("KeepClear"),
                SealRemovalStore.FOLDER, () -> confirmClear(context));

        SealGramHubActivity.header(context, root, SealGramI18n.t("LogDeleted"));
        LinearLayout list = SealGramHubActivity.card(context, root);
        ArrayList<SealRemovalStore.Entry> entries = SealRemovalStore.read(account, LIMIT);
        if (entries.isEmpty()) {
            addText(context, list, SealGramI18n.t("LogEmpty"),
                    Theme.getColor(Theme.key_windowBackgroundWhiteGrayText), 15, false);
        }
        SimpleDateFormat format = new SimpleDateFormat("d MMM HH:mm", Locale.getDefault());
        for (SealRemovalStore.Entry e : entries) {
            addEntry(context, list, account, e, format);
        }

        fragmentView = SealGramHubActivity.scroll(context, root);
        return fragmentView;
    }

    private void addEntry(Context context, LinearLayout parent, int account, SealRemovalStore.Entry e, SimpleDateFormat format) {
        if (parent.getChildCount() > 0) {
            View divider = new View(context);
            divider.setBackgroundColor(Theme.getColor(Theme.key_divider));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
            lp.leftMargin = AndroidUtilities.dp(e.thumbFile != null ? 96 : 18);
            parent.addView(divider, lp);
        }

        String title = name(account, e.dialogId);
        if (e.fromId != 0 && e.fromId != e.dialogId) {
            title += " · " + name(account, e.fromId);
        }
        title += " · " + format.format(new Date(e.date * 1000L));

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(10), AndroidUtilities.dp(18), AndroidUtilities.dp(10));
        row.setBackground(Theme.getSelectorDrawable(false));

        if (e.thumbFile != null) {
            FrameLayout holder = new FrameLayout(context);
            BackupImageView image = new BackupImageView(context);
            image.setRoundRadius(AndroidUtilities.dp(8));
            image.setImage(e.thumbFile.getAbsolutePath(), "68_68", null);
            holder.addView(image, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
            if (e.video) {
                ImageView play = new ImageView(context);
                play.setImageResource(R.drawable.msg_video);
                play.setColorFilter(0xFFFFFFFF);
                play.setBackgroundColor(0x66000000);
                holder.addView(play, LayoutHelper.createFrame(28, 28, Gravity.CENTER));
            }
            row.addView(holder, new LinearLayout.LayoutParams(AndroidUtilities.dp(60), AndroidUtilities.dp(60)));
            ((LinearLayout.LayoutParams) holder.getLayoutParams()).rightMargin = AndroidUtilities.dp(16);
        }

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(context);
        t.setText(title);
        t.setTextSize(13);
        t.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        t.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(t);

        final String kind = localizedKind(e.kind);
        String body = e.text == null ? "" : e.text;
        if (body.isEmpty() && kind != null) {
            body = kind;
        }
        TextView b = new TextView(context);
        b.setText(body);
        b.setTextSize(15);
        b.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        b.setMaxLines(4);
        b.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(b);

        if (e.mediaFile != null) {
            TextView hint = new TextView(context);
            String meta = kind == null ? "" : kind;
            if (e.mediaSize > 0) {
                meta += (meta.isEmpty() ? "" : " · ") + SealRemovalStore.formatSize(e.mediaSize);
            }
            meta += (meta.isEmpty() ? "" : " · ") + SealGramI18n.t("KeepOpenMedia");
            hint.setText(meta);
            hint.setTextSize(12);
            hint.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            texts.addView(hint);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final File target = e.mediaFile != null ? e.mediaFile : e.thumbFile;
        if (target != null) {
            row.setOnClickListener(v -> openFile(context, target, e));
        }
        parent.addView(row);
    }

    private void openFile(Context context, File file, SealRemovalStore.Entry entry) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            Uri uri = FileProvider.getUriForFile(context, ApplicationLoader.getApplicationId() + ".provider", file);
            intent.setDataAndType(uri, mimeOf(file, entry));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, SealGramI18n.t("KeepNoViewer"), Toast.LENGTH_SHORT).show();
        } catch (Throwable ignore) {
            Toast.makeText(context, SealGramI18n.t("KeepNoViewer"), Toast.LENGTH_SHORT).show();
        }
    }

    private static String mimeOf(File file, SealRemovalStore.Entry entry) {
        String name = file.getName().toLowerCase(Locale.ROOT);
        if (name.endsWith(".mp4") || name.endsWith(".m4v")) return "video/mp4";
        if (name.endsWith(".webm")) return "video/webm";
        if (name.endsWith(".gif")) return "image/gif";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".webp")) return "image/webp";
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
        if (name.endsWith(".ogg") || name.endsWith(".opus")) return "audio/ogg";
        if (name.endsWith(".mp3")) return "audio/mpeg";
        if (name.endsWith(".m4a")) return "audio/mp4";
        if (name.endsWith(".pdf")) return "application/pdf";
        if (entry.video) return "video/*";
        if (entry.image) return "image/*";
        if (entry.kind != null && (entry.kind.equals("Голосове") || entry.kind.equals("Аудіо"))) return "audio/*";
        return "*/*";
    }

    /** Older entries store Ukrainian kind names; show them in the current language. */
    private static String localizedKind(String kind) {
        if (kind == null) {
            return null;
        }
        switch (kind) {
            case "Фото": return SealGramI18n.t("MessageMediaPhoto");
            case "Відео": return SealGramI18n.t("MessageMediaVideo");
            case "Відеоповідомлення": return SealGramI18n.t("MediaRoundVideo");
            case "Голосове": return SealGramI18n.t("MediaVoice");
            case "Аудіо": return SealGramI18n.t("MessageMediaAudio");
            case "Стікер": return SealGramI18n.t("MessageMediaSticker");
            case "Файл": return SealGramI18n.t("MessageMediaDocument");
            case "Геолокація": return SealGramI18n.t("MediaLocation");
            case "Контакт": return SealGramI18n.t("MediaContact");
            case "Опитування": return SealGramI18n.t("MediaPoll");
            case "Медіа": return SealGramI18n.t("MessageMediaOther");
            default: return kind;
        }
    }

    private void addText(Context context, LinearLayout parent, String text, int color, int size, boolean bold) {
        TextView t = new TextView(context);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setAutoLinkMask(0);
        t.setLinksClickable(false);
        t.setTextIsSelectable(false);
        if (bold) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        t.setGravity(Gravity.START);
        int h = AndroidUtilities.dp(18);
        t.setPadding(h, AndroidUtilities.dp(bold ? 12 : 2), h, AndroidUtilities.dp(bold ? 0 : 10));
        parent.addView(t, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private static String name(int account, long id) {
        try {
            if (id > 0) {
                TLRPC.User user = MessagesController.getInstance(account).getUser(id);
                if (user != null) {
                    return UserObject.getUserName(user);
                }
            } else if (id < 0) {
                TLRPC.Chat chat = MessagesController.getInstance(account).getChat(-id);
                if (chat != null) {
                    return chat.title;
                }
            }
        } catch (Throwable ignore) {
        }
        return String.valueOf(id);
    }

    private void confirmClear(Context context) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SealGramI18n.t("KeepClear"));
        builder.setMessage(SealGramI18n.t("KeepClearConfirm"));
        builder.setPositiveButton(SealGramI18n.t("KeepClear"), (d, w) -> {
            SealRemovalStore.clearAll();
            if (getParentLayout() != null) {
                presentFragment(new SealRemovalActivity(), true);
            }
        });
        builder.setNegativeButton(SealGramI18n.t("CommonCancel"), null);
        showDialog(builder.create());
    }
}
