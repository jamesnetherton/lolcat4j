package com.github.jamesnetherton.lolcat4j.internal.console;

import com.github.jamesnetherton.lolcat4j.Lol;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Arrays;
import java.util.Iterator;

import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

public class ConsoleReaderTest {

    @Test
    public void testReadStopsAtEndOfInput() {
        Iterator<String> lines = Arrays.asList("", null).iterator();
        ConsoleReader consoleReader = new ConsoleReader(Lol.builder().build());

        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> consoleReader.read(lines::next));
    }
}
