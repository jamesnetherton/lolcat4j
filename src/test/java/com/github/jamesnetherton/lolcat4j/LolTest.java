package com.github.jamesnetherton.lolcat4j;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LolTest {

    @Test
    public void testOutput() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream output = new PrintStream(bytes, false, StandardCharsets.UTF_8);

        // Order of animate() and output() must not matter
        Lol.builder().animate().duration(1).speed(1000.0).output(output).force().seed(1).text("a").build().cat();

        assertEquals("a", strip(bytes.toString(StandardCharsets.UTF_8)));
    }

    @Test
    public void testColorize() {
        Lol lol = Lol.builder().seed(1).build();

        String result = lol.colorize("a");

        assertEquals("\033[38;5;154ma\033[39m", result);
        assertEquals(result, lol.colorize("a"));
        assertEquals("", lol.colorize(""));
        assertEquals("h\u00e9 \uD83C\uDF08", strip(lol.colorize("h\u00e9 \uD83C\uDF08")));
    }

    private String strip(String text) {
        return text.replaceAll("\\x1B(\\[[?\\d;]*[a-zA-Z]|[78])", "");
    }
}
