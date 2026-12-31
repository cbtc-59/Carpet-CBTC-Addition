/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions;

import carpet.api.settings.Rule;
import carpet.api.settings.RuleCategory;

public final class CarpetCbtcAdditionSettings {
    private CarpetCbtcAdditionSettings() {
    }

    @Rule(categories = RuleCategory.BUGFIX)
    public static boolean fakePlayerReloginMapLeakFix = false;

    @Rule(categories = RuleCategory.BUGFIX)
    public static boolean chunkReloadFixes = false;

    @Rule(categories = RuleCategory.BUGFIX)
    public static boolean scheduledTickOrderFix = false;

    @Rule(categories = RuleCategory.BUGFIX)
    public static boolean blockEntityTickOrderFix = false;

    @Rule(categories = RuleCategory.BUGFIX)
    public static boolean minecartItemTickOrderFix = false;

    @Rule(categories = RuleCategory.BUGFIX)
    public static boolean blockEventQueueFix = false;

    @Rule(categories = RuleCategory.BUGFIX)
    public static boolean movingPistonProgressFix = false;

    @Rule(categories = RuleCategory.BUGFIX)
    public static boolean entityQueryOrderFix = false;

    @Rule(categories = RuleCategory.BUGFIX)
    public static boolean chunkTickOrderFix = false;

    @Rule(categories = RuleCategory.BUGFIX)
    public static boolean gameEventListenerOrderFix = false;

    @Rule(categories = RuleCategory.BUGFIX)
    public static boolean minecartTransientStateFix = false;
}
