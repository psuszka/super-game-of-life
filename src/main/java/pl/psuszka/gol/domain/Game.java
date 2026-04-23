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
