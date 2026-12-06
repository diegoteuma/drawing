package com.assignment.drawing.command;

import com.assignment.drawing.domain.Drawing;

@FunctionalInterface
public interface Command {
    CommandResult execute(Drawing drawing);
}