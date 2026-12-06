package com.assignment.drawing.domain;

import com.assignment.drawing.error.CanvasNotCreatedException;

public final class Drawing {

    private Canvas canvas;

    public void createCanvas(int width, int height) {
        this.canvas = Canvas.create(width, height); // throws before the assignment on invalid input
    }

    public void drawLine(int x1, int y1, int x2, int y2) {
        canvas().drawLine(x1, y1, x2, y2);
    }

    public void drawRectangle(int x1, int y1, int x2, int y2) {
        canvas().drawRectangle(x1, y1, x2, y2);
    }

    public void fill(int x, int y, char colour) {
        canvas().fill(x, y, colour);
    }

    public Canvas canvas() {
        if (canvas == null) {
            throw new CanvasNotCreatedException();
        }
        return canvas;
    }
}