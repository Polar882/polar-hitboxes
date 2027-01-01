package me.polar.hitbox;

public enum Effect {
    STATIC("Static"),
    CHROMA("Chroma"),
    FIRE("Fire"),
    FIZZY("Fizzy Pop"),
    ICE("Ice", 0xF0FCFF, 0x8FE3FF, 0x2F8CFF, 0x8FE3FF),
    MIAMI("Miami", 0xFF2A9D, 0xB14CFF, 0x00E5FF, 0xB14CFF),
    OCEAN("Ocean", 0x002FA7, 0x0077C8, 0x00C2B8, 0x7CF5E0),
    TOXIC("Toxic", 0x39FF14, 0xD4FF00, 0x39FF14, 0x0B7A0B),
    GALAXY("Galaxy", 0x3A0CA3, 0x7209B7, 0xF72585, 0x4361EE),
    SUNSET("Sunset", 0xFFD166, 0xFF7B54, 0xE8487A, 0x6A4C93),
    LAVA("Lava", 0x3B0000, 0xC1121F, 0xFF6B00, 0xC1121F),
    AURORA("Aurora", 0x00FF9C, 0x00B8FF, 0x8A2BE2, 0x00B8FF),
    CANDY("Candy", 0xFF9ECD, 0xFFF1F8, 0x9ED8FF, 0xFFF1F8),
    FOREST("Forest", 0x0B3D20, 0x2E8B57, 0xA7D129, 0x2E8B57),
    GOLD("Gold", 0x8A5A00, 0xFFC300, 0xFFF3B0, 0xFFC300),
    NEON("Neon", 0xFF00E6, 0x00FFF0, 0xFAFF00, 0x00FFF0),
    BLOOD("Blood", 0x2B0000, 0x8B0000, 0xFF1F1F, 0x8B0000),
    MONO("Mono", 0xFFFFFF, 0x777777, 0x222222, 0x777777),
    CUSTOM("Custom");

    public final String label;
    private final int[] palette;

    Effect(String label, int... palette) {
        this.label = label;
        this.palette = palette;
    }

    public boolean flows() {
        return this == FIRE || this == CUSTOM || palette.length > 0;
    }

    public static double clock(float speed) {
        return System.currentTimeMillis() % 1_000_000 / 1000.0 * speed;
    }

    public int rgb(int base, int[] custom, double time, double height) {
        return switch (this) {
            case STATIC -> base;
            case CHROMA -> Colors.hsv((float) (time * 0.25 % 1), 1, 1);
            case FIRE -> fire(time, height);
            case FIZZY -> Colors.mix(0x7FD4FF, 0xFF7FD0, (Math.sin(time * 2) + 1) / 2);
            case CUSTOM -> custom == null || custom.length == 0 ? base : gradient(custom, height * 0.8 - time * 0.3);
            default -> gradient(palette, height * 0.8 - time * 0.3);
        };
    }

    private static int gradient(int[] colors, double phase) {
        double position = (phase - Math.floor(phase)) * colors.length;
        int index = (int) position % colors.length;
        return Colors.mix(colors[index], colors[(index + 1) % colors.length], position - (int) position);
    }

    private static int fire(double time, double height) {
        double flicker = Math.sin(height * 9 - time * 6) * 0.18 + Math.sin(height * 23 - time * 11) * 0.1;
        double heat = Math.clamp(height + flicker, 0.0, 1.0);
        return heat < 0.5
                ? Colors.mix(0xFFE14D, 0xFF7A00, heat * 2)
                : Colors.mix(0xFF7A00, 0xD91A00, heat * 2 - 1);
    }
}
