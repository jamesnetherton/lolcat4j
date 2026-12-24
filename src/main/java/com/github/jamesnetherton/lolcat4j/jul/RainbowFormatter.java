package com.github.jamesnetherton.lolcat4j.jul;

import com.github.jamesnetherton.lolcat4j.Lol;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

/**
 * A {@code java.util.logging} formatter which colors log messages as a rainbow. It also works with
 * JBoss LogManager, without depending on it.
 *
 * <p>Lines are written as time, level, logger name and message. Only the message is colored.
 * Each record starts one step further along the rainbow than the last.</p>
 */
public class RainbowFormatter extends Formatter {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")
        .withZone(ZoneId.systemDefault());

    // A seed of 0 would mean random, so counting starts at 1
    private final AtomicInteger records = new AtomicInteger(1);

    @Override
    public String format(LogRecord record) {
        int seed = records.getAndUpdate(value -> value == Integer.MAX_VALUE ? 1 : value + 1);

        StringBuilder builder = new StringBuilder()
            .append(TIME.format(record.getInstant()))
            .append(' ')
            .append(String.format("%-7s", record.getLevel().getName()))
            .append(" [")
            .append(record.getLoggerName())
            .append("] ")
            .append(Lol.builder().seed(seed).build().colorize(message(record)))
            .append(System.lineSeparator());

        if (record.getThrown() != null) {
            StringWriter trace = new StringWriter();
            record.getThrown().printStackTrace(new PrintWriter(trace, true));
            builder.append(trace);
        }
        return builder.toString();
    }

    private String message(LogRecord record) {
        // JBoss LogManager records can use printf style parameters, which only the record itself knows how to format
        try {
            Object message = record.getClass().getMethod("getFormattedMessage").invoke(record);
            return String.valueOf(message);
        } catch (ReflectiveOperationException e) {
            return String.valueOf(formatMessage(record));
        }
    }
}
