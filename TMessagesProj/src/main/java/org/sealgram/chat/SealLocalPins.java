/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.chat;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicReferenceArray;

/** Pins that exist only inside SealGram: not sent to the server, no limit. */
public final class SealLocalPins {

    private static final AtomicReferenceArray<HashSet<Long>> SETS = new AtomicReferenceArray<>(16);

    private SealLocalPins() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("sealgram", Context.MODE_PRIVATE);
    }

    private static HashSet<Long> get(int account) {
        HashSet<Long> set = SETS.get(account);
        if (set != null) {
            return set;
        }
        set = new HashSet<>();
        final String raw = prefs().getString("local_pins_" + account, "");
        for (String part : raw.split(",")) {
            if (!part.isEmpty()) {
                try {
                    set.add(Long.parseLong(part));
                } catch (NumberFormatException ignore) {
                }
            }
        }
        SETS.set(account, set);
        return set;
    }

    public static boolean has(int account, long dialogId) {
        if (account < 0 || account >= SETS.length()) {
            return false;
        }
        return get(account).contains(dialogId);
    }

    /** Pins every given dialog if at least one is not pinned yet, otherwise unpins them all. Returns true when pinned. */
    public static boolean toggle(int account, List<Long> ids) {
        if (account < 0 || account >= SETS.length() || ids.isEmpty()) {
            return false;
        }
        final HashSet<Long> next = new HashSet<>(get(account));
        boolean pinAll = false;
        for (Long id : ids) {
            if (!next.contains(id)) {
                pinAll = true;
                break;
            }
        }
        for (Long id : ids) {
            if (pinAll) {
                next.add(id);
            } else {
                next.remove(id);
            }
        }
        SETS.set(account, next);
        final StringBuilder sb = new StringBuilder();
        for (Long id : new ArrayList<>(next)) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(id);
        }
        prefs().edit().putString("local_pins_" + account, sb.toString()).apply();
        return pinAll;
    }
}
