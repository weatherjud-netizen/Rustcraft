package com.napolejavaon.boost;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Real-time performance sampler: FPS, frame time (ms), 1% low.
 * Author: NapoleonJavaON
 */
public final class PerfSampler {

    private static final Deque<Long> frameTimes = new ArrayDeque<>();
    private static final int WINDOW = 120; // ~2 sec at 60fps
    private static long lastNanos = 0L;

    private static int fps = 0;
    private static double frameMs = 0.0;
    private static double onePercentLow = 0.0;

    private PerfSampler() {}

    /** Call once per frame. */
    public static void tick() {
        long now = System.nanoTime();
        if (lastNanos != 0L) {
            long dt = now - lastNanos;
            if (dt > 0) {
                frameTimes.addLast(dt);
                if (frameTimes.size() > WINDOW) frameTimes.removeFirst();
            }
        }
        lastNanos = now;
        recompute();
    }

    private static void recompute() {
        if (frameTimes.isEmpty()) return;
        long sum = 0;
        for (long t : frameTimes) sum += t;
        double avgMs = (sum / (double) frameTimes.size()) / 1_000_000.0;
        frameMs = avgMs;
        fps = avgMs > 0 ? (int) Math.round(1000.0 / avgMs) : 0;

        // 1% low: average of the slowest 1% frames.
        long[] arr = frameTimes.stream().mapToLong(Long::longValue).sorted().toArray();
        int n = Math.max(1, arr.length / 100);
        long slowSum = 0;
        for (int i = arr.length - n; i < arr.length; i++) slowSum += arr[i];
        double slowMs = (slowSum / (double) n) / 1_000_000.0;
        onePercentLow = slowMs > 0 ? 1000.0 / slowMs : 0;
    }

    public static int fps() { return fps; }
    public static double frameMs() { return frameMs; }
    public static double onePercentLow() { return onePercentLow; }

    /** Copy of recent frame times (ms), oldest→newest, for graphing. */
    public static float[] history() {
        float[] out = new float[frameTimes.size()];
        int i = 0;
        for (long t : frameTimes) out[i++] = (float) (t / 1_000_000.0);
        return out;
    }

    public static void reset() {
        frameTimes.clear();
        lastNanos = 0L;
        fps = 0; frameMs = 0; onePercentLow = 0;
    }
}