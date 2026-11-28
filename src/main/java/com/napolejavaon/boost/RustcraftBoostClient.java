package com.napolejavaon.boost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Rustcraft Boost — client entrypoint and the "combine" that stacks every
 * performance tweak for a hard FPS boost.
 *
 * Works WITH Sodium/Lithium: when Sodium is present and "respectSodium" is on,
 * we do NOT touch the vanilla view distance (Sodium owns it) and skip the
 * dynamic render-distance controller. All toggles are reflected in the
 * in-game settings screen (default key: G).
 *
 * Author: NapoleonJavaON
 */
public class RustcraftBoostClient implements ClientModInitializer {

    private static int tickCounter = 0;
    private static KeyBinding openKey;
    private static KeyBinding benchKey;
    private static KeyBinding hudKey;
    private static boolean hudVisible = false;

    @Override
    public void onInitializeClient() {
        BoostConfigStore.load();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rustcraft_boost.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.rustcraft_boost"
        ));
        benchKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rustcraft_boost.benchmark",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "category.rustcraft_boost"
        ));
        hudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rustcraft_boost.hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.rustcraft_boost"
        ));

        // Per-frame sampling for the HUD + benchmark.
        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((ctx, tickCounter) ->
                BoostHud.render(ctx));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                client.setScreen(new BoostSettingsScreen(client.currentScreen));
            }
            while (benchKey.wasPressed()) {
                if (client.world != null && !Benchmark.running()) Benchmark.start();
            }
            while (hudKey.wasPressed()) {
                hudVisible = !hudVisible;
            }
            PerfSampler.tick();
            if (Benchmark.running()) Benchmark.tick(client);
            if (client.world == null) return;
            if (!BoostConfig.enabled) return;
            applyOptions(client.options);
            if (BoostConfig.adaptiveQuality) applyAdaptive(client);
            if (BoostConfig.dynamicRenderDistance && !sodiumOwnsDistance()) {
                tickCounter++;
                if (tickCounter % 40 == 0) adjustRenderDistance(client);
            }
        });
    }

    private boolean sodiumOwnsDistance() {
        return BoostConfig.respectSodium && BoostConfigStore.isSodiumLoaded();
    }

    private void applyOptions(GameOptions o) {
        if (BoostConfig.disableClouds) o.getCloudRenderMode().setValue(net.minecraft.client.option.CloudRenderMode.OFF);
        if (BoostConfig.disableEntityShadows) o.getEntityShadows().setValue(false);
        if (BoostConfig.minimizeBiomeBlend) o.getBiomeBlendRadius().setValue(0);
        if (BoostConfig.reduceEntityDistance && o.getEntityDistanceScaling().getValue() > 0.5) {
            o.getEntityDistanceScaling().setValue(0.5);
        }
        if (BoostConfig.lowMipmap && o.getMipmapLevels().getValue() > 0) {
            o.getMipmapLevels().setValue(0);
        }
        if (BoostConfig.reduceSimulationDistance && o.getSimulationDistance().getValue() > BoostConfig.simulationDistance) {
            o.getSimulationDistance().setValue(BoostConfig.simulationDistance);
        }
        if (BoostConfig.capMaxFps && o.getMaxFps().getValue() != BoostConfig.targetFps) {
            o.getMaxFps().setValue(BoostConfig.targetFps);
        }
        if (BoostConfig.disableVsync) o.getEnableVsync().setValue(false);
        if (BoostConfig.lowLatencyMode) {
            // Minimize input lag: no vsync, high fps cap, minimal mipmap.
            o.getEnableVsync().setValue(false);
            if (o.getMaxFps().getValue() < 120) o.getMaxFps().setValue(120);
        }
    }

    private void applyAdaptive(MinecraftClient client) {
        int fps = client.getCurrentFps();
        if (fps > 0 && fps < BoostConfig.adaptiveThreshold) {
            // Aggressive fallback: clamp render distance hard.
            int rd = client.options.getViewDistance().getValue();
            int hardMin = Math.max(2, BoostConfig.minRenderDistance - 1);
            if (rd > hardMin) client.options.getViewDistance().setValue(hardMin);
        }
    }

    private void adjustRenderDistance(MinecraftClient client) {
        int fps = client.getCurrentFps();
        int rd = client.options.getViewDistance().getValue();
        int next = rd;
        if (fps < BoostConfig.targetFps && rd > BoostConfig.minRenderDistance) {
            next = Math.max(BoostConfig.minRenderDistance, rd - 1);
        } else if (fps > BoostConfig.targetFps * 1.3 && rd < BoostConfig.maxRenderDistance) {
            next = Math.min(BoostConfig.maxRenderDistance, rd + 1);
        }
        if (next != rd) client.options.getViewDistance().setValue(next);
    }
}