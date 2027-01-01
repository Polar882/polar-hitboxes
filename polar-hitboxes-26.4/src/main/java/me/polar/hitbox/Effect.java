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
    ROSE("Rose", 0xFF4D6D, 0xFF8FA3, 0xFFCCD5, 0xFF8FA3),
    LEMON("Lemon", 0xFFF75E, 0xFFE94E, 0xFFFDD0, 0xFFE94E),
    LIME("Lime", 0x70E000, 0xCCFF33, 0x38B000, 0xCCFF33),
    MINT("Mint", 0xB7F5D8, 0x5EEAD4, 0xE6FFF7, 0x5EEAD4),
    PEACH("Peach", 0xFFB385, 0xFFD6BA, 0xFF8C69, 0xFFD6BA),
    LAVENDER("Lavender", 0xC8B6FF, 0xE7C6FF, 0xB8C0FF, 0xE7C6FF),
    CHERRY("Cherry", 0x6A040F, 0xD00000, 0xFF5C8A, 0xD00000),
    EMBER("Ember", 0x370617, 0x9D0208, 0xF48C06, 0x9D0208),
    ARCTIC("Arctic", 0xFFFFFF, 0xCAF0F8, 0x00B4D8, 0xCAF0F8),
    CORAL("Coral", 0xFF6B6B, 0xFFA07A, 0x4ECDC4, 0xFFA07A),
    CYBER("Cyber", 0xFCEE09, 0x00F0FF, 0x101010, 0x00F0FF),
    VAPORWAVE("Vaporwave", 0xFF71CE, 0x01CDFE, 0x05FFA1, 0xB967FF),
    EMERALD("Emerald", 0x004B23, 0x00A86B, 0x9EF01A, 0x00A86B),
    RUBY("Ruby", 0x4A0010, 0xC9184A, 0xFF758F, 0xC9184A),
    SAPPHIRE("Sapphire", 0x03045E, 0x0096C7, 0x90E0EF, 0x0096C7),
    AMETHYST("Amethyst", 0x3C096C, 0x9D4EDD, 0xE0AAFF, 0x9D4EDD),
    MELON("Melon", 0x2D6A4F, 0x95D5B2, 0xFF4D6D, 0xFFB3C1),
    SPOOKY("Spooky", 0xFF7B00, 0x1A0033, 0x7B2CBF, 0x1A0033),
    SHADOW("Shadow", 0x000000, 0x2B2D42, 0x8D99AE, 0x2B2D42),
    RAINBOW("Rainbow", 0xFF0000, 0xFF9900, 0xFFEE00, 0x00DD44, 0x0099FF, 0x8833FF),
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
