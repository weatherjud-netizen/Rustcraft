package com.napolejavaon.boost;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * In-game settings for Rustcraft Boost. Open with G.
 * Fixes: toggles read LIVE value, scroll rebuilds, rows never overlap the
 * bottom buttons (content is clipped + scrollable). Author: NapoleonJavaON
 */
public class BoostSettingsScreen extends Screen {

    private final Screen parent;
    private int scroll = 0;
    private static final int ROW = 24;
    private static final int TOP = 84;     // content start (below header+profiles)
    private static final int BOTTOM_PAD = 84; // space reserved for bottom buttons

    private TextFieldWidget cullDist, maxParticles, targetFps;

    public BoostSettingsScreen(Screen parent) {
        super(Text.literal("Rustcraft Boost — by NapoleonJavaON"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int left = cx - 100;

        int py = 40;
        addDrawableChild(ButtonWidget.builder(profileText(BoostProfiles.Profile.EXTREME), b -> {
            BoostProfiles.apply(BoostProfiles.Profile.EXTREME); reload();
        }).dimensions(left, py, 64, 20).build());
        addDrawableChild(ButtonWidget.builder(profileText(BoostProfiles.Profile.BALANCED), b -> {
            BoostProfiles.apply(BoostProfiles.Profile.BALANCED); reload();
        }).dimensions(left + 68, py, 64, 20).build());
        addDrawableChild(ButtonWidget.builder(profileText(BoostProfiles.Profile.CUSTOM), b -> {
            BoostProfiles.current = BoostProfiles.Profile.CUSTOM; reload();
        }).dimensions(left + 136, py, 64, 20).build());

        int ty = py + 24;
        addDrawableChild(ButtonWidget.builder(taskText(TaskProfiles.Task.PVP), b -> {
            TaskProfiles.apply(TaskProfiles.Task.PVP); reload();
        }).dimensions(left, ty, 64, 20).build());
        addDrawableChild(ButtonWidget.builder(taskText(TaskProfiles.Task.STREAMER), b -> {
            TaskProfiles.apply(TaskProfiles.Task.STREAMER); reload();
        }).dimensions(left + 68, ty, 64, 20).build());
        addDrawableChild(ButtonWidget.builder(taskText(TaskProfiles.Task.SPEEDRUN), b -> {
            TaskProfiles.apply(TaskProfiles.Task.SPEEDRUN); reload();
        }).dimensions(left + 136, ty, 64, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Auto-Tune"), b -> {
            AutoTune.apply(); reload();
        }).dimensions(left, ty + 24, 200, 20).build());

        buildRows(left);

        // Bottom buttons (fixed, two tidy rows).
        int by = this.height - 28;
        // Row 1: Export / Import / HUD theme
        addDrawableChild(ButtonWidget.builder(Text.literal("Экспорт"), b -> {
            save();
            if (this.client != null) {
                this.client.keyboard.setClipboard(BoostConfigStore.export());
                msg("Пресет скопирован (RCB1:…)");
            }
        }).dimensions(left, by, 64, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Импорт"), b -> {
            if (this.client != null) {
                boolean ok = BoostConfigStore.importString(this.client.keyboard.getClipboard());
                msg(ok ? "Пресет импортирован" : "Ошибка импорта");
                reload();
            }
        }).dimensions(left + 68, by, 64, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("HUD " + (BoostConfig.hudTheme + 1)), b -> {
            BoostConfig.hudTheme = (BoostConfig.hudTheme + 1) % 3; BoostConfigStore.save(); reload();
        }).dimensions(left + 136, by, 64, 20).build());
        // Row 2: Handbook / Save & Close
        addDrawableChild(ButtonWidget.builder(Text.literal("Справочник"), b ->
                this.client.setScreen(new HandbookScreen(this))).dimensions(left, by - 24, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Save & Close"), b -> {
            save(); this.client.setScreen(parent);
        }).dimensions(left + 104, by - 24, 96, 20).build());
    }

    private void buildRows(int left) {
        // Clear dynamic rows by rebuilding the whole widget list is complex;
        // instead we (re)create rows each init(). scroll only affects render Y.
        int y = TOP - scroll;
        y = rowToggle(left, y, "Master", () -> BoostConfig.enabled, v -> BoostConfig.enabled = v);
        y = rowToggle(left, y, "Entity culling", () -> BoostConfig.cullEntities, v -> BoostConfig.cullEntities = v);
        cullDist = rowField(left, y, "Cull dist", BoostConfig.entityCullDistance); y += ROW;
        y = rowToggle(left, y, "Limit particles", () -> BoostConfig.limitParticles, v -> BoostConfig.limitParticles = v);
        maxParticles = rowField(left, y, "Max particles", BoostConfig.maxParticles); y += ROW;
        y = rowToggle(left, y, "Clouds off", () -> BoostConfig.disableClouds, v -> BoostConfig.disableClouds = v);
        y = rowToggle(left, y, "Shadows off", () -> BoostConfig.disableEntityShadows, v -> BoostConfig.disableEntityShadows = v);
        y = rowToggle(left, y, "Low mipmap", () -> BoostConfig.lowMipmap, v -> BoostConfig.lowMipmap = v);
        y = rowToggle(left, y, "Reduce entity dist", () -> BoostConfig.reduceEntityDistance, v -> BoostConfig.reduceEntityDistance = v);
        y = rowToggle(left, y, "Reduce sim dist", () -> BoostConfig.reduceSimulationDistance, v -> BoostConfig.reduceSimulationDistance = v);
        y = rowToggle(left, y, "Cap Max FPS", () -> BoostConfig.capMaxFps, v -> BoostConfig.capMaxFps = v);
        y = rowToggle(left, y, "VSync off", () -> BoostConfig.disableVsync, v -> BoostConfig.disableVsync = v);
        y = rowToggle(left, y, "Weather off", () -> BoostConfig.disableWeatherRender, v -> BoostConfig.disableWeatherRender = v);
        y = rowToggle(left, y, "Adaptive", () -> BoostConfig.adaptiveQuality, v -> BoostConfig.adaptiveQuality = v);
        y = rowToggle(left, y, "Aggressive cull", () -> BoostConfig.aggressiveCulling, v -> BoostConfig.aggressiveCulling = v);
        y = rowToggle(left, y, "Low-latency (PvP)", () -> BoostConfig.lowLatencyMode, v -> BoostConfig.lowLatencyMode = v);
        boolean sodiumOwns = BoostConfig.respectSodium && BoostConfigStore.isSodiumLoaded();
        y = rowToggle(left, y, "Dynamic RD" + (sodiumOwns ? " (Sodium)" : ""), () -> BoostConfig.dynamicRenderDistance, v -> BoostConfig.dynamicRenderDistance = v);
        targetFps = rowField(left, y, "Target FPS", BoostConfig.targetFps);
    }

    private interface BoolSupplier { boolean get(); }

    private int rowToggle(int left, int y, String label, BoolSupplier sup, Consumer<Boolean> c) {
        addDrawableChild(ButtonWidget.builder(toggle(label, sup.get()), b -> {
            c.accept(!sup.get());
            b.setMessage(toggle(label, sup.get()));
            BoostProfiles.current = BoostProfiles.Profile.CUSTOM;
        }).dimensions(left, y, 200, 20).build());
        return y + ROW;
    }

    private TextFieldWidget rowField(int left, int y, String label, int val) {
        TextFieldWidget f = new TextFieldWidget(this.textRenderer, left, y, 200, 20, Text.literal(label));
        f.setMaxLength(6);
        f.setText(String.valueOf(val));
        addDrawableChild(f);
        return f;
    }

    private void reload() {
        if (this.client != null) this.client.setScreen(new BoostSettingsScreen(parent));
    }

    private void save() {
        BoostConfig.entityCullDistance = clamp(parseInt(cullDist, BoostConfig.entityCullDistance), 8, 256);
        BoostConfig.maxParticles = clamp(parseInt(maxParticles, BoostConfig.maxParticles), 200, 20000);
        BoostConfig.targetFps = clamp(parseInt(targetFps, BoostConfig.targetFps), 30, 240);
        BoostConfigStore.save();
    }

    private void msg(String s) {
        if (this.client != null && this.client.player != null)
            this.client.player.sendMessage(Text.literal("[Rustcraft] " + s), false);
    }

    private int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }

    private int parseInt(TextFieldWidget f, int def) {
        if (f == null) return def;
        try { return Integer.parseInt(f.getText().trim()); } catch (Exception e) { return def; }
    }

    private Text profileText(BoostProfiles.Profile p) {
        boolean active = BoostProfiles.current == p;
        String label = switch (p) { case EXTREME -> "Extreme"; case BALANCED -> "Balanced"; case CUSTOM -> "Custom"; };
        return Text.literal((active ? "● " : "○ ") + label);
    }

    private Text taskText(TaskProfiles.Task t) {
        boolean active = TaskProfiles.current == t;
        String label = switch (t) { case PVP -> "PvP"; case STREAMER -> "Stream"; case SPEEDRUN -> "Speed"; case SERVER -> "Server"; case SCREENSHOTS -> "Shots"; };
        return Text.literal((active ? "★" : "☆") + label);
    }

    private Text toggle(String label, boolean on) {
        return Text.literal((on ? "✔ " : "✘ ") + label);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int maxScroll = Math.max(0, 18 * ROW - (this.height - TOP - BOTTOM_PAD));
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (vertical * 16)));
        reload(); // rebuild so rows shift with scroll
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 12, 0x3DDC84);
        String compat = "Sodium: " + (BoostConfigStore.isSodiumLoaded() ? "✔" : "✘")
                + "   Lithium: " + (BoostConfigStore.isLithiumLoaded() ? "✔" : "✘")
                + "   FPS: " + PerfSampler.fps();
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(compat), this.width / 2, 24, 0x8FA093);

        // Clip rows to the content area so they never overlap header/buttons.
        ctx.enableScissor(0, TOP - 4, this.width, this.height - BOTTOM_PAD);
        super.render(ctx, mouseX, mouseY, delta);
        ctx.disableScissor();
    }

    @Override
    public boolean shouldPause() { return false; }
}