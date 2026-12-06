package com.assignment.drawing.render;

import com.assignment.drawing.domain.Canvas;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CanvasRendererTest {

    @Test
    void framesTheCanvasWithABorder() {
        Canvas canvas = Canvas.create(4, 2);
        canvas.drawLine(1, 1, 2, 1);
        String nl = System.lineSeparator();
        assertEquals("------" + nl + "|xx  |" + nl + "|    |" + nl + "------" + nl, new CanvasRenderer().render(canvas));
    }
}