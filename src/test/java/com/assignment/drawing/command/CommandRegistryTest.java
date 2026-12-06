package com.assignment.drawing.command;

import com.assignment.drawing.domain.Canvas;
import com.assignment.drawing.domain.Drawing;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommandRegistryTest {

    @Test
    void rejectsDuplicateSymbols() {
        CommandRegistry registry = CommandRegistry.standard();
        CommandSpec duplicate = new CommandSpec('l', 0, "l", args -> drawing -> CommandResult.REDRAW);
        assertThrows(IllegalArgumentException.class, () -> registry.register(duplicate));
    }

    @Test
    void aNewCommandNeedsOnlyARegistration() {
        CommandRegistry registry = CommandRegistry.standard().register(
                new CommandSpec('P', 2, "P x y", args -> {
                    int x = Integer.parseInt(args[0]);
                    int y = Integer.parseInt(args[1]);
                    return drawing -> {
                        drawing.drawLine(x, y, x, y);
                        return CommandResult.REDRAW;
                    };
                }));
        Drawing drawing = new Drawing();
        CommandParser parser = new CommandParser(registry);
        parser.parse("C 3 3").execute(drawing);
        parser.parse("P 2 2").execute(drawing);
        assertEquals(Canvas.LINE, drawing.canvas().at(2, 2));
        assertEquals("C, L, R, B, Q, P", registry.availableSymbols());
    }
}