package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

public final class AlfgramConfig {

    private static final String PREFS_NAME = "alfgram_config";
    private static final String KEY_GHOST_MODE = "ghost_mode";
    private static final String KEY_ANTI_DELETE = "anti_delete";
    private static final String KEY_SAVE_RESTRICTED = "save_restricted";

    private static volatile boolean loaded;
    private static volatile boolean ghostMode = false;
    private static volatile boolean antiDelete = true;
    private static volatile boolean saveRestricted = true;

    private static SharedPreferences getPrefs() {
        if (ApplicationLoader.applicationContext == null) {
            return null;
        }
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void ensureLoaded() {
        if (loaded) {
            return;
        }
        SharedPreferences prefs = getPrefs();
        if (prefs == null) {
            return;
        }
        ghostMode = prefs.getBoolean(KEY_GHOST_MODE, false);
        antiDelete = prefs.getBoolean(KEY_ANTI_DELETE, true);
        saveRestricted = prefs.getBoolean(KEY_SAVE_RESTRICTED, true);
        loaded = true;
    }

    public static boolean isGhostMode() {
        ensureLoaded();
        return ghostMode;
    }

    public static boolean toggleGhostMode() {
        ensureLoaded();
        ghostMode = !ghostMode;
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_GHOST_MODE, ghostMode).apply();
        }
        return ghostMode;
    }

    public static boolean isAntiDelete() {
        ensureLoaded();
        return antiDelete;
    }

    public static boolean toggleAntiDelete() {
        ensureLoaded();
        antiDelete = !antiDelete;
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_ANTI_DELETE, antiDelete).apply();
        }
        return antiDelete;
    }

    public static boolean isSaveRestricted() {
        ensureLoaded();
        return saveRestricted;
    }

    public static boolean toggleSaveRestricted() {
        ensureLoaded();
        saveRestricted = !saveRestricted;
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_SAVE_RESTRICTED, saveRestricted).apply();
        }
        return saveRestricted;
    }
}
