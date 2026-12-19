package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class AlfgramConfig {

    private static final String PREFS_NAME = "alfgram_config";
    private static final String KEY_GHOST_MODE = "ghost_mode";
    private static final String KEY_ANTI_DELETE = "anti_delete";
    private static final String KEY_SAVE_RESTRICTED = "save_restricted";
    private static final String KEY_SHOW_SECONDS = "show_seconds";
    private static final String KEY_HIDE_STORIES = "hide_stories";
    private static final String KEY_DISABLE_NEXT_CHANNEL = "disable_next_channel";
    private static final String KEY_CONFIRM_CALLS = "confirm_calls";
    private static final String KEY_EDIT_HISTORY = "edit_history";
    private static final String KEY_SEND_READ_ON_ACTION = "send_read_on_action";
    private static final String KEY_KEEP_EXPIRING_MEDIA = "keep_expiring_media";
    private static final String KEY_HIDE_SIMILAR_CHANNELS = "hide_similar_channels";
    private static final String KEY_FORWARD_NO_QUOTE = "forward_no_quote";
    private static final String KEY_DISABLE_PROXIMITY = "disable_proximity";
    private static final String KEY_HIDE_PHONE_NUMBER = "hide_phone_number";
    private static final String KEY_SHOW_ID_AND_DC = "show_id_and_dc";
    private static final String KEY_HIDE_ALL_CHATS_TAB = "hide_all_chats_tab";
    private static final String KEY_DOUBLE_TAP_ACTION = "double_tap_action";
    private static final String KEY_CUSTOM_FONT = "custom_font";
    private static final String KEY_GHOST_DONT_READ = "ghost_v2_dont_read";
    private static final String KEY_GHOST_DONT_READ_STORIES = "ghost_v2_dont_read_stories";
    private static final String KEY_GHOST_DONT_SEND_TYPING = "ghost_v2_dont_send_typing";
    private static final String KEY_GHOST_STAY_OFFLINE = "ghost_v2_stay_offline";
    private static final String KEY_FREE_TRANSLATOR = "free_translator";
    private static final String KEY_HIDE_SPONSORED = "hide_sponsored";
    private static final String KEY_GHOST_EXCLUDED = "ghost_excluded_dialogs";
    private static final String KEY_GHOST_INCLUDED = "ghost_included_dialogs";
    private static final String KEY_DEFAULT_SILENT_SEND = "default_silent_send";
    private static final String KEY_AUTO_DELETE_TIMERS = "auto_delete_timers";
    private static final String KEY_DATA_SAVER = "data_saver";
    private static final String KEY_HIDE_KEYBOARD_ON_SCROLL = "hide_keyboard_on_scroll";

    public static final int DOUBLE_TAP_REACTION = 0;
    public static final int DOUBLE_TAP_REPLY = 1;
    public static final int DOUBLE_TAP_COPY = 2;
    public static final int DOUBLE_TAP_FORWARD = 3;

    private static final int MAX_DELETED_TRACKED = 2000;
    private static final int MAX_EDIT_TRACKED = 1500;
    private static final Object LOCK = new Object();
    private static final LinkedHashSet<Long> DELETED_KEYS = new LinkedHashSet<>();
    private static final LinkedHashMap<Long, String> MESSAGE_TEXT_CACHE = new LinkedHashMap<>();
    private static final HashSet<Long> GHOST_EXCLUDED = new HashSet<>();
    private static final HashSet<Long> GHOST_INCLUDED = new HashSet<>();
    private static final java.util.HashMap<Long, Integer> AUTO_DELETE_TIMERS = new java.util.HashMap<>();
    private static final ThreadLocal<Boolean> ALLOW_READ_ONCE = new ThreadLocal<>();
    private static volatile boolean historyLoaded;

    private static volatile boolean loaded;
    private static volatile boolean ghostMode = false;
    private static volatile boolean antiDelete = true;
    private static volatile boolean saveRestricted = true;
    private static volatile boolean showSeconds = false;
    private static volatile boolean hideStories = false;
    private static volatile boolean disableNextChannel = true;
    private static volatile boolean confirmCalls = true;
    private static volatile boolean editHistory = true;
    private static volatile boolean sendReadOnAction = true;
    private static volatile boolean keepExpiringMedia = true;
    private static volatile boolean hideSimilarChannels = true;
    private static volatile boolean forwardNoQuote = false;
    private static volatile boolean disableProximity = false;
    private static volatile boolean hidePhoneNumber = false;
    private static volatile boolean showIdAndDc = true;
    private static volatile boolean hideAllChatsTab = false;
    private static volatile int doubleTapAction = DOUBLE_TAP_REACTION;
    private static volatile boolean customFont = true;
    private static volatile boolean ghostDontRead = false;
    private static volatile boolean ghostDontReadStories = false;
    private static volatile boolean ghostDontSendTyping = false;
    private static volatile boolean ghostStayOffline = false;
    private static volatile boolean freeTranslator = true;
    private static volatile boolean hideSponsored = true;
    private static volatile boolean defaultSilentSend = false;
    private static volatile boolean dataSaver = true;
    private static volatile boolean hideKeyboardOnScroll = true;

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
            editHistory = prefs.getBoolean(KEY_EDIT_HISTORY, true);
            sendReadOnAction = prefs.getBoolean(KEY_SEND_READ_ON_ACTION, true);
            keepExpiringMedia = prefs.getBoolean(KEY_KEEP_EXPIRING_MEDIA, true);
            hideSimilarChannels = prefs.getBoolean(KEY_HIDE_SIMILAR_CHANNELS, true);
            forwardNoQuote = prefs.getBoolean(KEY_FORWARD_NO_QUOTE, false);
            disableProximity = prefs.getBoolean(KEY_DISABLE_PROXIMITY, false);
            hidePhoneNumber = prefs.getBoolean(KEY_HIDE_PHONE_NUMBER, false);
            showIdAndDc = prefs.getBoolean(KEY_SHOW_ID_AND_DC, true);
            hideAllChatsTab = prefs.getBoolean(KEY_HIDE_ALL_CHATS_TAB, false);
            doubleTapAction = prefs.getInt(KEY_DOUBLE_TAP_ACTION, DOUBLE_TAP_REACTION);
            customFont = prefs.getBoolean(KEY_CUSTOM_FONT, true);
            boolean legacyGhost = prefs.getBoolean(KEY_GHOST_MODE, false);
            ghostDontRead = prefs.getBoolean(KEY_GHOST_DONT_READ, legacyGhost && prefs.getBoolean("ghost_dont_read", true));
            ghostDontReadStories = prefs.getBoolean(KEY_GHOST_DONT_READ_STORIES, legacyGhost && prefs.getBoolean("ghost_dont_read_stories", true));
            ghostDontSendTyping = prefs.getBoolean(KEY_GHOST_DONT_SEND_TYPING, legacyGhost && prefs.getBoolean("ghost_dont_send_typing", true));
            ghostStayOffline = prefs.getBoolean(KEY_GHOST_STAY_OFFLINE, legacyGhost && prefs.getBoolean("ghost_stay_offline", true));
            ghostMode = ghostDontRead || ghostDontReadStories || ghostDontSendTyping || ghostStayOffline;
            freeTranslator = prefs.getBoolean(KEY_FREE_TRANSLATOR, true);
            hideSponsored = prefs.getBoolean(KEY_HIDE_SPONSORED, true);
            defaultSilentSend = prefs.getBoolean(KEY_DEFAULT_SILENT_SEND, false);
            dataSaver = prefs.getBoolean(KEY_DATA_SAVER, true);
            hideKeyboardOnScroll = prefs.getBoolean(KEY_HIDE_KEYBOARD_ON_SCROLL, true);
            AUTO_DELETE_TIMERS.clear();
            Set<String> timerSet = prefs.getStringSet(KEY_AUTO_DELETE_TIMERS, null);
            if (timerSet != null) {
                for (String entry : timerSet) {
                    int idx = entry.indexOf(':');
                    if (idx > 0) {
                        try {
                            long did = Long.parseLong(entry.substring(0, idx));
                            int sec = Integer.parseInt(entry.substring(idx + 1));
                            if (sec > 0) {
                                AUTO_DELETE_TIMERS.put(did, sec);
                            }
                        } catch (Throwable ignore) {
                        }
                    }
                }
            }
            GHOST_EXCLUDED.clear();
            Set<String> excludedSet = prefs.getStringSet(KEY_GHOST_EXCLUDED, null);
            if (excludedSet != null) {
                for (String s : excludedSet) {
                    try {
                        GHOST_EXCLUDED.add(Long.parseLong(s));
                    } catch (Throwable ignore) {
                    }
                }
            }
            GHOST_INCLUDED.clear();
            Set<String> includedSet = prefs.getStringSet(KEY_GHOST_INCLUDED, null);
            if (includedSet != null) {
                for (String s : includedSet) {
                    try {
                        GHOST_INCLUDED.add(Long.parseLong(s));
                    } catch (Throwable ignore) {
                    }
                }
            }
            loaded = true;
            loadHistoryAsync();
        }
    }

    private static void saveBool(String key, boolean val) {
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putBoolean(key, val).apply();
        }
    }

    private static void saveInt(String key, int val) {
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putInt(key, val).apply();
        }
    }

    public static boolean isGhostMode() {
        ensureLoaded();
        return ghostDontRead || ghostDontReadStories || ghostDontSendTyping || ghostStayOffline;
    }

    public static boolean toggleGhostMode() {
        synchronized (LOCK) {
            ensureLoaded();
            boolean enableAll = !isGhostMode();
            ghostMode = enableAll;
            ghostDontRead = enableAll;
            ghostDontReadStories = enableAll;
            ghostDontSendTyping = enableAll;
            ghostStayOffline = enableAll;
            SharedPreferences prefs = getPrefs();
            if (prefs != null) {
                prefs.edit()
                        .putBoolean(KEY_GHOST_MODE, enableAll)
                        .putBoolean(KEY_GHOST_DONT_READ, enableAll)
                        .putBoolean(KEY_GHOST_DONT_READ_STORIES, enableAll)
                        .putBoolean(KEY_GHOST_DONT_SEND_TYPING, enableAll)
                        .putBoolean(KEY_GHOST_STAY_OFFLINE, enableAll)
                        .apply();
            }
            return enableAll;
        }
    }

    public static boolean isGhostDontRead() { ensureLoaded(); return ghostDontRead; }
    public static boolean toggleGhostDontRead() {
        synchronized (LOCK) {
            ensureLoaded();
            ghostDontRead = !ghostDontRead;
            ghostMode = isGhostMode();
            saveBool(KEY_GHOST_DONT_READ, ghostDontRead);
            return ghostDontRead;
        }
    }

    public static boolean isGhostDontReadStories() { ensureLoaded(); return ghostDontReadStories; }
    public static boolean toggleGhostDontReadStories() {
        synchronized (LOCK) {
            ensureLoaded();
            ghostDontReadStories = !ghostDontReadStories;
            ghostMode = isGhostMode();
            saveBool(KEY_GHOST_DONT_READ_STORIES, ghostDontReadStories);
            return ghostDontReadStories;
        }
    }

    public static boolean isGhostDontSendTyping() { ensureLoaded(); return ghostDontSendTyping; }
    public static boolean toggleGhostDontSendTyping() {
        synchronized (LOCK) {
            ensureLoaded();
            ghostDontSendTyping = !ghostDontSendTyping;
            ghostMode = isGhostMode();
            saveBool(KEY_GHOST_DONT_SEND_TYPING, ghostDontSendTyping);
            return ghostDontSendTyping;
        }
    }

    public static boolean isGhostStayOffline() { ensureLoaded(); return ghostStayOffline; }
    public static boolean toggleGhostStayOffline() {
        synchronized (LOCK) {
            ensureLoaded();
            ghostStayOffline = !ghostStayOffline;
            ghostMode = isGhostMode();
            saveBool(KEY_GHOST_STAY_OFFLINE, ghostStayOffline);
            return ghostStayOffline;
        }
    }

    public static boolean isFreeTranslator() { ensureLoaded(); return freeTranslator; }
    public static boolean toggleFreeTranslator() {
        synchronized (LOCK) { ensureLoaded(); freeTranslator = !freeTranslator; saveBool(KEY_FREE_TRANSLATOR, freeTranslator); return freeTranslator; }
    }

    private static void loadHistoryAsync() {
        if (historyLoaded) return;
        final AlfgramHistoryDb db = AlfgramHistoryDb.get();
        if (db == null) return;
        historyLoaded = true;
        try {
            Utilities.stageQueue.postRunnable(() -> {
                ArrayList<Long> keys = new ArrayList<>();
                LinkedHashMap<Long, String> edits = new LinkedHashMap<>();
                db.loadDeletedKeys(keys, MAX_DELETED_TRACKED);
                db.loadEditHistory(edits, MAX_EDIT_TRACKED);
                synchronized (LOCK) {
                    for (int i = 0; i < keys.size(); i++) {
                        DELETED_KEYS.add(keys.get(i));
                    }
                    for (java.util.Map.Entry<Long, String> e : edits.entrySet()) {
                        if (!MESSAGE_TEXT_CACHE.containsKey(e.getKey())) {
                            MESSAGE_TEXT_CACHE.put(e.getKey(), e.getValue());
                        }
                    }
                }
            });
        } catch (Throwable ignore) {
        }
    }

    public static boolean isHideSponsored() { ensureLoaded(); return hideSponsored; }
    public static boolean toggleHideSponsored() {
        synchronized (LOCK) { ensureLoaded(); hideSponsored = !hideSponsored; saveBool(KEY_HIDE_SPONSORED, hideSponsored); return hideSponsored; }
    }

    public static boolean isDefaultSilentSend() { ensureLoaded(); return defaultSilentSend; }
    public static boolean toggleDefaultSilentSend() {
        synchronized (LOCK) { ensureLoaded(); defaultSilentSend = !defaultSilentSend; saveBool(KEY_DEFAULT_SILENT_SEND, defaultSilentSend); return defaultSilentSend; }
    }

    public static boolean isDataSaver() { ensureLoaded(); return dataSaver; }
    public static boolean toggleDataSaver() {
        synchronized (LOCK) { ensureLoaded(); dataSaver = !dataSaver; saveBool(KEY_DATA_SAVER, dataSaver); return dataSaver; }
    }

    public static boolean isHideKeyboardOnScroll() { ensureLoaded(); return hideKeyboardOnScroll; }
    public static boolean toggleHideKeyboardOnScroll() {
        synchronized (LOCK) { ensureLoaded(); hideKeyboardOnScroll = !hideKeyboardOnScroll; saveBool(KEY_HIDE_KEYBOARD_ON_SCROLL, hideKeyboardOnScroll); return hideKeyboardOnScroll; }
    }

    private static final long[] ID_MILESTONES = {
            1000000L, 2768409L, 7679610L, 11538514L, 23244551L, 45650000L,
            100000000L, 175899000L, 285239600L, 420000000L, 600000000L,
            850000000L, 1200000000L, 1700000000L, 2100000000L, 5000000000L,
            5800000000L, 6600000000L, 7400000000L, 8200000000L, 9000000000L
    };
    private static final long[] DATE_MILESTONES = {
            1380585600L, 1383264000L, 1388534400L, 1391212800L, 1396310400L, 1412121600L,
            1435708800L, 1456790400L, 1480550400L, 1506816000L, 1533081600L,
            1561939200L, 1590969600L, 1617235200L, 1635724800L, 1640995200L,
            1672531200L, 1704067200L, 1735689600L, 1767225600L, 1798761600L
    };

    public static String estimateAccountCreationDate(long userId) {
        if (userId <= 0) return null;
        long ts;
        if (userId <= ID_MILESTONES[0]) {
            ts = DATE_MILESTONES[0];
        } else if (userId >= ID_MILESTONES[ID_MILESTONES.length - 1]) {
            ts = DATE_MILESTONES[DATE_MILESTONES.length - 1];
        } else {
            ts = DATE_MILESTONES[DATE_MILESTONES.length - 1];
            for (int i = 1; i < ID_MILESTONES.length; i++) {
                if (userId <= ID_MILESTONES[i]) {
                    double ratio = (double) (userId - ID_MILESTONES[i - 1]) / (double) (ID_MILESTONES[i] - ID_MILESTONES[i - 1]);
                    ts = DATE_MILESTONES[i - 1] + (long) (ratio * (DATE_MILESTONES[i] - DATE_MILESTONES[i - 1]));
                    break;
                }
            }
        }
        java.util.Calendar cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(ts * 1000L);
        int year = cal.get(java.util.Calendar.YEAR);
        int month = cal.get(java.util.Calendar.MONTH) + 1;
        return "~" + year + "/" + (month < 10 ? ("0" + month) : String.valueOf(month));
    }

    public static int getAutoDeleteTimerForDialog(long dialogId) {
        if (dialogId == 0) return 0;
        ensureLoaded();
        synchronized (LOCK) {
            Integer v = AUTO_DELETE_TIMERS.get(dialogId);
            return v != null ? v : 0;
        }
    }

    public static int cycleAutoDeleteTimerForDialog(long dialogId) {
        if (dialogId == 0) return 0;
        synchronized (LOCK) {
            ensureLoaded();
            Integer curObj = AUTO_DELETE_TIMERS.get(dialogId);
            int cur = curObj != null ? curObj : 0;
            int next;
            if (cur == 0) next = 1;
            else if (cur == 1) next = 3;
            else if (cur == 3) next = 5;
            else if (cur == 5) next = 15;
            else if (cur == 15) next = 30;
            else if (cur == 30) next = 60;
            else next = 0;
            if (next > 0) {
                AUTO_DELETE_TIMERS.put(dialogId, next);
            } else {
                AUTO_DELETE_TIMERS.remove(dialogId);
            }
            SharedPreferences prefs = getPrefs();
            if (prefs != null) {
                HashSet<String> out = new HashSet<>(AUTO_DELETE_TIMERS.size());
                for (java.util.Map.Entry<Long, Integer> e : AUTO_DELETE_TIMERS.entrySet()) {
                    out.add(e.getKey() + ":" + e.getValue());
                }
                prefs.edit().putStringSet(KEY_AUTO_DELETE_TIMERS, out).apply();
            }
            return next;
        }
    }

    public static boolean isGhostExcluded(long dialogId) {
        if (dialogId == 0) return false;
        ensureLoaded();
        synchronized (LOCK) {
            return GHOST_EXCLUDED.contains(dialogId);
        }
    }

    public static boolean isGhostIncluded(long dialogId) {
        if (dialogId == 0) return false;
        ensureLoaded();
        synchronized (LOCK) {
            return GHOST_INCLUDED.contains(dialogId);
        }
    }

    public static boolean isGhostActiveForDialog(long dialogId) {
        if (dialogId == 0) return isGhostMode();
        ensureLoaded();
        synchronized (LOCK) {
            if (GHOST_EXCLUDED.contains(dialogId)) return false;
            if (GHOST_INCLUDED.contains(dialogId)) return true;
        }
        return ghostDontRead || ghostDontSendTyping || ghostDontReadStories;
    }

    private static void saveGhostSetsLocked() {
        SharedPreferences prefs = getPrefs();
        if (prefs == null) return;
        HashSet<String> ex = new HashSet<>(GHOST_EXCLUDED.size());
        for (Long id : GHOST_EXCLUDED) {
            ex.add(String.valueOf(id));
        }
        HashSet<String> inc = new HashSet<>(GHOST_INCLUDED.size());
        for (Long id : GHOST_INCLUDED) {
            inc.add(String.valueOf(id));
        }
        prefs.edit()
                .putStringSet(KEY_GHOST_EXCLUDED, ex)
                .putStringSet(KEY_GHOST_INCLUDED, inc)
                .apply();
    }

    public static boolean toggleGhostForDialog(long dialogId) {
        if (dialogId == 0) return false;
        synchronized (LOCK) {
            ensureLoaded();
            boolean globalChatGhost = ghostDontRead || ghostDontSendTyping || ghostDontReadStories;
            boolean currentlyActive = !GHOST_EXCLUDED.contains(dialogId) && (GHOST_INCLUDED.contains(dialogId) || globalChatGhost);
            boolean nowActive;
            if (currentlyActive) {
                GHOST_INCLUDED.remove(dialogId);
                if (globalChatGhost) {
                    GHOST_EXCLUDED.add(dialogId);
                } else {
                    GHOST_EXCLUDED.remove(dialogId);
                }
                nowActive = false;
            } else {
                GHOST_EXCLUDED.remove(dialogId);
                if (!ghostDontRead) {
                    GHOST_INCLUDED.add(dialogId);
                }
                nowActive = true;
            }
            saveGhostSetsLocked();
            return nowActive;
        }
    }

    public static boolean toggleGhostExcluded(long dialogId) {
        return !toggleGhostForDialog(dialogId);
    }

    public static int getGhostExcludedCount() {
        ensureLoaded();
        synchronized (LOCK) {
            return GHOST_EXCLUDED.size();
        }
    }

    public static boolean shouldBlockRead() {
        return isGhostDontRead() && !Boolean.TRUE.equals(ALLOW_READ_ONCE.get());
    }

    public static boolean shouldBlockRead(long dialogId) {
        if (Boolean.TRUE.equals(ALLOW_READ_ONCE.get())) return false;
        if (isGhostExcluded(dialogId)) return false;
        return isGhostDontRead() || isGhostIncluded(dialogId);
    }

    public static boolean shouldBlockStoryRead() {
        return isGhostDontReadStories();
    }

    public static boolean shouldBlockStoryRead(long dialogId) {
        if (isGhostExcluded(dialogId)) return false;
        return isGhostDontReadStories() || isGhostIncluded(dialogId);
    }

    public static boolean shouldBlockTyping() {
        return isGhostDontSendTyping();
    }

    public static boolean shouldBlockTyping(long dialogId) {
        if (isGhostExcluded(dialogId)) return false;
        return isGhostDontSendTyping() || isGhostIncluded(dialogId);
    }

    public static boolean shouldStayOffline() {
        return isGhostStayOffline();
    }

    public static void runAllowReadOnce(Runnable action) {
        if (action == null) return;
        ALLOW_READ_ONCE.set(Boolean.TRUE);
        try {
            action.run();
        } finally {
            ALLOW_READ_ONCE.remove();
        }
    }

    public static boolean isAntiDelete() { ensureLoaded(); return antiDelete; }
    public static boolean toggleAntiDelete() {
        synchronized (LOCK) { ensureLoaded(); antiDelete = !antiDelete; saveBool(KEY_ANTI_DELETE, antiDelete); return antiDelete; }
    }

    public static boolean isSaveRestricted() { ensureLoaded(); return saveRestricted; }
    public static boolean toggleSaveRestricted() {
        synchronized (LOCK) { ensureLoaded(); saveRestricted = !saveRestricted; saveBool(KEY_SAVE_RESTRICTED, saveRestricted); return saveRestricted; }
    }

    public static boolean isShowSeconds() { ensureLoaded(); return showSeconds; }
    public static boolean toggleShowSeconds() {
        synchronized (LOCK) { ensureLoaded(); showSeconds = !showSeconds; saveBool(KEY_SHOW_SECONDS, showSeconds); return showSeconds; }
    }

    public static boolean isHideStories() { ensureLoaded(); return hideStories; }
    public static boolean toggleHideStories() {
        synchronized (LOCK) { ensureLoaded(); hideStories = !hideStories; saveBool(KEY_HIDE_STORIES, hideStories); return hideStories; }
    }

    public static boolean isDisableNextChannel() { ensureLoaded(); return disableNextChannel; }
    public static boolean toggleDisableNextChannel() {
        synchronized (LOCK) { ensureLoaded(); disableNextChannel = !disableNextChannel; saveBool(KEY_DISABLE_NEXT_CHANNEL, disableNextChannel); return disableNextChannel; }
    }

    public static boolean isConfirmCalls() { ensureLoaded(); return confirmCalls; }
    public static boolean toggleConfirmCalls() {
        synchronized (LOCK) { ensureLoaded(); confirmCalls = !confirmCalls; saveBool(KEY_CONFIRM_CALLS, confirmCalls); return confirmCalls; }
    }

    public static boolean isEditHistory() { ensureLoaded(); return editHistory; }
    public static boolean toggleEditHistory() {
        synchronized (LOCK) { ensureLoaded(); editHistory = !editHistory; saveBool(KEY_EDIT_HISTORY, editHistory); return editHistory; }
    }

    public static boolean isSendReadOnAction() { ensureLoaded(); return sendReadOnAction; }
    public static boolean toggleSendReadOnAction() {
        synchronized (LOCK) { ensureLoaded(); sendReadOnAction = !sendReadOnAction; saveBool(KEY_SEND_READ_ON_ACTION, sendReadOnAction); return sendReadOnAction; }
    }

    public static boolean isKeepExpiringMedia() { ensureLoaded(); return keepExpiringMedia; }
    public static boolean toggleKeepExpiringMedia() {
        synchronized (LOCK) { ensureLoaded(); keepExpiringMedia = !keepExpiringMedia; saveBool(KEY_KEEP_EXPIRING_MEDIA, keepExpiringMedia); return keepExpiringMedia; }
    }

    public static boolean isHideSimilarChannels() { ensureLoaded(); return hideSimilarChannels; }
    public static boolean toggleHideSimilarChannels() {
        synchronized (LOCK) { ensureLoaded(); hideSimilarChannels = !hideSimilarChannels; saveBool(KEY_HIDE_SIMILAR_CHANNELS, hideSimilarChannels); return hideSimilarChannels; }
    }

    public static boolean isForwardNoQuote() { ensureLoaded(); return forwardNoQuote; }
    public static boolean toggleForwardNoQuote() {
        synchronized (LOCK) { ensureLoaded(); forwardNoQuote = !forwardNoQuote; saveBool(KEY_FORWARD_NO_QUOTE, forwardNoQuote); return forwardNoQuote; }
    }

    public static boolean isDisableProximity() { ensureLoaded(); return disableProximity; }
    public static boolean toggleDisableProximity() {
        synchronized (LOCK) { ensureLoaded(); disableProximity = !disableProximity; saveBool(KEY_DISABLE_PROXIMITY, disableProximity); return disableProximity; }
    }

    public static boolean isHidePhoneNumber() { ensureLoaded(); return hidePhoneNumber; }
    public static boolean toggleHidePhoneNumber() {
        synchronized (LOCK) { ensureLoaded(); hidePhoneNumber = !hidePhoneNumber; saveBool(KEY_HIDE_PHONE_NUMBER, hidePhoneNumber); return hidePhoneNumber; }
    }

    public static boolean isShowIdAndDc() { ensureLoaded(); return showIdAndDc; }
    public static boolean toggleShowIdAndDc() {
        synchronized (LOCK) { ensureLoaded(); showIdAndDc = !showIdAndDc; saveBool(KEY_SHOW_ID_AND_DC, showIdAndDc); return showIdAndDc; }
    }

    public static boolean isHideAllChatsTab() { ensureLoaded(); return hideAllChatsTab; }
    public static boolean toggleHideAllChatsTab() {
        synchronized (LOCK) { ensureLoaded(); hideAllChatsTab = !hideAllChatsTab; saveBool(KEY_HIDE_ALL_CHATS_TAB, hideAllChatsTab); return hideAllChatsTab; }
    }

    public static boolean isCustomFont() { ensureLoaded(); return customFont; }
    public static boolean toggleCustomFont() {
        synchronized (LOCK) { ensureLoaded(); customFont = !customFont; saveBool(KEY_CUSTOM_FONT, customFont); return customFont; }
    }

    public static int getDoubleTapAction() { ensureLoaded(); return doubleTapAction; }
    public static int cycleDoubleTapAction() {
        synchronized (LOCK) {
            ensureLoaded();
            doubleTapAction = (doubleTapAction + 1) % 4;
            saveInt(KEY_DOUBLE_TAP_ACTION, doubleTapAction);
            return doubleTapAction;
        }
    }

    public static String getDoubleTapActionLabel() {
        return AlfgramStrings.doubleTapLabel(getDoubleTapAction());
    }

    static long deletedKey(long dialogId, int msgId) {
        return (dialogId * 1000003L) ^ (msgId & 0xffffffffL);
    }

    public static void markMessagesDeleted(long dialogId, List<Integer> msgIds) {
        if (msgIds == null || msgIds.isEmpty()) {
            return;
        }
        final ArrayList<Long> persistedKeys = new ArrayList<>(msgIds.size() * 2);
        synchronized (LOCK) {
            for (int i = 0; i < msgIds.size(); i++) {
                Integer id = msgIds.get(i);
                if (id == null) continue;
                long key = deletedKey(dialogId, id);
                DELETED_KEYS.add(key);
                persistedKeys.add(key);
                if (dialogId != 0L) {
                    long zeroKey = deletedKey(0L, id);
                    DELETED_KEYS.add(zeroKey);
                    persistedKeys.add(zeroKey);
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
        final AlfgramHistoryDb db = AlfgramHistoryDb.get();
        if (db != null && !persistedKeys.isEmpty()) {
            try {
                Utilities.stageQueue.postRunnable(() -> db.saveDeletedKeys(persistedKeys, MAX_DELETED_TRACKED));
            } catch (Throwable ignore) {
            }
        }
    }

    public static boolean isMessageDeleted(long dialogId, int msgId) {
        if (!isAntiDelete() || msgId <= 0) {
            return false;
        }
        synchronized (LOCK) {
            return DELETED_KEYS.contains(deletedKey(dialogId, msgId))
                    || DELETED_KEYS.contains(deletedKey(0L, msgId));
        }
    }

    public static void rememberMessageText(long dialogId, int msgId, String text) {
        if (msgId <= 0 || text == null || text.isEmpty() || !isEditHistory()) {
            return;
        }
        final long key = deletedKey(dialogId, msgId);
        boolean added = false;
        synchronized (LOCK) {
            if (!MESSAGE_TEXT_CACHE.containsKey(key)) {
                MESSAGE_TEXT_CACHE.put(key, text);
                added = true;
                while (MESSAGE_TEXT_CACHE.size() > MAX_EDIT_TRACKED) {
                    Iterator<Long> it = MESSAGE_TEXT_CACHE.keySet().iterator();
                    if (it.hasNext()) { it.next(); it.remove(); } else { break; }
                }
            }
        }
        if (added) {
            final AlfgramHistoryDb db = AlfgramHistoryDb.get();
            if (db != null) {
                try {
                    Utilities.stageQueue.postRunnable(() -> db.saveEditEntry(key, text, MAX_EDIT_TRACKED));
                } catch (Throwable ignore) {
                }
            }
        }
    }

    public static String recordAndGetPreviousEdit(long dialogId, int msgId, String newText) {
        if (msgId <= 0 || newText == null || newText.isEmpty() || !isEditHistory()) {
            return null;
        }
        final long key = deletedKey(dialogId, msgId);
        String prev;
        synchronized (LOCK) {
            prev = MESSAGE_TEXT_CACHE.get(key);
            MESSAGE_TEXT_CACHE.put(key, newText);
            while (MESSAGE_TEXT_CACHE.size() > MAX_EDIT_TRACKED) {
                Iterator<Long> it = MESSAGE_TEXT_CACHE.keySet().iterator();
                if (it.hasNext()) { it.next(); it.remove(); } else { break; }
            }
        }
        final AlfgramHistoryDb db = AlfgramHistoryDb.get();
        if (db != null) {
            try {
                Utilities.stageQueue.postRunnable(() -> db.saveEditEntry(key, newText, MAX_EDIT_TRACKED));
            } catch (Throwable ignore) {
            }
        }
        if (prev != null && !prev.equals(newText)) {
            return prev;
        }
        return null;
    }

    static void resetForTest() {
        synchronized (LOCK) {
            loaded = true;
            ghostMode = false;
            antiDelete = true;
            saveRestricted = true;
            showSeconds = false;
            hideStories = false;
            disableNextChannel = true;
            confirmCalls = true;
            editHistory = true;
            sendReadOnAction = true;
            keepExpiringMedia = true;
            hideSimilarChannels = true;
            forwardNoQuote = false;
            disableProximity = false;
            hidePhoneNumber = false;
            showIdAndDc = true;
            hideAllChatsTab = false;
            doubleTapAction = DOUBLE_TAP_REACTION;
            customFont = true;
            ghostDontRead = false;
            ghostDontReadStories = false;
            ghostDontSendTyping = false;
            ghostStayOffline = false;
            freeTranslator = true;
            hideSponsored = true;
            historyLoaded = false;
            DELETED_KEYS.clear();
            MESSAGE_TEXT_CACHE.clear();
            GHOST_EXCLUDED.clear();
            ALLOW_READ_ONCE.remove();
        }
    }
}
