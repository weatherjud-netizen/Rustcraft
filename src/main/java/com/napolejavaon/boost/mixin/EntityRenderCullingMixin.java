package com.napolejavaon.boost.mixin;

import com.napolejavaon.boost.BoostConfig;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Culls entity rendering beyond a configurable distance.
 * Targets vanilla EntityRenderer.shouldRender — not touched by Sodium/Lithium.
 * Author: NapoleonJavaON
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRenderCullingMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void rustcraft$cull(Entity entity, Frustum frustum, double x, double y, double z,
                                CallbackInfoReturnable<Boolean> cir) {
        if (!BoostConfig.enabled || !BoostConfig.cullEntities) return;
        double dx = entity.getX() - x;
        double dy = entity.getY() - y;
        double dz = entity.getZ() - z;
        double distSq = dx * dx + dy * dy + dz * dz;
        double limit = BoostConfig.entityCullDistance;
        if (BoostConfig.aggressiveCulling) limit *= 0.6;
        if (distSq > limit * limit) {
            cir.setReturnValue(false);
        }
    }
}