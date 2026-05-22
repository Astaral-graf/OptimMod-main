package com.optimmmod.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class DistanceUtil {

    /**
     * Возвращает квадрат расстояния до ближайшего игрока на сервере.
     * Используется вместо distanceToNearestPlayer для избежания sqrt (дешевле).
     */
    public static double distanceToNearestPlayerSq(Entity entity) {
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return Double.MAX_VALUE;
        }
        List<ServerPlayer> players = serverLevel.players();
        if (players.isEmpty()) return Double.MAX_VALUE;

        double minDistSq = Double.MAX_VALUE;
        Vec3 pos = entity.position();
        for (ServerPlayer player : players) {
            double d = player.position().distanceToSqr(pos);
            if (d < minDistSq) minDistSq = d;
        }
        return minDistSq;
    }
}