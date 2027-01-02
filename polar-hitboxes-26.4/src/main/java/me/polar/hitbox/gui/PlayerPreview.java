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
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

class PlayerPreview {
    private static final float SCALE = 3.5f;
    private static final int DETAIL = 8;
    private static final double YAW = Math.toRadians(30);
    private static final double PITCH = Math.toRadians(15);

    private static final float PIXELS_PER_BLOCK = 16 / 0.9375f;
    private static final float HALF_WIDTH = 0.3f * PIXELS_PER_BLOCK;
    private static final float HEIGHT = 1.8f * PIXELS_PER_BLOCK;
    private static final float EYES = 1.62f * PIXELS_PER_BLOCK;

    private static final String[] BLOCKS = {
            "stone", "cobblestone", "dirt", "oak_planks", "cherry_planks", "bricks", "obsidian", "netherrack",
            "glowstone", "sponge", "bedrock", "end_stone", "blue_ice", "iron_block", "gold_block",
            "diamond_block", "emerald_block", "lapis_block", "redstone_block", "amethyst_block"
    };
    private static Identifier block = blockTexture("diamond_block");

    private CompletableFuture<Optional<PlayerSkin>> lookup;
    record Pose(float playerX, float playerY, float playerScale, float playerShown, float dim, float box,
                float look, float itemX, float itemY, float itemSize, float itemShown) {
    }

    private static Pose pose = new Pose(0, 164, SCALE, 1, 0, 0, 0, 46, 164, 1, 0);
    private static long lastFrame;

    private float scale = SCALE;
    private float fade = 1;
    private int tint = -1;
    private float centerX;
    private float feetY;

    private record Part(float x, float y, float z, int w, int h, int d, int u, int v, float inflate) {
    }

    private record Limb(Part base, Part layer, float pivot, int swing) {
    }

    static void shuffleBlock() {
        Identifier previous = block;
        while (block.equals(previous)) {
            block = blockTexture(BLOCKS[ThreadLocalRandom.current().nextInt(BLOCKS.length)]);
        }
    }

    private static Identifier blockTexture(String name) {
        return Identifier.fromNamespaceAndPath("minecraft", "textures/block/" + name + ".png");
    }

    private static double seconds() {
        return System.currentTimeMillis() % 1_000_000 / 1000.0;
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

    static Pose main(HitboxConfig config) {
        boolean boxOn = config.enabled && (config.showPlayers || config.showOwn);
        boolean lookOn = config.enabled && config.showDirection;
        boolean itemOn = config.enabled && config.showItems;
        boolean playerOn = boxOn || lookOn;
        boolean swapped = itemOn && !playerOn;

        return new Pose(swapped ? 52 : 0, 164, swapped ? 2 : SCALE, 1, playerOn ? 0 : 1, boxOn ? 1 : 0,
                lookOn ? 1 : 0, swapped ? 0 : 46, swapped ? 130 : 164, swapped ? 3 : 1, itemOn ? 1 : 0);
    }

    static Pose of(Target target) {
        return switch (target) {
            case BOX -> new Pose(0, 164, SCALE, 1, 0, 1, 0, 90, 164, 1, 0);
            case LOOK -> new Pose(0, 164, SCALE, 1, 0, 0, 1, 90, 164, 1, 0);
            case ITEM -> new Pose(80, 164, 2, 0, 0, 0, 0, 0, 130, 3, 1);
        };
    }

    void draw(GuiGraphicsExtractor graphics, int x, Pose goal, HitboxConfig.Line boxStyle,
              HitboxConfig.Line lookStyle, HitboxConfig.Line itemStyle) {
        long now = System.nanoTime();
        float step = (float) (1 - Math.exp(-Math.min(now - lastFrame, 50_000_000L) / 1.0e9 * 9));
        lastFrame = now;
        pose = new Pose(
                mix(pose.playerX, goal.playerX, step), mix(pose.playerY, goal.playerY, step),
                mix(pose.playerScale, goal.playerScale, step), mix(pose.playerShown, goal.playerShown, step),
                mix(pose.dim, goal.dim, step), mix(pose.box, goal.box, step), mix(pose.look, goal.look, step),
                mix(pose.itemX, goal.itemX, step), mix(pose.itemY, goal.itemY, step),
                mix(pose.itemSize, goal.itemSize, step), mix(pose.itemShown, goal.itemShown, step));

        if (pose.playerShown > 0.02f) {
            this.scale = pose.playerScale * (0.5f + 0.5f * pose.playerShown);
            this.centerX = x + pose.playerX;
            this.feetY = pose.playerY;
            this.fade = pose.box * pose.playerShown;
            int shade = Math.round(255 - 165 * pose.dim);
            int alpha = Math.round((255 - 90 * pose.dim) * pose.playerShown);
            this.tint = alpha << 24 | shade << 16 | shade << 8 | shade;

            if (fade > 0.02f) {
                box(graphics, boxStyle, true, HALF_WIDTH, HEIGHT);
            }
            player(graphics);
            if (fade > 0.02f) {
                box(graphics, boxStyle, false, HALF_WIDTH, HEIGHT);
            }
            if (pose.look * pose.playerShown > 0.02f) {
                this.fade = pose.look * pose.playerShown;
                direction(graphics, lookStyle);
            }
        }

        if (pose.itemShown > 0.02f) {
            this.scale = SCALE;
            this.centerX = x + pose.itemX;
            this.feetY = pose.itemY;
            this.fade = pose.itemShown;
            this.tint = Math.round(255 * pose.itemShown) << 24 | 0xFFFFFF;
            float size = pose.itemSize * (0.4f + 0.6f * pose.itemShown);
            float half = 0.125f * PIXELS_PER_BLOCK * size;

            box(graphics, itemStyle, true, half, half * 2);
            spinningBlock(graphics, size);
            box(graphics, itemStyle, false, half, half * 2);
        }
    }

    private int faded(int argb) {
        return Math.round((argb >>> 24) * fade) << 24 | argb & 0xFFFFFF;
    }

    private void spinningBlock(GuiGraphicsExtractor graphics, float size) {
        double time = seconds();
        float half = 0.125f * PIXELS_PER_BLOCK * size;
        float middle = (0.17f + 0.04f * (float) Math.sin(time * 2)) * PIXELS_PER_BLOCK * size;
        float cos = (float) Math.cos(time);
        float sin = (float) Math.sin(time);
        Vertex vertex = (x, y, z) -> project(x * cos + z * sin, y, z * cos - x * sin);

        int[][] uv = new int[6][];
        Arrays.fill(uv, new int[]{0, 0, 16, 16});
        faces(graphics, block, 16, uv, -half, middle - half, -half, half, middle + half, half, vertex, true);
    }

    private void player(GuiGraphicsExtractor graphics) {
        PlayerSkin skin = skin();
        Identifier texture = skin.body().texturePath();
        int arm = skin.model().name().equals("SLIM") ? 3 : 4;
        double swing = Math.sin(seconds() * 1.6) * Math.toRadians(14);

        List<Limb> limbs = new ArrayList<>();
        limbs.add(new Limb(new Part(-4, 24, -4, 8, 8, 8, 0, 0, 0),
                new Part(-4, 24, -4, 8, 8, 8, 32, 0, 0.5f), 24, 0));
        limbs.add(new Limb(new Part(-4, 12, -2, 8, 12, 4, 16, 16, 0),
                new Part(-4, 12, -2, 8, 12, 4, 16, 32, 0.25f), 24, 0));
        limbs.add(new Limb(new Part(-4 - arm, 12, -2, arm, 12, 4, 40, 16, 0),
                new Part(-4 - arm, 12, -2, arm, 12, 4, 40, 32, 0.25f), 22, 1));
        limbs.add(new Limb(new Part(4, 12, -2, arm, 12, 4, 32, 48, 0),
                new Part(4, 12, -2, arm, 12, 4, 48, 48, 0.25f), 22, -1));
        limbs.add(new Limb(new Part(-4, 0, -2, 4, 12, 4, 0, 16, 0),
                new Part(-4, 0, -2, 4, 12, 4, 0, 32, 0.25f), 12, -1));
        limbs.add(new Limb(new Part(0, 0, -2, 4, 12, 4, 16, 48, 0),
                new Part(0, 0, -2, 4, 12, 4, 0, 48, 0.25f), 12, 1));
        limbs.sort(Comparator.comparingDouble(limb -> depth(limb.base)));

        for (Limb limb : limbs) {
            float cos = (float) Math.cos(swing * limb.swing);
            float sin = (float) Math.sin(swing * limb.swing);
            Vertex vertex = (x, y, z) -> project(x,
                    limb.pivot + (y - limb.pivot) * cos - z * sin,
                    (y - limb.pivot) * sin + z * cos);

            cuboid(graphics, texture, limb.base, vertex);
            cuboid(graphics, texture, limb.layer, vertex);
        }
    }

    private void cuboid(GuiGraphicsExtractor graphics, Identifier texture, Part p, Vertex vertex) {
        int[][] uv = {
                {p.u, p.v + p.d, p.d, p.h},
                {p.u + p.d, p.v + p.d, p.w, p.h},
                {p.u + p.d + p.w, p.v + p.d, p.d, p.h},
                {p.u + 2 * p.d + p.w, p.v + p.d, p.w, p.h},
                {p.u + p.d, p.v, p.w, p.d},
                {p.u + p.d + p.w, p.v, p.w, p.d}
        };
        faces(graphics, texture, 64, uv,
                p.x - p.inflate, p.y - p.inflate, p.z - p.inflate,
                p.x + p.w + p.inflate, p.y + p.h + p.inflate, p.z + p.d + p.inflate,
                vertex, false);
    }

    private void faces(GuiGraphicsExtractor graphics, Identifier texture, int textureSize, int[][] uv,
                       float x0, float y0, float z0, float x1, float y1, float z1,
                       Vertex vertex, boolean shaded) {
        float[][][] corners = {
                {vertex.at(x0, y1, z0), vertex.at(x0, y1, z1), vertex.at(x0, y0, z0)},
                {vertex.at(x0, y1, z1), vertex.at(x1, y1, z1), vertex.at(x0, y0, z1)},
                {vertex.at(x1, y1, z1), vertex.at(x1, y1, z0), vertex.at(x1, y0, z1)},
                {vertex.at(x1, y1, z0), vertex.at(x0, y1, z0), vertex.at(x1, y0, z0)},
                {vertex.at(x0, y1, z0), vertex.at(x1, y1, z0), vertex.at(x0, y1, z1)},
                {vertex.at(x0, y0, z1), vertex.at(x1, y0, z1), vertex.at(x0, y0, z0)}
        };
        int[] shade = {0x50000000, 0x28000000, 0x50000000, 0x28000000, 0, 0x70000000};

        for (int i = 0; i < 6; i++) {
            float[] topLeft = corners[i][0];
            float[] topRight = corners[i][1];
            float[] bottomLeft = corners[i][2];
            float facing = (topRight[0] - topLeft[0]) * (bottomLeft[1] - topLeft[1])
                    - (topRight[1] - topLeft[1]) * (bottomLeft[0] - topLeft[0]);
            if (facing <= 0) {
                continue;
            }

            int width = uv[i][2] * DETAIL;
            int height = uv[i][3] * DETAIL;
            Matrix3x2fStack pose = graphics.pose();
            pose.pushMatrix();
            pose.mul(new Matrix3x2f(
                    (topRight[0] - topLeft[0]) / width, (topRight[1] - topLeft[1]) / width,
                    (bottomLeft[0] - topLeft[0]) / height, (bottomLeft[1] - topLeft[1]) / height,
                    topLeft[0], topLeft[1]));
            graphics.blit(GuiPipeline.TEXTURED, texture, 0, 0, uv[i][0] * DETAIL, uv[i][1] * DETAIL,
                    width, height, textureSize * DETAIL, textureSize * DETAIL, tint);
            if (shaded) {
                graphics.fill(0, 0, width, height, faded(shade[i]));
            }
            pose.popMatrix();
        }
    }

    private interface Vertex {
        float[] at(float x, float y, float z);
    }

    private void box(GuiGraphicsExtractor graphics, HitboxConfig.Line style, boolean behind,
                     float halfWidth, float boxHeight) {
        float[] xs = {-halfWidth, halfWidth};
        float[] ys = {0, boxHeight};
        float[] zs = {-halfWidth, halfWidth};
        float thickness = style.width() / 2;
        float inset = thickness > 0.75f ? thickness * 0.4f : 0;

        float[][] points = new float[8][];
        for (int v = 0; v < 8; v++) {
            points[v] = project(xs[v & 1], ys[(v >> 1) & 1], zs[(v >> 2) & 1]);
        }

        for (int a = 0; a < 8; a++) {
            for (int bit = 1; bit < 8; bit <<= 1) {
                boolean hidden = (a & 4) == 0 && ((a | bit) & 4) == 0 || bit == 4 && (a & 1) == 1;
                if ((a & bit) != 0 || hidden != behind) {
                    continue;
                }
                float[] from = points[a];
                float[] to = points[a | bit];
                float length = (float) Math.hypot(to[0] - from[0], to[1] - from[1]);
                if (length <= inset * 2) {
                    continue;
                }

                boolean vertical = bit == 2;
                int parts = vertical && style.effect().flows() ? Math.clamp(Math.round(length / 2), 1, 96) : 1;
                float first = inset / length;
                float span = 1 - first * 2;

                for (int i = 0; i < parts; i++) {
                    float start = first + span * i / parts;
                    float end = first + span * (i + 1) / parts;
                    double height = vertical ? (i + 0.5) / parts : (a >> 1) & 1;
                    line(graphics,
                            new float[]{mix(from[0], to[0], start), mix(from[1], to[1], start)},
                            new float[]{mix(from[0], to[0], end), mix(from[1], to[1], end)},
                            thickness, faded(style.argb(height)));
                }
            }
        }

        for (int v = 0; v < 8; v++) {
            boolean hidden = v == 1 || v == 3;
            if (inset > 0 && hidden == behind) {
                corner(graphics, points[v], thickness, faded(style.argb((v >> 1) & 1)));
            }
        }
    }

    private void corner(GuiGraphicsExtractor graphics, float[] at, float thickness, int color) {
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(at[0], at[1]);
        pose.scale(thickness / 1000, thickness / 1000);
        for (int slice = -500; slice < 500; slice += 100) {
            int middle = slice + 50;
            int half = (int) Math.sqrt(500 * 500 - middle * middle);
            graphics.fill(-half, slice, half, slice + 100, color);
        }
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
        int color = faded(style.argb(0.6));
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

        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(from[0], from[1]);
        pose.rotate((float) Math.atan2(dy, dx));
        float size = Math.max(0.5f, thickness);
        pose.scale((float) Math.hypot(dx, dy) / 1000, size / 1000);
        graphics.fill(0, -500, 1000, 500, color);

        float pixel = 1 / (float) Minecraft.getInstance().getWindow().getGuiScale();
        int edge = Math.round(pixel / size * 1000);
        int soft = (color >>> 24) / 2 << 24 | color & 0xFFFFFF;
        graphics.fill(0, -500 - edge, 1000, -500, soft);
        graphics.fill(0, 500, 1000, 500 + edge, soft);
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
                centerX + (float) turnedX * scale,
                feetY - (float) tiltedY * scale
        };
    }
}
