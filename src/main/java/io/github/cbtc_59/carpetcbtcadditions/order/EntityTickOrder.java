/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;

public final class EntityTickOrder {
    public static final String NBT_KEY = "cbtc_addition_entity_tick_order";

    private EntityTickOrder() {
    }

    public static boolean isTracked(final Entity entity) {
        return entity instanceof AbstractMinecart || entity instanceof ItemEntity;
    }
}
