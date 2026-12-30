/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.order.OldMinecartBehaviorAccess;
import net.minecraft.world.entity.vehicle.minecart.OldMinecartBehavior;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(OldMinecartBehavior.class)
public abstract class OldMinecartBehaviorMixin implements OldMinecartBehaviorAccess {
    @Shadow
    private Vec3 targetDeltaMovement;

    @Override
    public Vec3 cbtc$getTargetDeltaMovement() {
        return this.targetDeltaMovement;
    }

    @Override
    public void cbtc$setTargetDeltaMovement(final Vec3 movement) {
        this.targetDeltaMovement = movement == null ? Vec3.ZERO : movement;
    }
}
