# Game of Life Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development
> (recommended) or superpowers:executing-plans to implement this plan task-by-task.
> Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a terminal-based Conway's Game of Life in Java 26 — step-by-step navigation,
random initial board, save/load to a local `.gol` file.

**Architecture:** Three layers — domain (`Cell`, `Board`, `Game`), storage (`FileGameStorage`),
UI (`TerminalRenderer`, `InputHandler`) — wired in `Main`. Domain is pure logic, no I/O.
Storage reads/writes plain-text files. UI reads raw keypresses and prints to stdout.

**Tech Stack:** Java 26, Maven 3, JUnit 5 (junit-jupiter 5.11.4)

---

## File Map

| File | Responsibility |
|------|---------------|
| `pom.xml` | Build config; JUnit 5 dep; exec plugin |
| `src/main/java/pl/psuszka/gol/domain/Cell.java` | Record: alive/dead state |
| `src/main/java/pl/psuszka/gol/domain/Board.java` | Immutable 20×20 grid; Conway rules |
| `src/main/java/pl/psuszka/gol/domain/Game.java` | Stateful wrapper; generation counter |
| `src/main/java/pl/psuszka/gol/storage/GameStorage.java` | Interface: save/load |
| `src/main/java/pl/psuszka/gol/storage/FileGameStorage.java` | Plain-text `.gol` impl |
| `src/main/java/pl/psuszka/gol/ui/Command.java` | Enum: NEXT, SAVE, LOAD, QUIT |
| `src/main/java/pl/psuszka/gol/ui/InputHandler.java` | Raw keypress reader (stty) |
| `src/main/java/pl/psuszka/gol/ui/TerminalRenderer.java` | Grid printer |
| `src/main/java/pl/psuszka/gol/Main.java` | Entry point; REPL loop |
| `src/test/java/pl/psuszka/gol/domain/CellTest.java` | Cell unit tests |
| `src/test/java/pl/psuszka/gol/domain/BoardTest.java` | Board unit tests |
| `src/test/java/pl/psuszka/gol/domain/GameTest.java` | Game unit tests |
| `src/test/java/pl/psuszka/gol/storage/FileGameStorageTest.java` | Storage integration tests |

---

## Task 1: Bootstrap Maven project

**Files:**
- Create: `pom.xml`
- Create: `src/main/java/pl/psuszka/gol/domain/` (and `storage/`, `ui/`)
- Create: `src/test/java/pl/psuszka/gol/domain/` (and `storage/`)

- [ ] **Step 1: Create directory structure**

```bash
mkdir -p src/main/java/pl/psuszka/gol/{domain,storage,ui} \
         src/test/java/pl/psuszka/gol/{domain,storage}
```

- [ ] **Step 2: Write `pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>pl.psuszka</groupId>
    <artifactId>game-of-life</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.release>26</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.11.4</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.5.2</version>
            </plugin>
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.5.0</version>
                <configuration>
                    <mainClass>pl.psuszka.gol.Main</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 3: Verify Maven resolves dependencies**

```bash
mvn test
```
Expected: `BUILD SUCCESS` — no tests found yet, but compilation succeeds.

- [ ] **Step 4: Commit**

```bash
git init
git add pom.xml src/
git commit -m "chore: bootstrap Maven project"
```

---

## Task 2: Cell record

**Files:**
- Create: `src/test/java/pl/psuszka/gol/domain/CellTest.java`
- Create: `src/main/java/pl/psuszka/gol/domain/Cell.java`

- [ ] **Step 1: Write the failing tests**

`src/test/java/pl/psuszka/gol/domain/CellTest.java`:
```java
package pl.psuszka.gol.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CellTest {

    @Test
    void aliveFactoryProducesAliveCell() {
        // when
        Cell cell = Cell.alive();
        // then
        assertTrue(cell.isAlive());
    }

    @Test
    void deadFactoryProducesDeadCell() {
        // when
        Cell cell = Cell.dead();
        // then
        assertFalse(cell.isAlive());
    }
}
```

- [ ] **Step 2: Run to verify it fails**

```bash
mvn test -Dtest=CellTest
```
Expected: `COMPILATION ERROR` — `Cell` does not exist yet.

- [ ] **Step 3: Implement `Cell`**

`src/main/java/pl/psuszka/gol/domain/Cell.java`:
```java
package pl.psuszka.gol.domain;

public record Cell(boolean isAlive) {
    public static Cell alive() { return new Cell(true); }
    public static Cell dead()  { return new Cell(false); }
}
```

- [ ] **Step 4: Run to verify it passes**

```bash
mvn test -Dtest=CellTest
```
Expected: `Tests run: 2, Failures: 0, Errors: 0`

- [ ] **Step 5: Commit**

```bash
git add src/
git commit -m "feat: add Cell record"
```

---

## Task 3: Board construction and querying

**Files:**
- Create: `src/test/java/pl/psuszka/gol/domain/BoardTest.java`
- Create: `src/main/java/pl/psuszka/gol/domain/Board.java`

- [ ] **Step 1: Write the failing tests**

`src/test/java/pl/psuszka/gol/domain/BoardTest.java`:
```java
package pl.psuszka.gol.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    private static Cell[][] deadCells() {
        Cell[][] cells = new Cell[Board.HEIGHT][Board.WIDTH];
        for (int y = 0; y < Board.HEIGHT; y++) {
            for (int x = 0; x < Board.WIDTH; x++) {
                cells[y][x] = Cell.dead();
            }
        }
        return cells;
    }

    @Test
    void cellAtReturnsCorrectCell() {
        // given
        Cell[][] cells = deadCells();
        cells[3][5] = Cell.alive(); // y=3, x=5 → cellAt(5, 3)
        Board board = new Board(cells);
        // when
        Cell cell = board.cellAt(5, 3);
        // then
        assertTrue(cell.isAlive());
    }

    @Test
    void cellAtThrowsForNegativeX() {
        // given
        Board board = new Board(deadCells());
        // then
        assertThrows(IndexOutOfBoundsException.class, () -> board.cellAt(-1, 0));
    }

    @Test
    void cellAtThrowsForNegativeY() {
        // given
        Board board = new Board(deadCells());
        // then
        assertThrows(IndexOutOfBoundsException.class, () -> board.cellAt(0, -1));
    }

    @Test
    void cellAtThrowsForXOutOfBounds() {
        // given
        Board board = new Board(deadCells());
        // then
        assertThrows(IndexOutOfBoundsException.class,
            () -> board.cellAt(Board.WIDTH, 0));
    }

    @Test
    void cellAtThrowsForYOutOfBounds() {
        // given
        Board board = new Board(deadCells());
        // then
        assertThrows(IndexOutOfBoundsException.class,
            () -> board.cellAt(0, Board.HEIGHT));
    }

    @Test
    void constructorDefensivelyCopiesInput() {
        // given
        Cell[][] cells = deadCells();
        Board board = new Board(cells);
        // when
        cells[0][0] = Cell.alive();
        // then
        assertFalse(board.cellAt(0, 0).isAlive());
    }
}
```

- [ ] **Step 2: Run to verify it fails**

```bash
mvn test -Dtest=BoardTest
```
Expected: `COMPILATION ERROR` — `Board` does not exist yet.

- [ ] **Step 3: Implement `Board` (construction + querying only)**

`src/main/java/pl/psuszka/gol/domain/Board.java`:
```java
package pl.psuszka.gol.domain;

public class Board {
    public static final int WIDTH  = 20;
    public static final int HEIGHT = 20;

    private final Cell[][] cells;

    public Board(Cell[][] cells) {
        this.cells = new Cell[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++) {
            this.cells[y] = cells[y].clone();
        }
    }

    public Cell cellAt(int x, int y) {
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) {
            throw new IndexOutOfBoundsException(
                "Coordinates (" + x + "," + y + ") out of bounds"
            );
        }
        return cells[y][x];
    }
}
```

- [ ] **Step 4: Run to verify it passes**

```bash
mvn test -Dtest=BoardTest
```
Expected: `Tests run: 6, Failures: 0, Errors: 0`

- [ ] **Step 5: Commit**

```bash
git add src/
git commit -m "feat: add Board with construction and cellAt"
```

---

## Task 4: Board.random()

**Files:**
- Modify: `src/test/java/pl/psuszka/gol/domain/BoardTest.java`
- Modify: `src/main/java/pl/psuszka/gol/domain/Board.java`

- [ ] **Step 1: Add the failing test to `BoardTest.java`**

Add inside the `BoardTest` class (after the existing tests):
```java
    @Test
    void randomBoardAllCellsAccessible() {
        // when
        Board board = Board.random();
        // then
        assertDoesNotThrow(() -> {
            for (int y = 0; y < Board.HEIGHT; y++) {
                for (int x = 0; x < Board.WIDTH; x++) {
                    board.cellAt(x, y);
                }
            }
        });
    }
```

- [ ] **Step 2: Run to verify it fails**

```bash
mvn test -Dtest=BoardTest#randomBoardAllCellsAccessible
```
Expected: `COMPILATION ERROR` — `random()` does not exist yet.

- [ ] **Step 3: Add `random()` to `Board.java`**

Add these imports at the top of `Board.java`:
```java
import java.util.Random;
```

Add this method inside the `Board` class (after the constructor):
```java
    public static Board random() {
        Cell[][] cells = new Cell[HEIGHT][WIDTH];
        Random rng = new Random();
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                cells[y][x] = rng.nextBoolean() ? Cell.alive() : Cell.dead();
            }
        }
        return new Board(cells);
    }
```

- [ ] **Step 4: Run to verify all Board tests pass**

```bash
mvn test -Dtest=BoardTest
```
Expected: `Tests run: 7, Failures: 0, Errors: 0`

- [ ] **Step 5: Commit**

```bash
git add src/
git commit -m "feat: add Board.random()"
```

---

## Task 5: Board.nextGeneration() — Conway's rules

**Files:**
- Modify: `src/test/java/pl/psuszka/gol/domain/BoardTest.java`
- Modify: `src/main/java/pl/psuszka/gol/domain/Board.java`

Note on coordinates: `cells[y][x]` internally; `cellAt(x, y)` publicly.
Tests use interior cells (row/col 4–6) to avoid border effects.

- [ ] **Step 1: Add failing tests to `BoardTest.java`**

Add inside the `BoardTest` class:
```java
    @Test
    void liveCellWithOneLiveNeighborDies() {
        // given
        Cell[][] cells = deadCells();
        cells[5][5] = Cell.alive(); // cellAt(5,5)
        cells[5][6] = Cell.alive(); // cellAt(6,5) — one neighbor
        Board board = new Board(cells);
        // when
        Board next = board.nextGeneration();
        // then
        assertFalse(next.cellAt(5, 5).isAlive());
    }

    @Test
    void liveCellWithTwoLiveNeighborsSurvives() {
        // given
        Cell[][] cells = deadCells();
        cells[5][5] = Cell.alive(); // cellAt(5,5)
        cells[5][4] = Cell.alive(); // cellAt(4,5)
        cells[5][6] = Cell.alive(); // cellAt(6,5)
        Board board = new Board(cells);
        // when
        Board next = board.nextGeneration();
        // then
        assertTrue(next.cellAt(5, 5).isAlive());
    }

    @Test
    void liveCellWithThreeLiveNeighborsSurvives() {
        // given
        Cell[][] cells = deadCells();
        cells[5][5] = Cell.alive(); // cellAt(5,5)
        cells[5][4] = Cell.alive(); // cellAt(4,5)
        cells[5][6] = Cell.alive(); // cellAt(6,5)
        cells[4][5] = Cell.alive(); // cellAt(5,4)
        Board board = new Board(cells);
        // when
        Board next = board.nextGeneration();
        // then
        assertTrue(next.cellAt(5, 5).isAlive());
    }

    @Test
    void liveCellWithFourLiveNeighborsDies() {
        // given
        Cell[][] cells = deadCells();
        cells[5][5] = Cell.alive(); // cellAt(5,5)
        cells[5][4] = Cell.alive(); // cellAt(4,5)
        cells[5][6] = Cell.alive(); // cellAt(6,5)
        cells[4][5] = Cell.alive(); // cellAt(5,4)
        cells[6][5] = Cell.alive(); // cellAt(5,6)
        Board board = new Board(cells);
        // when
        Board next = board.nextGeneration();
        // then
        assertFalse(next.cellAt(5, 5).isAlive());
    }

    @Test
    void deadCellWithThreeLiveNeighborsBecomesAlive() {
        // given
        Cell[][] cells = deadCells();
        // cellAt(5,5) is dead
        cells[5][4] = Cell.alive(); // cellAt(4,5)
        cells[5][6] = Cell.alive(); // cellAt(6,5)
        cells[4][5] = Cell.alive(); // cellAt(5,4)
        Board board = new Board(cells);
        // when
        Board next = board.nextGeneration();
        // then
        assertTrue(next.cellAt(5, 5).isAlive());
    }

    @Test
    void deadCellWithTwoLiveNeighborsRemainsDead() {
        // given
        Cell[][] cells = deadCells();
        // cellAt(5,5) is dead
        cells[5][4] = Cell.alive(); // cellAt(4,5)
        cells[5][6] = Cell.alive(); // cellAt(6,5)
        Board board = new Board(cells);
        // when
        Board next = board.nextGeneration();
        // then
        assertFalse(next.cellAt(5, 5).isAlive());
    }
```

- [ ] **Step 2: Run to verify they fail**

```bash
mvn test -Dtest=BoardTest
```
Expected: `COMPILATION ERROR` — `nextGeneration()` does not exist yet.

- [ ] **Step 3: Add `nextGeneration()` to `Board.java`**

Add these two methods inside the `Board` class:
```java
    public Board nextGeneration() {
        Cell[][] next = new Cell[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                int liveNeighbors = countLiveNeighbors(x, y);
                if (cells[y][x].isAlive()) {
                    next[y][x] = (liveNeighbors == 2 || liveNeighbors == 3)
                        ? Cell.alive() : Cell.dead();
                } else {
                    next[y][x] = (liveNeighbors == 3) ? Cell.alive() : Cell.dead();
                }
            }
        }
        return new Board(next);
    }

    private int countLiveNeighbors(int x, int y) {
        int count = 0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                int nx = x + dx;
                int ny = y + dy;
                if (nx >= 0 && nx < WIDTH && ny >= 0 && ny < HEIGHT) {
                    if (cells[ny][nx].isAlive()) count++;
                }
            }
        }
        return count;
    }
```

- [ ] **Step 4: Run to verify all Board tests pass**

```bash
mvn test -Dtest=BoardTest
```
Expected: `Tests run: 13, Failures: 0, Errors: 0`

- [ ] **Step 5: Commit**

```bash
git add src/
git commit -m "feat: add Board.nextGeneration() with Conway's rules"
```

---

## Task 6: Game

**Files:**
- Create: `src/test/java/pl/psuszka/gol/domain/GameTest.java`
- Create: `src/main/java/pl/psuszka/gol/domain/Game.java`

- [ ] **Step 1: Write the failing tests**

`src/test/java/pl/psuszka/gol/domain/GameTest.java`:
```java
package pl.psuszka.gol.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private static Cell[][] deadCells() {
        Cell[][] cells = new Cell[Board.HEIGHT][Board.WIDTH];
        for (int y = 0; y < Board.HEIGHT; y++) {
            for (int x = 0; x < Board.WIDTH; x++) {
                cells[y][x] = Cell.dead();
            }
        }
        return cells;
    }

    @Test
    void currentBoardReturnsInitialBoard() {
        // given
        Board board = new Board(deadCells());
        Game game = new Game(board);
        // then
        assertSame(board, game.currentBoard());
    }

    @Test
    void advanceReplacesCurrentBoard() {
        // given
        Board initial = new Board(deadCells());
        Game game = new Game(initial);
        // when
        game.advance();
        // then
        assertNotSame(initial, game.currentBoard());
    }

    @Test
    void generationStartsAtZero() {
        // given
        Game game = new Game(new Board(deadCells()));
        // then
        assertEquals(0, game.generation());
    }

    @Test
    void advanceIncrementsGeneration() {
        // given
        Game game = new Game(new Board(deadCells()));
        // when
        game.advance();
        // then
        assertEquals(1, game.generation());
    }
}
```

- [ ] **Step 2: Run to verify it fails**

```bash
mvn test -Dtest=GameTest
```
Expected: `COMPILATION ERROR` — `Game` does not exist yet.

- [ ] **Step 3: Implement `Game`**

`src/main/java/pl/psuszka/gol/domain/Game.java`:
```java
package pl.psuszka.gol.domain;

public class Game {
    private Board board;
    private int generation;

    public Game(Board board) {
        this.board = board;
        this.generation = 0;
    }

    public void advance() {
        board = board.nextGeneration();
        generation++;
    }

    public Board currentBoard() {
        return board;
    }

    public int generation() {
        return generation;
    }
}
```

- [ ] **Step 4: Run to verify it passes**

```bash
mvn test -Dtest=GameTest
```
Expected: `Tests run: 4, Failures: 0, Errors: 0`

- [ ] **Step 5: Commit**

```bash
git add src/
git commit -m "feat: add Game wrapper with generation counter"
```

---

## Task 7: GameStorage interface and FileGameStorage

**Files:**
- Create: `src/main/java/pl/psuszka/gol/storage/GameStorage.java`
- Create: `src/test/java/pl/psuszka/gol/storage/FileGameStorageTest.java`
- Create: `src/main/java/pl/psuszka/gol/storage/FileGameStorage.java`

- [ ] **Step 1: Write `GameStorage` interface**

`src/main/java/pl/psuszka/gol/storage/GameStorage.java`:
```java
package pl.psuszka.gol.storage;

import pl.psuszka.gol.domain.Board;
import java.io.IOException;

public interface GameStorage {
    void save(Board board) throws IOException;
    Board load() throws IOException;
}
```

- [ ] **Step 2: Write the failing tests**

`src/test/java/pl/psuszka/gol/storage/FileGameStorageTest.java`:
```java
package pl.psuszka.gol.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pl.psuszka.gol.domain.Board;
import pl.psuszka.gol.domain.Cell;
import java.io.IOException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class FileGameStorageTest {

    @TempDir
    Path tempDir;

    private static Cell[][] deadCells() {
        Cell[][] cells = new Cell[Board.HEIGHT][Board.WIDTH];
        for (int y = 0; y < Board.HEIGHT; y++) {
            for (int x = 0; x < Board.WIDTH; x++) {
                cells[y][x] = Cell.dead();
            }
        }
        return cells;
    }

    @Test
    void savedAliveCellIsLoadedAsAlive() throws IOException {
        // given
        FileGameStorage storage = new FileGameStorage(tempDir.resolve("test.gol"));
        Cell[][] cells = deadCells();
        cells[2][3] = Cell.alive(); // y=2, x=3 → cellAt(3, 2)
        storage.save(new Board(cells));
        // when
        Board loaded = storage.load();
        // then
        assertTrue(loaded.cellAt(3, 2).isAlive());
    }

    @Test
    void savedDeadCellRemainsDeadAfterLoad() throws IOException {
        // given
        FileGameStorage storage = new FileGameStorage(tempDir.resolve("test.gol"));
        storage.save(new Board(deadCells()));
        // when
        Board loaded = storage.load();
        // then
        assertFalse(loaded.cellAt(0, 0).isAlive());
    }

    @Test
    void loadThrowsWhenFileDoesNotExist() {
        // given
        FileGameStorage storage = new FileGameStorage(Path.of("nonexistent-xyz.gol"));
        // then
        assertThrows(IOException.class, storage::load);
    }
}
```

- [ ] **Step 3: Run to verify they fail**

```bash
mvn test -Dtest=FileGameStorageTest
```
Expected: `COMPILATION ERROR` — `FileGameStorage` does not exist yet.

- [ ] **Step 4: Implement `FileGameStorage`**

File format — first line: `20 20`; then 20 rows of 20 space-separated `0`/`1` values.

`src/main/java/pl/psuszka/gol/storage/FileGameStorage.java`:
```java
package pl.psuszka.gol.storage;

import pl.psuszka.gol.domain.Board;
import pl.psuszka.gol.domain.Cell;
import java.io.*;
import java.nio.file.*;

public class FileGameStorage implements GameStorage {
    private final Path path;

    public FileGameStorage(Path path) {
        this.path = path;
    }

    @Override
    public void save(Board board) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write(Board.HEIGHT + " " + Board.WIDTH);
            writer.newLine();
            for (int y = 0; y < Board.HEIGHT; y++) {
                StringBuilder sb = new StringBuilder();
                for (int x = 0; x < Board.WIDTH; x++) {
                    if (x > 0) sb.append(' ');
                    sb.append(board.cellAt(x, y).isAlive() ? '1' : '0');
                }
                writer.write(sb.toString());
                writer.newLine();
            }
        }
    }

    @Override
    public Board load() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            reader.readLine(); // skip "20 20" header
            Cell[][] cells = new Cell[Board.HEIGHT][Board.WIDTH];
            for (int y = 0; y < Board.HEIGHT; y++) {
                String[] tokens = reader.readLine().split(" ");
                for (int x = 0; x < Board.WIDTH; x++) {
                    cells[y][x] = "1".equals(tokens[x]) ? Cell.alive() : Cell.dead();
                }
            }
            return new Board(cells);
        }
    }
}
```

- [ ] **Step 5: Run to verify all storage tests pass**

```bash
mvn test -Dtest=FileGameStorageTest
```
Expected: `Tests run: 3, Failures: 0, Errors: 0`

- [ ] **Step 6: Commit**

```bash
git add src/
git commit -m "feat: add GameStorage interface and FileGameStorage"
```

---

## Task 8: Command enum and InputHandler

**Files:**
- Create: `src/main/java/pl/psuszka/gol/ui/Command.java`
- Create: `src/main/java/pl/psuszka/gol/ui/InputHandler.java`

No automated tests — `InputHandler` reads from a real terminal (`/dev/tty`).

- [ ] **Step 1: Write `Command.java`**

`src/main/java/pl/psuszka/gol/ui/Command.java`:
```java
package pl.psuszka.gol.ui;

public enum Command {
    NEXT, SAVE, LOAD, QUIT
}
```

- [ ] **Step 2: Write `InputHandler.java`**

`src/main/java/pl/psuszka/gol/ui/InputHandler.java`:
```java
package pl.psuszka.gol.ui;

import java.io.Closeable;
import java.io.IOException;

public class InputHandler implements Closeable {

    public InputHandler() throws IOException {
        setRawMode(true);
    }

    public Command read() throws IOException {
        while (true) {
            int ch = System.in.read();
            Command command = switch (ch) {
                case ' '      -> Command.NEXT;
                case 's', 'S' -> Command.SAVE;
                case 'l', 'L' -> Command.LOAD;
                case 'q', 'Q' -> Command.QUIT;
                default       -> null;
            };
            if (command != null) return command;
        }
    }

    @Override
    public void close() throws IOException {
        setRawMode(false);
    }

    private static void setRawMode(boolean raw) throws IOException {
        String cmd = raw
            ? "stty -icanon min 1 < /dev/tty"
            : "stty icanon < /dev/tty";
        try {
            Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", cmd}).waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
```

- [ ] **Step 3: Verify existing tests still pass**

```bash
mvn test
```
Expected: all tests pass, `BUILD SUCCESS`.

- [ ] **Step 4: Commit**

```bash
git add src/
git commit -m "feat: add Command enum and InputHandler"
```

---

## Task 9: TerminalRenderer

**Files:**
- Create: `src/main/java/pl/psuszka/gol/ui/TerminalRenderer.java`

No automated tests — output is verified manually at the end.

- [ ] **Step 1: Write `TerminalRenderer.java`**

`src/main/java/pl/psuszka/gol/ui/TerminalRenderer.java`:
```java
package pl.psuszka.gol.ui;

import pl.psuszka.gol.domain.Board;

public class TerminalRenderer {
    private static final String CLEAR = "\033[H\033[2J";
    private static final String ALIVE = "■";
    private static final String DEAD  = "□";

    public void render(Board board, int generation) {
        System.out.print(CLEAR);
        System.out.flush();
        System.out.println("Generation " + generation);
        System.out.println();
        for (int y = 0; y < Board.HEIGHT; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < Board.WIDTH; x++) {
                if (x > 0) sb.append(' ');
                sb.append(board.cellAt(x, y).isAlive() ? ALIVE : DEAD);
            }
            System.out.println(sb);
        }
        System.out.println();
        System.out.println("[SPACE] next  [S] save  [L] load  [Q] quit");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }
}
```

- [ ] **Step 2: Verify existing tests still pass**

```bash
mvn test
```
Expected: all tests pass, `BUILD SUCCESS`.

- [ ] **Step 3: Commit**

```bash
git add src/
git commit -m "feat: add TerminalRenderer"
```

---

## Task 10: Main — wire everything together

**Files:**
- Create: `src/main/java/pl/psuszka/gol/Main.java`

- [ ] **Step 1: Write `Main.java`**

`src/main/java/pl/psuszka/gol/Main.java`:
```java
package pl.psuszka.gol;

import pl.psuszka.gol.domain.Board;
import pl.psuszka.gol.domain.Game;
import pl.psuszka.gol.storage.FileGameStorage;
import pl.psuszka.gol.ui.Command;
import pl.psuszka.gol.ui.InputHandler;
import pl.psuszka.gol.ui.TerminalRenderer;
import java.io.IOException;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws IOException {
        Path savePath = Path.of("game.gol");
        FileGameStorage storage = new FileGameStorage(savePath);
        Game game = new Game(Board.random());
        TerminalRenderer renderer = new TerminalRenderer();

        try (InputHandler input = new InputHandler()) {
            renderer.render(game.currentBoard(), game.generation());
            boolean running = true;
            while (running) {
                Command command = input.read();
                switch (command) {
                    case NEXT -> {
                        game.advance();
                        renderer.render(game.currentBoard(), game.generation());
                    }
                    case SAVE -> {
                        storage.save(game.currentBoard());
                        renderer.showMessage("Saved to " + savePath);
                    }
                    case LOAD -> {
                        try {
                            game = new Game(storage.load());
                            renderer.render(game.currentBoard(), game.generation());
                        } catch (IOException e) {
                            renderer.showMessage("No save file found.");
                        }
                    }
                    case QUIT -> running = false;
                }
            }
        }
    }
}
```

- [ ] **Step 2: Verify all tests pass**

```bash
mvn test
```
Expected: all tests pass, `BUILD SUCCESS`.

- [ ] **Step 3: Run the game manually**

Run this in a **real terminal** (not an IDE console — raw keypress mode requires a TTY):
```bash
mvn compile exec:java -q
```

Verify:
- Grid renders with `□`/`■` cells and `Generation 0` header.
- `SPACE` advances one generation and updates the display.
- `S` saves to `game.gol` and shows confirmation.
- `L` loads from `game.gol` and re-renders (try after `S`).
- `L` when no file shows "No save file found."
- `Q` exits cleanly and terminal input works normally afterwards.

- [ ] **Step 4: Commit**

```bash
git add src/
git commit -m "feat: add Main loop — game is playable"
```
