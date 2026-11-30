package com.termux.x11.utils;

/**
 * Pure policy for the Omarchy extra-keys bar: default layout, automatic upgrade
 * from Termux:X11's legacy default layout, and one-shot modifier auto-release
 * rules. Zero Android dependencies so JVM tests can exercise it directly.
 */
public final class ExtraKeysPolicy {
    public static final String LEGACY_DEFAULT_EXTRA_KEYS =
            "[['ESC','/',{key: '-', popup: '|'},'HOME','UP','END','PGUP','PREFERENCES'], "
                    + "['TAB','CTRL','ALT','LEFT','DOWN','RIGHT','PGDN','KEYBOARD']]";

    public static final String OMARCHY_DEFAULT_EXTRA_KEYS =
            "[['ESC',{key: 'SHIFT', popup: '/'},{key: '-', popup: '|'},"
                    + "{key: 'META', display: 'SUPER', popup: 'HOME'},'UP',"
                    + "{key: 'SPACE', popup: 'END'},'PGUP','PREFERENCES'], "
                    + "['TAB','CTRL','ALT','LEFT','DOWN','RIGHT','PGDN','KEYBOARD']]";

    private ExtraKeysPolicy() {}

    public static String resolveConfig(String stored) {
        if (stored == null)
            return OMARCHY_DEFAULT_EXTRA_KEYS;
        String trimmed = stored.trim();
        if (trimmed.isEmpty() || trimmed.equals(LEGACY_DEFAULT_EXTRA_KEYS))
            return OMARCHY_DEFAULT_EXTRA_KEYS;
        return stored;
    }

    public static boolean isModifierKey(String key) {
        if (key == null)
            return false;
        return "CTRL".equalsIgnoreCase(key)
                || "ALT".equalsIgnoreCase(key)
                || "SHIFT".equalsIgnoreCase(key)
                || "META".equalsIgnoreCase(key)
                || "SUPER".equalsIgnoreCase(key)
                || "FN".equalsIgnoreCase(key);
    }

    public static boolean shouldAutoUnsetModifiers(boolean useTermuxEKBarBehaviour, String key) {
        return useTermuxEKBarBehaviour
                && key != null
                && !key.isEmpty()
                && !isModifierKey(key);
    }
}
