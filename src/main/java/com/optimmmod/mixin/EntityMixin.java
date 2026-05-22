package com.optimmmod.mixin;

import com.optimmmod.config.OptimConfig;
import com.optimmmod.util.DistanceUtil;
import com.optimmmod.util.EntityTickCache;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Shadow public abstract EntityType<?> getType();
    @Shadow protected int tickCount;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void optimmmod$onTick(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;

        if (self instanceof Player) return;
        if (self.level().isClientSide()) return;

        // Обновляем кеш раз в EntityTickCache.TTL тиков
        if (EntityTickCache.timer++ >= EntityTickCache.TTL) {
            EntityTickCache.timer = 0;
            EntityTickCache.enabled = OptimConfig.COMMON.entityTickCullingEnabled.get();
            EntityTickCache.range   = OptimConfig.COMMON.entityTickCullingRange.get();
            EntityTickCache.factor  = OptimConfig.COMMON.entityTickReductionFactor.get();
        }

        if (!EntityTickCache.enabled) return;

        if (DistanceUtil.distanceToNearestPlayerSq(self) > EntityTickCache.range * EntityTickCache.range) {
            // Math.abs() — защита от отрицательного tickCount после переполнения int
            if (Math.abs(tickCount) % EntityTickCache.factor != 0) ci.cancel();
        }
    }
}
