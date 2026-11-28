package com.napolejavaon.boost;

import java.util.ArrayList;
import java.util.List;

/**
 * "5 steps to max FPS" checklist with live auto-detection where possible.
 * Author: NapoleonJavaON
 */
public final class Checklist {

    public record Step(String label, boolean done) {}

    private Checklist() {}

    public static List<Step> steps() {
        List<Step> out = new ArrayList<>();
        boolean sodium = BoostConfigStore.isSodiumLoaded();
        boolean lithium = BoostConfigStore.isLithiumLoaded();

        out.add(new Step("Установлен Sodium (рендер)", sodium));
        out.add(new Step("Установлен Lithium (логика)", lithium));
        out.add(new Step("Rustcraft Boost включён", BoostConfig.enabled));
        out.add(new Step("Тени/облака/погода выключены",
                BoostConfig.disableEntityShadows && BoostConfig.disableClouds && BoostConfig.disableWeatherRender));
        out.add(new Step("Dynamic Render Distance включён", BoostConfig.dynamicRenderDistance));
        out.add(new Step("Cap Max FPS + VSync off (низкая задержка)",
                BoostConfig.capMaxFps && BoostConfig.disableVsync));
        return out;
    }

    public static int doneCount() {
        int c = 0;
        for (Step s : steps()) if (s.done()) c++;
        return c;
    }
}