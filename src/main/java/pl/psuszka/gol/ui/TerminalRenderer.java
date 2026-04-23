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
