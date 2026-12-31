/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

import net.minecraft.server.level.ServerLevel;

import java.util.Map;

public interface ScheduledTickContainerOrderAccess {
    long NO_DEADLINE = Long.MIN_VALUE;

    void cbtc$setServerLevel(ServerLevel serverLevel);

    void cbtc$setSavedOrders(long[] savedOrders);

    void cbtc$setSavedDeadlines(long[] savedDeadlines);

    Map<TickOrderKey, Long> cbtc$getRestoredPendingOrders();

    Map<TickOrderKey, Long> cbtc$getRestoredPendingDeadlines();
}
