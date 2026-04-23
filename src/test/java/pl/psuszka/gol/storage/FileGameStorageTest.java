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
