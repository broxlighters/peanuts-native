package dev.peanuts.ui;

import android.content.Context;
import android.content.res.Resources;
import android.view.View;

import dev.peanuts.app.R;

/** The launcher cap is an integer. Render it separately for the row, picker and search languages. */
public final class SettingsText {
    private SettingsText() {}

    public static String capTitle(Context c) {
        return AppLanguage.resources(c).getString(R.string.setting_frame_rate_cap_title);
    }

    public static String capLabel(Context c, int fps) {
        return capLabel(AppLanguage.resources(c), fps);
    }

    private static String capLabel(Resources r, int fps) {
        if (fps < 0) return r.getString(R.string.setting_frame_rate_default);
        if (fps == 0) return r.getString(R.string.setting_frame_rate_own);
        return r.getString(R.string.setting_frame_rate_value, fps);
    }

    public static String updateCap(View row, int fps) {
        Resources r = AppLanguage.resources(row.getContext());
        String value = capLabel(r, fps);
        row.setTag(R.id.settings_cap_fps, fps);
        row.setContentDescription(r.getString(R.string.setting_frame_rate_description,
                r.getString(R.string.setting_frame_rate_cap_title), value));
        return value;
    }

    static SettingsHelp.Help capHelp(Context c) {
        Resources r = AppLanguage.resources(c);
        return new SettingsHelp.Help(r.getString(R.string.setting_frame_rate_cap_help), capLabel(r, 60));
    }

    static String capTerms(Resources r, View row) {
        Object fps = row.getTag(R.id.settings_cap_fps);
        return r.getString(R.string.setting_frame_rate_cap_title) + " " + r.getString(R.string.setting_frame_rate_cap_help)
                + (fps instanceof Integer ? " " + capLabel(r, (int) fps) : "");
    }
}
