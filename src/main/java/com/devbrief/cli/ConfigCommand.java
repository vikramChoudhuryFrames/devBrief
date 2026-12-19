package com.devbrief.cli;

import com.devbrief.config.ConfigManager;
import com.devbrief.config.DevBriefConfig;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.util.function.Consumer;

/**
 * CLI subcommands for managing DevBrief configuration.
 */
@Command(
        name = "config",
        mixinStandardHelpOptions = true,
        description = "Manage DevBrief configuration"
)
public class ConfigCommand {

    @Command(name = "set-key", description = "Set the AI provider API key")
    public int setKey(@Parameters(index = "0", paramLabel = "<key>", description = "API key") String key) {
        return updateConfig(config -> config.setApiKey(key), "API key saved.");
    }

    @Command(name = "set-model", description = "Set the AI model")
    public int setModel(@Parameters(index = "0", paramLabel = "<model>", description = "Model name") String model) {
        return updateConfig(config -> config.setModel(model), "Model set to: " + model);
    }

    private int updateConfig(Consumer<DevBriefConfig> updater, String successMessage) {
        try {
            DevBriefConfig config = ConfigManager.load();
            updater.accept(config);
            ConfigManager.save(config);
            System.out.println(successMessage);
            return 0;
        } catch (IOException e) {
            System.err.println(e.getMessage());
            return 1;
        }
    }
}
