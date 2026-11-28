package com.napolejavaon.boost.mixin;

import com.napolejavaon.boost.BoostConfig;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips weather (rain/snow) rendering for a clean FPS win.
 * Lenient (require = 0) so it never crashes if the target changes.
 * Author: NapoleonJavaON
 */
@Mixin(WorldRenderer.class)
public abstract class WeatherRenderMixin {

    @Inject(method = "renderWeather", at = @At("HEAD"), cancellable = true, require = 0)
    private void rustcraft$noWeather(CallbackInfo ci) {
        if (BoostConfig.enabled && BoostConfig.disableWeatherRender) {
            ci.cancel();
        }
    }
}