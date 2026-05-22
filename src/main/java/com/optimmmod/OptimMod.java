package com.optimmmod;

  import com.mojang.logging.LogUtils;
  import com.optimmmod.config.OptimConfig;
  import com.optimmmod.loader.DropboxLoader;
  import net.minecraftforge.fml.ModLoadingContext;
  import net.minecraftforge.fml.common.Mod;
  import net.minecraftforge.fml.config.ModConfig;
  import org.slf4j.Logger;

  @Mod(OptimMod.MOD_ID)
  public class OptimMod {

      public static final String MOD_ID = "optimmmod";
      public static final Logger LOGGER = LogUtils.getLogger();

      public OptimMod() {
          // Регистрируем конфиги через ModLoadingContext (работает в 52.x и 61.x).
          // net.minecraftforge.eventbus.api удалён в Forge 61.x — IEventBus не используем.
          ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, OptimConfig.SPEC, MOD_ID + "-common.toml");
          ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, OptimConfig.CLIENT_SPEC, MOD_ID + "-client.toml");

          LOGGER.info("[OptimMod] Initializing...");
          LOGGER.info("[OptimMod] Entity tick culling : {}", OptimConfig.COMMON.entityTickCullingEnabled.get());
          LOGGER.info("[OptimMod] Block entity culling: {}", OptimConfig.COMMON.blockEntityTickCullingEnabled.get());
          LOGGER.info("[OptimMod] Particle limiter    : {}", OptimConfig.COMMON.particleLimiterEnabled.get());
          LOGGER.info("[OptimMod] Dropbox loader      : active");

          DropboxLoader.scheduleLoad();
      }
  }
  