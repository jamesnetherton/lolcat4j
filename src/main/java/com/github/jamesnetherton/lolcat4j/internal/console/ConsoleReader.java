package com.github.jamesnetherton.lolcat4j.internal.console;

import com.github.jamesnetherton.lolcat4j.Lol;

import java.io.Console;
import java.util.function.Supplier;

public class ConsoleReader {
    private final Lol lol;

    public ConsoleReader(Lol lol) {
        this.lol = lol;
    }

    public static boolean isInteractiveConsole() {
        Console console = System.console();
        if (console == null) {
            return false;
        }

        try {
            // Java 22+ can return a console even when input or output is redirected
            return (boolean) Console.class.getMethod("isTerminal").invoke(console);
        } catch (ReflectiveOperationException e) {
            // Older versions only return a console when attached to a terminal
            return true;
        }
    }

    public void read() {
        Console console = System.console();
        if (console != null) {
            read(console::readLine);
        } else {
            System.err.println("Error: No console available");
            System.exit(1);
        }
    }

    void read(Supplier<String> lines) {
        String text;
        // A null line means end of input
        while ((text = lines.get()) != null) {
            lol.setText(text);
            lol.cat();
        }
    }
}
