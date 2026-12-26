/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.ui;

import android.os.Build;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.sealgram.spy.SealDeviceSpoof;
import org.sealgram.spy.SealGeoSpoof;
import org.sealgram.spy.SealGhost;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.R;
import org.telegram.messenger.SealGramI18n;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.LayoutHelper;

import java.util.ArrayList;
import java.util.Collections;

/**
 * SealGram side panel. The layout follows the AyuGram/ExteraGram drawer:
 * 300 dp wide, 72 dp avatar, 48 dp menu rows with 24 dp icons, 15 sp bold text,
 * a 44 dp account card and theme-aware colours. All code is written on top of
 * the official Telegram sources.
 */
public class SealSidePanel extends FrameLayout {

    public interface Listener {
        void onArchive();

        void onNewGroup();

        void onSavedMessages();

        void onStories();

        void onContacts();

        void onSettings();

        void onProfile();

        void onProxy();

        void onThemeSettings();

        void onAddAccount();

        void onSwitchAccount(int account);

        void onGhostChanged(boolean enabled);

        void onGhostSettings();

        void onGeoChanged(boolean enabled);

        void onGeoSettings();

        void onDeviceChanged(boolean enabled);

        void onDeviceSettings();
    }

    private static final int COLOR_GREEN = 0xFF63E07F;
    private static final int COLOR_GREEN_BG = 0xFF16301D;
    private static final int COLOR_BLUE = 0xFF3E9BFF;

    private final int account;
    private final Listener listener;

    private final View scrim;
    private final FrameLayout panel;
    private final LinearLayout content;

    private final BackupImageView avatarView;
    private final TextView pingText;
    private final ImageView pingCheck;
    private final LinearLayout pingBox;
    private final FrameLayout themeButton;
    private final ImageView themeIcon;

    private final TextView nameView;
    private final TextView usernameView;
    private final ImageView chevronView;

    private final LinearLayout accountsBox;

    private TextView ghostTitle;
    private ImageView ghostIcon;
    private TextView geoTitle;
    private ImageView geoIcon;
    private TextView deviceTitle;
    private ImageView deviceIcon;
    private TextView archiveBadge;
    private TextView storiesBadge;

    private boolean accountsExpanded = true;
    private boolean opened;
    private int panelWidth;

    private int measuredPing = -1;
    private boolean lastProxyMode;
    private boolean pingInFlight;
    private long pingStarted;

    private final Runnable pingUpdater = new Runnable() {
        @Override
        public void run() {
            if (!opened) {
                return;
            }
            if (pingInFlight && System.currentTimeMillis() - pingStarted > 12_000) {
                pingInFlight = false;
                measuredPing = -1;
            }
            updatePing();
            requestPing();
            postDelayed(this, 4_000);
        }
    };

    public SealSidePanel(Context context, int account, Listener listener) {
        super(context);
        this.account = account;
        this.listener = listener;

        setVisibility(GONE);
        setClickable(true);

        scrim = new View(context);
        scrim.setOnClickListener(v -> close());
        addView(scrim, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        panel = new FrameLayout(context);
        panel.setBackgroundColor(color(Theme.key_windowBackgroundWhite));
        panel.setElevation(AndroidUtilities.dp(10));
        panel.setClickable(true);
        addView(panel, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.MATCH_PARENT, Gravity.LEFT));

        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(OVER_SCROLL_NEVER);
        panel.addView(scrollView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(
                0,
                topInset(),
                0,
                AndroidUtilities.dp(8)
        );
        scrollView.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ---- Header (160 dp) ----
        FrameLayout header = new FrameLayout(context);
        content.addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 160));

        avatarView = new BackupImageView(context);
        avatarView.setRoundRadius(AndroidUtilities.dp(36));
        avatarView.getImageReceiver().setCurrentAccount(account);
        avatarView.setOnClickListener(v -> {
            close();
            listener.onProfile();
        });
        header.addView(avatarView, LayoutHelper.createFrame(72, 72, Gravity.LEFT | Gravity.TOP, 16, 16, 0, 0));

        themeButton = new FrameLayout(context);
        themeButton.setBackground(roundRect(color(Theme.key_windowBackgroundWhiteGrayIcon) & 0x14FFFFFF, 18));
        themeButton.setOnClickListener(v -> toggleTheme(themeButton));
        themeButton.setOnLongClickListener(v -> {
            close();
            listener.onThemeSettings();
            return true;
        });
        header.addView(themeButton, LayoutHelper.createFrame(36, 36, Gravity.RIGHT | Gravity.TOP, 0, 16, 16, 0));

        themeIcon = new ImageView(context);
        themeIcon.setImageResource(R.drawable.menu_day_mode_24);
        themeIcon.setColorFilter(color(Theme.key_windowBackgroundWhiteGrayIcon));
        themeButton.addView(themeIcon, LayoutHelper.createFrame(24, 24, Gravity.CENTER));

        pingBox = new LinearLayout(context);
        pingBox.setOrientation(LinearLayout.HORIZONTAL);
        pingBox.setGravity(Gravity.CENTER_VERTICAL);
        pingBox.setPadding(AndroidUtilities.dp(10), 0, AndroidUtilities.dp(12), 0);
        pingBox.setBackground(pillBackground(COLOR_GREEN));
        pingBox.setVisibility(View.GONE);
        pingBox.setOnClickListener(v -> {
            close();
            listener.onProxy();
        });
        header.addView(pingBox, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, 36, Gravity.RIGHT | Gravity.TOP, 0, 16, 60, 0));

        pingCheck = new ImageView(context);
        pingCheck.setImageDrawable(dotDrawable(COLOR_GREEN));
        pingBox.addView(pingCheck, LayoutHelper.createLinear(8, 8, Gravity.CENTER_VERTICAL, 0, 0, 7, 0));

        pingText = new TextView(context);
        pingText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        pingText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        pingText.setTextColor(COLOR_GREEN);
        pingBox.addView(pingText, LayoutHelper.createLinear(
                LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL));

        nameView = new TextView(context);
        nameView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        nameView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        nameView.setTextColor(color(Theme.key_windowBackgroundWhiteBlackText));
        nameView.setSingleLine(true);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        nameView.setGravity(Gravity.CENTER_VERTICAL);
        nameView.setOnClickListener(v -> {
            close();
            listener.onProfile();
        });
        header.addView(nameView, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, 24, Gravity.LEFT | Gravity.TOP, 16, 100, 56, 0));

        usernameView = new TextView(context);
        usernameView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        usernameView.setTextColor(color(Theme.key_windowBackgroundWhiteGrayText2));
        usernameView.setSingleLine(true);
        usernameView.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(usernameView, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.LEFT | Gravity.TOP, 16, 126, 56, 0));

        chevronView = new ImageView(context);
        chevronView.setImageResource(R.drawable.arrow_more);
        chevronView.setColorFilter(color(Theme.key_windowBackgroundWhiteGrayIcon));
        chevronView.setRotation(180f);
        chevronView.setScaleType(ImageView.ScaleType.CENTER);
        chevronView.setOnClickListener(v -> toggleAccounts());
        header.addView(chevronView, LayoutHelper.createFrame(24, 24, Gravity.RIGHT | Gravity.TOP, 0, 100, 16, 0));

        // ---- Account card ----
        accountsBox = new LinearLayout(context);
        accountsBox.setOrientation(LinearLayout.VERTICAL);
        accountsBox.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(4), AndroidUtilities.dp(4), AndroidUtilities.dp(4));
        accountsBox.setBackground(roundRect(color(Theme.key_windowBackgroundGray), 16));
        content.addView(accountsBox, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT,
                AndroidUtilities.dp(12), 0, AndroidUtilities.dp(12), 0));

        // ---- Menu ----
        LinearLayout menu = new LinearLayout(context);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(0, AndroidUtilities.dp(8), 0, 0);
        content.addView(menu, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        archiveBadge = addRow(menu, R.drawable.msg_archive, org.telegram.messenger.LocaleController.getString(R.string.ArchivedChats), false, () -> {
            close();
            listener.onArchive();
        });
        addRow(menu, R.drawable.outline_groups_24, org.telegram.messenger.LocaleController.getString(R.string.NewGroup), false, () -> {
            close();
            listener.onNewGroup();
        });
        addRow(menu, R.drawable.outline_saved_24, org.telegram.messenger.LocaleController.getString(R.string.SavedMessages), false, () -> {
            close();
            listener.onSavedMessages();
        });
        storiesBadge = addRow(menu, R.drawable.msg_menu_stories, SealGramI18n.t("SideFeed"), false, () -> {
            close();
            listener.onStories();
        });
        addGhostRow(menu);
        addGeoSpoofRow(menu);
        addDeviceSpoofRow(menu);

        View divider = new View(context);
        divider.setBackgroundColor(color(Theme.key_divider));
        menu.addView(divider, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, 1, 0, 12, 8, 12, 8));

        addRow(menu, R.drawable.msg_contacts, org.telegram.messenger.LocaleController.getString(R.string.Contacts), false, () -> {
            close();
            listener.onContacts();
        });
        addRow(menu, R.drawable.msg_settings, org.telegram.messenger.LocaleController.getString(R.string.Settings), false, () -> {
            close();
            listener.onSettings();
        });

        refreshContent();
    }

    private void addGhostRow(LinearLayout menu) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(AndroidUtilities.dp(20), 0, AndroidUtilities.dp(16), 0);
        row.setBackground(rowBackground());
        row.setClickable(true);
        row.setFocusable(true);

        ghostIcon = new ImageView(getContext());
        ghostIcon.setImageResource(R.drawable.ghost);
        ghostIcon.setColorFilter(color(Theme.key_windowBackgroundWhiteGrayIcon));
        row.addView(ghostIcon, LayoutHelper.createLinear(24, 24, Gravity.CENTER_VERTICAL));

        ghostTitle = new TextView(getContext());
        ghostTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        ghostTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        ghostTitle.setTextColor(color(Theme.key_windowBackgroundWhiteBlackText));
        ghostTitle.setSingleLine(true);
        ghostTitle.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(ghostTitle, LayoutHelper.createLinear(
                0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 24, 0, 8, 0));

        row.setOnClickListener(v -> {
            boolean enabled = !SealGhost.enabled(account);
            SealGhost.setEnabled(account, enabled);
            org.telegram.messenger.Utilities.globalQueue.postRunnable(org.sealgram.plugins.SealPlugins::syncGhost);
            org.telegram.messenger.NotificationCenter.getInstance(account).postNotificationName(
                    org.telegram.messenger.NotificationCenter.updateInterfaces, org.telegram.messenger.MessagesController.UPDATE_MASK_STATUS);
            updateGhostRow();
            listener.onGhostChanged(enabled);
        });
        row.setOnLongClickListener(v -> {
            close();
            listener.onGhostSettings();
            return true;
        });
        menu.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 48));
    }

    private void updateGhostRow() {
        if (ghostTitle == null || ghostIcon == null) {
            return;
        }
        boolean enabled = SealGhost.enabled(account);
        ghostTitle.setText(SealGramI18n.t(enabled ? "SideGhostOff" : "SideGhostOn"));
        ghostIcon.setColorFilter(enabled ? color(Theme.key_featuredStickers_addButton) : color(Theme.key_windowBackgroundWhiteGrayIcon));
    }

    private void addGeoSpoofRow(LinearLayout menu) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(AndroidUtilities.dp(20), 0, AndroidUtilities.dp(16), 0);
        row.setBackground(rowBackground());
        row.setClickable(true);
        row.setFocusable(true);

        geoIcon = new ImageView(getContext());
        geoIcon.setImageResource(R.drawable.msg_location);
        geoIcon.setColorFilter(color(Theme.key_windowBackgroundWhiteGrayIcon));
        row.addView(geoIcon, LayoutHelper.createLinear(24, 24, Gravity.CENTER_VERTICAL));

        geoTitle = new TextView(getContext());
        geoTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        geoTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        geoTitle.setTextColor(color(Theme.key_windowBackgroundWhiteBlackText));
        geoTitle.setSingleLine(true);
        geoTitle.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(geoTitle, LayoutHelper.createLinear(
                0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 24, 0, 8, 0));

        row.setOnClickListener(v -> {
            boolean enabled;
            if (SealGeoSpoof.isActive()) {
                SealGeoSpoof.setActive(false);
                enabled = false;
            } else {
                if (!SealGeoSpoof.hasTarget()) {
                    SealGeoSpoof.activateRandom();
                } else {
                    SealGeoSpoof.setActive(true);
                }
                enabled = true;
            }
            updateSpoofRows();
            listener.onGeoChanged(enabled);
        });
        row.setOnLongClickListener(v -> {
            close();
            listener.onGeoSettings();
            return true;
        });
        menu.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 48));
    }

    private void addDeviceSpoofRow(LinearLayout menu) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(AndroidUtilities.dp(20), 0, AndroidUtilities.dp(16), 0);
        row.setBackground(rowBackground());
        row.setClickable(true);
        row.setFocusable(true);

        deviceIcon = new ImageView(getContext());
        deviceIcon.setImageResource(R.drawable.settings_devices);
        deviceIcon.setColorFilter(color(Theme.key_windowBackgroundWhiteGrayIcon));
        row.addView(deviceIcon, LayoutHelper.createLinear(24, 24, Gravity.CENTER_VERTICAL));

        deviceTitle = new TextView(getContext());
        deviceTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        deviceTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        deviceTitle.setTextColor(color(Theme.key_windowBackgroundWhiteBlackText));
        deviceTitle.setSingleLine(true);
        deviceTitle.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(deviceTitle, LayoutHelper.createLinear(
                0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 24, 0, 8, 0));

        row.setOnClickListener(v -> {
            if (SealDeviceSpoof.isEnabled()) {
                SealDeviceSpoof.setEnabled(false);
                updateSpoofRows();
                listener.onDeviceChanged(false);
            } else if (SealDeviceSpoof.hasSelection()) {
                SealDeviceSpoof.setEnabled(true);
                updateSpoofRows();
                listener.onDeviceChanged(true);
            } else {
                // No device chosen yet: never pick a random model silently from the side panel.
                close();
                listener.onDeviceSettings();
            }
        });
        row.setOnLongClickListener(v -> {
            close();
            listener.onDeviceSettings();
            return true;
        });
        menu.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 48));
    }

    private void updateSpoofRows() {
        boolean geo = SealGeoSpoof.isActive();
        if (geoTitle != null && geoIcon != null) {
            geoTitle.setText(SealGramI18n.t("SideGeo") + " · " + SealGramI18n.t(geo ? "GeoOn" : "GeoOff"));
            geoIcon.setColorFilter(geo ? color(Theme.key_featuredStickers_addButton) : color(Theme.key_windowBackgroundWhiteGrayIcon));
        }
        boolean device = SealDeviceSpoof.isEnabled();
        if (deviceTitle != null && deviceIcon != null) {
            deviceTitle.setText(SealGramI18n.t("SideDevice") + " · " + SealGramI18n.t(device ? "GeoOn" : "GeoOff"));
            deviceIcon.setColorFilter(device ? color(Theme.key_featuredStickers_addButton) : color(Theme.key_windowBackgroundWhiteGrayIcon));
        }
    }

    private TextView addRow(LinearLayout parent, int iconRes, String title, boolean accent, Runnable action) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(AndroidUtilities.dp(20), 0, AndroidUtilities.dp(16), 0);
        row.setBackground(rowBackground());
        row.setClickable(true);
        row.setFocusable(true);

        ImageView icon = new ImageView(getContext());
        icon.setImageResource(iconRes);
        icon.setColorFilter(accent ? color(Theme.key_featuredStickers_addButton) : color(Theme.key_windowBackgroundWhiteGrayIcon));
        row.addView(icon, LayoutHelper.createLinear(24, 24, Gravity.CENTER_VERTICAL));

        TextView text = new TextView(getContext());
        text.setText(title);
        text.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setTextColor(color(Theme.key_windowBackgroundWhiteBlackText));
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(text, LayoutHelper.createLinear(
                0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 24, 0, 8, 0));

        TextView badge = new TextView(getContext());
        badge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        badge.setTextColor(color(Theme.key_windowBackgroundWhiteBlackText));
        badge.setGravity(Gravity.CENTER);
        badge.setMinWidth(AndroidUtilities.dp(20));
        badge.setPadding(AndroidUtilities.dp(6), 0, AndroidUtilities.dp(6), 0);
        badge.setBackground(roundRect(color(Theme.key_windowBackgroundWhiteGrayIcon) & 0x22FFFFFF, 10));
        badge.setVisibility(GONE);
        row.addView(badge, LayoutHelper.createLinear(
                LayoutHelper.WRAP_CONTENT, 20, Gravity.CENTER_VERTICAL));

        row.setOnClickListener(v -> action.run());
        parent.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 48));
        return badge;
    }

    private void toggleAccounts() {
        accountsExpanded = !accountsExpanded;
        accountsBox.setVisibility(accountsExpanded ? VISIBLE : GONE);
        chevronView.animate().rotation(accountsExpanded ? 180f : 0f).setDuration(180).start();
        if (accountsExpanded) {
            rebuildAccounts();
        }
    }

    private ArrayList<Integer> savedOrder() {
        ArrayList<Integer> list = new ArrayList<>();
        try {
            String raw = org.telegram.messenger.SealGram.stringPref("account_order", "");
            if (raw != null && !raw.isEmpty()) {
                for (String part : raw.split(",")) {
                    list.add(Integer.parseInt(part.trim()));
                }
            }
        } catch (Throwable ignore) {
        }
        return list;
    }


    private boolean dragging;
    private float dragDownRawY;
    private int dragTarget;

    private void setupDrag(final View row, final ArrayList<Integer> accounts, final int index) {
        final int count = accounts.size();
        row.setOnLongClickListener(v -> {
            if (count < 2) {
                return false;
            }
            dragging = true;
            dragTarget = index;
            row.setTranslationZ(AndroidUtilities.dp(10));
            row.setAlpha(0.92f);
            row.setScaleX(1.03f);
            row.setScaleY(1.03f);
            if (row.getParent() != null) {
                row.getParent().requestDisallowInterceptTouchEvent(true);
            }
            return true;
        });
        row.setOnTouchListener((v, ev) -> {
            if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
                dragDownRawY = ev.getRawY();
                dragging = false;
                return false;
            }
            if (!dragging) {
                return false;
            }
            int height = Math.max(row.getHeight(), AndroidUtilities.dp(44));
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_MOVE: {
                    float dy = ev.getRawY() - dragDownRawY;
                    float min = -index * height;
                    float max = (count - 1 - index) * height;
                    dy = Math.max(min, Math.min(max, dy));
                    row.setTranslationY(dy);
                    int target = Math.max(0, Math.min(count - 1, index + Math.round(dy / height)));
                    if (target != dragTarget) {
                        dragTarget = target;
                        for (int j = 0; j < count; j++) {
                            if (j == index) {
                                continue;
                            }
                            View other = accountsBox.getChildAt(j);
                            if (other == null) {
                                continue;
                            }
                            float shift = 0;
                            if (index < target && j > index && j <= target) {
                                shift = -height;
                            } else if (index > target && j >= target && j < index) {
                                shift = height;
                            }
                            other.animate().translationY(shift).setDuration(140).start();
                        }
                        row.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    dragging = false;
                    boolean cancel = ev.getActionMasked() == MotionEvent.ACTION_CANCEL;
                    if (!cancel && dragTarget != index) {
                        ArrayList<Integer> order = new ArrayList<>(accounts);
                        int moved = order.remove(index);
                        order.add(dragTarget, moved);
                        StringBuilder raw = new StringBuilder();
                        for (int a = 0; a < order.size(); a++) {
                            if (a > 0) {
                                raw.append(',');
                            }
                            raw.append(order.get(a));
                        }
                        org.telegram.messenger.SealGram.setStringPref("account_order", raw.toString());
                    }
                    rebuildAccounts();
                    return true;
                }
                default:
                    return true;
            }
        });
    }

    private void rebuildAccounts() {
        accountsBox.removeAllViews();

        final ArrayList<Integer> accounts = new ArrayList<>();
        for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
            if (UserConfig.getInstance(a).isClientActivated()) {
                accounts.add(a);
            }
        }
        Collections.sort(accounts, (o1, o2) -> Long.compare(
                UserConfig.getInstance(o1).loginTime, UserConfig.getInstance(o2).loginTime));
        final ArrayList<Integer> saved = savedOrder();
        Collections.sort(accounts, (o1, o2) -> {
            int i1 = saved.indexOf(o1);
            int i2 = saved.indexOf(o2);
            return Integer.compare(i1 < 0 ? Integer.MAX_VALUE : i1, i2 < 0 ? Integer.MAX_VALUE : i2);
        });

        for (int a = 0; a < accounts.size(); a++) {
            final int acc = accounts.get(a);
            View accountRow = createAccountRow(acc, acc == account);
            setupDrag(accountRow, accounts, a);
            accountsBox.addView(accountRow, LayoutHelper.createLinear(
                    LayoutHelper.MATCH_PARENT, 44));
        }

        LinearLayout addRow = new LinearLayout(getContext());
        addRow.setOrientation(LinearLayout.HORIZONTAL);
        addRow.setGravity(Gravity.CENTER_VERTICAL);
        addRow.setPadding(AndroidUtilities.dp(8), 0, AndroidUtilities.dp(12), 0);
        addRow.setBackground(rowBackground());
        addRow.setClickable(true);
        addRow.setFocusable(true);

        FrameLayout plus = new FrameLayout(getContext());
        plus.setBackground(circle(color(Theme.key_featuredStickers_addButton)));
        TextView plusText = new TextView(getContext());
        plusText.setText("+");
        plusText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
        plusText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        plusText.setTextColor(color(Theme.key_featuredStickers_buttonText));
        plusText.setGravity(Gravity.CENTER);
        plus.addView(plusText, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.CENTER));
        addRow.addView(plus, LayoutHelper.createLinear(34, 34, Gravity.CENTER_VERTICAL));

        TextView addText = new TextView(getContext());
        addText.setText(org.telegram.messenger.LocaleController.getString(R.string.AddAccount));
        addText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        addText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        addText.setTextColor(color(Theme.key_windowBackgroundWhiteBlackText));
        addRow.addView(addText, LayoutHelper.createLinear(
                0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 12, 0, 8, 0));

        addRow.setOnClickListener(v -> {
            close();
            listener.onAddAccount();
        });
        accountsBox.addView(addRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 44));
    }

    private View createAccountRow(final int acc, boolean selected) {
        final TLRPC.User user = UserConfig.getInstance(acc).getCurrentUser();

        FrameLayout row = new FrameLayout(getContext());
        row.setBackground(rowBackground());

        FrameLayout avatarContainer = new FrameLayout(getContext()) {
            private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            protected void dispatchDraw(Canvas canvas) {
                if (selected) {
                    ringPaint.setStyle(Paint.Style.STROKE);
                    ringPaint.setStrokeWidth(AndroidUtilities.dp(1.66f));
                    ringPaint.setColor(color(Theme.key_featuredStickers_addButton));
                    canvas.drawCircle(getWidth() / 2f, getHeight() / 2f, AndroidUtilities.dp(18), ringPaint);
                }
                super.dispatchDraw(canvas);
            }
        };
        row.addView(avatarContainer, LayoutHelper.createFrame(38, 38, Gravity.LEFT | Gravity.CENTER_VERTICAL, 5, 0, 0, 0));

        BackupImageView avatar = new BackupImageView(getContext());
        avatar.setRoundRadius(AndroidUtilities.dp(16));
        avatar.getImageReceiver().setCurrentAccount(acc);
        AvatarDrawable avatarDrawable = new AvatarDrawable();
        avatarDrawable.setInfo(user);
        avatar.setForUserOrChat(user, avatarDrawable);
        if (selected) {
            avatar.setScaleX(0.84f);
            avatar.setScaleY(0.84f);
        }
        avatarContainer.addView(avatar, LayoutHelper.createFrame(32, 32, Gravity.CENTER));

        TextView name = new TextView(getContext());
        name.setText(UserObject.getUserName(user));
        name.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        name.setTextColor(color(Theme.key_windowBackgroundWhiteBlackText));
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(name, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT,
                Gravity.LEFT | Gravity.CENTER_VERTICAL, 54, 0, 12, 0));

        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> {
            if (acc != account) {
                close();
                listener.onSwitchAccount(acc);
            }
        });
        return row;
    }

    private void refreshContent() {
        TLRPC.User user = UserConfig.getInstance(account).getCurrentUser();
        if (user != null) {
            AvatarDrawable drawable = new AvatarDrawable();
            drawable.setInfo(user);
            avatarView.setForUserOrChat(user, drawable);
            nameView.setText(UserObject.getUserName(user));
            String username = UserObject.getPublicUsername(user);
            if (!TextUtils.isEmpty(username)) {
                usernameView.setText("@" + username);
                usernameView.setVisibility(VISIBLE);
            } else {
                usernameView.setVisibility(GONE);
            }
        }

        boolean dark = Theme.isCurrentThemeDark();
        themeIcon.setImageResource(dark ? R.drawable.menu_day_mode_24 : R.drawable.menu_night_mode_24);
        themeIcon.setColorFilter(color(Theme.key_windowBackgroundWhiteGrayIcon));
        themeButton.setBackground(roundRect(color(Theme.key_windowBackgroundWhiteGrayIcon) & 0x14FFFFFF, 18));

        nameView.setTextColor(color(Theme.key_windowBackgroundWhiteBlackText));
        usernameView.setTextColor(color(Theme.key_windowBackgroundWhiteGrayText2));
        chevronView.setColorFilter(color(Theme.key_windowBackgroundWhiteGrayIcon));
        panel.setBackgroundColor(color(Theme.key_windowBackgroundWhite));
        accountsBox.setBackground(roundRect(color(Theme.key_windowBackgroundGray), 16));

        if (accountsExpanded) {
            rebuildAccounts();
        }
        updateGhostRow();
        updateSpoofRows();
        updatePing();
        updateCounters();
    }

    private void updateCounters() {
        int archive = 0;
        int stories = 0;
        try {
            archive = MessagesStorage.getInstance(account).getArchiveUnreadCount();
        } catch (Throwable ignore) {
        }
        try {
            stories = MessagesController.getInstance(account).getStoriesController().getTotalStoriesCount(false);
        } catch (Throwable ignore) {
        }
        setBadge(archiveBadge, archive);
        setBadge(storiesBadge, stories);
    }

    private void setBadge(TextView badge, int count) {
        if (badge == null) {
            return;
        }
        if (count > 0) {
            badge.setText(count > 999 ? "999+" : String.valueOf(count));
            badge.setVisibility(VISIBLE);
        } else {
            badge.setText("");
            badge.setVisibility(GONE);
        }
    }

    private void syncPingMode() {
        boolean proxy = org.telegram.messenger.SharedConfig.isProxyEnabled();
        if (proxy != lastProxyMode) {
            lastProxyMode = proxy;
            measuredPing = -1;
            pingInFlight = false;
        }
    }

    private void requestPing() {
        syncPingMode();
        if (pingInFlight || !opened) {
            return;
        }
        pingInFlight = true;
        pingStarted = System.currentTimeMillis();
        final long started = pingStarted;
        final org.telegram.messenger.SharedConfig.ProxyInfo proxyInfo = lastProxyMode ? org.telegram.messenger.SharedConfig.currentProxy : null;
        if (proxyInfo != null) {
            try {
                ConnectionsManager.getInstance(account).checkProxy(proxyInfo.settings, time -> AndroidUtilities.runOnUIThread(() -> {
                    if (!pingInFlight) {
                        return;
                    }
                    pingInFlight = false;
                    proxyInfo.availableCheckTime = android.os.SystemClock.elapsedRealtime();
                    proxyInfo.checking = false;
                    if (time <= 0) {
                        proxyInfo.available = false;
                        proxyInfo.ping = 0;
                        measuredPing = -1;
                    } else {
                        proxyInfo.available = true;
                        proxyInfo.ping = time;
                        measuredPing = (int) time;
                    }
                    updatePing();
                }));
            } catch (Throwable t) {
                pingInFlight = false;
            }
            return;
        }
        try {
            ConnectionsManager.getInstance(account).sendRequest(new TLRPC.TL_help_getNearestDc(), (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                if (!pingInFlight) {
                    return;
                }
                pingInFlight = false;
                long elapsed = System.currentTimeMillis() - started;
                if (error == null && response != null && elapsed > 0 && elapsed <= 10_000) {
                    measuredPing = measuredPing > 0 ? (int) ((measuredPing + elapsed) / 2) : (int) elapsed;
                } else if (elapsed > 10_000) {
                    measuredPing = -1;
                }
                updatePing();
            }));
        } catch (Throwable t) {
            pingInFlight = false;
        }
    }

    private int topInset() {
        int inset = AndroidUtilities.statusBarHeight;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 23) {
                android.view.WindowInsets insets = getRootWindowInsets();
                if (insets != null) {
                    inset = Math.max(inset, insets.getSystemWindowInsetTop());
                }
            }
            if (inset <= 0) {
                int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
                if (id > 0) {
                    inset = getResources().getDimensionPixelSize(id);
                }
            }
        } catch (Throwable ignore) {
        }
        return inset;
    }

    private void applyInsets() {
        if (content == null) {
            return;
        }
        int top = topInset();
        if (content.getPaddingTop() != top) {
            content.setPadding(0, top, 0, content.getPaddingBottom());
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        applyInsets();
        requestApplyInsets();
    }

    @Override
    public android.view.WindowInsets onApplyWindowInsets(android.view.WindowInsets insets) {
        applyInsets();
        return super.onApplyWindowInsets(insets);
    }

    private static android.graphics.drawable.GradientDrawable pillBackground(int color) {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor((color & 0x00FFFFFF) | 0x26000000);
        g.setCornerRadius(AndroidUtilities.dp(18));
        g.setStroke(AndroidUtilities.dp(1), (color & 0x00FFFFFF) | 0x66000000);
        return g;
    }

    private static android.graphics.drawable.GradientDrawable dotDrawable(int color) {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    private void updatePing() {
        syncPingMode();
        int ping = measuredPing;
        if (ping <= 0) {
            try {
                ping = ConnectionsManager.native_getCurrentPingTime(account);
            } catch (Throwable t) {
                ping = -1;
            }
        }
        if (ping <= 0) {
            pingBox.setVisibility(View.GONE);
            return;
        }
        pingBox.setVisibility(View.VISIBLE);
        final int statusColor;
        final int backgroundColor;
        if (ping <= 200) {
            statusColor = COLOR_GREEN;
            backgroundColor = COLOR_GREEN_BG;
        } else if (ping <= 500) {
            statusColor = 0xFFFFC857;
            backgroundColor = 0xFF33280F;
        } else {
            statusColor = 0xFFFF8A80;
            backgroundColor = 0xFF351B1B;
        }
        pingText.setText((lastProxyMode ? "Proxy \u00B7 " : "") + ping + " " + SealGramI18n.t("UnitMs"));
        pingText.setTextColor(statusColor);
        pingCheck.setImageDrawable(dotDrawable(statusColor));
        pingBox.setBackground(pillBackground(statusColor));
    }

    private void toggleTheme(View from) {
        try {
            boolean toDark = !Theme.isCurrentThemeDark();
            Theme.ThemeInfo target;
            if (toDark) {
                target = Theme.getCurrentNightTheme();
                if (target == null) {
                    target = Theme.getTheme("Dark Blue");
                }
            } else {
                SharedPreferences preferences = ApplicationLoader.applicationContext
                        .getSharedPreferences("themeconfig", Context.MODE_PRIVATE);
                String dayThemeName = preferences.getString("lastDayTheme", "Blue");
                target = Theme.getTheme(dayThemeName);
                if (target == null || target.isDark()) {
                    target = Theme.getTheme("Blue");
                }
            }
            if (target != null) {
                Theme.switchThemeWithReveal(target, toDark, -1, from);
            }
        } catch (Throwable ignore) {
        }
    }

    public boolean isOpen() {
        return opened;
    }

    public void open() {
        if (opened) {
            return;
        }
        opened = true;
        refreshContent();
        setVisibility(VISIBLE);
        blurBehind(true);
        // Keep the last rows above the system navigation buttons.
        panel.setPadding(0, 0, 0, bottomInset());

        if (panelWidth <= 0) {
            panelWidth = calculatePanelWidth(getWidth());
        }
        panel.setTranslationX(-panelWidth);
        panel.animate()
                .translationX(0)
                .setDuration(250)
                .setInterpolator(new DecelerateInterpolator())
                .start();
        scrim.setBackgroundColor(0x99000000);
        scrim.setAlpha(0f);
        scrim.animate().alpha(1f).setDuration(200).start();
        removeCallbacks(pingUpdater);
        requestPing();
        postDelayed(pingUpdater, 4_000);
    }

    /** Real frosted glass: the screen under the panel is blurred while it is open (Android 12+). */
    private void blurBehind(boolean on) {
        if (Build.VERSION.SDK_INT < 31 || !(getParent() instanceof ViewGroup)) return;
        final ViewGroup parent = (ViewGroup) getParent();
        final float radius = AndroidUtilities.dp(14);
        for (int i = 0; i < parent.getChildCount(); i++) {
            final View child = parent.getChildAt(i);
            if (child != this) {
                child.setRenderEffect(on && SealGlass.enabled()
                        ? android.graphics.RenderEffect.createBlurEffect(radius, radius, android.graphics.Shader.TileMode.CLAMP) : null);
            }
        }
    }

    private int bottomInset() {
        int inset = AndroidUtilities.navigationBarHeight;
        if (Build.VERSION.SDK_INT >= 23 && getRootWindowInsets() != null) {
            inset = Math.max(inset, Math.max(getRootWindowInsets().getSystemWindowInsetBottom(),
                    getRootWindowInsets().getStableInsetBottom()));
        }
        // The panel may already end above the buttons; then no extra space is needed.
        final int[] at = new int[2];
        final View area = getParent() instanceof View ? (View) getParent() : getRootView();
        area.getLocationOnScreen(at);
        final android.util.DisplayMetrics screen = new android.util.DisplayMetrics();
        ((android.view.WindowManager) getContext().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(screen);
        final int below = Math.max(0, screen.heightPixels - (at[1] + area.getHeight()));
        return Math.max(0, inset - below);
    }

    public void close() {
        if (!opened) {
            return;
        }
        opened = false;
        blurBehind(false);
        removeCallbacks(pingUpdater);
        panel.animate()
                .translationX(-Math.max(panelWidth, AndroidUtilities.dp(300)))
                .setDuration(220)
                .setInterpolator(new DecelerateInterpolator())
                .start();
        scrim.animate().alpha(0f).setDuration(180).withEndAction(() -> {
            if (!opened) {
                setVisibility(GONE);
            }
        }).start();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        opened = false;
        pingInFlight = false;
        removeCallbacks(pingUpdater);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        panelWidth = calculatePanelWidth(width);
        ViewGroup.LayoutParams lp = panel.getLayoutParams();
        if (lp.width != panelWidth) {
            lp.width = panelWidth;
            panel.setLayoutParams(lp);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    private int calculatePanelWidth(int width) {
        return Math.min(AndroidUtilities.dp(300), width - AndroidUtilities.dp(56));
    }

    private int color(int key) {
        if (SealGlass.enabled()) {
            if (key == Theme.key_windowBackgroundWhite) {
                return Build.VERSION.SDK_INT >= 31 ? 0xB80E0E12 : 0xF00E0E12;
            }
            if (key == Theme.key_windowBackgroundWhiteBlackText) return 0xFFF5F5F7;
            if (key == Theme.key_windowBackgroundWhiteGrayText || key == Theme.key_windowBackgroundWhiteGrayIcon) return 0xFF9C9CA6;
        }
        return Theme.getColor(key);
    }

    private static GradientDrawable roundRect(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(AndroidUtilities.dp(radiusDp));
        return drawable;
    }

    private static GradientDrawable circle(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);
        return drawable;
    }

    private StateListDrawable rowBackground() {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, roundRect(color(Theme.key_listSelector), 12));
        states.addState(new int[]{}, roundRect(0x00000000, 12));
        return states;
    }
}
