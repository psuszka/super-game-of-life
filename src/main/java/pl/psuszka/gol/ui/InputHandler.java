package pl.psuszka.gol.ui;

import java.io.Closeable;
import java.io.IOException;

public class InputHandler implements Closeable {

    public InputHandler() throws IOException {
        setRawMode(true);
    }

    public Command read() throws IOException {
        while (true) {
            int ch = System.in.read();
            Command command = switch (ch) {
                case ' '      -> Command.NEXT;
                case 's', 'S' -> Command.SAVE;
                case 'l', 'L' -> Command.LOAD;
                case 'q', 'Q' -> Command.QUIT;
                default       -> null;
            };
            if (command != null) return command;
        }
    }

    @Override
    public void close() throws IOException {
        setRawMode(false);
    }

    private static void setRawMode(boolean raw) throws IOException {
        String cmd = raw
            ? "stty -icanon min 1 < /dev/tty"
            : "stty icanon < /dev/tty";
        try {
            int exit = Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", cmd}).waitFor();
            if (exit != 0) {
                throw new IOException("stty failed with exit code " + exit);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
