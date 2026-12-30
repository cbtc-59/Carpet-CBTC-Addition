/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import io.github.cbtc_59.carpetcbtcadditions.order.BlockEventOrderHooks;
import io.github.cbtc_59.carpetcbtcadditions.order.ReloadOrderHooks;
import io.github.cbtc_59.carpetcbtcadditions.order.ReloadOrderManager;
import io.github.cbtc_59.carpetcbtcadditions.order.ServerLevelOrderAccess;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin implements ServerLevelOrderAccess {
    @Unique
    private ReloadOrderManager cbtc$orderManager;

    @Unique
    private boolean cbtc$blockEventRuleWasEnabled;

    @Unique
    private List<BlockEventData> cbtc$blockEventsBeforeTick;

    @Shadow
    @Final
    private ObjectLinkedOpenHashSet<BlockEventData> blockEvents;

    @Unique
    private void cbtc$prepareBlockEvents() {
        final ServerLevel serverLevel = (ServerLevel) (Object) this;
        if (CarpetCbtcAdditionSettings.blockEventQueueFix) {
            this.cbtc$blockEventRuleWasEnabled = true;
            BlockEventOrderHooks.restoreIfNeeded(serverLevel, this.blockEvents);
        } else if (this.cbtc$blockEventRuleWasEnabled) {
            BlockEventOrderHooks.clearSavedIfDisabled(serverLevel);
            this.cbtc$blockEventRuleWasEnabled = false;
        }
    }

    @Inject(method = "runBlockEvents", at = @At("HEAD"))
    private void cbtc$restoreBlockEventsBeforeTick(final CallbackInfo callbackInfo) {
        this.cbtc$prepareBlockEvents();
        this.cbtc$blockEventsBeforeTick = new ArrayList<>(this.blockEvents);
    }

    @Inject(method = "runBlockEvents", at = @At("RETURN"))
    private void cbtc$saveBlockEventsAfterTick(final CallbackInfo callbackInfo) {
        if (CarpetCbtcAdditionSettings.blockEventQueueFix) {
            if (this.cbtc$blockEventsBeforeTick != null) {
                BlockEventOrderHooks.restoreRelativeOrder(this.blockEvents, this.cbtc$blockEventsBeforeTick);
            }
            BlockEventOrderHooks.save((ServerLevel) (Object) this, this.blockEvents);
        }
        this.cbtc$blockEventsBeforeTick = null;
    }

    @Inject(method = "blockEvent", at = @At("HEAD"))
    private void cbtc$restoreBlockEventsBeforeAdd(
            final BlockPos pos,
            final Block block,
            final int paramA,
            final int paramB,
            final CallbackInfo callbackInfo
    ) {
        this.cbtc$prepareBlockEvents();
    }

    @Inject(method = "blockEvent", at = @At("TAIL"))
    private void cbtc$saveBlockEventsAfterAdd(
            final BlockPos pos,
            final Block block,
            final int paramA,
            final int paramB,
            final CallbackInfo callbackInfo
    ) {
        if (CarpetCbtcAdditionSettings.blockEventQueueFix) {
            BlockEventOrderHooks.save((ServerLevel) (Object) this, this.blockEvents);
        }
    }

    @Inject(method = "clearBlockEvents", at = @At("HEAD"))
    private void cbtc$restoreBlockEventsBeforeClear(
            final BoundingBox box,
            final CallbackInfo callbackInfo
    ) {
        this.cbtc$prepareBlockEvents();
    }

    @Inject(method = "clearBlockEvents", at = @At("TAIL"))
    private void cbtc$saveBlockEventsAfterClear(
            final BoundingBox box,
            final CallbackInfo callbackInfo
    ) {
        if (CarpetCbtcAdditionSettings.blockEventQueueFix) {
            BlockEventOrderHooks.save((ServerLevel) (Object) this, this.blockEvents);
        }
    }

    @Override
    public ReloadOrderManager cbtc$getOrCreateOrderManager() {
        if (this.cbtc$orderManager == null) {
            this.cbtc$orderManager = new ReloadOrderManager((ServerLevel) (Object) this);
        }
        return this.cbtc$orderManager;
    }

    @Override
    public ReloadOrderManager cbtc$peekOrderManager() {
        return this.cbtc$orderManager;
    }

    @Inject(method = "unload", at = @At("HEAD"))
    private void cbtc$removeChunkOrders(final LevelChunk chunk, final CallbackInfo callbackInfo) {
        final ServerLevel serverLevel = (ServerLevel) (Object) this;
        if (CarpetCbtcAdditionSettings.blockEntityTickOrderFix
                || CarpetCbtcAdditionSettings.gameEventListenerOrderFix) {
            ReloadOrderHooks.removeChunkBlockEntityOrders(serverLevel, chunk);
        }
        if (CarpetCbtcAdditionSettings.chunkTickOrderFix) {
            final ReloadOrderManager manager = ((ServerLevelOrderAccess) serverLevel).cbtc$peekOrderManager();
            if (manager != null) {
                manager.removeChunkTickOrder(chunk.getPos());
            }
        }
    }
}
