package com.github.jamesnetherton.lolcat4j.internal.console;

import com.github.jamesnetherton.lolcat4j.Lol;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;

/**
 * Animates all of the input at once. Where the input is taller than the terminal, only the last screenful is animated,
 * as the cursor cannot be moved back to lines which have scrolled out of view.
 */
public class BlockAnimatedConsolePainter extends ConsolePainter {

    private final IntSupplier terminalRows;
    private final List<Line> lines = new ArrayList<>();
    private Lol lol;

    public BlockAnimatedConsolePainter(ConsolePrinter consolePrinter) {
        this(consolePrinter, Terminal::rows);
    }

    BlockAnimatedConsolePainter(ConsolePrinter consolePrinter, IntSupplier terminalRows) {
        super(consolePrinter);
        this.terminalRows = terminalRows;
    }

    @Override
    protected void output(Lol lol, ColorSeed seed, String line) {
        this.lol = lol;
        seed.increment();
        lines.add(new Line(line.replaceAll("\r?\n$", ""), line.endsWith("\n"), offset(lol, seed)));
    }

    @Override
    protected void beforePainting() {
        lines.clear();
        consolePrinter.hideCursor();
    }

    @Override
    protected void afterPainting() {
        if (lines.isEmpty()) {
            consolePrinter.showCursor();
            return;
        }

        // One row is left spare, so that the screen does not scroll while animating
        int height = Math.max(1, terminalRows.getAsInt() - 1);
        int firstAnimated = Math.max(0, lines.size() - height);
        // Earlier lines are written at once, colored as they would be at the end of the animation
        draw(lines.subList(0, firstAnimated), frames(), true);
        if (firstAnimated < lines.size()) {
            animate(lines.subList(firstAnimated, lines.size()));
        }
        consolePrinter.showCursor();
    }

    private int frames() {
        return Math.max(1, lol.getDuration());
    }

    private void animate(List<Line> block) {
        int frames = frames();
        // While animating, long lines are cut off so that every line takes up exactly one row
        consolePrinter.disableLineWrap();
        for (int frame = 1; frame < frames; frame++) {
            draw(block, frame, false);
            consolePrinter.flush();
            try {
                Thread.sleep((long) ((1.0 / lol.getSpeed()) * 1000));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                consolePrinter.enableLineWrap();
                return;
            }
            consolePrinter.cursorToStartOfBlock(block.size());
        }

        // The last frame is written normally, to show long lines in full
        consolePrinter.enableLineWrap();
        draw(block, frames, true);
        consolePrinter.flush();
    }

    private void draw(List<Line> block, int frame, boolean last) {
        for (int i = 0; i < block.size(); i++) {
            Line line = block.get(i);
            String text = line.text;
            if (frame > 1) {
                // Sequences which erase or shift text must not be repeated on every frame
                text = text.replaceAll("\\x1B\\[[0-?]*[@JKPX]", "");
            }
            printColorized(lol, line.offset + (frame * lol.getSpread()), text);

            boolean endOfBlock = i == block.size() - 1;
            if (!endOfBlock || (last && line.terminated)) {
                consolePrinter.printNewLine();
            }
        }
    }

    private static final class Line {
        private final String text;
        private final boolean terminated;
        private final double offset;

        private Line(String text, boolean terminated, double offset) {
            this.text = text;
            this.terminated = terminated;
            this.offset = offset;
        }
    }
}
