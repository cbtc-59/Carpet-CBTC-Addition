/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import io.github.cbtc_59.carpetcbtcadditions.order.ClassInstanceMultiMapOrderAccess;
import io.github.cbtc_59.carpetcbtcadditions.order.EntityCollectionOrder;
import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntitySection.class)
public abstract class EntitySectionMixin<T extends EntityAccess> {
    @Shadow
    @Final
    private ClassInstanceMultiMap<T> storage;

    @Inject(method = "add", at = @At("HEAD"))
    private void cbtc$assignCollectionOrderBeforeAdd(
            final T entity,
            final CallbackInfo callbackInfo
    ) {
        if (!CarpetCbtcAdditionSettings.entityQueryOrderFix
                || !(entity instanceof Entity actualEntity)) {
            return;
        }
        EntityCollectionOrder.onSectionAdd(actualEntity);
    }

    @Inject(method = "add", at = @At("TAIL"))
    private void cbtc$sortCollectionOrderAfterAdd(
            final T entity,
            final CallbackInfo callbackInfo
    ) {
        if (!CarpetCbtcAdditionSettings.entityQueryOrderFix
                || this.storage.size() < 2) {
            return;
        }
        ((ClassInstanceMultiMapOrderAccess) this.storage)
                .cbtc$sortByCollectionOrder(EntityCollectionOrder.COMPARATOR);
    }
}
