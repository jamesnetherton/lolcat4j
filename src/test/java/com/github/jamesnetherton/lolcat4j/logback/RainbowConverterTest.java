package com.github.jamesnetherton.lolcat4j.logback;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.classic.util.LogbackMDCAdapter;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.OutputStreamAppender;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class RainbowConverterTest {

    @Test
    public void testConversionWord() throws Exception {
        String configuration = "<configuration><conversionRule conversionWord=\"rainbow\" class=\""
            + RainbowConverter.class.getName() + "\"/></configuration>";

        LoggerContext context = new LoggerContext();
        context.setMDCAdapter(new LogbackMDCAdapter());
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        configurator.doConfigure(new ByteArrayInputStream(configuration.getBytes(StandardCharsets.UTF_8)));

        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setPattern("%rainbow(%msg){}%n");
        encoder.start();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        OutputStreamAppender<ch.qos.logback.classic.spi.ILoggingEvent> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        appender.setEncoder(encoder);
        appender.setOutputStream(output);
        appender.start();

        ch.qos.logback.classic.Logger logger = context.getLogger("test");
        logger.addAppender(appender);
        logger.info("hello");
        logger.info("hello");
        context.stop();

        String[] lines = output.toString(StandardCharsets.UTF_8).split("\\R");
        assertEquals(2, lines.length);
        assertNotEquals(lines[0], lines[1]);
        for (String line : lines) {
            assertEquals("hello", line.replaceAll("\\x1B\\[[\\d;]*m", ""));
        }
    }
}
