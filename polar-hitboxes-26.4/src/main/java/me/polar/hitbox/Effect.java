package me.polar.hitbox;

public enum Effect {
    NONE("None"),
    CHROMA("Chroma"),
    FIRE("Fire"),
    FIZZY("Fizzy Pop");

    public final String label;

    Effect(String label) {
        this.label = label;
    }

    public Effect next() {
        return values()[(ordinal() + 1) % values().length];
    }

    int rgb(int base, double time, double height) {
        return switch (this) {
            case NONE -> base;
            case CHROMA -> Colors.hsv((float) (time * 0.25 % 1), 1, 1);
            case FIRE -> fire(time, height);
            case FIZZY -> Colors.mix(0x7FD4FF, 0xFF7FD0, (Math.sin(time * 2) + 1) / 2);
        };
    }

    private static int fire(double time, double height) {
        double flicker = Math.sin(height * 9 - time * 6) * 0.18 + Math.sin(height * 23 - time * 11) * 0.1;
        double heat = Math.clamp(height + flicker, 0.0, 1.0);
        return heat < 0.5
                ? Colors.mix(0xFFE14D, 0xFF7A00, heat * 2)
                : Colors.mix(0xFF7A00, 0xD91A00, heat * 2 - 1);
    }
}
