package com.optimmmod.mixin;

  import net.minecraft.server.level.ServerLevel;
  import org.spongepowered.asm.mixin.Mixin;

  /**
   * ServerLevelMixin — точка расширения для серверного уровня.
   * Block entity tick culling реализован в LevelBlockEntityMixin
   * через @Redirect на Level.tickBlockEntities().
   */
  @Mixin(ServerLevel.class)
  public abstract class ServerLevelMixin {
  }
  