package dev.peanuts.ui;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;

import dev.peanuts.app.R;

import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Fixed launcher copy only. The original labels also identify settings in navigation and search. */
public final class AppText {
    private AppText() {}

    private static volatile Map<String, String> dictionary;
    private static final Pattern STEP = Pattern.compile("Step ([0-9]+) of ([0-9]+)");
    private static final Pattern FOUND = Pattern.compile("([0-9]+) games? found");
    // Separators in the launcher's original English values.
    private static final char MIDDLE_DOT = '\u00b7';
    private static final String SEPARATOR = " " + MIDDLE_DOT + " ";
    private static final Pattern OVERLAY = Pattern.compile("On" + SEPARATOR + "([0-9]+) of ([0-9]+) items");
    private static final Pattern SCANNING = Pattern.compile("Looking in ([0-9]+) folders?…");
    private static final Pattern SCANNED = Pattern.compile("Done: ([0-9]+) games? in your library[.] Tap to read the folders again[.]");
    private static final Pattern FRAME_RATE = Pattern.compile("([0-9]{1,4}) fps");
    private static final Pattern COUNT = Pattern.compile("([0-9]+) (seconds?|saves?|Miis?, shared by every user)");

    private static Map<String, String> terms(Resources r) {
        Map<String, String> ready = dictionary;
        if (ready != null) return ready;
        synchronized (AppText.class) {
            if (dictionary != null) return dictionary;
            Map<String, String> values = new HashMap<>();
            try (XmlResourceParser xml = r.getXml(R.xml.ui_zh_hans)) {
                while (xml.next() != XmlResourceParser.END_DOCUMENT) {
                    if (xml.getEventType() != XmlResourceParser.START_TAG) continue;
                    String key = xml.getAttributeValue(null, "key");
                    if (key == null) continue;
                    if ("help".equals(xml.getName())) key = "help/" + key;
                    values.put(key, xml.getAttributeValue(null, "value"));
                }
            } catch (IOException | XmlPullParserException e) {
                throw new IllegalStateException("Invalid launcher translations", e);
            }
            dictionary = Collections.unmodifiableMap(values);
            return dictionary;
        }
    }

    public static String display(Context c, String english) {
        if (english == null || english.isEmpty() || !AppLanguage.chinese(c)) return english;
        Resources r = AppLanguage.resources(c);
        String translated = terms(r).get(english);
        if (translated != null) return translated;
        String prefix = "Phone's language" + SEPARATOR;
        if (english.startsWith(prefix))
            return display(c, "Phone's language") + "（" + display(c, english.substring(prefix.length())) + "）";
        Matcher m = FRAME_RATE.matcher(english);
        if (m.matches()) return r.getString(R.string.setting_frame_rate_value, Integer.parseInt(m.group(1)));
        m = COUNT.matcher(english);
        if (m.matches()) {
            String unit = m.group(2);
            return m.group(1) + (unit.startsWith("second") ? " 秒" : unit.startsWith("save") ? " 个存档" : " 个 Mii，由所有用户共享");
        }
        m = STEP.matcher(english);
        if (m.matches()) return r.getString(R.string.look_setup_step, m.group(1), m.group(2));
        m = FOUND.matcher(english);
        if (m.matches()) return r.getString(R.string.look_setup_games_found, m.group(1));
        m = OVERLAY.matcher(english);
        if (m.matches()) return "已开启 " + m.group(1) + " / " + m.group(2) + " 项";
        m = SCANNING.matcher(english);
        if (m.matches()) return "正在扫描 " + m.group(1) + " 个文件夹…";
        m = SCANNED.matcher(english);
        if (m.matches()) return "游戏库中有 " + m.group(1) + " 款游戏。点按可重新扫描。";
        if (english.startsWith("What is new in ")) return english.substring("What is new in ".length()) + " 版更新内容";
        if (english.startsWith("Peanuts Native ") && english.endsWith(SEPARATOR + "release app only"))
            return english.replace("release app only", "仅限正式版");
        if (english.startsWith("Firmware added from ")) return "固件来源：" + english.substring("Firmware added from ".length());
        if (english.startsWith("On" + SEPARATOR)) return "已开启 " + english.substring(2 + SEPARATOR.length());
        return english;
    }

    public static String[] labels(Context c, String[] english) {
        String[] out = english.clone();
        for (int i = 0; i < out.length; i++) out[i] = display(c, out[i]);
        return out;
    }

    static String help(Context c, String key, String fallback) {
        return AppLanguage.chinese(c) ? terms(c.getResources()).getOrDefault("help/" + key, fallback) : fallback;
    }

    static String search(Resources zh, String key, String section, String group) {
        Map<String, String> words = terms(zh);
        return words.getOrDefault(key, "") + " " + words.getOrDefault(section, "") + " "
                + words.getOrDefault(group, "") + " " + words.getOrDefault("help/" + key, "");
    }
}
