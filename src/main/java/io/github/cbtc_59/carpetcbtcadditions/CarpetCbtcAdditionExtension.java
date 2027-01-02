/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions;

import carpet.CarpetExtension;
import carpet.CarpetServer;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

public final class CarpetCbtcAdditionExtension implements CarpetExtension {
    private static final CarpetCbtcAdditionExtension INSTANCE = new CarpetCbtcAdditionExtension();
    private static final String TRANSLATION_PATH = "assets/carpet-cbtc-addition/lang/%s.json";
    private static final Gson GSON = new Gson();

    private CarpetCbtcAdditionExtension() {
    }

    public static CarpetCbtcAdditionExtension getInstance() {
        return INSTANCE;
    }

    @Override
    public void onGameStarted() {
        CarpetServer.settingsManager.parseSettingsClass(CarpetCbtcAdditionSettings.class);
        ChunkReloadFixesController.onGameStarted();
    }

    @Override
    public void onServerLoaded(MinecraftServer server) {
        ChunkReloadFixesController.onServerLoaded(server, CarpetServer.settingsManager);
    }

    @Override
    public void onServerClosed(MinecraftServer server) {
        ChunkReloadFixesController.onServerClosed();
    }

    @Override
    public Map<String, String> canHasTranslations(String lang) {
        Map<String, String> translations = loadTranslations(lang);
        if (translations.isEmpty() && !"en_us".equals(lang)) {
            return loadTranslations("en_us");
        }
        return translations;
    }

    private static Map<String, String> loadTranslations(String lang) {
        String path = TRANSLATION_PATH.formatted(lang);
        InputStream input = CarpetCbtcAdditionExtension.class.getClassLoader().getResourceAsStream(path);
        if (input == null) {
            return Collections.emptyMap();
        }
        try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            Map<String, String> translations = GSON.fromJson(
                    reader,
                    new TypeToken<Map<String, String>>() {
                    }.getType()
            );
            if (translations == null) {
                return Collections.emptyMap();
            }
            return translations;
        } catch (IOException | RuntimeException exception) {
            return Collections.emptyMap();
        }
    }
}
