package com.assignment.drawing.cli;

import com.assignment.drawing.command.Command;
import com.assignment.drawing.command.CommandParser;
import com.assignment.drawing.command.CommandRegistry;
import com.assignment.drawing.domain.Drawing;
import com.assignment.drawing.error.DrawingException;
import com.assignment.drawing.render.CanvasRenderer;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public final class ConsoleApplication {

    static final String PROMPT = "enter command: ";

    private final Drawing drawing;
    private final CommandParser parser;
    private final CanvasRenderer renderer;

    public ConsoleApplication() {
        this(new Drawing(), new CommandParser(CommandRegistry.standard()), new CanvasRenderer());
    }

    public ConsoleApplication(Drawing drawing, CommandParser parser, CanvasRenderer renderer) {
        this.drawing = drawing;
        this.parser = parser;
        this.renderer = renderer;
    }

    public void run(InputStream input, PrintStream output) {
        Scanner scanner = new Scanner(input, StandardCharsets.UTF_8);
        boolean running = true;
        while (running) {
            output.print(PROMPT);
            output.flush();
            if (!scanner.hasNextLine()) {
                output.println();
                return;
            }
            running = handle(scanner.nextLine(), output);
        }
    }

    private boolean handle(String line, PrintStream output) {
        try {
            Command command = parser.parse(line);
            switch (command.execute(drawing)) {
                case REDRAW -> output.print(renderer.render(drawing.canvas()));
                case QUIT -> {
                    return false;
                }
            }
        } catch (DrawingException e) {
            output.println(e.getMessage());
        } catch (RuntimeException e) {
            output.println("Unexpected error (" + e.getClass().getSimpleName() + "): " + e.getMessage());
        }
        return true;
    }
}