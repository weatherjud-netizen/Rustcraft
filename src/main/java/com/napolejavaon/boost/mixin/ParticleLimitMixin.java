package com.napolejavaon.boost.mixin;

import com.napolejavaon.boost.BoostConfig;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reduces particle load by probabilistically dropping a fraction of new
 * particles. Targets the void addParticle(Particle) used in 1.21.4.
 * Lenient (require = 0) so it never crashes if the mapping differs.
 * Author: NapoleonJavaON
 */
@Mixin(ParticleManager.class)
public abstract class ParticleLimitMixin {

    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void rustcraft$reduce(Particle particle, CallbackInfo ci) {
        if (!BoostConfig.enabled || !BoostConfig.limitParticles) return;
        int max = BoostConfig.maxParticles;
        if (max <= 0) { ci.cancel(); return; }
        double keep = Math.max(0.25, Math.min(1.0, max / 4000.0));
        if (Random.create().nextDouble() > keep) {
            ci.cancel();
        }
    }
}