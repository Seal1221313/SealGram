/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.telegram.ui;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.SealAutoReply;
import org.telegram.messenger.SealStt;
import org.telegram.messenger.SealGramI18n;
import org.telegram.messenger.TranslateController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.messenger.SealGram;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.Switch;
import org.sealgram.account.SealAccountInfo;

public class SealGramHubActivity {

    // One fixed, meaningful color per row kind (matches how Telegram's own
    // Settings menu does it: Notifications is always the same green,
    // Privacy the same blue, etc). No randomness, no gradients — a flat
    // fill in Telegram's own key_windowBackgroundWhite tile colors.
    private static int categoryColor(int iconRes) {
        if (iconRes == R.drawable.menu_hashtag || iconRes == R.drawable.msg_calendar2) {
            return 0xFF4EA8DE; // account/info -> blue
        }
        if (iconRes == R.drawable.msg_secret) return 0xFFE4A52E; // security -> amber, matches Telegram's own privacy rows
        if (iconRes == R.drawable.msg_voicechat || iconRes == R.drawable.msg_voice_unmuted) return 0xFF8E7CF0; // voice -> violet
        if (iconRes == R.drawable.msg_edit) return 0xFF4ABA6B; // auto-reply -> green
        if (iconRes == R.drawable.msg_palette) return 0xFF2DB6B0; // appearance -> teal
        if (iconRes == R.drawable.msg_instant) return 0xFFE4792E; // plugins -> orange
        return 0; // links/about/etc: no chip, plain neutral icon (see iconTile)
    }

    private static ImageView iconTile(Context c, int iconRes) {
        ImageView i = new ImageView(c);
        i.setImageResource(iconRes);
        i.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int color = categoryColor(iconRes);
        if (color != 0) {
            i.setColorFilter(new PorterDuffColorFilter(0xFFFFFFFF, PorterDuff.Mode.SRC_IN));
            int pad = AndroidUtilities.dp(7);
            i.setPadding(pad, pad, pad, pad);
            GradientDrawable g = new GradientDrawable();
            g.setColor(color);
            g.setCornerRadius(AndroidUtilities.dp(8));
            i.setBackground(g);
        } else {
            // neutral rows (links, about, secondary items) stay plain: a
            // themed icon with no colored chip, same as a stock TextCell.
            i.setColorFilter(new PorterDuffColorFilter(org.sealgram.ui.SealGlass.SUB, PorterDuff.Mode.SRC_IN));
            int pad = AndroidUtilities.dp(5);
            i.setPadding(pad, pad, pad, pad);
        }
        return i;
    }

    public static void setupBar(ActionBar bar, String title, Runnable back) {
        bar.setBackButtonImage(R.drawable.ic_ab_back);
        bar.setAllowOverlayTitle(true);
        bar.setTitle(title);
        bar.setBackgroundColor(org.sealgram.ui.SealGlass.BAR);
        bar.setTitleColor(org.sealgram.ui.SealGlass.TEXT);
        bar.setItemsColor(org.sealgram.ui.SealGlass.TEXT, false);
        bar.setItemsBackgroundColor(0x22FFFFFF, false);
        bar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    back.run();
                }
            }
        });
    }

    /**
     * A flat, edge-to-edge group of rows — same look as a real Telegram
     * settings section: plain white background, no border, no rounded
     * corners, no shadow. If something was already added to root, a thin
     * grey strip (Telegram's own "shadowSectionCell" gap) separates this
     * group from the one above it, instead of wrapping groups in cards.
     */
    public static LinearLayout card(Context c, LinearLayout root) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(org.sealgram.ui.SealGlass.card(l));
        l.setClipToOutline(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = lp.rightMargin = AndroidUtilities.dp(12);
        lp.bottomMargin = AndroidUtilities.dp(10);
        root.addView(l, lp);
        return l;
    }

    /** A plain section label above a group, same size/color Telegram uses for its own settings headers. */
    public static void header(Context c, LinearLayout root, String text) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(14);
        t.setTextColor(org.sealgram.ui.SealGlass.TEXT);
        t.setPadding(AndroidUtilities.dp(17), AndroidUtilities.dp(14), AndroidUtilities.dp(17), AndroidUtilities.dp(8));
        root.addView(t);
    }
    public static void accountHeader(Context c, LinearLayout root, int account) {
        LinearLayout card = card(c, root);
        TLRPC.User user = UserConfig.getInstance(account).getCurrentUser();

        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(14), AndroidUtilities.dp(16), AndroidUtilities.dp(12));

        BackupImageView avatar = new BackupImageView(c);
        avatar.setRoundRadius(AndroidUtilities.dp(28));
        avatar.getImageReceiver().setCurrentAccount(account);
        AvatarDrawable avatarDrawable = new AvatarDrawable();
        avatarDrawable.setInfo(user);
        avatar.setForUserOrChat(user, avatarDrawable);
        top.addView(avatar, new LinearLayout.LayoutParams(AndroidUtilities.dp(56), AndroidUtilities.dp(56)));

        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textsParams.leftMargin = AndroidUtilities.dp(14);
        top.addView(texts, textsParams);

        TextView name = new TextView(c);
        name.setText(UserObject.getUserName(user));
        name.setTextSize(18);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setTextColor(org.sealgram.ui.SealGlass.TEXT);
        name.setSingleLine(true);
        texts.addView(name);

        TextView username = new TextView(c);
        String publicUsername = UserObject.getPublicUsername(user);
        username.setText(publicUsername != null ? "@" + publicUsername : "SealGram");
        username.setTextSize(14);
        username.setTextColor(org.sealgram.ui.SealGlass.SUB);
        username.setSingleLine(true);
        texts.addView(username);

        card.addView(top);

        long id = user != null ? user.id : 0;
        row(c, card, R.drawable.menu_hashtag, SealGramI18n.t("AccountId"), SealAccountInfo.formatId(id), () -> {
            if (id != 0) {
                AndroidUtilities.addToClipboard(String.valueOf(id));
                Toast.makeText(c, SealGramI18n.t("AccountIdCopied"), Toast.LENGTH_SHORT).show();
            }
        });
        row(c, card, R.drawable.msg_calendar2, SealGramI18n.t("AccountCreated"),
                SealAccountInfo.estimateCreationDate(account, id), () -> Toast.makeText(c,
                        SealGramI18n.t("AccountCreatedHint"), Toast.LENGTH_SHORT).show());
    }

    public static void note(Context c, LinearLayout root, String text) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(13);
        t.setTextColor(org.sealgram.ui.SealGlass.SUB);
        t.setPadding(AndroidUtilities.dp(28), AndroidUtilities.dp(2), AndroidUtilities.dp(24), AndroidUtilities.dp(14));
        root.addView(t);
    }

    static void divider(Context c, LinearLayout card, boolean withIcon) {
        if (card.getChildCount() == 0) return;
        View d = new View(c);
        d.setBackgroundColor(0x1FFFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = AndroidUtilities.dp(withIcon ? 68 : 18);
        card.addView(d, lp);
    }

    public static void link(Context c, LinearLayout card, int iconRes, String title, String sub, Runnable click) {
        divider(c, card, true);
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(AndroidUtilities.dp(56));
        r.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(10), AndroidUtilities.dp(18), AndroidUtilities.dp(10));
        r.setBackground(Theme.getSelectorDrawable(false));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(AndroidUtilities.dp(34), AndroidUtilities.dp(34));
        iconParams.rightMargin = AndroidUtilities.dp(16);
        r.addView(iconTile(c, iconRes), iconParams);
        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(c);
        t.setText(title);
        t.setTextSize(16);
        t.setTextColor(org.sealgram.ui.SealGlass.TEXT);
        texts.addView(t);
        if (sub != null) {
            TextView st = new TextView(c);
            st.setText(sub);
            st.setTextSize(13);
            st.setTextColor(org.sealgram.ui.SealGlass.SUB);
            texts.addView(st);
        }
        r.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (click != null) {
            r.setOnClickListener(v -> click.run());
        }
        card.addView(r);
    }

    public static void row(Context c, LinearLayout card, int iconRes, String title, String value, Runnable click) {
        divider(c, card, true);
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(AndroidUtilities.dp(56));
        r.setPadding(AndroidUtilities.dp(18), 0, AndroidUtilities.dp(18), 0);
        r.setBackground(Theme.getSelectorDrawable(false));
        r.addView(iconTile(c, iconRes), new LinearLayout.LayoutParams(AndroidUtilities.dp(34), AndroidUtilities.dp(34)));
        TextView t = new TextView(c);
        t.setText(title);
        t.setTextSize(16);
        t.setTextColor(org.sealgram.ui.SealGlass.TEXT);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.leftMargin = AndroidUtilities.dp(16);
        r.addView(t, tp);
        if (value != null) {
            TextView v = new TextView(c);
            v.setText(value);
            v.setTextSize(15);
            v.setTextColor(org.sealgram.ui.SealGlass.TEXT);
            v.setMaxLines(1);
            v.setEllipsize(android.text.TextUtils.TruncateAt.END);
            v.setMaxWidth(AndroidUtilities.dp(150));
            r.addView(v);
        }
        if (click != null) {
            r.setOnClickListener(v -> click.run());
        }
        card.addView(r);
    }

    public static void toggle(Context c, LinearLayout card, String title, String sub, boolean checked, java.util.function.Consumer<Boolean> change) {
        toggle(c, card, 0, title, sub, checked, change);
    }

    public static void toggle(Context c, LinearLayout card, int iconRes, String title, String sub, boolean checked, java.util.function.Consumer<Boolean> change) {
        divider(c, card, iconRes != 0);
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(AndroidUtilities.dp(56));
        r.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(10), AndroidUtilities.dp(18), AndroidUtilities.dp(10));
        r.setBackground(Theme.getSelectorDrawable(false));
        if (iconRes != 0) {
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(AndroidUtilities.dp(34), AndroidUtilities.dp(34));
            iconParams.rightMargin = AndroidUtilities.dp(16);
            r.addView(iconTile(c, iconRes), iconParams);
        }
        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(c);
        t.setText(title);
        t.setTextSize(16);
        t.setTextColor(org.sealgram.ui.SealGlass.TEXT);
        texts.addView(t);
        if (sub != null) {
            TextView s = new TextView(c);
            s.setText(sub);
            s.setTextSize(13);
            s.setTextColor(org.sealgram.ui.SealGlass.SUB);
            texts.addView(s);
        }
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.rightMargin = AndroidUtilities.dp(12);
        r.addView(texts, tp);
        Switch sw = new Switch(c);
        sw.setColors(Theme.key_switchTrack, Theme.key_switchTrackChecked, Theme.key_windowBackgroundWhite, Theme.key_windowBackgroundWhite);
        sw.setChecked(checked, false);
        sw.setOnCheckedChangeListener((view, v) -> change.accept(v));
        r.addView(sw, new LinearLayout.LayoutParams(AndroidUtilities.dp(37), AndroidUtilities.dp(20)));
        r.setOnClickListener(v -> sw.setChecked(!sw.isChecked(), true));
        card.addView(r);
    }

    public static ScrollView scroll(Context c, LinearLayout root) {
        ScrollView s = new ScrollView(c);
        s.setBackground(org.sealgram.ui.SealGlass.background());
        s.addView(root);
        // The cards show what is behind them, so they are redrawn while scrolling.
        s.getViewTreeObserver().addOnScrollChangedListener(() -> {
            for (int i = 0; i < root.getChildCount(); i++) {
                root.getChildAt(i).invalidate();
            }
        });
        return s;
    }

    public static class Page extends BaseFragment {
        private final int page;
        private Context ctx;
        private LinearLayout root;
        private TextView status;
        private ProgressBar bar;

        public Page(int page) {
            this.page = page;
        }

        @Override
        public View createView(Context context) {
            ctx = context;
            String[] names = {SealGramI18n.t("HubGeneral"), SealGramI18n.t("HubAppearance"), SealGramI18n.t("HubChats"), SealGramI18n.t("HubOther"), SealGramI18n.t("HubVoiceToText"), SealGramI18n.t("HubAutoReply"), SealGramI18n.t("HubChatTranslation")};
            setupBar(actionBar, names[page], () -> finishFragment());
            root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(0, AndroidUtilities.dp(12), 0, AndroidUtilities.dp(24));
            fill();
            fragmentView = scroll(context, root);
            return fragmentView;
        }

        private void fill() {
            root.removeAllViews();
            LinearLayout c = card(ctx, root);
            String noteText = SealGramI18n.t("HubChangesRestart");
            if (page == 4) {
                noteText = SealGramI18n.t("HubVoiceToTextNote");
                fillStt(c);
            } else if (page == 5) {
                noteText = SealGramI18n.t("HubAutoReplyNote");
                fillAuto(c);
            }
            note(ctx, root, noteText);
        }

        private void fillStt(LinearLayout c) {
            toggle(ctx, c, SealGramI18n.t("HubOneTapText"), SealGramI18n.t("HubOneTapTextDesc"), SealGram.pref("stt_inline_button", true), v -> SealGram.setPref("stt_inline_button", v));
            toggle(ctx, c, SealGramI18n.t("HubVoiceMenu"), SealGramI18n.t("HubVoiceMenuDesc"), SealGram.pref("stt_enabled", true), v -> SealGram.setPref("stt_enabled", v));
            header(ctx, root, SealGramI18n.t("HubRecognitionModel"));
            LinearLayout sc = card(ctx, root);
            sc.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(10), AndroidUtilities.dp(18), AndroidUtilities.dp(10));
            status = new TextView(ctx);
            status.setTextSize(14);
            status.setTextColor(org.sealgram.ui.SealGlass.SUB);
            status.setText(SealStt.isBusy()
                    ? SealGramI18n.t("HubModelLoading")
                    : SealStt.installed(SealStt.lang())
                        ? SealGramI18n.format("HubModelReady", SealStt.langName(SealStt.lang()))
                        : SealGramI18n.t("HubChooseModel"));
            sc.addView(status);
            bar = new ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal);
            bar.setMax(100);
            bar.setVisibility(SealStt.isBusy() ? View.VISIBLE : View.GONE);
            sc.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(8)));
            LinearLayout langs = card(ctx, root);
            final String cur = SealStt.lang();
            for (String code : SealStt.codes()) {
                String st = SealStt.installed(code) ? (code.equals(cur) ? SealGramI18n.t("HubSelected") : SealGramI18n.t("HubInstalled")) : SealStt.sizeMb(code) + " " + SealGramI18n.t("UnitMb");
                row(ctx, langs, R.drawable.msg_voice_unmuted, SealStt.langName(code), st, () -> onModelClick(code));
            }
        }

        private void onModelClick(String code) {
            if (SealStt.installed(code)) {
                SealStt.setLang(code);
                fill();
                return;
            }
            if (SealStt.isBusy()) {
                Toast.makeText(ctx, SealGramI18n.t("SttAnotherModelLoading"), Toast.LENGTH_SHORT).show();
                return;
            }
            if (bar != null) {
                bar.setVisibility(View.VISIBLE);
                bar.setProgress(0);
            }
            SealStt.download(code, (text, pct) -> {
                if (isFinishing()) return;
                if (status != null) status.setText(text);
                if (bar != null && pct >= 0) bar.setProgress(pct);
                if (pct < 0 && (text.startsWith(SealGramI18n.t("SttErrorPrefix").trim()) || text.startsWith(SealGramI18n.t("SttNoInternet")))) {
                    new AlertDialog.Builder(ctx).setTitle(SealGramI18n.t("HubModelDownloadFailed")).setMessage(text).setPositiveButton(SealGramI18n.t("CommonOK"), null).show();
                }
            }, () -> {
                if (isFinishing()) return;
                if (SealStt.installed(code)) SealStt.setLang(code);
                fill();
            });
        }

        private String userName(long id) {
            TLRPC.User u = MessagesController.getInstance(currentAccount).getUser(id);
            return u != null ? UserObject.getUserName(u) : "ID " + id;
        }

        private void fillAuto(LinearLayout c) {
            toggle(ctx, c, SealGramI18n.t("HubAutoReply"), SealGramI18n.t("HubAutoReplyNote"), SealAutoReply.enabled(), v -> SealAutoReply.setEnabled(v));

            header(ctx, root, SealGramI18n.t("HubMessages"));
            LinearLayout pc = card(ctx, root);
            LinearLayout pv = new LinearLayout(ctx);
            pv.setOrientation(LinearLayout.VERTICAL);
            pv.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(14), AndroidUtilities.dp(18), AndroidUtilities.dp(14));
            TextView cap = new TextView(ctx);
            cap.setText(SealGramI18n.t("HubPreviewCaption"));
            cap.setTextSize(12);
            cap.setTextColor(org.sealgram.ui.SealGlass.SUB);
            pv.addView(cap);
            TextView bubble = new TextView(ctx);
            bubble.setText(SealAutoReply.text());
            bubble.setTextSize(16);
            bubble.setTextColor(Theme.getColor(Theme.key_chat_messageTextOut));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Theme.getColor(Theme.key_chat_outBubble));
            bg.setCornerRadius(AndroidUtilities.dp(18));
            bubble.setBackground(bg);
            bubble.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bp.gravity = Gravity.END;
            bp.topMargin = AndroidUtilities.dp(10);
            pv.addView(bubble, bp);
            TextView time = new TextView(ctx);
            time.setText(SealGramI18n.t("HubAutoReplyBubble"));
            time.setTextSize(11);
            time.setTextColor(org.sealgram.ui.SealGlass.SUB);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tp.gravity = Gravity.END;
            tp.topMargin = AndroidUtilities.dp(4);
            pv.addView(time, tp);
            pc.addView(pv);
            row(ctx, pc, R.drawable.msg_edit, SealGramI18n.t("HubChangeText"), null, this::editText);

            header(ctx, root, SealGramI18n.t("HubWhenReply"));
            LinearLayout dc = card(ctx, root);
            row(ctx, dc, R.drawable.msg_info, SealGramI18n.t("HubIfAwayFor"), SealAutoReply.delayName(), this::pickDelay);

            header(ctx, root, SealGramI18n.t("HubWhoNot"));
            LinearLayout ec = card(ctx, root);
            toggle(ctx, ec, SealGramI18n.t("HubMyContacts"), SealGramI18n.t("HubMyContactsDesc"), SealAutoReply.skipContacts(), v -> SealAutoReply.setSkipContacts(v));
            for (long id : SealAutoReply.excluded()) {
                row(ctx, ec, R.drawable.msg_delete, userName(id), SealGramI18n.t("HubRemove"), () -> {
                    SealAutoReply.removeExcluded(id);
                    fill();
                });
            }
            row(ctx, ec, R.drawable.msg_add, SealGramI18n.t("HubAddExclusion"), null, this::pickExcluded);
        }

        private void editText() {
            EditText et = new EditText(ctx);
            et.setText(SealAutoReply.text());
            et.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
            et.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
            et.setMinLines(3);
            et.setGravity(Gravity.TOP);
            et.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(8), AndroidUtilities.dp(22), AndroidUtilities.dp(8));
            new AlertDialog.Builder(ctx)
                    .setTitle(SealGramI18n.t("HubEditAutoReplyText"))
                    .setView(et)
                    .setPositiveButton(SealGramI18n.t("CommonSave"), (d, w) -> {
                        String t = et.getText().toString().trim();
                        if (!t.isEmpty()) {
                            SealAutoReply.setText(t);
                            fill();
                        }
                    })
                    .setNegativeButton(SealGramI18n.t("CommonCancel"), null)
                    .show();
        }

        private void pickDelay() {
            new AlertDialog.Builder(ctx)
                    .setTitle(SealGramI18n.t("HubIfAwayFor"))
                    .setItems(SealGramI18n.autoReplyDelayNames(), (d, which) -> {
                        SealAutoReply.setDelayMinutes(SealAutoReply.DELAYS[which]);
                        fill();
                    })
                    .show();
        }

        private void pickExcluded() {
            Bundle args = new Bundle();
            args.putBoolean("onlyUsers", true);
            args.putBoolean("destroyAfterSelect", true);
            args.putBoolean("returnAsResult", true);
            args.putBoolean("allowSelf", false);
            ContactsActivity f = new ContactsActivity(args);
            f.setDelegate((user, param, activity) -> {
                if (user != null) {
                    SealAutoReply.addExcluded(user.id);
                    fill();
                }
            });
            presentFragment(f);
        }
    }
}
