package io.github.dennisochulor.tickrate.mixin.core;

import net.minecraft.server.ServerTickRateManager;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
abstract class ServerEntityMixin {
    @Shadow @Final private Entity entity;
    @Shadow @Final private ServerLevel level;

    /**
     * This relates to MC-76973
     * Logically, this should apply uniformly to all entities, but for some unknown reason only projectiles/items
     * work properly with this. Other entities will become noticeably less smooth at low TPS. Hence the
     * distinction below is required. Sigh.
     */
    @Inject(method = "sendChanges", at = @At("HEAD"), cancellable = true)
    private void sendChanges(CallbackInfo ci) {
        if (entity instanceof Projectile || entity instanceof ItemEntity) {
            ServerTickRateManager tickManager = (ServerTickRateManager) level.tickRateManager();
            if (!tickManager.tickRate$shouldTickEntity(entity)) {
                ci.cancel();
            }
        }
    }
}
