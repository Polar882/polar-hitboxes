package me.polar.hitbox.gui;

import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

class PlayerPreview {
    private static final float SCALE = 3.5f;
    private static final int DETAIL = 8;
    private static final double YAW = Math.toRadians(30);
    private static final double PITCH = Math.toRadians(15);

    private static final float PIXELS_PER_BLOCK = 16 / 0.9375f;
    private static final float HALF_WIDTH = 0.3f * PIXELS_PER_BLOCK;
    private static final float HEIGHT = 1.8f * PIXELS_PER_BLOCK;
    private static final float EYES = 1.62f * PIXELS_PER_BLOCK;

    private static final Identifier DIAMOND =
            Identifier.fromNamespaceAndPath("minecraft", "textures/item/diamond.png");

    private CompletableFuture<Optional<PlayerSkin>> lookup;
    private float centerX;
    private float feetY;

    private record Part(float x, float y, float z, int w, int h, int d, int u, int v, float inflate) {
    }

    private PlayerSkin skin() {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            return client.player.getSkin();
        }
        if (lookup == null) {
            lookup = client.getSkinManager().get(client.getGameProfile());
        }
        return lookup.getNow(Optional.empty())
                .orElseGet(() -> DefaultPlayerSkin.get(client.getGameProfile().id()));
    }

    void draw(GuiGraphicsExtractor graphics, int centerX, int feetY, HitboxConfig.Line box, HitboxConfig.Line look) {
        this.centerX = centerX;
        this.feetY = feetY;

        if (box != null) {
            box(graphics, box, true, HALF_WIDTH, HEIGHT);
        }
        player(graphics);
        if (box != null) {
            box(graphics, box, false, HALF_WIDTH, HEIGHT);
        }
        if (look != null) {
            direction(graphics, look);
        }
    }

    void drawItem(GuiGraphicsExtractor graphics, int centerX, int feetY, HitboxConfig.Line style, float size) {
        this.centerX = centerX;
        this.feetY = feetY;
        float half = 0.125f * PIXELS_PER_BLOCK * size;

        if (style != null) {
            box(graphics, style, true, half, half * 2);
        }
        diamond(graphics, size);
        if (style != null) {
            box(graphics, style, false, half, half * 2);
        }
    }

    private void diamond(GuiGraphicsExtractor graphics, float size) {
        double time = System.currentTimeMillis() % 1_000_000 / 1000.0;
        float half = 0.25f * PIXELS_PER_BLOCK * size;
        float middle = (0.2f + 0.05f * (float) Math.sin(time * 2)) * PIXELS_PER_BLOCK * size;
        float x = half * (float) Math.cos(time);
        float z = half * (float) Math.sin(time);

        float[] topLeft = project(-x, middle + half, z);
        float[] topRight = project(x, middle + half, -z);
        float[] bottomLeft = project(-x, middle - half, z);
        if (topRight[0] < topLeft[0]) {
            topLeft = project(x, middle + half, -z);
            topRight = project(-x, middle + half, z);
            bottomLeft = project(x, middle - half, -z);
        }

        int pixels = 16 * DETAIL;
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.mul(new Matrix3x2f(
                (topRight[0] - topLeft[0]) / pixels, (topRight[1] - topLeft[1]) / pixels,
                (bottomLeft[0] - topLeft[0]) / pixels, (bottomLeft[1] - topLeft[1]) / pixels,
                topLeft[0], topLeft[1]));
        graphics.blit(GuiPipeline.TEXTURED, DIAMOND, 0, 0, 0, 0, pixels, pixels, pixels, pixels);
        pose.popMatrix();
    }

    private void player(GuiGraphicsExtractor graphics) {
        PlayerSkin skin = skin();
        Identifier texture = skin.body().texturePath();
        int arm = skin.model().name().equals("SLIM") ? 3 : 4;

        List<Part[]> parts = new ArrayList<>();
        parts.add(new Part[]{new Part(-4, 24, -4, 8, 8, 8, 0, 0, 0), new Part(-4, 24, -4, 8, 8, 8, 32, 0, 0.5f)});
        parts.add(new Part[]{new Part(-4, 12, -2, 8, 12, 4, 16, 16, 0), new Part(-4, 12, -2, 8, 12, 4, 16, 32, 0.25f)});
        parts.add(new Part[]{new Part(-4 - arm, 12, -2, arm, 12, 4, 40, 16, 0), new Part(-4 - arm, 12, -2, arm, 12, 4, 40, 32, 0.25f)});
        parts.add(new Part[]{new Part(4, 12, -2, arm, 12, 4, 32, 48, 0), new Part(4, 12, -2, arm, 12, 4, 48, 48, 0.25f)});
        parts.add(new Part[]{new Part(-4, 0, -2, 4, 12, 4, 0, 16, 0), new Part(-4, 0, -2, 4, 12, 4, 0, 32, 0.25f)});
        parts.add(new Part[]{new Part(0, 0, -2, 4, 12, 4, 16, 48, 0), new Part(0, 0, -2, 4, 12, 4, 0, 48, 0.25f)});
        parts.sort(Comparator.comparingDouble(p -> depth(p[0])));

        for (Part[] layers : parts) {
            for (Part part : layers) {
                cuboid(graphics, texture, part);
            }
        }
    }

    private void cuboid(GuiGraphicsExtractor graphics, Identifier texture, Part p) {
        float x0 = p.x - p.inflate;
        float x1 = p.x + p.w + p.inflate;
        float y0 = p.y - p.inflate;
        float y1 = p.y + p.h + p.inflate;
        float z0 = p.z - p.inflate;
        float z1 = p.z + p.d + p.inflate;

        face(graphics, texture, p.u, p.v + p.d, p.d, p.h,
                project(x0, y1, z0), project(x0, y1, z1), project(x0, y0, z0));
        face(graphics, texture, p.u + p.d, p.v + p.d, p.w, p.h,
                project(x0, y1, z1), project(x1, y1, z1), project(x0, y0, z1));
        face(graphics, texture, p.u + p.d, p.v, p.w, p.d,
                project(x0, y1, z0), project(x1, y1, z0), project(x0, y1, z1));
    }

    private void face(GuiGraphicsExtractor graphics, Identifier texture, int u, int v, int w, int h,
                      float[] topLeft, float[] topRight, float[] bottomLeft) {
        int width = w * DETAIL;
        int height = h * DETAIL;
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.mul(new Matrix3x2f(
                (topRight[0] - topLeft[0]) / width, (topRight[1] - topLeft[1]) / width,
                (bottomLeft[0] - topLeft[0]) / height, (bottomLeft[1] - topLeft[1]) / height,
                topLeft[0], topLeft[1]));
        graphics.blit(GuiPipeline.TEXTURED, texture, 0, 0, u * DETAIL, v * DETAIL, width, height,
                64 * DETAIL, 64 * DETAIL);
        pose.popMatrix();
    }

    private void box(GuiGraphicsExtractor graphics, HitboxConfig.Line style, boolean behind,
                     float halfWidth, float boxHeight) {
        float[] xs = {-halfWidth, halfWidth};
        float[] ys = {0, boxHeight};
        float[] zs = {-halfWidth, halfWidth};
        int segments = style.effect().flows() ? 32 : 1;
        float thickness = style.width() / 2;

        for (int a = 0; a < 8; a++) {
            for (int bit = 1; bit < 8; bit <<= 1) {
                int b = a | bit;
                boolean hidden = a == 1 || b == 1;
                if (b == a || hidden != behind) {
                    continue;
                }
                float[] from = {xs[a & 1], ys[(a >> 1) & 1], zs[(a >> 2) & 1]};
                float[] to = {xs[b & 1], ys[(b >> 1) & 1], zs[(b >> 2) & 1]};
                int parts = bit == 2 ? segments : 1;

                for (int i = 0; i < parts; i++) {
                    float start = i / (float) parts;
                    float end = (i + 1) / (float) parts;
                    double height = bit == 2 ? (start + end) / 2 : (a >> 1) & 1;
                    line(graphics,
                            project(mix(from[0], to[0], start), mix(from[1], to[1], start), mix(from[2], to[2], start)),
                            project(mix(from[0], to[0], end), mix(from[1], to[1], end), mix(from[2], to[2], end)),
                            thickness, style.argb(height));
                }
                corner(graphics, project(from[0], from[1], from[2]), thickness, style.argb((a >> 1) & 1));
                corner(graphics, project(to[0], to[1], to[2]), thickness, style.argb((b >> 1) & 1));
            }
        }
    }

    private void corner(GuiGraphicsExtractor graphics, float[] at, float thickness, int color) {
        if (thickness <= 0.75f) {
            return;
        }
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(at[0], at[1]);
        pose.scale(1f / DETAIL, 1f / DETAIL);
        int half = Math.round(thickness * DETAIL / 2);
        graphics.fill(-half, -half, half, half, color);
        pose.popMatrix();
    }

    private static float mix(float from, float to, float amount) {
        return from + (to - from) * amount;
    }

    private void direction(GuiGraphicsExtractor graphics, HitboxConfig.Line style) {
        HitboxConfig config = HitboxConfig.get();
        float length = Math.min(config.directionLength, 2.5f) * PIXELS_PER_BLOCK;
        float[] start = project(0, EYES, 0);
        float[] end = project(0, EYES, length);
        float thickness = style.width() / 2;
        int color = style.argb(0.6);
        line(graphics, start, end, thickness, color);

        if (config.arrowHead) {
            double angle = Math.atan2(end[1] - start[1], end[0] - start[0]);
            for (double side : new double[]{-0.5, 0.5}) {
                float[] tip = {
                        end[0] - (float) Math.cos(angle + side) * 9,
                        end[1] - (float) Math.sin(angle + side) * 9
                };
                line(graphics, end, tip, thickness, color);
            }
        }
    }

    private void line(GuiGraphicsExtractor graphics, float[] from, float[] to, float thickness, int color) {
        float dx = to[0] - from[0];
        float dy = to[1] - from[1];
        int length = Math.round((float) Math.hypot(dx, dy) * DETAIL);
        int thick = Math.max(DETAIL / 2, Math.round(thickness * DETAIL));

        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(from[0], from[1]);
        pose.rotate((float) Math.atan2(dy, dx));
        pose.scale(1f / DETAIL, 1f / DETAIL);
        graphics.fill(0, -thick / 2, length, thick - thick / 2, color);
        pose.popMatrix();
    }

    private static double depth(Part p) {
        double x = p.x + p.w / 2.0;
        double y = p.y + p.h / 2.0;
        double z = p.z + p.d / 2.0;
        return y * Math.sin(PITCH) + (z * Math.cos(YAW) - x * Math.sin(YAW)) * Math.cos(PITCH);
    }

    private float[] project(float x, float y, float z) {
        double turnedX = x * Math.cos(YAW) + z * Math.sin(YAW);
        double turnedZ = z * Math.cos(YAW) - x * Math.sin(YAW);
        double tiltedY = y * Math.cos(PITCH) - turnedZ * Math.sin(PITCH);
        return new float[]{
                centerX + (float) turnedX * SCALE,
                feetY - (float) tiltedY * SCALE
        };
    }
}
