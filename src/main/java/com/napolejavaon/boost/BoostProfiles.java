package com.napolejavaon.boost;

/**
 * One-tap performance profiles. Author: NapoleonJavaON
 */
public final class BoostProfiles {

    public enum Profile { EXTREME, BALANCED, CUSTOM }

    public static Profile current = Profile.CUSTOM;

    private BoostProfiles() {}

    public static void apply(Profile p) {
        current = p;
        switch (p) {
            case EXTREME -> {
                BoostConfig.enabled = true;
                BoostConfig.cullEntities = true;
                BoostConfig.entityCullDistance = 32;
                BoostConfig.limitParticles = true;
                BoostConfig.maxParticles = 1500;
                BoostConfig.disableClouds = true;
                BoostConfig.disableEntityShadows = true;
                BoostConfig.minimizeBiomeBlend = true;
                BoostConfig.lowMipmap = true;
                BoostConfig.reduceEntityDistance = true;
                BoostConfig.reduceSimulationDistance = true;
                BoostConfig.simulationDistance = 3;
                BoostConfig.capMaxFps = true;
                BoostConfig.disableViewBobbing = true;
                BoostConfig.disableVsync = true;
                BoostConfig.disableWeatherRender = true;
                BoostConfig.adaptiveQuality = true;
                BoostConfig.aggressiveCulling = true;
                BoostConfig.dynamicRenderDistance = true;
                BoostConfig.minRenderDistance = 3;
                BoostConfig.maxRenderDistance = 8;
                BoostConfig.targetFps = 60;
            }
            case BALANCED -> {
                BoostConfig.enabled = true;
                BoostConfig.cullEntities = true;
                BoostConfig.entityCullDistance = 64;
                BoostConfig.limitParticles = true;
                BoostConfig.maxParticles = 4000;
                BoostConfig.disableClouds = true;
                BoostConfig.disableEntityShadows = true;
                BoostConfig.minimizeBiomeBlend = true;
                BoostConfig.lowMipmap = false;
                BoostConfig.reduceEntityDistance = false;
                BoostConfig.reduceSimulationDistance = false;
                BoostConfig.simulationDistance = 8;
                BoostConfig.capMaxFps = true;
                BoostConfig.disableViewBobbing = false;
                BoostConfig.disableVsync = false;
                BoostConfig.disableWeatherRender = true;
                BoostConfig.adaptiveQuality = false;
                BoostConfig.aggressiveCulling = false;
                BoostConfig.dynamicRenderDistance = true;
                BoostConfig.minRenderDistance = 6;
                BoostConfig.maxRenderDistance = 16;
                BoostConfig.targetFps = 60;
            }
            case CUSTOM -> { /* keep user values */ }
        }
        BoostConfigStore.save();
    }
}