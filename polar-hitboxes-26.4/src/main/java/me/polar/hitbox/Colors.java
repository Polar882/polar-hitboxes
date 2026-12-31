package me.polar.hitbox;

public final class Colors {
    private Colors() {
    }

    public static int hsv(float hue, float saturation, float value) {
        return (channel(5, hue, saturation, value) << 16)
                | (channel(3, hue, saturation, value) << 8)
                | channel(1, hue, saturation, value);
    }

    private static int channel(int offset, float hue, float saturation, float value) {
        float k = (offset + hue * 6) % 6;
        float amount = Math.max(0, Math.min(1, Math.min(k, 4 - k)));
        return Math.round((value - value * saturation * amount) * 255);
    }

    public static float[] toHsv(int rgb) {
        float r = ((rgb >> 16) & 0xFF) / 255f;
        float g = ((rgb >> 8) & 0xFF) / 255f;
        float b = (rgb & 0xFF) / 255f;
        float max = Math.max(r, Math.max(g, b));
        float range = max - Math.min(r, Math.min(g, b));

        float hue = 0;
        if (range > 0) {
            if (max == r) {
                hue = (g - b) / range;
            } else if (max == g) {
                hue = (b - r) / range + 2;
            } else {
                hue = (r - g) / range + 4;
            }
            hue = (hue / 6 + 1) % 1;
        }
        return new float[]{hue, max == 0 ? 0 : range / max, max};
    }

    static int mix(int from, int to, double amount) {
        int result = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = (from >> shift) & 0xFF;
            int b = (to >> shift) & 0xFF;
            result |= (int) Math.round(a + (b - a) * amount) << shift;
        }
        return result;
    }
}
