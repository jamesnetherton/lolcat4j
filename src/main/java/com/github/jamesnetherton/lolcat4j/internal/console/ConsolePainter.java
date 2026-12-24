package com.github.jamesnetherton.lolcat4j.internal.console;

import com.github.jamesnetherton.lolcat4j.Lol;

import java.io.InputStream;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConsolePainter {

    // An ANSI escape sequence, or else a grapheme cluster
    private static final Pattern TOKEN = Pattern.compile(
        "(?<escape>\\x1B(?:[ -/]+.|\\][^\\x07\\x1B]*(?:\\x07|\\x1B\\\\)?|[PX^_][^\\x07\\x1B]*|\\[[0-?]*.|.))|\\X",
        Pattern.DOTALL);

    protected final ConsolePrinter consolePrinter;
    private ColorSeed seed;
    private boolean inputHasEscapes;

    public ConsolePainter(ConsolePrinter consolePrinter) {
        this.consolePrinter = consolePrinter;
    }

    public void paint(Lol lol) {
        paint(lol, new Scanner(lol.getText()));
    }

    public void paint(Lol lol, InputStream inputStream) {
        paint(lol, new Scanner(inputStream));
    }

    private void paint(Lol lol, Scanner input) {
        String lastPaintedText = null;
        if (seed == null) {
            seed = new ColorSeed(lol.getSeed());
        }

        beforePainting();
        try (Scanner scanner = input) {
            scanner.useDelimiter("(?<=\n)|(?!\n)(?<=\r)");
            while (scanner.hasNext()) {
                lastPaintedText = scanner.next();
                output(lol, seed, consolePrinter.cleanString(lastPaintedText));
            }
        }
        afterPainting();

        if (inputHasEscapes) {
            consolePrinter.resetAttributes();
            inputHasEscapes = false;
        }

        if (lol.isInteractive()) {
            if (lastPaintedText != null && !lastPaintedText.endsWith("\n") && !lastPaintedText.endsWith("\r\n")) {
                consolePrinter.print(System.lineSeparator());
            }
        }
        consolePrinter.flush();
    }

    protected void output(Lol lol, ColorSeed seed, String line) {
        seed.increment();

        printColorized(lol, seed.getValue(), line);
    }

    protected void printColorized(Lol lol, int seed, String text) {
        // Escape sequences from the input are passed through. Whole grapheme clusters are colored,
        // so that emoji and accented characters are not split apart.
        Matcher matcher = TOKEN.matcher(text);
        int index = 0;
        while (matcher.find()) {
            if (matcher.group("escape") != null) {
                consolePrinter.print(matcher.group());
                inputHasEscapes = true;
            } else {
                consolePrinter.printColorized(lol, seed, index++, matcher.group());
            }
        }
    }

    protected void beforePainting() {
    }

    protected void afterPainting() {
    }
}
