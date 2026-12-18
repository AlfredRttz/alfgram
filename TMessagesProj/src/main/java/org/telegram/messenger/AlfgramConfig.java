package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

public final class AlfgramConfig {

    private static final String PREFS_NAME = "alfgram_config";
    private static final String KEY_GHOST_MODE = "ghost_mode";
    private static final String KEY_ANTI_DELETE = "anti_delete";
    private static final String KEY_SAVE_RESTRICTED = "save_restricted";

    private static final Object LOCK = new Object();
    private static volatile boolean loaded;
    private static volatile boolean ghostMode = false;
    private static volatile boolean antiDelete = true;
    private static volatile boolean saveRestricted = true;

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return null;
        }
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void ensureLoaded() {
        if (loaded) {
            return;
        }
        synchronized (LOCK) {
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
    }

    public static boolean isGhostMode() {
        ensureLoaded();
        return ghostMode;
    }

    public static boolean toggleGhostMode() {
        synchronized (LOCK) {
            ensureLoaded();
            ghostMode = !ghostMode;
            SharedPreferences prefs = getPrefs();
            if (prefs != null) {
                prefs.edit().putBoolean(KEY_GHOST_MODE, ghostMode).apply();
            }
            return ghostMode;
        }
    }

    public static boolean isAntiDelete() {
        ensureLoaded();
        return antiDelete;
    }

    public static boolean toggleAntiDelete() {
        synchronized (LOCK) {
            ensureLoaded();
            antiDelete = !antiDelete;
            SharedPreferences prefs = getPrefs();
            if (prefs != null) {
                prefs.edit().putBoolean(KEY_ANTI_DELETE, antiDelete).apply();
            }
            return antiDelete;
        }
    }

    public static boolean isSaveRestricted() {
        ensureLoaded();
        return saveRestricted;
    }

    public static boolean toggleSaveRestricted() {
        synchronized (LOCK) {
            ensureLoaded();
            saveRestricted = !saveRestricted;
            SharedPreferences prefs = getPrefs();
            if (prefs != null) {
                prefs.edit().putBoolean(KEY_SAVE_RESTRICTED, saveRestricted).apply();
            }
            return saveRestricted;
        }
    }

    static void resetForTest() {
        synchronized (LOCK) {
            loaded = false;
            ghostMode = false;
            antiDelete = true;
            saveRestricted = true;
        }
    }
}
