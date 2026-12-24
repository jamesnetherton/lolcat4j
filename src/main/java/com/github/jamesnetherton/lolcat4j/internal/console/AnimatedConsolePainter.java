package com.github.jamesnetherton.lolcat4j.internal.console;

import com.github.jamesnetherton.lolcat4j.Lol;

public class AnimatedConsolePainter extends ConsolePainter {

    public AnimatedConsolePainter(ConsolePrinter consolePrinter) {
        super(consolePrinter);
    }

    @Override
    protected void output(Lol lol, ColorSeed seed, String line) {
        if (!line.isEmpty()) {
            String lineSeparator = "";

            if (line.endsWith("\r\n")) {
                lineSeparator = "\r\n";
            } else if (line.endsWith("\n")) {
                lineSeparator = "\n";
            }

            int lineLength = line.length() - lineSeparator.length();

            double animationOffset = offset(lol, seed);
            seed.increment();

            String content = line.substring(0, lineLength);
            if (!content.isEmpty()) {
                consolePrinter.saveCursor();
            }

            for (int i = 1; !content.isEmpty() && i <= lol.getDuration(); i++) {
                consolePrinter.restoreCursor();
                animationOffset += lol.getSpread();

                printColorized(lol, animationOffset, content);
                // Sequences which erase or shift text must not be repeated on every frame
                content = content.replaceAll("\\x1B\\[[0-?]*[@JKPX]", "");

                try {
                    Thread.sleep((long) ((1.0 / lol.getSpeed()) * 1000));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            if (!lineSeparator.isEmpty()) {
                consolePrinter.printNewLine();
            }
        }
    }

    @Override
    protected void beforePainting() {
        consolePrinter.hideCursor();
    }

    @Override
    protected void afterPainting() {
        consolePrinter.showCursor();
    }
}
