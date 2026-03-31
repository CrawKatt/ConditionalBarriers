package com.crawkatt.conditionalbarriers.config;

import com.crawkatt.conditionalbarriers.ConditionalBarriers;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class ConditionalBarriersConfigManager {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(ConditionalBarriers.MOD_ID + ".json");

    private static ConditionalBarriersConfig config = ConditionalBarriersConfig.createDefault();

    private ConditionalBarriersConfigManager() {
    }

    public static synchronized void load() {
        if (Files.notExists(CONFIG_PATH)) {
            ConditionalBarriersConfig defaults = ConditionalBarriersConfig.createDefault();
            defaults.normalize();
            config = defaults;
            writeConfig(defaults);
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            ConditionalBarriersConfig loaded = GSON.fromJson(reader, ConditionalBarriersConfig.class);
            if (loaded == null) {
                ConditionalBarriers.LOGGER.warn("Configuration file was empty, regenerating {}", CONFIG_PATH);
                ConditionalBarriersConfig defaults = ConditionalBarriersConfig.createDefault();
                defaults.normalize();
                config = defaults;
                writeConfig(defaults);
                return;
            }

            loaded.normalize();
            config = loaded;
        } catch (IOException exception) {
            ConditionalBarriers.LOGGER.error("Failed to read config file {}", CONFIG_PATH, exception);
        }
    }

    public static synchronized void reload() {
        load();
    }

    public static synchronized ConditionalBarriersConfig getConfig() {
        return config;
    }

    private static void writeConfig(ConditionalBarriersConfig value) {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(
                    CONFIG_PATH,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            )) {
                GSON.toJson(value, writer);
            }
        } catch (IOException exception) {
            ConditionalBarriers.LOGGER.error("Failed to write config file {}", CONFIG_PATH, exception);
        }
    }
}
