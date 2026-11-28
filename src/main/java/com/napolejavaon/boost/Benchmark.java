package com.napolejavaon.boost;

import net.minecraft.client.MinecraftClient;

/**
 * In-game benchmark: measures average FPS over a duration with the current
 * settings, then (optionally) with the master switch OFF, and reports the
 * difference. Real numbers, computed live. Author: NapoleonJavaON
 */
public final class Benchmark {

    public enum State { IDLE, WARMUP, MEASURE_ON, MEASURE_OFF, DONE }

    public static final class Result {
        public double fpsOn;
        public double fpsOff;
        public double gainPercent;
        public double lowOn;
        public long durationMs;
        public int score;
    }

    private static State state = State.IDLE;
    private static int ticks = 0;
    private static final int WARMUP_TICKS = 60;   // ~1s
    private static final int MEASURE_TICKS = 300;  // ~5s
    private static double sumOn = 0; private static int nOn = 0;
    private static double sumOff = 0; private static int nOff = 0;
    private static double lowOn = 0;
    private static long startMs = 0;
    private static Result last = null;
    private static boolean restoreAfter = true;

    private Benchmark() {}

    public static boolean running() { return state != State.IDLE && state != State.DONE; }
    public static Result last() { return last; }

    public static void start() {
        state = State.WARMUP;
        ticks = 0; sumOn = sumOff = 0; nOn = nOff = 0; lowOn = 0;
        startMs = System.currentTimeMillis();
        // Ensure boost options are applied for the ON phase.
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && BoostConfig.enabled) RustcraftBoostClient.applyNow(mc);
        PerfSampler.reset();
    }

    /** Call each client tick. */
    public static void tick(MinecraftClient client) {
        if (state == State.IDLE || state == State.DONE) return;
        ticks++;
        int fps = PerfSampler.fps();
        switch (state) {
            case WARMUP -> {
                if (ticks >= WARMUP_TICKS) { state = State.MEASURE_ON; ticks = 0; }
            }
            case MEASURE_ON -> {
                if (fps > 0) { sumOn += fps; nOn++; lowOn += PerfSampler.onePercentLow(); }
                if (ticks >= MEASURE_TICKS) {
                    // Switch to WITHOUT boost: restore original options.
                    restoreAfter = BoostConfig.enabled;
                    BoostConfig.enabled = false;
                    RustcraftBoostClient.restoreNow(client);
                    PerfSampler.reset();
                    state = State.MEASURE_OFF; ticks = 0;
                }
            }
            case MEASURE_OFF -> {
                if (fps > 0) { sumOff += fps; nOff++; }
                if (ticks >= MEASURE_TICKS) {
                    BoostConfig.enabled = restoreAfter;
                    if (restoreAfter) RustcraftBoostClient.applyNow(client);
                    Result r = new Result();
                    r.fpsOn = nOn > 0 ? sumOn / nOn : 0;
                    r.fpsOff = nOff > 0 ? sumOff / nOff : 0;
                    r.lowOn = nOn > 0 ? lowOn / nOn : 0;
                    r.gainPercent = r.fpsOff > 0 ? (r.fpsOn - r.fpsOff) / r.fpsOff * 100.0 : 0;
                    r.durationMs = System.currentTimeMillis() - startMs;
                    // Score: weighted FPS + 1% low + gain. Higher = better.
                    r.score = (int) Math.round(r.fpsOn * 10 + r.lowOn * 5 + Math.max(0, r.gainPercent) * 20);
                    last = r;
                    state = State.DONE;
                }
            }
            default -> {}
        }
    }

    public static String progress() {
        return switch (state) {
            case WARMUP -> "Warmup…";
            case MEASURE_ON -> "Measuring WITH boost… " + (ticks * 100 / MEASURE_TICKS) + "%";
            case MEASURE_OFF -> "Measuring WITHOUT boost… " + (ticks * 100 / MEASURE_TICKS) + "%";
            case DONE -> "Done";
            default -> "";
        };
    }

    /** Shareable one-line result for the benchmark league. */
    public static String shareLine() {
        Result r = last;
        if (r == null) return "Rustcraft Boost: run a benchmark first (key B).";
        return "Rustcraft Boost — Score " + r.score
                + " | FPS ON " + String.format("%.0f", r.fpsOn)
                + " OFF " + String.format("%.0f", r.fpsOff)
                + " (+" + String.format("%.0f", r.gainPercent) + "%)"
                + " | 1% low " + String.format("%.0f", r.lowOn)
                + " | by NapoleonJavaON";
    }
}