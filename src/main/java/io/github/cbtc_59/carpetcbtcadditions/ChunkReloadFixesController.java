/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions;

import carpet.api.settings.CarpetRule;
import carpet.api.settings.InvalidRuleValueException;
import carpet.api.settings.SettingsManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

public final class ChunkReloadFixesController {
    private static final String MASTER_RULE_NAME = "chunkReloadFixes";
    private static final List<String> CHILD_RULE_NAMES = List.of(
            "scheduledTickOrderFix",
            "scheduledTickTimelineFix",
            "blockEntityTickOrderFix",
            "minecartItemTickOrderFix",
            "blockEventQueueFix",
            "movingPistonProgressFix",
            "entityQueryOrderFix",
            "chunkTickOrderFix",
            "gameEventListenerOrderFix",
            "minecartTransientStateFix"
    );
    private static final Set<SettingsManager> REGISTERED_MANAGERS =
            Collections.newSetFromMap(new WeakHashMap<SettingsManager, Boolean>());
    private static volatile boolean configurationLoading = true;
    private static volatile boolean applyingMode;

    private ChunkReloadFixesController() {
    }

    public static void onGameStarted() {
        configurationLoading = true;
        applyingMode = false;
    }

    public static void onServerLoaded(
            final MinecraftServer server,
            final SettingsManager settingsManager
    ) {
        applyCurrentMode(settingsManager, server.createCommandSourceStack());
        configurationLoading = false;
        register(settingsManager);
    }

    public static void onServerClosed() {
        configurationLoading = true;
        applyingMode = false;
    }

    public static boolean isChildRuleChangeAllowed(final boolean newValue) {
        if (configurationLoading || applyingMode) {
            return true;
        }
        final ChunkReloadFixesMode mode = CarpetCbtcAdditionSettings.chunkReloadFixes;
        if (mode == ChunkReloadFixesMode.CUSTOM) {
            return true;
        }
        if (mode == ChunkReloadFixesMode.TRUE) {
            return newValue;
        }
        return !newValue;
    }

    private static void register(final SettingsManager settingsManager) {
        if (REGISTERED_MANAGERS.add(settingsManager)) {
            settingsManager.registerRuleObserver(ChunkReloadFixesController::onRuleChanged);
        }
    }

    private static void onRuleChanged(
            final CommandSourceStack source,
            final CarpetRule<?> rule,
            final String userInput
    ) {
        if (configurationLoading || applyingMode || !MASTER_RULE_NAME.equals(rule.name())) {
            return;
        }
        applyCurrentMode(rule.settingsManager(), source);
    }

    private static void applyCurrentMode(
            final SettingsManager settingsManager,
            final CommandSourceStack source
    ) {
        final ChunkReloadFixesMode mode = CarpetCbtcAdditionSettings.chunkReloadFixes;
        if (mode == ChunkReloadFixesMode.CUSTOM) {
            return;
        }
        final String targetValue;
        if (mode == ChunkReloadFixesMode.TRUE) {
            targetValue = "true";
        } else {
            targetValue = "false";
        }
        applyingMode = true;
        try {
            for (final String childRuleName : CHILD_RULE_NAMES) {
                final CarpetRule<?> childRule = settingsManager.getCarpetRule(childRuleName);
                if (childRule == null) {
                    throw new IllegalStateException("未注册重载修复规则：" + childRuleName);
                }
                try {
                    childRule.set(source, targetValue);
                } catch (InvalidRuleValueException exception) {
                    throw new IllegalStateException("更新重载修复规则失败：" + childRuleName, exception);
                }
            }
        } finally {
            applyingMode = false;
        }
    }
}
