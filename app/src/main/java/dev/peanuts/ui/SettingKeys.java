package dev.peanuts.ui;

/** Stable settings keys and the English names accepted by existing commands. */
public final class SettingKeys {
    public static final String FRAME_RATE_CAP = "graphics.frame_rate_cap";
    static final String HAPTICS = "app.haptics";
    static final String MOTION = "app.motion";
    static final String SOUNDS = "app.sounds";
    static final String MIX_AUDIO = "app.mix_audio";

    private static final String[][] COMMANDS = {
            {FRAME_RATE_CAP, "Frame rate cap"},
            {HAPTICS, "Haptics"},
            {MOTION, "Motion"},
            {SOUNDS, "Sounds"},
            {MIX_AUDIO, "Play with other apps' sound"}
    };

    private SettingKeys() {}

    static String commandKey(String name) {
        for (String[] row : COMMANDS)
            if (row[0].equalsIgnoreCase(name) || row[1].equalsIgnoreCase(name)) return row[0];
        return null;
    }

    static String id(String name) {
        String key = commandKey(name);
        return key != null ? key : name;
    }

    static String alias(String key) {
        for (String[] row : COMMANDS) if (row[0].equals(key)) return row[1];
        return key;
    }
}
