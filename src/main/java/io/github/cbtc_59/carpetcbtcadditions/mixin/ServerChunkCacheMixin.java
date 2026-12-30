/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import io.github.cbtc_59.carpetcbtcadditions.order.ReloadOrderManager;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

@Mixin(ServerChunkCache.class)
public abstract class ServerChunkCacheMixin {
    @Shadow
    @Final
    private ServerLevel level;

    @Redirect(
            method = "tickChunks(Lnet/minecraft/util/profiling/ProfilerFiller;J)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ChunkMap;forEachBlockTickingChunk(Ljava/util/function/Consumer;)V"
            )
    )
    private void cbtc$tickBlockTickingChunksInOrder(
            final ChunkMap chunkMap,
            final Consumer<LevelChunk> consumer
    ) {
        if (!CarpetCbtcAdditionSettings.chunkTickOrderFix) {
            chunkMap.forEachBlockTickingChunk(consumer);
            return;
        }
        final List<LevelChunk> chunks = new ArrayList<>();
        chunkMap.forEachBlockTickingChunk(chunks::add);
        if (chunks.isEmpty()) {
            return;
        }
        final ReloadOrderManager manager = ReloadOrderManager.get(this.level);
        for (LevelChunk chunk : chunks) {
            if (manager.getChunkTickOrder(chunk.getPos()) == ReloadOrderManager.NO_ORDER) {
                manager.ensureChunkTickOrder(chunk.getPos());
                chunk.markUnsaved();
            }
        }
        if (chunks.size() > 1) {
            chunks.sort(Comparator.comparingLong(
                    chunk -> manager.getChunkTickOrder(chunk.getPos())
            ));
        }
        for (LevelChunk chunk : chunks) {
            consumer.accept(chunk);
        }
    }
}
