package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashMap;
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
    private static final int MAX_CACHED_STORIES_PER_ACCOUNT = 150;
    private static final Object LOCK = new Object();
    private static final LinkedHashSet<Long> DELETED_KEYS = new LinkedHashSet<>();
    private static final LinkedHashMap<Long, String> MESSAGE_TEXT_CACHE = new LinkedHashMap<>();
    private static final ThreadLocal<Boolean> ALLOW_READ_ONCE = new ThreadLocal<>();
    private static volatile boolean historyLoaded;

    // App-wide typography setting (shared across accounts)
    private static volatile boolean globalFontLoaded;
    private static volatile boolean customFont = true;

    // Per-account independent configuration states
    private static final AccountState[] ACCOUNT_STATES = new AccountState[UserConfig.MAX_ACCOUNT_COUNT];
    private static volatile int testAccountOverride = -1;

    private static final class AccountState {
        volatile boolean loaded;
        volatile boolean ghostMode = false;
        volatile boolean antiDelete = true;
        volatile boolean saveRestricted = true;
        volatile boolean showSeconds = false;
        volatile boolean hideStories = false;
        volatile boolean disableNextChannel = true;
        volatile boolean confirmCalls = true;
        volatile boolean editHistory = true;
        volatile boolean sendReadOnAction = true;
        volatile boolean keepExpiringMedia = true;
        volatile boolean hideSimilarChannels = true;
        volatile boolean forwardNoQuote = false;
        volatile boolean disableProximity = false;
        volatile boolean hidePhoneNumber = false;
        volatile boolean showIdAndDc = true;
        volatile boolean hideAllChatsTab = false;
        volatile int doubleTapAction = DOUBLE_TAP_REACTION;
        volatile boolean ghostDontRead = false;
        volatile boolean ghostDontReadStories = false;
        volatile boolean ghostDontSendTyping = false;
        volatile boolean ghostStayOffline = false;
        volatile boolean freeTranslator = true;
        volatile boolean hideSponsored = true;
        volatile boolean defaultSilentSend = false;
        volatile boolean dataSaver = true;
        volatile boolean hideKeyboardOnScroll = true;
        final HashSet<Long> ghostExcluded = new HashSet<>();
        final HashSet<Long> ghostIncluded = new HashSet<>();
        volatile boolean hasGhostOverrides;
        final HashMap<Long, Integer> autoDeleteTimers = new HashMap<>();
    }

    private static void updateGhostModeFlagLocked(AccountState s) {
        s.ghostMode = s.ghostDontRead || s.ghostDontReadStories || s.ghostDontSendTyping || s.ghostStayOffline;
    }

    public static int getActiveAccount() {
        int override = testAccountOverride;
        if (override >= 0 && override < UserConfig.MAX_ACCOUNT_COUNT) {
            return override;
        }
        int acc = UserConfig.selectedAccount;
        if (acc < 0 || acc >= UserConfig.MAX_ACCOUNT_COUNT) {
            return 0;
        }
        return acc;
    }

    private static SharedPreferences getPrefsForAccount(int account) {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return null;
        }
        String name = account <= 0 ? PREFS_NAME : (PREFS_NAME + "_" + account);
        return ctx.getSharedPreferences(name, Context.MODE_PRIVATE);
    }

    private static AccountState getState(int account) {
        if (account < 0 || account >= UserConfig.MAX_ACCOUNT_COUNT) {
            account = 0;
        }
        AccountState s = ACCOUNT_STATES[account];
        if (s != null && s.loaded) {
            return s;
        }
        synchronized (LOCK) {
            s = ACCOUNT_STATES[account];
            if (s == null) {
                s = new AccountState();
                ACCOUNT_STATES[account] = s;
            }
            if (s.loaded) {
                return s;
            }
            SharedPreferences prefs = getPrefsForAccount(account);
            if (prefs == null) {
                return s;
            }
            s.ghostMode = prefs.getBoolean(KEY_GHOST_MODE, false);
            s.antiDelete = prefs.getBoolean(KEY_ANTI_DELETE, true);
            s.saveRestricted = prefs.getBoolean(KEY_SAVE_RESTRICTED, true);
            s.showSeconds = prefs.getBoolean(KEY_SHOW_SECONDS, false);
            s.hideStories = prefs.getBoolean(KEY_HIDE_STORIES, false);
            s.disableNextChannel = prefs.getBoolean(KEY_DISABLE_NEXT_CHANNEL, true);
            s.confirmCalls = prefs.getBoolean(KEY_CONFIRM_CALLS, true);
            s.editHistory = prefs.getBoolean(KEY_EDIT_HISTORY, true);
            s.sendReadOnAction = prefs.getBoolean(KEY_SEND_READ_ON_ACTION, true);
            s.keepExpiringMedia = prefs.getBoolean(KEY_KEEP_EXPIRING_MEDIA, true);
            s.hideSimilarChannels = prefs.getBoolean(KEY_HIDE_SIMILAR_CHANNELS, true);
            s.forwardNoQuote = prefs.getBoolean(KEY_FORWARD_NO_QUOTE, false);
            s.disableProximity = prefs.getBoolean(KEY_DISABLE_PROXIMITY, false);
            s.hidePhoneNumber = prefs.getBoolean(KEY_HIDE_PHONE_NUMBER, false);
            s.showIdAndDc = prefs.getBoolean(KEY_SHOW_ID_AND_DC, true);
            s.hideAllChatsTab = prefs.getBoolean(KEY_HIDE_ALL_CHATS_TAB, false);
            s.doubleTapAction = prefs.getInt(KEY_DOUBLE_TAP_ACTION, DOUBLE_TAP_REACTION);
            boolean legacyGhost = prefs.getBoolean(KEY_GHOST_MODE, false);
            s.ghostDontRead = prefs.getBoolean(KEY_GHOST_DONT_READ, legacyGhost && prefs.getBoolean("ghost_dont_read", true));
            s.ghostDontReadStories = prefs.getBoolean(KEY_GHOST_DONT_READ_STORIES, legacyGhost && prefs.getBoolean("ghost_dont_read_stories", true));
            s.ghostDontSendTyping = prefs.getBoolean(KEY_GHOST_DONT_SEND_TYPING, legacyGhost && prefs.getBoolean("ghost_dont_send_typing", true));
            s.ghostStayOffline = prefs.getBoolean(KEY_GHOST_STAY_OFFLINE, legacyGhost && prefs.getBoolean("ghost_stay_offline", true));
            s.ghostMode = s.ghostDontRead || s.ghostDontReadStories || s.ghostDontSendTyping || s.ghostStayOffline;
            s.freeTranslator = prefs.getBoolean(KEY_FREE_TRANSLATOR, true);
            s.hideSponsored = prefs.getBoolean(KEY_HIDE_SPONSORED, true);
            s.defaultSilentSend = prefs.getBoolean(KEY_DEFAULT_SILENT_SEND, false);
            s.dataSaver = prefs.getBoolean(KEY_DATA_SAVER, true);
            s.hideKeyboardOnScroll = prefs.getBoolean(KEY_HIDE_KEYBOARD_ON_SCROLL, true);
            s.autoDeleteTimers.clear();
            Set<String> timerSet = prefs.getStringSet(KEY_AUTO_DELETE_TIMERS, null);
            if (timerSet != null) {
                for (String entry : timerSet) {
                    int idx = entry.indexOf(':');
                    if (idx > 0) {
                        try {
                            long did = Long.parseLong(entry.substring(0, idx));
                            int sec = Integer.parseInt(entry.substring(idx + 1));
                            if (sec > 0) {
                                s.autoDeleteTimers.put(did, sec);
                            }
                        } catch (Throwable ignore) {
                        }
                    }
                }
            }
            s.ghostExcluded.clear();
            Set<String> excludedSet = prefs.getStringSet(KEY_GHOST_EXCLUDED, null);
            if (excludedSet != null) {
                for (String item : excludedSet) {
                    try {
                        s.ghostExcluded.add(Long.parseLong(item));
                    } catch (Throwable ignore) {
                    }
                }
            }
            s.ghostIncluded.clear();
            Set<String> includedSet = prefs.getStringSet(KEY_GHOST_INCLUDED, null);
            if (includedSet != null) {
                for (String item : includedSet) {
                    try {
                        s.ghostIncluded.add(Long.parseLong(item));
                    } catch (Throwable ignore) {
                    }
                }
            }
            s.hasGhostOverrides = !s.ghostExcluded.isEmpty() || !s.ghostIncluded.isEmpty();
            if (!globalFontLoaded) {
                SharedPreferences mainPrefs = getPrefsForAccount(0);
                if (mainPrefs != null) {
                    customFont = mainPrefs.getBoolean(KEY_CUSTOM_FONT, true);
                    globalFontLoaded = true;
                }
            }
            s.loaded = true;
            loadHistoryAsync();
            return s;
        }
    }

    private static AccountState current() {
        return getState(getActiveAccount());
    }

    public static void ensureLoaded() {
        current();
    }

    private static void saveBool(int account, String key, boolean val) {
        SharedPreferences prefs = getPrefsForAccount(account);
        if (prefs != null) {
            prefs.edit().putBoolean(key, val).apply();
        }
    }

    private static void saveInt(int account, String key, int val) {
        SharedPreferences prefs = getPrefsForAccount(account);
        if (prefs != null) {
            prefs.edit().putInt(key, val).apply();
        }
    }

    public static boolean isGhostMode() {
        AccountState s = current();
        return s.ghostDontRead || s.ghostDontReadStories || s.ghostDontSendTyping || s.ghostStayOffline;
    }

    public static boolean toggleGhostMode() {
        synchronized (LOCK) {
            int acc = getActiveAccount();
            AccountState s = getState(acc);
            boolean enableAll = !(s.ghostDontRead || s.ghostDontReadStories || s.ghostDontSendTyping || s.ghostStayOffline);
            s.ghostMode = enableAll;
            s.ghostDontRead = enableAll;
            s.ghostDontReadStories = enableAll;
            s.ghostDontSendTyping = enableAll;
            s.ghostStayOffline = enableAll;
            SharedPreferences prefs = getPrefsForAccount(acc);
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

    public static boolean isGhostDontRead() { return current().ghostDontRead; }
    public static boolean toggleGhostDontRead() {
        synchronized (LOCK) {
            int acc = getActiveAccount();
            AccountState s = getState(acc);
            s.ghostDontRead = !s.ghostDontRead;
            updateGhostModeFlagLocked(s);
            saveBool(acc, KEY_GHOST_DONT_READ, s.ghostDontRead);
            return s.ghostDontRead;
        }
    }

    public static boolean isGhostDontReadStories() { return current().ghostDontReadStories; }
    public static boolean toggleGhostDontReadStories() {
        synchronized (LOCK) {
            int acc = getActiveAccount();
            AccountState s = getState(acc);
            s.ghostDontReadStories = !s.ghostDontReadStories;
            updateGhostModeFlagLocked(s);
            saveBool(acc, KEY_GHOST_DONT_READ_STORIES, s.ghostDontReadStories);
            return s.ghostDontReadStories;
        }
    }

    public static boolean isGhostDontSendTyping() { return current().ghostDontSendTyping; }
    public static boolean toggleGhostDontSendTyping() {
        synchronized (LOCK) {
            int acc = getActiveAccount();
            AccountState s = getState(acc);
            s.ghostDontSendTyping = !s.ghostDontSendTyping;
            updateGhostModeFlagLocked(s);
            saveBool(acc, KEY_GHOST_DONT_SEND_TYPING, s.ghostDontSendTyping);
            return s.ghostDontSendTyping;
        }
    }

    public static boolean isGhostStayOffline() { return current().ghostStayOffline; }
    public static boolean toggleGhostStayOffline() {
        synchronized (LOCK) {
            int acc = getActiveAccount();
            AccountState s = getState(acc);
            s.ghostStayOffline = !s.ghostStayOffline;
            updateGhostModeFlagLocked(s);
            saveBool(acc, KEY_GHOST_STAY_OFFLINE, s.ghostStayOffline);
            return s.ghostStayOffline;
        }
    }

    public static boolean isFreeTranslator() { return current().freeTranslator; }
    public static boolean isFreeTranslatorForAccount(int account) { return getState(account).freeTranslator; }
    public static boolean toggleFreeTranslator() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.freeTranslator = !s.freeTranslator; saveBool(acc, KEY_FREE_TRANSLATOR, s.freeTranslator); return s.freeTranslator; }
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

    public static boolean isHideSponsored() { return current().hideSponsored; }
    public static boolean isHideSponsoredForAccount(int account) { return getState(account).hideSponsored; }
    public static boolean toggleHideSponsored() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.hideSponsored = !s.hideSponsored; saveBool(acc, KEY_HIDE_SPONSORED, s.hideSponsored); return s.hideSponsored; }
    }

    public static boolean isDefaultSilentSend() { return current().defaultSilentSend; }
    public static boolean isDefaultSilentSendForAccount(int account) { return getState(account).defaultSilentSend; }
    public static boolean toggleDefaultSilentSend() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.defaultSilentSend = !s.defaultSilentSend; saveBool(acc, KEY_DEFAULT_SILENT_SEND, s.defaultSilentSend); return s.defaultSilentSend; }
    }

    public static boolean isDataSaver() { return current().dataSaver; }
    public static boolean isDataSaverForAccount(int account) { return getState(account).dataSaver; }
    public static boolean toggleDataSaver() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.dataSaver = !s.dataSaver; saveBool(acc, KEY_DATA_SAVER, s.dataSaver); return s.dataSaver; }
    }

    public static boolean isHideKeyboardOnScroll() { return current().hideKeyboardOnScroll; }
    public static boolean toggleHideKeyboardOnScroll() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.hideKeyboardOnScroll = !s.hideKeyboardOnScroll; saveBool(acc, KEY_HIDE_KEYBOARD_ON_SCROLL, s.hideKeyboardOnScroll); return s.hideKeyboardOnScroll; }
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
        return getAutoDeleteTimerForDialogForAccount(getActiveAccount(), dialogId);
    }

    public static int getAutoDeleteTimerForDialogForAccount(int account, long dialogId) {
        if (dialogId == 0) return 0;
        AccountState s = getState(account);
        synchronized (LOCK) {
            Integer v = s.autoDeleteTimers.get(dialogId);
            return v != null ? v : 0;
        }
    }

    public static int cycleAutoDeleteTimerForDialog(long dialogId) {
        if (dialogId == 0) return 0;
        synchronized (LOCK) {
            int acc = getActiveAccount();
            AccountState s = getState(acc);
            Integer curObj = s.autoDeleteTimers.get(dialogId);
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
                s.autoDeleteTimers.put(dialogId, next);
            } else {
                s.autoDeleteTimers.remove(dialogId);
            }
            SharedPreferences prefs = getPrefsForAccount(acc);
            if (prefs != null) {
                HashSet<String> out = new HashSet<>(s.autoDeleteTimers.size());
                for (java.util.Map.Entry<Long, Integer> e : s.autoDeleteTimers.entrySet()) {
                    out.add(e.getKey() + ":" + e.getValue());
                }
                prefs.edit().putStringSet(KEY_AUTO_DELETE_TIMERS, out).apply();
            }
            return next;
        }
    }

    public static boolean isGhostExcluded(long dialogId) {
        if (dialogId == 0) return false;
        AccountState s = current();
        synchronized (LOCK) {
            return s.ghostExcluded.contains(dialogId);
        }
    }

    public static boolean isGhostIncluded(long dialogId) {
        if (dialogId == 0) return false;
        AccountState s = current();
        synchronized (LOCK) {
            return s.ghostIncluded.contains(dialogId);
        }
    }

    public static boolean isGhostActiveForDialog(long dialogId) {
        if (dialogId == 0) return isGhostMode();
        AccountState s = current();
        synchronized (LOCK) {
            if (s.ghostExcluded.contains(dialogId)) return false;
            if (s.ghostIncluded.contains(dialogId)) return true;
        }
        return s.ghostDontRead || s.ghostDontSendTyping || s.ghostDontReadStories;
    }

    private static void saveGhostSetsLocked(int acc, AccountState s) {
        SharedPreferences prefs = getPrefsForAccount(acc);
        if (prefs == null) return;
        HashSet<String> ex = new HashSet<>(s.ghostExcluded.size());
        for (Long id : s.ghostExcluded) {
            ex.add(String.valueOf(id));
        }
        HashSet<String> inc = new HashSet<>(s.ghostIncluded.size());
        for (Long id : s.ghostIncluded) {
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
            int acc = getActiveAccount();
            AccountState s = getState(acc);
            boolean globalChatGhost = s.ghostDontRead || s.ghostDontSendTyping || s.ghostDontReadStories;
            boolean currentlyActive = !s.ghostExcluded.contains(dialogId) && (s.ghostIncluded.contains(dialogId) || globalChatGhost);
            boolean nowActive;
            if (currentlyActive) {
                s.ghostIncluded.remove(dialogId);
                if (globalChatGhost) {
                    s.ghostExcluded.add(dialogId);
                } else {
                    s.ghostExcluded.remove(dialogId);
                }
                nowActive = false;
            } else {
                s.ghostExcluded.remove(dialogId);
                if (!s.ghostDontRead) {
                    s.ghostIncluded.add(dialogId);
                }
                nowActive = true;
            }
            saveGhostSetsLocked(acc, s);
            s.hasGhostOverrides = !s.ghostExcluded.isEmpty() || !s.ghostIncluded.isEmpty();
            return nowActive;
        }
    }

    public static boolean toggleGhostExcluded(long dialogId) {
        return !toggleGhostForDialog(dialogId);
    }

    public static int getGhostExcludedCount() {
        AccountState s = current();
        synchronized (LOCK) {
            return s.ghostExcluded.size();
        }
    }

    public static boolean shouldBlockRead() {
        return isGhostDontRead() && !Boolean.TRUE.equals(ALLOW_READ_ONCE.get());
    }

    public static boolean shouldBlockRead(long dialogId) {
        return shouldBlockReadForAccount(getActiveAccount(), dialogId);
    }

    public static boolean shouldBlockReadForAccount(int account, long dialogId) {
        if (Boolean.TRUE.equals(ALLOW_READ_ONCE.get())) return false;
        AccountState s = getState(account);
        if (!s.hasGhostOverrides || dialogId == 0) {
            return s.ghostDontRead;
        }
        synchronized (LOCK) {
            if (s.ghostExcluded.contains(dialogId)) return false;
            return s.ghostDontRead || s.ghostIncluded.contains(dialogId);
        }
    }

    public static boolean shouldBlockStoryRead() {
        return isGhostDontReadStories();
    }

    public static boolean shouldBlockStoryRead(long dialogId) {
        return shouldBlockStoryReadForAccount(getActiveAccount(), dialogId);
    }

    public static boolean shouldBlockStoryReadForAccount(int account, long dialogId) {
        AccountState s = getState(account);
        if (!s.hasGhostOverrides || dialogId == 0) {
            return s.ghostDontReadStories;
        }
        synchronized (LOCK) {
            if (s.ghostExcluded.contains(dialogId)) return false;
            return s.ghostDontReadStories || s.ghostIncluded.contains(dialogId);
        }
    }

    public static boolean shouldBlockTyping() {
        return isGhostDontSendTyping();
    }

    public static boolean shouldBlockTyping(long dialogId) {
        return shouldBlockTypingForAccount(getActiveAccount(), dialogId);
    }

    public static boolean shouldBlockTypingForAccount(int account, long dialogId) {
        AccountState s = getState(account);
        if (!s.hasGhostOverrides || dialogId == 0) {
            return s.ghostDontSendTyping;
        }
        synchronized (LOCK) {
            if (s.ghostExcluded.contains(dialogId)) return false;
            return s.ghostDontSendTyping || s.ghostIncluded.contains(dialogId);
        }
    }

    public static boolean shouldStayOffline() {
        return isGhostStayOffline();
    }

    public static boolean shouldStayOfflineForAccount(int account) {
        return getState(account).ghostStayOffline;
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

    public static boolean isAntiDelete() { return current().antiDelete; }
    public static boolean isAntiDeleteForAccount(int account) { return getState(account).antiDelete; }
    public static boolean toggleAntiDelete() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.antiDelete = !s.antiDelete; saveBool(acc, KEY_ANTI_DELETE, s.antiDelete); return s.antiDelete; }
    }

    public static boolean isSaveRestricted() { return current().saveRestricted; }
    public static boolean isSaveRestrictedForAccount(int account) { return getState(account).saveRestricted; }
    public static boolean toggleSaveRestricted() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.saveRestricted = !s.saveRestricted; saveBool(acc, KEY_SAVE_RESTRICTED, s.saveRestricted); return s.saveRestricted; }
    }

    public static boolean isShowSeconds() { return current().showSeconds; }
    public static boolean toggleShowSeconds() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.showSeconds = !s.showSeconds; saveBool(acc, KEY_SHOW_SECONDS, s.showSeconds); return s.showSeconds; }
    }

    public static boolean isHideStories() { return current().hideStories; }
    public static boolean toggleHideStories() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.hideStories = !s.hideStories; saveBool(acc, KEY_HIDE_STORIES, s.hideStories); return s.hideStories; }
    }

    public static boolean isDisableNextChannel() { return current().disableNextChannel; }
    public static boolean toggleDisableNextChannel() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.disableNextChannel = !s.disableNextChannel; saveBool(acc, KEY_DISABLE_NEXT_CHANNEL, s.disableNextChannel); return s.disableNextChannel; }
    }

    public static boolean isConfirmCalls() { return current().confirmCalls; }
    public static boolean toggleConfirmCalls() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.confirmCalls = !s.confirmCalls; saveBool(acc, KEY_CONFIRM_CALLS, s.confirmCalls); return s.confirmCalls; }
    }

    public static boolean isEditHistory() { return current().editHistory; }
    public static boolean isEditHistoryForAccount(int account) { return getState(account).editHistory; }
    public static boolean toggleEditHistory() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.editHistory = !s.editHistory; saveBool(acc, KEY_EDIT_HISTORY, s.editHistory); return s.editHistory; }
    }

    public static boolean isSendReadOnAction() { return current().sendReadOnAction; }
    public static boolean isSendReadOnActionForAccount(int account) { return getState(account).sendReadOnAction; }
    public static boolean toggleSendReadOnAction() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.sendReadOnAction = !s.sendReadOnAction; saveBool(acc, KEY_SEND_READ_ON_ACTION, s.sendReadOnAction); return s.sendReadOnAction; }
    }

    public static boolean isKeepExpiringMedia() { return current().keepExpiringMedia; }
    public static boolean isKeepExpiringMediaForAccount(int account) { return getState(account).keepExpiringMedia; }
    public static boolean toggleKeepExpiringMedia() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.keepExpiringMedia = !s.keepExpiringMedia; saveBool(acc, KEY_KEEP_EXPIRING_MEDIA, s.keepExpiringMedia); return s.keepExpiringMedia; }
    }

    public static boolean isHideSimilarChannels() { return current().hideSimilarChannels; }
    public static boolean isHideSimilarChannelsForAccount(int account) { return getState(account).hideSimilarChannels; }
    public static boolean toggleHideSimilarChannels() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.hideSimilarChannels = !s.hideSimilarChannels; saveBool(acc, KEY_HIDE_SIMILAR_CHANNELS, s.hideSimilarChannels); return s.hideSimilarChannels; }
    }

    public static boolean isForwardNoQuote() { return current().forwardNoQuote; }
    public static boolean isForwardNoQuoteForAccount(int account) { return getState(account).forwardNoQuote; }
    public static boolean toggleForwardNoQuote() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.forwardNoQuote = !s.forwardNoQuote; saveBool(acc, KEY_FORWARD_NO_QUOTE, s.forwardNoQuote); return s.forwardNoQuote; }
    }

    public static boolean isDisableProximity() { return current().disableProximity; }
    public static boolean toggleDisableProximity() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.disableProximity = !s.disableProximity; saveBool(acc, KEY_DISABLE_PROXIMITY, s.disableProximity); return s.disableProximity; }
    }

    public static boolean isHidePhoneNumber() { return current().hidePhoneNumber; }
    public static boolean toggleHidePhoneNumber() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.hidePhoneNumber = !s.hidePhoneNumber; saveBool(acc, KEY_HIDE_PHONE_NUMBER, s.hidePhoneNumber); return s.hidePhoneNumber; }
    }

    public static boolean isShowIdAndDc() { return current().showIdAndDc; }
    public static boolean toggleShowIdAndDc() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.showIdAndDc = !s.showIdAndDc; saveBool(acc, KEY_SHOW_ID_AND_DC, s.showIdAndDc); return s.showIdAndDc; }
    }

    public static boolean isHideAllChatsTab() { return current().hideAllChatsTab; }
    public static boolean toggleHideAllChatsTab() {
        synchronized (LOCK) { int acc = getActiveAccount(); AccountState s = getState(acc); s.hideAllChatsTab = !s.hideAllChatsTab; saveBool(acc, KEY_HIDE_ALL_CHATS_TAB, s.hideAllChatsTab); return s.hideAllChatsTab; }
    }

    public static boolean isCustomFont() { if (!globalFontLoaded) ensureLoaded(); return customFont; }
    public static boolean toggleCustomFont() {
        synchronized (LOCK) { ensureLoaded(); customFont = !customFont; saveBool(0, KEY_CUSTOM_FONT, customFont); return customFont; }
    }

    public static int getDoubleTapAction() { return current().doubleTapAction; }
    public static int cycleDoubleTapAction() {
        synchronized (LOCK) {
            int acc = getActiveAccount();
            AccountState s = getState(acc);
            s.doubleTapAction = (s.doubleTapAction + 1) % 4;
            saveInt(acc, KEY_DOUBLE_TAP_ACTION, s.doubleTapAction);
            return s.doubleTapAction;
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
        return recordAndGetPreviousEditForAccount(getActiveAccount(), dialogId, msgId, newText);
    }

    public static String recordAndGetPreviousEditForAccount(int account, long dialogId, int msgId, String newText) {
        if (msgId <= 0 || newText == null || newText.isEmpty() || !isEditHistoryForAccount(account)) {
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

    public static void saveStoryViewsAsync(int account, int storyId, List<org.telegram.tgnet.tl.TL_stories.StoryView> views) {
        if (storyId <= 0 || views == null || views.isEmpty()) {
            return;
        }
        final AlfgramHistoryDb db = AlfgramHistoryDb.get();
        if (db == null) {
            return;
        }
        final ArrayList<org.telegram.tgnet.tl.TL_stories.StoryView> snapshot = new ArrayList<>(views);
        try {
            Utilities.stageQueue.postRunnable(() -> db.saveStoryViews(account, storyId, snapshot, MAX_CACHED_STORIES_PER_ACCOUNT));
        } catch (Throwable ignore) {
        }
    }

    public static void loadStoryViewsAsync(int account, int storyId, Utilities.Callback<ArrayList<org.telegram.tgnet.tl.TL_stories.StoryView>> callback) {
        if (callback == null) {
            return;
        }
        final AlfgramHistoryDb db = AlfgramHistoryDb.get();
        if (storyId <= 0 || db == null) {
            callback.run(new ArrayList<>());
            return;
        }
        try {
            Utilities.stageQueue.postRunnable(() -> {
                ArrayList<org.telegram.tgnet.tl.TL_stories.StoryView> result = new ArrayList<>();
                db.loadStoryViews(account, storyId, result);
                callback.run(result);
            });
        } catch (Throwable ignore) {
            callback.run(new ArrayList<>());
        }
    }

    static void setActiveAccountForTest(int account) {
        synchronized (LOCK) {
            testAccountOverride = account;
            if (account >= 0 && account < ACCOUNT_STATES.length && ACCOUNT_STATES[account] == null) {
                AccountState s = new AccountState();
                s.loaded = true;
                ACCOUNT_STATES[account] = s;
            }
        }
    }

    static void resetForTest() {
        synchronized (LOCK) {
            testAccountOverride = 0;
            globalFontLoaded = true;
            customFont = true;
            historyLoaded = false;
            for (int i = 0; i < ACCOUNT_STATES.length; i++) {
                AccountState s = new AccountState();
                s.loaded = true;
                ACCOUNT_STATES[i] = s;
            }
            DELETED_KEYS.clear();
            MESSAGE_TEXT_CACHE.clear();
            ALLOW_READ_ONCE.remove();
        }
    }
}
