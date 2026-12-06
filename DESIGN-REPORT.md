# Design report

A console drawing program with the commands `C`, `L`, `R`, `B` and `Q`. This report explains how it is built,
what was improved, and what could still be improved.

## 1. How it works

    input line --> CommandParser --> Command --> Drawing --> Canvas
                   (text to values)  (action)    (session)   (grid + rules)
    ConsoleApplication reads the lines and prints; CanvasRenderer adds the border.

| Class | What it does |
|---|---|
| `ConsoleApplication` | Reads a line, runs it, prints the canvas or the error message. |
| `CommandParser` | Splits the line, finds the command, checks the number of arguments. |
| `Command` and one class per command | `CreateCanvasCommand`, `DrawLineCommand`, `DrawRectangleCommand`, `FillCommand`, `QuitCommand`. Each holds its values and runs itself; none knows about text. |
| `CommandRegistry`, `CommandSpec`, `StandardCommands` | The console syntax: letter, number of arguments, usage text and how text becomes a command. |
| `Arguments` | Converts text to numbers and colours, with clear error messages. |
| `Drawing` | Holds the current canvas. Says "create a canvas first" when there is none. |
| `Canvas` | The grid, the drawing rules and the fill. |
| `CanvasRenderer` | Prints the canvas with its border. |

## 2. Design decisions
Command pattern with one class per command: `CreateCanvasCommand`, `DrawLineCommand`,
`DrawRectangleCommand`, `FillCommand` and `QuitCommand`. Each one:

- implements the `Command` interface (`execute(Drawing)`),
- keeps its own already-converted values (for example `FillCommand` keeps `x`, `y` and `colour`),
- knows nothing about text: it is created with `new FillCommand(10, 3, 'o')` from any source.

The text syntax of the console (letter, number of arguments, usage, how text becomes values) is kept
separately, in one place: `StandardCommands`, as `CommandSpec` entries in the `CommandRegistry`.
`ConsoleApplication` only calls `execute`. Adding a command means writing one class and one registration
line; the parser and the console loop do not change. A test adds a new command this way. Reading numbers and
colours from text lives in a small `Arguments` class, so it is not repeated in every command.

Why classes and not just lambdas: the assignment says the program will probably grow. A command that is a
named object with fields can be printed, compared in tests, logged, stored, and later given an `undo()`
without changing how commands are created or run.

Why the command does not parse text: the text format belongs to the console, not to the action. A graphical
interface, a script file or a test can create the same command objects directly. The whole console syntax can
be read in one file.


## 3. Improvements made

### 3.1 Recursion replaced by a queue
Before, the fill called itself for each neighbour. On a big empty canvas this could create millions of nested
calls and fails with `StackOverflowError`.

Now the fill uses a `Queue` of cells waiting to be visited:

1. Colour the start cell and put it in the queue.
2. Take the first cell out of the queue and look at its four neighbours (up, down, left, right).
3. Colour every blank neighbour and put it in the queue.
4. Repeat until the queue is empty.

A cell is coloured when it enters the queue, so it never enters twice and the loop always ends. The waiting
work lives on the heap, so the stack does not grow.

### 3.2 Canvas size is limited
Before, any size was accepted. A huge canvas could run out of memory, and `width * height` could overflow
the `int` type and give a wrong result.

Now the size is checked before anything is created, using `long` arithmetic. The limit is 1,000,000 cells
(`width * height`), about 2 MB. A bigger request prints an error and the current drawing is kept. The limit
is a parameter of `Canvas.create(width, height, maxCells)`, so it is easy to test or change.

### 3.3 Other improvements
- Errors have their own type (`DrawingException`). The loop prints their message and continues. Other
  unexpected errors are reported as "Unexpected error" and the drawing is kept.

## 4. Fill behaviour (simple on purpose)

`B x y c` colours the blank area connected to `(x, y)`. Lines, rectangles and coloured cells stop the fill.

- If the point `(x, y)` is not blank (a line, a rectangle or an already coloured cell), nothing is painted
  and nothing is replaced. The command is valid, it just has no effect, and the canvas is printed unchanged.
- This matches the example in the assignment, which only fills blank areas.
- The assignment also says the fill should behave like the bucket tool in paint programs. A real bucket tool
  can also replace colours. This is not done now on purpose, to keep the code simple (see 4.1).

## 4. Can be improved

### 4.1 Replace colours like a paint bucket
At the moment fill works only when the start point is blank. A paint bucket also replaces what is under the
click: filling on an area coloured `o` could change it to `z`, and filling on a line could recolour it.

It is a small change in `Canvas.fill`:

1. Remember the colour of the start cell (`target`).
2. If `target` equals the new colour, stop.
3. Run the same queue loop, but move through cells equal to `target` instead of blank cells.

It is cheap because the border is not stored in the grid, so the fill cannot escape the canvas. It was not
done because the example does not show it, and some choices should be agreed first (should `B` on a line
recolour the line?).

## 5. Behaviour to know
- Coordinates start at 1, with (1,1) at the top-left.
- A line or rectangle can be given with its points in any order.
- Command letters can be upper or lower case. The colour keeps its case.
- The colour is one character. A space cannot be typed, and the fill ignores a blank colour.
- Single-threaded by design.

## 6. Tests
Tests cover the canvas rules, the fill (including big canvases), the parser and its error messages, adding a
new command, and complete sessions including the assignment example.
