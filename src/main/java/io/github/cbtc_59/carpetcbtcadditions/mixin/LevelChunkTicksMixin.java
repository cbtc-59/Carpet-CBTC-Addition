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
    private long[] cbtc$savedDeadlines;

    @Unique
    private int cbtc$unpackIndex;

    @Unique
    private Map<TickOrderKey, Long> cbtc$restoredPendingOrders = Collections.emptyMap();

    @Unique
    private Map<TickOrderKey, Long> cbtc$restoredPendingDeadlines = Collections.emptyMap();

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
    public void cbtc$setSavedDeadlines(final long[] savedDeadlines) {
        this.cbtc$savedDeadlines = savedDeadlines;
        if (savedDeadlines == null || this.pendingTicks == null) {
            this.cbtc$restoredPendingDeadlines = Collections.emptyMap();
            return;
        }
        final Map<TickOrderKey, Long> restoredDeadlines = new HashMap<>();
        final int count = Math.min(savedDeadlines.length, this.pendingTicks.size());
        for (int index = 0; index < count; index++) {
            final long deadline = savedDeadlines[index];
            if (deadline == ScheduledTickContainerOrderAccess.NO_DEADLINE) {
                continue;
            }
            final SavedTick<T> savedTick = this.pendingTicks.get(index);
            restoredDeadlines.put(new TickOrderKey(savedTick.type(), savedTick.pos().asLong()), deadline);
        }
        this.cbtc$restoredPendingDeadlines = restoredDeadlines;
    }

    @Override
    public Map<TickOrderKey, Long> cbtc$getRestoredPendingOrders() {
        return this.cbtc$restoredPendingOrders;
    }

    @Override
    public Map<TickOrderKey, Long> cbtc$getRestoredPendingDeadlines() {
        return this.cbtc$restoredPendingDeadlines;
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
        final boolean orderFixEnabled = CarpetCbtcAdditionSettings.scheduledTickOrderFix;
        final boolean hasSavedDeadline = CarpetCbtcAdditionSettings.scheduledTickTimelineFix
                && this.cbtc$savedDeadlines != null
                && index < this.cbtc$savedDeadlines.length
                && this.cbtc$savedDeadlines[index] != ScheduledTickContainerOrderAccess.NO_DEADLINE;
        if (!orderFixEnabled && !hasSavedDeadline) {
            return savedTick.unpack(gameTime, originalOrder);
        }

        long order = originalOrder;
        if (orderFixEnabled) {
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
        }
        if (hasSavedDeadline) {
            return new ScheduledTick<>(
                    savedTick.type(),
                    savedTick.pos(),
                    this.cbtc$savedDeadlines[index],
                    savedTick.priority(),
                    order
            );
        }
        return savedTick.unpack(gameTime, order);
    }

    @Inject(method = "unpack", at = @At("RETURN"))
    private void cbtc$finishUnpack(final long gameTime, final CallbackInfo callbackInfo) {
        this.cbtc$savedOrders = null;
        this.cbtc$savedDeadlines = null;
        this.cbtc$restoredPendingOrders = Collections.emptyMap();
        this.cbtc$restoredPendingDeadlines = Collections.emptyMap();
    }
}
