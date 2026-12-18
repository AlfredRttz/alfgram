package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Iterator;
import java.util.LinkedHashMap;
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
    private static final String KEY_GHOST_DONT_READ = "ghost_dont_read";
    private static final String KEY_GHOST_DONT_READ_STORIES = "ghost_dont_read_stories";
    private static final String KEY_GHOST_DONT_SEND_TYPING = "ghost_dont_send_typing";
    private static final String KEY_GHOST_STAY_OFFLINE = "ghost_stay_offline";
    private static final String KEY_FREE_TRANSLATOR = "free_translator";

    public static final int DOUBLE_TAP_REACTION = 0;
    public static final int DOUBLE_TAP_REPLY = 1;
    public static final int DOUBLE_TAP_COPY = 2;
    public static final int DOUBLE_TAP_FORWARD = 3;

    private static final int MAX_DELETED_TRACKED = 2000;
    private static final int MAX_EDIT_TRACKED = 1500;
    private static final Object LOCK = new Object();
    private static final LinkedHashSet<Long> DELETED_KEYS = new LinkedHashSet<>();
    private static final LinkedHashMap<Long, String> MESSAGE_TEXT_CACHE = new LinkedHashMap<>();
    private static final ThreadLocal<Boolean> ALLOW_READ_ONCE = new ThreadLocal<>();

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
    private static volatile boolean ghostDontRead = true;
    private static volatile boolean ghostDontReadStories = true;
    private static volatile boolean ghostDontSendTyping = true;
    private static volatile boolean ghostStayOffline = true;
    private static volatile boolean freeTranslator = true;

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
            ghostDontRead = prefs.getBoolean(KEY_GHOST_DONT_READ, true);
            ghostDontReadStories = prefs.getBoolean(KEY_GHOST_DONT_READ_STORIES, true);
            ghostDontSendTyping = prefs.getBoolean(KEY_GHOST_DONT_SEND_TYPING, true);
            ghostStayOffline = prefs.getBoolean(KEY_GHOST_STAY_OFFLINE, true);
            freeTranslator = prefs.getBoolean(KEY_FREE_TRANSLATOR, true);
            loaded = true;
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

    public static boolean isGhostMode() { ensureLoaded(); return ghostMode; }
    public static boolean toggleGhostMode() {
        synchronized (LOCK) { ensureLoaded(); ghostMode = !ghostMode; saveBool(KEY_GHOST_MODE, ghostMode); return ghostMode; }
    }

    public static boolean isGhostDontRead() { ensureLoaded(); return ghostDontRead; }
    public static boolean toggleGhostDontRead() {
        synchronized (LOCK) { ensureLoaded(); ghostDontRead = !ghostDontRead; saveBool(KEY_GHOST_DONT_READ, ghostDontRead); return ghostDontRead; }
    }

    public static boolean isGhostDontReadStories() { ensureLoaded(); return ghostDontReadStories; }
    public static boolean toggleGhostDontReadStories() {
        synchronized (LOCK) { ensureLoaded(); ghostDontReadStories = !ghostDontReadStories; saveBool(KEY_GHOST_DONT_READ_STORIES, ghostDontReadStories); return ghostDontReadStories; }
    }

    public static boolean isGhostDontSendTyping() { ensureLoaded(); return ghostDontSendTyping; }
    public static boolean toggleGhostDontSendTyping() {
        synchronized (LOCK) { ensureLoaded(); ghostDontSendTyping = !ghostDontSendTyping; saveBool(KEY_GHOST_DONT_SEND_TYPING, ghostDontSendTyping); return ghostDontSendTyping; }
    }

    public static boolean isGhostStayOffline() { ensureLoaded(); return ghostStayOffline; }
    public static boolean toggleGhostStayOffline() {
        synchronized (LOCK) { ensureLoaded(); ghostStayOffline = !ghostStayOffline; saveBool(KEY_GHOST_STAY_OFFLINE, ghostStayOffline); return ghostStayOffline; }
    }

    public static boolean isFreeTranslator() { ensureLoaded(); return freeTranslator; }
    public static boolean toggleFreeTranslator() {
        synchronized (LOCK) { ensureLoaded(); freeTranslator = !freeTranslator; saveBool(KEY_FREE_TRANSLATOR, freeTranslator); return freeTranslator; }
    }

    public static boolean shouldBlockRead() {
        return isGhostMode() && isGhostDontRead() && !Boolean.TRUE.equals(ALLOW_READ_ONCE.get());
    }

    public static boolean shouldBlockStoryRead() {
        return isGhostMode() && isGhostDontReadStories();
    }

    public static boolean shouldBlockTyping() {
        return isGhostMode() && isGhostDontSendTyping();
    }

    public static boolean shouldStayOffline() {
        return isGhostMode() && isGhostStayOffline();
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
        switch (getDoubleTapAction()) {
            case DOUBLE_TAP_REPLY: return "Reply";
            case DOUBLE_TAP_COPY: return "Copy";
            case DOUBLE_TAP_FORWARD: return "Forward";
            default: return "Reaction";
        }
    }

    static long deletedKey(long dialogId, int msgId) {
        return (dialogId * 1000003L) ^ (msgId & 0xffffffffL);
    }

    public static void markMessagesDeleted(long dialogId, List<Integer> msgIds) {
        if (msgIds == null || msgIds.isEmpty()) {
            return;
        }
        synchronized (LOCK) {
            for (int i = 0; i < msgIds.size(); i++) {
                Integer id = msgIds.get(i);
                if (id == null) continue;
                long key = deletedKey(dialogId, id);
                DELETED_KEYS.add(key);
                if (dialogId != 0L) {
                    DELETED_KEYS.add(deletedKey(0L, id));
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
        long key = deletedKey(dialogId, msgId);
        synchronized (LOCK) {
            if (!MESSAGE_TEXT_CACHE.containsKey(key)) {
                MESSAGE_TEXT_CACHE.put(key, text);
                while (MESSAGE_TEXT_CACHE.size() > MAX_EDIT_TRACKED) {
                    Iterator<Long> it = MESSAGE_TEXT_CACHE.keySet().iterator();
                    if (it.hasNext()) { it.next(); it.remove(); } else { break; }
                }
            }
        }
    }

    public static String recordAndGetPreviousEdit(long dialogId, int msgId, String newText) {
        if (msgId <= 0 || newText == null || newText.isEmpty() || !isEditHistory()) {
            return null;
        }
        long key = deletedKey(dialogId, msgId);
        synchronized (LOCK) {
            String prev = MESSAGE_TEXT_CACHE.get(key);
            MESSAGE_TEXT_CACHE.put(key, newText);
            while (MESSAGE_TEXT_CACHE.size() > MAX_EDIT_TRACKED) {
                Iterator<Long> it = MESSAGE_TEXT_CACHE.keySet().iterator();
                if (it.hasNext()) { it.next(); it.remove(); } else { break; }
            }
            if (prev != null && !prev.equals(newText)) {
                return prev;
            }
            return null;
        }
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
            ghostDontRead = true;
            ghostDontReadStories = true;
            ghostDontSendTyping = true;
            ghostStayOffline = true;
            freeTranslator = true;
            DELETED_KEYS.clear();
            MESSAGE_TEXT_CACHE.clear();
            ALLOW_READ_ONCE.remove();
        }
    }
}
