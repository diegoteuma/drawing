package com.assignment.drawing.cli;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleApplicationTest {

    private static String run(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new ConsoleApplication().run(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8));
        return bytes.toString(StandardCharsets.UTF_8).replace(System.lineSeparator(), "\n");
    }

    @Test
    void producesTheAssignmentSampleOutput() {
        String transcript = run("""
                C 20 4
                L 1 2 6 2
                L 6 3 6 4
                R 14 1 18 3
                B 10 3 o
                Q
                """);
        String p = ConsoleApplication.PROMPT;
        String expected = p + """
                ----------------------
                |                    |
                |                    |
                |                    |
                |                    |
                ----------------------
                """ + p + """
                ----------------------
                |                    |
                |xxxxxx              |
                |                    |
                |                    |
                ----------------------
                """ + p + """
                ----------------------
                |                    |
                |xxxxxx              |
                |     x              |
                |     x              |
                ----------------------
                """ + p + """
                ----------------------
                |             xxxxx  |
                |xxxxxx       x   x  |
                |     x       xxxxx  |
                |     x              |
                ----------------------
                """ + p + """
                ----------------------
                |oooooooooooooxxxxxoo|
                |xxxxxxooooooox   xoo|
                |     xoooooooxxxxxoo|
                |     xoooooooooooooo|
                ----------------------
                """ + p;
        assertEquals(expected, transcript);
    }

    @Test
    void promptStaysOnTheSameLineAsTheInput() {
        assertTrue(run("Q\n").startsWith("enter command: "));
    }

    @Test
    void endOfInputEndsTheSessionCleanly() {
        assertDoesNotThrow(() -> run(""));
        assertTrue(run("C 1 1").contains("---\n| |\n---\n"));
    }

    @Test
    void everyKindOfErrorIsReportedAndTheSessionContinues() {
        String out = run("""
                B 1 1 o
                C 3 2
                L 1 1 2 1
                L 1 1 2 2
                L 0 0 1 1
                C abc 4
                C 0 1
                C 5000 5000
                Z
                
                B 3 1 o
                Q
                C 9 9
                """);
        assertTrue(out.contains("Create a canvas first"), out);
        assertTrue(out.contains("Only horizontal or vertical lines are supported."), out);
        assertTrue(out.contains("outside the canvas"), out);
        assertTrue(out.contains("'abc' is not a valid integer."), out);
        assertTrue(out.contains("Canvas width and height must be positive."), out);
        assertTrue(out.contains("more than 1000000 cells"), out);
        assertTrue(out.contains("Unknown command 'Z'"), out);
        assertTrue(out.contains("Empty command"), out);
        assertTrue(out.contains("|xxo|\n|ooo|\n"), out);
        assertFalse(out.contains("-----------"));
    }
}