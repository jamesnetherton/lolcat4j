package com.github.jamesnetherton.lolcat4j.internal;

import com.github.jamesnetherton.lolcat4j.Lol;
import com.github.jamesnetherton.lolcat4j.internal.commandline.OptionParser;
import com.github.jamesnetherton.lolcat4j.internal.console.ConsoleReader;
import com.github.jamesnetherton.lolcat4j.internal.console.Terminal;

import java.io.FileDescriptor;
import java.io.FileOutputStream;

public final class Main {

    public static void main(String... args) {
        try {
            final Lol lol = new OptionParser().parse(args);

            if (!lol.isForce() && !Terminal.isStdoutTerminal()) {
                Passthrough.copy(lol.getFiles(), new FileOutputStream(FileDescriptor.out));
            } else if (lol.getFiles().isEmpty() && ConsoleReader.isInteractiveConsole()) {
                ConsoleReader consoleReader = new ConsoleReader(lol);
                consoleReader.read();
            } else {
                lol.cat();
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
