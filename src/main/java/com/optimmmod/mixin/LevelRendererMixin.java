package com.optimmmod.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Placeholder — entity render culling reserved for future implementation.
 * The render pipeline in Forge 1.21.1 requires a different hook point.
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
}
