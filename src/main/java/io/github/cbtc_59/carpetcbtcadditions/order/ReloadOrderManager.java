/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import java.util.List;

/**
 * 维度级重载顺序管理器：维护持久化计数器与当前已加载方块实体顺序。
 */
public final class ReloadOrderManager {
    public static final long NO_ORDER = Long.MIN_VALUE;

    private final ServerLevel level;
    private final Long2LongOpenHashMap blockEntityOrders = new Long2LongOpenHashMap();
    private final Long2LongOpenHashMap chunkTickOrders = new Long2LongOpenHashMap();
    private ReloadOrderData data;
    private boolean blockEventsRestored;

    public ReloadOrderManager(final ServerLevel level) {
        this.level = level;
        this.blockEntityOrders.defaultReturnValue(NO_ORDER);
        this.chunkTickOrders.defaultReturnValue(NO_ORDER);
    }

    public static ReloadOrderManager get(final ServerLevel level) {
        return ((ServerLevelOrderAccess) level).cbtc$getOrCreateOrderManager();
    }

    public void syncScheduledTickCounter() {
        final LevelOrderAccess levelAccess = (LevelOrderAccess) this.level;
        levelAccess.cbtc$ensureSubTickCount(this.data().nextScheduledTickOrder());
    }

    public void observeScheduledTickOrder(final long order) {
        if (order < 0L) {
            return;
        }
        final long next = order == Long.MAX_VALUE ? Long.MAX_VALUE : order + 1L;
        ((LevelOrderAccess) this.level).cbtc$ensureSubTickCount(next);
        this.data().observeScheduledTickOrder(order);
    }

    public long ensureBlockEntityOrder(final BlockPos pos) {
        final long packedPos = pos.asLong();
        final long existing = this.blockEntityOrders.get(packedPos);
        if (existing != NO_ORDER) {
            return existing;
        }
        final long order = this.data().takeNextBlockEntityTickOrder();
        this.blockEntityOrders.put(packedPos, order);
        return order;
    }

    public long getBlockEntityOrder(final BlockPos pos) {
        return this.blockEntityOrders.get(pos.asLong());
    }

    public void observeBlockEntityOrder(final BlockPos pos, final long order) {
        if (order < 0L) {
            return;
        }
        this.blockEntityOrders.put(pos.asLong(), order);
        this.data().observeBlockEntityTickOrder(order);
    }

    public void removeBlockEntityOrder(final BlockPos pos) {
        this.blockEntityOrders.remove(pos.asLong());
    }

    public long ensureChunkTickOrder(final ChunkPos pos) {
        final long packedPos = pos.pack();
        final long existing = this.chunkTickOrders.get(packedPos);
        if (existing != NO_ORDER) {
            return existing;
        }
        final long order = this.data().takeNextChunkTickOrder();
        this.chunkTickOrders.put(packedPos, order);
        return order;
    }

    public long getChunkTickOrder(final ChunkPos pos) {
        return this.chunkTickOrders.get(pos.pack());
    }

    public void observeChunkTickOrder(final ChunkPos pos, final long order) {
        if (order < 0L) {
            return;
        }
        this.chunkTickOrders.put(pos.pack(), order);
        this.data().observeChunkTickOrder(order);
    }

    public void removeChunkTickOrder(final ChunkPos pos) {
        this.chunkTickOrders.remove(pos.pack());
    }

    public long takeNextEntityTickOrder() {
        return this.data().takeNextEntityTickOrder();
    }

    public void observeEntityTickOrder(final long order) {
        if (order >= 0L) {
            this.data().observeEntityTickOrder(order);
        }
    }

    public long takeNextEntityCollectionOrder() {
        return this.data().takeNextEntityCollectionOrder();
    }

    public void observeEntityCollectionOrder(final long order) {
        if (order >= 0L) {
            this.data().observeEntityCollectionOrder(order);
        }
    }

    public List<SavedBlockEvent> blockEvents() {
        return this.data().blockEvents();
    }

    public void setBlockEvents(final List<SavedBlockEvent> blockEvents) {
        this.data().setBlockEvents(blockEvents);
    }

    public boolean isBlockEventsRestored() {
        return this.blockEventsRestored;
    }

    public void markBlockEventsRestored() {
        this.blockEventsRestored = true;
    }

    private ReloadOrderData data() {
        if (this.data == null) {
            this.data = this.level.getDataStorage().computeIfAbsent(ReloadOrderData.TYPE);
        }
        return this.data;
    }
}
