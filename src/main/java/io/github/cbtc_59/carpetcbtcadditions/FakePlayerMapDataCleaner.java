/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions;

import carpet.patches.EntityPlayerMPFake;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.util.Optional;

public final class FakePlayerMapDataCleaner {
    private FakePlayerMapDataCleaner() {
    }

    /**
     * 清理地图数据中保留下来的 Carpet 假人引用。
     */
    public static void removePlayer(final MinecraftServer server, final EntityPlayerMPFake fakePlayer) {
        for (Optional<SavedData> optional : server.getDataStorage().cache.values()) {
            if (optional.orElse(null) instanceof MapItemSavedData mapData) {
                mapData.carriedByPlayers.remove(fakePlayer);
                mapData.carriedBy.removeIf(holdingPlayer -> holdingPlayer.player == fakePlayer);
            }
        }
    }
}
