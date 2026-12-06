package com.assignment.drawing.domain;

import com.assignment.drawing.error.InvalidDrawingException;

import java.util.ArrayDeque;
import java.util.Queue;

public final class Canvas {

    /**
     * Upper bound on width x height, to keep memory predictable (about 2 MB of characters).
     */
    public static final int DEFAULT_MAX_CELLS = 1_000_000;
    public static final char BLANK = ' ';
    public static final char LINE = 'x';

    //four steps to the 4 orthogonal neighbours, in order: up, down, left, right
    private static final int[][] STEPS = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};

    private record Cell(int column, int row) {
    }

    private final int width;
    private final int height;
    private final char[][] cells; // [row][column], 0-based internally

    private Canvas(int width, int height) {
        this.width = width;
        this.height = height;
        this.cells = new char[height][width];
        for (char[] row : cells) {
            java.util.Arrays.fill(row, BLANK);
        }
    }

    public static Canvas create(int width, int height) {
        return create(width, height, DEFAULT_MAX_CELLS);
    }

    public static Canvas create(int width, int height, int maxCells) {
        if (width <= 0 || height <= 0) {
            throw new InvalidDrawingException("Canvas width and height must be positive.");
        }
        if ((long) width * height > maxCells) {
            throw new InvalidDrawingException("Canvas cannot have more than " + maxCells + " cells (width x height).");
        }
        return new Canvas(width, height);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public char at(int x, int y) {
        requireInside(x, y);
        return cells[y - 1][x - 1];
    }

    public void drawLine(int x1, int y1, int x2, int y2) {
        requireInside(x1, y1);
        requireInside(x2, y2);
        if (x1 != x2 && y1 != y2) {
            throw new InvalidDrawingException("Only horizontal or vertical lines are supported.");
        }
        paintSegment(x1, y1, x2, y2);
    }

    public void drawRectangle(int x1, int y1, int x2, int y2) {
        requireInside(x1, y1);
        requireInside(x2, y2);
        int left = Math.min(x1, x2);
        int right = Math.max(x1, x2);
        int top = Math.min(y1, y2);
        int bottom = Math.max(y1, y2);
        paintSegment(left, top, right, top);
        paintSegment(left, bottom, right, bottom);
        paintSegment(left, top, left, bottom);
        paintSegment(right, top, right, bottom);
    }

    public void fill(int x, int y, char colour) {
        requireInside(x, y);
        requireDrawable(colour);
        if (cells[y - 1][x - 1] != BLANK || colour == BLANK) {
            return;
        }

        Queue<Cell> pending = new ArrayDeque<>();
        cells[y - 1][x - 1] = colour;
        pending.add(new Cell(x - 1, y - 1));

        while (!pending.isEmpty()) {
            Cell current = pending.remove();
            for (int[] step : STEPS) {
                int column = current.column() + step[0];
                int row = current.row() + step[1];
                if (isBlank(column, row)) {
                    cells[row][column] = colour;
                    pending.add(new Cell(column, row));
                }
            }
        }
    }

    private boolean isBlank(int column, int row) {
        return column >= 0 && column < width && row >= 0 && row < height && cells[row][column] == BLANK;
    }

    private void paintSegment(int x1, int y1, int x2, int y2) {
        for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
            for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
                cells[y - 1][x - 1] = LINE;
            }
        }
    }

    private void requireInside(int x, int y) {
        if (x < 1 || x > width || y < 1 || y > height) {
            throw new InvalidDrawingException(
                    "Coordinates (" + x + ", " + y + ") are outside the canvas (x: 1-" + width + ", y: 1-" + height + ").");
        }
    }

    private static void requireDrawable(char colour) {
        if (Character.isISOControl(colour) || Character.isSurrogate(colour)) {
            throw new InvalidDrawingException("Fill colour must be a printable single character.");
        }
    }
}