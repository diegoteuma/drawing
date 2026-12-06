package com.assignment.drawing.command;

import static com.assignment.drawing.command.Arguments.colour;
import static com.assignment.drawing.command.Arguments.integer;

final class StandardCommands {
    private StandardCommands() {
    }

    static CommandRegistry registry() {
        return new CommandRegistry()
                .register(new CommandSpec('C', 2, "C w h",
                        args -> new CreateCanvasCommand(integer(args[0]), integer(args[1]))))
                .register(new CommandSpec('L', 4, "L x1 y1 x2 y2",
                        args -> new DrawLineCommand(
                                integer(args[0]), integer(args[1]), integer(args[2]), integer(args[3]))))
                .register(new CommandSpec('R', 4, "R x1 y1 x2 y2",
                        args -> new DrawRectangleCommand(
                                integer(args[0]), integer(args[1]), integer(args[2]), integer(args[3]))))
                .register(new CommandSpec('B', 3, "B x y c",
                        args -> new FillCommand(integer(args[0]), integer(args[1]), colour(args[2]))))
                .register(new CommandSpec('Q', 0, "Q",
                        args -> new QuitCommand()));
    }
}
