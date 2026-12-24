package com.github.jamesnetherton.lolcat4j.internal.console;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public final class Terminal {

    private Terminal() {
    }

    private static final int DEFAULT_ROWS = 24;

    /**
     * The height of the terminal, or a conventional default where it cannot be determined.
     */
    static int rows() {
        if (isWindows()) {
            return DEFAULT_ROWS;
        }

        // Reading from the terminal device works even when the standard streams are redirected
        try {
            Process process = new ProcessBuilder("sh", "-c", "stty size < /dev/tty")
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
            String[] size = new String(process.getInputStream().readAllBytes(), StandardCharsets.US_ASCII).trim().split(" ");
            int rows = process.waitFor() == 0 ? Integer.parseInt(size[0]) : 0;
            return rows > 0 ? rows : DEFAULT_ROWS;
        } catch (IOException | NumberFormatException e) {
            return DEFAULT_ROWS;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return DEFAULT_ROWS;
        }
    }

    /**
     * Whether standard output is a terminal. Where this cannot be determined, it is assumed to be one.
     */
    public static boolean isStdoutTerminal() {
        if (isWindows()) {
            return true;
        }

        // System.console() is no use here, as it also depends on standard input being a terminal
        try {
            return new ProcessBuilder("test", "-t", "1")
                .redirectOutput(ProcessBuilder.Redirect.INHERIT)
                .start()
                .waitFor() == 0;
        } catch (IOException e) {
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return true;
        }
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("windows");
    }
}
