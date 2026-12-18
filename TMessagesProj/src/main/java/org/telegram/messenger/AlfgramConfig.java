package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;

public final class AlfgramConfig {

    private static final String PREFS_NAME = "alfgram_config";
    private static final String KEY_GHOST_MODE = "ghost_mode";
    private static final String KEY_ANTI_DELETE = "anti_delete";
    private static final String KEY_SAVE_RESTRICTED = "save_restricted";
    private static final String KEY_SHOW_SECONDS = "show_seconds";
    private static final String KEY_HIDE_STORIES = "hide_stories";
    private static final String KEY_DISABLE_NEXT_CHANNEL = "disable_next_channel";
    private static final String KEY_CONFIRM_CALLS = "confirm_calls";

    private static final int MAX_DELETED_TRACKED = 2000;
    private static final Object LOCK = new Object();
    private static final LinkedHashSet<Long> DELETED_KEYS = new LinkedHashSet<>();

    private static volatile boolean loaded;
    private static volatile boolean ghostMode = false;
    private static volatile boolean antiDelete = true;
    private static volatile boolean saveRestricted = true;
    private static volatile boolean showSeconds = false;
    private static volatile boolean hideStories = false;
    private static volatile boolean disableNextChannel = true;
    private static volatile boolean confirmCalls = true;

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
            showSeconds = prefs.getBoolean(KEY_SHOW_SECONDS, false);
            hideStories = prefs.getBoolean(KEY_HIDE_STORIES, false);
            disableNextChannel = prefs.getBoolean(KEY_DISABLE_NEXT_CHANNEL, true);
            confirmCalls = prefs.getBoolean(KEY_CONFIRM_CALLS, true);
            loaded = true;
        }
    }

    private static void saveBool(String key, boolean val) {
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putBoolean(key, val).apply();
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
            saveBool(KEY_GHOST_MODE, ghostMode);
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
            saveBool(KEY_ANTI_DELETE, antiDelete);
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
            saveBool(KEY_SAVE_RESTRICTED, saveRestricted);
            return saveRestricted;
        }
    }

    public static boolean isShowSeconds() {
        ensureLoaded();
        return showSeconds;
    }

    public static boolean toggleShowSeconds() {
        synchronized (LOCK) {
            ensureLoaded();
            showSeconds = !showSeconds;
            saveBool(KEY_SHOW_SECONDS, showSeconds);
            return showSeconds;
        }
    }

    public static boolean isHideStories() {
        ensureLoaded();
        return hideStories;
    }

    public static boolean toggleHideStories() {
        synchronized (LOCK) {
            ensureLoaded();
            hideStories = !hideStories;
            saveBool(KEY_HIDE_STORIES, hideStories);
            return hideStories;
        }
    }

    public static boolean isDisableNextChannel() {
        ensureLoaded();
        return disableNextChannel;
    }

    public static boolean toggleDisableNextChannel() {
        synchronized (LOCK) {
            ensureLoaded();
            disableNextChannel = !disableNextChannel;
            saveBool(KEY_DISABLE_NEXT_CHANNEL, disableNextChannel);
            return disableNextChannel;
        }
    }

    public static boolean isConfirmCalls() {
        ensureLoaded();
        return confirmCalls;
    }

    public static boolean toggleConfirmCalls() {
        synchronized (LOCK) {
            ensureLoaded();
            confirmCalls = !confirmCalls;
            saveBool(KEY_CONFIRM_CALLS, confirmCalls);
            return confirmCalls;
        }
    }

    private static long makeDeletedKey(long dialogId, int msgId) {
        return (dialogId << 32) ^ (msgId & 0xffffffffL);
    }

    public static void markMessagesDeleted(long dialogId, List<Integer> msgIds) {
        if (msgIds == null || msgIds.isEmpty()) {
            return;
        }
        synchronized (LOCK) {
            for (int i = 0; i < msgIds.size(); i++) {
                Integer id = msgIds.get(i);
                if (id != null) {
                    DELETED_KEYS.add(makeDeletedKey(dialogId, id));
                }
            }
            while (DELETED_KEYS.size() > MAX_DELETED_TRACKED) {
                Iterator<Long> it = DELETED_KEYS.iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                } else {
                    break;
                }
            }
        }
    }

    public static boolean isMessageDeleted(long dialogId, int msgId) {
        synchronized (LOCK) {
            if (DELETED_KEYS.isEmpty()) {
                return false;
            }
            return DELETED_KEYS.contains(makeDeletedKey(dialogId, msgId))
                    || DELETED_KEYS.contains(makeDeletedKey(0L, msgId));
        }
    }

    static void resetForTest() {
        synchronized (LOCK) {
            loaded = false;
            ghostMode = false;
            antiDelete = true;
            saveRestricted = true;
            showSeconds = false;
            hideStories = false;
            disableNextChannel = true;
            confirmCalls = true;
            DELETED_KEYS.clear();
        }
    }
}
