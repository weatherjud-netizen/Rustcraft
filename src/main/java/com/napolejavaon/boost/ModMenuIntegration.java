package com.napolejavaon.boost;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screen.Screen;

/**
 * Mod Menu integration so Rustcraft Boost appears in the Mods list with a
 * settings button. Author: NapoleonJavaON
 */
public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new BoostSettingsScreen(parent);
    }
}