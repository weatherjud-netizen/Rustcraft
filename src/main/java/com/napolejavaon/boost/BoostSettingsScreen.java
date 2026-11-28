package com.napolejavaon.boost;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * In-game settings screen for Rustcraft Boost. Open with the G key.
 * Profiles (Extreme / Balanced / Custom), per-boost toggles, numeric fields,
 * Sodium/Lithium status. Scrollable. Author: NapoleonJavaON
 */
public class BoostSettingsScreen extends Screen {

    private final Screen parent;
    private int scroll = 0;
    private static final int ROW = 24;

    private TextFieldWidget cullDist, maxParticles, targetFps;

    public BoostSettingsScreen(Screen parent) {
        super(Text.literal("Rustcraft Boost — by NapoleonJavaON"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int left = cx - 100;

        // Profile row (fixed at top).
        int py = 46;
        addDrawableChild(ButtonWidget.builder(profileText(BoostProfiles.Profile.EXTREME), b -> {
            BoostProfiles.apply(BoostProfiles.Profile.EXTREME);
            reload();
        }).dimensions(left, py, 64, 20).build());
        addDrawableChild(ButtonWidget.builder(profileText(BoostProfiles.Profile.BALANCED), b -> {
            BoostProfiles.apply(BoostProfiles.Profile.BALANCED);
            reload();
        }).dimensions(left + 68, py, 64, 20).build());
        addDrawableChild(ButtonWidget.builder(profileText(BoostProfiles.Profile.CUSTOM), b -> {
            BoostProfiles.current = BoostProfiles.Profile.CUSTOM;
            reload();
        }).dimensions(left + 136, py, 64, 20).build());

        // Task profiles row.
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

        // Auto-Tune by hardware.
        addDrawableChild(ButtonWidget.builder(Text.literal("Auto-Tune (по железу)"), b -> {
            AutoTune.apply();
            if (this.client != null && this.client.player != null) {
                AutoTune.Device d = AutoTune.detect();
                this.client.player.sendMessage(Text.literal(
                        "[Rustcraft] Auto-Tune: " + d.tier() + " (RAM " + d.ramMb() + "MB, cores " + d.cores() + ")"), false);
            }
            reload();
        }).dimensions(left, ty + 24, 200, 20).build());

        buildRows(left);

        // Export / Import preset (clipboard).
        addDrawableChild(ButtonWidget.builder(Text.literal("Экспорт"), b -> {
            save();
            if (this.client != null) {
                this.client.keyboard.setClipboard(BoostConfigStore.export());
                if (this.client.player != null)
                    this.client.player.sendMessage(Text.literal("[Rustcraft] Пресет скопирован в буфер (RCB1:…)"), false);
            }
        }).dimensions(left, this.height - 52, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Импорт"), b -> {
            if (this.client != null) {
                boolean ok = BoostConfigStore.importString(this.client.keyboard.getClipboard());
                if (this.client.player != null)
                    this.client.player.sendMessage(Text.literal(ok ? "[Rustcraft] Пресет импортирован" : "[Rustcraft] Ошибка импорта"), false);
                reload();
            }
        }).dimensions(left + 104, this.height - 52, 96, 20).build());

        // HUD theme cycle + share benchmark result.
        addDrawableChild(ButtonWidget.builder(Text.literal("HUD тема: " + (BoostConfig.hudTheme + 1)), b -> {
            BoostConfig.hudTheme = (BoostConfig.hudTheme + 1) % 3;
            BoostConfigStore.save();
            reload();
        }).dimensions(left, this.height - 76, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Поделиться"), b -> {
            if (this.client != null) {
                this.client.keyboard.setClipboard(Benchmark.shareLine());
                if (this.client.player != null)
                    this.client.player.sendMessage(Text.literal("[Rustcraft] Результат скопирован"), false);
            }
        }).dimensions(left + 104, this.height - 76, 96, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Save & Close"), b -> {
            save();
            this.client.setScreen(parent);
        }).dimensions(left, this.height - 28, 96, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Справочник"), b ->
                this.client.setScreen(new HandbookScreen(this))).dimensions(left + 104, this.height - 28, 96, 20).build());
    }

    private void buildRows(int left) {
        int y = 128 - scroll;

        y = rowToggle(left, y, "Master", BoostConfig.enabled, v -> BoostConfig.enabled = v);
        y = rowToggle(left, y, "Entity culling", BoostConfig.cullEntities, v -> BoostConfig.cullEntities = v);
        cullDist = rowField(left, y, "Cull distance", BoostConfig.entityCullDistance); y += ROW;
        y = rowToggle(left, y, "Limit particles", BoostConfig.limitParticles, v -> BoostConfig.limitParticles = v);
        maxParticles = rowField(left, y, "Max particles", BoostConfig.maxParticles); y += ROW;
        y = rowToggle(left, y, "Clouds off", BoostConfig.disableClouds, v -> BoostConfig.disableClouds = v);
        y = rowToggle(left, y, "Entity shadows off", BoostConfig.disableEntityShadows, v -> BoostConfig.disableEntityShadows = v);
        y = rowToggle(left, y, "Low mipmap", BoostConfig.lowMipmap, v -> BoostConfig.lowMipmap = v);
        y = rowToggle(left, y, "Reduce entity distance", BoostConfig.reduceEntityDistance, v -> BoostConfig.reduceEntityDistance = v);
        y = rowToggle(left, y, "Reduce simulation distance", BoostConfig.reduceSimulationDistance, v -> BoostConfig.reduceSimulationDistance = v);
        y = rowToggle(left, y, "Cap Max FPS to target", BoostConfig.capMaxFps, v -> BoostConfig.capMaxFps = v);
        y = rowToggle(left, y, "VSync off", BoostConfig.disableVsync, v -> BoostConfig.disableVsync = v);
        y = rowToggle(left, y, "Weather render off", BoostConfig.disableWeatherRender, v -> BoostConfig.disableWeatherRender = v);
        y = rowToggle(left, y, "Adaptive quality", BoostConfig.adaptiveQuality, v -> BoostConfig.adaptiveQuality = v);
        y = rowToggle(left, y, "Aggressive culling", BoostConfig.aggressiveCulling, v -> BoostConfig.aggressiveCulling = v);
        y = rowToggle(left, y, "Low-latency mode (PvP)", BoostConfig.lowLatencyMode, v -> BoostConfig.lowLatencyMode = v);

        boolean sodiumOwns = BoostConfig.respectSodium && BoostConfigStore.isSodiumLoaded();
        String dynLabel = "Dynamic render distance" + (sodiumOwns ? " (Sodium controls)" : "");
        y = rowToggle(left, y, dynLabel, BoostConfig.dynamicRenderDistance, v -> BoostConfig.dynamicRenderDistance = v);
        targetFps = rowField(left, y, "Target FPS", BoostConfig.targetFps);
    }

    private interface BoolConsumer { void accept(boolean v); }

    private int rowToggle(int left, int y, String label, boolean on, BoolConsumer c) {
        if (y + 20 >= this.height - 40) return y + ROW; // still create, just offscreen
        addDrawableChild(ButtonWidget.builder(toggle(label, on), b -> {
            c.accept(!on);
            b.setMessage(toggle(label, !on));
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
        // Rebuild the screen to reflect a freshly applied profile.
        if (this.client != null) this.client.setScreen(new BoostSettingsScreen(parent));
    }

    private void save() {
        BoostConfig.entityCullDistance = clamp(parseInt(cullDist, BoostConfig.entityCullDistance), 8, 256);
        BoostConfig.maxParticles = clamp(parseInt(maxParticles, BoostConfig.maxParticles), 200, 20000);
        BoostConfig.targetFps = clamp(parseInt(targetFps, BoostConfig.targetFps), 30, 240);
        BoostProfiles.current = BoostProfiles.Profile.CUSTOM;
        BoostConfigStore.save();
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
        scroll = Math.max(0, scroll - (int) (vertical * 12));
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 18, 0x3DDC84);
        String compat = "Sodium: " + (BoostConfigStore.isSodiumLoaded() ? "✔" : "✘")
                + "   Lithium: " + (BoostConfigStore.isLithiumLoaded() ? "✔" : "✘")
                + "   FPS: " + (this.client != null ? this.client.getCurrentFps() : 0);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(compat), this.width / 2, 30, 0x8FA093);

        // FPS Doctor diagnosis line.
        if (this.client != null && this.client.world != null) {
            FpsDoctor.Diagnosis d = FpsDoctor.diagnose(this.client);
            ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("▸ " + d.headline()), this.width / 2, 42, d.color());
        }
        // Checklist progress.
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Чек-лист FPS: " + Checklist.doneCount() + "/" + Checklist.steps().size()),
                this.width / 2, 54, 0x3DDC84);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}