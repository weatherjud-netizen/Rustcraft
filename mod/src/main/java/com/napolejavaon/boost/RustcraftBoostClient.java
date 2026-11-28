package com.napolejavaon.boost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;

/**
 * Rustcraft Boost — client entrypoint and the "combine" that stacks every
 * performance tweak for a hard FPS boost on Android.
 *
 * Designed to NOT conflict with Sodium / Lithium: it only flips vanilla
 * GameOptions and uses culling/particle mixins that other mods don't touch.
 *
 * Author: NapoleonJavaON
 */
public class RustcraftBoostClient implements ClientModInitializer {

    private static int tickCounter = 0;
    private static int currentDistance = 8;

    @Override
    public void onInitializeClient() {
        // Apply static option tweaks once the client is ready.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null) return;
            applyOptions(client.options);
            if (BoostConfig.dynamicRenderDistance) {
                tickCounter++;
                if (tickCounter % 40 == 0) adjustRenderDistance(client);
            }
        });
    }

    private void applyOptions(GameOptions o) {
        if (BoostConfig.forceFastGraphics && o.getGraphics().getValue() != GraphicsMode.FAST) {
            o.getGraphics().setValue(GraphicsMode.FAST);
        }
        if (BoostConfig.disableClouds) o.getCloudRenderMode().setValue(net.minecraft.client.option.CloudRenderMode.OFF);
        // Reduce entity shadow + biome blend for extra headroom (safe vanilla options).
        o.getEntityShadows().setValue(false);
        o.getBiomeBlendRadius().setValue(0);
        if (BoostConfig.minimizeFog) o.getFogStart().setValue(0); // fog starts immediately -> less overdraw
    }

    private void adjustRenderDistance(MinecraftClient client) {
        int fps = client.getCurrentFps();
        int rd = client.options.getViewDistance().getValue();
        if (fps < BoostConfig.targetFps && rd > BoostConfig.minRenderDistance) {
            currentDistance = Math.max(BoostConfig.minRenderDistance, rd - 1);
        } else if (fps > BoostConfig.targetFps * 1.3 && rd < BoostConfig.maxRenderDistance) {
            currentDistance = Math.min(BoostConfig.maxRenderDistance, rd + 1);
        } else {
            return;
        }
        client.options.getViewDistance().setValue(currentDistance);
    }
}