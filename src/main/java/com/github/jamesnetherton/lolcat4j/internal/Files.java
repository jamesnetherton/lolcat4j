package com.github.jamesnetherton.lolcat4j.internal;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class Files {
    public static final File STANDARD_INPUT = new File("-");

    private Files() {
    }

    public static InputStream open(File file) throws IOException {
        if (file.equals(STANDARD_INPUT)) {
            return System.in;
        }

        try {
            return new FileInputStream(file);
        } catch (IOException e) {
            String reason = "Permission denied";
            if (!file.exists()) {
                reason = "No such file or directory";
            } else if (file.isDirectory()) {
                reason = "Is a directory";
            } else if (file.canRead()) {
                reason = e.getMessage();
            }
            throw new IOException("lolcat: " + file.getPath() + ": " + reason, e);
        }
    }
}
