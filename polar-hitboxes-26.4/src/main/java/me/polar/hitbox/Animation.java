package me.polar.hitbox;

public enum Animation {
    FLOW("Flow"),
    CYCLE("Color cycle"),
    PULSE("Pulse"),
    STILL("Still gradient"),
    BOUNCE("Bounce"),
    STRIPES("Stripes"),
    BLINK("Blink"),
    SPARKLE("Sparkle");

    public final String label;

    Animation(String label) {
        this.label = label;
    }

    public Animation next() {
        return values()[(ordinal() + 1) % values().length];
    }

    int rgb(int[] colors, double time, double height) {
        return switch (this) {
            case FLOW -> loop(colors, height * 0.8 - time * 0.3);
            case CYCLE -> loop(colors, time * 0.25);
            case PULSE -> Colors.mix(0, loop(colors, time * 0.1), 0.35 + 0.65 * (Math.sin(time * 3) + 1) / 2);
            case STILL -> blend(colors, height);
            case BOUNCE -> blend(colors, height + Math.sin(time * 1.5) * 0.6);
            case STRIPES -> colors[Math.floorMod((int) Math.floor(height * colors.length * 2 - time * 2), colors.length)];
            case BLINK -> colors[(int) (time * 2) % colors.length];
            case SPARKLE -> sparkle(blend(colors, height), time, height);
        };
    }

    static int loop(int[] colors, double phase) {
        double position = (phase - Math.floor(phase)) * colors.length;
        int index = (int) position % colors.length;
        return Colors.mix(colors[index], colors[(index + 1) % colors.length], position - (int) position);
    }

    private static int blend(int[] colors, double amount) {
        double position = Math.clamp(amount, 0.0, 1.0) * (colors.length - 1);
        int index = Math.min((int) position, Math.max(0, colors.length - 2));
        return Colors.mix(colors[index], colors[Math.min(index + 1, colors.length - 1)], position - index);
    }

    private static int sparkle(int color, double time, double height) {
        double noise = Math.sin((int) (height * 24) * 12.9898 + (int) (time * 8) * 78.233) * 43758.5453;
        return noise - Math.floor(noise) > 0.86 ? Colors.mix(color, 0xFFFFFF, 0.85) : color;
    }
}
