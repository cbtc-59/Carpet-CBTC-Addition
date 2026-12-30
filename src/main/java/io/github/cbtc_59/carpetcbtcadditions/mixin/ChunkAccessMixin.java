/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.order.ChunkOrderAccess;
import io.github.cbtc_59.carpetcbtcadditions.order.ChunkOrderData;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ChunkAccess.class)
public abstract class ChunkAccessMixin implements ChunkOrderAccess {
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
}
