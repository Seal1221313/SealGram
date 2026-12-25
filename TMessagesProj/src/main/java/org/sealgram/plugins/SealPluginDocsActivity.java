/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.plugins;

import org.telegram.messenger.SealGramI18n;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.SealGramHubActivity;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class SealPluginDocsActivity extends BaseFragment {

    private static final String REMOTE = "https://raw.githubusercontent.com/Seal1221313/SealGram/main/TMessagesProj/src/main/assets/";

    private static final class Section {
        String id;
        String title;
        final StringBuilder body = new StringBuilder();
    }

    private final String openId;
    private final String assetBase;
    private final String titleKey;
    private final String noteKey;
    private Context ctx;

    public SealPluginDocsActivity(String openId) {
        this(openId, "sealgram_plugin_docs", "PdTitle", "PdNote");
    }

    public SealPluginDocsActivity(String openId, String assetBase, String titleKey, String noteKey) {
        this.openId = openId;
        this.assetBase = assetBase;
        this.titleKey = titleKey;
        this.noteKey = noteKey;
    }

    public static SealPluginDocsActivity changelog() {
        return new SealPluginDocsActivity("", "sealgram_changelog", "CgTitle", "CgNote");
    }

    @Override
    public View createView(Context context) {
        ctx = context;
        SealGramHubActivity.setupBar(actionBar, SealGramI18n.t(titleKey), this::finishFragment);
        final LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, AndroidUtilities.dp(12), 0, AndroidUtilities.dp(24));
        final ScrollView scroll = SealGramHubActivity.scroll(context, root);
        final String name = docsAsset();
        final boolean online = "sealgram_changelog".equals(assetBase);
        ArrayList<Section> sections = load(name);
        if (online) {
            final ArrayList<Section> saved = parse(readCache(name));
            if (!saved.isEmpty() && (sections.isEmpty() || saved.get(0).id.compareTo(sections.get(0).id) >= 0)) {
                sections = saved;
            }
        }
        render(context, root, scroll, sections);
        if (online) {
            Utilities.globalQueue.postRunnable(() -> {
                final String text = download(name);
                final ArrayList<Section> fresh = parse(text);
                if (fresh.isEmpty() || text.equals(readCache(name))) {
                    return;
                }
                writeCache(name, text);
                AndroidUtilities.runOnUIThread(() -> {
                    if (fragmentView == scroll) {
                        root.removeAllViews();
                        render(context, root, scroll, fresh);
                    }
                });
            });
        }
        fragmentView = scroll;
        return fragmentView;
    }

    private void render(Context context, LinearLayout root, ScrollView scroll, ArrayList<Section> sections) {
        SealGramHubActivity.note(context, root, SealGramI18n.t(noteKey));
        View target = null;
        boolean first = true;
        for (Section s : sections) {
            final boolean open = openId.isEmpty() ? first : s.id.equals(openId);
            first = false;
            final LinearLayout card = SealGramHubActivity.card(context, root);
            if (open) {
                target = card;
            }
            addSection(card, s, open);
        }
        if (target != null) {
            final View t = target;
            scroll.post(() -> scroll.smoothScrollTo(0, Math.max(0, t.getTop() - AndroidUtilities.dp(8))));
        }
    }

    private static File cacheFile(String name) {
        return new File(ApplicationLoader.applicationContext.getFilesDir(), name);
    }

    private static String readCache(String name) {
        try (InputStream in = new FileInputStream(cacheFile(name))) {
            return readText(in);
        } catch (Throwable ignore) {
            return "";
        }
    }

    private static void writeCache(String name, String text) {
        try (FileOutputStream out = new FileOutputStream(cacheFile(name))) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        } catch (Throwable ignore) {
        }
    }

    private static String readText(InputStream in) throws java.io.IOException {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final byte[] buf = new byte[4096];
        for (int n; (n = in.read(buf)) != -1; ) {
            out.write(buf, 0, n);
            if (out.size() > 512 * 1024) {
                throw new java.io.IOException("too large");
            }
        }
        return out.toString("UTF-8");
    }

    private static String download(String name) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(REMOTE + name).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            if (c.getResponseCode() != 200) {
                return "";
            }
            try (InputStream in = c.getInputStream()) {
                return readText(in);
            }
        } catch (Throwable ignore) {
            return "";
        } finally {
            if (c != null) {
                c.disconnect();
            }
        }
    }

    private String docsAsset() {
        final String code = SealGramI18n.languageCode();
        if (!"uk".equals(code)) {
            try {
                final String name = assetBase + "_" + code + ".txt";
                ApplicationLoader.applicationContext.getAssets().open(name).close();
                return name;
            } catch (Throwable ignore) {
            }
        }
        return assetBase + ".txt";
    }

    private ArrayList<Section> load(String name) {
        try (InputStream in = ApplicationLoader.applicationContext.getAssets().open(name)) {
            return parse(readText(in));
        } catch (Throwable t) {
            final ArrayList<Section> out = new ArrayList<>();
            final Section s = new Section();
            s.id = "error";
            s.title = SealGramI18n.t("PdLoadFail");
            out.add(s);
            return out;
        }
    }

    private static ArrayList<Section> parse(String text) {
        final ArrayList<Section> out = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8))) {
            Section cur = null;
            boolean inCode = false;
            String line;
            while ((line = r.readLine()) != null) {
                if (line.startsWith("```")) {
                    inCode = !inCode;
                }
                if (!inCode && line.startsWith("## ")) {
                    final String[] parts = line.substring(3).split("\\|", 2);
                    cur = new Section();
                    cur.id = parts[0].trim();
                    cur.title = parts.length > 1 ? parts[1].trim() : cur.id;
                    out.add(cur);
                } else if (cur != null) {
                    cur.body.append(line).append('\n');
                }
            }
        } catch (Throwable ignore) {
        }
        return out;
    }

    private void addSection(LinearLayout card, Section s, boolean open) {
        final TextView head = new TextView(ctx);
        head.setTextSize(16);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        head.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        head.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(16), AndroidUtilities.dp(18), AndroidUtilities.dp(16));
        final LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(AndroidUtilities.dp(18), 0, AndroidUtilities.dp(18), AndroidUtilities.dp(14));
        fillBody(body, s.body.toString());
        body.setVisibility(open ? View.VISIBLE : View.GONE);
        head.setText((open ? "▾  " : "▸  ") + s.title);
        head.setOnClickListener(v -> {
            final boolean show = body.getVisibility() != View.VISIBLE;
            body.setVisibility(show ? View.VISIBLE : View.GONE);
            head.setText((show ? "▾  " : "▸  ") + s.title);
        });
        card.addView(head);
        card.addView(body);
    }

    private void fillBody(LinearLayout body, String text) {
        final String[] parts = text.split("```", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i % 2 == 1) {
                addCode(body, parts[i].trim());
            } else {
                for (String para : parts[i].trim().split("\n\n")) {
                    if (!para.trim().isEmpty()) {
                        addText(body, para.trim());
                    }
                }
            }
        }
    }

    private void addText(LinearLayout body, String text) {
        final TextView t = new TextView(ctx);
        t.setText(text);
        t.setTextSize(14);
        t.setLineSpacing(AndroidUtilities.dp(2), 1f);
        t.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = AndroidUtilities.dp(10);
        body.addView(t, lp);
    }

    private void addCode(LinearLayout body, String code) {
        final TextView t = new TextView(ctx);
        t.setText(code);
        t.setTypeface(Typeface.MONOSPACE);
        t.setTextSize(12.5f);
        t.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        t.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));
        final GradientDrawable bg = new GradientDrawable();
        bg.setColor(Theme.getColor(Theme.key_windowBackgroundGray));
        bg.setCornerRadius(AndroidUtilities.dp(10));
        t.setBackground(bg);
        t.setOnClickListener(v -> {
            AndroidUtilities.addToClipboard(code);
            Toast.makeText(ctx, SealGramI18n.t("PdCopied"), Toast.LENGTH_SHORT).show();
        });
        final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = AndroidUtilities.dp(12);
        body.addView(t, lp);
    }
}
