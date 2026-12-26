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
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.sealgram.plugins.SealPluginDocsActivity;
import org.sealgram.plugins.SealPluginsActivity;
import org.sealgram.spy.SealDeviceSpoof;
import org.sealgram.spy.SealDeviceSpoofActivity;
import org.sealgram.spy.SealFeatures;
import org.sealgram.spy.SealGhost;
import org.sealgram.spy.SealGeoSpoof;
import org.sealgram.spy.SealGeoSpoofActivity;
import org.sealgram.spy.SealGhostSettingsActivity;
import org.sealgram.spy.SpyPrivacyCard;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.R;
import org.telegram.messenger.SealGramI18n;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.ViewPagerFixed;

/**
 * SealGram settings: hero card with the client version and four swipeable tabs
 * (privacy, interface, tools, more). The tab pills morph with the page position,
 * so both a tap and a swipe produce the same smooth transition.
 */
public class SealGramMenuActivity extends BaseFragment {

    private static final int TAB_PRIVACY = 0;
    private static final int TAB_INTERFACE = 1;
    private static final int TAB_TOOLS = 2;
    private static final int TAB_ABOUT = 3;
    private static final int TAB_COUNT = 4;

    private final TextView[] pills = new TextView[TAB_COUNT];
    private ViewPagerFixed pager;
    private TabsAdapter adapter;

    private final class TabsAdapter extends ViewPagerFixed.Adapter {
        private final SparseArray<ScrollView> pages = new SparseArray<>();

        @Override
        public int getItemCount() {
            return TAB_COUNT;
        }

        @Override
        public int getItemViewType(int position) {
            return position;
        }

        @Override
        public View createView(int viewType) {
            ScrollView scroll = new ScrollView(getParentActivity());
            scroll.setVerticalScrollBarEnabled(false);
            LinearLayout root = new LinearLayout(getParentActivity());
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(0, 0, 0, AndroidUtilities.dp(28));
            scroll.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            scroll.getViewTreeObserver().addOnScrollChangedListener(() -> {
                for (int i = 0; i < root.getChildCount(); i++) {
                    root.getChildAt(i).invalidate();
                }
            });
            pages.put(viewType, scroll);
            return scroll;
        }

        @Override
        public void bindView(View view, int position, int viewType) {
            bindPage((ScrollView) view, position);
        }

        @Override
        public CharSequence getItemTitle(int position) {
            return tabTitle(position);
        }

        void refresh() {
            for (int i = 0; i < pages.size(); i++) {
                int key = pages.keyAt(i);
                bindPage(pages.valueAt(i), key);
            }
        }
    }

    @Override
    public View createView(Context context) {
        SealGramHubActivity.setupBar(actionBar, "SealGram", this::finishFragment);

        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackground(org.sealgram.ui.SealGlass.background());

        LinearLayout tabBar = new LinearLayout(context);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setGravity(Gravity.CENTER_VERTICAL);
        tabBar.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(6));

        for (int i = 0; i < TAB_COUNT; i++) {
            final int index = i;
            TextView pill = new TextView(context);
            pill.setText(tabTitle(i));
            pill.setTextSize(13);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setGravity(Gravity.CENTER);
            pill.setSingleLine(true);
            pill.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(9), AndroidUtilities.dp(4), AndroidUtilities.dp(9));
            pill.setOnClickListener(v -> {
                if (pager != null && pager.getCurrentPosition() != index) {
                    pager.scrollToPosition(index);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(AndroidUtilities.dp(3), 0, AndroidUtilities.dp(3), 0);
            tabBar.addView(pill, lp);
            pills[i] = pill;
        }
        page.addView(tabBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        pager = new ViewPagerFixed(context);
        adapter = new TabsAdapter();
        pager.setAdapter(adapter);
        pager.addOnTabAnimationUpdateListener(manual -> updatePills());
        page.addView(pager, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        fragmentView = page;
        updatePills();
        return page;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) {
            adapter.refresh();
            updatePills();
        }
    }

    private static String tabTitle(int index) {
        switch (index) {
            case TAB_INTERFACE:
                return SealGramI18n.t("InterfaceHeader");
            case TAB_TOOLS:
                return SealGramI18n.t("TabTools");
            case TAB_ABOUT:
                return SealGramI18n.t("TabAbout");
            case TAB_PRIVACY:
            default:
                return SealGramI18n.t("TabPrivacy");
        }
    }

    /** Smoothly morphs the four pills as the pager moves, instead of snapping. */
    private void updatePills() {
        if (pager == null) {
            return;
        }
        int accent = org.sealgram.ui.SealGlass.enabled() ? 0xFFFFFFFF : Theme.getColor(Theme.key_switchTrackChecked);
        int gray = org.sealgram.ui.SealGlass.SUB;
        for (int i = 0; i < TAB_COUNT; i++) {
            float a = pager.getPositionVisibility(i);
            TextView pill = pills[i];
            if (pill == null) {
                continue;
            }
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(AndroidUtilities.dp(18));
            bg.setColor(Color.argb((int) (255 * a), Color.red(accent), Color.green(accent), Color.blue(accent)));
            pill.setBackground(bg);
            pill.setTextColor(Color.rgb(
                    lerp(Color.red(gray), org.sealgram.ui.SealGlass.enabled() ? 12 : 255, a),
                    lerp(Color.green(gray), org.sealgram.ui.SealGlass.enabled() ? 12 : 255, a),
                    lerp(Color.blue(gray), org.sealgram.ui.SealGlass.enabled() ? 14 : 255, a)));
            // Cards move with the pager, so their blur has to follow.
            android.widget.ScrollView current = adapter == null ? null : adapter.pages.get(i);
            if (current != null && current.getChildCount() > 0) {
                ViewGroup content = (ViewGroup) current.getChildAt(0);
                for (int k = 0; k < content.getChildCount(); k++) {
                    content.getChildAt(k).invalidate();
                }
            }
            pill.setAlpha(0.72f + 0.28f * a);
        }
    }

    private static int lerp(int from, int to, float t) {
        return (int) (from + (to - from) * t);
    }

    private void bindPage(ScrollView scroll, int tab) {
        LinearLayout root;
        if (scroll.getChildCount() == 0) {
            root = new LinearLayout(scroll.getContext());
            root.setOrientation(LinearLayout.VERTICAL);
            scroll.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            root = (LinearLayout) scroll.getChildAt(0);
        }
        root.removeAllViews();
        Context context = root.getContext();
        addHero(context, root);
        switch (tab) {
            case TAB_INTERFACE:
                buildInterface(context, root);
                break;
            case TAB_TOOLS:
                buildTools(context, root);
                break;
            case TAB_ABOUT:
                buildAbout(context, root);
                break;
            case TAB_PRIVACY:
            default:
                buildPrivacy(context, root);
                break;
        }
    }

    private void addHero(Context context, LinearLayout root) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(16), AndroidUtilities.dp(18), AndroidUtilities.dp(16));

        int accent = Theme.getColor(Theme.key_switchTrackChecked);
        int dark = Color.rgb(
                Math.max(0, (int) (Color.red(accent) * 0.62f)),
                Math.max(0, (int) (Color.green(accent) * 0.62f)),
                Math.max(0, (int) (Color.blue(accent) * 0.62f)));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{accent, dark});
        bg.setCornerRadius(AndroidUtilities.dp(20));
        card.setBackground(bg);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(AndroidUtilities.dp(12), AndroidUtilities.dp(12), AndroidUtilities.dp(12), AndroidUtilities.dp(4));
        root.addView(card, cardParams);

        ImageView logo = new ImageView(context);
        logo.setImageResource(R.drawable.seal_ic_menu);
        logo.setColorFilter(0xFFFFFFFF);
        GradientDrawable logoBg = new GradientDrawable();
        logoBg.setColor(0x33FFFFFF);
        logoBg.setCornerRadius(AndroidUtilities.dp(14));
        logo.setBackground(logoBg);
        int pad = AndroidUtilities.dp(9);
        logo.setPadding(pad, pad, pad, pad);
        card.addView(logo, new LinearLayout.LayoutParams(AndroidUtilities.dp(54), AndroidUtilities.dp(54)));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textsParams.leftMargin = AndroidUtilities.dp(14);
        card.addView(texts, textsParams);

        TextView title = new TextView(context);
        title.setText("SealGram");
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFFFFFFFF);
        texts.addView(title);

        TextView subtitle = new TextView(context);
        subtitle.setText(SealGramI18n.t("HubHeroSubtitle"));
        subtitle.setTextSize(13);
        subtitle.setTextColor(0xCCFFFFFF);
        texts.addView(subtitle);

        TextView version = new TextView(context);
        String v = BuildVars.BUILD_VERSION_STRING == null ? "" : BuildVars.BUILD_VERSION_STRING;
        version.setText(SealGramI18n.t("HubVersionPrefix") + v);
        version.setTextSize(11);
        version.setTextColor(0x99FFFFFF);
        version.setPadding(0, AndroidUtilities.dp(3), 0, 0);
        texts.addView(version);
    }

    private void buildPrivacy(Context context, LinearLayout root) {
        SealGramHubActivity.header(context, root, SealGramI18n.t("PrivacyGhostMode"));
        LinearLayout ghost = SealGramHubActivity.card(context, root);
        SealGramHubActivity.toggle(context, ghost, R.drawable.ghost,
                SealGramI18n.t("PrivacyGhostMode"), SealGramI18n.t("PrivacyGhostModeDesc"),
                SealGhost.enabled(currentAccount), v -> SealGhost.setEnabled(currentAccount, v));
        SealGramHubActivity.row(context, ghost, R.drawable.msg_settings,
                SealGramI18n.t("PrivacyGhostSettings"), null,
                () -> presentFragment(new SealGhostSettingsActivity()));
        SpyPrivacyCard.build(context, root, this, currentAccount);
        SealGramHubActivity.header(context, root, SealGramI18n.t("GeoHeader"));
        LinearLayout geo = SealGramHubActivity.card(context, root);
        String geoCountry = SealGeoSpoof.countryTitle();
        SealGramHubActivity.row(context, geo, R.drawable.msg_location, SealGramI18n.t("GeoTitle"),
                (SealGeoSpoof.isActive() ? SealGramI18n.t("GeoOn") : SealGramI18n.t("GeoOff")) + (geoCountry != null ? " · " + geoCountry : ""),
                () -> presentFragment(new SealGeoSpoofActivity()));
        SealGramHubActivity.header(context, root, SealGramI18n.t("DeviceHeader"));
        LinearLayout device = SealGramHubActivity.card(context, root);
        String deviceLabel = SealDeviceSpoof.deviceLabel();
        String deviceSummary = SealDeviceSpoof.isEnabled() ? SealGramI18n.t("GeoOn") : SealGramI18n.t("GeoOff");
        if (deviceLabel != null) {
            deviceSummary += " · " + deviceLabel;
        }
        SealGramHubActivity.row(context, device, R.drawable.settings_devices, SealGramI18n.t("DeviceTitle"),
                deviceSummary,
                () -> presentFragment(new SealDeviceSpoofActivity()));
    }

    private void buildInterface(Context context, LinearLayout root) {
        SealGramHubActivity.header(context, root, SealGramI18n.t("InterfaceHeader"));
        LinearLayout ui = SealGramHubActivity.card(context, root);
        SealGramHubActivity.toggle(context, ui, SealGramI18n.t("HapticsTitle"), SealGramI18n.t("HapticsDesc"),
                SealFeatures.hapticsEnabled(), SealFeatures::setHapticsEnabled);
        SealGramHubActivity.toggle(context, ui, SealGramI18n.t("CameraTileTitle"), SealGramI18n.t("CameraTileDesc"),
                SealFeatures.cameraInPickerEnabled(), SealFeatures::setCameraInPickerEnabled);
        SealGramHubActivity.toggle(context, ui, SealGramI18n.t("SecondsTimeTitle"), SealGramI18n.t("SecondsTimeDesc"),
                SealFeatures.secondsInTimeEnabled(), enabled -> {
                    SealFeatures.setSecondsInTimeEnabled(enabled);
                    org.telegram.messenger.LocaleController.getInstance().recreateFormatters();
                });
        SealGramHubActivity.toggle(context, ui, SealGramI18n.t("StoriesTitle"), SealGramI18n.t("StoriesDesc"),
                SealFeatures.storiesEnabled(), SealFeatures::setStoriesEnabled);
        SealGramHubActivity.toggle(context, ui, SealGramI18n.t("GroupOnlineTitle"), SealGramI18n.t("GroupOnlineDesc"),
                SealFeatures.groupOnlineStatusEnabled(), SealFeatures::setGroupOnlineStatusEnabled);
        SealGramHubActivity.toggle(context, ui, SealGramI18n.t("FaceMaskRound"), SealGramI18n.t("FaceMaskRoundDesc"),
                org.sealgram.spy.SealFaceMask.enabled(),
                v -> org.telegram.messenger.SealGram.setPref("face_mask", v));
        SealGramHubActivity.toggle(context, ui, SealGramI18n.t("FaceMaskCalls"), SealGramI18n.t("FaceMaskCallsDesc"),
                org.sealgram.spy.SealFaceMask.enabledForCalls(),
                v -> org.telegram.messenger.SealGram.setPref("face_mask_calls", v));

        SealGramHubActivity.header(context, root, SealGramI18n.t("HubAppearance"));
        LinearLayout look = SealGramHubActivity.card(context, root);
        SealGramHubActivity.row(context, look, R.drawable.msg_palette, SealGramI18n.t("StyleTitle"), null,
                () -> presentFragment(new SealGramStyleActivity()));
    }

    private void buildTools(Context context, LinearLayout root) {
        SealGramHubActivity.header(context, root, SealGramI18n.t("TabTools"));
        LinearLayout tools = SealGramHubActivity.card(context, root);
        SealGramHubActivity.row(context, tools, R.drawable.msg_voice_unmuted, SealGramI18n.t("HubVoiceToText"), null,
                () -> presentFragment(new SealGramHubActivity.Page(4)));
        SealGramHubActivity.row(context, tools, R.drawable.msg_edit, SealGramI18n.t("HubAutoReply"), null,
                () -> presentFragment(new SealGramHubActivity.Page(5)));
        SealGramHubActivity.row(context, tools, R.drawable.msg_voicechat, SealGramI18n.t("VoiceTitle"), null,
                () -> presentFragment(new SealGramVoiceActivity()));
        SealGramHubActivity.row(context, tools, R.drawable.msg_instant, SealGramI18n.t("HubPlugins"), "Lua",
                () -> presentFragment(new SealPluginsActivity()));
        SealGramHubActivity.row(context, tools, R.drawable.msg_secret, "SealShield", null,
                () -> org.sealgram.guard.ShieldDialog.show(getParentActivity()));
    }

    private void buildAbout(Context context, LinearLayout root) {
        SealGramHubActivity.header(context, root, SealGramI18n.t("AccountHeader"));
        SealGramHubActivity.accountHeader(context, root, currentAccount);
        SealGramHubActivity.header(context, root, SealGramI18n.t("AboutHeader"));
        LinearLayout about = SealGramHubActivity.card(context, root);
        SealGramHubActivity.row(context, about, R.drawable.msg_link2, SealGramI18n.t("AboutSite"), "seal-hub.pages.dev",
                () -> Browser.openUrl(context, "https://seal-hub.pages.dev"));
        SealGramHubActivity.row(context, about, R.drawable.msg_channel, SealGramI18n.t("AboutChannel"), "@SealGramCHANNEL",
                () -> Browser.openUrl(context, "https://t.me/SealGramCHANNEL"));
        SealGramHubActivity.row(context, about, R.drawable.msg_discuss, SealGramI18n.t("AboutForum"), "@renewal_SealGram",
                () -> Browser.openUrl(context, "https://t.me/renewal_SealGram"));
        SealGramHubActivity.row(context, about, R.drawable.msg_invited, SealGramI18n.t("AboutReserve"), null,
                () -> Browser.openUrl(context, "https://t.me/+85tE-5_22aBkMGQy"));

        SealGramHubActivity.header(context, root, SealGramI18n.t("HubUpdates"));
        LinearLayout look = SealGramHubActivity.card(context, root);
        SealGramHubActivity.toggle(context, look, SealGramI18n.t("SealTheme"), SealGramI18n.t("SealThemeSub"),
                org.sealgram.ui.SealGlass.enabled(), value -> {
                    org.telegram.messenger.SealGram.setPref("seal_theme", value);
                    AndroidUtilities.runOnUIThread(() -> {
                        if (getParentLayout() != null) {
                            getParentLayout().rebuildAllFragmentViews(false, false);
                        }
                    }, 300);
                });
        LinearLayout updates = SealGramHubActivity.card(context, root);
        SealGramHubActivity.row(context, updates, R.drawable.msg_info, SealGramI18n.t("HubWhatsNew"), SealGramI18n.t("HubWhatsNewDesc"),
                () -> presentFragment(SealPluginDocsActivity.changelog()));
        SealGramHubActivity.row(context, updates, R.drawable.msg_retry, SealGramI18n.t("UpdCheckRow"), null,
                () -> org.sealgram.update.SealUpdateCheck.checkNow());
        String v = BuildVars.BUILD_VERSION_STRING == null ? "" : BuildVars.BUILD_VERSION_STRING;
        SealGramHubActivity.row(context, updates, R.drawable.msg_info, SealGramI18n.t("HubVersionPrefix") + v, SealGramI18n.t("UpdateCheckNow"),
                () -> org.sealgram.update.SealUpdateCheck.checkNow());
        SealGramHubActivity.row(context, updates, R.drawable.msg_channel, SealGramI18n.t("HubUpdateChannel"),
                SealGramI18n.t("HubUpdateChannelDesc").length() > 48
                        ? SealGramI18n.t("HubUpdateChannelDesc").substring(0, 48) + "…"
                        : SealGramI18n.t("HubUpdateChannelDesc"),
                () -> Browser.openUrl(context, "https://t.me/SealGramCHANNEL"));
        SealGramHubActivity.note(context, root, SealGramI18n.t("HubDisclaimer"));
    }
}
