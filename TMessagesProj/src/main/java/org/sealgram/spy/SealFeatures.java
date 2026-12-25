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

/**
 * SealGram privacy features implemented on top of the official Telegram source.
 * No third-party client code is used: everything here is original.
 */
public final class SealFeatures {

    private SealFeatures() {
    }

    /** Keep messages that the peer deletes ("delete for everyone") on this device. */
    public static boolean keepDeleted() {
        return SealGram.pref("keep_deleted", true);
    }

    /** Also copy the real photo/video/document bytes of deleted messages into the archive. */
    public static boolean keepMedia() {
        return SealGram.pref("keep_media", true);
    }

    public static void setKeepMedia(boolean enabled) {
        SealGram.setPref("keep_media", enabled);
    }

    /** View-once / self-destructing media can be opened again and is not removed. */
    public static boolean oneViewUnlimited() {
        return SealGram.pref("one_view_unlimited", true);
    }

    /** Save view-once media to the gallery when it is opened. */
    public static boolean saveOneView() {
        return SealGram.pref("save_one_view", true);
    }

    /** Allow screenshots in secret chats and the media viewer. */
    public static boolean allowScreenshots() {
        return SealGram.pref("allow_screenshots", true);
    }

    /** Allow forwarding/copying content from protected chats. */
    public static boolean allowForward() {
        return SealGram.pref("allow_forward", true);
    }

    /** Ghost mode: do not report online, typing, read receipts or story reads. */
    public static boolean ghost() {
        return SealGhost.enabled(org.telegram.messenger.UserConfig.selectedAccount);
    }

    /** Global switch for every in-app haptic tap/feedback (AndroidUtilities.vibrate/vibrateCursor). */
    public static boolean hapticsEnabled() {
        return SealGram.pref("haptics_enabled", true);
    }

    public static void setHapticsEnabled(boolean enabled) {
        SealGram.setPref("haptics_enabled", enabled);
    }

    /** Whether the live camera tile shows up as the first item in the photo/video picker. */
    public static boolean cameraInPickerEnabled() {
        return SealGram.pref("camera_in_picker", true);
    }

    public static void setCameraInPickerEnabled(boolean enabled) {
        SealGram.setPref("camera_in_picker", enabled);
    }

    /** Show seconds in message/chat timestamps, not just hours:minutes. */
    public static boolean secondsInTimeEnabled() {
        return SealGram.pref("seconds_in_time", false);
    }

    public static void setSecondsInTimeEnabled(boolean enabled) {
        SealGram.setPref("seconds_in_time", enabled);
    }

    /** The stories strip at the top of the chat list. */
    public static boolean storiesEnabled() {
        return SealGram.pref("stories_enabled", true);
    }

    public static void setStoriesEnabled(boolean enabled) {
        SealGram.setPref("stories_enabled", enabled);
    }

    /** In a group's member list, show each member's real online/offline status instead of their joined date. */
    public static boolean groupOnlineStatusEnabled() {
        return SealGram.pref("group_online_status", true);
    }

    public static void setGroupOnlineStatusEnabled(boolean enabled) {
        SealGram.setPref("group_online_status", enabled);
    }
}
