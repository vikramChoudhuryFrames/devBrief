package com.devbrief.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;

/**
 * Entry point for the DevBrief CLI application.
 */
@Command(
        name = "devbrief",
        mixinStandardHelpOptions = true,
        description = "DevBrief CLI",
        subcommands = {ConfigCommand.class}
)
public class Main implements Runnable {

    @Override
    public void run() {
        CommandLine.usage(this, System.out);
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Main()).execute(args);
        System.exit(exitCode);
    }
}
