/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions;

import carpet.api.settings.CarpetRule;
import carpet.api.settings.RuleHelper;
import carpet.api.settings.Validator;
import carpet.utils.Messenger;
import carpet.utils.Translations;
import net.minecraft.commands.CommandSourceStack;

public final class ChunkReloadFixesChildValidator extends Validator<Boolean> {
    private static final String FAILURE_TRANSLATION = "carpet.rule.chunkReloadFixes.childLocked";
    private static final String FAILURE_FALLBACK =
            "总控当前为 %s，请先将 chunkReloadFixes 设为 custom，再单独修改子规则";

    public ChunkReloadFixesChildValidator() {
    }

    @Override
    public Boolean validate(
            final CommandSourceStack source,
            final CarpetRule<Boolean> rule,
            final Boolean newValue,
            final String userInput
    ) {
        if (newValue != null && ChunkReloadFixesController.isChildRuleChangeAllowed(newValue)) {
            return newValue;
        }
        return null;
    }

    @Override
    public void notifyFailure(
            final CommandSourceStack source,
            final CarpetRule<Boolean> rule,
            final String providedValue
    ) {
        if (source == null) {
            return;
        }
        final String mode = RuleHelper.toRuleString(CarpetCbtcAdditionSettings.chunkReloadFixes);
        Messenger.m(
                source,
                "r " + Translations.tr(FAILURE_TRANSLATION, FAILURE_FALLBACK).formatted(mode)
        );
    }
}
