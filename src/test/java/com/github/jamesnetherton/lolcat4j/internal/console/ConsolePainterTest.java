package com.github.jamesnetherton.lolcat4j.internal.console;

import com.github.jamesnetherton.lolcat4j.Lol;
import com.github.jamesnetherton.lolcat4j.internal.console.utils.LoggingPrintStream;
import com.github.jamesnetherton.lolcat4j.internal.console.utils.NonWritableOutputStream;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConsolePainterTest {
    private static final String LOL_TXT = "lol.txt";
    private static final String LOL_TABS_TXT = "lolTabs.txt";

    @Test
    public void testNonAnimatedOutput() throws Exception {
        LoggingPrintStream printStream = new LoggingPrintStream(new NonWritableOutputStream());
        String fileContent = readFile(LOL_TXT);
        String expectedResult = readFile("nonAnimatedExpected.txt");

        Lol lol = Lol.builder()
            .seed(1)
            .frequency(3.0)
            .spread(3.0)
            .text(fileContent)
            .build();

        ConsolePainter consolePainter = createPainter(printStream, lol);
        consolePainter.paint(lol);

        assertEquals(expectedResult, printStream.getLoggedOutput());
    }

    @Test
    public void testAnimatedOutput() throws Exception {
        LoggingPrintStream printStream = new LoggingPrintStream(new NonWritableOutputStream());
        String fileContent = readFile(LOL_TXT);
        String expectedResult = readFile("animatedExpected.txt");

        Lol lol = Lol.builder()
            .animate()
            .duration(2)
            .speed(200.0)
            .seed(1)
            .frequency(3.0)
            .spread(3.0)
            .text(fileContent)
            .build();

        ConsolePainter consolePainter = createPainter(printStream, lol);
        consolePainter.paint(lol);

        assertEquals(expectedResult, printStream.getLoggedOutput());
    }

    @Test
    public void testInputEscapeCodesArePreserved() {
        String output = paint(Lol.builder().seed(1).text("\033[1ma\033]8;;url\007b"));

        assertEquals("\033[1m\033[38;5;154ma\033[39m\033]8;;url\007\033[38;5;148mb\033[39m\033[0m", output);
    }

    @Test
    public void testInvert() {
        assertEquals("\033[48;5;154ma\033[49m", paint(Lol.builder().seed(1).invert().text("a")));
    }

    @Test
    public void testTruecolor() {
        assertTrue(paint(Lol.builder().seed(1).truecolor().text("a")).matches("\033\\[38;2;\\d+;\\d+;\\d+ma\033\\[39m"));
    }

    @Test
    public void testStripTabs() throws Exception {
        LoggingPrintStream printStream = new LoggingPrintStream(new NonWritableOutputStream());
        String fileContent = readFile(LOL_TABS_TXT);
        String expectedResult = readFile("nonAnimatedReplacedTabsExpected.txt");

        Lol lol = Lol.builder()
            .seed(1)
            .frequency(3.0)
            .spread(3.0)
            .text(fileContent)
            .build();

        ConsolePainter consolePainter = createPainter(printStream, lol);
        consolePainter.paint(lol);

        assertEquals(expectedResult, printStream.getLoggedOutput());
    }


    @Test
    public void testCustomInputStream() throws Exception {
        LoggingPrintStream printStream = new LoggingPrintStream(new NonWritableOutputStream());
        String fileContent = readFile(LOL_TXT);
        String expectedResult = readFile("nonAnimatedExpected.txt");

        ByteArrayInputStream inputStream = new ByteArrayInputStream(fileContent.getBytes(StandardCharsets.UTF_8));
        Lol lol = Lol.builder()
            .seed(1)
            .frequency(3.0)
            .spread(3.0)
            .inputStream(inputStream)
            .build();

        ConsolePainter consolePainter = createPainter(printStream, lol);
        consolePainter.paint(lol, lol.getInputStream());

        assertEquals(expectedResult, printStream.getLoggedOutput());
    }

    @Test
    public void testAnimatedOutputWithoutTrailingNewline() {
        assertEquals("hello", paintAnimated("hello"));
    }

    @Test
    public void testAnimatedOutputWithWindowsLineEnding() {
        // The logging stream always records a new line as \n
        assertEquals("hello\n", paintAnimated("hello\r\n"));
    }

    @Test
    public void testSlowStandardInputIsNotSkipped() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            // A pipe which has not yet received data reports nothing available
            System.setIn(new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)) {
                @Override
                public synchronized int available() {
                    return 0;
                }
            });
            System.setOut(new PrintStream(output, true));

            Lol.builder().seed(1).build().cat();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        assertEquals("hello", stripEscapeCodes(output.toString()));
    }

    @Test
    public void testGraphemeClustersAreNotSplit() {
        // Surrogate pair, joined family, flag, skin tone and combining accent
        String[] graphemes = {
            "\uD83C\uDF08",
            "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67",
            "\uD83C\uDDEC\uD83C\uDDE7",
            "\uD83D\uDC4D\uD83C\uDFFD",
            "e\u0301"
        };
        for (String grapheme : graphemes) {
            LoggingPrintStream printStream = new LoggingPrintStream(new NonWritableOutputStream());
            Lol lol = Lol.builder().seed(1).text(grapheme).build();

            createPainter(printStream, lol).paint(lol);

            // A single color code, followed by the whole cluster
            String output = printStream.getLoggedOutput();
            assertEquals(grapheme, stripEscapeCodes(output));
            assertEquals(2, output.chars().filter(c -> c == 0x1B).count(), grapheme);

            assertEquals(grapheme, paintAnimated(grapheme));
        }
    }

    @Test
    public void testStandardInputAsFile() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(output, true));

            Lol.builder().seed(1).file(new File("-")).build().cat();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        assertEquals("hello", stripEscapeCodes(output.toString()));
    }

    private String paint(Lol.LolCatBuilder builder) {
        LoggingPrintStream printStream = new LoggingPrintStream(new NonWritableOutputStream());
        Lol lol = builder.build();
        createPainter(printStream, lol).paint(lol);
        return printStream.getLoggedOutput();
    }

    private String paintAnimated(String text) {
        LoggingPrintStream printStream = new LoggingPrintStream(new NonWritableOutputStream());
        Lol lol = Lol.builder()
            .animate()
            .duration(1)
            .speed(1000.0)
            .seed(1)
            .text(text)
            .build();

        createPainter(printStream, lol).paint(lol);

        return stripEscapeCodes(printStream.getLoggedOutput());
    }

    private String stripEscapeCodes(String text) {
        return text.replaceAll("\\x1B(\\[[?\\d;]*[a-zA-Z]|[78])", "");
    }

    private ConsolePainter createPainter(PrintStream printStream, Lol lol) {
        ConsolePrinter printer = new ConsolePrinter(printStream, true);
        if (lol.isAnimate()) {
            return new AnimatedConsolePainter(printer);
        }
        return new ConsolePainter(printer);
    }

    private String readFile(String fileName) throws Exception {
        URI uri = getClass().getResource(fileName).toURI();
        return Files.readString(Path.of(uri));
    }
}
