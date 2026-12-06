package com.assignment.drawing.command;

import com.assignment.drawing.error.InvalidCommandException;

final class Arguments {
    private Arguments() {
    }

    static int integer(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new InvalidCommandException("'" + value + "' is not a valid integer.");
        }
    }

    static char colour(String value) {
        if (value.length() != 1) {
            throw new InvalidCommandException("Colour must be a single character, got '" + value + "'.");
        }
        return value.charAt(0);
    }
}