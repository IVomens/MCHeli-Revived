package com.ivomens.mcheli.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Pools for short, CPU-bound background work that must never queue behind itself or hold up the game: building
 * radar messages, parsing vehicle models. They used to run on virtual threads, which Java 17 (Minecraft 1.20.1)
 * does not have; a pool from here is set up the way Java 21 sets up the scheduler under virtual threads, so the
 * work runs the same way on every version:
 * <ul>
 *     <li>one thread per available processor at most running at once, more tasks wait first in, first out;</li>
 *     <li>threads start only when there is work and no idle one to take it, and end after 30 seconds idle;</li>
 *     <li>daemon threads, which never keep the game from exiting;</li>
 *     <li>a thread keeps the context class loader of the thread it was started from (the game's), as a virtual
 *     thread does, not the system class loader a default pool thread gets.</li>
 * </ul>
 * Whoever creates a pool owns it and shuts it down when it is done, unless it lives as long as the game.
 */
public final class BackgroundWorkers {

    /** The limit Java 21 puts on the virtual thread scheduler's threads. */
    private static final int MAX_THREADS = 256;
    private static final long KEEP_ALIVE_SECONDS = 30L;

    private BackgroundWorkers() {
    }

    /** A new pool whose threads are named {@code name} and a number, as {@code "MCHeli radar 1"}. */
    public static ExecutorService create(String name) {
        int parallelism = Runtime.getRuntime().availableProcessors();
        return new ForkJoinPool(parallelism, new Factory(name), null, true, 0, Math.max(parallelism, MAX_THREADS),
                1, pool -> true, KEEP_ALIVE_SECONDS, TimeUnit.SECONDS);
    }

    private static final class Factory implements ForkJoinPool.ForkJoinWorkerThreadFactory {

        private final String name;
        private final AtomicInteger started = new AtomicInteger();

        Factory(String name) {
            this.name = name;
        }

        @Override
        public ForkJoinWorkerThread newThread(ForkJoinPool pool) {
            // The protected constructor keeps the creating thread's context class loader; worker threads are
            // daemons.
            ForkJoinWorkerThread thread = new ForkJoinWorkerThread(pool) {
            };
            thread.setName(this.name + " " + this.started.incrementAndGet());
            return thread;
        }
    }
}
