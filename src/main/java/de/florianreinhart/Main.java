package de.florianreinhart;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;


public class Main {
    public static void main(String[] args) throws InterruptedException {

        if (args.length != 2) {
            System.out.println("Usage: java Main.java <limit> <threads>");
            return;
        }

        long limit = Long.parseLong(args[0]);
        int threadCount = Integer.parseInt(args[1]);

        List<Long> primes = Collections.synchronizedList(new ArrayList<>()); // synchronisation

        AtomicLong progressCounter = new AtomicLong(0); // progress bar

        PrimeWorker[] workers = new PrimeWorker[threadCount];
        long rangeSize = limit / threadCount;
        long start = 2;

        long startTime = System.currentTimeMillis();

        // starting PrimeWorker threads
        for (int i = 0; i < threadCount; i++) {
            long end = (i == threadCount - 1) ? limit : start + rangeSize - 1; // division of labor
            workers[i] = new PrimeWorker(start, end, primes, progressCounter);
            workers[i].start();
            start = end + 1;
        }

        Thread monitor = new Thread(() -> { // updates the progress bar
            long total = limit - 2;
            long current = 0;


            while ((current = progressCounter.get()) < total) {
                printProgressBar(current, total);
                try {
                    Thread.sleep(100); // refreshes every 100ms
                } catch (InterruptedException e) {
                    break;
                }
            }
            printProgressBar(total, total); // last print at 100%
        });
        monitor.start();


        for (PrimeWorker w : workers) {
            w.join(); //waiting for the threads to finish
        }

        monitor.interrupt(); //if monitor is frozen
        monitor.join();

        System.out.println(); // print new line after bar

        long endTime = System.currentTimeMillis();

        Collections.sort(primes); // evaluation
        int count = primes.size();

        System.out.println("First 20 primes:");
        primes.stream().limit(20).forEach(System.out::println);

        System.out.println("Last 20 primes:");
        primes.stream()
                .skip(Math.max(0, count - 20))
                .forEach(System.out::println);

        System.out.println("Total primes found: " + count);
        System.out.println("Execution time (ms): " + (endTime - startTime));
    }

    private static void printProgressBar(long current, long total) {
        int barLength = 50; // length of the progress bar
        double percent = (double) current / total;
        int filledLength = (int) (barLength * percent);

        StringBuilder bar = new StringBuilder("\r["); // \r jumps to the beginning of the line
        for (int i = 0; i < barLength; i++) {
            if (i < filledLength) {
                bar.append("=");
            } else if (i == filledLength) {
                bar.append("#"); // # for current position
            } else {
                bar.append(" ");
            }
        }
        bar.append("] ");

        // formatting one decimal place, in percent
        String percentStr = String.format("%.1f%%", percent * 100);
        bar.append(percentStr);

        bar.append(" | Checked: ").append(current).append("/").append(total);

        System.out.print(bar.toString());
    }
}