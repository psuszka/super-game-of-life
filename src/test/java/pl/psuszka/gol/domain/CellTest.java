package pl.psuszka.gol.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CellTest {

    @Test
    void aliveFactoryProducesAliveCell() {
        // when
        Cell cell = Cell.alive();
        // then
        assertTrue(cell.isAlive());
    }

    @Test
    void deadFactoryProducesDeadCell() {
        // when
        Cell cell = Cell.dead();
        // then
        assertFalse(cell.isAlive());
    }
}
