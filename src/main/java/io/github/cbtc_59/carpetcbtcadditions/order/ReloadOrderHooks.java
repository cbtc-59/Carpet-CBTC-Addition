/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * 方块实体 tick 列表的恢复与排序逻辑。
 */
public final class ReloadOrderHooks {
    private ReloadOrderHooks() {
    }

    public static void ensureBlockEntityTickOrders(final ServerLevel level) {
        if (!CarpetCbtcAdditionSettings.blockEntityTickOrderFix) {
            return;
        }
        final LevelOrderAccess levelAccess = (LevelOrderAccess) level;
        final ReloadOrderManager manager = ReloadOrderManager.get(level);
        assignMissingOrders(manager, levelAccess.cbtc$getBlockEntityTickers());
        assignMissingOrders(manager, levelAccess.cbtc$getPendingBlockEntityTickers());
    }

    public static void sortBlockEntityTickOrders(final ServerLevel level) {
        if (!CarpetCbtcAdditionSettings.blockEntityTickOrderFix) {
            return;
        }
        final LevelOrderAccess levelAccess = (LevelOrderAccess) level;
        final ReloadOrderManager manager = ReloadOrderManager.get(level);
        final List<TickingBlockEntity> tickers = levelAccess.cbtc$getBlockEntityTickers();
        final List<TickingBlockEntity> pendingTickers = levelAccess.cbtc$getPendingBlockEntityTickers();
        assignMissingOrders(manager, tickers);
        assignMissingOrders(manager, pendingTickers);
        sortByStoredOrder(manager, tickers);
        sortByStoredOrder(manager, pendingTickers);
    }

    public static void applySavedBlockEntityOrdersAndSort(
            final ServerLevel level,
            final ChunkOrderData data
    ) {
        if (!CarpetCbtcAdditionSettings.blockEntityTickOrderFix) {
            return;
        }
        final LevelOrderAccess levelAccess = (LevelOrderAccess) level;
        final ReloadOrderManager manager = ReloadOrderManager.get(level);
        final List<TickingBlockEntity> tickers = levelAccess.cbtc$getBlockEntityTickers();
        final List<TickingBlockEntity> pendingTickers = levelAccess.cbtc$getPendingBlockEntityTickers();

        if (data != null && data.hasBlockEntityOrders()) {
            final Long2LongOpenHashMap savedOrders = new Long2LongOpenHashMap();
            savedOrders.defaultReturnValue(ReloadOrderManager.NO_ORDER);
            final int count = Math.min(
                    data.blockEntityPositions().length,
                    data.blockEntityOrders().length
            );
            for (int index = 0; index < count; index++) {
                final long order = data.blockEntityOrders()[index];
                if (order >= 0L) {
                    savedOrders.put(data.blockEntityPositions()[index], order);
                }
            }
            applySavedOrders(manager, savedOrders, tickers);
            applySavedOrders(manager, savedOrders, pendingTickers);
        }

        assignMissingOrders(manager, tickers);
        assignMissingOrders(manager, pendingTickers);
        sortByStoredOrder(manager, tickers);
        sortByStoredOrder(manager, pendingTickers);
    }

    public static void removeChunkBlockEntityOrders(
            final ServerLevel level,
            final LevelChunk chunk
    ) {
        final ReloadOrderManager manager = ((ServerLevelOrderAccess) level).cbtc$peekOrderManager();
        if (manager == null) {
            return;
        }
        for (BlockPos pos : chunk.getBlockEntitiesPos()) {
            manager.removeBlockEntityOrder(pos);
        }
    }

    public static void removeBlockEntityOrder(final ServerLevel level, final BlockPos pos) {
        final ReloadOrderManager manager = ((ServerLevelOrderAccess) level).cbtc$peekOrderManager();
        if (manager != null) {
            manager.removeBlockEntityOrder(pos);
        }
    }

    public static List<BlockEntity> orderBlockEntitiesForRegistration(
            final ServerLevel level,
            final ChunkOrderData data,
            final Collection<BlockEntity> blockEntities
    ) {
        final List<BlockEntity> ordered = new ArrayList<>(blockEntities);
        if (ordered.isEmpty()) {
            return ordered;
        }
        final ReloadOrderManager manager = ReloadOrderManager.get(level);
        if (data != null && data.hasBlockEntityOrders()) {
            final int count = Math.min(
                    data.blockEntityPositions().length,
                    data.blockEntityOrders().length
            );
            for (int index = 0; index < count; index++) {
                final long order = data.blockEntityOrders()[index];
                if (order >= 0L) {
                    manager.observeBlockEntityOrder(
                            BlockPos.of(data.blockEntityPositions()[index]),
                            order
                    );
                }
            }
        }
        for (BlockEntity blockEntity : ordered) {
            manager.ensureBlockEntityOrder(blockEntity.getBlockPos());
        }
        ordered.sort(Comparator.comparingLong(
                blockEntity -> manager.getBlockEntityOrder(blockEntity.getBlockPos())
        ));
        return ordered;
    }

    private static void applySavedOrders(
            final ReloadOrderManager manager,
            final Long2LongOpenHashMap savedOrders,
            final List<TickingBlockEntity> tickers
    ) {
        for (TickingBlockEntity ticker : tickers) {
            if (ticker.isRemoved()) {
                continue;
            }
            final BlockPos pos = ticker.getPos();
            if (pos == null) {
                continue;
            }
            final long savedOrder = savedOrders.get(pos.asLong());
            if (savedOrder != ReloadOrderManager.NO_ORDER) {
                manager.observeBlockEntityOrder(pos, savedOrder);
            }
        }
    }

    private static void assignMissingOrders(
            final ReloadOrderManager manager,
            final List<TickingBlockEntity> tickers
    ) {
        for (TickingBlockEntity ticker : tickers) {
            if (ticker.isRemoved()) {
                continue;
            }
            final BlockPos pos = ticker.getPos();
            if (pos != null) {
                manager.ensureBlockEntityOrder(pos);
            }
        }
    }

    private static void sortByStoredOrder(
            final ReloadOrderManager manager,
            final List<TickingBlockEntity> tickers
    ) {
        if (tickers.size() < 2) {
            return;
        }
        for (TickingBlockEntity ticker : tickers) {
            if (ticker.isRemoved()) {
                continue;
            }
            final BlockPos pos = ticker.getPos();
            if (pos == null || manager.getBlockEntityOrder(pos) == ReloadOrderManager.NO_ORDER) {
                return;
            }
        }
        tickers.sort((left, right) -> Long.compare(
                blockEntityOrder(manager, left),
                blockEntityOrder(manager, right)
        ));
    }

    private static long blockEntityOrder(
            final ReloadOrderManager manager,
            final TickingBlockEntity ticker
    ) {
        if (ticker.isRemoved()) {
            return ReloadOrderManager.NO_ORDER;
        }
        final BlockPos pos = ticker.getPos();
        if (pos == null) {
            return ReloadOrderManager.NO_ORDER;
        }
        return manager.getBlockEntityOrder(pos);
    }
}
