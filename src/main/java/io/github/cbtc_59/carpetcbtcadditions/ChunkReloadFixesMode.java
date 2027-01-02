/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions;

/**
 * 区块重载修复总控的三态模式。
 *
 * <p>枚举名会被 Carpet 以小写形式写入配置，因此保留 TRUE/FALSE 以兼容旧配置值。</p>
 */
public enum ChunkReloadFixesMode {
    FALSE,
    TRUE,
    CUSTOM
}
