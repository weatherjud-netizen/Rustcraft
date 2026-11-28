package com.napolejavaon.boost;

import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.CloudRenderMode;

/**
 * Snapshots the vanilla option values we touch, so we can apply our tweaks
 * once and RESTORE the user's originals when the master switch is off.
 * This makes the benchmark fair and keeps manual changes possible.
 * Author: NapoleonJavaON
 */
public final class OptionsSnapshot {

    private static boolean captured = false;
    private static CloudRenderMode clouds;
    private static boolean entityShadows;
    private static int biomeBlend;
    private static double entityDistance;
    private static int mipmap;
    private static int simulation;
    private static int maxFps;
    private static boolean vsync;

    private OptionsSnapshot() {}

    public static void capture(GameOptions o) {
        if (captured) return;
        clouds = o.getCloudRenderMode().getValue();
        entityShadows = o.getEntityShadows().getValue();
        biomeBlend = o.getBiomeBlendRadius().getValue();
        entityDistance = o.getEntityDistanceScaling().getValue();
        mipmap = o.getMipmapLevels().getValue();
        simulation = o.getSimulationDistance().getValue();
        maxFps = o.getMaxFps().getValue();
        vsync = o.getEnableVsync().getValue();
        captured = true;
    }

    public static void restore(GameOptions o) {
        if (!captured) return;
        o.getCloudRenderMode().setValue(clouds);
        o.getEntityShadows().setValue(entityShadows);
        o.getBiomeBlendRadius().setValue(biomeBlend);
        o.getEntityDistanceScaling().setValue(entityDistance);
        o.getMipmapLevels().setValue(mipmap);
        o.getSimulationDistance().setValue(simulation);
        o.getMaxFps().setValue(maxFps);
        o.getEnableVsync().setValue(vsync);
    }

    public static boolean captured() { return captured; }
    public static void invalidate() { captured = false; }
}