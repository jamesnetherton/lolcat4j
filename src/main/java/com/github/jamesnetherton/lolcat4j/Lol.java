package com.github.jamesnetherton.lolcat4j;

import com.github.jamesnetherton.lolcat4j.internal.Files;
import com.github.jamesnetherton.lolcat4j.internal.console.AnimatedConsolePainter;
import com.github.jamesnetherton.lolcat4j.internal.console.BlockAnimatedConsolePainter;
import com.github.jamesnetherton.lolcat4j.internal.console.ConsolePainter;
import com.github.jamesnetherton.lolcat4j.internal.console.ConsolePrinter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Lol {
    private boolean animate = LolCatConstants.DEFAULT_VALUE_ANIMATE;
    private Integer duration = LolCatConstants.DEFAULT_VALUE_DURATION;
    private Double frequency = LolCatConstants.DEFAULT_VALUE_FREQUENCY;
    private Integer seed = LolCatConstants.DEFAULT_VALUE_SEED;
    private Double speed = LolCatConstants.DEFAULT_VALUE_SPEED;
    private Double spread = LolCatConstants.DEFAULT_VALUE_SPREAD;
    private String text;
    private InputStream inputStream;
    private final List<File> files = new ArrayList<>();
    private final ConsolePrinter consolePrinter = new ConsolePrinter(System.out);
    private ConsolePainter consolePainter = new ConsolePainter(consolePrinter);
    private boolean interactive;
    private boolean invert;
    private boolean truecolor;
    private boolean force;
    private boolean block;
    private Palette palette = Palette.RAINBOW;
    private Double angle;

    private Lol() {
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Double getSpread() {
        return spread;
    }

    public void setSpread(Double spread) {
        this.spread = spread;
    }

    public Double getSpeed() {
        return speed;
    }

    public Integer getSeed() {
        return seed;
    }

    public void setSeed(int seed) {
        this.seed = seed;
    }

    public void setSpeed(Double speed) {
        this.speed = speed;
    }

    public boolean isAnimate() {
        return animate;
    }

    public void setAnimate(boolean animate) {
        this.animate = animate;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Double getFrequency() {
        return frequency;
    }

    public void setFrequency(Double frequency) {
        this.frequency = frequency;
    }

    public InputStream getInputStream() {
        return inputStream;
    }

    public void setInputStream(InputStream inputStream) {
        this.inputStream = inputStream;
    }

    public void addToFiles(File file) {
        files.add(file);
    }

    public List<File> getFiles() {
        return Collections.unmodifiableList(files);
    }

    public boolean isInteractive() {
        return interactive;
    }

    public void setInteractive(boolean interactive) {
        this.interactive = interactive;
    }

    public boolean isInvert() {
        return invert;
    }

    public void setInvert(boolean invert) {
        this.invert = invert;
    }

    public boolean isTruecolor() {
        return truecolor;
    }

    public void setTruecolor(boolean truecolor) {
        this.truecolor = truecolor;
    }

    public boolean isForce() {
        return force;
    }

    public void setForce(boolean force) {
        this.force = force;
        if (force) {
            consolePrinter.forceColor();
        }
    }

    /**
     * Sets where {@link #cat()} writes to. The default is standard output.
     */
    public void setOutput(PrintStream output) {
        consolePrinter.setPrintStream(Objects.requireNonNull(output));
    }

    /**
     * Returns the text colored using the settings of this instance, without animation.
     * Color codes are always included, whatever the terminal supports.
     */
    public String colorize(String text) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ConsolePrinter printer = new ConsolePrinter(new PrintStream(bytes, false, StandardCharsets.UTF_8));
        printer.forceColor();

        Lol settings = new Lol();
        settings.frequency = frequency;
        settings.seed = seed;
        settings.spread = spread;
        settings.invert = invert;
        settings.truecolor = truecolor;
        settings.palette = palette;
        settings.angle = angle;
        settings.text = Objects.requireNonNull(text);
        new ConsolePainter(printer).paint(settings);

        return bytes.toString(StandardCharsets.UTF_8);
    }

    public boolean isBlock() {
        return block;
    }

    public Palette getPalette() {
        return palette;
    }

    public void setPalette(Palette palette) {
        this.palette = Objects.requireNonNull(palette);
    }

    /**
     * The angle of the color stripes in degrees from horizontal, or null for the default.
     */
    public Double getAngle() {
        return angle;
    }

    public void setAngle(Double angle) {
        this.angle = angle;
    }

    public void cat() {
        if (getText() != null && !getText().isEmpty()) {
            consolePainter.paint(this);
        } else {
            if (inputStream != null) {
                consolePainter.paint(this, inputStream);
            } else if (files.isEmpty() && getText() == null) {
                // Empty text means there is nothing to paint
                consolePainter.paint(this, System.in);
            }

            for (File file : this.getFiles()) {
                try (InputStream fileInputStream = Files.open(file)) {
                    consolePainter.paint(this, fileInputStream);
                } catch (IOException e) {
                    throw new IllegalStateException(e.getMessage(), e);
                }
            }
        }
    }

    public void cat(String text) {
        setText(text);
        cat();
    }

    public static LolCatBuilder builder() {
        return new LolCatBuilder();
    }

    public static final class LolCatBuilder {

        private final Lol lol;

        public LolCatBuilder() {
            lol = new Lol();
        }

        public LolCatBuilder animate() {
            lol.setAnimate(true);
            if (!lol.block) {
                lol.consolePainter = new AnimatedConsolePainter(lol.consolePrinter);
            }
            return this;
        }

        /**
         * Animates all of the input at once, instead of line by line.
         */
        public LolCatBuilder block() {
            lol.block = true;
            lol.setAnimate(true);
            lol.consolePainter = new BlockAnimatedConsolePainter(lol.consolePrinter);
            return this;
        }

        public LolCatBuilder palette(Palette palette) {
            lol.setPalette(palette);
            return this;
        }

        public LolCatBuilder angle(Double angle) {
            lol.setAngle(angle);
            return this;
        }

        public LolCatBuilder text(String text) {
            lol.setText(text);
            return this;
        }

        public LolCatBuilder seed(Integer seed) {
            lol.setSeed(seed);
            return this;
        }

        public LolCatBuilder speed(Double speed) {
            lol.setSpeed(speed);
            return this;
        }

        public LolCatBuilder spread(Double spread) {
            lol.setSpread(spread);
            return this;
        }

        public LolCatBuilder duration(Integer duration) {
            lol.setDuration(duration);
            return this;
        }

        public LolCatBuilder file(File file) {
            lol.addToFiles(file);
            return this;
        }

        public LolCatBuilder frequency(Double frequency) {
            lol.setFrequency(frequency);
            return this;
        }

        public LolCatBuilder inputStream(InputStream inputStream) {
            lol.setInputStream(inputStream);
            return this;
        }

        public LolCatBuilder output(PrintStream output) {
            lol.setOutput(output);
            return this;
        }

        public LolCatBuilder invert() {
            lol.setInvert(true);
            return this;
        }

        public LolCatBuilder truecolor() {
            lol.setTruecolor(true);
            return this;
        }

        public LolCatBuilder force() {
            lol.setForce(true);
            return this;
        }

        public Lol build() {
            return lol;
        }
    }
}
