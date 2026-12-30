/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

/**
 * 以方块或流体实例对象和坐标标识一条计划刻。
 */
public final class TickOrderKey {
    private final Object type;
    private final long packedPos;

    public TickOrderKey(final Object type, final long packedPos) {
        this.type = type;
        this.packedPos = packedPos;
    }

    @Override
    public boolean equals(final Object other) {
        if (!(other instanceof TickOrderKey key)) {
            return false;
        }
        return this.type == key.type && this.packedPos == key.packedPos;
    }

    @Override
    public int hashCode() {
        return 31 * System.identityHashCode(this.type) + Long.hashCode(this.packedPos);
    }
}
