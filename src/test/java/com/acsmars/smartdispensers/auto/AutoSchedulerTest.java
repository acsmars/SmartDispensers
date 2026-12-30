package com.acsmars.smartdispensers.auto;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AutoSchedulerTest {

    private static AutoScheduler<String> scheduler(int maxRuns) {
        return new AutoScheduler<>(20, 200, maxRuns, Long.MAX_VALUE, () -> 0L);
    }

    /** Ticks from..to (inclusive) and returns the ticks on which the key ran. */
    private static List<Long> runs(AutoScheduler<String> s, long from, long to, AutoScheduler.Result result) {
        List<Long> ticks = new ArrayList<>();
        for (long t = from; t <= to; t++) {
            long now = t;
            s.tick(now, k -> {
                ticks.add(now);
                return result;
            });
        }
        return ticks;
    }

    @Test
    void idleBacksOffToMax() {
        AutoScheduler<String> s = scheduler(64);
        s.add("a", 0);
        List<Long> ticks = runs(s, 0, 2000, AutoScheduler.Result.IDLE);
        // first run next tick, then 40, 80, 160, 200, 200... between runs
        assertEquals(List.of(1L, 41L, 121L, 281L, 481L, 681L, 881L), ticks.subList(0, 7));
        assertEquals(200, s.intervalOf("a"));
    }

    @Test
    void actingKeepsMinInterval() {
        AutoScheduler<String> s = scheduler(64);
        s.add("a", 0);
        List<Long> ticks = runs(s, 0, 100, AutoScheduler.Result.ACTED);
        assertEquals(List.of(1L, 21L, 41L, 61L, 81L), ticks);
    }

    @Test
    void wakeRunsNextTickAndResetsInterval() {
        AutoScheduler<String> s = scheduler(64);
        s.add("a", 0);
        runs(s, 0, 1000, AutoScheduler.Result.IDLE); // backed off to 200
        s.wake("a", 1000);
        List<Long> ticks = runs(s, 1001, 1001, AutoScheduler.Result.IDLE);
        assertEquals(List.of(1001L), ticks);
        assertEquals(40, s.intervalOf("a")); // idle after the wake: doubles from min again
    }

    @Test
    void wakeOfUnknownKeyDoesNothing() {
        AutoScheduler<String> s = scheduler(64);
        s.wake("nope", 5);
        assertTrue(s.isEmpty());
        assertTrue(runs(s, 0, 50, AutoScheduler.Result.ACTED).isEmpty());
    }

    @Test
    void removeResultForgetsTheKey() {
        AutoScheduler<String> s = scheduler(64);
        s.add("a", 0);
        assertEquals(List.of(1L), runs(s, 0, 500, AutoScheduler.Result.REMOVE));
        assertFalse(s.contains("a"));
    }

    @Test
    void addTwiceIsOneEntry() {
        AutoScheduler<String> s = scheduler(64);
        s.add("a", 0);
        s.add("a", 0);
        assertEquals(1, s.size());
        assertEquals(List.of(1L), runs(s, 0, 15, AutoScheduler.Result.ACTED));
    }

    @Test
    void capCarriesTheRestOverOldestFirst() {
        AutoScheduler<String> s = scheduler(2);
        for (String k : List.of("a", "b", "c", "d", "e")) s.add(k, 0);
        List<String> order = new ArrayList<>();
        for (long t = 1; t <= 3; t++) s.tick(t, k -> {
            order.add(k);
            return AutoScheduler.Result.ACTED;
        });
        assertEquals(List.of("a", "b", "c", "d", "e"), order);
        assertEquals(1, s.lastRuns());
    }

    @Test
    void budgetStopsAfterAtLeastOneRun() {
        AtomicLong clock = new AtomicLong();
        AutoScheduler<String> s = new AutoScheduler<>(20, 200, 64, 100, clock::get);
        for (String k : List.of("a", "b", "c")) s.add(k, 0);
        List<String> ran = new ArrayList<>();
        s.tick(1, k -> {
            ran.add(k);
            clock.addAndGet(1000); // each run blows the budget
            return AutoScheduler.Result.ACTED;
        });
        assertEquals(List.of("a"), ran);
        s.tick(2, k -> {
            ran.add(k);
            return AutoScheduler.Result.ACTED;
        });
        assertEquals(List.of("a", "b", "c"), ran);
    }

    @Test
    void removeWhileQueuedSkipsIt() {
        AutoScheduler<String> s = scheduler(64);
        s.add("a", 0);
        s.add("b", 0);
        s.remove("a");
        assertEquals(1, s.size());
        List<String> ran = new ArrayList<>();
        s.tick(1, k -> {
            ran.add(k);
            return AutoScheduler.Result.ACTED;
        });
        assertEquals(List.of("b"), ran);
    }
}
