# Drawing program

A small console drawing program: create a canvas, draw lines and rectangles, bucket-fill areas.

## Requirements

Java 21 and Maven 3.9+.

## Build, test, run

```bash
mvn test                              # run the tests
mvn package                           # build target/drawing.jar
java -jar target/drawing.jar          # start the program
java -jar target/drawing.jar < docs/sample-input.txt   # replay a scripted session
```

## Commands

| Command | Meaning |
|---|---|
| `C w h` | New canvas of width `w` and height `h` (at most 1,000,000 cells). Replaces the current one. |
| `L x1 y1 x2 y2` | Horizontal or vertical line, drawn with `x`. |
| `R x1 y1 x2 y2` | Rectangle outline between two opposite corners, drawn with `x`. |
| `B x y c` | Bucket fill: colours the blank area connected to `(x, y)` with the single character `c`. Does nothing if `(x, y)` is already occupied. |
| `Q` | Quit. |

Coordinates are 1-based, `(1,1)` is the top-left cell. Command letters are not case-sensitive;
the colour character is. Invalid input prints a message and returns to the prompt, nothing is lost.
A real session is in [`docs/sample-session.txt`](docs/sample-session.txt).

## Layout

```
domain/   Canvas (grid + drawing rules), Drawing (session state: the current canvas)
command/  Command, CommandSpec, CommandRegistry, CommandParser, StandardCommands
render/   CanvasRenderer (adds the border)
cli/      ConsoleApplication (the read-eval-print loop)
error/    DrawingException and its subclasses
```

Design decisions and trade-offs are in [`DESIGN-REPORT.md`](DESIGN-REPORT.md).
