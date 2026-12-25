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
import android.view.View;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.SealGramI18n;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.SealGramHubActivity;

public class SealGeoSpoofActivity extends BaseFragment {

    private LinearLayout root;
    private Context ctx;

    @Override
    public View createView(Context context) {
        ctx = context;
        SealGramHubActivity.setupBar(actionBar, SealGramI18n.t("GeoTitle"), this::finishFragment);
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
        SealGramHubActivity.toggle(ctx, main, R.drawable.msg_location,
                SealGramI18n.t("GeoRun"), SealGramI18n.t("GeoRunDesc"),
                SealGeoSpoof.isActive(), on -> {
                    if (on && !SealGeoSpoof.hasTarget()) {
                        SealGeoSpoof.activateRandom();
                    } else {
                        SealGeoSpoof.setActive(on);
                    }
                    AndroidUtilities.runOnUIThread(this::render);
                });
        SealGramHubActivity.toggle(ctx, main, SealGramI18n.t("GeoAuto"), SealGramI18n.t("GeoAutoDesc"),
                SealGeoSpoof.autoStart(), SealGeoSpoof::setAutoStart);

        SealGramHubActivity.header(ctx, root, SealGramI18n.t("GeoPlace"));
        LinearLayout place = SealGramHubActivity.card(ctx, root);
        String title = SealGeoSpoof.countryTitle();
        SealGramHubActivity.row(ctx, place, R.drawable.msg_map, SealGramI18n.t("GeoCountry"),
                title == null ? SealGramI18n.t("GeoNotSelected") : title, this::showCountryPicker);
        if (SealGeoSpoof.hasTarget()) {
            SealGramHubActivity.row(ctx, place, R.drawable.msg_pin, SealGramI18n.t("GeoReroll"),
                    SealGeoSpoof.coordsText(), () -> {
                        SealGeoSpoof.rerollPoint();
                        render();
                    });
        }
        SealGramHubActivity.note(ctx, root, SealGramI18n.t("GeoNote"));
    }

    private void showCountryPicker() {
        final SealGeoSpoof.Country[] list = SealGeoSpoof.countries();
        CharSequence[] names = new CharSequence[list.length];
        for (int i = 0; i < list.length; i++) {
            names[i] = list[i].title();
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SealGramI18n.t("GeoCountry"));
        builder.setItems(names, (dialog, which) -> {
            SealGeoSpoof.selectCountry(list[which].code);
            SealGeoSpoof.setActive(true);
            render();
        });
        showDialog(builder.create());
    }
}
