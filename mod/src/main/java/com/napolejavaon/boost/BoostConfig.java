package com.napolejavaon.boost;

/**
 * Rustcraft Boost configuration. Author: NapoleonJavaON
 */
public final class BoostConfig {
    // Entity culling
    public static boolean cullEntities = true;
    public static int entityCullDistance = 48; // blocks; entities beyond are not rendered

    // Particles
    public static boolean limitParticles = true;
    public static int maxParticles = 4000;

    // Graphics / fog / clouds
    public static boolean forceFastGraphics = true;
    public static boolean disableClouds = true;
    public static boolean minimizeFog = true;

    // Dynamic render distance
    public static boolean dynamicRenderDistance = true;
    public static int minRenderDistance = 4;
    public static int maxRenderDistance = 12;
    public static int targetFps = 60;

    private BoostConfig() {}
}