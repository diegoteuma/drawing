package com.assignment.drawing.command;

import java.util.function.Function;

public record CommandSpec(char symbol, int argumentCount, String usage, Function<String[], Command> factory) {

    public CommandSpec {
        symbol = Character.toUpperCase(symbol);
        if (usage == null || usage.isBlank() || factory == null) {
            throw new IllegalArgumentException("usage and factory are required");
        }
    }
}