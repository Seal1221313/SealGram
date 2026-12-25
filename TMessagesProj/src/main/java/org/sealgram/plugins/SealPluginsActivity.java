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
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.SealGramHubActivity;

import java.io.InputStream;
import java.util.List;

public class SealPluginsActivity extends BaseFragment {

    private static final int REQ_FILE = 9501;

    private LinearLayout root;
    private Context ctx;

    @Override
    public View createView(Context context) {
        ctx = context;
        SealGramHubActivity.setupBar(actionBar, SealGramI18n.t("PlTitle"), this::finishFragment);
        root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, AndroidUtilities.dp(12), 0, AndroidUtilities.dp(24));
        render();
        fragmentView = SealGramHubActivity.scroll(context, root);
        return fragmentView;
    }

    private void render() {
        root.removeAllViews();
        final LinearLayout intro = SealGramHubActivity.card(ctx, root);
        SealGramHubActivity.row(ctx, intro, R.drawable.msg_help, SealGramI18n.t("PlHow"), SealGramI18n.t("GsMore"), () -> presentFragment(new SealPluginDocsActivity("intro")));
        SealGramHubActivity.note(ctx, root, SealGramI18n.t("PlHowNote"));

        SealGramHubActivity.header(ctx, root, SealGramI18n.t("PlInstalled"));
        final List<SealPlugins.Plugin> list = SealPlugins.list();
        int shown = 0;
        for (SealPlugins.Plugin p : list) {
            if (p.builtin) {
                continue;
            }
            shown++;
            addCard(p);
        }
        if (shown == 0) {
            SealGramHubActivity.note(ctx, root, SealGramI18n.t("PlNone"));
        }

        SealGramHubActivity.header(ctx, root, SealGramI18n.t("PlAdd"));
        final LinearLayout add = SealGramHubActivity.card(ctx, root);
        SealGramHubActivity.row(ctx, add, R.drawable.msg_download, SealGramI18n.t("PlAddFile"), null, this::pickFile);
        SealGramHubActivity.row(ctx, add, R.drawable.msg_copy, SealGramI18n.t("PlAddClip"), null, this::fromClipboard);
        SealGramHubActivity.row(ctx, add, R.drawable.msg_recent, SealGramI18n.t("PlRefresh"), null, () -> {
            Utilities.globalQueue.postRunnable(() -> {
                SealPlugins.refresh();
                AndroidUtilities.runOnUIThread(this::render);
            });
        });
        SealGramHubActivity.note(ctx, root, SealGramI18n.t("PlAddNote"));
    }

    private void addCard(SealPlugins.Plugin p) {
        final LinearLayout c = SealGramHubActivity.card(ctx, root);
        String sub = p.builtin ? SealGramI18n.t("PlGhostDesc") : p.description;
        if (p.error != null) {
            sub = (sub.isEmpty() ? "" : sub + "\n") + "⚠ " + p.error;
        }
        SealGramHubActivity.toggle(ctx, c, p.builtin ? R.drawable.ghost : R.drawable.msg_instant, (p.builtin ? SealGramI18n.t("PlGhostName") : p.name) + " · v" + p.version, sub, p.enabled, on -> {
            Utilities.globalQueue.postRunnable(() -> {
                SealPlugins.setEnabled(p, on);
                AndroidUtilities.runOnUIThread(this::render);
            });
        });
        SealGramHubActivity.row(ctx, c, R.drawable.msg_info, SealGramI18n.t("GsMore"), null, () -> presentFragment(new SealPluginDocsActivity(p.builtin ? "ghost" : "intro")));
        final int lines = p.logLines().size();
        SealGramHubActivity.row(ctx, c, R.drawable.msg_log, SealGramI18n.t("PlLog"), lines == 0 ? null : String.valueOf(lines), () -> showLog(p));
        if (!p.builtin) {
            SealGramHubActivity.row(ctx, c, R.drawable.msg_delete, SealGramI18n.t("PlDelete"), null, () -> confirmRemove(p));
        }
    }

    private void showLog(SealPlugins.Plugin p) {
        if (getParentActivity() == null) {
            return;
        }
        final List<String> lines = p.logLines();
        final AlertDialog.Builder ab = new AlertDialog.Builder(getParentActivity());
        ab.setTitle(SealGramI18n.format("PlLogTitle", p.name));
        ab.setMessage(lines.isEmpty() ? SealGramI18n.t("PlLogEmpty") : android.text.TextUtils.join("\n", lines));
        ab.setPositiveButton("OK", null);
        showDialog(ab.create());
    }

    private void confirmRemove(SealPlugins.Plugin p) {
        if (getParentActivity() == null) {
            return;
        }
        final AlertDialog.Builder ab = new AlertDialog.Builder(getParentActivity());
        ab.setTitle(SealGramI18n.t("PlDeleteQ"));
        ab.setMessage(p.name);
        ab.setPositiveButton(SealGramI18n.t("PlDelete"), (d, w) -> Utilities.globalQueue.postRunnable(() -> {
            SealPlugins.remove(p);
            AndroidUtilities.runOnUIThread(this::render);
        }));
        ab.setNegativeButton(SealGramI18n.t("CommonCancel"), null);
        showDialog(ab.create());
    }

    private void pickFile() {
        final Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        startActivityForResult(i, REQ_FILE);
    }

    private void fromClipboard() {
        final ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        final ClipData d = cm != null ? cm.getPrimaryClip() : null;
        final CharSequence text = d != null && d.getItemCount() > 0 ? d.getItemAt(0).coerceToText(ctx) : null;
        if (text == null || text.toString().trim().isEmpty()) {
            Toast.makeText(ctx, SealGramI18n.t("PlClipEmpty"), Toast.LENGTH_SHORT).show();
            return;
        }
        installAsync(null, text.toString());
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQ_FILE || resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        final Uri uri = data.getData();
        String name = null;
        try (Cursor c = ctx.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                final String n = c.getString(0);
                if (n != null) {
                    name = n.contains(".") ? n.substring(0, n.lastIndexOf('.')) : n;
                }
            }
        } catch (Throwable ignore) {
        }
        final String suggested = name;
        String src;
        try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
            src = SealPlugins.readAll(in);
        } catch (Throwable t) {
            Toast.makeText(ctx, SealGramI18n.t("PlReadFail"), Toast.LENGTH_LONG).show();
            return;
        }
        installAsync(suggested, src);
    }

    private void installAsync(String suggestedName, String source) {
        Utilities.globalQueue.postRunnable(() -> {
            final String error = SealPlugins.install(suggestedName, source);
            AndroidUtilities.runOnUIThread(() -> {
                Toast.makeText(ctx, error == null ? SealGramI18n.t("PlAdded") : error, Toast.LENGTH_LONG).show();
                render();
            });
        });
    }
}
