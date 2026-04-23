package pl.psuszka.gol;

import pl.psuszka.gol.domain.Board;
import pl.psuszka.gol.domain.Game;
import pl.psuszka.gol.storage.FileGameStorage;
import pl.psuszka.gol.storage.GameStorage;
import pl.psuszka.gol.ui.Command;
import pl.psuszka.gol.ui.InputHandler;
import pl.psuszka.gol.ui.TerminalRenderer;
import java.io.IOException;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws IOException {
        Path savePath = Path.of("game.gol");
        GameStorage storage = new FileGameStorage(savePath);
        Game game = new Game(Board.random());
        TerminalRenderer renderer = new TerminalRenderer();

        try (InputHandler input = new InputHandler()) {
            renderer.render(game.currentBoard(), game.generation());
            boolean running = true;
            while (running) {
                Command command = input.read();
                switch (command) {
                    case NEXT -> {
                        game.advance();
                        renderer.render(game.currentBoard(), game.generation());
                    }
                    case SAVE -> {
                        storage.save(game.currentBoard());
                        renderer.showMessage("Saved to " + savePath);
                    }
                    case LOAD -> {
                        try {
                            game = new Game(storage.load());
                            renderer.render(game.currentBoard(), game.generation());
                        } catch (IOException e) {
                            renderer.showMessage("No save file found.");
                        }
                    }
                    case QUIT -> running = false;
                }
            }
        }
    }
}
