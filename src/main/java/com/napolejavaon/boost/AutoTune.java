package com.napolejavaon.boost;

import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.FileReader;

/**
 * Auto-Tune: detects device capabilities (RAM, CPU cores, GPU renderer string)
 * and picks the best profile automatically. "Set and forget."
 * Author: NapoleonJavaON
 */
public final class AutoTune {

    public record Device(long ramMb, int cores, String gpu, String tier) {}

    private AutoTune() {}

    public static Device detect() {
        long ram = totalRamMb();
        int cores = Runtime.getRuntime().availableProcessors();
        String gpu = detectGpu();
        String tier = classify(ram, cores);
        return new Device(ram, cores, gpu, tier);
    }

    /** Apply the best profile for this device. */
    public static void apply() {
        Device d = detect();
        switch (d.tier()) {
            case "LOW" -> { TaskProfiles.apply(TaskProfiles.Task.SPEEDRUN); BoostConfig.aggressiveCulling = true; }
            case "MID" -> TaskProfiles.apply(TaskProfiles.Task.PVP);
            default -> TaskProfiles.apply(TaskProfiles.Task.STREAMER);
        }
        BoostConfigStore.save();
    }

    private static String classify(long ram, int cores) {
        // Android devices usually report total RAM; low-end ~2-3GB, mid ~4-6GB, high 8GB+.
        if (ram > 0 && ram < 3500) return "LOW";
        if (ram < 6000 || cores <= 4) return "MID";
        return "HIGH";
    }

    private static long totalRamMb() {
        try (BufferedReader r = new BufferedReader(new FileReader("/proc/meminfo"))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.startsWith("MemTotal:")) {
                    String kb = line.replaceAll("[^0-9]", "");
                    return Long.parseLong(kb) / 1024;
                }
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    private static String detectGpu() {
        // Best-effort without GL calls: check known renderer files / props.
        String[] props = { "ro.hardware", "ro.board.platform" };
        for (String p : props) {
            String v = System.getProperty(p);
            if (v != null && !v.isBlank()) return v;
        }
        return FabricLoader.getInstance().getEnvironmentType().name();
    }
}