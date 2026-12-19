package com.devbrief.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads and writes {@link DevBriefConfig} from {@code ~/.devbrief/config.json}.
 */
public final class ConfigManager {

    private static final Path CONFIG_PATH = Path.of(
            System.getProperty("user.home"), ".devbrief", "config.json");
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private ConfigManager() {
    }

    /**
     * Loads the configuration from {@code ~/.devbrief/config.json}, or returns a
     * default empty {@link DevBriefConfig} if the file does not exist yet.
     */
    public static DevBriefConfig load() throws IOException {
        if (!Files.exists(CONFIG_PATH)) {
            return new DevBriefConfig();
        }
        try {
            return MAPPER.readValue(CONFIG_PATH.toFile(), DevBriefConfig.class);
        } catch (JsonProcessingException e) {
            throw new IOException(
                    "Invalid JSON in config file at " + CONFIG_PATH + ". Please fix or delete the file.", e);
        }
    }

    /**
     * Saves the given configuration to {@code ~/.devbrief/config.json}, creating
     * the {@code ~/.devbrief} directory if it does not exist.
     */
    public static void save(DevBriefConfig config) throws IOException {
        Path parent = CONFIG_PATH.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        MAPPER.writerWithDefaultPrettyPrinter().writeValue(CONFIG_PATH.toFile(), config);
    }
}
