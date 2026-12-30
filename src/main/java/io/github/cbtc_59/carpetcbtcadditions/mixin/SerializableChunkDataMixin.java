/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.order.ChunkOrderData;
import io.github.cbtc_59.carpetcbtcadditions.order.OrderSerialization;
import io.github.cbtc_59.carpetcbtcadditions.order.SerializableChunkDataOrderAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SerializableChunkData.class)
public abstract class SerializableChunkDataMixin implements SerializableChunkDataOrderAccess {
    @Unique
    private ChunkOrderData cbtc$orderData;

    @Override
    public ChunkOrderData cbtc$getOrderData() {
        return this.cbtc$orderData;
    }

    @Override
    public void cbtc$setOrderData(final ChunkOrderData orderData) {
        this.cbtc$orderData = orderData;
    }

    @Inject(method = "parse", at = @At("RETURN"))
    private static void cbtc$readOrderData(
            final LevelHeightAccessor level,
            final PalettedContainerFactory containerFactory,
            final CompoundTag tag,
            final CallbackInfoReturnable<SerializableChunkData> callbackInfo
    ) {
        final SerializableChunkData chunkData = callbackInfo.getReturnValue();
        if (chunkData == null) {
            return;
        }
        final ChunkOrderData orderData = OrderSerialization.readFromTag(tag, chunkData);
        if (orderData != null) {
            ((SerializableChunkDataOrderAccess) (Object) chunkData).cbtc$setOrderData(orderData);
        }
    }

    @Inject(method = "read", at = @At("RETURN"))
    private void cbtc$attachOrderData(
            final ServerLevel level,
            final PoiManager poiManager,
            final RegionStorageInfo storageInfo,
            final ChunkPos chunkPos,
            final CallbackInfoReturnable<ProtoChunk> callbackInfo
    ) {
        if (this.cbtc$orderData != null) {
            OrderSerialization.attachToChunk(callbackInfo.getReturnValue(), this.cbtc$orderData);
        }
    }

    @Inject(method = "copyOf", at = @At("RETURN"))
    private static void cbtc$collectOrderData(
            final ServerLevel level,
            final ChunkAccess chunk,
            final CallbackInfoReturnable<SerializableChunkData> callbackInfo
    ) {
        final SerializableChunkData chunkData = callbackInfo.getReturnValue();
        final ChunkOrderData orderData = OrderSerialization.collectForSave(level, chunk, chunkData);
        if (orderData != null) {
            ((SerializableChunkDataOrderAccess) (Object) chunkData).cbtc$setOrderData(orderData);
        }
    }

    @Inject(method = "write", at = @At("RETURN"))
    private void cbtc$writeOrderData(final CallbackInfoReturnable<CompoundTag> callbackInfo) {
        OrderSerialization.writeToTag(callbackInfo.getReturnValue(), this.cbtc$orderData);
    }
}
