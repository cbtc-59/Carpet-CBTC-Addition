/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import io.github.cbtc_59.carpetcbtcadditions.order.LevelOrderAccess;
import io.github.cbtc_59.carpetcbtcadditions.order.ReloadOrderHooks;
import io.github.cbtc_59.carpetcbtcadditions.order.ReloadOrderManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Level.class)
public abstract class LevelMixin implements LevelOrderAccess {
    @Shadow
    @Final
    protected List<TickingBlockEntity> blockEntityTickers;

    @Shadow
    @Final
    private List<TickingBlockEntity> pendingBlockEntityTickers;

    @Shadow
    private long subTickCount;

    @Inject(method = "nextSubTickCount", at = @At("HEAD"))
    private void cbtc$syncSubTickCounter(final CallbackInfoReturnable<Long> callbackInfo) {
        final Level self = (Level) (Object) this;
        if (self instanceof ServerLevel serverLevel
                && CarpetCbtcAdditionSettings.scheduledTickOrderFix) {
            ReloadOrderManager.get(serverLevel).syncScheduledTickCounter();
        }
    }

    @Inject(method = "nextSubTickCount", at = @At("RETURN"))
    private void cbtc$observeSubTickOrder(final CallbackInfoReturnable<Long> callbackInfo) {
        final Level self = (Level) (Object) this;
        if (self instanceof ServerLevel serverLevel
                && CarpetCbtcAdditionSettings.scheduledTickOrderFix) {
            ReloadOrderManager.get(serverLevel).observeScheduledTickOrder(callbackInfo.getReturnValue());
        }
    }

    @Inject(method = "addBlockEntityTicker", at = @At("TAIL"))
    private void cbtc$assignBlockEntityOrder(
            final TickingBlockEntity ticker,
            final CallbackInfo callbackInfo
    ) {
        final Level self = (Level) (Object) this;
        if (!(self instanceof ServerLevel serverLevel)
                || !CarpetCbtcAdditionSettings.blockEntityTickOrderFix) {
            return;
        }
        final BlockPos pos = ticker.getPos();
        if (pos != null) {
            ReloadOrderManager.get(serverLevel).ensureBlockEntityOrder(pos);
        }
    }

    @Inject(
            method = "tickBlockEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;addAll(Ljava/util/Collection;)Z",
                    shift = At.Shift.AFTER
            )
    )
    private void cbtc$sortBlockEntityTickersAfterMerge(final CallbackInfo callbackInfo) {
        final Level self = (Level) (Object) this;
        if (self instanceof ServerLevel serverLevel
                && CarpetCbtcAdditionSettings.blockEntityTickOrderFix) {
            ReloadOrderHooks.sortBlockEntityTickOrders(serverLevel);
        }
    }

    @Override
    public List<TickingBlockEntity> cbtc$getBlockEntityTickers() {
        return this.blockEntityTickers;
    }

    @Override
    public List<TickingBlockEntity> cbtc$getPendingBlockEntityTickers() {
        return this.pendingBlockEntityTickers;
    }

    @Override
    public void cbtc$ensureSubTickCount(final long minimum) {
        if (minimum > this.subTickCount) {
            this.subTickCount = minimum;
        }
    }
}
