package com.github.jamesnetherton.lolcat4j.jul;

import org.jboss.logmanager.ExtLogRecord;
import org.junit.jupiter.api.Test;

import java.util.logging.Level;
import java.util.logging.LogRecord;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RainbowFormatterTest {

    @Test
    public void testFormat() {
        RainbowFormatter formatter = new RainbowFormatter();
        LogRecord record = new LogRecord(Level.INFO, "hello {0}");
        record.setLoggerName("test");
        record.setParameters(new Object[]{"world"});

        String first = formatter.format(record);

        assertTrue(strip(first).endsWith("INFO    [test] hello world" + System.lineSeparator()), first);
        assertNotEquals(first, formatter.format(record));
    }

    @Test
    public void testThrownIsIncluded() {
        LogRecord record = new LogRecord(Level.SEVERE, "failed");
        record.setThrown(new IllegalStateException("boom"));

        String result = new RainbowFormatter().format(record);

        assertTrue(result.contains("java.lang.IllegalStateException: boom" + System.lineSeparator()), result);
    }

    @Test
    public void testJBossPrintfParameters() {
        ExtLogRecord record = new ExtLogRecord(Level.INFO, "%s has %d", ExtLogRecord.FormatStyle.PRINTF, "test");
        record.setParameters(new Object[]{"cat", 9});

        String result = strip(new RainbowFormatter().format(record));

        assertTrue(result.endsWith("cat has 9" + System.lineSeparator()), result);
    }

    private String strip(String text) {
        return text.replaceAll("\\x1B\\[[\\d;]*m", "");
    }
}
