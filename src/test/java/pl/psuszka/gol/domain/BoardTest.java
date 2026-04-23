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
