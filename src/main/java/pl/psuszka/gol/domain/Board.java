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
