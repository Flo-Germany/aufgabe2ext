package de.florianreinhart;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class PrimeWorker extends Thread {

    private final long start;
    private final long end;
    private final List<Long> result; // used for storing found primes during runtime
    private final AtomicLong progressCounter; // extension to track overall progress

    public PrimeWorker(long start, long end, List<Long> result, AtomicLong progressCounter) {
        this.start = start;
        this.end = end;
        this.result = result;
        this.progressCounter = progressCounter;
    }

    @Override
    public void run() {
        for (long i = start; i <= end; i++) {
            if (isPrime(i)) {
                // synchronization is handled by the caller
                result.add(i);
            }
            progressCounter.incrementAndGet(); //increment the progress counter
        }
    }
    private boolean isPrime(long n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false; // skips even numbers to boost performance

        for (long i = 3; i * i <= n; i += 2) {
            if (n % i == 0) return false;
            // Check odd divisors only, up to the square root of n
        }
        return true;
    }
}