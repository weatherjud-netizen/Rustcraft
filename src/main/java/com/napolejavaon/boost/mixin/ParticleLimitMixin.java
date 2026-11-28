package com.napolejavaon.boost.mixin;

import com.napolejavaon.boost.BoostConfig;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Reduces particle load by probabilistically dropping a fraction of new
 * particles. Bounded and stateless -> cannot permanently break particles and
 * does not touch Sodium/Lithium code paths.
 * Author: NapoleonJavaON
 */
@Mixin(ParticleManager.class)
public abstract class ParticleLimitMixin {

    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void rustcraft$reduce(Particle particle, CallbackInfoReturnable<Particle> cir) {
        if (!BoostConfig.enabled || !BoostConfig.limitParticles) return;
        // Drop roughly (maxParticles-scaled) fraction; lower max -> more aggressive.
        int max = BoostConfig.maxParticles;
        if (max <= 0) { cir.setReturnValue(null); return; }
        // keep probability: clamp between 25% and 100%
        double keep = Math.max(0.25, Math.min(1.0, max / 4000.0));
        if (Random.create().nextDouble() > keep) {
            cir.setReturnValue(null);
        }
    }
}