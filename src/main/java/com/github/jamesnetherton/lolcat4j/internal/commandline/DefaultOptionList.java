package com.github.jamesnetherton.lolcat4j.internal.commandline;

import com.github.jamesnetherton.lolcat4j.LolCatConstants;

final class DefaultOptionList extends OptionList {

    DefaultOptionList() {
        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_ANIMATE)
                .name("animate")
                .description("Enable psychedelics")
                .valueRequired(false)
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_DURATION)
                .name("duration")
                .description("Animation duration")
                .defaultValue(String.valueOf(LolCatConstants.DEFAULT_VALUE_DURATION))
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_FREQUENCY)
                .name("freq")
                .description("Rainbow frequency")
                .defaultValue(String.valueOf(LolCatConstants.DEFAULT_VALUE_FREQUENCY))
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_HELP)
                .name("help")
                .description("Show this message")
                .valueRequired(false)
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_SEED)
                .name("seed")
                .description("Rainbow seed, 0 = random")
                .defaultValue(String.valueOf(LolCatConstants.DEFAULT_VALUE_SEED))
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_SPEED)
                .name("speed")
                .description("Animation speed")
                .defaultValue(String.valueOf(LolCatConstants.DEFAULT_VALUE_SPEED))
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_SPREAD)
                .name("spread")
                .description("Rainbow spread")
                .defaultValue(String.valueOf(LolCatConstants.DEFAULT_VALUE_SPREAD))
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_INVERT)
                .name("invert")
                .description("Invert fg and bg")
                .valueRequired(false)
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_TRUECOLOR)
                .name("truecolor")
                .description("24-bit (truecolor)")
                .valueRequired(false)
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_FORCE)
                .name("force")
                .description("Force color when output is not a terminal")
                .valueRequired(false)
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_BLOCK)
                .name("block")
                .description("Animate all of the input at once")
                .valueRequired(false)
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_PALETTE)
                .name("palette")
                .description("rainbow, pastel, neon or fire")
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_ANGLE)
                .name("angle")
                .description("Stripe angle in degrees, 90 is vertical")
                .build()
        );

        addToOptions(
            Option.builder()
                .shortOption(CommandLineConstants.OPTION_VERSION)
                .name("version")
                .description("Print version and exit")
                .valueRequired(false)
                .build()
        );
    }
}
