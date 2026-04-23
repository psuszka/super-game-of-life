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
}
