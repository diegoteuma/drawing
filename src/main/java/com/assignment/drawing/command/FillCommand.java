package com.assignment.drawing.command;

import com.assignment.drawing.domain.Drawing;

record FillCommand(int x, int y, char colour) implements Command {

    @Override
    public CommandResult execute(Drawing drawing) {
        drawing.fill(x, y, colour);
        return CommandResult.REDRAW;
    }
}