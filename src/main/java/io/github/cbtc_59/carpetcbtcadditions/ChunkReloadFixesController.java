/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions;

import carpet.api.settings.CarpetRule;
import carpet.api.settings.InvalidRuleValueException;
import carpet.api.settings.RuleHelper;
import carpet.api.settings.SettingsManager;
import net.minecraft.commands.CommandSourceStack;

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

    private ChunkReloadFixesController() {
    }

    public static void onGameStarted() {
        configurationLoading = true;
    }

    public static void onServerLoaded(SettingsManager settingsManager) {
        configurationLoading = false;
        register(settingsManager);
    }

    public static void onServerClosed() {
        configurationLoading = true;
    }

    private static void register(SettingsManager settingsManager) {
        if (REGISTERED_MANAGERS.add(settingsManager)) {
            settingsManager.registerRuleObserver(ChunkReloadFixesController::onRuleChanged);
        }
    }

    private static void onRuleChanged(CommandSourceStack source, CarpetRule<?> rule, String userInput) {
        if (!configurationLoading && MASTER_RULE_NAME.equals(rule.name())) {
            boolean enabled = RuleHelper.getBooleanValue(rule);
            for (String childRuleName : CHILD_RULE_NAMES) {
                CarpetRule<?> childRule = rule.settingsManager().getCarpetRule(childRuleName);
                if (childRule == null) {
                    throw new IllegalStateException("未注册重载修复规则：" + childRuleName);
                }
                try {
                    childRule.set(source, Boolean.toString(enabled));
                } catch (InvalidRuleValueException exception) {
                    throw new IllegalStateException("更新重载修复规则失败：" + childRuleName, exception);
                }
            }
        }
    }
}
