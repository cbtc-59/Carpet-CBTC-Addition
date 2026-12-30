/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

/**
 * 可序列化的方块事件记录，用于跨服务器重启保存方块事件队列。
 */
public record SavedBlockEvent(
        long packedPos,
        Identifier blockId,
        int paramA,
        int paramB
) {
    public static final Codec<SavedBlockEvent> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.LONG.fieldOf("pos").forGetter(SavedBlockEvent::packedPos),
                    Identifier.CODEC.fieldOf("block").forGetter(SavedBlockEvent::blockId),
                    Codec.INT.fieldOf("a").forGetter(SavedBlockEvent::paramA),
                    Codec.INT.fieldOf("b").forGetter(SavedBlockEvent::paramB)
            ).apply(instance, SavedBlockEvent::new)
    );
}
