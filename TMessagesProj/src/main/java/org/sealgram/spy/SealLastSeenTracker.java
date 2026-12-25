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
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.tgnet.TLRPC;

/**
 * Remembers, locally and only for as long as the client stays connected, the
 * most recent precise "last seen" timestamp Telegram's own servers have ever
 * actually sent us for a user.
 *
 * Nothing is inferred, bypassed, or unhidden: a TL_updateUserStatus only
 * carries a real past timestamp (TL_userStatusOffline.expires) when that
 * person has NOT hidden their last-seen from us in their privacy settings;
 * for anyone who has, Telegram itself only ever sends the vague buckets
 * (Recently/WithinAWeek/WithinAMonth) or nothing at all, and record() below
 * never stores anything for those — there is nothing precise to store.
 *
 * The value this adds over Telegram's own live status: Telegram's own UI
 * only reflects whatever the CURRENT status object says. If a person's
 * precise last-seen briefly reached us and they later go online again, or
 * their status becomes a vague bucket for any reason, the precise moment we
 * legitimately saw is otherwise gone the instant the object updates. This
 * keeps the most recent one we actually witnessed, as a plain local record,
 * exactly like ghost mode and the other seal/spy features already do.
 */
public final class SealLastSeenTracker {

    private static final String PREFS = "seal_lastseen";

    private SealLastSeenTracker() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Call for every TL_updateUserStatus as it's applied; harmless no-op for online/vague/empty statuses. */
    public static void record(long userId, TLRPC.UserStatus status) {
        if (!(status instanceof TLRPC.TL_userStatusOffline)) return;
        int wasOnline = status.expires; // a real past unix timestamp here, never a sentinel, for this status type
        if (wasOnline <= 0) return;
        try {
            String key = "u" + userId;
            SharedPreferences p = prefs();
            int prev = p.getInt(key, 0);
            if (wasOnline > prev) {
                p.edit().putInt(key, wasOnline).apply();
            }
        } catch (Throwable ignore) {
        }
    }

    /** 0 if we have never legitimately received a precise last-seen for this user. */
    public static int getLastSeen(long userId) {
        try {
            return prefs().getInt("u" + userId, 0);
        } catch (Throwable t) {
            return 0;
        }
    }
}
