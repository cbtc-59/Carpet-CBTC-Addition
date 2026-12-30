/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 方块事件队列的重启持久化与顺序恢复。
 */
public final class BlockEventOrderHooks {
    private BlockEventOrderHooks() {
    }

    public static void restoreIfNeeded(
            final ServerLevel level,
            final ObjectLinkedOpenHashSet<BlockEventData> blockEvents
    ) {
        if (!CarpetCbtcAdditionSettings.blockEventQueueFix) {
            return;
        }
        final ReloadOrderManager manager = ReloadOrderManager.get(level);
        if (manager.isBlockEventsRestored()) {
            return;
        }
        final List<BlockEventData> restored = new ArrayList<>();
        for (SavedBlockEvent savedEvent : manager.blockEvents()) {
            BuiltInRegistries.BLOCK.getOptional(savedEvent.blockId()).ifPresent(block ->
                    restored.add(new BlockEventData(
                            BlockPos.of(savedEvent.packedPos()),
                            block,
                            savedEvent.paramA(),
                            savedEvent.paramB()
                    ))
            );
        }
        final List<BlockEventData> current = new ArrayList<>(blockEvents);
        blockEvents.clear();
        blockEvents.addAll(restored);
        blockEvents.addAll(current);
        manager.markBlockEventsRestored();
    }

    public static void save(
            final ServerLevel level,
            final ObjectLinkedOpenHashSet<BlockEventData> blockEvents
    ) {
        if (!CarpetCbtcAdditionSettings.blockEventQueueFix) {
            return;
        }
        final ReloadOrderManager manager = ReloadOrderManager.get(level);
        if (!manager.isBlockEventsRestored()) {
            return;
        }
        final List<SavedBlockEvent> savedEvents = new ArrayList<>(blockEvents.size());
        for (BlockEventData event : blockEvents) {
            final Block block = event.block();
            final Identifier blockId = BuiltInRegistries.BLOCK.getKey(block);
            if (blockId == null) {
                continue;
            }
            savedEvents.add(new SavedBlockEvent(
                    event.pos().asLong(),
                    blockId,
                    event.paramA(),
                    event.paramB()
            ));
        }
        manager.setBlockEvents(savedEvents);
    }

    public static void restoreRelativeOrder(
            final ObjectLinkedOpenHashSet<BlockEventData> blockEvents,
            final List<BlockEventData> beforeTick
    ) {
        if (beforeTick.isEmpty() || blockEvents.size() < 2) {
            return;
        }
        final List<BlockEventData> current = new ArrayList<>(blockEvents);
        final Set<BlockEventData> currentSet = new HashSet<>(current);
        final List<BlockEventData> ordered = new ArrayList<>(current.size());
        final Set<BlockEventData> added = new HashSet<>();
        for (BlockEventData event : beforeTick) {
            if (currentSet.contains(event) && added.add(event)) {
                ordered.add(event);
            }
        }
        for (BlockEventData event : current) {
            if (added.add(event)) {
                ordered.add(event);
            }
        }
        blockEvents.clear();
        blockEvents.addAll(ordered);
    }

    public static void clearSavedIfDisabled(final ServerLevel level) {
        if (CarpetCbtcAdditionSettings.blockEventQueueFix) {
            return;
        }
        final ReloadOrderManager manager = ((ServerLevelOrderAccess) level).cbtc$peekOrderManager();
        if (manager != null && !manager.blockEvents().isEmpty()) {
            manager.setBlockEvents(List.of());
        }
    }
}
