package com.github.jamesnetherton.lolcat4j.internal.console;

import java.io.IOException;
import java.util.Locale;

public final class Terminal {

    private Terminal() {
    }

    /**
     * Whether standard output is a terminal. Where this cannot be determined, it is assumed to be one.
     */
    public static boolean isStdoutTerminal() {
        if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("windows")) {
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
}
