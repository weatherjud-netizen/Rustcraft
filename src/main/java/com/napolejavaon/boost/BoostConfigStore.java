package com.napolejavaon.boost;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tiny JSON config persistence + mod detection.
 * Author: NapoleonJavaON
 */
public final class BoostConfigStore {
    private static final Gson GSON = new Gson();
    private static final Path PATH =
            FabricLoader.getInstance().getConfigDir().resolve("rustcraft_boost.json");

    private BoostConfigStore() {}

    public static boolean isSodiumLoaded() {
        return FabricLoader.getInstance().isModLoaded("sodium");
    }

    public static boolean isLithiumLoaded() {
        return FabricLoader.getInstance().isModLoaded("lithium");
    }

    public static void load() {
        try {
            if (!Files.exists(PATH)) return;
            JsonObject o = GSON.fromJson(Files.readString(PATH), JsonObject.class);
            if (o == null) return;
            readFrom(o);
        } catch (Exception ignored) {
        }
    }

    private static void readFrom(JsonObject o) {
        BoostConfig.enabled = getBool(o, "enabled", BoostConfig.enabled);
        BoostConfig.cullEntities = getBool(o, "cullEntities", BoostConfig.cullEntities);
        BoostConfig.entityCullDistance = getInt(o, "entityCullDistance", BoostConfig.entityCullDistance);
        BoostConfig.limitParticles = getBool(o, "limitParticles", BoostConfig.limitParticles);
        BoostConfig.maxParticles = getInt(o, "maxParticles", BoostConfig.maxParticles);
        BoostConfig.disableClouds = getBool(o, "disableClouds", BoostConfig.disableClouds);
        BoostConfig.disableEntityShadows = getBool(o, "disableEntityShadows", BoostConfig.disableEntityShadows);
        BoostConfig.minimizeBiomeBlend = getBool(o, "minimizeBiomeBlend", BoostConfig.minimizeBiomeBlend);
        BoostConfig.lowMipmap = getBool(o, "lowMipmap", BoostConfig.lowMipmap);
        BoostConfig.reduceEntityDistance = getBool(o, "reduceEntityDistance", BoostConfig.reduceEntityDistance);
        BoostConfig.reduceSimulationDistance = getBool(o, "reduceSimulationDistance", BoostConfig.reduceSimulationDistance);
        BoostConfig.simulationDistance = getInt(o, "simulationDistance", BoostConfig.simulationDistance);
        BoostConfig.capMaxFps = getBool(o, "capMaxFps", BoostConfig.capMaxFps);
        BoostConfig.disableVsync = getBool(o, "disableVsync", BoostConfig.disableVsync);
        BoostConfig.disableWeatherRender = getBool(o, "disableWeatherRender", BoostConfig.disableWeatherRender);
        BoostConfig.adaptiveQuality = getBool(o, "adaptiveQuality", BoostConfig.adaptiveQuality);
        BoostConfig.adaptiveThreshold = getInt(o, "adaptiveThreshold", BoostConfig.adaptiveThreshold);
        BoostConfig.aggressiveCulling = getBool(o, "aggressiveCulling", BoostConfig.aggressiveCulling);
        BoostConfig.dynamicRenderDistance = getBool(o, "dynamicRenderDistance", BoostConfig.dynamicRenderDistance);
        BoostConfig.minRenderDistance = getInt(o, "minRenderDistance", BoostConfig.minRenderDistance);
        BoostConfig.maxRenderDistance = getInt(o, "maxRenderDistance", BoostConfig.maxRenderDistance);
        BoostConfig.targetFps = getInt(o, "targetFps", BoostConfig.targetFps);
        BoostConfig.respectSodium = getBool(o, "respectSodium", BoostConfig.respectSodium);
        BoostConfig.lowLatencyMode = getBool(o, "lowLatencyMode", BoostConfig.lowLatencyMode);
        BoostConfig.hudTheme = getInt(o, "hudTheme", BoostConfig.hudTheme);
    }

    public static void save() {
        JsonObject o = new JsonObject();
        writeTo(o);
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(o));
        } catch (IOException ignored) {
        }
    }

    private static void writeTo(JsonObject o) {
        o.addProperty("enabled", BoostConfig.enabled);
        o.addProperty("cullEntities", BoostConfig.cullEntities);
        o.addProperty("entityCullDistance", BoostConfig.entityCullDistance);
        o.addProperty("limitParticles", BoostConfig.limitParticles);
        o.addProperty("maxParticles", BoostConfig.maxParticles);
        o.addProperty("disableClouds", BoostConfig.disableClouds);
        o.addProperty("disableEntityShadows", BoostConfig.disableEntityShadows);
        o.addProperty("minimizeBiomeBlend", BoostConfig.minimizeBiomeBlend);
        o.addProperty("lowMipmap", BoostConfig.lowMipmap);
        o.addProperty("reduceEntityDistance", BoostConfig.reduceEntityDistance);
        o.addProperty("reduceSimulationDistance", BoostConfig.reduceSimulationDistance);
        o.addProperty("simulationDistance", BoostConfig.simulationDistance);
        o.addProperty("capMaxFps", BoostConfig.capMaxFps);
        o.addProperty("disableVsync", BoostConfig.disableVsync);
        o.addProperty("disableWeatherRender", BoostConfig.disableWeatherRender);
        o.addProperty("adaptiveQuality", BoostConfig.adaptiveQuality);
        o.addProperty("adaptiveThreshold", BoostConfig.adaptiveThreshold);
        o.addProperty("aggressiveCulling", BoostConfig.aggressiveCulling);
        o.addProperty("dynamicRenderDistance", BoostConfig.dynamicRenderDistance);
        o.addProperty("minRenderDistance", BoostConfig.minRenderDistance);
        o.addProperty("maxRenderDistance", BoostConfig.maxRenderDistance);
        o.addProperty("targetFps", BoostConfig.targetFps);
        o.addProperty("respectSodium", BoostConfig.respectSodium);
        o.addProperty("lowLatencyMode", BoostConfig.lowLatencyMode);
        o.addProperty("hudTheme", BoostConfig.hudTheme);
    }

    private static boolean getBool(JsonObject o, String k, boolean def) {
        return o.has(k) ? o.get(k).getAsBoolean() : def;
    }

    private static int getInt(JsonObject o, String k, int def) {
        return o.has(k) ? o.get(k).getAsInt() : def;
    }

    /** Export current config as a shareable single-line string. */
    public static String export() {
        JsonObject o = new JsonObject();
        writeTo(o);
        return "RCB1:" + GSON.toJson(o);
    }

    /** Import a config string produced by export(). Returns true on success. */
    public static boolean importString(String s) {
        try {
            if (s == null || !s.startsWith("RCB1:")) return false;
            JsonObject o = GSON.fromJson(s.substring(5), JsonObject.class);
            if (o == null) return false;
            readFrom(o);
            save();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}