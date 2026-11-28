package com.napolejavaon.boost;

import net.minecraft.client.MinecraftClient;

/**
 * FPS Doctor: analyses live metrics and reports the likely bottleneck plus
 * actionable advice. Pure client-side heuristics. Author: NapoleonJavaON
 */
public final class FpsDoctor {

    public record Diagnosis(String headline, String detail, int color) {}

    private FpsDoctor() {}

    public static Diagnosis diagnose(MinecraftClient mc) {
        int fps = PerfSampler.fps();
        double ms = PerfSampler.frameMs();
        double low = PerfSampler.onePercentLow();

        if (mc.world == null) {
            return new Diagnosis("FPS Doctor", "Зайди в мир для диагностики.", 0x8FA093);
        }

        // Very low FPS with high frame time -> GPU or CPU bound.
        if (fps < 25) {
            if (mc.options.getMaxFps().getValue() != 260 && ms > 40) {
                return new Diagnosis("GPU-bound (тяжёлый рендер)",
                        "Совет: профиль Extreme/Скорость, Render Distance 4–6, выключи тени/облака, mipmap 0.", 0xFF8A65);
            }
            return new Diagnosis("CPU-bound (логика/тики)",
                    "Совет: включи Lithium, снизь Simulation Distance до 5, закрой фоновые приложения.", 0xFFB74D);
        }

        // 1% low much worse than avg -> stutters (GC / chunk gen).
        if (fps >= 25 && low > 0 && fps - low > fps * 0.4) {
            return new Diagnosis("Микро-фризы (GC / чанки)",
                    "Совет: добавь G1GC аргументы в лаунчер, снизь render/simulation distance, включи Adaptive.", 0xFFD54F);
        }

        if (fps >= 55) {
            return new Diagnosis("Отлично! Плавно",
                    "Ты у цели. Можно поднять Render Distance для картинки или включить Max FPS = герцовке.", 0x3DDC84);
        }

        return new Diagnosis("Нормально, есть запас",
                "Включи Dynamic Render Distance и Adaptive — мод сам добьёт до целевого FPS.", 0x3DDC84);
    }
}