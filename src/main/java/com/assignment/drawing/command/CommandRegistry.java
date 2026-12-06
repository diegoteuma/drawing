package com.assignment.drawing.command;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class CommandRegistry {

    private final Map<Character, CommandSpec> bySymbol = new LinkedHashMap<>();

    public CommandRegistry register(CommandSpec spec) {
        if (bySymbol.putIfAbsent(spec.symbol(), spec) != null) {
            throw new IllegalArgumentException("Command '" + spec.symbol() + "' is already registered.");
        }
        return this;
    }

    public Optional<CommandSpec> find(char symbol) {
        return Optional.ofNullable(bySymbol.get(Character.toUpperCase(symbol)));
    }

    public String availableSymbols() {
        return bySymbol.keySet().stream().map(String::valueOf).collect(Collectors.joining(", "));
    }

    public static CommandRegistry standard() {
        return StandardCommands.registry();
    }
}