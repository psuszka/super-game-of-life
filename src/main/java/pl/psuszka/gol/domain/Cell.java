package pl.psuszka.gol.domain;

public record Cell(boolean isAlive) {
    public static Cell alive() { return new Cell(true); }
    public static Cell dead()  { return new Cell(false); }
}
