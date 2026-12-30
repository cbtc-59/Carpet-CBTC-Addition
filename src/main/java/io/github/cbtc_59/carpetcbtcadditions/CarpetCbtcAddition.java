/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions;

import carpet.CarpetServer;
import net.fabricmc.api.ModInitializer;

public final class CarpetCbtcAddition implements ModInitializer {
    @Override
    public void onInitialize() {
        CarpetServer.manageExtension(CarpetCbtcAdditionExtension.getInstance());
    }
}
