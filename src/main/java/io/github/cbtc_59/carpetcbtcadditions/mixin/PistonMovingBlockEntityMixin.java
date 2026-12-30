/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PistonMovingBlockEntity.class)
public abstract class PistonMovingBlockEntityMixin {
    private static final String PROGRESS_KEY = "progress";
    private static final String PROGRESS_O_KEY = "cbtc_addition_progress_o";

    @Shadow
    private float progress;

    @Shadow
    private float progressO;

    @Redirect(
            method = "saveAdditional",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/storage/ValueOutput;putFloat(Ljava/lang/String;F)V"
            )
    )
    private void cbtc$saveCurrentProgress(
            final ValueOutput output,
            final String key,
            final float value
    ) {
        if (!CarpetCbtcAdditionSettings.movingPistonProgressFix || !PROGRESS_KEY.equals(key)) {
            output.putFloat(key, value);
            return;
        }
        output.putFloat(PROGRESS_KEY, this.progress);
        output.putFloat(PROGRESS_O_KEY, this.progressO);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void cbtc$loadPreviousProgress(
            final ValueInput input,
            final CallbackInfo callbackInfo
    ) {
        if (!CarpetCbtcAdditionSettings.movingPistonProgressFix) {
            return;
        }
        this.progressO = input.getFloatOr(PROGRESS_O_KEY, this.progress);
    }
}
