package de.florianreinhart;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class PrimeWorkerTest {

    @Test
    void testStandardRange() {
        List<Long> results = new ArrayList<>();
        AtomicLong counter = new AtomicLong(0);
        long start = 10;
        long end = 20;

        PrimeWorker worker = new PrimeWorker(start, end, results, counter);
        worker.run();

        assertEquals(4, results.size());
        assertTrue(results.contains(11L));
        assertTrue(results.contains(13L));
        assertTrue(results.contains(17L));
        assertTrue(results.contains(19L));

        // Prüfen, ob alle Zahlen im Bereich (10 bis 20 = 11 Zahlen) bearbeitet wurden
        assertEquals(11, counter.get());
    }

    @Test
    void testLowerBoundaries() {
        List<Long> results = new ArrayList<>();
        AtomicLong counter = new AtomicLong(0);

        PrimeWorker worker = new PrimeWorker(0, 5, results, counter);
        worker.run();

        List<Long> expected = List.of(2L, 3L, 5L);
        assertEquals(expected, results);
        assertEquals(6, counter.get());
    }

    @Test
    void testNegativeNumbers() {
        List<Long> results = new ArrayList<>();
        AtomicLong counter = new AtomicLong(0);

        PrimeWorker worker = new PrimeWorker(-10, -1, results, counter);
        worker.run();

        assertTrue(results.isEmpty());
        assertEquals(10, counter.get());
    }

    @Test
    void testNoPrimesInRange() {
        List<Long> results = new ArrayList<>();
        AtomicLong counter = new AtomicLong(0);

        PrimeWorker worker = new PrimeWorker(14, 16, results, counter);
        worker.run();

        assertTrue(results.isEmpty());
        assertEquals(3, counter.get()); // 14, 15, 16
    }

    @Test
    void testThreadSafetySimulation() throws InterruptedException {
        List<Long> syncedResults = Collections.synchronizedList(new ArrayList<>());
        AtomicLong sharedCounter = new AtomicLong(0);

        PrimeWorker w1 = new PrimeWorker(2, 10, syncedResults, sharedCounter);
        PrimeWorker w2 = new PrimeWorker(11, 20, syncedResults, sharedCounter);

        w1.start();
        w2.start();

        w1.join();
        w2.join();

        assertEquals(8, syncedResults.size());
        assertEquals(19, sharedCounter.get());
    }
    @Test
    void testProgressCounterIncrementsCorrectly() {
        List<Long> results = new ArrayList<>();
        AtomicLong counter = new AtomicLong(0);
        long start = 10;
        long end = 19;

        PrimeWorker worker = new PrimeWorker(start, end, results, counter);
        worker.run();

        assertEquals(10, counter.get());
    }

    @Test
    void testProgressCounterWithMultipleThreads() throws InterruptedException {
        List<Long> results = Collections.synchronizedList(new ArrayList<>());
        AtomicLong sharedCounter = new AtomicLong(0);

        PrimeWorker w1 = new PrimeWorker(0, 49, results, sharedCounter); // 50 numbers
        PrimeWorker w2 = new PrimeWorker(50, 99, results, sharedCounter); // 50 numbers

        w1.start();
        w2.start();

        w1.join();
        w2.join();

        assertEquals(100, sharedCounter.get());
    }
}