package io.github.dennisochulor.tickrate.mixin.chunk;

import net.minecraft.server.ServerTickRateManager;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(ChunkMap.class)
public class ChunkMapMixin {
    @Shadow @Final private ServerLevel level;

    @Redirect(method = "collectSpawningChunks", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private <E> boolean collectSpawningChunks(List<E> list, E e) {
        ServerTickRateManager tickManager = (ServerTickRateManager) level.tickRateManager();
        LevelChunk chunk = (LevelChunk) e;
        if (tickManager.tickRate$shouldTickChunk(chunk))
            return list.add(e);
        else return false;
    }

}
