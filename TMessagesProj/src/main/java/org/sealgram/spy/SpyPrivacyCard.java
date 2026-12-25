/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.spy;

import android.content.Context;
import android.widget.LinearLayout;

import org.telegram.messenger.R;
import org.telegram.messenger.SealGram;
import org.telegram.messenger.SealGramI18n;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.SealGramHubActivity;

/** Privacy tab: deletion archive first, then the remaining privacy switches. */
public final class SpyPrivacyCard {

    private SpyPrivacyCard() {
    }

    public static void build(Context context, LinearLayout root, BaseFragment fragment, int account) {
        SealGramHubActivity.header(context, root, SealGramI18n.t("DeletedTitle"));
        LinearLayout deleted = SealGramHubActivity.card(context, root);
        SealGramHubActivity.toggle(context, deleted, R.drawable.msg_archive,
                SealGramI18n.t("KeepDeleted"), SealGramI18n.t("KeepDeletedDesc"),
                SealFeatures.keepDeleted(), v -> SealGram.setPref("keep_deleted", v));
        SealGramHubActivity.link(context, deleted, R.drawable.msg_delete,
                SealGramI18n.t("SpyArchive"), SealGramI18n.t("SpyArchiveDesc"),
                () -> fragment.presentFragment(new SealRemovalActivity()));

        SealGramHubActivity.header(context, root, SealGramI18n.t("PrivacyTitle"));
        LinearLayout privacy = SealGramHubActivity.card(context, root);
        SealGramHubActivity.toggle(context, privacy, R.drawable.msg_block,
                SealGramI18n.t("SpyAntiDox"), SealGramI18n.t("SpyAntiDoxDesc"),
                SealShield.enabled(), v -> SealGram.setPref(SealShield.PREF, v));
        SealGramHubActivity.toggle(context, privacy, R.drawable.msg_block,
                SealGramI18n.t("SpyAntiBot"), SealGramI18n.t("SpyAntiBotDesc"),
                org.sealgram.guard.SealBotGuard.enabled(), v -> {
                    SealGram.setPref(org.sealgram.guard.SealBotGuard.PREF, v);
                    if (v) {
                        org.sealgram.guard.SealBotGuard.requestRound();
                    }
                });
        SealGramHubActivity.toggle(context, privacy, R.drawable.msg_info,
                SealGramI18n.t("StatsTitle"), SealGramI18n.t("StatsDesc"),
                org.sealgram.stats.SealStats.enabled(), v -> {
                    SealGram.setPref(org.sealgram.stats.SealStats.PREF, v);
                    if (v) {
                        org.sealgram.stats.SealStats.pingIfDue();
                    } else {
                        org.sealgram.stats.SealStats.onDisabled();
                    }
                });
        SealGramHubActivity.toggle(context, privacy, R.drawable.msg_secret,
                SealGramI18n.t("SpyOneView"), SealGramI18n.t("SpyOneViewDesc"),
                SealFeatures.oneViewUnlimited(), v -> SealGram.setPref("one_view_unlimited", v));
        SealGramHubActivity.toggle(context, privacy, R.drawable.msg_gallery,
                SealGramI18n.t("SpySaveOneView"), SealGramI18n.t("SpySaveOneViewDesc"),
                SealFeatures.saveOneView(), v -> SealGram.setPref("save_one_view", v));
        SealGramHubActivity.toggle(context, privacy, R.drawable.msg_photos,
                SealGramI18n.t("SpyScreenshots"), SealGramI18n.t("SpyScreenshotsDesc"),
                SealFeatures.allowScreenshots(), v -> SealGram.setPref("allow_screenshots", v));
        SealGramHubActivity.toggle(context, privacy, R.drawable.msg_forward,
                SealGramI18n.t("SpyForward"), SealGramI18n.t("SpyForwardDesc"),
                SealFeatures.allowForward(), v -> SealGram.setPref("allow_forward", v));
        SealGramHubActivity.toggle(context, privacy, R.drawable.msg_contacts,
                SealGramI18n.t("HubHidePhone"), SealGramI18n.t("HubHidePhoneDesc"),
                org.sealgram.account.SealAccountInfo.hidePhone(),
                v -> org.sealgram.account.SealAccountInfo.setHidePhone(v));
    }
}
