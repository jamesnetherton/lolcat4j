package com.github.jamesnetherton.lolcat4j;

/**
 * The set of colors to cycle through.
 */
public enum Palette {
    RAINBOW,
    PASTEL,
    NEON(0xFF00C8, 0x00FFFF, 0x39FF14, 0xFFFF00),
    FIRE(0xB40000, 0xFF5000, 0xFFBE00, 0xFFF050, 0xFFBE00, 0xFF5000);

    // Colors to blend between. Palettes without any are generated from sine waves.
    private final int[] stops;

    Palette(int... stops) {
        this.stops = stops;
    }

    /**
     * Returns the red, green and blue values at a point in the cycle, which repeats every 2 * PI.
     */
    public int[] color(double phase) {
        if (this == RAINBOW) {
            return wave(phase, 127, 128);
        }
        if (this == PASTEL) {
            return wave(phase, 55, 200);
        }

        double cycle = phase / (2 * Math.PI);
        double position = (cycle - Math.floor(cycle)) * stops.length;
        int index = (int) position % stops.length;
        double blend = position - Math.floor(position);
        int from = stops[index];
        int to = stops[(index + 1) % stops.length];

        int[] rgb = new int[3];
        for (int i = 0; i < 3; i++) {
            int shift = 16 - (8 * i);
            int start = (from >> shift) & 0xFF;
            int end = (to >> shift) & 0xFF;
            rgb[i] = (int) (start + ((end - start) * blend));
        }
        return rgb;
    }

    private static int[] wave(double phase, int amplitude, int middle) {
        return new int[]{
            (int) (Math.sin(phase) * amplitude + middle),
            (int) (Math.sin(phase + 2 * Math.PI / 3) * amplitude + middle),
            (int) (Math.sin(phase + 4 * Math.PI / 3) * amplitude + middle)
        };
    }
}
