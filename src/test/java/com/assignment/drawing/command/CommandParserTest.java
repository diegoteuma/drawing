package com.assignment.drawing.command;

import com.assignment.drawing.domain.Drawing;
import com.assignment.drawing.error.InvalidCommandException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CommandParserTest {

    private final CommandParser parser = new CommandParser(CommandRegistry.standard());

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void explainsEmptyInput(String input) {
        InvalidCommandException e = assertThrows(InvalidCommandException.class, () -> parser.parse(input));
        assertTrue(e.getMessage().contains("C, L, R, B, Q"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Z 1 2", "CC 1 2", "10", "?"})
    void rejectsUnknownCommands(String input) {
        InvalidCommandException e = assertThrows(InvalidCommandException.class, () -> parser.parse(input));
        assertTrue(e.getMessage().startsWith("Unknown command"), e.getMessage());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "C 5|Usage: C w h",
            "L 1 2 3|Usage: L x1 y1 x2 y2",
            "R 1 2 3 4 5|Usage: R x1 y1 x2 y2",
            "B 1 1|Usage: B x y c",
            "Q now|Usage: Q"})
    void wrongArgumentCountShowsUsage(String input, String expected) {
        InvalidCommandException e = assertThrows(InvalidCommandException.class, () -> parser.parse(input));
        assertTrue(e.getMessage().endsWith(expected), e.getMessage());
    }

    @Test
    void reportsNonIntegersAndMultiCharacterColours() {
        assertEquals("'abc' is not a valid integer.",
                assertThrows(InvalidCommandException.class, () -> parser.parse("C abc 4")).getMessage());
        assertEquals("'1.5' is not a valid integer.",
                assertThrows(InvalidCommandException.class, () -> parser.parse("L 1.5 1 1 1")).getMessage());
        assertTrue(assertThrows(InvalidCommandException.class, () -> parser.parse("B 1 1 oo")).getMessage()
                .contains("single character"));
    }

    @Test
    void toleratesExtraWhitespaceAndLowerCaseSymbols() {
        Drawing drawing = new Drawing();
        assertEquals(CommandResult.REDRAW, parser.parse("   c    3   2  ").execute(drawing));
        assertEquals(3, drawing.canvas().width());
        assertEquals(CommandResult.QUIT, parser.parse("q").execute(drawing));
    }

    @Test
    void colourKeepsItsCase() {
        Drawing drawing = new Drawing();
        parser.parse("C 2 1").execute(drawing);
        parser.parse("B 1 1 O").execute(drawing);
        assertEquals('O', drawing.canvas().at(1, 1));
    }

    @Test
    void syntaxErrorsAreDetectedBeforeAnythingRuns() {
        Drawing drawing = new Drawing();
        parser.parse("C 3 3").execute(drawing);
        assertThrows(InvalidCommandException.class, () -> parser.parse("L 1 1 x 1"));
        assertEquals(' ', drawing.canvas().at(1, 1));
    }

    @Test
    void producesOneInspectableObjectPerCommand() {
        assertEquals(new CreateCanvasCommand(20, 4), parser.parse("C 20 4"));
        assertEquals(new DrawLineCommand(1, 2, 6, 2), parser.parse("L 1 2 6 2"));
        assertEquals(new DrawRectangleCommand(14, 1, 18, 3), parser.parse("R 14 1 18 3"));
        assertEquals(new FillCommand(10, 3, 'o'), parser.parse("B 10 3 o"));
        assertEquals(new QuitCommand(), parser.parse("Q"));
        assertEquals("FillCommand[x=10, y=3, colour=o]", parser.parse("B 10 3 o").toString());
    }
}
