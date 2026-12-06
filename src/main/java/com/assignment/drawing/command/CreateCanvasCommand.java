package com.assignment.drawing.command;

import com.assignment.drawing.domain.Drawing;

record CreateCanvasCommand(int width, int height) implements Command {

    @Override
    public CommandResult execute(Drawing drawing) {
        drawing.createCanvas(width, height);
        return CommandResult.REDRAW;
    }
}