package org.telegram.messenger;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AlfgramConfigTest {

    @Before
    public void setUp() {
        AlfgramConfig.resetForTest();
    }

    @Test
    public void defaultsAreExpected() {
        assertFalse(AlfgramConfig.isGhostMode());
        assertTrue(AlfgramConfig.isAntiDelete());
        assertTrue(AlfgramConfig.isSaveRestricted());
        assertFalse(AlfgramConfig.isShowSeconds());
        assertFalse(AlfgramConfig.isHideStories());
        assertTrue(AlfgramConfig.isDisableNextChannel());
        assertTrue(AlfgramConfig.isConfirmCalls());
    }

    @Test
    public void togglesFlipState() {
        assertTrue(AlfgramConfig.toggleGhostMode());
        assertFalse(AlfgramConfig.toggleGhostMode());

        assertFalse(AlfgramConfig.toggleAntiDelete());
        assertTrue(AlfgramConfig.toggleAntiDelete());

        assertFalse(AlfgramConfig.toggleSaveRestricted());
        assertTrue(AlfgramConfig.toggleSaveRestricted());

        assertTrue(AlfgramConfig.toggleShowSeconds());
        assertFalse(AlfgramConfig.toggleShowSeconds());

        assertTrue(AlfgramConfig.toggleHideStories());
        assertFalse(AlfgramConfig.toggleHideStories());

        assertFalse(AlfgramConfig.toggleDisableNextChannel());
        assertTrue(AlfgramConfig.toggleDisableNextChannel());

        assertFalse(AlfgramConfig.toggleConfirmCalls());
        assertTrue(AlfgramConfig.toggleConfirmCalls());
    }

    @Test
    public void deletedMessageTrackingWorks() {
        assertFalse(AlfgramConfig.isMessageDeleted(-100123L, 42));
        AlfgramConfig.markMessagesDeleted(-100123L, Arrays.asList(42, 43));
        assertTrue(AlfgramConfig.isMessageDeleted(-100123L, 42));
        assertTrue(AlfgramConfig.isMessageDeleted(-100123L, 43));
        assertFalse(AlfgramConfig.isMessageDeleted(-100123L, 44));

        // Private chat delete updates arrive with dialogId 0
        AlfgramConfig.markMessagesDeleted(0L, Collections.singletonList(99));
        assertTrue(AlfgramConfig.isMessageDeleted(123456L, 99));
    }

    @Test
    public void concurrentTogglesAreThreadSafe() throws InterruptedException {
        int threads = 8;
        int togglesPerThread = 200;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) {
            pool.execute(() -> {
                try {
                    for (int j = 0; j < togglesPerThread; j++) {
                        AlfgramConfig.toggleGhostMode();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        assertTrue(latch.await(10, TimeUnit.SECONDS));
        pool.shutdownNow();
        assertFalse(AlfgramConfig.isGhostMode());
    }
}
