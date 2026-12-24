package com.github.jamesnetherton.lolcat4j.internal.commandline;

import com.github.jamesnetherton.lolcat4j.Lol;
import com.github.jamesnetherton.lolcat4j.Palette;

import java.io.File;
import java.util.Locale;

public class OptionParser {
    private OptionList optionList = new DefaultOptionList();
    private MessageWriter messageWriter = new TerminatingLolCatMessageWriter();

    public Lol parse(String... args) throws OptionParseException, UnknownOptionException {
        OptionList parsedOptionList = parseOptions(args);

        if (parsedOptionList.containsOption("-h") || parsedOptionList.containsOption("--help")) {
            messageWriter.write(MessageGenerator.generateUsageMessage(optionList));
            return null;
        }

        if (parsedOptionList.containsOption("-v") || parsedOptionList.containsOption("--version")) {
            messageWriter.write(MessageGenerator.generateVersionMessage());
            return null;
        }

        Lol.LolCatBuilder builder = Lol.builder();
        for (Option option : parsedOptionList.getOptions()) {
            switch (option.getName()) {
                case "animate":
                    builder.animate();
                    break;
                case "invert":
                    builder.invert();
                    break;
                case "truecolor":
                    builder.truecolor();
                    break;
                case "force":
                    builder.force();
                    break;
                case "block":
                    builder.block();
                    break;
                case "palette":
                    builder.palette(parsePalette(option));
                    break;
                case "angle":
                    double angle = parseDoubleValue(option);
                    if (!Double.isFinite(angle)) {
                        throw new OptionParseException("Error: option angle needs a double value");
                    }
                    builder.angle(angle);
                    break;
                case "duration":
                    int duration = parseIntegerValue(option);
                    checkMinimum(option, duration);
                    builder.duration(duration);
                    break;
                case "file":
                    builder.file(new File(option.getValue()));
                    break;
                case "freq":
                    builder.frequency(parseDoubleValue(option));
                    break;
                case "seed":
                    builder.seed(parseIntegerValue(option));
                    break;
                case "speed":
                    double speed = parseDoubleValue(option);
                    checkMinimum(option, speed);
                    builder.speed(speed);
                    break;
                case "spread":
                    double spread = parseDoubleValue(option);
                    checkMinimum(option, spread);
                    builder.spread(spread);
                    break;
            }
        }

        Lol lol = builder.build();
        lol.setInteractive(true);
        String colorTerm = System.getenv("COLORTERM");
        if ("truecolor".equals(colorTerm) || "24bit".equals(colorTerm)) {
            lol.setTruecolor(true);
        }
        return lol;
    }

    private OptionList parseOptions(String... args) throws OptionParseException, UnknownOptionException {
        OptionList parsedOptions = new OptionList();
        boolean endOfOptions = false;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (endOfOptions || arg.equals("-") || !arg.startsWith("-")) {
                if (!arg.trim().isEmpty()) {
                    parsedOptions.addToOptions(fileOption(arg));
                }
            } else if (arg.equals("--")) {
                endOfOptions = true;
            } else {
                int separator = arg.indexOf('=');
                String flag = separator < 0 ? arg : arg.substring(0, separator);
                String value = separator < 0 ? null : arg.substring(separator + 1).trim();

                Option option = optionList.findOption(flag);
                if (option.isValueRequired()) {
                    if (value == null && i + 1 < args.length) {
                        value = args[++i];
                    }
                    if (value == null || value.isEmpty()) {
                        throw new OptionParseException("Error: option " + option.getName() + " needs a value");
                    }
                    option.setValue(value);
                } else if (value != null) {
                    throw new OptionParseException("Error: option " + option.getName() + " does not take a value");
                }
                parsedOptions.addToOptions(option);
            }
        }
        return parsedOptions;
    }

    private Option fileOption(String path) {
        Option option = Option.builder()
            .name("file")
            .shortOption("")
            .build();
        option.setValue(path);
        return option;
    }

    public void setMessageWriter(MessageWriter messageWriter) {
        this.messageWriter = messageWriter;
    }

    public void setOptionList(OptionList optionList) {
        this.optionList = optionList;
    }

    private Palette parsePalette(Option option) throws OptionParseException {
        try {
            return Palette.valueOf(option.getValue().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new OptionParseException("Error: option palette must be one of rainbow, pastel, neon or fire");
        }
    }

    private void checkMinimum(Option option, double value) throws OptionParseException {
        // Written this way round so that NaN is also rejected
        if (!(value >= 0.1)) {
            throw new OptionParseException("Error: option " + option.getName() + " must be at least 0.1");
        }
    }

    private double parseDoubleValue(Option option) throws OptionParseException {
        try {
            return Double.parseDouble(option.getValue());
        } catch (NumberFormatException e) {
            throw new OptionParseException("Error: option " + option.getName() + " needs a double value");
        }
    }

    private int parseIntegerValue(Option option) throws OptionParseException {
        try {
            return Integer.parseInt(option.getValue());
        } catch (NumberFormatException e) {
            throw new OptionParseException("Error: option " + option.getName() + " needs a integer value");
        }
    }
}
