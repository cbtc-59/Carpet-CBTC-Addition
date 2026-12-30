/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import carpet.patches.EntityPlayerMPFake;
import io.github.cbtc_59.carpetcbtcadditions.FakePlayerMapDataCleaner;
import io.github.cbtc_59.carpetcbtcadditions.CarpetCbtcAdditionSettings;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public class PlayerListMixin {
    /**
     * 在假人完成下线后移除地图数据中的玩家引用。
     */
    @Inject(method = "remove", at = @At("TAIL"))
    private void carpetCbtcAddition$removeMapReferences(
            final ServerPlayer player,
            final CallbackInfo callbackInfo
    ) {
        if (CarpetCbtcAdditionSettings.fakePlayerReloginMapLeakFix
                && player instanceof EntityPlayerMPFake fakePlayer) {
            FakePlayerMapDataCleaner.removePlayer(fakePlayer.level().getServer(), fakePlayer);
        }
    }
}
