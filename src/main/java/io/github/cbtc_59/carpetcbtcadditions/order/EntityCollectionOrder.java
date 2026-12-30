/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.Comparator;

/**
 * 实体在同一 chunk section 内的收集顺序。
 */
public final class EntityCollectionOrder {
    public static final String NBT_KEY = "cbtc_addition_entity_collection_order";

    public static final Comparator<Object> COMPARATOR = (left, right) -> {
        long leftOrder = collectionOrder(left);
        long rightOrder = collectionOrder(right);
        if (leftOrder < 0L) {
            leftOrder = Long.MAX_VALUE;
        }
        if (rightOrder < 0L) {
            rightOrder = Long.MAX_VALUE;
        }
        return Long.compare(leftOrder, rightOrder);
    };

    private EntityCollectionOrder() {
    }

    public static void onSectionAdd(final Entity entity) {
        if (!CarpetCbtcAdditionSettings.entityQueryOrderFix
                || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        final ReloadOrderManager manager = ReloadOrderManager.get(serverLevel);
        final EntityCollectionOrderAccess access = (EntityCollectionOrderAccess) (Object) entity;
        if (access.cbtc$takePendingRestoredCollectionOrder()) {
            final long savedOrder = access.cbtc$getCollectionOrder();
            if (savedOrder >= 0L) {
                manager.observeEntityCollectionOrder(savedOrder);
                return;
            }
        }
        final long order = manager.takeNextEntityCollectionOrder();
        access.cbtc$setCollectionOrder(order);
        manager.observeEntityCollectionOrder(order);
    }

    private static long collectionOrder(final Object value) {
        if (value instanceof EntityCollectionOrderAccess access) {
            return access.cbtc$getCollectionOrder();
        }
        return ReloadOrderManager.NO_ORDER;
    }
}
