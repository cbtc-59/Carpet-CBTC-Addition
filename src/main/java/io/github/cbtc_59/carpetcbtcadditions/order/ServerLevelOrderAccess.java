/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

public interface ServerLevelOrderAccess {
    ReloadOrderManager cbtc$getOrCreateOrderManager();

    ReloadOrderManager cbtc$peekOrderManager();
}
