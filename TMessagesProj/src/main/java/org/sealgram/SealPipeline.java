/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.sealgram.crypt.SealCrypt;
import org.sealgram.grammar.AutoGrammar;

public final class SealPipeline {
    private static final Pattern RAW = Pattern.compile("^\\.raw\\s+(.+)$", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);

    private SealPipeline() {
    }

    private static Object get(Object o, String name) {
        try {
            return o.getClass().getField(name).get(o);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void set(Object o, String name, Object v) {
        try {
            o.getClass().getField(name).set(o, v);
        } catch (Throwable ignored) {
        }
    }

    /** returns true when the message must not be sent */
    public static boolean onSend(Object params) {
        Object marker = get(params, "params");
        if (marker instanceof java.util.Map && "1".equals(((java.util.Map<?, ?>) marker).get("seal_copy"))) {
            return false;
        }
        boolean raw = false;
        boolean dotted = false;
        try {
            Object cm = get(params, "message");
            Object cp = get(params, "peer");
            if (cm instanceof String && cp instanceof Long) {
                String txt = (String) cm;
                if (SealCrypt.isCommand(txt)) {
                    SealCrypt.command(txt, (Long) cp);
                    return true;
                }
                Matcher rm = RAW.matcher(txt.trim());
                if (rm.matches()) {
                    set(params, "message", rm.group(1));
                    raw = true;
                }
                dotted = txt.startsWith(".");
            }
        } catch (Throwable ignored) {
        }
        if (!raw && !dotted) {
            AutoGrammar.apply(params);
        }
        return SealCrypt.outgoing(params);
    }
}
