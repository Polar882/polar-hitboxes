package me.polar.hitbox.gui;

import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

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
    private static final List<String> PREVIEW_MOBS = List.of(
            "cow", "pig", "sheep", "chicken", "zombie", "skeleton", "creeper", "spider", "enderman", "villager",
            "wolf", "iron_golem", "blaze", "witch", "fox", "bee", "frog", "goat", "panda");
    private static EntityType<?> mob;

    private float scale = SCALE;
    private Entity mobModel;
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

    void draw(GuiGraphicsExtractor graphics, int centerX, int feetY, HitboxConfig.Line box, HitboxConfig.Line look) {
        this.scale = SCALE;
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
        this.scale = SCALE;
        this.centerX = centerX;
        this.feetY = feetY;
        float half = 0.125f * PIXELS_PER_BLOCK * size;

        box(graphics, style, true, half, half * 2);
        spinningBlock(graphics, size);
        box(graphics, style, false, half, half * 2);
    }

    static void shuffleMob() {
        List<EntityType<?>> choices = MobList.all().stream()
                .filter(type -> type != mob
                        && PREVIEW_MOBS.contains(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath()))
                .toList();
        mob = choices.get(ThreadLocalRandom.current().nextInt(choices.size()));
    }

    void drawMob(GuiGraphicsExtractor graphics, int x, int y, int size, HitboxConfig.Line style) {
        Minecraft client = Minecraft.getInstance();
        if (mob == null) {
            shuffleMob();
        }
        if (client.level != null && (mobModel == null || mobModel.getType() != mob)) {
            mobModel = mob.create(client.level, EntitySpawnReason.COMMAND);
        }

        boolean visible = client.level != null && mobModel != null;
        float width = visible ? mobModel.getBbWidth() : mob.getWidth();
        float height = visible ? mobModel.getBbHeight() : mob.getHeight();

        this.scale = Math.min(size * 0.5f, size * 0.7f / Math.max(height, width * 1.4f));
        this.centerX = x;
        this.feetY = y + (float) (height / 2 * Math.cos(PITCH)) * scale;

        box(graphics, style, true, width / 2, height);
        if (visible) {
            model(graphics, client, x - size / 2, y - size / 2, size, height);
        }
        box(graphics, style, false, width / 2, height);

        graphics.centeredText(client.font, mob.getDescription(), x, y + size / 2 - 6, 0xFFE8E8EC);
    }

    private void model(GuiGraphicsExtractor graphics, Minecraft client, int x, int y, int size, float height) {
        EntityRenderer<? super Entity, ?> renderer = client.getEntityRenderDispatcher().getRenderer(mobModel);
        EntityRenderState state = renderer.createRenderState(mobModel, 1.0f);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        state.lightCoords = 15728880;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = 180 - (float) Math.toDegrees(YAW);
            living.yRot = 0;
            living.xRot = 0;
        }

        Quaternionf tilt = new Quaternionf().rotateX((float) -PITCH);
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(tilt);
        graphics.entity(state, scale, new Vector3f(0, height / 2, 0), rotation, tilt, x, y, x + size, y + size);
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
                    width, height, textureSize * DETAIL, textureSize * DETAIL);
            if (shaded) {
                graphics.fill(0, 0, width, height, shade[i]);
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
        int segments = style.effect().flows() ? 32 : 1;
        float thickness = style.width() / 2;

        for (int a = 0; a < 8; a++) {
            for (int bit = 1; bit < 8; bit <<= 1) {
                int b = a | bit;
                boolean hidden = (a & 4) == 0 && (b & 4) == 0 || bit == 4 && (a & 1) == 1;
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
                centerX + (float) turnedX * scale,
                feetY - (float) tiltedY * scale
        };
    }
}
