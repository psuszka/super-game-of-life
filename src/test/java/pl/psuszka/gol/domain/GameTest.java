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
