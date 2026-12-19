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

    // Calibrated Telegram account creation anchors (sequential era: 2013-08 .. 2024-02)
    private static final long[] ID_MILESTONES = {
            1L, 1000000L, 2768409L, 7679610L, 11538514L, 15835244L, 23646077L,
            38015510L, 44634663L, 46145305L, 54845238L, 65331894L, 66478514L,
            101260938L, 101323197L, 103151531L, 109393468L, 111220210L, 112594714L,
            122600695L, 124872445L, 125828524L, 130029930L, 133909606L, 143159169L,
            148670295L, 157242073L, 171295414L, 181783990L, 199290099L, 211250953L,
            222021233L, 225034354L, 263924493L, 278941742L, 285253072L, 289314178L,
            294851037L, 297621225L, 303986717L, 328594461L, 337808429L, 352940995L,
            355821673L, 369669043L, 400169472L, 424296049L, 464741934L, 488538152L,
            539850643L, 587508425L, 596624580L, 600432868L, 602353172L, 616816630L,
            627309429L, 681896077L, 726342357L, 727572658L, 796147074L, 824044288L,
            840410563L, 868644893L, 911993007L, 925078064L, 944486707L, 958877875L,
            1039817325L, 1054883348L, 1057704545L, 1131820536L, 1145856008L, 1236637863L,
            1311944697L, 1382531194L, 1429904943L, 1440357817L, 1453114996L, 1555106878L,
            1568678500L, 1585583199L, 1650704855L, 1657874476L, 1658586909L, 1669339768L,
            1692464211L, 1729895907L, 1789832304L, 1807942741L, 1922431793L, 1924408874L,
            1941432564L, 1974255900L, 2046532165L, 2104565855L, 2132621410L, 2138472342L,
            5000533025L, 5020278812L, 5107165824L, 5243092981L, 5252229222L, 5278544618L,
            5304951856L, 5364712507L, 5387234031L, 5497016260L, 5580039596L, 5591759222L,
            5608562550L, 5756095415L, 5778063231L, 5802242180L, 5872906224L, 5982648124L,
            6107913831L, 6176619163L, 6240643206L, 6306077724L, 6364973680L, 6430490944L,
            6649957266L, 6743482183L, 6744658360L, 6751636932L, 6805003594L, 6984062645L,
            7000000000L
    };
    private static final long[] DATE_MILESTONES = {
            1376438400L, 1380326400L, 1383264000L, 1388448000L, 1391212000L, 1392940000L, 1393459000L,
            1393632000L, 1399334000L, 1400198000L, 1411257000L, 1415060729L, 1415397073L,
            1425600000L, 1426204000L, 1433073500L, 1434326000L, 1434326000L, 1438387000L,
            1438387000L, 1439856000L, 1442663500L, 1442663500L, 1444176000L, 1448785495L,
            1450799667L, 1450799667L, 1457481000L, 1460246000L, 1462463998L, 1463979421L,
            1465344000L, 1466208000L, 1471443381L, 1473465000L, 1476835000L, 1478004931L,
            1479600000L, 1481846000L, 1482076794L, 1482969000L, 1487707000L, 1487894000L,
            1488414752L, 1490918000L, 1501459000L, 1504595730L, 1509854156L, 1512947936L,
            1519619144L, 1525815199L, 1527000403L, 1527495524L, 1527745186L, 1529625600L,
            1530140877L, 1532821500L, 1542278524L, 1542540300L, 1542540300L, 1547029979L,
            1549663910L, 1554207844L, 1561184137L, 1563290000L, 1563378861L, 1571690252L,
            1571690252L, 1575824436L, 1582578392L, 1582592309L, 1585685330L, 1585732260L,
            1593196505L, 1600188120L, 1602412250L, 1602902997L, 1603501928L, 1608290301L,
            1608927469L, 1609721120L, 1611640603L, 1611714201L, 1613148540L, 1613880296L,
            1615402500L, 1615898037L, 1615910542L, 1620246318L, 1626443697L, 1626515255L,
            1628574256L, 1631877715L, 1631886263L, 1636059095L, 1636108055L, 1637590800L,
            1638289600L, 1638436810L, 1642632581L, 1642638127L, 1642768936L, 1646415595L,
            1649791918L, 1649859732L, 1653599113L, 1653601056L, 1653637436L, 1659414306L,
            1660517154L, 1662451545L, 1667477640L, 1668727900L, 1668734534L, 1674939680L,
            1674945762L, 1675807534L, 1675968138L, 1688039421L, 1689970890L, 1689973081L,
            1690034398L, 1696522650L, 1696555871L, 1696752980L, 1697662903L, 1699730520L,
            1708351706L
    };
    // Randomized allocation blocks since 2024-02: {idLo, idHi, openUnix, closeUnix (0 = active)}
    private static final long[][] RANDOMIZED_ID_BLOCKS = {
            {7000000000L, 7200000000L, 1708351706L, 1716729388L},
            {7200000000L, 7500000000L, 1716729388L, 1723641696L},
            {7500000000L, 7600000000L, 1723641696L, 1726678480L},
            {7600000000L, 8200000000L, 1726678480L, 1753300167L},
            {8200000000L, 8500000000L, 1753300167L, 1761942128L},
            {8500000000L, 8600000000L, 1761942128L, 1771801757L},
            {8600000000L, 8800000000L, 1771801757L, 1778606483L},
            {8800000000L, 9000000000L, 1778606483L, 0L}
    };
    private static final long ID_TRANSITION_GAP_START = 2147483648L;
    private static final long ID_TRANSITION_GAP_END = 5000000000L;
    private static final long LAST_BLOCK_EVIDENCE_UNIX = 1785974400L;

    public static String formatRegistrationMonth(String registrationMonth) {
        if (registrationMonth == null) return null;
        String trimmed = registrationMonth.trim();
        if (trimmed.isEmpty()) return null;
        String[] parts = trimmed.split("\\.");
        if (parts.length == 2) {
            try {
                int month = Integer.parseInt(parts[0]);
                int year = Integer.parseInt(parts[1]);
                if (year >= 2013 && month >= 1 && month <= 12) {
                    return year + "/" + (month < 10 ? ("0" + month) : String.valueOf(month));
                }
            } catch (NumberFormatException ignore) {
            }
        }
        return trimmed;
    }

    public static String estimateAccountCreationDate(long userId) {
        if (userId <= 0) return null;
        if (userId >= ID_TRANSITION_GAP_START && userId < ID_TRANSITION_GAP_END) return null;
        long nowUnix = System.currentTimeMillis() / 1000L;
        long ts;
        if (userId >= RANDOMIZED_ID_BLOCKS[0][0]) {
            long earliest = Math.min(LAST_BLOCK_EVIDENCE_UNIX, nowUnix);
            long latest = nowUnix;
            for (long[] block : RANDOMIZED_ID_BLOCKS) {
                if (userId >= block[0] && userId < block[1]) {
                    earliest = block[2];
                    latest = block[3] > 0 ? Math.min(block[3], nowUnix) : nowUnix;
                    break;
                }
            }
            ts = Math.min((earliest + latest) / 2L, nowUnix);
        } else if (userId <= ID_MILESTONES[0]) {
            ts = DATE_MILESTONES[0];
        } else {
            int lo = 0;
            int hi = ID_MILESTONES.length - 1;
            while (hi - lo > 1) {
                int mid = (lo + hi) >>> 1;
                if (ID_MILESTONES[mid] <= userId) {
                    lo = mid;
                } else {
                    hi = mid;
                }
            }
            double ratio = (double) (userId - ID_MILESTONES[lo]) / (double) (ID_MILESTONES[hi] - ID_MILESTONES[lo]);
            ts = DATE_MILESTONES[lo] + (long) (ratio * (DATE_MILESTONES[hi] - DATE_MILESTONES[lo]));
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

    private static final String EDIT_HISTORY_RTL_MARKER = "\n\u200F\u270E ";
    private static final String EDIT_HISTORY_LTR_MARKER = "\n\u200E\u270E ";
    private static final String EDIT_HISTORY_LEGACY_MARKER = "\n[Prev: ";

    public static boolean isRtlText(String text) {
        if (text == null) return false;
        for (int i = 0, len = text.length(); i < len; i++) {
            byte dir = Character.getDirectionality(text.charAt(i));
            if (dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT
                    || dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC) {
                return true;
            }
            if (dir == Character.DIRECTIONALITY_LEFT_TO_RIGHT) {
                return false;
            }
        }
        return false;
    }

    public static boolean hasEditHistorySuffix(String text) {
        if (text == null || text.isEmpty()) return false;
        return text.contains(EDIT_HISTORY_RTL_MARKER)
                || text.contains(EDIT_HISTORY_LTR_MARKER)
                || text.contains(EDIT_HISTORY_LEGACY_MARKER);
    }

    public static String stripEditHistorySuffix(String text) {
        if (text == null || text.isEmpty()) return text;
        int cut = -1;
        int idx = text.indexOf(EDIT_HISTORY_RTL_MARKER);
        if (idx >= 0) cut = idx;
        idx = text.indexOf(EDIT_HISTORY_LTR_MARKER);
        if (idx >= 0 && (cut < 0 || idx < cut)) cut = idx;
        idx = text.indexOf(EDIT_HISTORY_LEGACY_MARKER);
        if (idx >= 0 && (cut < 0 || idx < cut)) cut = idx;
        return cut >= 0 ? text.substring(0, cut) : text;
    }

    public static String formatEditHistoryLine(String prevEdit) {
        if (prevEdit == null) return null;
        String clean = stripEditHistorySuffix(prevEdit).trim();
        if (clean.isEmpty()) return null;
        return (isRtlText(clean) ? "\u200F\u270E " : "\u200E\u270E ") + clean;
    }

    public static void upgradeLegacyEditHistory(org.telegram.tgnet.TLRPC.Message message) {
        if (message == null || message.message == null || message.message.isEmpty()) return;
        int idx = message.message.indexOf(EDIT_HISTORY_LEGACY_MARKER);
        if (idx < 0) return;
        String mainText = message.message.substring(0, idx);
        String rawPrev = message.message.substring(idx + EDIT_HISTORY_LEGACY_MARKER.length());
        if (rawPrev.endsWith("]")) {
            rawPrev = rawPrev.substring(0, rawPrev.length() - 1);
        }
        if (!isEditHistory()) {
            message.message = mainText;
            return;
        }
        String formattedPrev = formatEditHistoryLine(rawPrev);
        if (formattedPrev == null) {
            message.message = mainText;
            return;
        }
        int quoteStart = mainText.length() + 1;
        message.message = mainText + "\n" + formattedPrev;
        if (message.entities == null) {
            message.entities = new ArrayList<>();
        }
        org.telegram.tgnet.TLRPC.TL_messageEntityBlockquote quoteEntity = new org.telegram.tgnet.TLRPC.TL_messageEntityBlockquote();
        quoteEntity.offset = quoteStart;
        quoteEntity.length = formattedPrev.length();
        quoteEntity.collapsed = rawPrev.length() > 120;
        message.entities.add(quoteEntity);
        message.flags |= org.telegram.tgnet.TLRPC.MESSAGE_FLAG_HAS_ENTITIES;
    }

    public static void rememberMessageText(long dialogId, int msgId, String text) {
        if (msgId <= 0 || text == null || text.isEmpty() || !isEditHistory()) {
            return;
        }
        final String cleanText = stripEditHistorySuffix(text);
        if (cleanText == null || cleanText.isEmpty()) {
            return;
        }
        final long key = deletedKey(dialogId, msgId);
        boolean added = false;
        synchronized (LOCK) {
            if (!MESSAGE_TEXT_CACHE.containsKey(key)) {
                MESSAGE_TEXT_CACHE.put(key, cleanText);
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
                    Utilities.stageQueue.postRunnable(() -> db.saveEditEntry(key, cleanText, MAX_EDIT_TRACKED));
                } catch (Throwable ignore) {
                }
            }
        }
    }

    public static String recordAndGetPreviousEdit(long dialogId, int msgId, String newText) {
        if (msgId <= 0 || newText == null || newText.isEmpty() || !isEditHistory()) {
            return null;
        }
        final String cleanNew = stripEditHistorySuffix(newText);
        if (cleanNew == null || cleanNew.isEmpty()) {
            return null;
        }
        final long key = deletedKey(dialogId, msgId);
        String prev;
        synchronized (LOCK) {
            prev = MESSAGE_TEXT_CACHE.get(key);
            MESSAGE_TEXT_CACHE.put(key, cleanNew);
            while (MESSAGE_TEXT_CACHE.size() > MAX_EDIT_TRACKED) {
                Iterator<Long> it = MESSAGE_TEXT_CACHE.keySet().iterator();
                if (it.hasNext()) { it.next(); it.remove(); } else { break; }
            }
        }
        final AlfgramHistoryDb db = AlfgramHistoryDb.get();
        if (db != null) {
            try {
                Utilities.stageQueue.postRunnable(() -> db.saveEditEntry(key, cleanNew, MAX_EDIT_TRACKED));
            } catch (Throwable ignore) {
            }
        }
        if (prev != null && !prev.equals(cleanNew)) {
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
