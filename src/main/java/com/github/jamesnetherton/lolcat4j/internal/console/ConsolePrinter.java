package com.github.jamesnetherton.lolcat4j.internal.console;

import com.github.jamesnetherton.lolcat4j.Lol;

import java.io.PrintStream;
import java.util.Locale;

public class ConsolePrinter {
    private static final String ESCAPE_SEQUENCE_START = "\033[";
    private static final String ESCAPE_SEQUENCE_END = "\033[0m";
    private static final boolean DEFAULT_ANSI_SUPPORTED = detectAnsiSupport();

    private PrintStream printStream;
    private boolean ansiSupported;
    private boolean restoreCursorOnExit;

    public ConsolePrinter(PrintStream printStream) {
        this.printStream = printStream;
        this.ansiSupported = DEFAULT_ANSI_SUPPORTED;
    }

    ConsolePrinter(PrintStream printStream, boolean ansiSupported) {
        this.printStream = printStream;
        this.ansiSupported = ansiSupported;
    }

    public void saveCursor() {
        if (ansiSupported) {
            printStream.print("\0337");
        }
    }

    public void restoreCursor() {
        if (ansiSupported) {
            printStream.print("\0338");
        }
    }

    public void cursorToStartOfBlock(int rows) {
        if (ansiSupported) {
            printStream.print("\r");
            // A count of 0 would still move up one row
            if (rows > 1) {
                printStream.print(ESCAPE_SEQUENCE_START + (rows - 1) + "A");
            }
        }
    }

    public void disableLineWrap() {
        if (ansiSupported) {
            printStream.print(ESCAPE_SEQUENCE_START + "?7l");
        }
    }

    public void enableLineWrap() {
        if (ansiSupported) {
            printStream.print(ESCAPE_SEQUENCE_START + "?7h");
        }
    }

    public void resetAttributes() {
        if (ansiSupported) {
            printStream.print(ESCAPE_SEQUENCE_END);
        }
    }

    public void forceColor() {
        ansiSupported = true;
    }

    public void showCursor() {
        if (ansiSupported) {
            printStream.print(ESCAPE_SEQUENCE_START + "?25h");
        }
    }

    public void hideCursor() {
        if (ansiSupported) {
            if (!restoreCursorOnExit) {
                // Show the cursor again if interrupted part way through an animation
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    enableLineWrap();
                    showCursor();
                }));
                restoreCursorOnExit = true;
            }
            printStream.print(ESCAPE_SEQUENCE_START + "?25l");
        }
    }

    public void printColorized(Lol lol, double offset, int index, String grapheme) {
        if (ansiSupported) {
            // Only the color is reset afterwards, so that attributes such as bold from the input are kept
            int layer = lol.isInvert() ? 48 : 38;
            printStream.print(ESCAPE_SEQUENCE_START + layer + getColor(lol, offset, index) + "m" + grapheme
                + ESCAPE_SEQUENCE_START + (layer + 1) + "m");
        } else {
            printStream.print(grapheme);
        }
    }

    public void setPrintStream(PrintStream printStream) {
        this.printStream = printStream;
    }

    public void flush() {
        printStream.flush();
    }

    public void print(String s) {
        printStream.print(s);
    }

    public void printNewLine() {
        printStream.println();
    }

    public String cleanString(String s) {
        return s.replace("\t", "        ");
    }

    private String getColor(Lol lol, double offset, int index) {
        // How far along the gradient each column moves
        double step = lol.getAngle() == null ? 1 / lol.getSpread() : Math.sin(Math.toRadians(lol.getAngle())) / lol.getSpread();
        double position = offset + (index * step);
        int[] rgb = lol.getPalette().color(lol.getFrequency() * position);

        if (lol.isTruecolor()) {
            return ";2;" + rgb[0] + ";" + rgb[1] + ";" + rgb[2];
        }
        return rgbValue(rgb[0], rgb[1], rgb[2]);
    }

    private String rgbValue(int red, int green, int blue) {
        double sep = 42.5;
        boolean gray = false;

        while (true) {
            if (red < sep || green < sep || blue < sep) {
                gray = red < sep && green < sep && blue < sep;
                break;
            }
            sep += 42.5;
        }

        if (gray) {
            int num = 232 + Math.round((float) red + (float) green + (float) blue / 33);
            return ";5;" + num;
        } else {
            int val = (int) (6 * ((float) red / 256)) * 36
                    + (int) (6 * ((float) green / 256)) * 6
                    + (int) (6 * ((float) blue / 256));
            return ";5;" + (val + 16);
        }
    }

    private static boolean detectAnsiSupport() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("windows")) {
            // Windows Terminal sets WT_SESSION; ConEmu sets ConEmuANSI; Git Bash / MSYS2 set TERM_PROGRAM
            return System.getenv("WT_SESSION") != null
                || "ON".equalsIgnoreCase(System.getenv("ConEmuANSI"))
                || System.getenv("TERM_PROGRAM") != null;
        }
        String term = System.getenv("TERM");
        return term != null && !term.equals("dumb");
    }
}
