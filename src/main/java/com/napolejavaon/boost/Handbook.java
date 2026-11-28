package com.napolejavaon.boost;

import java.util.List;

/**
 * Huge built-in handbook: everything about the mod, Sodium / Sodium Extra,
 * launcher tuning, renderers for mobile vs PC, safe sources, security, and
 * FPS-boost best practices. Author: NapoleonJavaON
 */
public final class Handbook {

    public record Section(String title, String body) {}

    public static List<Section> sections() {
        return List.of(
            s("Что такое Rustcraft Boost",
                "Rustcraft Boost — комбайн FPS-буста для Minecraft (Fabric 1.21.4). " +
                "Объединяет ~17 реальных оптимизаций в один мод с профилями Extreme/Balanced/Custom. " +
                "Создан как лучшее дополнение к Sodium и Sodium Extra: не конфликтует, а усиливает. " +
                "Автор: NapoleonJavaON. Лицензия MIT.\n\n" +
                "Открыть меню: клавиша G или кнопка Config в Mod Menu."),

            s("Полный список бустов",
                "1) Entity culling — сущности вне дистанции не рендерятся (squared distance).\n" +
                "2) Particle reduction — часть частиц отбрасывается вероятностно.\n" +
                "3) Clouds OFF.\n4) Entity shadows OFF.\n5) Biome blend = 0.\n" +
                "6) Entity distance scaling = 0.5.\n7) Mipmap OFF.\n8) Simulation distance снижена.\n" +
                "9) Max FPS = target.\n10) VSync OFF.\n11) Weather render OFF (дождь/снег).\n" +
                "12) Dynamic render distance (авто).\n13) Adaptive quality — при FPS ниже порога режет дальность.\n" +
                "14) Aggressive culling — дистанция кулинга ×0.6.\n15) Reduced render smoothing.\n" +
                "16) Squared-distance culling.\n17) Master switch — гасит всё одним тумблером."),

            s("Профили: Extreme / Balanced / Custom",
                "EXTREME — максимум FPS: culling 32(×0.6), частицы 1500, RD 3–8, sim 3, " +
                "mipmap/clouds/shadows/weather off, adaptive on. Для слабых телефонов и PvP.\n\n" +
                "BALANCED — баланс: culling 64, частицы 4000, RD 6–16, sim 8, adaptive off. " +
                "Средние устройства, красивая игра.\n\n" +
                "CUSTOM — ручная настройка. Активный профиль помечен ●."),

            s("Sodium: что это и как настроить",
                "Sodium — самый быстрый рендер-движок для Minecraft. Rustcraft Boost идеально его дополняет.\n\n" +
                "Рекомендуемые настройки Sodium:\n" +
                "- Render Distance: ПК 8–12, мобилы 4–6.\n- Simulation Distance: 5–8.\n" +
                "- Graphics Mode: Fast.\n- Clouds: OFF.\n- Weather: OFF.\n" +
                "- Entity Distance: 50%.\n- Mipmap Levels: 0–2.\n" +
                "- Включить Use Vertex Compression.\n- Включить No Error Context (чуть быстрее).\n" +
                "- Disable Chunk Fade: ON.\n\n" +
                "Rustcraft Boost при respectSodium НЕ трогает дальность — ею рулит Sodium."),

            s("Sodium Extra: что добавляет",
                "Sodium Extra — дополнение к Sodium с кучей мелких тумблеров рендера. " +
                "Ставится вместе с Sodium. Что включить для FPS:\n" +
                "- Cull Individual Blocks / Cull Leaves: ON.\n- Render Distance Min: 4–6.\n" +
                "- Hide Clouds, Hide Weather, Hide Beacon Beams: ON.\n" +
                "- Reduce Fog / Fog Start: агрессивно.\n- Animation: свести к минимуму.\n" +
                "- Light Updates: Fast.\n\n" +
                "Rustcraft Boost и Sodium Extra не конфликтуют: часть бустов дублируется — " +
                "это нормально, ставь то, что даёт больше FPS на твоём железе."),

            s("Lithium: логика без графики",
                "Lithium оптимизирует серверную логику (мобы, физика, рост, чанки), не трогает рендер. " +
                "Ставится вместе с Sodium. Настроек почти нет. Конфликтов с Rustcraft Boost нет — " +
                "можно смешивать. Даёт больше TPS и стабильность в одиночке и на серверах."),

            s("Рендеры для МОБИЛЬНЫХ игроков",
                "На Android рендер (то, что переводит OpenGL игры в GLES/Vulkan устройства) решает всё:\n\n" +
                "• MobileGlues — GL-реализация поверх host OpenGL ES 3.2, созданная специально под Minecraft Java. " +
                "Сообщество считает его ЛУЧШИМ универсальным рендером на Android: лучший баланс FPS и совместимости, " +
                "активно обновляется, поддерживает современные версии. Если не знаешь что ставить — ставь MobileGlues.\n\n" +
                "• ANGLE (Google) — GLES поверх Vulkan/Metal. Лучший на современных Adreno/Mali, очень стабильный, " +
                "но иногда уступает MobileGlues в пиковом FPS. Многие считают его вторым по качеству.\n\n" +
                "• Holy — нативный высокопроизводительный рендер (C++), экспериментальный, даёт очень высокий FPS " +
                "на топовых устройствах, но менее стабилен и не везде работает.\n\n" +
                "• LTW (Large Thin Wrapper) — core-to-ES обёртка (есть iOS-форк с FPS uncap). Нишевый, для специфичных задач.\n\n" +
                "• GL4ES — OpenGL ES транслятор, максимальная совместимость на СТАРЫХ GPU (PowerVR, Mali-400). " +
                "Медленнее новых, но работает там, где остальные не запускаются.\n\n" +
                "• Zink — GL поверх Vulkan (Gallium), экспериментальный, быстро развивается.\n\n" +
                "• KryptonWrapper — обёртка/прослойка для запуска, не сам рендер; улучшает совместимость.\n\n" +
                "ИТОГ (честно): сообщество в 2025–2026 чаще всего называет ЛУЧШИМ MobileGlues — за стабильность, " +
                "актуальность и FPS/совместимость. ANGLE — надёжная альтернатива №2. На старом железе — GL4ES. " +
                "Holy/Zink — для экспериментов и топовых устройств.\n\n" +
                "ССЫЛКИ (это адреса сайтов, НЕ нажимай их в игре — скопируй и открой в браузере):\n" +
                "Ссылка MobileGlues: https://github.com/MobileGL-Dev/MobileGlues-release\n" +
                "Ссылка ANGLE: https://github.com/google/angle\n" +
                "Ссылка Holy: https://github.com/HolyMC\n" +
                "Ссылка LTW: https://github.com/jsjsjwieje658-spec/LTW\n" +
                "Ссылка GL4ES: https://github.com/ptitSeb/gl4es\n" +
                "Ссылка Zink: https://gitlab.freedesktop.org/mesa/zink\n" +
                "Качай ТОЛЬКО с этих официальных GitHub/сайтов."),

            s("Рендеры и настройки для ПК",
                "На ПК рендер:\n- Нативный OpenGL (без трансляции) — самый быстрый.\n" +
                "- Sodium + Sodium Extra + Lithium + Rustcraft Boost (Balanced).\n" +
                "- RD 8–12, sim 8.\n- VSync OFF для минимальной задержки, Max FPS = герцовка монитора.\n" +
                "- Mipmap 2–4 для чёткости.\n\n" +
                "Для стрима/записи — VSync ON и Max FPS = 2×герцовки для запаса."),

            s("Настройка лаунчера (Java) для буста",
                "RAM: 2–3 ГБ для ванили+моды, 4 ГБ+ для модпаков. Не выделяй больше, чем свободно — " +
                "иначе лаги и OOM-вылеты.\n\n" +
                "JVM-аргументы (G1GC, под клиент):\n" +
                "-XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=50 " +
                "-XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:G1NewSizePercent=30 " +
                "-XX:G1MaxNewSizePercent=40 -XX:G1HeapRegionSize=8M\n\n" +
                "На телефоне ставь RAM = половина доступной, не больше."),

            s("Где качать БЕЗОПАСНО",
                "Только официальные и проверенные источники:\n" +
                "- Моды: Modrinth (modrinth.com) и CurseForge (curseforge.com).\n" +
                "- Sodium/Extra/Lithium: только с Modrinth/CurseForge или GitHub авторов.\n" +
                "- Fabric: fabricmc.net.\n" +
                "- Java (JRE): adoptium.net (Temurin) или официальный OpenJDK.\n" +
                "- Лаунчеры: официальные сайты. PojavLauncher — GitHub PojavLauncherTeam.\n\n" +
                "Проверяй SHA-1/хеши, читай отзывы, смотри дату обновления."),

            s("Чего ОСТЕРЕГАТЬСЯ (безопасность)",
                "- Взломанные лаунчеры с 'бесплатным Minecraft' — крадут токены сессии и пароли.\n" +
                "- 'Читы/читы на FPS' .exe с сайтов-фарм — почти всегда вирусы/майнеры.\n" +
                "- Моды с просьбой отключить антивирус или 'запусти от админа' — красный флаг.\n" +
                "- Неизвестные сайты с 'бесплатными модами' и файлами .bat/.scr.\n" +
                "- Фишинг: поддельные окна логина Microsoft вне игры.\n\n" +
                "Правило: ставь моды только с Modrinth/CurseForge, не вводи пароли вне официальных окон."),

            s("Чек-лист максимального FPS",
                "1) Fabric + Fabric API + Sodium + Sodium Extra + Lithium + Rustcraft Boost.\n" +
                "2) Профиль Extreme на слабом железе, Balanced на среднем.\n" +
                "3) Рендер ANGLE (мобилы) / нативный GL (ПК).\n" +
                "4) RD 4–8, sim 3–6.\n5) Clouds/Weather/Shadows OFF.\n" +
                "6) Max FPS = target, VSync OFF.\n7) RAM по размеру + G1GC.\n" +
                "8) Закрой фон, отключи оверлей Discord/Steam.\n9) Обнови драйверы GPU."),

            s("Траблшутинг",
                "Лаги после установки: снизь профиль до Extreme, RD 4, sim 3.\n" +
                "Вылеты: проверь, что Fabric API нужной версии и мод для 1.21.4.\n" +
                "Чёрный экран: смени рендер (ANGLE↔GL4ES).\n" +
                "Мало FPS: проверь, что Sodium реально работает (F3 → 'Sodium').\n" +
                "Конфликт: отключи дублирующие моды (Cull Less Leaves и т.п.)."),

            s("FAQ",
                "Q: Можно с Sodium? A: Да, создан именно как дополнение.\n" +
                "Q: Это чит? A: Нет, только рендер/оптимизация, не даёт преимущества в логике.\n" +
                "Q: Безопасно? A: Да, MIT, без сети и без доступа к аккаунтам.\n" +
                "Q: Работает на сервере? A: Ставится только на клиент.\n" +
                "Q: Как открыть настройки? A: G или Mod Menu → Config."),

            s("Глоссарий",
                "FPS — кадры/сек. RD — render distance (дальность прорисовки).\n" +
                "Sim distance — дальность симуляции (мобы/рост).\n" +
                "Culling — отсечение невидимого.\nMipmap — уровни детализации текстур.\n" +
                "VSync — синхронизация с монитором.\nOverdraw — перекрытие пикселей.\n" +
                "GC — сборщик мусора Java."),

            s("Лицензия и автор",
                "Rustcraft Boost — MIT. Автор: NapoleonJavaON. " +
                "Свободно используй, меняй, распространяй с сохранением копирайта.")
        );
    }

    private static Section s(String t, String b) { return new Section(t, b); }
}