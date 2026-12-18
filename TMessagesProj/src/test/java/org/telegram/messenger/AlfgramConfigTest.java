package org.telegram.messenger;

import org.junit.Before;
import org.junit.Test;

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
    }

    @Test
    public void togglesFlipState() {
        assertTrue(AlfgramConfig.toggleGhostMode());
        assertTrue(AlfgramConfig.isGhostMode());
        assertFalse(AlfgramConfig.toggleGhostMode());
        assertFalse(AlfgramConfig.isGhostMode());

        assertFalse(AlfgramConfig.toggleAntiDelete());
        assertFalse(AlfgramConfig.isAntiDelete());
        assertTrue(AlfgramConfig.toggleAntiDelete());

        assertFalse(AlfgramConfig.toggleSaveRestricted());
        assertFalse(AlfgramConfig.isSaveRestricted());
        assertTrue(AlfgramConfig.toggleSaveRestricted());
    }

    @Test
    public void concurrentTogglesAreThreadSafe() throws InterruptedException {
        int threads = 8;
        int togglesPerThread = 200; // even number -> final state must match initial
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
