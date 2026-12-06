package com.assignment.drawing.command;

import com.assignment.drawing.domain.Drawing;

record DrawLineCommand(int x1, int y1, int x2, int y2) implements Command {

    @Override
    public CommandResult execute(Drawing drawing) {
        drawing.drawLine(x1, y1, x2, y2);
        return CommandResult.REDRAW;
    }
}