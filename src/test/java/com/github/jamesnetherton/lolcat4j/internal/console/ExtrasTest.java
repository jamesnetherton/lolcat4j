package com.github.jamesnetherton.lolcat4j.internal.console;

import com.github.jamesnetherton.lolcat4j.Lol;
import com.github.jamesnetherton.lolcat4j.Palette;
import com.github.jamesnetherton.lolcat4j.internal.console.utils.LoggingPrintStream;
import com.github.jamesnetherton.lolcat4j.internal.console.utils.NonWritableOutputStream;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ExtrasTest {

    @Test
    public void testPalettes() {
        Set<String> outputs = new HashSet<>();
        for (Palette palette : Palette.values()) {
            outputs.add(Lol.builder().seed(1).truecolor().palette(palette).build().colorize("abc"));

            for (double phase = -10; phase < 10; phase += 0.1) {
                for (int value : palette.color(phase)) {
                    assertTrue(value >= 0 && value <= 255, palette + " " + value);
                }
            }
        }
        assertEquals(Palette.values().length, outputs.size());
        assertArrayEquals(new int[]{0xB4, 0, 0}, Palette.FIRE.color(0));
    }

    @Test
    public void testVerticalStripes() {
        String[] lines = Lol.builder().seed(1).frequency(1.0).angle(90.0).build().colorize("abc\nabc").split("\n");

        // Each line also carries part of the color codes which surround the newline
        assertEquals(lines[0].substring(0, lines[0].lastIndexOf("\033[38")), lines[1].substring(lines[1].indexOf("\033[38")));
    }

    @Test
    public void testHorizontalStripes() {
        String line = Lol.builder().seed(1).frequency(1.0).angle(0.0).build().colorize("aaaa");

        assertEquals(1, Arrays.stream(line.split("\033\\[39m")).distinct().count());
    }

    @Test
    public void testBlockAnimation() {
        String output = paintBlock("ab\ncd\n", 24);

        // Two frames, moving back up one row in between. Wrapping is off for the first only.
        assertEquals("<?25l><?7l>ab\ncd\r<1A><?7h>ab\ncd\n<?25h>", output);
    }

    @Test
    public void testBlockTallerThanTerminal() {
        String output = paintBlock("a\nb\nc", 3);

        assertEquals("<?25l>a\n<?7l>b\nc\r<1A><?7h>b\nc<?25h>", output);
    }

    @Test
    public void testBlockAnimationOfEmptyInput() {
        assertEquals("<?25l><?25h>", paintBlock("", 24));
    }

    // Returns the output with colors removed, and other escape codes made readable
    private String paintBlock(String text, int rows) {
        LoggingPrintStream printStream = new LoggingPrintStream(new NonWritableOutputStream());
        Lol lol = Lol.builder().block().duration(2).speed(1000.0).text(text).build();

        new BlockAnimatedConsolePainter(new ConsolePrinter(printStream, true), () -> rows).paint(lol);

        return printStream.getLoggedOutput()
            .replaceAll("\033\\[[\\d;]*m", "")
            .replaceAll("\033\\[([^a-zA-Z]*[a-zA-Z])", "<$1>");
    }
}
