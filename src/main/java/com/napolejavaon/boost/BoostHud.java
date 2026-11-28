package com.napolejavaon.boost;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/**
 * On-screen HUD: FPS, frame ms, 1% low, a live frame-time graph, and the
 * benchmark result overlay. Toggle with H, run benchmark with B.
 * Author: NapoleonJavaON
 */
public final class BoostHud {

    private BoostHud() {}

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null) return;
        if (mc.options.hudHidden) return;

        int w = ctx.getScaledWindowWidth();
        int x = 8, y = 8;
        int green = themeColor();
        int white = 0xE6F2EA, gray = 0x8FA093;

        // Panel background
        ctx.fill(x - 4, y - 4, x + 132, y + 52, 0xCC0E1116);

        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("Rustcraft Boost"), x, y, green);
        ctx.drawTextWithShadow(mc.textRenderer,
                Text.literal("FPS " + PerfSampler.fps() + "  " + String.format("%.1f", PerfSampler.frameMs()) + " ms"),
                x, y + 12, white);
        ctx.drawTextWithShadow(mc.textRenderer,
                Text.literal("1% low " + String.format("%.0f", PerfSampler.onePercentLow())),
                x, y + 22, gray);

        // Frame-time graph (last ~120 frames). Lower = better.
        int gx = x, gy = y + 34, gw = 120, gh = 14;
        ctx.fill(gx, gy, gx + gw, gy + gh, 0x66000000);
        float[] hist = PerfSampler.history();
        if (hist.length > 1) {
            float max = 50f;
            for (float v : hist) max = Math.max(max, v);
            int step = Math.max(1, hist.length / gw);
            for (int i = 1; i < hist.length; i += step) {
                int px = gx + (i * gw / hist.length);
                int barH = (int) (Math.min(1f, hist[i] / max) * gh);
                ctx.fill(px, gy + gh - barH, px + 1, gy + gh, green);
            }
        }

        // Benchmark overlay
        if (Benchmark.running()) {
            int bw = 160;
            ctx.fill(w / 2 - bw / 2, 30, w / 2 + bw / 2, 50, 0xDD0E1116);
            ctx.drawCenteredTextWithShadow(mc.textRenderer,
                    Text.literal("Benchmark: " + Benchmark.progress()), w / 2, 36, green);
        }
        Benchmark.Result r = Benchmark.last();
        if (r != null && !Benchmark.running()) {
            int bw = 200;
            ctx.fill(w / 2 - bw / 2, 30, w / 2 + bw / 2, 66, 0xDD0E1116);
            ctx.drawCenteredTextWithShadow(mc.textRenderer,
                    Text.literal("RESULT  ON " + String.format("%.0f", r.fpsOn) + "  OFF " + String.format("%.0f", r.fpsOff)
                            + "  +" + String.format("%.0f", r.gainPercent) + "%"), w / 2, 36, green);
            ctx.drawCenteredTextWithShadow(mc.textRenderer,
                    Text.literal("1% low ON " + String.format("%.0f", r.lowOn)
                            + "   SCORE " + r.score), w / 2, 48, white);
        }
    }

    private static int themeColor() {
        return switch (BoostConfig.hudTheme) {
            case 1 -> 0x4FC3F7; // cyan
            case 2 -> 0xFFB74D; // orange
            default -> 0x3DDC84; // green
        };
    }
}