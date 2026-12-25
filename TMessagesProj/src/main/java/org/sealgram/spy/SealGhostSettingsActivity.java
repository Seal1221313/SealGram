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
import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;

import org.sealgram.plugins.SealPluginDocsActivity;
import org.sealgram.plugins.SealPlugins;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.SealGramHubActivity;

public class SealGhostSettingsActivity extends BaseFragment {

    private LinearLayout root;
    private Context ctx;

    @Override
    public View createView(Context context) {
        ctx = context;
        SealGramHubActivity.setupBar(actionBar, SealGramI18n.t("GsTitle"), this::finishFragment);
        root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, AndroidUtilities.dp(12), 0, AndroidUtilities.dp(24));
        render();
        fragmentView = SealGramHubActivity.scroll(context, root);
        return fragmentView;
    }

    private void render() {
        root.removeAllViews();
        final int account = currentAccount;
        final LinearLayout main = SealGramHubActivity.card(ctx, root);
        SealGramHubActivity.toggle(ctx, main, R.drawable.ghost, SealGramI18n.t("GsMode"), SealGramI18n.t("GsModeDesc"),
                SealGhost.enabled(account), on -> {
                    SealGhost.setEnabled(account, on);
                    Utilities.globalQueue.postRunnable(SealPlugins::syncGhost);
                    AndroidUtilities.runOnUIThread(this::render);
                });
        SealGramHubActivity.header(ctx, root, SealGramI18n.t("GsHide"));
        final LinearLayout c = SealGramHubActivity.card(ctx, root);
        SealGramHubActivity.toggle(ctx, c, SealGramI18n.t("GsNoOnline"), SealGramI18n.t("GsNoOnlineDesc"),
                !SealGhost.sendOnline(account), v -> SealGhost.setOption(account, SealGhost.OPT_ONLINE, !v));
        SealGramHubActivity.toggle(ctx, c, SealGramI18n.t("GsNoRead"), SealGramI18n.t("GsNoReadDesc"),
                !SealGhost.sendReadMessages(account), v -> SealGhost.setOption(account, SealGhost.OPT_READ_MESSAGES, !v));
        SealGramHubActivity.toggle(ctx, c, SealGramI18n.t("GsNoStories"), SealGramI18n.t("GsNoStoriesDesc"),
                !SealGhost.sendReadStories(account), v -> SealGhost.setOption(account, SealGhost.OPT_READ_STORIES, !v));
        SealGramHubActivity.toggle(ctx, c, SealGramI18n.t("GsNoTyping"), SealGramI18n.t("GsNoTypingDesc"),
                !SealGhost.sendTyping(account), v -> SealGhost.setOption(account, SealGhost.OPT_TYPING, !v));
        SealGramHubActivity.toggle(ctx, c, SealGramI18n.t("GsNoUpload"), SealGramI18n.t("GsNoUploadDesc"),
                !SealGhost.sendUpload(account), v -> SealGhost.setOption(account, SealGhost.OPT_UPLOAD, !v));
        SealGramHubActivity.row(ctx, c, R.drawable.msg_voice_unmuted, SealGramI18n.t("GsSilent"), soundLabel(account), () -> {
            SealGhost.cycleSoundMode(account);
            render();
        });
        final LinearLayout d = SealGramHubActivity.card(ctx, root);
        SealGramHubActivity.row(ctx, d, R.drawable.msg_info, SealGramI18n.t("GsMore"), null, () -> presentFragment(new SealPluginDocsActivity("ghost")));
    }

    private static String soundLabel(int account) {
        switch (SealGhost.soundMode(account)) {
            case 1:
                return SealGramI18n.t("GsSoundGhost");
            case 2:
                return SealGramI18n.t("GsSoundAlways");
            default:
                return SealGramI18n.t("GsSoundNever");
        }
    }
}
