/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import io.github.cbtc_59.carpetcbtcadditions.order.EntityOrderAccess;
import io.github.cbtc_59.carpetcbtcadditions.order.EntityTickOrder;
import io.github.cbtc_59.carpetcbtcadditions.order.ReloadOrderManager;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityTickList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mixin(value = EntityTickList.class, priority = 1500)
public abstract class EntityTickListMixin {
    @Shadow
    private Int2ObjectMap<Entity> active;

    @Shadow
    private void ensureActiveIsNotIterated() {
        throw new AssertionError();
    }

    @Inject(method = "add", at = @At("TAIL"))
    private void cbtc$assignAndRestoreEntityOrder(
            final Entity entity,
            final CallbackInfo callbackInfo
    ) {
        if (!(entity.level() instanceof ServerLevel serverLevel)
                || !EntityTickOrder.isTracked(entity)) {
            return;
        }
        final EntityOrderAccess access = (EntityOrderAccess) (Object) entity;
        if (!CarpetCbtcAdditionSettings.minecartItemTickOrderFix) {
            access.cbtc$takePendingRestoredEntityOrder();
            return;
        }
        final ReloadOrderManager manager = ReloadOrderManager.get(serverLevel);
        access.cbtc$takePendingRestoredEntityOrder();
        // 离开再进入可 tick 范围时不会重读 NBT，已有顺序号也需要继续复用。
        long order = access.cbtc$getEntityTickOrder();
        final boolean shouldSort;
        if (order < 0L) {
            order = manager.takeNextEntityTickOrder();
            access.cbtc$setEntityTickOrder(order);
            shouldSort = false;
        } else {
            shouldSort = true;
        }
        manager.observeEntityTickOrder(order);
        if (shouldSort) {
            this.cbtc$sortTrackedEntitySlots();
        }
    }

    private void cbtc$sortTrackedEntitySlots() {
        int trackedCount = 0;
        long previousOrder = Long.MIN_VALUE;
        boolean sorted = true;
        for (Entity entity : this.active.values()) {
            if (!EntityTickOrder.isTracked(entity)) {
                continue;
            }
            final EntityOrderAccess access = (EntityOrderAccess) (Object) entity;
            final long order = access.cbtc$getEntityTickOrder();
            if (order < 0L) {
                continue;
            }
            if (order < previousOrder) {
                sorted = false;
            }
            previousOrder = order;
            trackedCount++;
        }
        if (trackedCount < 2 || sorted) {
            return;
        }

        this.ensureActiveIsNotIterated();
        final int size = this.active.size();

        final int[] keys = new int[size];
        final Entity[] values = new Entity[size];
        final List<Integer> trackedIndices = new ArrayList<>(trackedCount);
        final List<Entity> trackedEntities = new ArrayList<>(trackedCount);
        int index = 0;
        for (Int2ObjectMap.Entry<Entity> entry : this.active.int2ObjectEntrySet()) {
            final Entity entity = entry.getValue();
            keys[index] = entry.getIntKey();
            values[index] = entity;
            if (EntityTickOrder.isTracked(entity)) {
                final EntityOrderAccess access = (EntityOrderAccess) (Object) entity;
                if (access.cbtc$getEntityTickOrder() >= 0L) {
                    trackedIndices.add(index);
                    trackedEntities.add(entity);
                }
            }
            index++;
        }

        trackedEntities.sort(Comparator.comparingLong(
                trackedEntity -> ((EntityOrderAccess) (Object) trackedEntity)
                        .cbtc$getEntityTickOrder()
        ));
        for (int trackedIndex = 0; trackedIndex < trackedIndices.size(); trackedIndex++) {
            final int slot = trackedIndices.get(trackedIndex);
            final Entity entity = trackedEntities.get(trackedIndex);
            keys[slot] = entity.getId();
            values[slot] = entity;
        }

        final Int2ObjectLinkedOpenHashMap<Entity> reordered =
                new Int2ObjectLinkedOpenHashMap<>(size);
        for (int slot = 0; slot < size; slot++) {
            reordered.put(keys[slot], values[slot]);
        }
        this.active = reordered;
    }
}
