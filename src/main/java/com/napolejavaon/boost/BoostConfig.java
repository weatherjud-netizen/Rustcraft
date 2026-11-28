package com.napolejavaon.boost;

/**
 * Rustcraft Boost configuration (persisted by BoostConfigStore).
 * Author: NapoleonJavaON
 */
public final class BoostConfig {
    // Master switch
    public static boolean enabled = true;

    // 1. Entity culling
    public static boolean cullEntities = true;
    public static int entityCullDistance = 48;

    // 2. Particle reduction (mixin)
    public static boolean limitParticles = true;
    public static int maxParticles = 4000;

    // 3. Clouds off
    public static boolean disableClouds = true;

    // 4. Entity shadows off
    public static boolean disableEntityShadows = true;

    // 5. Biome blend = 0
    public static boolean minimizeBiomeBlend = true;

    // 6. Entity distance scaling
    public static boolean reduceEntityDistance = true;

    // 7. Mipmap off
    public static boolean lowMipmap = true;

    // 8. Simulation distance low
    public static boolean reduceSimulationDistance = true;
    public static int simulationDistance = 5;

    // 9. Max FPS = target (cap runaway load) - OFF by default (no hidden 60 cap)
    public static boolean capMaxFps = false;

    // 10. View bobbing off
    public static boolean disableViewBobbing = true;

    // 11. VSync off (lower latency, less GPU wait)
    public static boolean disableVsync = true;

    // 12. Weather render off (mixin)
    public static boolean disableWeatherRender = true;

    // 13. Dynamic render distance
    public static boolean dynamicRenderDistance = true;
    public static int minRenderDistance = 4;
    public static int maxRenderDistance = 12;
    public static int targetFps = 60;

    // 16. Adaptive quality: auto-drop heavy toggles when FPS is very low
    public static boolean adaptiveQuality = true;
    public static int adaptiveThreshold = 25; // if FPS below this, go aggressive

    // 17. Cull tiny/distant entities more aggressively (item frames, etc.)
    public static boolean aggressiveCulling = false;

    // Sodium integration
    public static boolean respectSodium = true;

    // 21. Low-latency mode (PvP): vsync off + max fps uncapped-ish + minimal buffering
    public static boolean lowLatencyMode = false;

    // 22. HUD theme: 0=green, 1=cyan, 2=orange
    public static int hudTheme = 0;

    private BoostConfig() {}
}