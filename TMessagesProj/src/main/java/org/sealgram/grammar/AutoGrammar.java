/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.grammar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.sealgram.guard.GuardLang;
import org.sealgram.guard.Shield;

public final class AutoGrammar {
    public static final String KEY = "grammar";
    public static final String SPELL_KEY = "spell";
    private static final Set<String> BEFORE_INF = set("может", "могу", "можешь", "можем", "можете", "хочу", "хочет",
            "хочешь", "хотим", "хотят", "надо", "нужно", "должен", "должна", "должны", "должно", "пора", "стал", "стала",
            "начал", "начала", "перестал", "перестала", "любит", "люблю", "лучше", "будем", "буду", "будешь", "будет",
            "будут", "умею", "умеет", "решил", "решила", "пытается", "пытаюсь", "стоит", "можно", "нельзя", "успел",
            "успела", "может", "хочется", "можуть", "може", "хочу", "хоче", "треба", "потрібно", "повинен");
    private static final Set<String> BEFORE_FIN = set("он", "она", "оно", "это", "кто", "всё", "все", "оно");
    private static final int MAX_LEN = 3500;
    private static final int MAX_LINES = 40;
    private static final char PH0 = '\uE000';

    private static final Pattern P_PROTECT = Pattern.compile(
            "(?i:(?:https?://|www\\.|t\\.me/|tg://)\\S+)"
                    + "|[\\p{L}\\p{N}_.+-]+@[\\p{L}\\p{N}-]+(?:\\.[\\p{L}\\p{N}-]+)+"
                    + "|[@#][\\p{L}\\p{N}_]+"
                    + "|`[^`\\n]*`"
                    + "|\\d[\\d.,:/-]*\\d"
                    + "|[A-Za-z0-9_-]+(?:\\.[A-Za-z0-9_-]+)+"
                    + "|(?<![\\p{L}])(?:\\p{L}\\.){2,}");
    private static final Pattern P_CODE = Pattern.compile("[{}<>=|^~\\\\]|[A-Za-z_]\\w*\\(");
    private static final Set<String> PRON_Q = set("когда", "где", "куда", "почему", "зачем", "сколько", "как", "что", "чего",
            "кого", "чем", "коли", "де", "куди", "чому", "навіщо", "скільки", "як", "що", "чого");
    private static final Pattern P_WORD = Pattern.compile("\\p{L}+(?:['’]\\p{L}+)*(?:-\\p{L}+)*");
    private static final Pattern P_LETTER_CYR = Pattern.compile("\\p{IsCyrillic}");
    private static final Pattern P_UK = Pattern.compile("[іїєґІЇЄҐ]");

    private static final Set<String> SKIP_PREV = set("и", "й", "і", "да", "та", "или", "чи", "не", "ни", "а", "но", "але",
            "только", "лише", "тільки", "даже", "навіть", "как", "як", "ли", "же", "то", "хоть", "хоч", "хотя", "хоча", "ещё",
            "еще", "ще", "вот", "ну", "мол", "что", "що", "тем", "тим", "особенно", "особливо", "кроме", "крім", "будто",
            "ніби", "мов", "бы", "б", "уж", "ж", "лишь");
    private static final Set<String> PREPS = set("в", "во", "на", "с", "со", "о", "об", "обо", "от", "у", "к", "ко", "по",
            "из", "за", "для", "при", "про", "над", "под", "перед", "без", "через", "между", "до", "из-за", "из-под", "у", "з",
            "із", "зі", "від", "під", "між", "крізь");
    private static final Set<String> THINK = set("думаю", "знаю", "уверен", "уверена", "кажется", "сказал", "сказала",
            "сказали", "говорил", "говорила", "понимаю", "понял", "поняла", "вижу", "видел", "видела", "слышал", "слышала",
            "надеюсь", "верю", "считаю", "помню", "жаль", "рад", "рада", "сомневаюсь", "боюсь", "уверен", "знал", "знала",
            "впевнений", "впевнена", "здається", "сказав", "казав", "казала", "розумію", "зрозумів", "зрозуміла", "бачу",
            "бачив", "бачила", "чув", "чула", "сподіваюся", "вірю", "вважаю", "пам'ятаю", "шкода", "радий", "рада",
            "сумніваюся", "боюся", "знав", "знала", "кажуть", "говорят", "пишут", "пишуть");
    private static final Set<String> PRONOUN = set("ты", "вы", "он", "она", "они", "мы", "я", "тебе", "вам", "ти", "ви", "він",
            "вона", "вони", "ми", "тобі", "вам");
    private static final Set<String> NO_CHTOBY_PREV = set("того", "тому", "так", "для", "же", "ну");
    private static final Set<String> NO_POTOMU_PREV = set("не", "именно", "только", "лишь", "всё", "все", "это", "саме",
            "лише", "тільки", "все");
    private static final Set<String> NO_ESLI_PREV = set("только", "даже", "особенно", "тем", "ещё", "еще", "кроме", "как",
            "будто", "что", "чтобы", "а", "и", "но", "или", "ли", "же", "лише", "тільки", "навіть", "особливо", "крім", "як",
            "мов", "ніби", "ще", "та", "й", "і", "да", "не", "ни", "то", "хоть", "хоч");

    private static final String[] INTRO_RU = {"конечно", "например", "кстати", "наверное", "возможно", "впрочем", "итак",
            "короче", "вообще", "честно говоря", "в общем", "в принципе", "по-моему", "к сожалению", "к счастью",
            "на самом деле", "может быть", "скорее всего", "в конце концов", "как правило", "кроме того", "во-первых",
            "во-вторых", "в-третьих", "таким образом", "одним словом", "видимо", "собственно", "наконец"};
    private static final String[] INTRO_UK = {"звичайно", "наприклад", "до речі", "напевно", "можливо", "втім", "отже",
            "коротше", "взагалі", "чесно кажучи", "загалом", "в принципі", "на жаль", "на щастя", "насправді", "може бути",
            "мабуть", "зрештою", "як правило", "крім того", "по-перше", "по-друге", "по-третє", "таким чином",
            "одним словом", "певно", "власне", "нарешті"};
    private static final String[] INTRO_EN = {"however", "therefore", "moreover", "furthermore", "honestly", "actually",
            "basically", "anyway", "unfortunately", "fortunately", "personally", "obviously", "meanwhile", "otherwise"};
    private static final Set<String> GREET = set("привет", "здравствуй", "здравствуйте", "привіт", "вітаю", "добрый день",
            "добрый вечер", "доброе утро", "добрий день", "добрий вечір", "доброго дня", "доброго ранку", "доброго вечора",
            "hello", "hi", "hey");

    private static final Set<String> QUEST_ANY = set("где", "куда", "откуда", "почему", "зачем", "сколько", "кто", "чей",
            "чья", "чьё", "який", "яка", "які", "де", "куди", "звідки", "чому", "навіщо", "скільки", "хто", "чий", "чия",
            "what", "who", "where", "when", "why", "how", "which", "whose", "is", "are", "do", "does", "did", "can",
            "could", "will", "would", "should", "have", "has", "was", "were", "am");
    private static final Set<String> QUEST_SOFT = set("как", "что", "когда", "какой", "какая", "какие", "какое", "що",
            "коли", "як", "який", "яка", "які", "яке", "ли");
    private static final String[] NOT_QUESTION = {"как скажешь", "как хочешь", "как угодно", "как всегда", "как обычно",
            "как раз", "как только", "что ж", "что угодно", "что бы", "как бы", "кто бы", "як скажеш", "як хочеш",
            "як завжди", "як тільки", "що ж", "що завгодно", "що б", "як би", "хто б", "what ever", "how about"};
    private static final Set<String> ABBR = set("etc", "vs", "mr", "mrs", "ms", "dr", "prof", "св", "ул", "руб", "тыс", "млн",
            "млрд", "см", "мм", "км", "кг", "гг", "им", "пр", "стр", "рис", "табл", "напр", "вул", "грн", "тис", "млрд",
            "inc", "ltd", "jr", "sr", "no", "fig", "approx");

    private static final Map<String, String> TYPO_CYR = new HashMap<String, String>();
    private static final Map<String, String> TYPO_EN = new HashMap<String, String>();

    private static final String[][] PAIRS_CYR = {
            {"незнаю", "не знаю"}, {"ненадо", "не надо"}, {"немогу", "не могу"}, {"нехочу", "не хочу"},
            {"несмогу", "не смогу"}, {"немаю", "не маю"}, {"вобщем", "в общем"}, {"вообщем", "в общем"},
            {"вобщем-то", "в общем-то"}, {"тоесть", "то есть"}, {"чтоли", "что ли"}, {"сдесь", "здесь"},
            {"извените", "извините"}, {"извени", "извини"}, {"извеняюсь", "извиняюсь"}, {"пожалуста", "пожалуйста"},
            {"пожалуйсто", "пожалуйста"}, {"спосибо", "спасибо"}, {"здраствуйте", "здравствуйте"},
            {"дейсвительно", "действительно"}, {"конешно", "конечно"}, {"ихний", "их"}, {"ихняя", "их"},
            {"ихнее", "их"}, {"будеш", "будешь"}, {"можеш", "можешь"}, {"хочеш", "хочешь"}, {"ладна", "ладно"},
            {"ево", "его"}, {"тово", "того"}, {"сматри", "смотри"}, {"будующий", "будущий"},
            {"координально", "кардинально"}, {"потомучто", "потому что"}, {"пасиба", "спасибо"}, {"пасибо", "спасибо"},
            {"незачто", "не за что"}, {"какбудто", "как будто"}, {"почемуто", "почему-то"}, {"будьласка", "будь ласка"}, {"будь-ласка", "будь ласка"}};
    private static final String[][] PAIRS_EN = {
            {"i", "I"}, {"i'm", "I'm"}, {"i\u2019m", "I\u2019m"}, {"i'll", "I'll"}, {"i've", "I've"}, {"i'd", "I'd"},
            {"dont", "don't"}, {"doesnt", "doesn't"}, {"didnt", "didn't"}, {"cant", "can't"}, {"wont", "won't"},
            {"isnt", "isn't"}, {"arent", "aren't"}, {"wasnt", "wasn't"}, {"werent", "weren't"}, {"hasnt", "hasn't"},
            {"havent", "haven't"}, {"couldnt", "couldn't"}, {"wouldnt", "wouldn't"}, {"shouldnt", "shouldn't"},
            {"thats", "that's"}, {"whats", "what's"}, {"youre", "you're"}, {"theyre", "they're"}, {"ive", "I've"},
            {"youve", "you've"}, {"theres", "there's"}, {"im", "I'm"}, {"teh", "the"}, {"recieve", "receive"},
            {"definately", "definitely"}, {"seperate", "separate"}, {"alot", "a lot"}, {"wierd", "weird"},
            {"thier", "their"}, {"becuase", "because"}, {"untill", "until"}, {"occured", "occurred"},
            {"tommorow", "tomorrow"}, {"wich", "which"}};

    static {
        for (String[] p : PAIRS_CYR) {
            TYPO_CYR.put(p[0], p[1]);
        }
        for (String[] p : PAIRS_EN) {
            TYPO_EN.put(p[0], p[1]);
        }
    }

    private AutoGrammar() {
    }

    private static Set<String> set(String... a) {
        return new HashSet<String>(Arrays.asList(a));
    }

    // ---------------- public entry points ----------------

    public static boolean apply(Object params) {
        try {
            if (!Shield.on(KEY)) {
                return false;
            }
            Object m = params.getClass().getField("message").get(params);
            if (!(m instanceof String)) {
                return false;
            }
            Object ent = params.getClass().getField("entities").get(params);
            if (ent instanceof List && !((List<?>) ent).isEmpty()) {
                return false;
            }
            String in = (String) m;
            String out = fix(in, GuardLang.rawCodePublic());
            if (out.equals(in)) {
                return false;
            }
            params.getClass().getField("message").set(params, out);
            Shield.hit(KEY);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static String fix(String text, String uiLang) {
        try {
            return fixInner(text, uiLang == null ? "" : uiLang.toLowerCase(Locale.ROOT));
        } catch (Throwable t) {
            return text;
        }
    }

    // ---------------- core ----------------

    private static String fixInner(String text, String ui) {
        if (text == null || text.length() < 3 || text.length() > MAX_LEN) {
            return text;
        }
        String t = text;
        char c0 = t.charAt(0);
        if (c0 == '/' || c0 == '.' || c0 == '\\' || t.contains("```") || t.indexOf('\t') >= 0
                || P_CODE.matcher(t).find()) {
            return text;
        }
        String[] lines = t.split("\n", -1);
        if (lines.length > MAX_LINES) {
            return text;
        }
        int letters = 0;
        for (int i = 0; i < t.length(); i++) {
            if (Character.isLetter(t.charAt(i))) {
                letters++;
            }
        }
        if (letters < 2 || letters * 3 < t.length()) {
            return text;
        }
        int cyrW = 0;
        int latW = 0;
        Matcher wm = P_WORD.matcher(t);
        while (wm.find()) {
            char f0 = wm.group().charAt(0);
            if (f0 >= '\u0400' && f0 <= '\u04FF') {
                cyrW++;
            } else if ((f0 >= 'A' && f0 <= 'Z') || (f0 >= 'a' && f0 <= 'z')) {
                latW++;
            }
        }
        boolean uk = P_UK.matcher(t).find();
        boolean cyrMode = cyrW >= latW && cyrW > 0;
        boolean enMode = !cyrMode && ui.startsWith("en");
        if (!cyrMode && !enMode && latW == 0) {
            return text;
        }
        StringBuilder out = new StringBuilder();
        boolean single = lines.length == 1;
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                out.append('\n');
            }
            out.append(fixLine(lines[i], cyrMode, uk, enMode, single, !cyrMode && !enMode));
        }
        return out.toString();
    }

    private static String fixLine(String line, boolean cyr, boolean uk, boolean en, boolean endPunct, boolean basicOnly) {
        if (line.trim().isEmpty()) {
            return line;
        }
        List<String> held = new ArrayList<String>();
        String s = protect(line, held);
        if (s == null) {
            return line;
        }
        s = s.replaceAll("[ \\t\\u00A0]+", " ").trim();
        s = s.replaceAll(" +([,;!?])", "$1");
        s = s.replaceAll(" +(\\.+)(?=\\s|$)", "$1");
        s = s.replaceAll("([,;])(?=\\p{L})", "$1 ");
        s = s.replaceAll("(?<=[\\p{L}\\p{N}])([!?]+)(?=\\p{L})", "$1 ");
        s = s.replaceAll("(?<=\\p{IsCyrillic})\\.(?=\\p{IsCyrillic})", ". ");
        if (cyr) {
            s = quotes(s);
        }
        s = s.replaceAll("(?<=\\S) (?:-|--) (?=\\S)", " \u2014 ");
        if (cyr || en) {
            s = typos(s, cyr, en);
            if (Shield.on(SPELL_KEY)) {
                s = spell(s, cyr, uk, en);
            }
        }
        if (cyr) {
            s = commasCyr(s, uk);
        } else if (en) {
            s = commasEn(s);
        }
        s = capitalize(s);
        if (endPunct && (cyr || en)) {
            s = terminal(s, cyr, en);
        }
        return restore(s, held);
    }

    private static String protect(String s, List<String> held) {
        Matcher m = P_PROTECT.matcher(s);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            if (held.size() >= 3000) {
                return null;
            }
            held.add(m.group());
            m.appendReplacement(sb, Matcher.quoteReplacement(String.valueOf((char) (PH0 + held.size() - 1))));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String restore(String s, List<String> held) {
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int idx = c - PH0;
            if (idx >= 0 && idx < held.size()) {
                sb.append(held.get(idx));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String quotes(String s) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '"') {
                n++;
            }
        }
        if (n == 0 || n % 2 != 0) {
            return s;
        }
        StringBuilder sb = new StringBuilder();
        boolean open = true;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"') {
                sb.append(open ? '\u00AB' : '\u00BB');
                open = !open;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String matchCase(String orig, String rep) {
        if (orig.length() > 1 && orig.equals(orig.toUpperCase(Locale.ROOT)) && !orig.equals(orig.toLowerCase(Locale.ROOT))) {
            return rep.toUpperCase(Locale.ROOT);
        }
        if (Character.isUpperCase(orig.charAt(0)) && rep.length() > 0) {
            return Character.toUpperCase(rep.charAt(0)) + rep.substring(1);
        }
        return rep;
    }

    private static String typos(String s, boolean cyr, boolean en) {
        Matcher m = P_WORD.matcher(s);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String w = m.group();
            String lw = w.toLowerCase(Locale.ROOT);
            String r = null;
            if (cyr && P_LETTER_CYR.matcher(w).find()) {
                r = TYPO_CYR.get(lw);
            } else if (en && !P_LETTER_CYR.matcher(w).find()) {
                r = TYPO_EN.get(lw);
                if (r != null && lw.equals("i")) {
                    m.appendReplacement(sb, "I");
                    continue;
                }
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(r == null ? w : matchCase(w, r)));
        }
        m.appendTail(sb);
        return sb.toString();
    }


    // ---------------- spelling ----------------

    private static boolean cyrOnly(String w) {
        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            if (!((c >= '\u0400' && c <= '\u04FF') || c == '\'')) {
                return false;
            }
        }
        return true;
    }

    private static boolean latinOnly(String w) {
        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '\'' || c == '\u2019')) {
                return false;
            }
        }
        return true;
    }

    private static String spell(String s, boolean cyr, boolean uk, boolean en) {
        SpellFix.Dict ru = null;
        SpellFix.Dict ukd = null;
        SpellFix.Dict end = null;
        if (cyr) {
            ru = SpellFix.get("ru");
            ukd = SpellFix.get("uk");
            if (ru == null || ukd == null) {
                return s;
            }
        } else if (en) {
            end = SpellFix.get("en");
            if (end == null) {
                return s;
            }
        }
        List<Tok> t = tokens(s);
        if (t.isEmpty()) {
            return s;
        }
        // other-language / slang guard
        int checked = 0;
        int unknown = 0;
        for (Tok k : t) {
            if (k.low.length() < 4 || k.low.indexOf('-') >= 0) {
                continue;
            }
            if (cyr && cyrOnly(k.low)) {
                checked++;
                if (ru.count(k.low) == 0 && ukd.count(k.low) == 0) {
                    unknown++;
                }
            } else if (en && latinOnly(k.low)) {
                checked++;
                if (end.count(k.low) == 0) {
                    unknown++;
                }
            }
        }
        if (checked >= 3 && unknown * 2 > checked) {
            return s;
        }
        StringBuilder sb = new StringBuilder();
        int last = 0;
        for (int i = 0; i < t.size(); i++) {
            Tok k = t.get(i);
            String w = k.text;
            String lw = k.low;
            String rep = null;
            boolean plain = lw.indexOf('-') < 0 && lw.length() >= 3 && !(en && (lw.indexOf('\'') >= 0 || lw.indexOf('\u2019') >= 0));
            boolean camel = camel(w);
            boolean allCaps = w.length() > 1 && w.equals(w.toUpperCase(Locale.ROOT));
            boolean capMid = Character.isUpperCase(w.charAt(0)) && !sentenceStart(s, t, i);
            if (plain && !camel && !allCaps && !capMid) {
                if (cyr && cyrOnly(lw)) {
                    rep = fixCyr(s, t, i, ru, ukd, uk);
                } else if (en && latinOnly(lw)) {
                    String r = SpellFix.correct(lw, "en", end, null);
                    rep = r;
                }
            }
            if (rep != null && !rep.equals(lw)) {
                sb.append(s, last, k.start).append(SpellFix.matchCase(w, rep));
                last = k.end;
            }
        }
        if (last == 0 && sb.length() == 0) {
            return s;
        }
        sb.append(s, last, s.length());
        return sb.toString();
    }

    private static String fixCyr(String s, List<Tok> t, int i, SpellFix.Dict ru, SpellFix.Dict ukd, boolean uk) {
        Tok k = t.get(i);
        String lw = k.low;
        boolean ukLetters = P_UK.matcher(lw).find();
        boolean ruLetters = lw.matches(".*[ыэъё].*");
        boolean useUk = ukLetters || (uk && !ruLetters);
        SpellFix.Dict main = useUk ? ukd : ru;
        SpellFix.Dict other = useUk ? ru : ukd;
        String prev = i > 0 && spaceGap(s, t, i) ? t.get(i - 1).low : "";
        int cr = ru.count(lw);
        int cu = ukd.count(lw);
        boolean known = cr >= 300 || cu >= 300;
        // orthography rules (Russian)
        if (!useUk) {
            if (lw.length() > 4 && lw.endsWith("тся") && BEFORE_INF.contains(prev)) {
                String f = lw.substring(0, lw.length() - 3) + "ться";
                if (ru.count(f) >= 20) {
                    return f;
                }
            }
            if (lw.length() > 5 && lw.endsWith("ться") && BEFORE_FIN.contains(prev)) {
                String f = lw.substring(0, lw.length() - 4) + "тся";
                if (ru.count(f) >= 20) {
                    return f;
                }
            }
            if (!known && cr == 0) {
                String f = lw.replaceAll("жы", "жи").replaceAll("шы", "ши").replaceAll("([чщ])я", "$1а")
                        .replaceAll("([чщ])ю", "$1у");
                if (!f.equals(lw) && ru.count(f) > 0) {
                    return f;
                }
            }
        }
        // "не" glued to a verb
        if (!known && cr == 0 && cu == 0 && lw.length() >= 5 && lw.startsWith("не")) {
            String rest = lw.substring(2);
            SpellFix.Dict d = useUk ? ukd : ru;
            if (d.count(rest) >= 1000 && rest.matches(".*(ть|ю|у|ешь|ет|ем|ете|ут|ют|ит|ят|ишь|ся|сь|ла|ли|ло)")) {
                return "не " + rest;
            }
        }
        return SpellFix.correct(lw, useUk ? "uk" : "ru", main, other);
    }

    // ---------------- commas ----------------

    private static final class Tok {
        final int start;
        final int end;
        final String text;
        final String low;

        Tok(int s, int e, String t) {
            start = s;
            end = e;
            text = t;
            low = t.toLowerCase(Locale.ROOT);
        }
    }

    private static List<Tok> tokens(String s) {
        List<Tok> l = new ArrayList<Tok>();
        Matcher m = P_WORD.matcher(s);
        while (m.find()) {
            l.add(new Tok(m.start(), m.end(), m.group()));
        }
        return l;
    }

    private static boolean sentenceStart(String s, List<Tok> t, int i) {
        if (i == 0) {
            return s.substring(0, t.get(0).start).replaceAll("[\\s\u00AB\"(\u2014\\-*_]", "").isEmpty();
        }
        String gap = s.substring(t.get(i - 1).end, t.get(i).start);
        return gap.matches("[)\u00BB\"]*[.!?\u2026]+[)\u00BB\"]*\\s+[\u00AB\"(]*");
    }

    private static boolean spaceGap(String s, List<Tok> t, int i) {
        if (i == 0) {
            return false;
        }
        return s.substring(t.get(i - 1).end, t.get(i).start).equals(" ");
    }

    private static boolean isKotory(String lw, boolean uk) {
        return lw.matches("котор(?:ый|ая|ое|ые|ого|ому|ым|ом|ой|ую|ых|ыми)")
                || lw.matches("як(?:ий|ого|ому|им|ої|ій|их|ими)");
    }

    private static String commasCyr(String s, boolean uk) {
        List<Tok> t = tokens(s);
        TreeSet<Integer> ins = new TreeSet<Integer>();
        for (int i = 0; i < t.size(); i++) {
            Tok c = t.get(i);
            // sentence-initial intro words / greetings / interjections
            if (sentenceStart(s, t, i)) {
                String rest = s.substring(c.start).toLowerCase(Locale.ROOT);
                String hit = null;
                for (String w : INTRO_RU) {
                    if (startsWithWord(rest, w) && (hit == null || w.length() > hit.length())) {
                        hit = w;
                    }
                }
                for (String w : INTRO_UK) {
                    if (startsWithWord(rest, w) && (hit == null || w.length() > hit.length())) {
                        hit = w;
                    }
                }
                if (hit == null && i == 0) {
                    for (String w : GREET) {
                        if (startsWithWord(rest, w) && (hit == null || w.length() > hit.length())) {
                            hit = w;
                        }
                    }
                }
                if (hit != null) {
                    int end = c.start + hit.length();
                    if (end + 1 < s.length() && s.charAt(end) == ' ' && Character.isLetter(s.charAt(end + 1))) {
                        ins.add(end);
                    }
                    continue;
                }
                if ((c.low.equals("да") || c.low.equals("ну") || c.low.equals("ну") || c.low.equals("так")) && i + 1 < t.size()
                        && spaceGap(s, t, i + 1)) {
                    String nx = t.get(i + 1).low;
                    if (c.low.equals("да") && set("я", "ты", "мы", "вы", "он", "она", "они", "ладно", "ну", "нет", "конечно",
                            "точно", "знаю", "понял", "блин", "же", "мне", "тебе", "ти", "ми", "він", "вона", "вони", "ладно")
                            .contains(nx)) {
                        ins.add(c.end);
                    } else if (c.low.equals("ну") && !set("и", "а", "да", "і", "й").contains(nx)) {
                        ins.add(c.end);
                    }
                }
                continue;
            }
            if (!spaceGap(s, t, i)) {
                continue;
            }
            Tok p = t.get(i - 1);
            String lw = c.low;
            String pw = p.low;
            boolean skipPrev = SKIP_PREV.contains(pw);
            if (set("а", "но", "зато", "проте", "але", "однак").contains(lw) && !skipPrev) {
                ins.add(p.end);
            } else if (lw.equals("что") || lw.equals("що")) {
                boolean thanks = pw.equals("спасибо") || pw.equals("дякую") || pw.equals("дякуємо") || pw.equals("дякуй")
                        || (i >= 2 && spaceGap(s, t, i - 1) && (t.get(i - 2).low.equals("спасибо") || t.get(i - 2).low.equals("дякую"))
                        && set("большое", "огромное", "сердечное", "сильное", "велике", "величезне", "щире").contains(pw));
                if (THINK.contains(pw) || thanks) {
                    ins.add(p.end);
                }
            } else if (set("чтобы", "чтоб", "щоб").contains(lw)) {
                if (!skipPrev && !NO_CHTOBY_PREV.contains(pw)) {
                    ins.add(p.end);
                }
            } else if ((lw.equals("потому") && i + 1 < t.size() && t.get(i + 1).low.equals("что") && spaceGap(s, t, i + 1))
                    || (lw.equals("тому") && i + 1 < t.size() && t.get(i + 1).low.equals("що") && spaceGap(s, t, i + 1))) {
                if (!skipPrev && !NO_POTOMU_PREV.contains(pw)) {
                    ins.add(p.end);
                }
            } else if (lw.equals("если") || lw.equals("якщо")) {
                if (!NO_ESLI_PREV.contains(pw) && !PREPS.contains(pw)) {
                    ins.add(p.end);
                }
            } else if (isKotory(lw, uk)) {
                if (PREPS.contains(pw)) {
                    if (i >= 2 && spaceGap(s, t, i - 1) && !SKIP_PREV.contains(t.get(i - 2).low)) {
                        ins.add(t.get(i - 2).end);
                    }
                } else if (!skipPrev) {
                    ins.add(p.end);
                }
            }
        }
        if (ins.isEmpty()) {
            return s;
        }
        StringBuilder sb = new StringBuilder(s);
        for (int pos : ins.descendingSet()) {
            sb.insert(pos, ',');
        }
        return sb.toString();
    }

    private static boolean startsWithWord(String rest, String w) {
        if (!rest.startsWith(w)) {
            return false;
        }
        return rest.length() == w.length() || !Character.isLetter(rest.charAt(w.length()));
    }

    private static String commasEn(String s) {
        List<Tok> t = tokens(s);
        TreeSet<Integer> ins = new TreeSet<Integer>();
        for (int i = 0; i < t.size(); i++) {
            Tok c = t.get(i);
            if (sentenceStart(s, t, i)) {
                String lw = c.low;
                boolean hit = Arrays.asList(INTRO_EN).contains(lw) || (i == 0 && GREET.contains(lw));
                if (!hit && (lw.equals("yes") || lw.equals("no") || lw.equals("yeah") || lw.equals("nope"))
                        && i + 1 < t.size() && !t.get(i + 1).low.equals("one") && !t.get(i + 1).low.equals("way")) {
                    hit = true;
                }
                if (hit && i + 1 < t.size() && spaceGap(s, t, i + 1) && !t.get(i + 1).low.equals("there")) {
                    ins.add(c.end);
                }
                continue;
            }
            if (spaceGap(s, t, i) && c.low.equals("but")) {
                String pw = t.get(i - 1).low;
                if (!set("nothing", "all", "anything", "last", "not", "and", "or", "yet", "just", "only", "no", "oh", "ah",
                        "well", "yes").contains(pw)) {
                    ins.add(t.get(i - 1).end);
                }
            }
        }
        if (ins.isEmpty()) {
            return s;
        }
        StringBuilder sb = new StringBuilder(s);
        for (int pos : ins.descendingSet()) {
            sb.insert(pos, ',');
        }
        return sb.toString();
    }

    // ---------------- capitalization ----------------

    private static boolean camel(String w) {
        for (int i = 1; i < w.length(); i++) {
            if (Character.isUpperCase(w.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static String capitalize(String s) {
        StringBuilder sb = new StringBuilder(s);
        int i = 0;
        while (i < sb.length() && " \u00AB\"(\u2014-*_".indexOf(sb.charAt(i)) >= 0) {
            i++;
        }
        if (i < sb.length() && Character.isLowerCase(sb.charAt(i)) && !wordCamelOrDigit(sb, i)) {
            sb.setCharAt(i, Character.toUpperCase(sb.charAt(i)));
        }
        Matcher m = Pattern.compile("([.!?]+)(\\s+[\u00AB\"(]*)(\\p{Ll})").matcher(sb.toString());
        while (m.find()) {
            String punct = m.group(1);
            if (punct.length() >= 3 && punct.charAt(0) == '.') {
                continue;
            }
            int pos = m.start(3);
            String before = sb.substring(0, m.start(1));
            Matcher w = Pattern.compile("(\\p{L}+)$").matcher(before);
            if (punct.equals(".") && w.find()) {
                String pw = w.group(1);
                if (pw.length() <= 1 || ABBR.contains(pw.toLowerCase(Locale.ROOT))) {
                    continue;
                }
            }
            if (wordCamelOrDigit(sb, pos)) {
                continue;
            }
            sb.setCharAt(pos, Character.toUpperCase(sb.charAt(pos)));
        }
        return sb.toString();
    }

    private static boolean wordCamelOrDigit(CharSequence sb, int pos) {
        int e = pos;
        while (e < sb.length() && (Character.isLetterOrDigit(sb.charAt(e)) || sb.charAt(e) == '\'')) {
            e++;
        }
        String w = sb.subSequence(pos, e).toString();
        for (int k = 0; k < w.length(); k++) {
            if (Character.isDigit(w.charAt(k))) {
                return true;
            }
        }
        return camel(w);
    }

    // ---------------- terminal punctuation ----------------

    private static boolean leadIs(String t, Tok first) {
        return t.substring(0, first.start).replaceAll("[\u00AB\"(\u2014\\-*_\\s]", "").isEmpty();
    }

    private static boolean qWord(String first, String low, int words) {
        if (QUEST_ANY.contains(first)) {
            return !(first.equals("is") && words < 3);
        }
        if (QUEST_SOFT.contains(first)) {
            for (String ex : NOT_QUESTION) {
                if (low.startsWith(ex)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    private static boolean isQuestion(String t, List<Tok> toks, String low, boolean cyr) {
        int words = toks.size();
        Tok f = toks.get(0);
        if (leadIs(t, f)) {
            if (qWord(f.low, low, words)) {
                return true;
            }
            if (PRONOUN.contains(f.low) && words >= 2 && PRON_Q.contains(toks.get(1).low)
                    && t.substring(f.end, toks.get(1).start).equals(" ")) {
                return true;
            }
        }
        int comma = t.indexOf(',');
        if (comma > 0 && comma < t.length() - 2) {
            List<Tok> head = tokens(t.substring(0, comma));
            if (head.size() >= 1 && head.size() <= 3) {
                String h = t.substring(0, comma).toLowerCase(Locale.ROOT).trim();
                boolean lead = GREET.contains(h) || h.equals("да") || h.equals("ну") || h.equals("yes") || h.equals("no")
                        || Arrays.asList(INTRO_RU).contains(h) || Arrays.asList(INTRO_UK).contains(h)
                        || Arrays.asList(INTRO_EN).contains(h);
                if (lead) {
                    String rest = t.substring(comma + 1).trim();
                    List<Tok> rt = tokens(rest);
                    if (!rt.isEmpty() && rt.get(0).start == 0) {
                        return qWord(rt.get(0).low, rest.toLowerCase(Locale.ROOT), rt.size());
                    }
                }
            }
        }
        return false;
    }

    private static String terminal(String s, boolean cyr, boolean en) {
        String t = s.trim();
        if (t.length() < 3) {
            return s;
        }
        char last = t.charAt(t.length() - 1);
        if (!Character.isLetterOrDigit(last)) {
            return s;
        }
        List<Tok> toks = tokens(t);
        int words = toks.size();
        if (words < 2) {
            return s;
        }
        String low = t.toLowerCase(Locale.ROOT);
        boolean question = isQuestion(t, toks, low, cyr);
        if (question) {
            return t + "?";
        }
        if (words >= 3) {
            return t + ".";
        }
        return s;
    }
}
