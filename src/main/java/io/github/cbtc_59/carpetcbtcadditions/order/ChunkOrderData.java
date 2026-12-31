/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

/**
 * 区块额外保存的重载顺序数据。
 */
public record ChunkOrderData(
        long[] blockTickOrders,
        long[] blockTickDeadlines,
        long[] fluidTickOrders,
        long[] fluidTickDeadlines,
        long[] blockEntityPositions,
        long[] blockEntityOrders,
        long chunkTickOrder
) {
    public boolean hasBlockEntityOrders() {
        return blockEntityPositions != null
                && blockEntityOrders != null
                && blockEntityPositions.length == blockEntityOrders.length;
    }
}
