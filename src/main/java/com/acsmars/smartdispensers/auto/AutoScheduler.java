package com.acsmars.smartdispensers.auto;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.function.LongSupplier;

/**
 * When each Automatic Dispenser runs. Every dispenser has its own interval in [{@code min}, {@code max}]
 * ticks: a run that did something drops it back to {@code min} (so a harvest is followed by a replant
 * soon after), an idle run doubles it, so a dispenser with nothing to do costs one check every
 * {@code max} ticks. {@link #wake} makes one run on the next tick (a crop in front ripened, items
 * arrived).
 * <p>
 * Per tick, due dispensers run oldest-due first until {@code maxRuns} have run or {@code budgetNanos}
 * of main-thread time is used; the rest stay due and go first next tick, so none starves. At least one
 * runs per tick when any is due. Pure (no Bukkit); main thread only.
 */
public final class AutoScheduler<K> {

    public enum Result {
        /** Did something: run again after {@code min} ticks. */
        ACTED,
        /** Nothing to do: back off. */
        IDLE,
        /** No longer an Automatic Dispenser (broken, unloaded): forget it. */
        REMOVE
    }

    @FunctionalInterface
    public interface Runner<K> {
        Result run(K key);
    }

    private static final class Entry<K> {
        final K key;
        final long seq;
        final long due;
        final int interval;
        boolean stale;

        Entry(K key, long seq, long due, int interval) {
            this.key = key;
            this.seq = seq;
            this.due = due;
            this.interval = interval;
        }
    }

    private final int min;
    private final int max;
    private final int maxRuns;
    private final long budgetNanos;
    private final LongSupplier nanoClock;
    private final PriorityQueue<Entry<K>> queue = new PriorityQueue<>((a, b) -> a.due != b.due
            ? Long.compare(a.due, b.due) : Long.compare(a.seq, b.seq));
    private final Map<K, Entry<K>> live = new HashMap<>();
    private long seq;
    private long runsTotal;
    private int lastRuns;

    public AutoScheduler(int minInterval, int maxInterval, int maxRunsPerTick, long budgetNanos, LongSupplier nanoClock) {
        if (minInterval < 1 || maxInterval < minInterval) throw new IllegalArgumentException("bad interval range");
        this.min = minInterval;
        this.max = maxInterval;
        this.maxRuns = Math.max(1, maxRunsPerTick);
        this.budgetNanos = budgetNanos;
        this.nanoClock = nanoClock;
    }

    /** Adds a dispenser (no-op if known); it first runs on the next tick. */
    public void add(K key, long now) {
        if (live.containsKey(key)) return;
        schedule(key, now + 1, min);
    }

    /** Runs a known dispenser on the next tick, with its interval reset to {@code min}. */
    public void wake(K key, long now) {
        Entry<K> e = live.get(key);
        if (e == null || e.due <= now + 1) return;
        e.stale = true;
        schedule(key, now + 1, min);
    }

    public void remove(K key) {
        Entry<K> e = live.remove(key);
        if (e != null) e.stale = true;
    }

    public boolean contains(K key) {
        return live.containsKey(key);
    }

    public int size() {
        return live.size();
    }

    public boolean isEmpty() {
        return live.isEmpty();
    }

    public long runsTotal() {
        return runsTotal;
    }

    public int lastRuns() {
        return lastRuns;
    }

    /** How many dispensers currently have each interval (status). */
    public java.util.SortedMap<Integer, Integer> intervalCounts() {
        java.util.SortedMap<Integer, Integer> counts = new java.util.TreeMap<>();
        for (Entry<K> e : live.values()) counts.merge(e.interval, 1, Integer::sum);
        return counts;
    }

    /** The current interval of a dispenser, or -1 (tests, status). */
    public int intervalOf(K key) {
        Entry<K> e = live.get(key);
        return e == null ? -1 : e.interval;
    }

    public void tick(long now, Runner<K> runner) {
        long start = nanoClock.getAsLong();
        int runs = 0;
        while (!queue.isEmpty()) {
            Entry<K> e = queue.peek();
            if (e.stale) {
                queue.poll();
                continue;
            }
            if (e.due > now) break;
            if (runs >= maxRuns || (runs > 0 && nanoClock.getAsLong() - start >= budgetNanos)) break;
            queue.poll();
            runs++;
            Result r = runner.run(e.key);
            if (live.get(e.key) != e) continue; // woken or removed while running
            switch (r) {
                case ACTED -> schedule(e.key, now + min, min);
                case IDLE -> {
                    int next = (int) Math.min(max, (long) e.interval * 2);
                    schedule(e.key, now + next, next);
                }
                case REMOVE -> live.remove(e.key);
            }
        }
        lastRuns = runs;
        runsTotal += runs;
    }

    private void schedule(K key, long due, int interval) {
        Entry<K> e = new Entry<>(key, seq++, due, interval);
        live.put(key, e);
        queue.add(e);
    }
}
