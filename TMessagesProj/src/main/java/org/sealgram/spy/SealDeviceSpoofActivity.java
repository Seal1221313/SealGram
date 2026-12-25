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
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.SealGramI18n;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.SealGramHubActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class SealDeviceSpoofActivity extends BaseFragment {

    private LinearLayout root;
    private Context ctx;

    @Override
    public View createView(Context context) {
        ctx = context;
        SealGramHubActivity.setupBar(actionBar, SealGramI18n.t("DeviceTitle"), this::finishFragment);
        root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, AndroidUtilities.dp(12), 0, AndroidUtilities.dp(24));
        render();
        fragmentView = SealGramHubActivity.scroll(context, root);
        return fragmentView;
    }

    private void render() {
        root.removeAllViews();
        LinearLayout main = SealGramHubActivity.card(ctx, root);
        SealGramHubActivity.toggle(ctx, main, R.drawable.settings_devices,
                SealGramI18n.t("DeviceRun"), SealGramI18n.t("DeviceRunDesc"),
                SealDeviceSpoof.isEnabled(), on -> {
                    if (on && !SealDeviceSpoof.hasSelection()) {
                        AndroidUtilities.runOnUIThread(this::render);
                        showNeedPickDialog();
                        return;
                    }
                    SealDeviceSpoof.setEnabled(on);
                    AndroidUtilities.runOnUIThread(this::render);
                });

        SealGramHubActivity.header(ctx, root, SealGramI18n.t("DeviceHeader"));
        LinearLayout card = SealGramHubActivity.card(ctx, root);
        String notSelected = SealGramI18n.t("GeoNotSelected");
        String label = SealDeviceSpoof.deviceLabel();
        String os = SealDeviceSpoof.systemVersionLabel();
        String app = SealDeviceSpoof.appVersionLabel();
        SealGramHubActivity.row(ctx, card, R.drawable.settings_devices, SealGramI18n.t("DeviceModel"),
                label != null ? label : notSelected, null);
        SealGramHubActivity.row(ctx, card, R.drawable.msg_info, SealGramI18n.t("DeviceOs"),
                os != null ? os : notSelected, null);
        SealGramHubActivity.row(ctx, card, R.drawable.msg_info, SealGramI18n.t("DeviceApp"),
                app != null && !app.isEmpty() ? app : notSelected, null);
        SealGramHubActivity.row(ctx, card, R.drawable.msg_add, SealGramI18n.t("DevicePick"),
                null, this::showBrandPicker);
        SealGramHubActivity.row(ctx, card, R.drawable.msg_retry, SealGramI18n.t("DeviceReroll"),
                SealGramI18n.t("DeviceRerollValue"), () -> {
                    SealDeviceSpoof.reroll();
                    render();
                    Toast.makeText(ctx, SealGramI18n.t("DeviceChanged"), Toast.LENGTH_SHORT).show();
                });
        SealGramHubActivity.note(ctx, root, SealGramI18n.t("DeviceNote"));
    }

    private void showNeedPickDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SealGramI18n.t("DeviceNeedPick"));
        builder.setMessage(SealGramI18n.t("DeviceNeedPickDesc"));
        builder.setPositiveButton(SealGramI18n.t("DeviceRandom"), (dialog, which) -> {
            SealDeviceSpoof.reroll();
            render();
            Toast.makeText(ctx, SealGramI18n.t("DeviceChanged"), Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton(SealGramI18n.t("DevicePick"), (dialog, which) -> showBrandPicker());
        builder.setNeutralButton(SealGramI18n.t("CommonCancel"), null);
        showDialog(builder.create());
    }

    private void showBrandPicker() {
        final Map<String, List<SealDeviceSpoof.Device>> byBrand =
                new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        try {
            SealDeviceSpoof.Device[] all = SealDeviceSpoof.devices();
            for (SealDeviceSpoof.Device device : all) {
                List<SealDeviceSpoof.Device> list = byBrand.get(device.brand);
                if (list == null) {
                    list = new ArrayList<>();
                    byBrand.put(device.brand, list);
                }
                list.add(device);
            }
        } catch (Throwable ignore) {
            return;
        }
        if (byBrand.isEmpty()) {
            return;
        }
        final String[] brands = byBrand.keySet().toArray(new String[0]);
        CharSequence[] names = new CharSequence[brands.length];
        for (int i = 0; i < brands.length; i++) {
            List<SealDeviceSpoof.Device> list = byBrand.get(brands[i]);
            names[i] = brands[i] + " · " + (list != null ? list.size() : 0);
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SealGramI18n.t("DevicePickBrand"));
        builder.setItems(names, (dialog, which) -> showModelPicker(brands[which], byBrand.get(brands[which])));
        showDialog(builder.create());
    }

    private void showModelPicker(final String brand, final List<SealDeviceSpoof.Device> source) {
        if (source == null || source.isEmpty()) {
            return;
        }
        final List<SealDeviceSpoof.Device> sorted = new ArrayList<>(source);
        Collections.sort(sorted, (a, b) -> {
            if (a.ios != b.ios) {
                return a.ios ? -1 : 1;
            }
            if (a.ios) {
                int c = compareIosVersions(b.iosVersion, a.iosVersion);
                if (c != 0) {
                    return c;
                }
            } else {
                int c = Integer.compare(b.sdk, a.sdk);
                if (c != 0) {
                    return c;
                }
            }
            return b.model.compareToIgnoreCase(a.model);
        });

        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(4), AndroidUtilities.dp(16), 0);

        final EditText search = new EditText(ctx);
        search.setHint(SealGramI18n.t("DeviceSearch"));
        search.setSingleLine(true);
        search.setTextSize(16);
        search.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        search.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        container.addView(search, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final ListView listView = new ListView(ctx);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setVerticalScrollBarEnabled(true);
        container.addView(listView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(380)));

        final List<SealDeviceSpoof.Device> shown = new ArrayList<>(sorted);
        final List<String> labels = new ArrayList<>();
        for (SealDeviceSpoof.Device device : sorted) {
            labels.add(displayString(device));
        }
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                ctx, android.R.layout.simple_list_item_1, labels) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
                tv.setTextSize(16);
                tv.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12));
                return tv;
            }
        };
        listView.setAdapter(adapter);

        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SealGramI18n.t("DevicePickModel") + " · " + brand + " (" + sorted.size() + ")");
        builder.setView(container);
        builder.setNegativeButton(SealGramI18n.t("CommonCancel"), null);
        final AlertDialog dialog = builder.create();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= shown.size()) {
                return;
            }
            SealDeviceSpoof.select(shown.get(position));
            dialog.dismiss();
            render();
            Toast.makeText(ctx, SealGramI18n.t("DeviceChanged"), Toast.LENGTH_SHORT).show();
        });

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s == null ? "" : s.toString().trim().toLowerCase(Locale.ROOT);
                shown.clear();
                labels.clear();
                for (SealDeviceSpoof.Device device : sorted) {
                    String text = displayString(device);
                    if (query.isEmpty() || text.toLowerCase(Locale.ROOT).contains(query)) {
                        shown.add(device);
                        labels.add(text);
                    }
                }
                adapter.notifyDataSetChanged();
                if (listView.getCount() > 0) {
                    listView.setSelection(0);
                }
            }
        });

        showDialog(dialog);
    }

    private static String displayString(SealDeviceSpoof.Device device) {
        return device.label() + "  ·  " + device.osLabel();
    }

    private static int compareIosVersions(String a, String b) {
        try {
            String[] pa = a.split("\\.");
            String[] pb = b.split("\\.");
            int n = Math.max(pa.length, pb.length);
            for (int i = 0; i < n; i++) {
                int va = i < pa.length ? Integer.parseInt(pa[i].replaceAll("[^0-9]", "")) : 0;
                int vb = i < pb.length ? Integer.parseInt(pb[i].replaceAll("[^0-9]", "")) : 0;
                if (va != vb) {
                    return Integer.compare(va, vb);
                }
            }
            return 0;
        } catch (Throwable ignore) {
            return a.compareToIgnoreCase(b);
        }
    }
}
