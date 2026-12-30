/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import io.github.cbtc_59.carpetcbtcadditions.order.EntityCollectionOrder;
import io.github.cbtc_59.carpetcbtcadditions.order.EntityCollectionOrderAccess;
import io.github.cbtc_59.carpetcbtcadditions.order.EntityOrderAccess;
import io.github.cbtc_59.carpetcbtcadditions.order.EntityTickOrder;
import io.github.cbtc_59.carpetcbtcadditions.order.MinecartTransientState;
import io.github.cbtc_59.carpetcbtcadditions.order.ReloadOrderManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin implements EntityOrderAccess, EntityCollectionOrderAccess {
    @Shadow
    protected boolean wasTouchingWater;

    @Unique
    private long cbtc$entityTickOrder = ReloadOrderManager.NO_ORDER;

    @Unique
    private boolean cbtc$pendingRestoredEntityOrder;

    @Unique
    private long cbtc$entityCollectionOrder = ReloadOrderManager.NO_ORDER;

    @Unique
    private boolean cbtc$pendingRestoredEntityCollectionOrder;

    @Inject(method = "saveWithoutId", at = @At("TAIL"))
    private void cbtc$saveReloadOrderData(
            final ValueOutput output,
            final CallbackInfo callbackInfo
    ) {
        final Entity entity = (Entity) (Object) this;
        if (!(entity.level() instanceof ServerLevel)) {
            return;
        }
        if (CarpetCbtcAdditionSettings.minecartItemTickOrderFix
                && EntityTickOrder.isTracked(entity)
                && this.cbtc$entityTickOrder >= 0L) {
            output.putLong(EntityTickOrder.NBT_KEY, this.cbtc$entityTickOrder);
        }
        if (CarpetCbtcAdditionSettings.entityQueryOrderFix
                && this.cbtc$entityCollectionOrder >= 0L) {
            output.putLong(EntityCollectionOrder.NBT_KEY, this.cbtc$entityCollectionOrder);
        }
        if (CarpetCbtcAdditionSettings.minecartTransientStateFix
                && entity instanceof AbstractMinecart) {
            output.putBoolean(MinecartTransientState.WAS_TOUCHING_WATER, this.wasTouchingWater);
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void cbtc$loadReloadOrderData(
            final ValueInput input,
            final CallbackInfo callbackInfo
    ) {
        final Entity entity = (Entity) (Object) this;
        if (!(entity.level() instanceof ServerLevel)) {
            return;
        }
        if (CarpetCbtcAdditionSettings.minecartItemTickOrderFix
                && EntityTickOrder.isTracked(entity)) {
            input.getLong(EntityTickOrder.NBT_KEY).ifPresent(order -> {
                if (order >= 0L) {
                    this.cbtc$entityTickOrder = order;
                    this.cbtc$pendingRestoredEntityOrder = true;
                }
            });
        }
        if (CarpetCbtcAdditionSettings.entityQueryOrderFix) {
            input.getLong(EntityCollectionOrder.NBT_KEY).ifPresent(order -> {
                if (order >= 0L) {
                    this.cbtc$entityCollectionOrder = order;
                    this.cbtc$pendingRestoredEntityCollectionOrder = true;
                }
            });
        }
        if (CarpetCbtcAdditionSettings.minecartTransientStateFix
                && entity instanceof AbstractMinecart) {
            this.wasTouchingWater = input.getBooleanOr(
                    MinecartTransientState.WAS_TOUCHING_WATER,
                    this.wasTouchingWater
            );
        }
    }

    @Override
    public long cbtc$getEntityTickOrder() {
        return this.cbtc$entityTickOrder;
    }

    @Override
    public void cbtc$setEntityTickOrder(final long order) {
        this.cbtc$entityTickOrder = order;
    }

    @Override
    public boolean cbtc$takePendingRestoredEntityOrder() {
        final boolean pending = this.cbtc$pendingRestoredEntityOrder;
        this.cbtc$pendingRestoredEntityOrder = false;
        return pending;
    }

    @Override
    public long cbtc$getCollectionOrder() {
        return this.cbtc$entityCollectionOrder;
    }

    @Override
    public void cbtc$setCollectionOrder(final long order) {
        this.cbtc$entityCollectionOrder = order;
    }

    @Override
    public boolean cbtc$takePendingRestoredCollectionOrder() {
        final boolean pending = this.cbtc$pendingRestoredEntityCollectionOrder;
        this.cbtc$pendingRestoredEntityCollectionOrder = false;
        return pending;
    }
}
