package me.polar.hitbox;

public enum Effect {
    STATIC("Static"),
    CHROMA("Chroma"),
    RAINBOW("Rainbow", 0xFF0000, 0xFF9900, 0xFFEE00, 0x00DD44, 0x0099FF, 0x8833FF),
    FIRE("Fire"),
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
    POLICE("Police", Animation.BLINK, 0x1565FF, 0xFF1F1F),
    DISCO("Disco", Animation.BLINK, 0xFF00E6, 0x00E5FF, 0xFFEE00, 0x39FF14),
    CANDYCANE("Candy Cane", Animation.STRIPES, 0xFF1F3D, 0xFFFFFF),
    BEE("Bee", Animation.STRIPES, 0xFFD000, 0x151515),
    TIGER("Tiger", Animation.STRIPES, 0xFF7A00, 0x1A0E00),
    ZEBRA("Zebra", Animation.STRIPES, 0xFFFFFF, 0x111111),
    STARDUST("Stardust", Animation.SPARKLE, 0x1B1F5E, 0x6A4CCF),
    SNOW("Snow", Animation.SPARKLE, 0x9FD8FF, 0xE8F7FF),
    MAGIC("Magic", Animation.SPARKLE, 0x7B2CBF, 0xFF5CCB),
    HEARTBEAT("Heartbeat", Animation.PULSE, 0xFF0033, 0xFF4D6D),
    GHOST("Ghost", Animation.PULSE, 0xDDE7FF, 0xFFFFFF),
    POISON("Poison", Animation.PULSE, 0x5CFF3B, 0x9B30FF),
    DREAM("Dream", Animation.CYCLE, 0xFFB7D5, 0xB7D4FF, 0xC9FFD5, 0xFFF3B0),
    SEASONS("Seasons", Animation.CYCLE, 0x6BD66B, 0xFFD23F, 0xE8702A, 0x9AD9FF),
    PLASMA("Plasma", Animation.BOUNCE, 0x3A00FF, 0xFF00C8, 0xFFB300),
    LASER("Laser", Animation.BOUNCE, 0x00FF66, 0x003311),
    TWILIGHT("Twilight", Animation.STILL, 0x120A3A, 0x7B3FA0, 0xFF9E7A),
    HORIZON("Horizon", Animation.STILL, 0xFF8A3D, 0xFFE29A, 0x4FB6FF),
    CUSTOM("Custom");

    public final String label;
    private final int[] palette;
    private final Animation motion;

    Effect(String label, int... palette) {
        this(label, Animation.FLOW, palette);
    }

    Effect(String label, Animation motion, int... palette) {
        this.motion = motion;
        this.label = label;
        this.palette = palette;
    }

    public boolean flows() {
        return this == FIRE || this == CUSTOM || palette.length > 0;
    }

    public static double clock(float speed) {
        return System.currentTimeMillis() % 1_000_000 / 1000.0 * speed;
    }

    public int rgb(int base, int[] custom, Animation animation, double time, double height) {
        return switch (this) {
            case STATIC -> base;
            case CHROMA -> Colors.hsv((float) (time * 0.25 % 1), 1, 1);
            case FIRE -> fire(time, height);
            case CUSTOM -> custom == null || custom.length == 0
                    ? base
                    : (animation == null ? Animation.FLOW : animation).rgb(custom, time, height);
            default -> motion.rgb(palette, time, height);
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
