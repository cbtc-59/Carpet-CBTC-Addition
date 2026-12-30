/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

import net.minecraft.world.level.block.entity.TickingBlockEntity;

import java.util.List;

public interface LevelOrderAccess {
    List<TickingBlockEntity> cbtc$getBlockEntityTickers();

    List<TickingBlockEntity> cbtc$getPendingBlockEntityTickers();

    void cbtc$ensureSubTickCount(long minimum);
}
