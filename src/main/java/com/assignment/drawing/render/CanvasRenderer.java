package com.assignment.drawing.render;

import com.assignment.drawing.domain.Canvas;

public final class CanvasRenderer {

    private static final char HORIZONTAL_BORDER = '-';
    private static final char VERTICAL_BORDER = '|';

    public String render(Canvas canvas) {
        String newLine = System.lineSeparator();
        String horizontal = String.valueOf(HORIZONTAL_BORDER).repeat(canvas.width() + 2);
        StringBuilder out = new StringBuilder((canvas.width() + 2 + newLine.length()) * (canvas.height() + 2));
        out.append(horizontal).append(newLine);
        for (int y = 1; y <= canvas.height(); y++) {
            out.append(VERTICAL_BORDER);
            for (int x = 1; x <= canvas.width(); x++) {
                out.append(canvas.at(x, y));
            }
            out.append(VERTICAL_BORDER).append(newLine);
        }
        return out.append(horizontal).append(newLine).toString();
    }
}