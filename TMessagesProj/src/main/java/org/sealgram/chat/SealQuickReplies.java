/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.chat;

import org.telegram.messenger.SealGramI18n;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ChatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public final class SealQuickReplies {

    private static final String KEY = "qr_json";
    private static final String KEY_SEND = "qr_send_direct";

    public static final class Item {
        public final String title;
        public final String text;

        Item(String title, String text) {
            this.title = title;
            this.text = text;
        }
    }

    private SealQuickReplies() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("sealgram", Context.MODE_PRIVATE);
    }

    public static ArrayList<Item> load() {
        final ArrayList<Item> list = new ArrayList<>();
        final String raw = prefs().getString(KEY, null);
        if (raw == null) {
            list.add(new Item(SealGramI18n.t("QrDefGreeting"), SealGramI18n.t("QrDefGreetingText")));
            list.add(new Item(SealGramI18n.t("QrDefBusy"), SealGramI18n.t("QrDefBusyText")));
            list.add(new Item(SealGramI18n.t("QrDefThanks"), SealGramI18n.t("QrDefThanksText")));
            save(list);
            return list;
        }
        try {
            final JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                final JSONObject o = arr.getJSONObject(i);
                list.add(new Item(o.optString("t"), o.optString("x")));
            }
        } catch (Throwable ignore) {
        }
        return list;
    }

    private static void save(ArrayList<Item> list) {
        final JSONArray arr = new JSONArray();
        try {
            for (Item it : list) {
                arr.put(new JSONObject().put("t", it.title).put("x", it.text));
            }
        } catch (Throwable ignore) {
        }
        prefs().edit().putString(KEY, arr.toString()).apply();
    }

    private static final String[] TAG_NAME = {"{name}", "{имя}", "{ім'я}", "{ім’я}", "{аты}"};
    private static final String[] TAG_GREETING = {"{greeting}", "{приветствие}", "{привітання}", "{сәлем}"};
    private static final String[] TAG_DATE = {"{date}", "{дата}", "{күні}"};
    private static final String[] TAG_TIME = {"{time}", "{время}", "{час}", "{уақыт}"};
    private static final String[] TAG_DAY = {"{day}", "{день}", "{апта}"};

    private static String replaceAll(String s, String[] tags, String value) {
        for (String tag : tags) {
            s = s.replace(tag, value);
        }
        return s;
    }

    public static String expand(String s, TLRPC.User user) {
        final Calendar c = Calendar.getInstance();
        final int h = c.get(Calendar.HOUR_OF_DAY);
        final String greeting = SealGramI18n.t(h < 5 ? "QrNight" : h < 12 ? "QrMorning" : h < 18 ? "QrDay" : "QrEvening");
        final String name = user != null ? UserObject.getFirstName(user) : "";
        final String date = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(c.getTime());
        final String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(c.getTime());
        final String day = new SimpleDateFormat("EEEE", new Locale(SealGramI18n.languageCode())).format(c.getTime());
        String out = s;
        for (String tag : TAG_NAME) {
            if (name == null || name.isEmpty()) {
                out = out.replace(", " + tag, "").replace(" " + tag, "").replace(tag, "");
            } else {
                out = out.replace(tag, name);
            }
        }
        out = replaceAll(out, TAG_GREETING, greeting);
        out = replaceAll(out, TAG_DATE, date);
        out = replaceAll(out, TAG_TIME, time);
        out = replaceAll(out, TAG_DAY, day);
        return out.trim();
    }

    public static void show(ChatActivity f) {
        final Activity activity = f.getParentActivity();
        final TLRPC.User peer = f.getCurrentUser();
        if (activity == null || peer == null || peer.bot) {
            return;
        }
        final ArrayList<Item> list = load();
        final boolean direct = prefs().getBoolean(KEY_SEND, false);
        final int n = list.size();
        final CharSequence[] labels = new CharSequence[n + 3];
        final int[] icons = new int[n + 3];
        for (int i = 0; i < n; i++) {
            labels[i] = list.get(i).title;
            icons[i] = R.drawable.msg_message;
        }
        labels[n] = SealGramI18n.t("QrNew");
        icons[n] = R.drawable.msg_add;
        labels[n + 1] = SealGramI18n.t("QrDelete");
        icons[n + 1] = R.drawable.msg_delete;
        labels[n + 2] = direct ? SealGramI18n.t("QrModeDirect") : SealGramI18n.t("QrModeInsert");
        icons[n + 2] = R.drawable.msg_send;

        final BottomSheet.Builder b = new BottomSheet.Builder(activity);
        b.setTitle(SealGramI18n.t("QrTitle"));
        b.setItems(labels, icons, (dialog, which) -> {
            if (which < n) {
                final String text = expand(list.get(which).text, f.getCurrentUser());
                if (text.isEmpty()) {
                    return;
                }
                if (direct) {
                    f.sealQuickSend(text);
                } else {
                    f.sealQuickInsert(text);
                }
            } else if (which == n) {
                showEditor(f);
            } else if (which == n + 1) {
                showDelete(f);
            } else {
                prefs().edit().putBoolean(KEY_SEND, !direct).apply();
                Toast.makeText(activity, SealGramI18n.t(!direct ? "QrWillSend" : "QrWillInsert"), Toast.LENGTH_SHORT).show();
            }
        });
        f.showDialog(b.create());
    }

    private static EditText field(Context ctx, String hint, boolean multiline) {
        final EditText e = new EditText(ctx);
        e.setHint(hint);
        e.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        e.setHintTextColor(Theme.getColor(Theme.key_dialogTextGray3));
        e.setTextSize(16);
        e.setInputType(multiline ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES : InputType.TYPE_CLASS_TEXT);
        if (multiline) {
            e.setMinLines(3);
            e.setGravity(Gravity.TOP);
        }
        return e;
    }

    private static void showEditor(ChatActivity f) {
        final Activity activity = f.getParentActivity();
        if (activity == null) {
            return;
        }
        final LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(8), AndroidUtilities.dp(24), 0);
        final EditText title = field(activity, SealGramI18n.t("QrName"), false);
        final EditText text = field(activity, SealGramI18n.format("QrTextHint", SealGramI18n.t("QrTagGreeting") + " " + SealGramI18n.t("QrTagName") + " " + SealGramI18n.t("QrTagDate") + " " + SealGramI18n.t("QrTagTime") + " " + SealGramI18n.t("QrTagDay")), true);
        box.addView(title);
        box.addView(text);
        final AlertDialog.Builder ab = new AlertDialog.Builder(activity);
        ab.setTitle(SealGramI18n.t("QrNew"));
        ab.setView(box);
        ab.setPositiveButton(SealGramI18n.t("CommonSave"), (d, w) -> {
            final String t = title.getText().toString().trim();
            final String x = text.getText().toString().trim();
            if (t.isEmpty() || x.isEmpty()) {
                return;
            }
            final ArrayList<Item> list = load();
            list.add(new Item(t, x));
            save(list);
        });
        ab.setNegativeButton(SealGramI18n.t("CommonCancel"), null);
        f.showDialog(ab.create());
    }

    private static void showDelete(ChatActivity f) {
        final Activity activity = f.getParentActivity();
        if (activity == null) {
            return;
        }
        final ArrayList<Item> list = load();
        if (list.isEmpty()) {
            return;
        }
        final CharSequence[] labels = new CharSequence[list.size()];
        final int[] icons = new int[list.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = list.get(i).title;
            icons[i] = R.drawable.msg_delete;
        }
        final BottomSheet.Builder b = new BottomSheet.Builder(activity);
        b.setTitle(SealGramI18n.t("QrWhichDelete"));
        b.setItems(labels, icons, (dialog, which) -> {
            list.remove(which);
            save(list);
        });
        f.showDialog(b.create());
    }
}
