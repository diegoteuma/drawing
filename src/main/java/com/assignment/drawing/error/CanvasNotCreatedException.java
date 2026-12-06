package com.assignment.drawing.error;

public final class CanvasNotCreatedException extends DrawingException {
    public CanvasNotCreatedException() {
        super("Create a canvas first, for example: C 20 4");
    }
}