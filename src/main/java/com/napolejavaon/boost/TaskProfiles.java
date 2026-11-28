package com.napolejavaon.boost;

/**
 * Task-oriented profiles: PvP, Streamer, Screenshots, Speedrun, Server.
 * Each sets a coherent bundle of options. Author: NapoleonJavaON
 */
public final class TaskProfiles {

    public enum Task { PVP, STREAMER, SCREENSHOTS, SPEEDRUN, SERVER }

    public static Task current = Task.PVP;

    private TaskProfiles() {}

    public static void apply(Task t) {
        current = t;
        // Common baseline: master on.
        BoostConfig.enabled = true;
        switch (t) {
            case PVP -> {
                // Min input lag, max FPS, minimal clutter.
                BoostConfig.cullEntities = true;
                BoostConfig.entityCullDistance = 48;
                BoostConfig.limitParticles = true;
                BoostConfig.maxParticles = 2000;
                BoostConfig.disableClouds = true;
                BoostConfig.disableEntityShadows = true;
                BoostConfig.minimizeBiomeBlend = true;
                BoostConfig.reduceEntityDistance = true;
                BoostConfig.lowMipmap = true;
                BoostConfig.reduceSimulationDistance = false;
                BoostConfig.capMaxFps = true;
                BoostConfig.targetFps = 120;
                BoostConfig.disableVsync = true;
                BoostConfig.disableWeatherRender = true;
                BoostConfig.dynamicRenderDistance = false;
                BoostConfig.adaptiveQuality = false;
                BoostConfig.aggressiveCulling = false;
            }
            case STREAMER -> {
                // Stable 60 with headroom, clean look.
                BoostConfig.cullEntities = true;
                BoostConfig.entityCullDistance = 64;
                BoostConfig.limitParticles = true;
                BoostConfig.maxParticles = 4000;
                BoostConfig.disableClouds = true;
                BoostConfig.disableEntityShadows = false;
                BoostConfig.minimizeBiomeBlend = true;
                BoostConfig.reduceEntityDistance = false;
                BoostConfig.lowMipmap = false;
                BoostConfig.reduceSimulationDistance = false;
                BoostConfig.capMaxFps = true;
                BoostConfig.targetFps = 60;
                BoostConfig.disableVsync = false;
                BoostConfig.disableWeatherRender = false;
                BoostConfig.dynamicRenderDistance = false;
                BoostConfig.adaptiveQuality = true;
                BoostConfig.aggressiveCulling = false;
            }
            case SCREENSHOTS -> {
                // Max quality: culling off, full detail.
                BoostConfig.cullEntities = false;
                BoostConfig.limitParticles = false;
                BoostConfig.disableClouds = false;
                BoostConfig.disableEntityShadows = false;
                BoostConfig.minimizeBiomeBlend = false;
                BoostConfig.reduceEntityDistance = false;
                BoostConfig.lowMipmap = false;
                BoostConfig.reduceSimulationDistance = false;
                BoostConfig.capMaxFps = false;
                BoostConfig.disableVsync = false;
                BoostConfig.disableWeatherRender = false;
                BoostConfig.dynamicRenderDistance = false;
                BoostConfig.adaptiveQuality = false;
                BoostConfig.aggressiveCulling = false;
            }
            case SPEEDRUN -> {
                // Low latency, high FPS, reduced clutter.
                BoostConfig.cullEntities = true;
                BoostConfig.entityCullDistance = 40;
                BoostConfig.limitParticles = true;
                BoostConfig.maxParticles = 1500;
                BoostConfig.disableClouds = true;
                BoostConfig.disableEntityShadows = true;
                BoostConfig.minimizeBiomeBlend = true;
                BoostConfig.reduceEntityDistance = true;
                BoostConfig.lowMipmap = true;
                BoostConfig.reduceSimulationDistance = true;
                BoostConfig.simulationDistance = 5;
                BoostConfig.capMaxFps = true;
                BoostConfig.targetFps = 120;
                BoostConfig.disableVsync = true;
                BoostConfig.disableWeatherRender = true;
                BoostConfig.dynamicRenderDistance = true;
                BoostConfig.minRenderDistance = 4;
                BoostConfig.maxRenderDistance = 8;
                BoostConfig.adaptiveQuality = true;
                BoostConfig.aggressiveCulling = true;
            }
            case SERVER -> {
                // Min RAM/CPU, stable TPS.
                BoostConfig.cullEntities = true;
                BoostConfig.entityCullDistance = 48;
                BoostConfig.limitParticles = true;
                BoostConfig.maxParticles = 2000;
                BoostConfig.disableClouds = true;
                BoostConfig.disableEntityShadows = true;
                BoostConfig.minimizeBiomeBlend = true;
                BoostConfig.reduceEntityDistance = false;
                BoostConfig.lowMipmap = true;
                BoostConfig.reduceSimulationDistance = true;
                BoostConfig.simulationDistance = 5;
                BoostConfig.capMaxFps = true;
                BoostConfig.targetFps = 60;
                BoostConfig.disableVsync = false;
                BoostConfig.disableWeatherRender = true;
                BoostConfig.dynamicRenderDistance = true;
                BoostConfig.minRenderDistance = 4;
                BoostConfig.maxRenderDistance = 8;
                BoostConfig.adaptiveQuality = true;
                BoostConfig.aggressiveCulling = false;
            }
        }
        BoostConfigStore.save();
    }
}