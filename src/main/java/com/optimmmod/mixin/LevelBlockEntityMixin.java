package com.optimmmod.mixin;

import com.optimmmod.config.OptimConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(Level.class)
public abstract class LevelBlockEntityMixin {

    @Redirect(
        method = "tickBlockEntities",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/BlockEntityTicker;tick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;)V"
        ),
        require = 0
    )
    private <T extends BlockEntity> void optimmmod$redirectBlockEntityTick(
            BlockEntityTicker<T> ticker,
            Level level,
            BlockPos pos,
            BlockState state,
            T blockEntity) {

        if (level.isClientSide()
                || !(level instanceof ServerLevel serverLevel)
                || !OptimConfig.COMMON.blockEntityTickCullingEnabled.get()) {
            ticker.tick(level, pos, state, blockEntity);
            return;
        }

        int factor = OptimConfig.COMMON.blockEntityTickReductionFactor.get();

        if (factor <= 1 || level.getGameTime() % factor == 0) {
            ticker.tick(level, pos, state, blockEntity);
            return;
        }

        double rangeSq = Math.pow(OptimConfig.COMMON.blockEntityTickCullingRange.get(), 2);
        double bx = pos.getX() + 0.5, by = pos.getY() + 0.5, bz = pos.getZ() + 0.5;
        List<ServerPlayer> players = serverLevel.players();

        for (ServerPlayer player : players) {
            Vec3 p = player.position();
            double dx = p.x - bx, dy = p.y - by, dz = p.z - bz;
            if (dx * dx + dy * dy + dz * dz <= rangeSq) {
                ticker.tick(level, pos, state, blockEntity);
                return;
            }
        }
        // Далеко от всех игроков — тик пропущен
    }
}
