/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

public interface EntityOrderAccess {
    long cbtc$getEntityTickOrder();

    void cbtc$setEntityTickOrder(long order);

    boolean cbtc$takePendingRestoredEntityOrder();
}
