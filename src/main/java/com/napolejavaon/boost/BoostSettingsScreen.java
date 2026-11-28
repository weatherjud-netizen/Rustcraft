package com.napolejavaon.boost;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * In-game settings screen for Rustcraft Boost. Open with the G key.
 * Reflects Sodium/Lithium detection and lets the user toggle every boost.
 * Author: NapoleonJavaON
 */
public class BoostSettingsScreen extends Screen {

    private final Screen parent;
    private TextFieldWidget cullDist, maxParticles, targetFps, minRD, maxRD;
    private int cull = BoostConfig.entityCullDistance;
    private int parts = BoostConfig.maxParticles;
    private int fps = BoostConfig.targetFps;
    private int minrd = BoostConfig.minRenderDistance;
    private int maxrd = BoostConfig.maxRenderDistance;

    public BoostSettingsScreen(Screen parent) {
        super(Text.literal("Rustcraft Boost — by NapoleonJavaON"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 40;
        boolean sodium = BoostConfigStore.isSodiumLoaded();

        addDrawableChild(ButtonWidget.builder(toggle("Master", BoostConfig.enabled), b -> {
            BoostConfig.enabled = !BoostConfig.enabled; b.setMessage(toggle("Master", BoostConfig.enabled));
        }).dimensions(cx - 100, y, 200, 20).build()); y += 24;

        addDrawableChild(ButtonWidget.builder(toggle("Entity culling", BoostConfig.cullEntities), b -> {
            BoostConfig.cullEntities = !BoostConfig.cullEntities; b.setMessage(toggle("Entity culling", BoostConfig.cullEntities));
        }).dimensions(cx - 100, y, 200, 20).build()); y += 24;

        cullDist = new TextFieldWidget(this.textRenderer, cx - 100, y, 200, 20, Text.literal("cull"));
        cullDist.setText(String.valueOf(cull)); addDrawableChild(cullDist); y += 24;

        addDrawableChild(ButtonWidget.builder(toggle("Limit particles", BoostConfig.limitParticles), b -> {
            BoostConfig.limitParticles = !BoostConfig.limitParticles; b.setMessage(toggle("Limit particles", BoostConfig.limitParticles));
        }).dimensions(cx - 100, y, 200, 20).build()); y += 24;

        maxParticles = new TextFieldWidget(this.textRenderer, cx - 100, y, 200, 20, Text.literal("mp"));
        maxParticles.setText(String.valueOf(parts)); addDrawableChild(maxParticles); y += 24;

        addDrawableChild(ButtonWidget.builder(toggle("Clouds off", BoostConfig.disableClouds), b -> {
            BoostConfig.disableClouds = !BoostConfig.disableClouds; b.setMessage(toggle("Clouds off", BoostConfig.disableClouds));
        }).dimensions(cx - 100, y, 200, 20).build()); y += 24;

        addDrawableChild(ButtonWidget.builder(toggle("Entity shadows off", BoostConfig.disableEntityShadows), b -> {
            BoostConfig.disableEntityShadows = !BoostConfig.disableEntityShadows; b.setMessage(toggle("Entity shadows off", BoostConfig.disableEntityShadows));
        }).dimensions(cx - 100, y, 200, 20).build()); y += 24;

        addDrawableChild(ButtonWidget.builder(toggle("Minimal particles", BoostConfig.minimalParticles), b -> {
            BoostConfig.minimalParticles = !BoostConfig.minimalParticles; b.setMessage(toggle("Minimal particles", BoostConfig.minimalParticles));
        }).dimensions(cx - 100, y, 200, 20).build()); y += 24;

        // Dynamic render distance is disabled in UI when Sodium owns it.
        addDrawableChild(ButtonWidget.builder(
                toggle("Dynamic render distance" + (sodium && BoostConfig.respectSodium ? " (Sodium)" : ""), BoostConfig.dynamicRenderDistance),
                b -> { BoostConfig.dynamicRenderDistance = !BoostConfig.dynamicRenderDistance; b.setMessage(toggle("Dynamic render distance", BoostConfig.dynamicRenderDistance)); }
        ).dimensions(cx - 100, y, 200, 20).build()); y += 24;

        targetFps = new TextFieldWidget(this.textRenderer, cx - 100, y, 200, 20, Text.literal("fps"));
        targetFps.setText(String.valueOf(fps)); addDrawableChild(targetFps); y += 24;

        addDrawableChild(ButtonWidget.builder(text("Save & Close"), b -> {
            save(); this.client.setScreen(parent);
        }).dimensions(cx - 100, this.height - 28, 200, 20).build());
    }

    private void save() {
        BoostConfig.entityCullDistance = parseInt(cullDist, cull);
        BoostConfig.maxParticles = parseInt(maxParticles, parts);
        BoostConfig.targetFps = parseInt(targetFps, fps);
        BoostConfigStore.save();
    }

    private int parseInt(TextFieldWidget f, int def) {
        try { return Integer.parseInt(f.getText().trim()); } catch (Exception e) { return def; }
    }

    private Text toggle(String label, boolean on) {
        return Text.literal((on ? "✔ " : "✘ ") + label);
    }

    private Text text(String s) { return Text.literal(s); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0x3DDC84);
        String compat = "Sodium: " + (BoostConfigStore.isSodiumLoaded() ? "yes" : "no")
                + "  |  Lithium: " + (BoostConfigStore.isLithiumLoaded() ? "yes" : "no");
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(compat), this.width / 2, 30, 0x8FA093);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}