package com.napolejavaon.boost;

/**
 * Rustcraft Boost configuration (in-memory, persisted by BoostConfigStore).
 * Author: NapoleonJavaON
 */
public final class BoostConfig {
    // Master switch
    public static boolean enabled = true;

    // Entity culling
    public static boolean cullEntities = true;
    public static int entityCullDistance = 48; // blocks

    // Particles
    public static boolean limitParticles = true;
    public static int maxParticles = 4000; // lower = more aggressive

    // Graphics / environment
    public static boolean disableClouds = true;
    public static boolean disableEntityShadows = true;
    public static boolean minimizeBiomeBlend = true;
    public static boolean minimalParticles = true;
    public static boolean lowMipmap = true;
    public static boolean reduceEntityDistance = true;

    // Dynamic render distance
    public static boolean dynamicRenderDistance = true;
    public static int minRenderDistance = 4;
    public static int maxRenderDistance = 12;
    public static int targetFps = 60;

    // Sodium integration: when Sodium is present, we avoid touching the
    // vanilla view-distance (Sodium owns it) and reflect that in the UI.
    public static boolean respectSodium = true;

    private BoostConfig() {}
}