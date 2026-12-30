/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

import net.minecraft.world.phys.Vec3;

public interface OldMinecartBehaviorAccess {
    Vec3 cbtc$getTargetDeltaMovement();

    void cbtc$setTargetDeltaMovement(Vec3 movement);
}
