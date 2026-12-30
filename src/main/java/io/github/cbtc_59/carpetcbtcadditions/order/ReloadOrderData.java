/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.List;

/**
 * 每个维度独立的单调序号计数器，用于保证重载后的新任务排在已恢复任务之后。
 */
public final class ReloadOrderData extends SavedData {
    private static final String NEXT_SCHEDULED_TICK_ORDER = "next_scheduled_tick_order";
    private static final String NEXT_BLOCK_ENTITY_TICK_ORDER = "next_block_entity_tick_order";
    private static final String NEXT_ENTITY_TICK_ORDER = "next_entity_tick_order";
    private static final String NEXT_CHUNK_TICK_ORDER = "next_chunk_tick_order";
    private static final String NEXT_ENTITY_COLLECTION_ORDER = "next_entity_collection_order";
    private static final String BLOCK_EVENTS = "block_events";

    public static final Codec<ReloadOrderData> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.LONG.optionalFieldOf(NEXT_SCHEDULED_TICK_ORDER, 0L)
                            .forGetter(ReloadOrderData::nextScheduledTickOrder),
                    Codec.LONG.optionalFieldOf(NEXT_BLOCK_ENTITY_TICK_ORDER, 0L)
                            .forGetter(ReloadOrderData::nextBlockEntityTickOrder),
                    Codec.LONG.optionalFieldOf(NEXT_ENTITY_TICK_ORDER, 0L)
                            .forGetter(ReloadOrderData::nextEntityTickOrder),
                    Codec.LONG.optionalFieldOf(NEXT_CHUNK_TICK_ORDER, 0L)
                            .forGetter(ReloadOrderData::nextChunkTickOrder),
                    Codec.LONG.optionalFieldOf(NEXT_ENTITY_COLLECTION_ORDER, 0L)
                            .forGetter(ReloadOrderData::nextEntityCollectionOrder),
                    Codec.list(SavedBlockEvent.CODEC)
                            .optionalFieldOf(BLOCK_EVENTS, List.of())
                            .forGetter(ReloadOrderData::blockEvents)
            ).apply(instance, ReloadOrderData::new)
    );

    public static final SavedDataType<ReloadOrderData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("carpet-cbtc-addition", "reload_order_counters"),
            ReloadOrderData::new,
            CODEC,
            DataFixTypes.SAVED_DATA_MAP_DATA
    );

    private long nextScheduledTickOrder;
    private long nextBlockEntityTickOrder;
    private long nextEntityTickOrder;
    private long nextChunkTickOrder;
    private long nextEntityCollectionOrder;
    private List<SavedBlockEvent> blockEvents = List.of();

    public ReloadOrderData() {
    }

    private ReloadOrderData(
            final long nextScheduledTickOrder,
            final long nextBlockEntityTickOrder,
            final long nextEntityTickOrder,
            final long nextChunkTickOrder,
            final long nextEntityCollectionOrder,
            final List<SavedBlockEvent> blockEvents
    ) {
        this.nextScheduledTickOrder = Math.max(0L, nextScheduledTickOrder);
        this.nextBlockEntityTickOrder = Math.max(0L, nextBlockEntityTickOrder);
        this.nextEntityTickOrder = Math.max(0L, nextEntityTickOrder);
        this.nextChunkTickOrder = Math.max(0L, nextChunkTickOrder);
        this.nextEntityCollectionOrder = Math.max(0L, nextEntityCollectionOrder);
        this.blockEvents = List.copyOf(blockEvents);
    }

    public long nextScheduledTickOrder() {
        return this.nextScheduledTickOrder;
    }

    public void observeScheduledTickOrder(final long order) {
        if (order >= this.nextScheduledTickOrder) {
            this.advanceScheduledTickOrder(order);
        }
    }

    public long nextBlockEntityTickOrder() {
        return this.nextBlockEntityTickOrder;
    }

    public long takeNextBlockEntityTickOrder() {
        final long value = this.nextBlockEntityTickOrder;
        this.advanceBlockEntityTickOrder(value);
        this.setDirty();
        return value;
    }

    public void observeBlockEntityTickOrder(final long order) {
        if (order >= this.nextBlockEntityTickOrder) {
            this.advanceBlockEntityTickOrder(order);
        }
    }

    public long nextEntityTickOrder() {
        return this.nextEntityTickOrder;
    }

    public long takeNextEntityTickOrder() {
        final long value = this.nextEntityTickOrder;
        this.advanceEntityTickOrder(value);
        this.setDirty();
        return value;
    }

    public void observeEntityTickOrder(final long order) {
        if (order >= this.nextEntityTickOrder) {
            this.advanceEntityTickOrder(order);
        }
    }

    public long nextChunkTickOrder() {
        return this.nextChunkTickOrder;
    }

    public long takeNextChunkTickOrder() {
        final long value = this.nextChunkTickOrder;
        this.advanceChunkTickOrder(value);
        this.setDirty();
        return value;
    }

    public void observeChunkTickOrder(final long order) {
        if (order >= this.nextChunkTickOrder) {
            this.advanceChunkTickOrder(order);
        }
    }

    public long nextEntityCollectionOrder() {
        return this.nextEntityCollectionOrder;
    }

    public long takeNextEntityCollectionOrder() {
        final long value = this.nextEntityCollectionOrder;
        this.advanceEntityCollectionOrder(value);
        this.setDirty();
        return value;
    }

    public void observeEntityCollectionOrder(final long order) {
        if (order >= this.nextEntityCollectionOrder) {
            this.advanceEntityCollectionOrder(order);
        }
    }

    public List<SavedBlockEvent> blockEvents() {
        return this.blockEvents;
    }

    public void setBlockEvents(final List<SavedBlockEvent> blockEvents) {
        final List<SavedBlockEvent> copy = List.copyOf(blockEvents);
        if (!copy.equals(this.blockEvents)) {
            this.blockEvents = copy;
            this.setDirty();
        }
    }

    private void advanceScheduledTickOrder(final long observedOrder) {
        final long next = nextOrder(observedOrder);
        if (next != this.nextScheduledTickOrder) {
            this.nextScheduledTickOrder = next;
            this.setDirty();
        }
    }

    private void advanceBlockEntityTickOrder(final long observedOrder) {
        final long next = nextOrder(observedOrder);
        if (next != this.nextBlockEntityTickOrder) {
            this.nextBlockEntityTickOrder = next;
            this.setDirty();
        }
    }

    private void advanceEntityTickOrder(final long observedOrder) {
        final long next = nextOrder(observedOrder);
        if (next != this.nextEntityTickOrder) {
            this.nextEntityTickOrder = next;
            this.setDirty();
        }
    }

    private void advanceChunkTickOrder(final long observedOrder) {
        final long next = nextOrder(observedOrder);
        if (next != this.nextChunkTickOrder) {
            this.nextChunkTickOrder = next;
            this.setDirty();
        }
    }

    private void advanceEntityCollectionOrder(final long observedOrder) {
        final long next = nextOrder(observedOrder);
        if (next != this.nextEntityCollectionOrder) {
            this.nextEntityCollectionOrder = next;
            this.setDirty();
        }
    }

    private static long nextOrder(final long observedOrder) {
        return observedOrder == Long.MAX_VALUE ? Long.MAX_VALUE : observedOrder + 1L;
    }
}
