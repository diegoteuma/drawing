package com.assignment.drawing.domain;

import com.assignment.drawing.error.InvalidDrawingException;
import com.assignment.drawing.render.CanvasRenderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CanvasTest {

    private static String picture(Canvas canvas) {
        return new CanvasRenderer().render(canvas).replace(System.lineSeparator(), "\n");
    }

    @ParameterizedTest
    @CsvSource({"0,5", "5,0", "-1,5", "5,-1"})
    void rejectsNonPositiveSize(int width, int height) {
        assertThrows(InvalidDrawingException.class, () -> Canvas.create(width, height));
    }

    @Test
    void rejectsTooManyCellsWithoutOverflowing() {
        assertThrows(InvalidDrawingException.class, () -> Canvas.create(Integer.MAX_VALUE, Integer.MAX_VALUE));
        assertThrows(InvalidDrawingException.class, () -> Canvas.create(1001, 1000));
        assertDoesNotThrow(() -> Canvas.create(1000, 1000));
    }

    @Test
    void startsBlank() {
        Canvas canvas = Canvas.create(3, 2);
        assertEquals(Canvas.BLANK, canvas.at(1, 1));
        assertEquals(Canvas.BLANK, canvas.at(3, 2));
    }

    @ParameterizedTest
    @CsvSource({"0,1", "6,1", "1,0", "1,4"})
    void rejectsCoordinatesOutsideEveryEdge(int x, int y) {
        Canvas canvas = Canvas.create(5, 3);
        assertThrows(InvalidDrawingException.class, () -> canvas.drawLine(x, y, x, y));
        assertThrows(InvalidDrawingException.class, () -> canvas.drawRectangle(1, 1, x, y));
        assertThrows(InvalidDrawingException.class, () -> canvas.fill(x, y, 'o'));
        assertThrows(InvalidDrawingException.class, () -> canvas.at(x, y));
    }

    @Test
    void drawsHorizontalAndVerticalLinesInEitherDirection() {
        Canvas canvas = Canvas.create(5, 3);
        canvas.drawLine(4, 1, 2, 1);
        canvas.drawLine(5, 3, 5, 1);
        assertEquals("""
                -------
                | xxxx|
                |    x|
                |    x|
                -------
                """, picture(canvas));
    }

    @Test
    void rejectsDiagonalLineWithoutDrawingAnything() {
        Canvas canvas = Canvas.create(5, 5);
        assertThrows(InvalidDrawingException.class, () -> canvas.drawLine(1, 1, 3, 3));
        assertEquals(Canvas.BLANK, canvas.at(1, 1));
    }

    @Test
    void failedShapeLeavesCanvasUntouched() {
        Canvas canvas = Canvas.create(5, 5);
        assertThrows(InvalidDrawingException.class, () -> canvas.drawRectangle(1, 1, 9, 9));
        assertEquals(Canvas.BLANK, canvas.at(1, 1));
    }

    @Test
    void drawsRectangleFromAnyPairOfOppositeCorners() {
        Canvas a = Canvas.create(5, 4);
        Canvas b = Canvas.create(5, 4);
        a.drawRectangle(2, 1, 4, 3);
        b.drawRectangle(4, 3, 2, 1);
        assertEquals(picture(a), picture(b));
        assertEquals("""
                -------
                | xxx |
                | x x |
                | xxx |
                |     |
                -------
                """, picture(a));
    }

    @Test
    void rectangleMayTouchAllCanvasEdgesAndBeDegenerate() {
        Canvas canvas = Canvas.create(3, 3);
        canvas.drawRectangle(1, 1, 3, 3);
        assertEquals(Canvas.BLANK, canvas.at(2, 2));
        Canvas single = Canvas.create(3, 3);
        single.drawRectangle(2, 2, 2, 2);
        assertEquals(Canvas.LINE, single.at(2, 2));
    }

    @Test
    void fillStopsAtLinesAndRectangles() {
        Canvas canvas = Canvas.create(7, 3);
        canvas.drawRectangle(1, 1, 3, 3);
        canvas.fill(2, 2, 'o');
        canvas.fill(6, 2, 'z');
        assertEquals("""
                ---------
                |xxxzzzz|
                |xoxzzzz|
                |xxxzzzz|
                ---------
                """, picture(canvas));
    }

    @Test
    void fillOnAnOccupiedCellLeavesTheCanvasUnchanged() {
        Canvas canvas = Canvas.create(5, 3);
        canvas.drawLine(1, 2, 3, 2);
        canvas.fill(5, 3, 'o');
        String before = picture(canvas);
        canvas.fill(2, 2, 'k'); // on a drawn line
        canvas.fill(5, 3, 'p'); // on an area that was already filled
        assertEquals(before, picture(canvas));
    }

    @Test
    void fillingWithBlankChangesNothing() {
        Canvas canvas = Canvas.create(3, 2);
        canvas.fill(1, 1, ' ');
        assertEquals(Canvas.BLANK, canvas.at(3, 2));
    }

    @Test
    void fillMovesOnlyThroughFourNeighbours() {
        Canvas canvas = Canvas.create(3, 3);
        canvas.drawLine(2, 1, 2, 2);
        canvas.drawLine(1, 2, 1, 2);
        canvas.drawLine(3, 2, 3, 2);
        canvas.drawLine(2, 3, 2, 3);
        // (1,1) is closed in by the cells to its right and below; diagonal (2,2) must not leak
        canvas.fill(1, 1, 'o');
        assertEquals('o', canvas.at(1, 1));
        assertEquals(Canvas.BLANK, canvas.at(3, 1));
    }

    @Test
    void anyPrintableCharacterIsAValidColourIncludingBlankAndBorderLookAlikes() {
        for (char colour : new char[]{'x', '-', '|', ' '}) {
            Canvas canvas = Canvas.create(2, 2);
            canvas.drawLine(1, 1, 2, 1);
            assertDoesNotThrow(() -> canvas.fill(1, 2, colour));
            assertEquals(colour, canvas.at(2, 2));
        }
    }

    @Test
    void rejectsControlAndSurrogateColoursWithoutChangingTheCanvas() {
        Canvas canvas = Canvas.create(2, 2);
        assertThrows(InvalidDrawingException.class, () -> canvas.fill(1, 1, '\0'));
        assertThrows(InvalidDrawingException.class, () -> canvas.fill(1, 1, '\n'));
        assertThrows(InvalidDrawingException.class, () -> canvas.fill(1, 1, '\uD83D'));
        assertEquals(Canvas.BLANK, canvas.at(1, 1));
    }

    @Test
    void fillsLongThinCanvasWithoutStackOverflow() {
        Canvas canvas = Canvas.create(1, 500_000);
        canvas.fill(1, 1, 'o');
        assertEquals('o', canvas.at(1, 500_000));
    }

    @Test
    void fillsEveryCellOfAMaximumSizeCanvas() {
        Canvas canvas = Canvas.create(1000, 1000);
        canvas.fill(500, 500, 'o');
        for (int y = 1; y <= 1000; y++) {
            for (int x = 1; x <= 1000; x++) {
                if (canvas.at(x, y) != 'o') {
                    fail("cell " + x + "," + y + " not filled");
                }
            }
        }
    }

    @Test
    void fillsAWindingCorridorEntirely() {
        Canvas canvas = Canvas.create(5, 5);
        canvas.drawLine(1, 2, 4, 2);
        canvas.drawLine(2, 4, 5, 4);
        canvas.fill(1, 1, 'o');
        assertEquals('o', canvas.at(1, 5));
        assertEquals('o', canvas.at(5, 5));
        assertEquals(Canvas.LINE, canvas.at(3, 2));
    }
}
