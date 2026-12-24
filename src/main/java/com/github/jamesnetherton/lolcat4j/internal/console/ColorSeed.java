package com.github.jamesnetherton.lolcat4j.internal.console;

import java.util.Random;

class ColorSeed {
    private final int start;
    private int seedValue;

    ColorSeed(int initialValue) {
        if (initialValue == 0) {
            seedValue = new Random().nextInt(256);
        } else {
            this.seedValue = initialValue + 1;
        }
        start = seedValue;
    }

    public void increment() {
        seedValue += 1;
    }

    public int getStart() {
        return start;
    }

    public int getValue() {
        return seedValue;
    }
}
