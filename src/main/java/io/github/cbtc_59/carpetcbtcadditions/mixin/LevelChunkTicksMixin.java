/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import io.github.cbtc_59.carpetcbtcadditions.order.ReloadOrderManager;
import io.github.cbtc_59.carpetcbtcadditions.order.ScheduledTickContainerOrderAccess;
import io.github.cbtc_59.carpetcbtcadditions.order.TickOrderKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.SavedTick;
import net.minecraft.world.ticks.ScheduledTick;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(value = LevelChunkTicks.class, priority = 1500)
public abstract class LevelChunkTicksMixin<T> implements ScheduledTickContainerOrderAccess {
    @Shadow
    private List<SavedTick<T>> pendingTicks;

    @Unique
    private ServerLevel cbtc$serverLevel;

    @Unique
    private long[] cbtc$savedOrders;

    @Unique
    private int cbtc$unpackIndex;

    @Unique
    private Map<TickOrderKey, Long> cbtc$restoredPendingOrders = Collections.emptyMap();

    @Override
    public void cbtc$setServerLevel(final ServerLevel serverLevel) {
        this.cbtc$serverLevel = serverLevel;
    }

    @Override
    public void cbtc$setSavedOrders(final long[] savedOrders) {
        this.cbtc$savedOrders = savedOrders;
        if (savedOrders == null || this.pendingTicks == null) {
            this.cbtc$restoredPendingOrders = Collections.emptyMap();
            return;
        }
        final Map<TickOrderKey, Long> restoredOrders = new HashMap<>();
        final int count = Math.min(savedOrders.length, this.pendingTicks.size());
        for (int index = 0; index < count; index++) {
            final long order = savedOrders[index];
            if (order < 0L) {
                continue;
            }
            final SavedTick<T> savedTick = this.pendingTicks.get(index);
            restoredOrders.put(new TickOrderKey(savedTick.type(), savedTick.pos().asLong()), order);
        }
        this.cbtc$restoredPendingOrders = restoredOrders;
    }

    @Override
    public Map<TickOrderKey, Long> cbtc$getRestoredPendingOrders() {
        return this.cbtc$restoredPendingOrders;
    }

    @Inject(method = "unpack", at = @At("HEAD"))
    private void cbtc$beginUnpack(final long gameTime, final CallbackInfo callbackInfo) {
        this.cbtc$unpackIndex = 0;
    }

    @Redirect(
            method = "unpack",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/ticks/SavedTick;unpack(JJ)Lnet/minecraft/world/ticks/ScheduledTick;"
            )
    )
    private ScheduledTick<T> cbtc$unpackWithSavedOrder(
            final SavedTick<T> savedTick,
            final long gameTime,
            final long originalOrder
    ) {
        final int index = this.cbtc$unpackIndex++;
        if (!CarpetCbtcAdditionSettings.scheduledTickOrderFix) {
            return savedTick.unpack(gameTime, originalOrder);
        }

        long order = originalOrder;
        if (this.cbtc$savedOrders != null
                && index < this.cbtc$savedOrders.length
                && this.cbtc$savedOrders[index] >= 0L) {
            order = this.cbtc$savedOrders[index];
            if (this.cbtc$serverLevel != null) {
                ReloadOrderManager.get(this.cbtc$serverLevel).observeScheduledTickOrder(order);
            }
        } else if (this.cbtc$serverLevel != null) {
            order = this.cbtc$serverLevel.nextSubTickCount();
        }
        return savedTick.unpack(gameTime, order);
    }

    @Inject(method = "unpack", at = @At("RETURN"))
    private void cbtc$finishUnpack(final long gameTime, final CallbackInfo callbackInfo) {
        this.cbtc$savedOrders = null;
        this.cbtc$restoredPendingOrders = Collections.emptyMap();
    }
}
