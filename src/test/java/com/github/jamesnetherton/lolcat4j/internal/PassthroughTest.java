package com.github.jamesnetherton.lolcat4j.internal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PassthroughTest {

    @TempDir
    Path directory;

    @Test
    public void testFilesAreCopiedUnchanged() throws Exception {
        byte[] content = {'a', '\t', 0x1B, '[', '1', 'm', (byte) 0xFF};
        Path file = java.nio.file.Files.write(directory.resolve("file"), content);
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        Passthrough.copy(List.of(file.toFile()), output);

        assertArrayEquals(content, output.toByteArray());
    }

    @Test
    public void testFileErrors() {
        File missing = directory.resolve("missing").toFile();

        IOException e = assertThrows(IOException.class, () -> Files.open(missing));
        assertEquals("lolcat: " + missing.getPath() + ": No such file or directory", e.getMessage());

        e = assertThrows(IOException.class, () -> Files.open(directory.toFile()));
        assertEquals("lolcat: " + directory + ": Is a directory", e.getMessage());
    }
}
