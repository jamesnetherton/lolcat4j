package com.github.jamesnetherton.lolcat4j.logback;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.pattern.CompositeConverter;
import com.github.jamesnetherton.lolcat4j.Lol;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Logback conversion word which colors part of a log pattern as a rainbow, for example {@code %rainbow(%msg)}.
 * Each event starts one step further along the rainbow than the last.
 *
 * <p>Requires Logback to be on the classpath. It is not a transitive dependency of lolcat4j.</p>
 */
public class RainbowConverter extends CompositeConverter<ILoggingEvent> {
    // A seed of 0 would mean random, so counting starts at 1
    private final AtomicInteger events = new AtomicInteger(1);

    @Override
    protected String transform(ILoggingEvent event, String in) {
        int seed = events.getAndUpdate(value -> value == Integer.MAX_VALUE ? 1 : value + 1);
        return Lol.builder().seed(seed).build().colorize(in);
    }
}
