# Conway's Game of Life — Design Spec

**Date:** 2026-04-23
**Stack:** Java 26, Maven
**Type:** Terminal application with local file storage

---

## Overview

A terminal-based Conway's Game of Life. The user steps through generations one keypress at a time.
The current board state can be saved to and loaded from a local file.

---

## Interaction Model

- **Step-by-step:** user presses a key to advance one generation.
- **Initial state:** randomly generated at startup.
- **Grid size:** fixed `20×20`, defined as constants in `Board`.

---

## Architecture

Three layers: domain, storage, UI. `Main` wires them together.

```
src/main/java/pl/psuszka/gol/
├── domain/
│   ├── Cell.java
│   ├── Board.java
│   └── Game.java
├── storage/
│   ├── GameStorage.java
│   └── FileGameStorage.java
├── ui/
│   ├── TerminalRenderer.java
│   └── InputHandler.java
└── Main.java

src/test/java/pl/psuszka/gol/
├── domain/   CellTest, BoardTest, GameTest
└── storage/  FileGameStorageTest
```

---

## Domain Layer

### Cell

Java record. Static factories: `Cell.alive()`, `Cell.dead()`. Boolean accessor: `isAlive()`.

### Board

Immutable. Internal convention: `cells[y][x]`.

- `Board(Cell[][] cells)` — defensive copy of input.
- `Board.random()` — static factory; randomly populates a `20×20` board.
- `cellAt(int x, int y)` — throws `IndexOutOfBoundsException` on invalid coordinates.
- `nextGeneration()` — returns a new `Board` applying Conway's rules.
  - Border cells treat out-of-bounds neighbors as dead (no wrapping).

### Game

Thin stateful wrapper around `Board`.

- `advance()` — replaces current board with `nextGeneration()`; increments generation counter.
- `currentBoard()` — returns the current `Board`.
- `generation()` — returns the current generation number (starts at 0).

---

## Storage Layer

### GameStorage (interface)

```java
void save(Board board) throws IOException;
Board load() throws IOException;
```

### FileGameStorage

Plain-text `.gol` format:

```
20 20
0 1 0 1 ...   ← one row per line, space-separated; 0=dead, 1=alive
...
```

- Default path: `game.gol` in the working directory.
- `load()` throws `IOException` if the file does not exist.

---

## UI Layer

### TerminalRenderer

- Clears terminal before each render (`\033[H\033[2J`).
- Prints `Generation N` header.
- Renders cells: `□` = dead, `■` = alive, space-separated.
- Prints footer: `[SPACE] next  [S] save  [L] load  [Q] quit`.

### InputHandler

- Reads a single raw keypress via `System.in` (using `stty raw`, no Enter required).
- Returns a `Command` enum: `NEXT`, `SAVE`, `LOAD`, `QUIT`.

---

## Main Loop

1. Create random `Board` via `Board.random()`; initialize `Game`; render.
2. Wait for keypress.
3. `SPACE` → `game.advance()`, render.
4. `S` → save board to `game.gol`, show brief confirmation, continue.
5. `L` → load board from `game.gol`, update game, render (print error if file missing).
6. `Q` → exit.

---

## Testing

| Test class              | Scope                                                   |
|-------------------------|---------------------------------------------------------|
| `CellTest`              | `Cell.alive()`, `Cell.dead()`, `isAlive()`              |
| `BoardTest`             | Construction, `cellAt()`, `nextGeneration()`, `random()`|
| `GameTest`              | `advance()`, `currentBoard()`                           |
| `FileGameStorageTest`   | Integration: save → load → assert cells match           |

Conventions:
- lowerCamelCase test method names.
- Single logical assertion per test method.
- `// given / when / then` phase comments; omit phases that don't apply.

No automated UI tests — `TerminalRenderer` and `InputHandler` verified manually.
