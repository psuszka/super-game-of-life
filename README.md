# Conway's Game of Life

Terminal-based [Conway's Game of Life](https://en.wikipedia.org/wiki/Conway%27s_Game_of_Life)
written in Java 26 with Maven. Step through generations one keypress at a time.

Built as a test project to explore the [Superpowers plugin](https://github.com/anthropics/claude-code) for Claude Code.

## Requirements

- Java 26
- Maven 3

## Run

```bash
mvn compile exec:java -q
```

Must be run in a real terminal (not an IDE console) — raw keypress input requires a TTY.

## Controls

| Key     | Action                        |
|---------|-------------------------------|
| `SPACE` | Advance one generation        |
| `S`     | Save current state to `game.gol` |
| `L`     | Load state from `game.gol`    |
| `Q`     | Quit                          |
