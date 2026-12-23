package io.github.lukas0923xcv.exactmobs;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.locks.LockSupport;

/** The threads that calculate ahead of the server thread. They read and write nothing but the phase. */
final class Workers {
    /** How many turns before a mob ticks its motion is calculated. The server thread adds the rest itself. */
    private static final int AHEAD = 32;
    /** Mobs that lag behind by this many events are brought up to date when there is nothing better to do. */
    private static final int LAG = 512;
    private static final int SPINS = 200;
    private static final long NAP_NANOS = 20_000L;

    private final List<Thread> threads = new ArrayList<>();
    private volatile Phase phase;

    Workers(int count) {
        for (int i = 0; i < count; i++) {
            int number = i;
            Thread thread = new Thread(() -> this.run(number), "exact-mobs-" + i);
            thread.setDaemon(true);
            this.threads.add(thread);
            thread.start();
        }
    }

    void enter(Phase phase) {
        this.phase = phase;
        this.wake();
    }

    void wake() {
        for (Thread thread : this.threads) {
            LockSupport.unpark(thread);
        }
    }

    void leave() {
        this.phase = null;
    }

    private void run(int number) {
        Scratch scratch = new Scratch();
        SplittableRandom jitter = Engine.JITTER ? new SplittableRandom(System.nanoTime() + number) : null;
        while (true) {
            Phase phase = this.phase;
            if (phase == null || phase.finishing && phase.nextFinish.get() >= phase.recCount) {
                LockSupport.park(this);
                continue;
            }
            try {
                this.work(phase, scratch, jitter);
            } catch (Throwable t) {
                phase.failure = t;
                Engine.LOG.error("exactmobs worker failed", t);
                this.phase = null;
            }
        }
    }

    private void work(Phase phase, Scratch scratch, SplittableRandom jitter) {
        int idle = 0;
        while (this.phase == phase) {
            if (jitter != null) {
                delay(jitter);
            }
            if (phase.finishing) {
                phase.finishSome(scratch);
                return;
            }
            if (step(phase, scratch, jitter)) {
                idle = 0;
            } else if (++idle < SPINS) {
                Thread.onSpinWait();
            } else {
                LockSupport.parkNanos(this, NAP_NANOS);
            }
        }
    }

    private static boolean step(Phase phase, Scratch scratch, SplittableRandom jitter) {
        int now = phase.now;
        int turn = phase.turn;
        // whose turn comes next
        int next = phase.nextTurn.get();
        if (next <= turn && turn > 0) {
            phase.nextTurn.compareAndSet(next, turn + 1);
            next = phase.nextTurn.get();
        }
        if (next <= turn + AHEAD && next < phase.turns && phase.nextTurn.compareAndSet(next, next + 1)) {
            advance(phase.recs[next], now, scratch, jitter);
            return true;
        }
        // who pushed its neighbours
        int own = phase.nextOwn.get();
        if (own < now && phase.nextOwn.compareAndSet(own, own + 1)) {
            advance(phase.recs[phase.eventRecs[own]], own + 1, scratch, jitter);
            return true;
        }
        // who has many events to catch up on
        for (int i = 0; i < 64; i++) {
            Rec rec = phase.recs[(phase.nextSweep.getAndIncrement() & Integer.MAX_VALUE) % phase.turns];
            if (now - rec.epochHint() >= LAG) {
                advance(rec, now, scratch, jitter);
                return true;
            }
        }
        return false;
    }

    private static void advance(Rec rec, int end, Scratch scratch, SplittableRandom jitter) {
        if (rec.tryLock()) {
            if (jitter != null) {
                delay(jitter);
            }
            scratch.advance(rec, end);
            rec.unlock();
        }
    }

    /** For the tests: makes the threads meet in ever new ways. */
    private static void delay(SplittableRandom random) {
        int what = random.nextInt(400);
        if (what == 0) {
            LockSupport.parkNanos(random.nextInt(300_000));
        } else if (what < 8) {
            Thread.yield();
        } else if (what < 60) {
            for (int i = random.nextInt(400); i > 0; i--) {
                Thread.onSpinWait();
            }
        }
    }
}
