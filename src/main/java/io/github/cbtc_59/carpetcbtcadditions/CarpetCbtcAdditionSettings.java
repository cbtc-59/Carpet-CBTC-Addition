/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions;

import carpet.api.settings.Rule;
import carpet.api.settings.RuleCategory;

public final class CarpetCbtcAdditionSettings {
    public static final String CBTC = "CBTC";

    private CarpetCbtcAdditionSettings() {
    }

    @Rule(categories = {RuleCategory.BUGFIX, CBTC})
    public static boolean fakePlayerReloginMapLeakFix = false;

    @Rule(categories = {RuleCategory.BUGFIX, CBTC})
    public static ChunkReloadFixesMode chunkReloadFixes = ChunkReloadFixesMode.CUSTOM;

    @Rule(categories = {RuleCategory.BUGFIX, CBTC}, validators = ChunkReloadFixesChildValidator.class)
    public static boolean scheduledTickOrderFix = false;

    @Rule(categories = {RuleCategory.BUGFIX, CBTC}, validators = ChunkReloadFixesChildValidator.class)
    public static boolean scheduledTickTimelineFix = false;

    @Rule(categories = {RuleCategory.BUGFIX, CBTC}, validators = ChunkReloadFixesChildValidator.class)
    public static boolean blockEntityTickOrderFix = false;

    @Rule(categories = {RuleCategory.BUGFIX, CBTC}, validators = ChunkReloadFixesChildValidator.class)
    public static boolean minecartItemTickOrderFix = false;

    @Rule(categories = {RuleCategory.BUGFIX, CBTC}, validators = ChunkReloadFixesChildValidator.class)
    public static boolean blockEventQueueFix = false;

    @Rule(categories = {RuleCategory.BUGFIX, CBTC}, validators = ChunkReloadFixesChildValidator.class)
    public static boolean movingPistonProgressFix = false;

    @Rule(categories = {RuleCategory.BUGFIX, CBTC}, validators = ChunkReloadFixesChildValidator.class)
    public static boolean entityQueryOrderFix = false;

    @Rule(categories = {RuleCategory.BUGFIX, CBTC}, validators = ChunkReloadFixesChildValidator.class)
    public static boolean chunkTickOrderFix = false;

    @Rule(categories = {RuleCategory.BUGFIX, CBTC}, validators = ChunkReloadFixesChildValidator.class)
    public static boolean gameEventListenerOrderFix = false;

    @Rule(categories = {RuleCategory.BUGFIX, CBTC}, validators = ChunkReloadFixesChildValidator.class)
    public static boolean minecartTransientStateFix = false;
}
