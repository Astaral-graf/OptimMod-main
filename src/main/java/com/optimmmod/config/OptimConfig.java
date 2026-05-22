package com.optimmmod.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class OptimConfig {

    public static final Common COMMON;
    public static final ForgeConfigSpec SPEC;

    public static final Client CLIENT;
    public static final ForgeConfigSpec CLIENT_SPEC;

    static {
        Pair<Common, ForgeConfigSpec> commonPair = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON = commonPair.getLeft();
        SPEC = commonPair.getRight();

        Pair<Client, ForgeConfigSpec> clientPair = new ForgeConfigSpec.Builder().configure(Client::new);
        CLIENT = clientPair.getLeft();
        CLIENT_SPEC = clientPair.getRight();
    }

    public static class Common {

        // ── Entity Tick Culling ──────────────────────────────────────────
        public final ForgeConfigSpec.BooleanValue entityTickCullingEnabled;
        public final ForgeConfigSpec.IntValue entityTickCullingRange;
        public final ForgeConfigSpec.IntValue entityTickReductionFactor;

        // ── Block Entity Tick Culling ────────────────────────────────────
        public final ForgeConfigSpec.BooleanValue blockEntityTickCullingEnabled;
        public final ForgeConfigSpec.IntValue blockEntityTickCullingRange;
        public final ForgeConfigSpec.IntValue blockEntityTickReductionFactor;

        // ── Particle Limiter (серверный флаг) ────────────────────────────
        public final ForgeConfigSpec.BooleanValue particleLimiterEnabled;

        // ── Mob Spawn Optimization ───────────────────────────────────────
        public final ForgeConfigSpec.BooleanValue mobSpawnOptimizationEnabled;
        public final ForgeConfigSpec.IntValue mobSpawnCheckInterval;

        Common(ForgeConfigSpec.Builder builder) {
            builder.comment("OptimMod Common Configuration").push("optimmmod");

            builder.comment("Entity Tick Culling").push("entity_culling");
            entityTickCullingEnabled = builder
                .comment("Снижать частоту тиков сущностей вдали от игроков.")
                .define("enabled", true);
            entityTickCullingRange = builder
                .comment("Дальность в блоках, после которой entity тикается реже.")
                .defineInRange("culling_range", 64, 16, 256);
            entityTickReductionFactor = builder
                .comment("Тикать каждые N тиков для далёких сущностей.")
                .defineInRange("reduction_factor", 4, 2, 20);
            builder.pop();

            builder.comment("Block Entity Tick Culling").push("block_entity_culling");
            blockEntityTickCullingEnabled = builder
                .comment("Снижать частоту тиков BlockEntity (сундуки, печи) вдали.")
                .define("enabled", true);
            blockEntityTickCullingRange = builder
                .comment("Дальность в блоках.")
                .defineInRange("culling_range", 48, 16, 128);
            blockEntityTickReductionFactor = builder
                .comment("Тикать каждые N тиков.")
                .defineInRange("reduction_factor", 8, 2, 20);
            builder.pop();

            builder.comment("Particle Limiter").push("particle_limiter");
            particleLimiterEnabled = builder
                .comment("Ограничивать количество частиц.")
                .define("enabled", true);
            builder.pop();

            builder.comment("Mob Spawn Optimization").push("mob_spawn");
            mobSpawnOptimizationEnabled = builder
                .comment("Оптимизировать проверки спавна мобов.")
                .define("enabled", true);
            mobSpawnCheckInterval = builder
                .comment("Проверять спавн каждые N тиков.")
                .defineInRange("check_interval", 3, 1, 20);
            builder.pop();

            builder.pop();
        }
    }

    public static class Client {
        public final ForgeConfigSpec.BooleanValue entityRenderCullingEnabled;
        public final ForgeConfigSpec.IntValue entityRenderCullingRange;
        public final ForgeConfigSpec.BooleanValue particleRenderLimiterEnabled;
        public final ForgeConfigSpec.IntValue maxParticlesClient;
        public final ForgeConfigSpec.BooleanValue frustumCullingEnabled;

        Client(ForgeConfigSpec.Builder builder) {
            builder.comment("OptimMod Client Configuration").push("optimmmod_client");

            builder.comment("Entity Render Culling").push("entity_render_culling");
            entityRenderCullingEnabled = builder
                .define("enabled", true);
            entityRenderCullingRange = builder
                .defineInRange("render_range", 128, 32, 512);
            builder.pop();

            builder.comment("Client Particle Limiter").push("particle_limiter");
            particleRenderLimiterEnabled = builder
                .define("enabled", true);
            maxParticlesClient = builder
                .defineInRange("max_particles", 4000, 100, 20000);
            builder.pop();

            builder.comment("Frustum Culling").push("frustum_culling");
            frustumCullingEnabled = builder
                .define("enabled", true);
            builder.pop();

            builder.pop();
        }
    }
}
