package com.assignment.drawing.command;

import com.assignment.drawing.domain.Drawing;

record QuitCommand() implements Command {

    @Override
    public CommandResult execute(Drawing drawing) {
        return CommandResult.QUIT;
    }
}
