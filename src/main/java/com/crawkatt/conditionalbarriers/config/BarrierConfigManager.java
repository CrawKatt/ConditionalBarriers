package com.crawkatt.conditionalbarriers.config;

import com.crawkatt.conditionalbarriers.ConditionalBarriers;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class BarrierConfigManager {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(ConditionalBarriers.MOD_ID + ".json");

    private static volatile BarrierConfig config = BarrierConfig.defaults();

    private BarrierConfigManager() {
    }

    public static synchronized void load() {
        if (Files.notExists(CONFIG_PATH)) {
            config = BarrierConfig.defaults();
            write(config);
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            BarrierConfig loaded = GSON.fromJson(reader, BarrierConfig.class);
            if (loaded == null) {
                ConditionalBarriers.LOGGER.warn("Configuration {} is empty; using defaults", CONFIG_PATH);
                config = BarrierConfig.defaults();
                return;
            }

            loaded.normalize();
            config = loaded;
        } catch (IOException | JsonParseException exception) {
            ConditionalBarriers.LOGGER.error("Failed to read configuration {}; keeping the previous configuration", CONFIG_PATH, exception);
        }
    }

    public static void reload() {
        load();
    }

    public static BarrierConfig get() {
        return config;
    }

    private static void write(BarrierConfig value) {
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
            ConditionalBarriers.LOGGER.error("Failed to write configuration {}", CONFIG_PATH, exception);
        }
    }
}
