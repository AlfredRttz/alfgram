package org.telegram.messenger;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class AlfgramConfigTest {

    @Before
    public void setUp() {
        AlfgramConfig.resetForTest();
    }

    @Test
    public void testDefaultsAndToggles() {
        assertFalse(AlfgramConfig.isGhostMode());
        assertTrue(AlfgramConfig.isAntiDelete());
        assertTrue(AlfgramConfig.isSaveRestricted());
        assertFalse(AlfgramConfig.isShowSeconds());
        assertFalse(AlfgramConfig.isHideStories());
        assertTrue(AlfgramConfig.isDisableNextChannel());
        assertTrue(AlfgramConfig.isConfirmCalls());
        assertTrue(AlfgramConfig.isEditHistory());
        assertTrue(AlfgramConfig.isSendReadOnAction());
        assertTrue(AlfgramConfig.isKeepExpiringMedia());
        assertTrue(AlfgramConfig.isHideSimilarChannels());
        assertFalse(AlfgramConfig.isForwardNoQuote());
        assertFalse(AlfgramConfig.isDisableProximity());
        assertFalse(AlfgramConfig.isHidePhoneNumber());
        assertTrue(AlfgramConfig.isShowIdAndDc());
        assertFalse(AlfgramConfig.isHideAllChatsTab());
        assertTrue(AlfgramConfig.isCustomFont());
        assertEquals(AlfgramConfig.DOUBLE_TAP_REACTION, AlfgramConfig.getDoubleTapAction());

        assertTrue(AlfgramConfig.toggleGhostMode());
        assertTrue(AlfgramConfig.toggleForwardNoQuote());
        assertTrue(AlfgramConfig.toggleDisableProximity());
        assertTrue(AlfgramConfig.toggleHidePhoneNumber());
        assertTrue(AlfgramConfig.toggleHideAllChatsTab());
        assertFalse(AlfgramConfig.toggleEditHistory());
        assertFalse(AlfgramConfig.toggleKeepExpiringMedia());
        assertFalse(AlfgramConfig.toggleHideSimilarChannels());
        assertFalse(AlfgramConfig.toggleShowIdAndDc());
        assertFalse(AlfgramConfig.toggleCustomFont());
    }

    @Test
    public void testDoubleTapActionCycle() {
        assertEquals("Reaction", AlfgramConfig.getDoubleTapActionLabel());
        assertEquals(AlfgramConfig.DOUBLE_TAP_REPLY, AlfgramConfig.cycleDoubleTapAction());
        assertEquals("Reply", AlfgramConfig.getDoubleTapActionLabel());
        assertEquals(AlfgramConfig.DOUBLE_TAP_COPY, AlfgramConfig.cycleDoubleTapAction());
        assertEquals("Copy", AlfgramConfig.getDoubleTapActionLabel());
        assertEquals(AlfgramConfig.DOUBLE_TAP_FORWARD, AlfgramConfig.cycleDoubleTapAction());
        assertEquals("Forward", AlfgramConfig.getDoubleTapActionLabel());
        assertEquals(AlfgramConfig.DOUBLE_TAP_REACTION, AlfgramConfig.cycleDoubleTapAction());
    }

    @Test
    public void testSendReadOnActionBypass() {
        // Independent sub-option works even without toggling master Ghost Mode
        assertFalse(AlfgramConfig.isGhostMode());
        assertFalse(AlfgramConfig.shouldBlockStoryRead());
        assertTrue(AlfgramConfig.toggleGhostDontReadStories());
        assertTrue(AlfgramConfig.shouldBlockStoryRead());
        assertFalse(AlfgramConfig.shouldBlockRead());
        assertFalse(AlfgramConfig.shouldBlockTyping());
        assertTrue(AlfgramConfig.isGhostMode());

        // Master toggle turns all OFF when any sub-option is ON, then all ON
        assertFalse(AlfgramConfig.toggleGhostMode());
        assertFalse(AlfgramConfig.shouldBlockStoryRead());
        assertTrue(AlfgramConfig.toggleGhostMode());
        assertTrue(AlfgramConfig.shouldBlockRead());
        assertTrue(AlfgramConfig.shouldBlockStoryRead());
        assertTrue(AlfgramConfig.shouldBlockTyping());
        assertTrue(AlfgramConfig.shouldStayOffline());

        // Granular Ghost Mode toggles: e.g. allow typing while keeping read/stories blocked
        assertFalse(AlfgramConfig.toggleGhostDontSendTyping());
        assertFalse(AlfgramConfig.shouldBlockTyping());
        assertTrue(AlfgramConfig.shouldBlockRead());
        assertTrue(AlfgramConfig.shouldBlockStoryRead());

        assertFalse(AlfgramConfig.toggleGhostDontReadStories());
        assertFalse(AlfgramConfig.shouldBlockStoryRead());

        assertTrue(AlfgramConfig.isFreeTranslator());
        assertFalse(AlfgramConfig.toggleFreeTranslator());
        assertFalse(AlfgramConfig.isFreeTranslator());

        assertTrue(AlfgramConfig.isHideSponsored());
        assertFalse(AlfgramConfig.toggleHideSponsored());
        assertFalse(AlfgramConfig.isHideSponsored());

        // Ghost Mode per-chat exclusions
        long testPeer = 987654321L;
        assertTrue(AlfgramConfig.shouldBlockRead(testPeer));
        assertTrue(AlfgramConfig.toggleGhostExcluded(testPeer));
        assertFalse(AlfgramConfig.shouldBlockRead(testPeer));
        assertTrue(AlfgramConfig.shouldBlockRead(111111L));
        assertFalse(AlfgramConfig.toggleGhostExcluded(testPeer));
        assertTrue(AlfgramConfig.shouldBlockRead(testPeer));

        AtomicBoolean insideBlocked = new AtomicBoolean(true);
        AlfgramConfig.runAllowReadOnce(() -> insideBlocked.set(AlfgramConfig.shouldBlockRead()));
        assertFalse(insideBlocked.get());
        assertTrue(AlfgramConfig.shouldBlockRead());
    }

    @Test
    public void testEditHistoryTracking() {
        AlfgramConfig.rememberMessageText(12345L, 77, "original text");
        String prev = AlfgramConfig.recordAndGetPreviousEdit(12345L, 77, "edited text");
        assertEquals("original text", prev);
        assertNull(AlfgramConfig.recordAndGetPreviousEdit(12345L, 77, "edited text"));
        assertEquals("edited text", AlfgramConfig.recordAndGetPreviousEdit(12345L, 77, "edited again"));

        String rtlFormatted = AlfgramConfig.formatEditHistoryLine("با هوس ها زودگذر دنیا؟");
        assertEquals("\u200F\u270E با هوس ها زودگذر دنیا؟", rtlFormatted);
        String ltrFormatted = AlfgramConfig.formatEditHistoryLine("hello world");
        assertEquals("\u200E\u270E hello world", ltrFormatted);
        assertTrue(AlfgramConfig.hasEditHistorySuffix("new\n" + rtlFormatted));
        assertEquals("new", AlfgramConfig.stripEditHistorySuffix("new\n" + rtlFormatted));
        assertEquals("old", AlfgramConfig.stripEditHistorySuffix("old\n[Prev: ancient]"));
    }

    @Test
    public void testAccountCreationDate() {
        assertEquals("2016/05", AlfgramConfig.formatRegistrationMonth("05.2016"));
        assertEquals("~2013/08", AlfgramConfig.estimateAccountCreationDate(100000L));
        assertEquals("~2014/05", AlfgramConfig.estimateAccountCreationDate(46145305L));
        assertEquals("~2015/03", AlfgramConfig.estimateAccountCreationDate(101260938L));
        assertEquals("~2016/10", AlfgramConfig.estimateAccountCreationDate(285253072L));
        assertNull(AlfgramConfig.estimateAccountCreationDate(3000000000L));
        assertNotNull(AlfgramConfig.estimateAccountCreationDate(7100000000L));
    }

    @Test
    public void testDeletedMessageTracking() {
        AlfgramConfig.markMessagesDeleted(-100123L, Arrays.asList(10, 20));
        assertTrue(AlfgramConfig.isMessageDeleted(-100123L, 10));
        assertTrue(AlfgramConfig.isMessageDeleted(0L, 20));
        assertFalse(AlfgramConfig.isMessageDeleted(-100123L, 99));
    }

    @Test
    public void testPerAccountSettingsIsolation() {
        // Account 0 defaults
        AlfgramConfig.setActiveAccountForTest(0);
        assertFalse(AlfgramConfig.isGhostMode());
        assertTrue(AlfgramConfig.isAntiDelete());
        assertEquals(AlfgramConfig.DOUBLE_TAP_REACTION, AlfgramConfig.getDoubleTapAction());

        // Enable ghost mode, disable anti-delete, cycle double-tap on Account 0
        assertTrue(AlfgramConfig.toggleGhostMode());
        assertFalse(AlfgramConfig.toggleAntiDelete());
        assertEquals(AlfgramConfig.DOUBLE_TAP_REPLY, AlfgramConfig.cycleDoubleTapAction());
        assertTrue(AlfgramConfig.toggleHideStories());
        assertTrue(AlfgramConfig.toggleGhostExcluded(42L));

        // Account 1 must remain completely independent with defaults
        AlfgramConfig.setActiveAccountForTest(1);
        assertFalse(AlfgramConfig.isGhostMode());
        assertTrue(AlfgramConfig.isAntiDelete());
        assertEquals(AlfgramConfig.DOUBLE_TAP_REACTION, AlfgramConfig.getDoubleTapAction());
        assertFalse(AlfgramConfig.isHideStories());
        assertFalse(AlfgramConfig.isGhostExcluded(42L));

        // Shared app-wide font stays synchronized across accounts
        assertTrue(AlfgramConfig.isCustomFont());
        assertFalse(AlfgramConfig.toggleCustomFont());
        AlfgramConfig.setActiveAccountForTest(0);
        assertFalse(AlfgramConfig.isCustomFont());

        // Account 0 retained its own independent settings
        assertTrue(AlfgramConfig.isGhostMode());
        assertFalse(AlfgramConfig.isAntiDelete());
        assertEquals(AlfgramConfig.DOUBLE_TAP_REPLY, AlfgramConfig.getDoubleTapAction());
        assertTrue(AlfgramConfig.isHideStories());

        // *ForAccount APIs respect the target account even while another account is selected
        AlfgramConfig.setActiveAccountForTest(0);
        assertTrue(AlfgramConfig.shouldBlockReadForAccount(0, 100L));
        assertFalse(AlfgramConfig.shouldBlockReadForAccount(0, 42L));
        assertFalse(AlfgramConfig.shouldBlockReadForAccount(1, 100L));
        assertFalse(AlfgramConfig.isAntiDeleteForAccount(0));
        assertTrue(AlfgramConfig.isAntiDeleteForAccount(1));
        assertTrue(AlfgramConfig.shouldStayOfflineForAccount(0));
        assertFalse(AlfgramConfig.shouldStayOfflineForAccount(1));
    }
}
