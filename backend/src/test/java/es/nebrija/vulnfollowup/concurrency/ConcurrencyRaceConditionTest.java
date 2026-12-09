package es.nebrija.vulnfollowup.concurrency;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Demostración reproducible de condición de carrera (lost updates) sin sincronización
 * frente a protección atómica de invariantes compuestas con ReentrantLock.
 */
class ConcurrencyRaceConditionTest {

    private static final int THREADS = 8;
    private static final int ITERATIONS_PER_THREAD = 2_000;
    private static final int EXPECTED_TOTAL = THREADS * ITERATIONS_PER_THREAD;

    private static class UnsafeMetricsCounter {
        private int count = 0;

        void increment() {
            int snapshot = count;
            Thread.yield();
            count = snapshot + 1;
        }

        int getCount() {
            return count;
        }
    }

    @Test
    @DisplayName("Sin sincronización, la lectura-modificación-escritura concurrente sufre pérdida de actualizaciones")
    void shouldDemonstrateLostUpdatesWithoutSynchronization() throws InterruptedException {
        UnsafeMetricsCounter unsafeCounter = new UnsafeMetricsCounter();
        runConcurrently(unsafeCounter::increment);

        assertThat(unsafeCounter.getCount())
                .as("Sin sincronización deben perderse incrementos por condición de carrera")
                .isLessThan(EXPECTED_TOTAL);
    }

    @Test
    @DisplayName("Con ReentrantLock en ConcurrentMetricsRegistry se preservan exactamente todas las actualizaciones e invariantes")
    void shouldPreventLostUpdatesWithReentrantLockMetricsRegistry() throws InterruptedException {
        ConcurrentMetricsRegistry registry = new ConcurrentMetricsRegistry();
        runConcurrently(() -> registry.recordSuccessfulImport(2));

        ConcurrentMetricsDto snapshot = registry.snapshot();
        assertThat(snapshot.totalImportsExecuted()).isEqualTo(EXPECTED_TOTAL);
        assertThat(snapshot.totalVulnerabilitiesImported()).isEqualTo(EXPECTED_TOTAL * 2L);
        assertThat(snapshot.lastUpdatedAt()).isNotNull();
    }

    private void runConcurrently(Runnable task) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(THREADS);

        for (int t = 0; t < THREADS; t++) {
            pool.submit(() -> {
                try {
                    startGate.await();
                    for (int i = 0; i < ITERATIONS_PER_THREAD; i++) {
                        task.run();
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
        }

        startGate.countDown();
        boolean finished = doneGate.await(15, TimeUnit.SECONDS);
        pool.shutdownNow();
        assertThat(finished).isTrue();
    }
}
