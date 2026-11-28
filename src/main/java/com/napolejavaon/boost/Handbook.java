package com.napolejavaon.boost;

import java.util.List;

/**
 * Huge built-in handbook: everything about the mod, Sodium setup, launcher
 * tuning, renderers for mobile vs PC, and FPS-boost best practices.
 * Author: NapoleonJavaON
 */
public final class Handbook {

    public record Section(String title, String body) {}

    public static List<Section> sections() {
        return List.of(
            new Section("Что такое Rustcraft Boost",
                "Rustcraft Boost — комбайн FPS-буста для Minecraft (Fabric 1.21.4). " +
                "Объединяет ~15 реальных оптимизаций в один мод с профилями Extreme/Balanced/Custom. " +
                "Не конфликтует с Sodium/Lithium. Автор: NapoleonJavaON.\n\n" +
                "Открыть это меню: клавиша G в игре или кнопка Config в списке модов (Mod Menu)."),

            new Section("15 бустов внутри",
                "1) Entity culling — сущности вне дистанции не рендерятся.\n" +
                "2) Particle reduction — часть частиц отбрасывается.\n" +
                "3) Clouds OFF — нет облаков.\n" +
                "4) Entity shadows OFF.\n" +
                "5) Biome blend = 0.\n" +
                "6) Entity distance scaling = 0.5.\n" +
                "7) Mipmap OFF.\n" +
                "8) Simulation distance снижена.\n" +
                "9) Max FPS = target (контроль нагрузки).\n" +
                "10) View bobbing OFF.\n" +
                "11) VSync OFF (меньше задержка).\n" +
                "12) Weather render OFF (дождь/снег).\n" +
                "13) Dynamic render distance (авто).\n" +
                "14) Squared-distance culling (быстро).\n" +
                "15) Reduced render smoothing через distance scaling."),

            new Section("Профили: какой выбрать",
                "EXTREME — максимум FPS, минимум картинки. Слабые телефоны, PvP, где важна реакция.\n" +
                "BALANCED — баланс FPS и вида. Средние устройства, обычная игра.\n" +
                "CUSTOM — ручная настройка каждого тумблера.\n\n" +
                "Профиль можно сменить в любой момент в меню (G). Активный помечен ●."),

            new Section("Настройка Sodium (ПК и мобилы)",
                "Sodium — движок рендера. Для буста:\n" +
                "- Render Distance: 6–10 (мобилы 4–6).\n" +
                "- Simulation Distance: 5–8.\n" +
                "- Graphics: Fast.\n" +
                "- Clouds: OFF, Weather: OFF.\n" +
                "- Entity Distance: 50%.\n" +
                "- Mipmap: 0–2.\n" +
                "- Включить 'Use Vertex Compression' и 'No Error Context'.\n\n" +
                "Rustcraft Boost уважает Sodium: при respectSodium он НЕ трогает дальность, " +
                "её ведёт Sodium. Если хочешь, чтобы дальностью рулил мод — выключи respectSodium."),

            new Section("Настройка Lithium",
                "Lithium оптимизирует логику (мобы, физика, чанки), не графику. Ставится вместе с Sodium. " +
                "Отдельных настроек почти нет — работает из коробки. Конфликтов с Rustcraft Boost нет."),

            new Section("Рендеры для МОБИЛЬНЫХ игроков",
                "На Android лучший выбор по FPS/стабильности:\n" +
                "1) ANGLE (Vulkan backend) — лучший на Adreno/Mali, меньше глюков.\n" +
                "2) GL4ES (OpenGL ES translation) — совместимее на старых GPU.\n" +
                "3) Zink — экспериментально, но растёт.\n\n" +
                "Совет: ставь ANGLE + Rustcraft Boost Extreme. Render distance 4–6, " +
                "simulation 3–5. Выключи тени и облака полностью."),

            new Section("Рендеры и настройки для ПК",
                "На ПК:\n" +
                "- Рендер: нативный OpenGL (без трансляции) — самый быстрый.\n" +
                "- Sodium + Lithium + Rustcraft Boost (Balanced).\n" +
                "- Render Distance 8–12, Simulation 8.\n" +
                "- VSync OFF для минимальной задержки, Max FPS = частота монитора.\n" +
                "- Mipmap 2–4 для чёткости текстур."),

            new Section("Настройка лаунчера (Java) для буста",
                "Выделяй RAM с запасом, но не максимум:\n" +
                "- 2–3 ГБ для ванили + моды.\n" +
                "- 4 ГБ+ для крупных модпаков.\n\n" +
                "JVM-аргументы (G1GC, оптимизация под клиент):\n" +
                "-XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=50 " +
                "-XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:G1NewSizePercent=30 " +
                "-XX:G1MaxNewSizePercent=40 -XX:G1HeapRegionSize=8M\n\n" +
                "На телефоне не выделяй больше, чем есть свободной RAM — иначе лаги и вылеты."),

            new Section("Чек-лист максимального FPS",
                "1) Fabric + Fabric API + Sodium + Lithium + Rustcraft Boost.\n" +
                "2) Профиль Extreme на слабом железе.\n" +
                "3) Рендер ANGLE (мобилы) / нативный GL (ПК).\n" +
                "4) Render distance 4–8, simulation 3–6.\n" +
                "5) Clouds/Weather/Shadows OFF.\n" +
                "6) Max FPS = target, VSync OFF.\n" +
                "7) RAM по размеру, G1GC аргументы.\n" +
                "8) Закрой фоновые приложения."),

            new Section("Лицензия и автор",
                "Rustcraft Boost распространяется по MIT. Автор: NapoleonJavaON. " +
                "Можно свободно использовать, менять и распространять с сохранением копирайта.")
        );
    }
}