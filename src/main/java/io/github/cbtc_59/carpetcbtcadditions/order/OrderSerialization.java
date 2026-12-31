/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.SavedTick;
import net.minecraft.world.ticks.TickContainerAccess;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 将重载顺序写入区块额外 NBT，并在加载时重新关联到区块和计划刻容器。
 */
public final class OrderSerialization {
    private static final String EXTRA_TAG = "cbtc_addition_orders";
    private static final String BLOCK_TICK_ORDERS_TAG = "block_tick_orders";
    private static final String BLOCK_TICK_DEADLINES_TAG = "block_tick_deadlines";
    private static final String FLUID_TICK_ORDERS_TAG = "fluid_tick_orders";
    private static final String FLUID_TICK_DEADLINES_TAG = "fluid_tick_deadlines";
    private static final String BLOCK_ENTITY_POSITIONS_TAG = "block_entity_positions";
    private static final String BLOCK_ENTITY_ORDERS_TAG = "block_entity_orders";
    private static final String CHUNK_TICK_ORDER_TAG = "chunk_tick_order";

    private OrderSerialization() {
    }

    public static ChunkOrderData readFromTag(
            final CompoundTag chunkTag,
            final SerializableChunkData chunkData
    ) {
        final CompoundTag extraTag = chunkTag.getCompoundOrEmpty(EXTRA_TAG);
        final Optional<long[]> blockTicksOptional = extraTag.getLongArray(BLOCK_TICK_ORDERS_TAG);
        final Optional<long[]> blockTickDeadlinesOptional =
                extraTag.getLongArray(BLOCK_TICK_DEADLINES_TAG);
        final Optional<long[]> fluidTicksOptional = extraTag.getLongArray(FLUID_TICK_ORDERS_TAG);
        final Optional<long[]> fluidTickDeadlinesOptional =
                extraTag.getLongArray(FLUID_TICK_DEADLINES_TAG);
        final Optional<long[]> blockEntityPositionsOptional =
                extraTag.getLongArray(BLOCK_ENTITY_POSITIONS_TAG);
        final Optional<long[]> blockEntityOrdersOptional =
                extraTag.getLongArray(BLOCK_ENTITY_ORDERS_TAG);
        final long chunkTickOrder = extraTag.getLong(CHUNK_TICK_ORDER_TAG)
                .filter(order -> order >= 0L)
                .orElse(ReloadOrderManager.NO_ORDER);

        long[] blockTickOrders = CarpetCbtcAdditionSettings.scheduledTickOrderFix
                ? blockTicksOptional.orElse(null)
                : null;
        long[] fluidTickOrders = CarpetCbtcAdditionSettings.scheduledTickOrderFix
                ? fluidTicksOptional.orElse(null)
                : null;
        long[] blockTickDeadlines = CarpetCbtcAdditionSettings.scheduledTickTimelineFix
                ? blockTickDeadlinesOptional.orElse(null)
                : null;
        long[] fluidTickDeadlines = CarpetCbtcAdditionSettings.scheduledTickTimelineFix
                ? fluidTickDeadlinesOptional.orElse(null)
                : null;
        long[] blockEntityPositions = blockEntityPositionsOptional.orElse(null);
        long[] blockEntityOrders = blockEntityOrdersOptional.orElse(null);

        if (blockTickOrders != null
                && blockTickOrders.length != chunkData.packedTicks().blocks().size()) {
            blockTickOrders = null;
        }
        if (fluidTickOrders != null
                && fluidTickOrders.length != chunkData.packedTicks().fluids().size()) {
            fluidTickOrders = null;
        }
        if (blockTickDeadlines != null
                && blockTickDeadlines.length != chunkData.packedTicks().blocks().size()) {
            blockTickDeadlines = null;
        }
        if (fluidTickDeadlines != null
                && fluidTickDeadlines.length != chunkData.packedTicks().fluids().size()) {
            fluidTickDeadlines = null;
        }
        if (blockEntityPositions == null
                || blockEntityOrders == null
                || blockEntityPositions.length != blockEntityOrders.length
                || blockEntityPositions.length != chunkData.blockEntities().size()) {
            blockEntityPositions = null;
            blockEntityOrders = null;
        }
        if (blockTickOrders == null
                && blockTickDeadlines == null
                && fluidTickOrders == null
                && fluidTickDeadlines == null
                && blockEntityPositions == null
                && chunkTickOrder < 0L) {
            return null;
        }
        return new ChunkOrderData(
                blockTickOrders,
                blockTickDeadlines,
                fluidTickOrders,
                fluidTickDeadlines,
                blockEntityPositions,
                blockEntityOrders,
                chunkTickOrder
        );
    }

    public static void writeToTag(final CompoundTag chunkTag, final ChunkOrderData orderData) {
        if (orderData == null) {
            return;
        }
        final CompoundTag extraTag = new CompoundTag();
        if (orderData.blockTickOrders() != null) {
            extraTag.putLongArray(BLOCK_TICK_ORDERS_TAG, orderData.blockTickOrders());
        }
        if (orderData.blockTickDeadlines() != null) {
            extraTag.putLongArray(BLOCK_TICK_DEADLINES_TAG, orderData.blockTickDeadlines());
        }
        if (orderData.fluidTickOrders() != null) {
            extraTag.putLongArray(FLUID_TICK_ORDERS_TAG, orderData.fluidTickOrders());
        }
        if (orderData.fluidTickDeadlines() != null) {
            extraTag.putLongArray(FLUID_TICK_DEADLINES_TAG, orderData.fluidTickDeadlines());
        }
        if (orderData.hasBlockEntityOrders()) {
            extraTag.putLongArray(BLOCK_ENTITY_POSITIONS_TAG, orderData.blockEntityPositions());
            extraTag.putLongArray(BLOCK_ENTITY_ORDERS_TAG, orderData.blockEntityOrders());
        }
        if (orderData.chunkTickOrder() >= 0L) {
            extraTag.putLong(CHUNK_TICK_ORDER_TAG, orderData.chunkTickOrder());
        }
        if (!extraTag.values().isEmpty()) {
            chunkTag.put(EXTRA_TAG, extraTag);
        }
    }

    public static ChunkOrderData collectForSave(
            final ServerLevel level,
            final ChunkAccess chunk,
            final SerializableChunkData chunkData
    ) {
        final ChunkOrderData previous = ((ChunkOrderAccess) chunk).cbtc$getOrderData();
        final LevelChunk levelChunk = unwrapLevelChunk(chunk);

        long[] blockTickOrders = null;
        long[] blockTickDeadlines = null;
        long[] fluidTickOrders = null;
        long[] fluidTickDeadlines = null;
        if (CarpetCbtcAdditionSettings.scheduledTickOrderFix) {
            if (levelChunk != null) {
                blockTickOrders = collectTickOrders(
                        castBlockTicks(levelChunk.getBlockTicks()),
                        chunkData.packedTicks().blocks()
                );
                fluidTickOrders = collectTickOrders(
                        castFluidTicks(levelChunk.getFluidTicks()),
                        chunkData.packedTicks().fluids()
                );
            } else if (previous != null) {
                blockTickOrders = validArrayOrNull(
                        previous.blockTickOrders(),
                        chunkData.packedTicks().blocks().size()
                );
                fluidTickOrders = validArrayOrNull(
                        previous.fluidTickOrders(),
                        chunkData.packedTicks().fluids().size()
                );
            }
        }
        if (CarpetCbtcAdditionSettings.scheduledTickTimelineFix) {
            if (levelChunk != null) {
                blockTickDeadlines = collectTickDeadlines(
                        castBlockTicks(levelChunk.getBlockTicks()),
                        chunkData.packedTicks().blocks(),
                        chunkData.lastUpdateTime()
                );
                fluidTickDeadlines = collectTickDeadlines(
                        castFluidTicks(levelChunk.getFluidTicks()),
                        chunkData.packedTicks().fluids(),
                        chunkData.lastUpdateTime()
                );
            } else if (previous != null) {
                blockTickDeadlines = validArrayOrNull(
                        previous.blockTickDeadlines(),
                        chunkData.packedTicks().blocks().size()
                );
                fluidTickDeadlines = validArrayOrNull(
                        previous.fluidTickDeadlines(),
                        chunkData.packedTicks().fluids().size()
                );
            }
        }

        long[] blockEntityPositions = null;
        long[] blockEntityOrders = null;
        final boolean saveBlockEntityOrders = CarpetCbtcAdditionSettings.blockEntityTickOrderFix
                || CarpetCbtcAdditionSettings.gameEventListenerOrderFix;
        final List<CompoundTag> blockEntities = chunkData.blockEntities();
        if (saveBlockEntityOrders && !blockEntities.isEmpty() && levelChunk != null) {
            if (CarpetCbtcAdditionSettings.blockEntityTickOrderFix) {
                ReloadOrderHooks.ensureBlockEntityTickOrders(level);
            }
            final ReloadOrderManager manager = ReloadOrderManager.get(level);
            final int count = blockEntities.size();
            blockEntityPositions = new long[count];
            blockEntityOrders = new long[count];
            for (int index = 0; index < count; index++) {
                final CompoundTag blockEntityTag = blockEntities.get(index);
                final BlockPos pos = new BlockPos(
                        blockEntityTag.getIntOr("x", 0),
                        blockEntityTag.getIntOr("y", 0),
                        blockEntityTag.getIntOr("z", 0)
                );
                blockEntityPositions[index] = pos.asLong();
                if (CarpetCbtcAdditionSettings.gameEventListenerOrderFix) {
                    manager.ensureBlockEntityOrder(pos);
                }
                blockEntityOrders[index] = manager.getBlockEntityOrder(pos);
            }
        } else if (previous != null && previous.hasBlockEntityOrders()) {
            blockEntityPositions = validArrayOrNull(
                    previous.blockEntityPositions(),
                    blockEntities.size()
            );
            blockEntityOrders = validArrayOrNull(
                    previous.blockEntityOrders(),
                    blockEntities.size()
            );
            if (blockEntityPositions == null || blockEntityOrders == null) {
                blockEntityPositions = null;
                blockEntityOrders = null;
            }
        }

        long chunkTickOrder = ReloadOrderManager.NO_ORDER;
        if (CarpetCbtcAdditionSettings.chunkTickOrderFix) {
            if (levelChunk != null) {
                chunkTickOrder = ReloadOrderManager.get(level)
                        .ensureChunkTickOrder(levelChunk.getPos());
            } else if (previous != null) {
                chunkTickOrder = previous.chunkTickOrder();
            }
        } else if (previous != null) {
            chunkTickOrder = previous.chunkTickOrder();
        }

        if (blockTickOrders == null
                && blockTickDeadlines == null
                && fluidTickOrders == null
                && fluidTickDeadlines == null
                && blockEntityPositions == null
                && chunkTickOrder < 0L) {
            return null;
        }
        return new ChunkOrderData(
                blockTickOrders,
                blockTickDeadlines,
                fluidTickOrders,
                fluidTickDeadlines,
                blockEntityPositions,
                blockEntityOrders,
                chunkTickOrder
        );
    }

    public static void attachToChunk(final ChunkAccess chunk, final ChunkOrderData orderData) {
        if (orderData == null) {
            return;
        }
        if (chunk instanceof ImposterProtoChunk imposterProtoChunk) {
            attachToLevelChunk(imposterProtoChunk.getWrapped(), orderData);
            ((ChunkOrderAccess) imposterProtoChunk).cbtc$setOrderData(orderData);
            return;
        }
        ((ChunkOrderAccess) chunk).cbtc$setOrderData(orderData);
        if (chunk instanceof LevelChunk levelChunk) {
            attachToLevelChunk(levelChunk, orderData);
        }
    }

    public static void attachToLevelChunk(
            final LevelChunk levelChunk,
            final ChunkOrderData orderData
    ) {
        if (orderData == null) {
            return;
        }
        ((ChunkOrderAccess) levelChunk).cbtc$setOrderData(orderData);
        if (orderData.blockTickOrders() != null) {
            ((ScheduledTickContainerOrderAccess) levelChunk.getBlockTicks())
                    .cbtc$setSavedOrders(orderData.blockTickOrders());
        }
        if (orderData.blockTickDeadlines() != null) {
            ((ScheduledTickContainerOrderAccess) levelChunk.getBlockTicks())
                    .cbtc$setSavedDeadlines(orderData.blockTickDeadlines());
        }
        if (orderData.fluidTickOrders() != null) {
            ((ScheduledTickContainerOrderAccess) levelChunk.getFluidTicks())
                    .cbtc$setSavedOrders(orderData.fluidTickOrders());
        }
        if (orderData.fluidTickDeadlines() != null) {
            ((ScheduledTickContainerOrderAccess) levelChunk.getFluidTicks())
                    .cbtc$setSavedDeadlines(orderData.fluidTickDeadlines());
        }
        if (orderData.chunkTickOrder() >= 0L
                && levelChunk.getLevel() instanceof ServerLevel serverLevel) {
            ReloadOrderManager.get(serverLevel)
                    .observeChunkTickOrder(levelChunk.getPos(), orderData.chunkTickOrder());
        }
    }

    private static <T> long[] collectTickOrders(
            final LevelChunkTicks<T> container,
            final List<SavedTick<T>> savedTicks
    ) {
        if (savedTicks.isEmpty()) {
            return null;
        }
        final Map<TickOrderKey, Long> liveOrders = new HashMap<>();
        container.getAll().forEach(tick -> liveOrders.put(
                new TickOrderKey(tick.type(), tick.pos().asLong()),
                tick.subTickOrder()
        ));
        final Map<TickOrderKey, Long> pendingOrders =
                ((ScheduledTickContainerOrderAccess) container).cbtc$getRestoredPendingOrders();
        final long[] result = new long[savedTicks.size()];
        for (int index = 0; index < savedTicks.size(); index++) {
            final SavedTick<T> savedTick = savedTicks.get(index);
            final TickOrderKey key = new TickOrderKey(savedTick.type(), savedTick.pos().asLong());
            Long order = liveOrders.get(key);
            if (order == null && pendingOrders != null) {
                order = pendingOrders.get(key);
            }
            result[index] = order != null && order >= 0L
                    ? order
                    : ReloadOrderManager.NO_ORDER;
        }
        return result;
    }

    private static <T> long[] collectTickDeadlines(
            final LevelChunkTicks<T> container,
            final List<SavedTick<T>> savedTicks,
            final long snapshotGameTime
    ) {
        if (savedTicks.isEmpty()) {
            return null;
        }
        final Map<TickOrderKey, Long> liveDeadlines = new HashMap<>();
        container.getAll().forEach(tick -> liveDeadlines.put(
                new TickOrderKey(tick.type(), tick.pos().asLong()),
                tick.triggerTick()
        ));
        final Map<TickOrderKey, Long> pendingDeadlines =
                ((ScheduledTickContainerOrderAccess) container).cbtc$getRestoredPendingDeadlines();
        final long[] result = new long[savedTicks.size()];
        for (int index = 0; index < savedTicks.size(); index++) {
            final SavedTick<T> savedTick = savedTicks.get(index);
            final TickOrderKey key = new TickOrderKey(savedTick.type(), savedTick.pos().asLong());
            Long deadline = liveDeadlines.get(key);
            if (deadline == null && pendingDeadlines != null) {
                deadline = pendingDeadlines.get(key);
            }
            if (deadline == null) {
                deadline = snapshotGameTime + savedTick.delay();
            }
            result[index] = deadline;
        }
        return result;
    }

    private static LevelChunk unwrapLevelChunk(final ChunkAccess chunk) {
        if (chunk instanceof LevelChunk levelChunk) {
            return levelChunk;
        }
        if (chunk instanceof ImposterProtoChunk imposterProtoChunk) {
            return imposterProtoChunk.getWrapped();
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static LevelChunkTicks<Block> castBlockTicks(final TickContainerAccess<Block> ticks) {
        return (LevelChunkTicks<Block>) ticks;
    }

    @SuppressWarnings("unchecked")
    private static LevelChunkTicks<Fluid> castFluidTicks(final TickContainerAccess<Fluid> ticks) {
        return (LevelChunkTicks<Fluid>) ticks;
    }

    private static long[] validArrayOrNull(final long[] array, final int expectedLength) {
        if (array == null || array.length != expectedLength) {
            return null;
        }
        return array;
    }

}
