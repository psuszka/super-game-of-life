package pl.psuszka.gol.domain;

import java.util.Random;

public class Board {
    public static final int WIDTH  = 20;
    public static final int HEIGHT = 20;

    private final Cell[][] cells;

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
}
