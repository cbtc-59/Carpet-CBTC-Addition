/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import io.github.cbtc_59.carpetcbtcadditions.order.MinecartTransientState;
import io.github.cbtc_59.carpetcbtcadditions.order.OldMinecartBehaviorAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartBehavior;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractMinecart.class)
public abstract class AbstractMinecartMixin {
    @Shadow
    private boolean onRails;

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void cbtc$loadMinecartTransientState(
            final ValueInput input,
            final CallbackInfo callbackInfo
    ) {
        final AbstractMinecart minecart = (AbstractMinecart) (Object) this;
        if (!CarpetCbtcAdditionSettings.minecartTransientStateFix
                || !(minecart.level() instanceof ServerLevel)) {
            return;
        }
        this.onRails = input.getBooleanOr(MinecartTransientState.ON_RAILS, this.onRails);
        final MinecartBehavior behavior = minecart.getBehavior();
        if (behavior instanceof OldMinecartBehaviorAccess oldBehavior) {
            input.read(MinecartTransientState.TARGET_DELTA_MOVEMENT, Vec3.CODEC)
                    .ifPresent(oldBehavior::cbtc$setTargetDeltaMovement);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void cbtc$saveMinecartTransientState(
            final ValueOutput output,
            final CallbackInfo callbackInfo
    ) {
        final AbstractMinecart minecart = (AbstractMinecart) (Object) this;
        if (!CarpetCbtcAdditionSettings.minecartTransientStateFix
                || !(minecart.level() instanceof ServerLevel)) {
            return;
        }
        output.putBoolean(MinecartTransientState.ON_RAILS, this.onRails);
        final MinecartBehavior behavior = minecart.getBehavior();
        if (behavior instanceof OldMinecartBehaviorAccess oldBehavior) {
            output.store(
                    MinecartTransientState.TARGET_DELTA_MOVEMENT,
                    Vec3.CODEC,
                    oldBehavior.cbtc$getTargetDeltaMovement()
            );
        }
    }
}
