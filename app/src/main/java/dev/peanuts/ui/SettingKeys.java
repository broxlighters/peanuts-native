package dev.peanuts.ui;

/** Stable settings keys and the English names accepted by existing commands. */
public final class SettingKeys {
    public static final String FRAME_RATE_CAP = "graphics.frame_rate_cap";
    private static final String CAP_ALIAS = "Frame rate cap";

    private SettingKeys() {}

    static String id(String name) {
        return CAP_ALIAS.equalsIgnoreCase(name) || FRAME_RATE_CAP.equalsIgnoreCase(name) ? FRAME_RATE_CAP : name;
    }

    static String alias(String key) {
        return FRAME_RATE_CAP.equals(key) ? CAP_ALIAS : key;
    }
}
