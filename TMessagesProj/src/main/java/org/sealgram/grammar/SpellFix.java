/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.grammar;

import android.content.Context;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.sealgram.guard.Shield;

public final class SpellFix {
    public interface Source {
        InputStream open(String name) throws IOException;
    }

    public static final class Dict {
        final String[] w;
        final int[] c;

        Dict(String[] w, int[] c) {
            this.w = w;
            this.c = c;
        }

        public int count(String s) {
            int i = Arrays.binarySearch(w, s);
            return i < 0 ? 0 : c[i];
        }

        public int size() {
            return w.length;
        }
    }

    private static final String RU = "абвгдеёжзийклмнопрстуфхцчшщъыьэюя";
    private static final String UK = "абвгґдеєжзиіїйклмнопрстуфхцчшщьюя'";
    private static final String EN = "abcdefghijklmnopqrstuvwxyz'";
    private static final String[] ROWS_RU = {"йцукенгшщзхъ", "фывапролджэ", "ячсмитьбю"};
    private static final String[] ROWS_UK = {"йцукенгшщзхї", "фівапролджєґ", "ячсмитьбю"};
    private static final String[] ROWS_EN = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
    private static final String[] PHON_RU = {"ао", "оа", "ие", "еи", "эе", "еэ", "ыи", "иы", "яе", "ея", "чщ", "щч", "шч", "чш", "сз", "зс", "дт", "тд",
            "бп", "пб", "гк", "кг", "вф", "фв", "жш", "шж"};
    private static final String[] PHON_UK = {"ао", "оа", "ие", "еи", "иі", "іи", "ея", "яе", "сз", "зс", "дт", "тд", "бп", "пб", "гк", "кг", "шч", "чш"};

    private static final int MIN_LEN = 4;
    private static final int MIN_CAND_CYR = 150;
    private static final int MIN_CAND_EN = 200;
    private static final int RATIO_PRESENT = 400;
    private static final int MIN_CAND_PRESENT = 2000;
    private static final int VALID_ABOVE = 300;

    private static volatile Source source = new Source() {
        @Override
        public InputStream open(String name) throws IOException {
            Context c = Shield.ctx();
            if (c == null) {
                throw new IOException("no context");
            }
            return c.getAssets().open("sealgram/" + name);
        }
    };

    private static final Map<String, Dict> loaded = new HashMap<String, Dict>();
    private static final Map<String, Boolean> loading = new HashMap<String, Boolean>();

    private SpellFix() {
    }

    public static void setSource(Source s) {
        source = s;
        synchronized (loaded) {
            loaded.clear();
            loading.clear();
        }
    }

    public static Dict loadNow(String lang) throws IOException {
        InputStream in = source.open("dict_" + lang + ".txt");
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"), 1 << 16);
            ArrayList<String> ws = new ArrayList<String>(200000);
            int[] cs = new int[200000];
            int n = 0;
            String line;
            while ((line = r.readLine()) != null) {
                int t = line.indexOf('\t');
                if (t <= 0) {
                    continue;
                }
                if (n == cs.length) {
                    cs = Arrays.copyOf(cs, n * 2);
                }
                ws.add(line.substring(0, t));
                cs[n++] = Integer.parseInt(line.substring(t + 1));
            }
            return new Dict(ws.toArray(new String[0]), Arrays.copyOf(cs, n));
        } finally {
            try {
                in.close();
            } catch (IOException ignored) {
            }
        }
    }

    /** Non-blocking: returns the dictionary when ready, otherwise starts loading in the background and returns null. */
    public static Dict get(final String lang) {
        synchronized (loaded) {
            Dict d = loaded.get(lang);
            if (d != null) {
                return d;
            }
            if (Boolean.TRUE.equals(loading.get(lang))) {
                return null;
            }
            loading.put(lang, Boolean.TRUE);
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Dict d = loadNow(lang);
                    synchronized (loaded) {
                        loaded.put(lang, d);
                    }
                } catch (Throwable t) {
                    synchronized (loaded) {
                        loading.put(lang, Boolean.FALSE);
                    }
                }
            }
        }).start();
        return null;
    }

    public static void preload() {
        try {
            String ui = org.sealgram.guard.GuardLang.rawCodePublic();
            if (ui != null && ui.toLowerCase(Locale.ROOT).startsWith("en")) {
                get("en");
            } else {
                get("ru");
                get("uk");
            }
        } catch (Throwable ignored) {
        }
    }

    public static void warm(String lang) throws IOException {
        Dict d = loadNow(lang);
        synchronized (loaded) {
            loaded.put(lang, d);
        }
    }

    // ---------------- correction ----------------

    private static final int T_TRANS = 0;
    private static final int T_SUB_ADJ = 1;
    private static final int T_PHON = 2;
    private static final int T_SUB_ANY = 3;
    private static final int T_DEL = 4;
    private static final int T_INS = 5;

    private static final class Cand {
        String word;
        int type;
        int pos;
        double score;
        int count;
    }

    private static boolean adjacent(char a, char b, String[] rows) {
        for (int r = 0; r < rows.length; r++) {
            int c = rows[r].indexOf(a);
            if (c < 0) {
                continue;
            }
            if (c > 0 && rows[r].charAt(c - 1) == b) {
                return true;
            }
            if (c + 1 < rows[r].length() && rows[r].charAt(c + 1) == b) {
                return true;
            }
            if (r > 0) {
                String up = rows[r - 1];
                if (c < up.length() && up.charAt(c) == b) {
                    return true;
                }
                if (c + 1 < up.length() && up.charAt(c + 1) == b) {
                    return true;
                }
            }
            if (r + 1 < rows.length) {
                String dn = rows[r + 1];
                if (c - 1 >= 0 && c - 1 < dn.length() && dn.charAt(c - 1) == b) {
                    return true;
                }
                if (c < dn.length() && dn.charAt(c) == b) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean phon(char a, char b, String[] pairs) {
        for (String p : pairs) {
            if (p.charAt(0) == a && p.charAt(1) == b) {
                return true;
            }
        }
        return false;
    }

    private static void consider(Dict main, String cand, int type, int pos, double weight, int n, boolean present,
                                 Cand[] best) {
        int cnt = main.count(cand);
        if (cnt == 0) {
            return;
        }
        if (present && pos > n - 3 && type != T_PHON) {
            return;
        }
        if (present && pos > n - 3) {
            return;
        }
        double sc = cnt * weight;
        if (best[0] == null || sc > best[0].score) {
            best[1] = best[0];
            Cand c = new Cand();
            c.word = cand;
            c.type = type;
            c.pos = pos;
            c.score = sc;
            c.count = cnt;
            best[0] = c;
        } else if (best[1] == null || sc > best[1].score) {
            if (!cand.equals(best[0].word)) {
                Cand c = new Cand();
                c.word = cand;
                c.score = sc;
                c.count = cnt;
                best[1] = c;
            }
        }
    }

    /**
     * @param lang "ru", "uk" or "en"
     * @param other dictionary of the sibling language (ru<->uk) used only to decide that a word is valid, may be null
     * @return corrected lowercase word or null when the word should be left as is
     */
    public static String correct(String lower, String lang, Dict main, Dict other) {
        int n = lower.length();
        if (lang.equals("en") && (lower.indexOf('\'') >= 0 || lower.indexOf('\u2019') >= 0)) {
            return null;
        }
        if (n < MIN_LEN || main == null) {
            return null;
        }
        boolean en = lang.equals("en");
        String alpha = en ? EN : lang.equals("uk") ? UK : RU;
        String[] rows = en ? ROWS_EN : lang.equals("uk") ? ROWS_UK : ROWS_RU;
        String[] phon = en ? new String[0] : lang.equals("uk") ? PHON_UK : PHON_RU;
        int known = main.count(lower);
        int ko = other == null ? 0 : other.count(lower);
        if (known >= VALID_ABOVE || ko >= VALID_ABOVE) {
            return null;
        }
        boolean present = known > 0 || ko > 0;
        int ownKnown = Math.max(known, ko);
        if (!en && (lower.endsWith("еш") || lower.endsWith("иш"))) {
            int soft = main.count(lower + "ь");
            if (soft >= 200 && soft >= (long) RATIO_PRESENT * Math.max(known, 1)) {
                return lower + "ь";
            }
        }
        Cand[] best = new Cand[2];
        char[] ch = lower.toCharArray();
        // transpositions
        for (int i = 0; i + 1 < n; i++) {
            if (ch[i] == ch[i + 1]) {
                continue;
            }
            char[] t = ch.clone();
            t[i] = ch[i + 1];
            t[i + 1] = ch[i];
            consider(main, new String(t), T_TRANS, i, 1.0, n, present, best);
        }
        // extra letter typed (delete one)
        for (int i = 0; i < n; i++) {
            String cand = lower.substring(0, i) + lower.substring(i + 1);
            boolean doubled = (i > 0 && ch[i] == ch[i - 1]) || (i + 1 < n && ch[i] == ch[i + 1]);
            consider(main, cand, T_DEL, i, doubled ? 1.0 : 0.7, n, present, best);
        }
        // substitutions
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < alpha.length(); k++) {
                char c = alpha.charAt(k);
                if (c == ch[i] || (c == '\'' && (i == 0 || i == n - 1))) {
                    continue;
                }
                double w;
                int type;
                if (adjacent(ch[i], c, rows)) {
                    w = 0.9;
                    type = T_SUB_ADJ;
                } else if (phon(ch[i], c, phon)) {
                    w = 0.7;
                    type = T_PHON;
                } else if (!present && n >= 6) {
                    w = 0.15;
                    type = T_SUB_ANY;
                } else {
                    continue;
                }
                char[] t = ch.clone();
                t[i] = c;
                consider(main, new String(t), type, i, w, n, present, best);
            }
        }
        // missing letter (insert one)
        for (int i = 0; i <= n; i++) {
            for (int k = 0; k < alpha.length(); k++) {
                char c = alpha.charAt(k);
                if (c == '\'' && (i == 0 || i == n)) {
                    continue;
                }
                boolean dbl = (i > 0 && ch[i - 1] == c) || (i < n && ch[i] == c);
                String cand = lower.substring(0, i) + c + lower.substring(i);
                consider(main, cand, T_INS, i, dbl ? 0.9 : 0.6, n, present, best);
            }
        }
        Cand b = best[0];
        if (b == null) {
            return present || n < 6 || n > 11 ? null : correct2(lower, alpha, rows, phon, main);
        }
        int minCand = present ? MIN_CAND_PRESENT : (en ? MIN_CAND_EN : MIN_CAND_CYR);
        boolean weak = b.count < minCand || (present && b.count < (long) RATIO_PRESENT * ownKnown)
                || (best[1] != null && best[1].score * 2 > b.score);
        if (weak) {
            return present || n < 6 || n > 11 ? null : correct2(lower, alpha, rows, phon, main);
        }
        return b.word;
    }

    private static void edits(String w, String alpha, String[] rows, String[] phon, Map<String, Double> out,
                              boolean ins) {
        int n = w.length();
        char[] ch = w.toCharArray();
        for (int i = 0; i + 1 < n; i++) {
            if (ch[i] != ch[i + 1]) {
                char[] t = ch.clone();
                t[i] = ch[i + 1];
                t[i + 1] = ch[i];
                put(out, new String(t), 1.0);
            }
        }
        for (int i = 0; i < n; i++) {
            boolean doubled = (i > 0 && ch[i] == ch[i - 1]) || (i + 1 < n && ch[i] == ch[i + 1]);
            put(out, w.substring(0, i) + w.substring(i + 1), doubled ? 1.0 : 0.7);
        }
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < alpha.length(); k++) {
                char c = alpha.charAt(k);
                if (c == ch[i] || c == '\'') {
                    continue;
                }
                double wt;
                if (adjacent(ch[i], c, rows)) {
                    wt = 0.9;
                } else if (phon(ch[i], c, phon)) {
                    wt = 0.8;
                } else {
                    continue;
                }
                char[] t = ch.clone();
                t[i] = c;
                put(out, new String(t), wt);
            }
        }
        for (int i = 0; ins && i <= n; i++) {
            for (int k = 0; k < alpha.length(); k++) {
                char c = alpha.charAt(k);
                if (c == '\'') {
                    continue;
                }
                boolean dbl = (i > 0 && ch[i - 1] == c) || (i < n && ch[i] == c);
                put(out, w.substring(0, i) + c + w.substring(i), dbl ? 0.9 : 0.6);
            }
        }
    }

    private static void put(Map<String, Double> m, String k, double v) {
        Double o = m.get(k);
        if (o == null || o < v) {
            m.put(k, v);
        }
    }

    private static String correct2(String lower, String alpha, String[] rows, String[] phon, Dict main) {
        Map<String, Double> l1 = new HashMap<String, Double>();
        edits(lower, alpha, rows, phon, l1, true);
        Map<String, Double> l2 = new HashMap<String, Double>();
        long deadline = System.nanoTime() + 120000000L;
        for (Map.Entry<String, Double> e : l1.entrySet()) {
            if (System.nanoTime() > deadline) {
                return null;
            }
            Map<String, Double> tmp = new HashMap<String, Double>();
            edits(e.getKey(), alpha, rows, phon, tmp, false);
            for (Map.Entry<String, Double> t : tmp.entrySet()) {
                put(l2, t.getKey(), e.getValue() * t.getValue());
            }
        }
        String b1 = null;
        String b2 = null;
        double s1 = 0;
        double s2 = 0;
        int c1 = 0;
        for (Map.Entry<String, Double> e : l2.entrySet()) {
            if (e.getKey().equals(lower)) {
                continue;
            }
            int cnt = main.count(e.getKey());
            if (cnt == 0) {
                continue;
            }
            double sc = cnt * e.getValue();
            if (sc > s1) {
                b2 = b1;
                s2 = s1;
                b1 = e.getKey();
                s1 = sc;
                c1 = cnt;
            } else if (sc > s2) {
                b2 = e.getKey();
                s2 = sc;
            }
        }
        if (b1 == null || c1 < 1000 || s2 * 3 > s1) {
            return null;
        }
        return b1;
    }

    public static String matchCase(String orig, String rep) {
        if (orig.length() > 1 && orig.equals(orig.toUpperCase(Locale.ROOT))) {
            return rep.toUpperCase(Locale.ROOT);
        }
        if (Character.isUpperCase(orig.charAt(0))) {
            return Character.toUpperCase(rep.charAt(0)) + rep.substring(1);
        }
        return rep;
    }
}
