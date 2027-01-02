package me.polar.hitbox.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

final class Smooth {
    private Smooth() {
    }

    private static int guiScale() {
        return Math.max(1, (int) Math.round((double) Minecraft.getInstance().getWindow().getGuiScale()));
    }

    private static int shade(int color, double amount) {
        return (int) Math.round((color >>> 24) * Math.clamp(amount, 0.0, 1.0)) << 24 | color & 0xFFFFFF;
    }

    static void line(GuiGraphicsExtractor graphics, float[] from, float[] to, float thickness, int color) {
        int scale = guiScale();
        boolean steep = Math.abs(to[1] - from[1]) > Math.abs(to[0] - from[0]);
        int major = steep ? 1 : 0;
        float[] start = from[major] <= to[major] ? from : to;
        float[] end = start == from ? to : from;

        double a0 = start[major] * scale;
        double a1 = end[major] * scale;
        double b0 = start[1 - major] * scale;
        double b1 = end[1 - major] * scale;
        if (a1 - a0 < 0.001) {
            return;
        }
        double slope = (b1 - b0) / (a1 - a0);
        double half = Math.max(1, thickness * scale) / 2 * Math.sqrt(1 + slope * slope);

        graphics.pose().pushMatrix();
        graphics.pose().scale(1f / scale, 1f / scale);

        int first = (int) Math.ceil(a0 - 0.5);
        int last = (int) Math.ceil(a1 - 0.5);
        int runStart = first;
        double runTop = 0;
        for (int i = first; i <= last; i++) {
            double top = i < last ? Math.round((b0 + slope * (i + 0.5 - a0) - half) * 4) / 4.0 : Double.NaN;
            if (i == first) {
                runTop = top;
            } else if (top != runTop) {
                span(graphics, steep, runStart, i, runTop, runTop + half * 2, color);
                runStart = i;
                runTop = top;
            }
        }
        graphics.pose().popMatrix();
    }

    private static void span(GuiGraphicsExtractor graphics, boolean steep, int a0, int a1,
                             double top, double bottom, int color) {
        int solidTop = (int) Math.ceil(top);
        int solidBottom = (int) Math.floor(bottom);
        block(graphics, steep, a0, a1, solidTop, solidBottom, color);
        if (solidTop > top) {
            block(graphics, steep, a0, a1, solidTop - 1, solidTop, shade(color, solidTop - top));
        }
        if (bottom > solidBottom) {
            block(graphics, steep, a0, a1, solidBottom, solidBottom + 1, shade(color, bottom - solidBottom));
        }
    }

    private static void block(GuiGraphicsExtractor graphics, boolean steep, int a0, int a1, int b0, int b1,
                              int color) {
        if (b1 <= b0) {
            return;
        }
        if (steep) {
            graphics.fill(b0, a0, b1, a1, color);
        } else {
            graphics.fill(a0, b0, a1, b1, color);
        }
    }

    static void disc(GuiGraphicsExtractor graphics, float[] at, float thickness, int color) {
        int scale = guiScale();
        double radius = thickness * scale / 2;
        double x = at[0] * scale;
        double y = at[1] * scale;

        graphics.pose().pushMatrix();
        graphics.pose().scale(1f / scale, 1f / scale);
        for (int row = (int) Math.floor(y - radius); row < Math.ceil(y + radius); row++) {
            double dy = row + 0.5 - y;
            if (Math.abs(dy) >= radius) {
                continue;
            }
            double reach = Math.sqrt(radius * radius - dy * dy);
            row(graphics, row, x - reach, x + reach, color);
        }
        graphics.pose().popMatrix();
    }

    private static void row(GuiGraphicsExtractor graphics, int row, double left, double right, int color) {
        int solidLeft = (int) Math.ceil(left);
        int solidRight = (int) Math.floor(right);
        if (solidRight > solidLeft) {
            graphics.fill(solidLeft, row, solidRight, row + 1, color);
        }
        if (solidLeft > left) {
            graphics.fill(solidLeft - 1, row, solidLeft, row + 1, shade(color, solidLeft - left));
        }
        if (right > solidRight && solidRight >= solidLeft) {
            graphics.fill(solidRight, row, solidRight + 1, row + 1, shade(color, right - solidRight));
        }
    }

    static void panel(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int radius,
                      int fill, int outline) {
        int scale = guiScale();
        int width = w * scale;
        int height = h * scale;
        int round = radius * scale;
        int edge = outline == 0 ? 0 : scale;

        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(1f / scale, 1f / scale);
        for (int row = 0; row < height; row++) {
            double outer = inset(round, row, height);
            if (edge == 0) {
                row(graphics, row, outer, width - outer, fill);
            } else if (row < edge || row >= height - edge) {
                row(graphics, row, outer, width - outer, outline);
            } else {
                int inner = edge + (int) Math.round(inset(round - edge, row - edge, height - edge * 2));
                row(graphics, row, outer, inner, outline);
                graphics.fill(inner, row, width - inner, row + 1, fill);
                row(graphics, row, width - inner, width - outer, outline);
            }
        }
        graphics.pose().popMatrix();
    }

    private static double inset(int radius, int row, int height) {
        double dy = 0;
        if (row < radius) {
            dy = radius - row - 0.5;
        } else if (row >= height - radius) {
            dy = row + 0.5 - (height - radius);
        }
        return radius - Math.sqrt((double) radius * radius - dy * dy);
    }
}
