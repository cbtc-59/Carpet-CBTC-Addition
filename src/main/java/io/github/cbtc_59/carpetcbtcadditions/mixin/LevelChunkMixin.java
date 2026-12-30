/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import io.github.cbtc_59.carpetcbtcadditions.order.ChunkOrderAccess;
import io.github.cbtc_59.carpetcbtcadditions.order.ChunkOrderData;
import io.github.cbtc_59.carpetcbtcadditions.order.OrderSerialization;
import io.github.cbtc_59.carpetcbtcadditions.order.ReloadOrderHooks;
import io.github.cbtc_59.carpetcbtcadditions.order.ScheduledTickContainerOrderAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {
    @Shadow
    @Final
    private Level level;

    @Inject(method = "<init>*", at = @At("RETURN"))
    private void cbtc$attachServerLevelToTickContainers(final CallbackInfo callbackInfo) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        final LevelChunk levelChunk = (LevelChunk) (Object) this;
        ((ScheduledTickContainerOrderAccess) levelChunk.getBlockTicks())
                .cbtc$setServerLevel(serverLevel);
        ((ScheduledTickContainerOrderAccess) levelChunk.getFluidTicks())
                .cbtc$setServerLevel(serverLevel);
    }

    @Inject(
            method = "<init>(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ProtoChunk;Lnet/minecraft/world/level/chunk/LevelChunk$PostLoadProcessor;)V",
            at = @At("RETURN")
    )
    private void cbtc$copyOrdersFromProtoChunk(
            final ServerLevel serverLevel,
            final ProtoChunk protoChunk,
            final LevelChunk.PostLoadProcessor postLoadProcessor,
            final CallbackInfo callbackInfo
    ) {
        final ChunkOrderData orderData = ((ChunkOrderAccess) protoChunk).cbtc$getOrderData();
        if (orderData != null) {
            OrderSerialization.attachToLevelChunk((LevelChunk) (Object) this, orderData);
        }
    }

    @Inject(method = "registerAllBlockEntitiesAfterLevelLoad", at = @At("RETURN"))
    private void cbtc$restoreBlockEntityOrders(final CallbackInfo callbackInfo) {
        if (!(this.level instanceof ServerLevel serverLevel)
                || !CarpetCbtcAdditionSettings.blockEntityTickOrderFix) {
            return;
        }
        final ChunkOrderData orderData = ((ChunkOrderAccess) (Object) this).cbtc$getOrderData();
        ReloadOrderHooks.applySavedBlockEntityOrdersAndSort(serverLevel, orderData);
    }

    @Redirect(
            method = "registerAllBlockEntitiesAfterLevelLoad",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Collection;forEach(Ljava/util/function/Consumer;)V"
            )
    )
    private void cbtc$forEachBlockEntityInOrder(
            final Collection<BlockEntity> blockEntities,
            final Consumer<BlockEntity> consumer
    ) {
        if (!(this.level instanceof ServerLevel serverLevel)
                || !CarpetCbtcAdditionSettings.gameEventListenerOrderFix) {
            blockEntities.forEach(consumer);
            return;
        }
        final ChunkOrderData orderData = ((ChunkOrderAccess) (Object) this).cbtc$getOrderData();
        final List<BlockEntity> ordered = ReloadOrderHooks.orderBlockEntitiesForRegistration(
                serverLevel,
                orderData,
                blockEntities
        );
        ordered.forEach(consumer);
    }

    @Inject(method = "removeBlockEntityTicker", at = @At("HEAD"))
    private void cbtc$removeBlockEntityOrder(
            final BlockPos pos,
            final CallbackInfo callbackInfo
    ) {
        if (this.level instanceof ServerLevel serverLevel
                && CarpetCbtcAdditionSettings.blockEntityTickOrderFix) {
            ReloadOrderHooks.removeBlockEntityOrder(serverLevel, pos);
        }
    }
}
