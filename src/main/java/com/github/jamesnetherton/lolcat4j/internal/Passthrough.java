package com.github.jamesnetherton.lolcat4j.internal;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

/**
 * Copies input to output unchanged, for when output is not a terminal.
 */
final class Passthrough {

    private Passthrough() {
    }

    static void copy(List<File> files, OutputStream output) throws IOException {
        for (File file : files.isEmpty() ? List.of(Files.STANDARD_INPUT) : files) {
            try (InputStream input = Files.open(file)) {
                input.transferTo(output);
            }
        }
    }
}
