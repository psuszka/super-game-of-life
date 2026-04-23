package pl.psuszka.gol.storage;

import pl.psuszka.gol.domain.Board;
import java.io.IOException;

public interface GameStorage {
    void save(Board board) throws IOException;
    Board load() throws IOException;
}
