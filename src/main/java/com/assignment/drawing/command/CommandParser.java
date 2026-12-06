package com.assignment.drawing.command;

import com.assignment.drawing.error.InvalidCommandException;

import java.util.Arrays;

public final class CommandParser {

    private final CommandRegistry registry;

    public CommandParser(CommandRegistry registry) {
        this.registry = registry;
    }

    public Command parse(String line) {
        if (line == null || line.isBlank()) {
            throw new InvalidCommandException("Empty command. Available commands: " + registry.availableSymbols());
        }
        String[] parts = line.trim().split("\\s+");
        String token = parts[0];
        CommandSpec spec = token.length() == 1 ? registry.find(token.charAt(0)).orElse(null) : null;
        if (spec == null) {
            throw new InvalidCommandException(
                    "Unknown command '" + token + "'. Available commands: " + registry.availableSymbols());
        }
        String[] arguments = Arrays.copyOfRange(parts, 1, parts.length);
        if (arguments.length != spec.argumentCount()) {
            throw new InvalidCommandException("Wrong number of arguments. Usage: " + spec.usage());
        }
        return spec.factory().apply(arguments);
    }
}