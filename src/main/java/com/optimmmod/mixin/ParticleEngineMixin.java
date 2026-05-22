package com.optimmmod.mixin;

import com.optimmmod.config.OptimConfig;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ограничивает количество частиц через per-tick счётчик.
 *
 * В MC 1.21.x внутреннее поле ParticleEngine.particles изменило тип
 * с Queue<Particle> на QuadParticleGroup — @Shadow с Queue<> приводит
 * к ClassCastException. Поэтому к полю не обращаемся вообще.
 */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {

    /** Количество частиц, добавленных за текущий тик. */
    @Unique
    private int optimmmod$addedThisTick = 0;

    /** Время начала текущего тика (мс). */
    @Unique
    private long optimmmod$tickWindowStart = 0L;

    @Inject(
        method = "add(Lnet/minecraft/client/particle/Particle;)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void optimmmod$limitParticles(Particle particle, CallbackInfo ci) {
        if (!OptimConfig.CLIENT.particleRenderLimiterEnabled.get()) return;

        int maxPerSecond = OptimConfig.CLIENT.maxParticlesClient.get();
        if (maxPerSecond <= 0) return;

        long now = System.currentTimeMillis();

        // Сброс окна каждые 50 мс (1 игровой тик = 50 мс)
        if (now - optimmmod$tickWindowStart >= 50L) {
            optimmmod$addedThisTick = 0;
            optimmmod$tickWindowStart = now;
        }

        // Лимит на тик = maxPerSecond / 20 (20 тиков в секунду)
        int perTickLimit = Math.max(1, maxPerSecond / 20);
        if (++optimmmod$addedThisTick > perTickLimit) {
            ci.cancel();
        }
    }
}
