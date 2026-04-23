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
