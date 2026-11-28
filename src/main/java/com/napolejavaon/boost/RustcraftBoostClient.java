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
 * Fixes applied:
 *  - FPS sampled PER FRAME (HudRenderCallback), not per tick.
 *  - Options applied ONCE and RESTORED when disabled / during benchmark OFF.
 *  - H toggles the HUD; G opens settings; B runs benchmark.
 *  - No hidden 60 FPS cap by default.
 *
 * Author: NapoleonJavaON
 */
public class RustcraftBoostClient implements ClientModInitializer {

    private static int tickCounter = 0;
    private static KeyBinding openKey;
    private static KeyBinding benchKey;
    private static KeyBinding hudKey;
    private static boolean hudVisible = false;
    private static boolean optionsApplied = false;

    @Override
    public void onInitializeClient() {
        BoostConfigStore.load();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rustcraft_boost.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.rustcraft_boost"));
        benchKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rustcraft_boost.benchmark", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "category.rustcraft_boost"));
        hudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rustcraft_boost.hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.rustcraft_boost"));

        // Per-FRAME sampling (correct FPS) + HUD render.
        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((ctx, tc) -> {
            PerfSampler.tick();
            if (hudVisible) BoostHud.render(ctx);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) client.setScreen(new BoostSettingsScreen(client.currentScreen));
            while (benchKey.wasPressed()) {
                if (client.world != null && !Benchmark.running()) Benchmark.start();
            }
            while (hudKey.wasPressed()) hudVisible = !hudVisible;

            if (Benchmark.running()) Benchmark.tick(client);

            if (client.world == null) return;

            // Apply once when turning on; restore when turning off.
            if (BoostConfig.enabled) {
                if (!optionsApplied) {
                    OptionsSnapshot.capture(client.options);
                    applyOptions(client.options);
                    optionsApplied = true;
                }
                if (BoostConfig.adaptiveQuality) applyAdaptive(client);
                if (BoostConfig.dynamicRenderDistance && !sodiumOwnsDistance()) {
                    tickCounter++;
                    if (tickCounter % 40 == 0) adjustRenderDistance(client);
                }
            } else if (optionsApplied) {
                OptionsSnapshot.restore(client.options);
                optionsApplied = false;
            }
        });
    }

    private boolean sodiumOwnsDistance() {
        return BoostConfig.respectSodium && BoostConfigStore.isSodiumLoaded();
    }

    private static void applyOptions(GameOptions o) {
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
        // Only cap when explicitly enabled AND targetFps is a real cap (not the old 60 default trap).
        if (BoostConfig.capMaxFps && BoostConfig.targetFps >= 30 && o.getMaxFps().getValue() != BoostConfig.targetFps) {
            o.getMaxFps().setValue(BoostConfig.targetFps);
        }
        if (BoostConfig.disableVsync) o.getEnableVsync().setValue(false);
        if (BoostConfig.lowLatencyMode) {
            o.getEnableVsync().setValue(false);
            if (o.getMaxFps().getValue() < 120) o.getMaxFps().setValue(120);
        }
    }

    private void applyAdaptive(MinecraftClient client) {
        int fps = PerfSampler.fps();
        if (fps > 0 && fps < BoostConfig.adaptiveThreshold) {
            int rd = client.options.getViewDistance().getValue();
            int hardMin = Math.max(2, BoostConfig.minRenderDistance - 1);
            if (rd > hardMin) client.options.getViewDistance().setValue(hardMin);
        }
    }

    private void adjustRenderDistance(MinecraftClient client) {
        int fps = PerfSampler.fps();
        int rd = client.options.getViewDistance().getValue();
        int next = rd;
        if (fps < BoostConfig.targetFps && rd > BoostConfig.minRenderDistance) {
            next = Math.max(BoostConfig.minRenderDistance, rd - 1);
        } else if (fps > BoostConfig.targetFps * 1.3 && rd < BoostConfig.maxRenderDistance) {
            next = Math.min(BoostConfig.maxRenderDistance, rd + 1);
        }
        if (next != rd) client.options.getViewDistance().setValue(next);
    }

    /** Force-capture current options as baseline and apply boost now. */
    public static void applyNow(MinecraftClient client) {
        OptionsSnapshot.restore(client.options);
        OptionsSnapshot.capture(client.options);
        applyOptions(client.options);
        optionsApplied = true;
    }

    /** Restore the user's original options (used by benchmark OFF phase). */
    public static void restoreNow(MinecraftClient client) {
        OptionsSnapshot.restore(client.options);
        optionsApplied = false;
    }
}