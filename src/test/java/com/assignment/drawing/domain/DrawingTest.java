package com.assignment.drawing.domain;

import com.assignment.drawing.error.CanvasNotCreatedException;
import com.assignment.drawing.error.InvalidDrawingException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DrawingTest {

    @Test
    void everyOperationNeedsACanvasFirst() {
        Drawing drawing = new Drawing();
        assertThrows(CanvasNotCreatedException.class, () -> drawing.drawLine(1, 1, 1, 1));
        assertThrows(CanvasNotCreatedException.class, () -> drawing.drawRectangle(1, 1, 1, 1));
        assertThrows(CanvasNotCreatedException.class, () -> drawing.fill(1, 1, 'o'));
        assertThrows(CanvasNotCreatedException.class, drawing::canvas);
    }

    @Test
    void rejectedReplacementKeepsTheCurrentCanvas() {
        Drawing drawing = new Drawing();
        drawing.createCanvas(3, 3);
        drawing.drawLine(1, 1, 3, 1);
        assertThrows(InvalidDrawingException.class, () -> drawing.createCanvas(5000, 5000));
        assertThrows(InvalidDrawingException.class, () -> drawing.createCanvas(0, 3));
        assertEquals(3, drawing.canvas().width());
        assertEquals(Canvas.LINE, drawing.canvas().at(2, 1));
    }

    @Test
    void creatingACanvasStartsFromScratch() {
        Drawing drawing = new Drawing();
        drawing.createCanvas(3, 3);
        drawing.drawLine(1, 1, 3, 1);
        drawing.createCanvas(2, 2);
        assertEquals(Canvas.BLANK, drawing.canvas().at(1, 1));
    }
}
